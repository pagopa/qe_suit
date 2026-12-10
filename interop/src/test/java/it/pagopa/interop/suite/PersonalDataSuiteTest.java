package it.pagopa.interop.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.ConfigurationParameters;
import org.junit.platform.suite.api.ExcludeTags;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.EXECUTION_MODE_FEATURE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * Runs all personal-data tests: the Cucumber scenarios and the contract-test factories tagged
 * {@code work-item:QA-19839}. In the factories only the personal-data scenarios are kept.
 * Use {@link PersonalDataContractSuiteTest} to run the contract tests alone.
 */
@Suite
@GenerateContractReport
@IncludeEngines({"cucumber", "junit-jupiter"})
@SelectClasspathResource("feature-expanded")
@SelectPackages("it.pagopa.interop.suite.contract")
@IncludeTags("work-item:QA-19839")
@ExcludeTags({"ignore"})
@ConfigurationParameters({
        @ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty"),
        @ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "json:target/cucumber-reports/dpia-report.json," + "html:target/cucumber-reports/dpia-report.html"),
        @ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "it.pagopa.interop"),

        @ConfigurationParameter(key = "contract.fuzz.scenarios.exclude", value = ""),
        @ConfigurationParameter(
                key = "contract.fuzz.scenarios.include",
                value = PersonalDataContractSuiteTest.PII_SCENARIOS
        ),

        // Jupiter: abilita parallelismo solo quando lancio questa suite
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "true"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.mode.default", value = "concurrent"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.config.strategy", value = "dynamic"),

        // Cucumber
        @ConfigurationParameter(key = EXECUTION_MODE_FEATURE_PROPERTY_NAME, value = "concurrent")
})
public class PersonalDataSuiteTest {
}
