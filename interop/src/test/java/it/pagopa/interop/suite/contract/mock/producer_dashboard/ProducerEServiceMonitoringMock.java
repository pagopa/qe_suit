package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerEServiceMonitoring;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerEServiceMonitoringConsumersByKind;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerEServiceMonitoringConsumersByVersion;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ProducerEServiceMonitoringMock extends ProducerEServiceMonitoring {

    public ProducerEServiceMonitoringMock() {
        this(PopulatedDashboardMock.descriptorId("Anagrafe", "3"));
    }

    public ProducerEServiceMonitoringMock(UUID descriptorId) {
        approvedDailyCalls(600L);
        dailyCallsTotal(500L);
        percentage(120);
        waitingForApprovalNewPurposes(1);
        waitingForApprovalQuotaChanges(0);
        pendingAgreements(7);
        var mapper = new ObjectMapper();
        consumersByVersion(mapper.convertValue(Map.of("total", 6, "versions", List.of(Map.of(
                "descriptorId", descriptorId.toString(), "version", "3", "consumersCount", 6))),
                ProducerEServiceMonitoringConsumersByVersion.class));
        consumersByKind(mapper.convertValue(Map.of("total", 6, "pa", 6, "gspScp", 0, "private", 0),
                ProducerEServiceMonitoringConsumersByKind.class));
    }
}
