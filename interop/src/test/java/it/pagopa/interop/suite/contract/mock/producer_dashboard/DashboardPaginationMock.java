package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;

public abstract class DashboardPaginationMock extends PopulatedDashboardMock {

    public static final class TenResultsMock extends DashboardPaginationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mockSaturationPage(mock, 0, 10);
        }
    }

    public static final class FifteenResultsMock extends DashboardPaginationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mockSaturationPage(mock, 0, 15);
        }
    }

    public static final class NextPageMock extends DashboardPaginationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mockSaturationPage(mock, 5, 5);
        }
    }

    public static final class ResetOffsetMock extends DashboardPaginationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mockSaturationPage(mock, 5, 5);
            mockSaturationPage(mock, 0, 10);
        }
    }
}
