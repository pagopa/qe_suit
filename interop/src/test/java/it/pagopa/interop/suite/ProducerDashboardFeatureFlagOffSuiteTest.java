package it.pagopa.interop.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import it.pagopa.interop.suite.contract.WebSideNavContractTest;
import it.pagopa.interop.suite.contract.producer_dashboard.BffProducerDashboardFeatureFlagContractTest;
import it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardFeatureFlagContractTest;
import org.junit.platform.suite.api.*;

/**
 * Runs only the tests that expect the producer dashboard feature flag to be OFF.
 * The flag is forced before the tests are discovered, because
 * {@code @EnabledIfSystemProperty} is evaluated against the JVM system properties.
 */
@Suite
@GenerateContractReport
@IncludeEngines({"junit-jupiter"})
@SelectClasses({
        BffProducerDashboardFeatureFlagContractTest.class,
        WebProducerDashboardFeatureFlagContractTest.class,
        WebSideNavContractTest.class
})
@ExcludeTags({"wait_for_qa", "ignore", "wait_for_fix"})
@ConfigurationParameter(
        key = "junit.jupiter.execution.parallel.enabled",
        value = "true"
)
@ConfigurationParameter(
        key = "junit.jupiter.execution.parallel.mode.default",
        value = "concurrent"
)
@ConfigurationParameter(
        key = "junit.jupiter.execution.parallel.mode.classes.default",
        value = "concurrent"
)
@ConfigurationParameter(
        key = "junit.jupiter.execution.parallel.config.strategy",
        value = "fixed"
)
@ConfigurationParameter(
        key = "junit.jupiter.execution.parallel.config.fixed.parallelism",
        value = "4"
)
@ConfigurationParameter(
        key = "junit.jupiter.execution.parallel.config.fixed.max-pool-size",
        value = "4"
)
public class ProducerDashboardFeatureFlagOffSuiteTest {

    static {
        System.setProperty("qa.producer-dashboard.expected-enabled", "false");
    }
}
