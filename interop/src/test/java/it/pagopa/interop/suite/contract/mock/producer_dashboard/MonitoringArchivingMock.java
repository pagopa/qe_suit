package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.interop.generated.openapi.clients.bff.model.MonitoringArchiving;
import it.pagopa.interop.generated.openapi.clients.bff.model.Pagination;

import java.util.ArrayList;

public class MonitoringArchivingMock extends MonitoringArchiving {

    public MonitoringArchivingMock() {
        results(new ArrayList<>());
        pagination(new Pagination().offset(0).limit(50).totalCount(0));
    }
}
