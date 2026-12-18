package it.pagopa.interop.common.producer_dashboard.domain;


public enum DashboardSection {
    OVERVIEW, ARCHIVING, SATURATION, CONSUMERS, CONSUMER_DETAIL,
    MONITORING, VERSION_ARCHIVING, CONSUMER_SATURATION, ARCHIVING_AGREEMENTS, CONSUMER_PURPOSES;

    public boolean paginated() {
        return this != OVERVIEW && this != MONITORING;
    }
}
