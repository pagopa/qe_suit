package it.pagopa.infrastructure.suit.mocking;

import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter;
import it.frontend.e2e.framework.web.mocking.MockConfiguration;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Runner-thread binding only; mutable mock state belongs to each adapter/browser. */
public final class ApiMockTestContext implements AutoCloseable {
    private static final ThreadLocal<ApiMockTestContext> CURRENT = new ThreadLocal<>();
    private final Class<? extends ApiMockScenario> scenario;
    private final boolean factoryGuard;
    private final ApiMockTestContext previous;
    private final Thread owner = Thread.currentThread();
    private final List<IWebPresentationApiAdapter> sessions = new ArrayList<>();
    private MockConfiguration configuration;
    private boolean closed;

    private ApiMockTestContext(Class<? extends ApiMockScenario> scenario, boolean factoryGuard, boolean jupiterScope) {
        java.util.Objects.requireNonNull(scenario, "Mock scenario is required");
        previous = CURRENT.get();
        // A ForkJoin worker waiting for dynamic children can run another Jupiter task.
        // A factory guard owns no browser or configuration. Only extension-managed
        // Jupiter scopes may suspend it; the new scenario comes from their ExtensionContext.
        // Keep manual/Cucumber opens and nesting over active leaf scopes fail-closed.
        if (previous != null && !(jupiterScope && previous.factoryGuard)) {
            throw new IllegalStateException("An API mock test context is already active"
                    + " (active scenario: " + previous.scenario.getName()
                    + ", factory guard: " + previous.factoryGuard
                    + ", requested scenario: " + scenario.getName() + ")");
        }
        this.scenario = scenario;
        this.factoryGuard = factoryGuard;
        CURRENT.set(this);
    }

    public static boolean isActive() { return CURRENT.get() != null; }

    public static ApiMockTestContext open(Class<? extends ApiMockScenario> scenario) {
        return new ApiMockTestContext(scenario, false, false);
    }

    static ApiMockTestContext factory(Class<? extends ApiMockScenario> scenario) {
        return new ApiMockTestContext(scenario, true, true);
    }

    /** Only the Jupiter extension may open a regular test over a suspended factory guard. */
    static ApiMockTestContext junitTest(Class<? extends ApiMockScenario> scenario) {
        return new ApiMockTestContext(scenario, false, true);
    }

    static ApiMockTestContext dynamicChild(Class<? extends ApiMockScenario> scenario) {
        return new ApiMockTestContext(scenario, false, true);
    }

    /** A tag is metadata, not a Gherkin step. Inherited feature tags are included by Cucumber. */
    public static ApiMockTestContext fromTags(Collection<String> tags) {
        List<String> names = new ArrayList<>();
        for (String tag : tags) {
            if (!tag.equals("@Mock") && !tag.startsWith("@Mock(")) continue;
            if (!tag.startsWith("@Mock(") || !tag.endsWith(")") || tag.length() <= 7) {
                throw new IllegalArgumentException("Use @Mock(fully.qualified.ScenarioClass)");
            }
            String name = tag.substring(6, tag.length() - 1);
            if (!name.matches("[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)+")) {
                throw new IllegalArgumentException("Use a fully qualified Java mock scenario class in @Mock");
            }
            names.add(name);
        }
        if (names.size() > 1) throw new IllegalArgumentException("Use one @Mock tag; compose scenarios via the Java builder");
        if (names.isEmpty()) return null;
        try {
            Class<?> type = Class.forName(names.get(0), false, Thread.currentThread().getContextClassLoader());
            return open(type.asSubclass(ApiMockScenario.class));
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IllegalArgumentException("@Mock must select an ApiMockScenario: " + names.get(0), e);
        }
    }

    /** Both products and runners use exactly the same adapter construction path. */
    public static IWebPresentationApiAdapter createAdapter(BrowserSettings settings, Function<String, String> resolver) {
        return createAdapter(settings, resolver, (s, config) -> new SeleniumApiAdapter(s, config));
    }

    static IWebPresentationApiAdapter createAdapter(BrowserSettings settings, Function<String, String> resolver,
                                                     BiFunction<BrowserSettings, MockConfiguration, IWebPresentationApiAdapter> factory) {
        ApiMockTestContext context = CURRENT.get();
        if (context == null) return factory.apply(settings, null);
        if (context.factoryGuard) {
            throw new IllegalStateException("Create the mocked browser inside each DynamicTest, not in its @TestFactory setup");
        }
        if (context.configuration == null) {
            context.configuration = configuration(context.scenario, resolver);
        }
        IWebPresentationApiAdapter adapter = factory.apply(settings, context.configuration);
        context.sessions.add(adapter);
        return adapter;
    }

    /** Same construction path for runners and fast fixture tests; no browser is needed here. */
    public static MockConfiguration configuration(Class<? extends ApiMockScenario> scenario, Function<String, String> resolver) {
        final ApiMockScenario instance;
        try {
            instance = scenario.getConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Mock scenario needs a public no-arg constructor: " + scenario.getName(), e);
        }
        var builder = new ApiMockBuilder(resolver);
        instance.configure(builder);
        return builder.build();
    }

    @Override public void close() {
        if (closed) return;
        if (Thread.currentThread() != owner || CURRENT.get() != this) {
            throw new IllegalStateException("API mock scope must be closed on its owning runner thread");
        }
        closed = true;
        Throwable failure = null;
        try {
            // Fallback when runner/contract setup fails before reaching its normal browser close.
            // SeleniumApiAdapter.close() is idempotent and rechecks the quality gate on repeated calls.
            for (int i = sessions.size() - 1; i >= 0; i--) {
                try { sessions.get(i).close(); }
                catch (RuntimeException | Error cleanup) {
                    if (failure == null) failure = cleanup;
                    else if (failure != cleanup) failure.addSuppressed(cleanup);
                }
            }
            if (!factoryGuard && sessions.isEmpty() && failure == null) {
                failure = new AssertionError("API mocking was requested but no browser session used it");
            }
        } finally {
            sessions.clear();
            configuration = null;
            if (previous == null) CURRENT.remove();
            else CURRENT.set(previous);
        }
        if (failure instanceof RuntimeException runtime) throw runtime;
        if (failure instanceof Error error) throw error;
    }
}
