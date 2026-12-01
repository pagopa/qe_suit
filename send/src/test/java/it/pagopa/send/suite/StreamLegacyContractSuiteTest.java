package it.pagopa.send.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Runner dei contract test pn-stream legacy (v1.0, v2.3-v2.9): esegue le classi del package e genera il
 * report HTML del canale STREAM ({@code contract-report.channels.stream}) in target/contract-test/report.html.
 * <p>
 * Come gli altri runner di contract test, non fa parte del {@code mvn test} di default (richiede rete e
 * api-key): {@code mvn test -Dtest=StreamLegacyContractSuiteTest}.
 */
@Suite
@GenerateContractReport
@IncludeEngines("junit-jupiter")
@SelectPackages("it.pagopa.send.suite.contract.stream.legacy")
public class StreamLegacyContractSuiteTest {
}
