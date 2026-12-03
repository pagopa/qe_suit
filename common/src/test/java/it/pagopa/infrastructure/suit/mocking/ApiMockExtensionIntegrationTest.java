package it.pagopa.infrastructure.suit.mocking;

import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static org.mockito.Mockito.*;

/** Run Jupiter itself, so @TestFactory is not accidentally treated as a leaf test. */
class ApiMockExtensionIntegrationTest {
    private static final AtomicInteger CREATED = new AtomicInteger();
    private static final AtomicInteger CLOSED = new AtomicInteger();

    private static void fakeBrowser(boolean failOnClose) {
        ApiMockTestContext.createAdapter(BrowserSettings.defaults(), s -> s.replace("${fixture.origin}", "https://test.example.test"), (settings, config) -> {
            assertNotNull(config, "The annotation must be active in the actual test execution thread");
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
