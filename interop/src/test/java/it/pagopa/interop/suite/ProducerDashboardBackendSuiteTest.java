package it.pagopa.interop.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import it.pagopa.interop.suite.contract.producer_dashboard.BffProducerDashboardAuthorizationContractTest;
import it.pagopa.interop.suite.contract.producer_dashboard.BffProducerDashboardContractTest;
import org.junit.platform.suite.api.*;
import static io.cucumber.junit.platform.engine.Constants.*;

@Suite
@GenerateContractReport
@IncludeEngines({"cucumber", "junit-jupiter"})
@SelectClasses({
        BffProducerDashboardContractTest.class,
        BffProducerDashboardAuthorizationContractTest.class
})
@IncludeTags("producer-dashboard")
@ExcludeTags({"wait_for_qa", "ignore", "wait_for_fix", "awaiting_for_qa"})
@SelectClasspathResource("feature-expanded")
@ConfigurationParameters({
        @ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "it.pagopa.interop"),
        @ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "@producer-dashboard and not @ignore and not @wait_for_fix and not @awaiting_for_qa"),
        @ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty,json:target/cucumber-reports/producer-dashboard.json,html:target/cucumber-reports/producer-dashboard.html"),
        @ConfigurationParameter(key = "cucumber.execution.parallel.enabled", value = "true")
})
public class ProducerDashboardBackendSuiteTest {
}
