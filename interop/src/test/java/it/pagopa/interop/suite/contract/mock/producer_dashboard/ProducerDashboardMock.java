package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboard;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardAlignment;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardEservices;

public class ProducerDashboardMock extends ProducerDashboard {

    public ProducerDashboardMock() {
        eservices(new ProducerDashboardEservices()
                .total(0)
                .published(0)
                .suspended(0)
                .archiving(0)
                .archivingSuspended(0));
        pendingAgreements(0);
        waitingForApprovalPurposes(0);
        DashboardContractFields.setIfDeclared(this, "activeAgreements", 0);
        DashboardContractFields.setIfDeclared(this, "consumersWithActiveOrSuspendedAgreements", 0);
        alignment(new ProducerDashboardAlignment()
                .aligned(0)
                .agreementWithoutPurposes(0)
                .purposesWithoutAgreement(0));
        averageActivePurposesPerEService(0.0);
    }
}
