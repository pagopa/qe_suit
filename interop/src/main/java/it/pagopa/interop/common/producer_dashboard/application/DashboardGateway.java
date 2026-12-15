package it.pagopa.interop.common.producer_dashboard.application;

import it.pagopa.interop.common.producer_dashboard.domain.DashboardQuery;
import it.pagopa.interop.common.producer_dashboard.domain.DashboardSnapshot;

public interface DashboardGateway extends org.springframework.plugin.core.Plugin<it.pagopa.interop.common.kernel.domain.Channel> {
    DashboardSnapshot consult(DashboardQuery query);
    it.pagopa.interop.common.producer_dashboard.domain.DashboardScopeCounts scopeCounts(java.util.UUID producerId);
    void verify(DashboardQuery query, java.util.function.Consumer<DashboardSnapshot> assertion);
}
