package it.pagopa.interop.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.ConfigurationParameters;
import org.junit.platform.suite.api.ExcludeTags;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

@Suite
@GenerateContractReport
@IncludeEngines("junit-jupiter")
@SelectPackages("it.pagopa.interop.suite.contract")
@IncludeTags("work-item:QA-19839")
@ExcludeTags({"wait_for_qa", "ignore"})
@ConfigurationParameters({
        @ConfigurationParameter(key = "contract.fuzz.scenarios.exclude", value = ""),
        @ConfigurationParameter(
                key = "contract.fuzz.scenarios.include",
                value = PersonalDataContractSuiteTest.PII_SCENARIOS
        ),
        @ConfigurationParameter(key = "junit.jupiter.extensions.autodetection.enabled", value = "true")
})
public class PersonalDataContractSuiteTest {
    public static final String PII_SCENARIOS =
            "REPLACED_WITH_EMAIL,REPLACED_WITH_TAX_CODE,REPLACED_WITH_VAT_CODE,REPLACED_WITH_IBAN,"
                    + "REPLACED_WITH_CREDIT_CARD,REPLACED_WITH_PHONE_NUMBER,REPLACED_WITH_CIE,REPLACED_WITH_DRIVER_LICENSE";
}
