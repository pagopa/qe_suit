package it.pagopa.interop.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import org.junit.platform.suite.api.*;

import static io.cucumber.junit.platform.engine.Constants.*;

@Suite
@GenerateContractReport
@IncludeEngines({"cucumber", "junit-jupiter"})
@SelectClasspathResource("feature-expanded")
@SelectPackages("it.pagopa.interop.suite.contract")
@ExcludeTags({"wait_for_qa", "wait_for_fix", "ignore"})
@ConfigurationParameters({
        @ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty"),
        @ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "json:target/cucumber-reports/report.json," + "html:target/cucumber-reports/report.html"),
        @ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "it.pagopa.interop"),

        // Jupiter: abilita parallelismo solo quando lancio questa suite
        @ConfigurationParameter(
                key = "junit.jupiter.execution.parallel.enabled",
                value = "true"
        ),

        @ConfigurationParameter(
                key = "junit.jupiter.execution.parallel.mode.default",
                value = "concurrent"
        ),

        @ConfigurationParameter(
                key = "junit.jupiter.execution.parallel.config.strategy",
                value = "dynamic"
        ),

        // Cucumber
        @ConfigurationParameter(
                key = EXECUTION_MODE_FEATURE_PROPERTY_NAME,
                value = "concurrent"
        ),

        // tag cucumber
        @ConfigurationParameter(
                key = FILTER_TAGS_PROPERTY_NAME,
                value = """
                        (@debug-client-assertion-page-ui-flow
                         or @agreement
                         or @metadata-update
                         or @purpose-management
                         or @purpose-template
                         or @eservice-archiving
                         or @private-catalog
                         or @eservice-template-interface
                         or @eservice-template-instance
                         or @eservice-attribute-threshold
                         or @debug-client-assertion-page-ui-behavior
                         or @dev-tools-page-ui-behavior
                         or @purpose-template
                         or @purpose
                         or @error-copy
                         or @aoo-uo-attributes)
                        and not @wait_for_fix
                        and not @awaiting_for_qa
                        and not @ignore
                        """
        )
})
public class NrtStandardSuiteTest {
}
