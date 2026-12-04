package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardConsumerItem;
import it.pagopa.interop.suite.contract.mock.CompactOrganizationMock;

public class ProducerDashboardConsumerItemMock extends ProducerDashboardConsumerItem {

    public ProducerDashboardConsumerItemMock() {
        consumer(new CompactOrganizationMock());
        eservicesCount(0);
        activePurposesCount(0);
    }
}
