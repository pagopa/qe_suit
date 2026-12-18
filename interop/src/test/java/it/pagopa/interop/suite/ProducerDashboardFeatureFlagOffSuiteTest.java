package it.pagopa.interop.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import it.pagopa.interop.suite.contract.WebSideNavContractTest;
import it.pagopa.interop.suite.contract.producer_dashboard.BffProducerDashboardFeatureFlagContractTest;
import it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardFeatureFlagContractTest;
import org.junit.platform.suite.api.ExcludeTags;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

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
public class ProducerDashboardFeatureFlagOffSuiteTest {

    static {
        System.setProperty("qa.producer-dashboard.expected-enabled", "false");
    }
}
