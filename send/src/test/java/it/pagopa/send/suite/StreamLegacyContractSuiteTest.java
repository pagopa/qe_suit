package it.pagopa.send.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import it.pagopa.send.suite.contract.stream.StreamLegacyContractTest;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * Genera il report STREAM dei contract test pn-stream legacy: {@code mvn test -Dtest=StreamLegacyContractSuiteTest}.
 */
@Suite
@GenerateContractReport
@IncludeEngines("junit-jupiter")
@SelectClasses(StreamLegacyContractTest.class)
public class StreamLegacyContractSuiteTest {
}
