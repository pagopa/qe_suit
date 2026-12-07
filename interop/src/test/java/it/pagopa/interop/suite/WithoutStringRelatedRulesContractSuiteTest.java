package it.pagopa.interop.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import org.junit.platform.suite.api.*;

/* Esempio di esclusione selettiva: esegue tutti gli scenari fuzz delle classi BFF e M2M v3
 * tranne quelli elencati. Vedi
 * docs/guides/contract/scenario-filtered-suites.md . */
@Suite
@GenerateContractReport
@IncludeEngines("junit-jupiter")
@SelectPackages("it.pagopa.interop.suite.contract")
@IncludeClassNamePatterns(".*\\.(Bff|M2Mv3)[^.]*ContractTest")
@ExcludeTags({"wait_for_qa", "ignore"})
@ConfigurationParameters({
        @ConfigurationParameter(
                key = "contract.fuzz.scenarios.exclude",
                value = "REPLACED_WITH_EMPTY_STRING,REPLACED_WITH_BLANK_STRING,REPLACED_WITH_LONG_STRING,"
                        + "REPLACED_WITH_SQL_INJECTION,REPLACED_WITH_URL_INJECTION,REPLACED_WITH_XSS"
        ),
        // Sovrascrive eventuali inclusioni fatte al livello di configurazione globale, così che queste non cambino il comportamento di questa suite
        @ConfigurationParameter(key = "contract.fuzz.scenarios.include", value = ""),
        @ConfigurationParameter(key = "junit.jupiter.extensions.autodetection.enabled", value = "true"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "true"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.mode.default", value = "concurrent"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.config.strategy", value = "dynamic")
})
public class WithoutStringRelatedRulesContractSuiteTest {
}
