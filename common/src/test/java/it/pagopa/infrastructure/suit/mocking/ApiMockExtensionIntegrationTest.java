package it.pagopa.infrastructure.suit.mocking;

import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static org.mockito.Mockito.*;

/** Run Jupiter itself, so @TestFactory is not accidentally treated as a leaf test. */
@Execution(ExecutionMode.SAME_THREAD) // The outer regression methods share counters; the inner launcher runs in parallel.
class ApiMockExtensionIntegrationTest {
    private static final AtomicInteger CREATED = new AtomicInteger();
    private static final AtomicInteger CLOSED = new AtomicInteger();

    private static void fakeBrowser(boolean failOnClose) {
        fakeBrowser(failOnClose, config -> {});
    }

    private static void fakeBrowser(boolean failOnClose, Consumer<MockConfiguration> assertConfig) {
        ApiMockTestContext.createAdapter(BrowserSettings.defaults(), s -> s.replace("${fixture.origin}", "https://test.example.test"), (settings, config) -> {
            assertNotNull(config, "The annotation must be active in the actual test execution thread");
            assertConfig.accept(config);
            CREATED.incrementAndGet();
            var adapter = mock(IWebPresentationApiAdapter.class);
            doAnswer(invocation -> {
                CLOSED.incrementAndGet();
                if (failOnClose) throw new AssertionError("Unexpected HTTP request");
                return null;
            }).when(adapter).close();
            return adapter;
        });
    }

    @ApiMock(ApiMockTestContextTest.FixtureMock.class)
    static class Fixture {
        @Test void regular() { fakeBrowser(false); }
        @TestFactory Stream<DynamicTest> dynamic() {
            return Stream.of(DynamicTest.dynamicTest("one", () -> fakeBrowser(false)),
                    DynamicTest.dynamicTest("two", () -> fakeBrowser(false)));
        }
        @Test void violation() { fakeBrowser(true); }
        @Test void unused() { }
        @Test void failsFunctionally() { fakeBrowser(false); throw new AssertionError("functional failure"); }
    }

    static class ParallelFactories {
        @ApiMock(ApiMockTestContextTest.FixtureMock.class)
        @TestFactory Stream<DynamicTest> responses() {
            return IntStream.range(0, 8).mapToObj(i -> DynamicTest.dynamicTest("response " + i,
                    () -> fakeBrowser(false, config -> {
                        assertEquals("fixture", config.mocks().get(0).id());
                        assertTrue(config.forbidden().isEmpty());
                    })));
        }

        @ApiMock(ApiMockTestContextTest.ForbiddenOnlyMock.class)
        @TestFactory Stream<DynamicTest> forbiddenRequests() {
            return IntStream.range(0, 8).mapToObj(i -> DynamicTest.dynamicTest("forbidden " + i,
                    () -> fakeBrowser(false, config -> {
                        assertTrue(config.mocks().isEmpty());
                        assertEquals("no-delete", config.forbidden().get(0).id());
                    })));
        }

        @ApiMock(ApiMockTestContextTest.FixtureMock.class)
        @Test void regularResponse() {
            fakeBrowser(false, config -> assertEquals("fixture", config.mocks().get(0).id()));
        }
    }

    static class FactoryOnSuspendedGuard {
        @ApiMock(ApiMockTestContextTest.ForbiddenOnlyMock.class)
        @TestFactory Stream<DynamicTest> factory() {
            assertThrows(IllegalStateException.class, () -> fakeBrowser(false));
            return Stream.of(DynamicTest.dynamicTest("foreign factory child", () ->
                    fakeBrowser(false, config -> {
                        assertTrue(config.mocks().isEmpty());
                        assertEquals("no-delete", config.forbidden().get(0).id());
                    })));
        }
    }

    static class RegularTestOnSuspendedGuard {
        @ApiMock(ApiMockTestContextTest.ForbiddenOnlyMock.class)
        @Test void regular() {
            fakeBrowser(false, config -> {
                assertTrue(config.mocks().isEmpty());
                assertEquals("no-delete", config.forbidden().get(0).id());
            });
        }
    }

    private static void runJupiterWithSuspendedFactoryGuard(Class<?> fixture) {
        CREATED.set(0); CLOSED.set(0);
        // Force the re-entry precondition deterministically: a JUnit runner thread already
        // owns an unrelated factory guard. Use the real Launcher/extension callbacks, but
        // no parallel scheduling here: relying on work stealing would make this regression flaky.
        try (var guard = ApiMockTestContext.factory(ApiMockTestContextTest.FixtureMock.class)) {
            var request = LauncherDiscoveryRequestBuilder.request().selectors(selectClass(fixture))
                    .configurationParameter("junit.jupiter.execution.parallel.enabled", "false")
                    .build();
            var listener = new SummaryGeneratingListener();
            LauncherFactory.create().execute(request, listener);
            var summary = listener.getSummary();
            assertEquals(0, summary.getTotalFailureCount(), summary.getFailures().toString());
            assertEquals(1, summary.getTestsSucceededCount(), summary.getFailures().toString());
            assertEquals(1, CREATED.get());
            assertEquals(1, CLOSED.get());
            assertTrue(ApiMockTestContext.isActive());
            assertThrows(IllegalStateException.class, () -> fakeBrowser(false));
        }
        assertFalse(ApiMockTestContext.isActive());
    }

    @Test void factoryLifecycleCanRunOverAnUnrelatedFactoryGuard() {
        runJupiterWithSuspendedFactoryGuard(FactoryOnSuspendedGuard.class);
    }

    @Test void regularTestLifecycleCanRunOverAnUnrelatedFactoryGuard() {
        runJupiterWithSuspendedFactoryGuard(RegularTestOnSuspendedGuard.class);
    }

    @Test void concurrentFactoriesAndRegularTestsKeepEachScenarioAndCloseEveryBrowser() {
        CREATED.set(0); CLOSED.set(0);
        var request = LauncherDiscoveryRequestBuilder.request().selectors(selectClass(ParallelFactories.class))
                .configurationParameter("junit.jupiter.execution.parallel.enabled", "true")
                .configurationParameter("junit.jupiter.execution.parallel.mode.default", "concurrent")
                .configurationParameter("junit.jupiter.execution.parallel.config.strategy", "fixed")
                .configurationParameter("junit.jupiter.execution.parallel.config.fixed.parallelism", "2")
                .build();
        var listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        var summary = listener.getSummary();
        assertEquals(17, summary.getTestsFoundCount());
        assertEquals(17, summary.getTestsSucceededCount(), summary.getFailures().toString());
        assertEquals(0, summary.getTotalFailureCount(), summary.getFailures().toString());
        assertEquals(17, CREATED.get());
        assertEquals(17, CLOSED.get());
    }

    @Test void annotationScopesRegularAndDynamicTestsAndFailsOnCleanupOrUnusedMock() {
        CREATED.set(0); CLOSED.set(0);
        var request = LauncherDiscoveryRequestBuilder.request().selectors(selectClass(Fixture.class)).build();
        var listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        var summary = listener.getSummary();
        assertEquals(6, summary.getTestsFoundCount());
        assertEquals(3, summary.getTestsSucceededCount(), summary.getFailures().toString());
        assertEquals(3, summary.getTestsFailedCount());
        assertEquals(5, CREATED.get());
        assertEquals(5, CLOSED.get());
    }
}
