package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.interop.generated.openapi.clients.bff.model.CompactEServiceLight;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardSaturationItem;

import java.util.UUID;

public class ProducerDashboardSaturationItemMock extends ProducerDashboardSaturationItem {

    public ProducerDashboardSaturationItemMock() {
        eservice(new CompactEServiceLight()
                .id(UUID.fromString("10000000-0000-4000-8000-000000000001"))
                .name("E-service QA"));
        descriptorId(UUID.fromString("20000000-0000-4000-8000-000000000001"));
        version("1");
        activePurposesCount(0);
        approvedDailyCalls(0L);
        dailyCallsTotal(500L);
        percentage(0);
        waitingForApprovalDailyCalls(0L);
    }
}
