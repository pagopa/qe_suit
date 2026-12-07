package it.pagopa.interop.suite;

import org.junit.platform.suite.api.*;
import static io.cucumber.junit.platform.engine.Constants.*;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("feature-expanded")
@ConfigurationParameters({
        @ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "it.pagopa.interop"),
        @ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "@producer-dashboard and not @ignore and not @wait_for_fix and not @awaiting_for_qa"),
        @ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty,json:target/cucumber-reports/producer-dashboard.json,html:target/cucumber-reports/producer-dashboard.html"),
        @ConfigurationParameter(key = "cucumber.execution.parallel.enabled", value = "false")
})
public class ProducerDashboardBackendSuiteTest {
}
