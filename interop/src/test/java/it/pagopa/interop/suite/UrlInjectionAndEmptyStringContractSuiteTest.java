package it.pagopa.interop.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import org.junit.platform.suite.api.*;

/* DEV. NOTE 04/12/2026 l'utilità primaria di questa classe è fare da banco di prova per il
* meccanismo descritto in docs/guides/contract/scenario-filtered-suites.md . */
@Suite
@GenerateContractReport
@IncludeEngines("junit-jupiter")
@SelectPackages("it.pagopa.interop.suite.contract")
@IncludeClassNamePatterns(".*\\.(Bff|M2Mv3)[^.]*ContractTest")
@ExcludeTags({"wait_for_qa", "ignore"})
@ConfigurationParameters({
        @ConfigurationParameter(
                key = "contract.fuzz.scenarios.include",
                value = "REPLACED_WITH_URL_INJECTION,REPLACED_WITH_EMPTY_STRING"
        ),
        @ConfigurationParameter(key = "contract.fuzz.scenarios.exclude", value = ""),
        @ConfigurationParameter(key = "junit.jupiter.extensions.autodetection.enabled", value = "true"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "true"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.mode.default", value = "concurrent"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.config.strategy", value = "dynamic")
})
public class UrlInjectionAndEmptyStringContractSuiteTest {
}
