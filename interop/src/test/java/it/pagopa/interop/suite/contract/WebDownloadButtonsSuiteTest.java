package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import org.junit.platform.suite.api.*;

@Suite
@GenerateContractReport
@IncludeEngines({"junit-jupiter"})
@SelectPackages("it.pagopa.interop.suite.contract")
@IncludeTags({"downloadButton"})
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
public class WebDownloadButtonsSuiteTest {
}