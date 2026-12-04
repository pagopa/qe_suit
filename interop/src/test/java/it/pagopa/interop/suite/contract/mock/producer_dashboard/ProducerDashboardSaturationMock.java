package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.interop.generated.openapi.clients.bff.model.Pagination;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardSaturation;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardSaturationSummary;

import java.util.ArrayList;

public class ProducerDashboardSaturationMock extends ProducerDashboardSaturation {

    public ProducerDashboardSaturationMock() {
        summary(new ProducerDashboardSaturationSummary()
                .overThreshold(0)
                .nearThreshold(0)
                .total(0));
        results(new ArrayList<>());
        pagination(new Pagination().offset(0).limit(5).totalCount(0));
    }
}
