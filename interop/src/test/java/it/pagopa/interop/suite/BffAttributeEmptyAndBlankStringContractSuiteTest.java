package it.pagopa.interop.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import it.pagopa.interop.suite.contract.BffCertifiedAttributeContractTest;
import it.pagopa.interop.suite.contract.BffCertifiedDiscreteAttributeContractTest;
import it.pagopa.interop.suite.contract.BffDeclaredAttributeContractTest;
import it.pagopa.interop.suite.contract.BffVerifiedAttributeContractTest;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.ConfigurationParameters;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@GenerateContractReport
@IncludeEngines("junit-jupiter")
@SelectClasses({
        BffCertifiedAttributeContractTest.class,
        BffCertifiedDiscreteAttributeContractTest.class,
        BffDeclaredAttributeContractTest.class,
        BffVerifiedAttributeContractTest.class
})
@ConfigurationParameters({
        @ConfigurationParameter(
                key = "contract.fuzz.scenarios.include",
                value = "REPLACED_WITH_EMPTY_STRING,REPLACED_WITH_BLANK_STRING"
        ),
        @ConfigurationParameter(key = "contract.fuzz.scenarios.exclude", value = ""),
        @ConfigurationParameter(key = "junit.jupiter.extensions.autodetection.enabled", value = "true")
})
// DEV. NOTE 14/12/2026: utile per il bug validation di https://pagopa.atlassian.net/jira/browse/PIN-10918.
// Al tendere, potrà eventualmente essere rimosso.
public class BffAttributeEmptyAndBlankStringContractSuiteTest {
}
