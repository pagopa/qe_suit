package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.interop.generated.openapi.clients.bff.model.Pagination;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardConsumers;

import java.util.ArrayList;

public class ProducerDashboardConsumersMock extends ProducerDashboardConsumers {

    public ProducerDashboardConsumersMock() {
        totalConsumers(0);
        results(new ArrayList<>());
        pagination(new Pagination().offset(0).limit(10).totalCount(0));
    }
}
