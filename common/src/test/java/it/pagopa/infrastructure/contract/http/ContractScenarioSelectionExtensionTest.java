package it.pagopa.infrastructure.contract.http;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor.Invocation;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static it.pagopa.infrastructure.contract.http.ContractScenarioSelectionExtension.EXCLUDE_PARAMETER;
import static it.pagopa.infrastructure.contract.http.ContractScenarioSelectionExtension.INCLUDE_PARAMETER;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContractScenarioSelectionExtensionTest {
    private static final String SELECTION = "REPLACED_WITH_URL_INJECTION,REPLACED_WITH_EMPTY_STRING";
    private final ContractScenarioSelectionExtension extension = new ContractScenarioSelectionExtension();

    @Test
    void absentParameterReturnsOriginalResultAndProceedsOnce() throws Throwable {
        var original = List.of(DynamicTest.dynamicTest("manual", () -> {}));
        AtomicInteger calls = new AtomicInteger();
        Invocation<Collection<DynamicTest>> invocation = () -> {
            calls.incrementAndGet();
            return original;
        };

        assertSame(original, extension.interceptTestFactoryMethod(invocation, null, context(null)));
        assertEquals(1, calls.get());
    }

    @ParameterizedTest
    @ValueSource(strings = {"UNKNOWN", "replaced_with_empty_string",
            "REPLACED_WITH_URL_INJECTION,", ",REPLACED_WITH_EMPTY_STRING",
            "REPLACED_WITH_URL_INJECTION,,REPLACED_WITH_EMPTY_STRING"})
    void invalidSelectionFailsBeforeRunningFactory(String configured) throws Throwable {
        AtomicInteger calls = new AtomicInteger();
        Invocation<Stream<DynamicTest>> invocation = () -> {
            calls.incrementAndGet();
            return Stream.empty();
        };

        var error = assertThrows(IllegalArgumentException.class,
                () -> extension.interceptTestFactoryMethod(invocation, null, context(configured)));

        assertTrue(error.getMessage().contains(INCLUDE_PARAMETER));
        assertTrue(error.getMessage().contains("Allowed values"));
        assertEquals(0, calls.get());
    }

    @Test
    void filteredStreamStaysLazyAndPropagatesClose() throws Throwable {
        AtomicBoolean materialized = new AtomicBoolean();
        AtomicBoolean closed = new AtomicBoolean();
        Stream<DynamicTest> original = Stream.of(1).map(ignored -> {
            materialized.set(true);
            return marked("selected", FuzzScenario.REPLACED_WITH_EMPTY_STRING);
        }).onClose(() -> closed.set(true));
        Invocation<Stream<DynamicTest>> invocation = () -> original;

        try (var filtered = extension.interceptTestFactoryMethod(invocation, null, context(SELECTION))) {
            assertFalse(materialized.get());
            assertEquals(1, filtered.count());
            assertTrue(materialized.get());
        }
        assertTrue(closed.get());
    }

    @Test
    void selectedFactoriesRejectUnsupportedReturnTypesAndNodes() throws Throwable {
        Invocation<List<DynamicTest>> collection = () -> List.of();
        var error = assertThrows(IllegalArgumentException.class,
                () -> extension.interceptTestFactoryMethod(collection, null, context(SELECTION)));
        assertTrue(error.getMessage().contains("Stream<DynamicTest>"));

        Invocation<Stream<DynamicNode>> container = () -> Stream.of(
                DynamicContainer.dynamicContainer("container", Stream.empty()));
        try (var filtered = extension.interceptTestFactoryMethod(container, null, context(SELECTION))) {
            var nodeError = assertThrows(IllegalArgumentException.class, filtered::count);
            assertTrue(nodeError.getMessage().contains("DynamicContainer"));
        }
    }

    @Test
    void executableDelegatesWithoutSwallowingFailures() {
        AssertionError failure = new AssertionError("delegate failed");
        var executable = new ScenarioExecutable(FuzzScenario.REPLACED_WITH_EMPTY_STRING, () -> {
            throw failure;
        });
        assertSame(failure, assertThrows(AssertionError.class, executable::execute));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void jupiterRegistersAndExecutesOnlySelectedScenarios(boolean parallel) {
        var execution = launch(MixedFixture.class, SELECTION, parallel);

        assertEquals(2, execution.summary().getTestsFoundCount());
        assertEquals(2, execution.summary().getTestsSucceededCount());
        assertEquals(0, execution.summary().getTotalFailureCount());
        assertEquals(2, execution.registeredNames().size());
        assertTrue(execution.registeredNames().containsAll(List.of("url", "empty")));
    }

    @Test
    void spacesAndDuplicatesAreAccepted() {
        var execution = launch(MixedFixture.class,
                " REPLACED_WITH_EMPTY_STRING , REPLACED_WITH_URL_INJECTION,REPLACED_WITH_EMPTY_STRING ", false);
        assertEquals(2, execution.summary().getTestsSucceededCount());
        assertEquals(0, execution.summary().getTotalFailureCount());
    }

    @Test
    void absentSelectionPreservesManualAndOtherScenarios() {
        var execution = launch(MixedFixture.class, null, false);
        assertEquals(4, execution.summary().getTestsFoundCount());
        assertEquals(4, execution.summary().getTestsSucceededCount());
        assertEquals(0, execution.summary().getTotalFailureCount());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void warnsAboutUnmarkedExclusionsOnlyWhenSelectionIsActive(boolean selectionActive) {
        Logger logger = (Logger) LoggerFactory.getLogger(ContractScenarioSelectionExtension.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            var execution = launch(MixedFixture.class, selectionActive ? SELECTION : null, false);

            assertEquals(selectionActive ? 2 : 4, execution.summary().getTestsSucceededCount());
            assertEquals(0, execution.summary().getTotalFailureCount());
            assertEquals(selectionActive ? 1 : 0, appender.list.size());
            if (selectionActive) {
                ILoggingEvent warning = appender.list.get(0);
                assertEquals(Level.WARN, warning.getLevel());
                String message = warning.getFormattedMessage();
                assertTrue(message.contains("[payload] REPLACED_WITH_URL_INJECTION @ /manual"));
                assertTrue(message.contains(MixedFixture.class.getName() + ".cases()"));
                assertTrue(message.contains("not a ScenarioExecutable"));
                assertTrue(message.contains(INCLUDE_PARAMETER));
            }
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }

    @Test
    void noMatchingScenariosProducesSuccessfulEmptyFactory() {
        var execution = launch(MixedFixture.class, "REPLACED_WITH_NULL", false);
        assertEquals(0, execution.summary().getTestsFoundCount());
        assertEquals(0, execution.summary().getTotalFailureCount());
        assertTrue(execution.registeredNames().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"UNKNOWN", "replaced_with_url_injection",
            "REPLACED_WITH_URL_INJECTION,", "REPLACED_WITH_URL_INJECTION,,REPLACED_WITH_LONG_STRING"})
    void invalidExclusionFailsBeforeRunningFactory(String configured) throws Throwable {
        AtomicInteger calls = new AtomicInteger();
        Invocation<Stream<DynamicTest>> invocation = () -> {
            calls.incrementAndGet();
            return Stream.empty();
        };

        var error = assertThrows(IllegalArgumentException.class,
                () -> extension.interceptTestFactoryMethod(invocation, null, context(null, configured)));

        assertTrue(error.getMessage().contains(EXCLUDE_PARAMETER));
        assertTrue(error.getMessage().contains("Allowed values"));
        assertEquals(0, calls.get());
    }

    @Test
    void overlappingIncludeAndExcludeFailBeforeRunningFactory() throws Throwable {
        AtomicInteger calls = new AtomicInteger();
        Invocation<Stream<DynamicTest>> invocation = () -> {
            calls.incrementAndGet();
            return Stream.empty();
        };

        var error = assertThrows(IllegalArgumentException.class, () -> extension.interceptTestFactoryMethod(
                invocation, null, context(SELECTION, "REPLACED_WITH_LONG_STRING,REPLACED_WITH_EMPTY_STRING")));

        assertTrue(error.getMessage().contains("[REPLACED_WITH_EMPTY_STRING]"));
        assertTrue(error.getMessage().contains(INCLUDE_PARAMETER));
        assertTrue(error.getMessage().contains(EXCLUDE_PARAMETER));
        assertEquals(0, calls.get());
    }

    @Test
    void exclusionOnlyRejectsUnsupportedReturnTypes() throws Throwable {
        Invocation<List<DynamicTest>> collection = () -> List.of();
        var error = assertThrows(IllegalArgumentException.class, () -> extension.interceptTestFactoryMethod(
                collection, null, context(null, "REPLACED_WITH_LONG_STRING")));
        assertTrue(error.getMessage().contains(EXCLUDE_PARAMETER));
        assertTrue(error.getMessage().contains("Stream<DynamicTest>"));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void exclusionOnlyRemovesExcludedScenariosAndKeepsUnmarkedTestsWithoutWarnings(boolean parallel) {
        Logger logger = (Logger) LoggerFactory.getLogger(ContractScenarioSelectionExtension.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            var execution = launch(MixedFixture.class, null,
                    " REPLACED_WITH_LONG_STRING , REPLACED_WITH_URL_INJECTION,REPLACED_WITH_LONG_STRING", parallel);

            assertEquals(2, execution.summary().getTestsFoundCount());
            assertEquals(2, execution.summary().getTestsSucceededCount());
            assertEquals(0, execution.summary().getTotalFailureCount());
            assertTrue(execution.registeredNames().containsAll(
                    List.of("empty", "[payload] REPLACED_WITH_URL_INJECTION @ /manual")));
            assertTrue(appender.list.isEmpty());
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t"})
    void emptyInclusionKeepsAllScenariosAndUnmarkedTests(String include) {
        Logger logger = (Logger) LoggerFactory.getLogger(ContractScenarioSelectionExtension.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            var execution = launch(MixedFixture.class, include, null, false);

            assertEquals(4, execution.summary().getTestsFoundCount());
            assertEquals(4, execution.summary().getTestsSucceededCount());
            assertEquals(0, execution.summary().getTotalFailureCount());
            assertTrue(execution.registeredNames().containsAll(
                    List.of("url", "empty", "long", "[payload] REPLACED_WITH_URL_INJECTION @ /manual")));
            assertTrue(appender.list.isEmpty());
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }

    @Test
    void emptyInclusionKeepsExclusionEffective() {
        var execution = launch(MixedFixture.class, "", "REPLACED_WITH_URL_INJECTION", false);

        assertEquals(3, execution.summary().getTestsFoundCount());
        assertEquals(3, execution.summary().getTestsSucceededCount());
        assertEquals(0, execution.summary().getTotalFailureCount());
        assertTrue(execution.registeredNames().containsAll(
                List.of("empty", "long", "[payload] REPLACED_WITH_URL_INJECTION @ /manual")));
        assertFalse(execution.registeredNames().contains("url"));
    }

    @Test
    void bothEmptyParametersKeepAllTests() {
        var execution = launch(MixedFixture.class, "", "", false);

        assertEquals(4, execution.summary().getTestsFoundCount());
        assertEquals(4, execution.summary().getTestsSucceededCount());
        assertEquals(0, execution.summary().getTotalFailureCount());
        assertTrue(execution.registeredNames().containsAll(
                List.of("url", "empty", "long", "[payload] REPLACED_WITH_URL_INJECTION @ /manual")));
    }

    @Test
    void emptyParametersStillRejectUnsupportedReturnTypes() throws Throwable {
        Invocation<List<DynamicTest>> collection = () -> List.of();
        var includeError = assertThrows(IllegalArgumentException.class, () -> extension.interceptTestFactoryMethod(
                collection, null, context("", null)));
        var excludeError = assertThrows(IllegalArgumentException.class, () -> extension.interceptTestFactoryMethod(
                collection, null, context(null, "")));
        assertTrue(includeError.getMessage().contains(INCLUDE_PARAMETER));
        assertTrue(excludeError.getMessage().contains(EXCLUDE_PARAMETER));
        assertTrue(includeError.getMessage().contains("Stream<DynamicTest>"));
        assertTrue(excludeError.getMessage().contains("Stream<DynamicTest>"));
    }

    @Test
    @ResourceLock(Resources.SYSTEM_PROPERTIES)
    void emptyInclusionOverridesSystemPropertyInclusion() {
        String previous = System.getProperty(INCLUDE_PARAMETER);
        System.setProperty(INCLUDE_PARAMETER, "REPLACED_WITH_URL_INJECTION");
        ExecutionResult execution;
        try {
            execution = launch(MixedFixture.class, "", "REPLACED_WITH_LONG_STRING", false);
        } finally {
            if (previous == null) {
                System.clearProperty(INCLUDE_PARAMETER);
            } else {
                System.setProperty(INCLUDE_PARAMETER, previous);
            }
        }

        assertEquals(3, execution.summary().getTestsFoundCount());
        assertEquals(3, execution.summary().getTestsSucceededCount());
        assertEquals(0, execution.summary().getTotalFailureCount());
        assertTrue(execution.registeredNames().containsAll(
                List.of("url", "empty", "[payload] REPLACED_WITH_URL_INJECTION @ /manual")));
        assertFalse(execution.registeredNames().contains("long"));
    }

    @Test
    @ResourceLock(Resources.SYSTEM_PROPERTIES)
    void emptyExclusionOverridesSystemPropertyExclusion() {
        String previous = System.getProperty(EXCLUDE_PARAMETER);
        System.setProperty(EXCLUDE_PARAMETER, "REPLACED_WITH_URL_INJECTION");
        ExecutionResult execution;
        try {
            execution = launch(MixedFixture.class, SELECTION, "", false);
        } finally {
            if (previous == null) {
                System.clearProperty(EXCLUDE_PARAMETER);
            } else {
                System.setProperty(EXCLUDE_PARAMETER, previous);
            }
        }

        assertEquals(2, execution.summary().getTestsFoundCount());
        assertEquals(2, execution.summary().getTestsSucceededCount());
        assertEquals(0, execution.summary().getTotalFailureCount());
        assertTrue(execution.registeredNames().containsAll(List.of("url", "empty")));
    }

    @Test
    void disjointIncludeAndExcludeAreAccepted() {
        var execution = launch(MixedFixture.class, SELECTION, "REPLACED_WITH_NULL,REPLACED_WITH_LONG_STRING", false);

        assertEquals(2, execution.summary().getTestsFoundCount());
        assertEquals(2, execution.summary().getTestsSucceededCount());
        assertEquals(0, execution.summary().getTotalFailureCount());
        assertTrue(execution.registeredNames().containsAll(List.of("url", "empty")));
    }

    @Test
    void overlapMakesSelectedFactoryFailVisibly() {
        var execution = launch(MixedFixture.class, SELECTION, "REPLACED_WITH_EMPTY_STRING", false);

        assertEquals(0, execution.summary().getTestsFoundCount());
        assertEquals(1, execution.summary().getContainersFailedCount());
        assertTrue(execution.summary().getFailures().get(0).getException().getMessage()
                .contains("[REPLACED_WITH_EMPTY_STRING]"));
    }

    @Test
    void factoryFailuresRemainVisible() {
        var execution = launch(FailingFixture.class, SELECTION, false);
        assertEquals(1, execution.summary().getContainersFailedCount());
        assertEquals("factory failed", execution.summary().getFailures().get(0).getException().getMessage());
    }

    private static ExtensionContext context(String configured) throws NoSuchMethodException {
        return context(configured, null);
    }

    private static ExtensionContext context(String include, String exclude) throws NoSuchMethodException {
        ExtensionContext context = mock(ExtensionContext.class);
        when(context.getConfigurationParameter(INCLUDE_PARAMETER)).thenReturn(Optional.ofNullable(include));
        when(context.getConfigurationParameter(EXCLUDE_PARAMETER)).thenReturn(Optional.ofNullable(exclude));
        when(context.getRequiredTestMethod()).thenReturn(MixedFixture.class.getDeclaredMethod("cases"));
        return context;
    }

    private static ExecutionResult launch(Class<?> fixture, String configured, boolean parallel) {
        return launch(fixture, configured, null, parallel);
    }

    private static ExecutionResult launch(Class<?> fixture, String configured, String excluded, boolean parallel) {
        var request = LauncherDiscoveryRequestBuilder.request()
                .selectors(DiscoverySelectors.selectClass(fixture))
                .configurationParameter("junit.jupiter.extensions.autodetection.enabled", "true")
                .configurationParameter("junit.jupiter.execution.parallel.enabled", Boolean.toString(parallel))
                .configurationParameter("junit.jupiter.execution.parallel.mode.default", "concurrent")
                .configurationParameter("junit.jupiter.execution.parallel.config.strategy", "fixed")
                .configurationParameter("junit.jupiter.execution.parallel.config.fixed.parallelism", "2");
        if (configured != null) {
            request.configurationParameter(INCLUDE_PARAMETER, configured);
        }
        if (excluded != null) {
            request.configurationParameter(EXCLUDE_PARAMETER, excluded);
        }
        var summary = new SummaryGeneratingListener();
        List<String> registeredNames = new CopyOnWriteArrayList<>();
        LauncherFactory.create().execute(request.build(), summary, new TestExecutionListener() {
            @Override
            public void dynamicTestRegistered(TestIdentifier testIdentifier) {
                registeredNames.add(testIdentifier.getDisplayName());
            }
        });
        return new ExecutionResult(summary.getSummary(), registeredNames);
    }

    private static DynamicTest marked(String name, FuzzScenario scenario) {
        return DynamicTest.dynamicTest(name, new ScenarioExecutable(scenario, () -> {}));
    }

    private record ExecutionResult(TestExecutionSummary summary, List<String> registeredNames) {
    }

    public static class MixedFixture {
        @TestFactory
        Stream<DynamicTest> cases() {
            return Stream.of(
                    marked("url", FuzzScenario.REPLACED_WITH_URL_INJECTION),
                    marked("empty", FuzzScenario.REPLACED_WITH_EMPTY_STRING),
                    marked("long", FuzzScenario.REPLACED_WITH_LONG_STRING),
                    DynamicTest.dynamicTest("[payload] REPLACED_WITH_URL_INJECTION @ /manual", () -> {})
            );
        }
    }

    public static class FailingFixture {
        @TestFactory
        Stream<DynamicTest> cases() {
            throw new IllegalStateException("factory failed");
        }
    }
}
