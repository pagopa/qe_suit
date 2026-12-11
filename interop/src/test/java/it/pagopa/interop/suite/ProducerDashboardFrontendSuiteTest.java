package it.pagopa.interop.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import org.junit.platform.suite.api.*;

import static io.cucumber.junit.platform.engine.Constants.*;

@Suite
@GenerateContractReport
@IncludeEngines({"junit-jupiter"})
@SelectPackages("it.pagopa.interop.suite.contract.producer_dashboard")
@ExcludeTags({"wait_for_qa", "ignore"})
public class ProducerDashboardFrontendSuiteTest {
}
