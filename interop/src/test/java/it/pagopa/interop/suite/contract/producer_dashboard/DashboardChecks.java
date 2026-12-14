package it.pagopa.interop.suite.contract.producer_dashboard;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.frontend.e2e.framework.web.domain.Page;
import it.frontend.e2e.framework.annotation.location.web.Url;
import java.net.URI;
import java.util.regex.Pattern;
import org.assertj.core.api.SoftAssertions;
import org.opentest4j.MultipleFailuresError;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

final class DashboardChecks {
    private static final ThreadLocal<List<Throwable>> FAILURES = new ThreadLocal<>();

    private DashboardChecks() { }

    static <P extends Page> Stream<WebScenario<P>> scenarios(Class<P> type, Stream<WebScenario<P>> scenarios, Object... ids) {
        return scenarios.map(scenario -> collect(new WebScenario<P>(scenario.name(), (page, browser) -> {
            var annotation = type.getAnnotation(Url.class);
            if (annotation != null && annotation.value().contains("/erogazione/")) {
                String template = annotation.value();
                String expected = template.substring(template.indexOf("/erogazione/")).split("[?]", 2)[0];
                for (Object id : ids) expected = expected.replaceFirst("\\$\\{[^}]+}", java.util.regex.Matcher.quoteReplacement(String.valueOf(id)));
                if (expected.contains("${")) throw new IllegalStateException("Unresolved route: " + expected);
                String actual = URI.create(browser.getLocation().getUrl()).getPath();
                if (!expected.equals(actual)) throw new AssertionError("Expected route " + expected + ", got " + actual);
            }
            scenario.action().accept(page, browser);
        }, scenario.assertion())));
    }

    static <P extends Page> WebScenario<P> collect(WebScenario<P> scenario) {
        return new WebScenario<>(scenario.name(), (page, browser) -> {
            if (FAILURES.get() != null) {
                throw new IllegalStateException("Nested dashboard scenario");
            }
            FAILURES.set(new ArrayList<>());
            try {
                scenario.action().accept(page, browser);
            } catch (RuntimeException | Error failure) {
                finish(failure);
                throw failure;
            }
        }, (page, browser) -> {
            try {
                scenario.assertion().accept(page, browser);
            } catch (RuntimeException | Error failure) {
                finish(failure);
                throw failure;
            }
            finish(null);
        });
    }

    static void check(String label, Runnable observation) {
        try {
            observation.run();
        } catch (AssertionError failure) {
            record(label, failure);
        } catch (RuntimeException failure) {
            if (!isObservationFailure(failure)) throw failure;
            record(label, failure);
        }
    }

    static boolean isObservationFailure(RuntimeException failure) {
        if (failure instanceof NoSuchElementException || failure instanceof IndexOutOfBoundsException) {
            return true;
        }
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            String type = cause.getClass().getName();
            if (type.equals("org.awaitility.core.ConditionTimeoutException")
                    || type.equals("org.openqa.selenium.NoSuchElementException")
                    || type.equals("org.openqa.selenium.TimeoutException")
                    || type.equals("org.openqa.selenium.StaleElementReferenceException")) return true;
            if (cause.getCause() == cause) break;
        }
        return false;
    }

    static String requireText(String value) {
        if (value == null) throw new NoSuchElementException("UI text not available");
        return value;
    }

    static <T> List<T> observeRows(String label, Supplier<List<T>> read) {
        try {
            return read.get();
        } catch (RuntimeException failure) {
            if (!isObservationFailure(failure)) throw failure;
            record(label, failure);
            return List.of(); // no synthetic rows; the failed observation is retained
        }
    }

    static void assertSoftly(Consumer<SoftAssertions> assertions) {
        SoftAssertions softly = new SoftAssertions();
        try {
            assertions.accept(softly);
        } finally {
            check("Soft UI assertions", softly::assertAll);
        }
    }

    private static void record(String label, Throwable cause) {
        List<Throwable> errors = FAILURES.get();
        if (errors == null) throw new AssertionError(label, cause);
        errors.add(new AssertionError(label + ": " + cause.getMessage(), cause));
    }

    private static void finish(Throwable primary) {
        List<Throwable> errors = FAILURES.get();
        FAILURES.remove();
        if (errors == null || errors.isEmpty()) return;
        MultipleFailuresError report = new MultipleFailuresError("Dashboard UI checks", errors);
        if (primary == null) throw report;
        primary.addSuppressed(report);
    }
}
