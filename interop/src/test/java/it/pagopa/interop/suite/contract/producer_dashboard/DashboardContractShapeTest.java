package it.pagopa.interop.suite.contract.producer_dashboard;

import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboard;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerEServiceMonitoringConsumerPurposes;
import it.pagopa.interop.suite.contract.mock.producer_dashboard.DashboardContractFields;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardContractShapeTest {
    @Test void distinctConsumersField() {
        assertTrue(DashboardContractFields.declares(ProducerDashboard.class, "consumersWithActiveOrSuspendedAgreements"),
                "P4: the generated BFF contract must expose distinct consumers");
    }
    @Test void pendingPurposesFlag() {
        assertTrue(DashboardContractFields.declares(ProducerEServiceMonitoringConsumerPurposes.class, "hasWaitingForApprovalPurposes"),
                "D11: the generated BFF contract must expose the waiting-for-approval flag");
    }
    @Test void selectableVersions() {
        assertTrue(DashboardContractFields.declares(ProducerEServiceMonitoringConsumerPurposes.class, "otherVersions"),
                "D11: the generated BFF contract must expose the selectable versions");
    }
}
