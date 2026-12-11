package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.interop.generated.openapi.clients.bff.model.*;
import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;

import java.util.List;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.*;

public class EmptyDashboardMock extends PopulatedDashboardMock {
    @Override public void configure(ApiMockBuilder mock) {
        mock.baseUrl("${interop.web.mock.bff-base-url:${interop.api.base-url.bff}}");
        mock.on(GET_PRODUCER_DASHBOARD).id("empty-dashboard-metrics")
                .respondWith(new ProducerDashboardMock()
                        .eservices(new ProducerDashboardEservices().total(0).published(0).suspended(0)
                                .archiving(0).archivingSuspended(0))
                        .pendingAgreements(0).waitingForApprovalPurposes(0).activeAgreements(0)
                        .alignment(new ProducerDashboardAlignment().aligned(0)
                                .agreementWithoutPurposes(0).purposesWithoutAgreement(0))
                        .averageActivePurposesPerEService(0.0)).mustBeCalled();
        mock.on(GET_PRODUCER_DASHBOARD_CONSUMERS).query("offset", 0).query("limit", 1)
                .respondWith(new ProducerDashboardConsumersMock().totalConsumers(0).results(List.of())
                        .pagination(new Pagination().offset(0).limit(1).totalCount(0))).mustBeCalled();
        mock.on(GET_PRODUCER_DASHBOARD_SATURATION).query("offset", 0).query("limit", 5)
                .query("sortBy", "PERCENTAGE_DESC")
                .respondWith(new ProducerDashboardSaturationMock()
                        .summary(new ProducerDashboardSaturationSummary().total(0).overThreshold(0).nearThreshold(0))
                        .results(List.of()).pagination(new Pagination().offset(0).limit(5).totalCount(0)))
                .mustBeCalled();
        mock.on(GET_PRODUCER_DASHBOARD_ARCHIVING).query("offset", 0).query("limit", 5)
                .respondWith(new MonitoringArchivingMock()
                        .pagination(new Pagination().offset(0).limit(5).totalCount(0))).mustBeCalled();
    }
}
