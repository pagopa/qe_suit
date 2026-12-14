package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;

import it.pagopa.interop.generated.openapi.clients.bff.model.MonitoringArchivingRow;
import it.pagopa.interop.generated.openapi.clients.bff.model.Pagination;

import java.util.stream.IntStream;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_PRODUCER_DASHBOARD_ARCHIVING;

/** The saturation preview remains fixed at five; archiving has its own pagination. */
public abstract class DashboardPaginationMock extends PopulatedDashboardMock {

    @Override
    protected void mockDashboardArchiving(ApiMockBuilder mock) {
        mockArchivingPage(mock, 0, 5);
    }

    protected void mockArchivingPage(ApiMockBuilder mock, int offset, int limit) {
        // Five e-services, each with three archiving versions; fifteen rows, not fifteen e-services.
        var rows = IntStream.rangeClosed(1, 15).mapToObj(index -> {
            String name = "Archiviazione %02d".formatted((index - 1) / 3 + 1);
            String version = String.valueOf((index - 1) % 3 + 1);
            return (MonitoringArchivingRow) new MonitoringArchivingRowMock()
                    .eservice(eservice(name)).descriptorId(descriptorId(name, version)).version(version)
                    .consumersCount(index)
                    .archivableOn(REFERENCE_DATE.plusDays(index).atTime(12, 0).atZone(ROME).toInstant().toString());
        }).toList();
        mock.on(GET_PRODUCER_DASHBOARD_ARCHIVING)
                .id("dashboard-archiving-" + offset + "-" + limit)
                .query("offset", offset).query("limit", limit)
                .respondWith(new MonitoringArchivingMock()
                        .results(rows.stream().skip(offset).limit(limit).toList())
                        .pagination(new Pagination().offset(offset).limit(limit).totalCount(rows.size())))
                .mustBeCalled();
    }

    public static final class TenResultsMock extends DashboardPaginationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mockArchivingPage(mock, 0, 10);
        }
    }

    public static final class FifteenResultsMock extends DashboardPaginationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mockArchivingPage(mock, 0, 15);
        }
    }

    public static final class NextPageMock extends DashboardPaginationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mockArchivingPage(mock, 5, 5);
        }
    }

    public static final class ResetOffsetMock extends DashboardPaginationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mockArchivingPage(mock, 5, 5);
            mockArchivingPage(mock, 0, 10);
        }
    }
}
