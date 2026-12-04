package it.pagopa.send.suite;

import it.pagopa.infrastructure.reporting.contract.lifecycle.GenerateContractReport;
import it.pagopa.send.suite.authorization.bff.BffCommonAuthorizationContractTest;
import it.pagopa.send.suite.authorization.bff.BffOwnerPgAuthorizationContractTest;
import it.pagopa.send.suite.authorization.bff.BffPtAuthorizationContractTest;
import it.pagopa.send.suite.authorization.bff.BffRecipientAuthorizationContractTest;
import it.pagopa.send.suite.authorization.bff.BffSenderPaAuthorizationContractTest;
import it.pagopa.send.suite.authorization.bff.BffZendeskAuthAuthorizationContractTest;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@GenerateContractReport
@IncludeEngines("junit-jupiter")
@SelectClasses({
        BffOwnerPgAuthorizationContractTest.class,
        BffRecipientAuthorizationContractTest.class,
        BffSenderPaAuthorizationContractTest.class,
        BffCommonAuthorizationContractTest.class,
        BffPtAuthorizationContractTest.class,
        BffZendeskAuthAuthorizationContractTest.class
})
public class BffRoleAuthorizationTest {
}
