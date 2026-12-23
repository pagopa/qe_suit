package it.pagopa.infrastructure.contract.http;

import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

import static it.pagopa.infrastructure.contract.http.ContractScenarioSelectionExtension.EXCLUDE_PARAMETER;
import static it.pagopa.infrastructure.contract.http.ContractScenarioSelectionExtension.INCLUDE_PARAMETER;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
class ContractScenarioSuiteOverrideTest {
    @Test
    void suiteClearsInheritedInclusionAndRetainsExclusion() {
        var result = launch(ClearIncludeSuite.class, "REPLACED_WITH_URL_INJECTION", "REPLACED_WITH_LONG_STRING");

        assertEquals(2, result.summary().getTestsFoundCount());
        assertEquals(2, result.summary().getTestsSucceededCount());
        assertEquals(0, result.summary().getTotalFailureCount());
        assertEquals(List.of("manual", "url"), result.names().stream().sorted().toList());
    }

    @Test
    void suiteClearsInheritedExclusionAndRetainsInclusion() {
        var result = launch(ClearExcludeSuite.class, "REPLACED_WITH_URL_INJECTION", "REPLACED_WITH_URL_INJECTION");

        assertEquals(1, result.summary().getTestsFoundCount());
        assertEquals(1, result.summary().getTestsSucceededCount());
        assertEquals(0, result.summary().getTotalFailureCount());
        assertEquals(List.of("url"), result.names());
    }

    private static ExecutionResult launch(Class<?> suite, String include, String exclude) {
        String oldInclude = System.getProperty(INCLUDE_PARAMETER);
        String oldExclude = System.getProperty(EXCLUDE_PARAMETER);
        try {
            System.setProperty(INCLUDE_PARAMETER, include);
            System.setProperty(EXCLUDE_PARAMETER, exclude);
            var request = LauncherDiscoveryRequestBuilder.request().selectors(selectClass(suite)).build();
            var summary = new SummaryGeneratingListener();
            List<String> names = new CopyOnWriteArrayList<>();
            LauncherFactory.create().execute(request, summary, new TestExecutionListener() {
                @Override
                public void dynamicTestRegistered(TestIdentifier testIdentifier) {
                    names.add(testIdentifier.getDisplayName());
                }
            });
            return new ExecutionResult(summary.getSummary(), names);
        } finally {
            restoreProperty(INCLUDE_PARAMETER, oldInclude);
            restoreProperty(EXCLUDE_PARAMETER, oldExclude);
        }
    }

    private static void restoreProperty(String key, String previous) {
        if (previous == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, previous);
        }
    }

    private record ExecutionResult(TestExecutionSummary summary, List<String> names) {}

    @Suite
    @SelectClasses(Fixture.class)
    @ConfigurationParameter(key = INCLUDE_PARAMETER, value = "")
    @ConfigurationParameter(key = EXCLUDE_PARAMETER, value = "REPLACED_WITH_LONG_STRING")
    @ConfigurationParameter(key = "junit.jupiter.extensions.autodetection.enabled", value = "true")
    public static class ClearIncludeSuite {}

    @Suite
    @SelectClasses(Fixture.class)
    @ConfigurationParameter(key = INCLUDE_PARAMETER, value = "REPLACED_WITH_URL_INJECTION")
    @ConfigurationParameter(key = EXCLUDE_PARAMETER, value = "")
    @ConfigurationParameter(key = "junit.jupiter.extensions.autodetection.enabled", value = "true")
    public static class ClearExcludeSuite {}

    public static class Fixture {
        @TestFactory
        Stream<DynamicTest> cases() {
            return Stream.of(
                    DynamicTest.dynamicTest("url", new ScenarioExecutable(
                            FuzzScenario.REPLACED_WITH_URL_INJECTION, () -> {})),
                    DynamicTest.dynamicTest("long", new ScenarioExecutable(
                            FuzzScenario.REPLACED_WITH_LONG_STRING, () -> {})),
                    DynamicTest.dynamicTest("manual", () -> {})
            );
        }
    }
}
