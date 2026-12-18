package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.interop.generated.openapi.clients.bff.model.CompactEServiceLight;
import it.pagopa.interop.generated.openapi.clients.bff.model.MonitoringArchivingRow;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

public class MonitoringArchivingRowMock extends MonitoringArchivingRow {

    public MonitoringArchivingRowMock() {
        eservice(new CompactEServiceLight()
                .id(UUID.fromString("10000000-0000-4000-8000-000000000001"))
                .name("E-service QA"));
        consumersCount(0);
        archivableOn(LocalDate.now(ZoneId.of("Europe/Rome"))
                .plusDays(30).atTime(12, 0).atZone(ZoneId.of("Europe/Rome"))
                .toInstant().toString());
    }
}
