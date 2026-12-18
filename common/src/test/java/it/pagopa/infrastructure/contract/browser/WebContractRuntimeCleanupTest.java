package it.pagopa.infrastructure.contract.browser;

import it.frontend.e2e.framework.web.WebPresentationGateway;
import it.frontend.e2e.framework.web.domain.Page;
import org.junit.jupiter.api.Test;
import org.opentest4j.TestAbortedException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WebContractRuntimeCleanupTest {
    private final WebPresentationGateway gateway = mock(WebPresentationGateway.class);
    private final WebSessionProvider session = mock(WebSessionProvider.class);
    private final TestPage page = mock(TestPage.class);

    @Test void cleanupFailureMustNotBeHiddenByAnAbortedScenario() {
        var aborted = new TestAbortedException("assumption failed");
        var cleanup = new AssertionError("mock quality gate failed");
        doThrow(cleanup).when(gateway).close();
        var failure = assertThrows(AssertionError.class, () -> execute(aborted));
        assertSame(cleanup, failure);
        assertArrayEquals(new Throwable[]{aborted}, failure.getSuppressed());
        verify(gateway).close();
    }

    @Test void ordinaryAssumptionFailureRemainsAbortedWhenCleanupSucceeds() {
        var aborted = new TestAbortedException("assumption failed");
        assertSame(aborted, assertThrows(TestAbortedException.class, () -> execute(aborted)));
        assertEquals(0, aborted.getSuppressed().length);
        verify(gateway).close();
    }

    @Test void anExistingFailureRemainsPrimaryWithCleanupSuppressed() {
        var primary = new AssertionError("UI assertion failed");
        var cleanup = new IllegalStateException("cleanup failed");
        doThrow(cleanup).when(gateway).close();
        assertSame(primary, assertThrows(AssertionError.class, () -> execute(primary)));
        assertArrayEquals(new Throwable[]{cleanup}, primary.getSuppressed());
    }

    @Test void aSuccessfulScenarioStillFailsWhenCleanupFails() {
        var cleanup = new IllegalStateException("cleanup failed");
        doThrow(cleanup).when(gateway).close();
        assertSame(cleanup, assertThrows(IllegalStateException.class, () -> execute(null)));
    }

    private void execute(Throwable primary) {
        when(gateway.bind(TestPage.class)).thenReturn(page);
        new WebContractRuntimeCaseExecutor(() -> gateway, session).execute(TestPage.class, new String[0],
                new WebScenario<>("scenario", p -> {
                    if (primary instanceof RuntimeException runtime) throw runtime;
                    if (primary instanceof Error error) throw error;
                }, p -> {}));
    }

    private interface TestPage extends Page { }
}
