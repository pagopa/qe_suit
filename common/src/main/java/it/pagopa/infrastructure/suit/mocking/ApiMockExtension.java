package it.pagopa.infrastructure.suit.mocking;

import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.DynamicTestInvocationContext;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.opentest4j.TestAbortedException;

/** Regular Jupiter methods and individual dynamic children get distinct mock scopes. */
public final class ApiMockExtension implements BeforeEachCallback, AfterEachCallback, InvocationInterceptor {
    private static final ExtensionContext.Namespace NS = ExtensionContext.Namespace.create(ApiMockExtension.class);
    private static final String SCOPE = "api-mock-scope";
    private static final String FACTORY_SCENARIO = "api-mock-factory-scenario";

    private ApiMock annotation(ExtensionContext context) {
        ApiMock method = context.getTestMethod().map(m -> m.getAnnotation(ApiMock.class)).orElse(null);
        return method != null ? method : context.getRequiredTestClass().getAnnotation(ApiMock.class);
    }

    @Override public void beforeEach(ExtensionContext context) {
        ApiMock annotation = annotation(context);
        if (annotation == null) return;
        boolean factory = context.getRequiredTestMethod().isAnnotationPresent(TestFactory.class);
        if (factory) context.getStore(NS).put(FACTORY_SCENARIO, annotation.value());
        ApiMockTestContext scope = factory
                ? ApiMockTestContext.factory(annotation.value())
                : ApiMockTestContext.junitTest(annotation.value());
        context.getStore(NS).put(SCOPE, scope);
    }

    @Override public void afterEach(ExtensionContext context) {
        ApiMockTestContext scope = context.getStore(NS).remove(SCOPE, ApiMockTestContext.class);
        if (scope == null) return;
        // Let Jupiter combine a teardown failure with the existing test outcome. In particular,
        // a mock violation must not be hidden by an assumption failure (aborted test).
        scope.close();
    }

    @Override public void interceptDynamicTest(Invocation<Void> invocation, DynamicTestInvocationContext invocationContext,
                                              ExtensionContext context) throws Throwable {
        Object stored = context.getStore(NS).get(FACTORY_SCENARIO);
        Class<? extends ApiMockScenario> scenario = stored instanceof Class<?> type
                ? type.asSubclass(ApiMockScenario.class) : null;
        if (scenario == null) {
            ApiMock annotation = annotation(context);
            scenario = annotation == null ? null : annotation.value();
        }
        if (scenario == null) { invocation.proceed(); return; }
        ApiMockTestContext scope = ApiMockTestContext.dynamicChild(scenario);
        Throwable primary = null;
        try { invocation.proceed(); }
        catch (Throwable failure) { primary = failure; throw failure; }
        finally {
            try { scope.close(); }
            catch (RuntimeException | Error cleanup) {
                if (primary == null) throw cleanup;
                if (primary instanceof TestAbortedException) {
                    if (primary != cleanup) cleanup.addSuppressed(primary);
                    throw cleanup;
                }
                if (primary != cleanup) primary.addSuppressed(cleanup);
            }
        }
    }
}
