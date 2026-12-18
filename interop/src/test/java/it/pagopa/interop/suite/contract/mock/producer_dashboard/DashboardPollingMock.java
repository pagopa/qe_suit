package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_PRODUCER_DASHBOARD;

public class DashboardPollingMock extends PopulatedDashboardMock {

    @Override
    protected void mockDashboardMetrics(ApiMockBuilder mock) {
        mock.on(GET_PRODUCER_DASHBOARD)
                .id("dashboard-metrics")
                .respondWith(dashboardMetrics())
                .thenRespondWith(dashboardMetrics().pendingAgreements(9))
                .mustBeCalled();
    }
    public static final class RecoveryMock extends PopulatedDashboardMock {
        @Override protected void mockDashboardMetrics(ApiMockBuilder mock) {
            mock.on(GET_PRODUCER_DASHBOARD).id("dashboard-metrics")
                    .rawResponse(503, "application/problem+json",
                            "{\"type\":\"about:blank\",\"status\":503,\"title\":\"Service Unavailable\"}"
                                    .getBytes(java.nio.charset.StandardCharsets.UTF_8))
                    .thenRespondWith(dashboardMetrics()).mustBeCalled();
        }
    }
}
