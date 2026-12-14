package it.pagopa.interop.suite.contract.producer_dashboard;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.frontend.e2e.framework.web.domain.Page;
import org.junit.jupiter.api.Test;
import org.opentest4j.MultipleFailuresError;

import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class DashboardChecksTest {
    @Test
    void independentFailuresAreReportedAtEndOfScenario() {
        var reached = new AtomicBoolean();
        WebScenario<Page> scenario = DashboardChecks.collect(new WebScenario<>("collect", page -> {
            DashboardChecks.check("copy", () -> assertEquals("correct", "wrong"));
            DashboardChecks.check("missing", () -> { throw new NoSuchElementException("missing"); });
        }, page -> {
            reached.set(true);
            DashboardChecks.check("counter", () -> assertEquals(24, 40));
        }));
        scenario.action().accept(null, null);
        var failure = assertThrows(MultipleFailuresError.class,
                () -> scenario.assertion().accept(null, null));
        assertTrue(reached.get());
        assertEquals(3, failure.getFailures().size());
    }

    @Test
    void hardFailureRemainsHardAndRetainsPriorObservations() {
        WebScenario<Page> scenario = DashboardChecks.collect(new WebScenario<>("blocked", page -> {
            DashboardChecks.check("copy", () -> assertEquals(1, 2));
            throw new IllegalStateException("navigation blocked");
        }, page -> fail("unreachable")));
        var failure = assertThrows(IllegalStateException.class,
                () -> scenario.action().accept(null, null));
        assertEquals("navigation blocked", failure.getMessage());
        assertEquals(1, failure.getSuppressed().length);
    }

    @Test
    void infrastructureFailureIsNotSilenced() {
        WebScenario<Page> scenario = DashboardChecks.collect(new WebScenario<>("infrastructure", page -> {},
                page -> DashboardChecks.check("unexpected", () -> { throw new IllegalArgumentException("bad setup"); })));
        scenario.action().accept(null, null);
        assertThrows(IllegalArgumentException.class, () -> scenario.assertion().accept(null, null));
    }
}
