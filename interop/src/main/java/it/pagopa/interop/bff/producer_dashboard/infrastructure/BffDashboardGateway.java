package it.pagopa.interop.bff.producer_dashboard.infrastructure;

import it.pagopa.interop.common.producer_dashboard.application.DashboardGateway;
import it.pagopa.interop.common.producer_dashboard.domain.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BffDashboardGateway implements DashboardGateway {
    private final BffDashboardRestClient client;
    private final BffDashboardMapper mapper;

    @Override
    public boolean supports(it.pagopa.interop.common.kernel.domain.Channel channel) {
        return channel == it.pagopa.interop.common.kernel.domain.Channel.BFF;
    }

    @Override
    public void verify(DashboardQuery query, java.util.function.Consumer<DashboardSnapshot> assertion) {
        org.awaitility.Awaitility.await().pollInSameThread().atMost(java.time.Duration.ofSeconds(45))
                .pollInterval(java.time.Duration.ofSeconds(1)).untilAsserted(() -> assertion.accept(consult(query)));
    }

    @Override
    public DashboardSnapshot consult(DashboardQuery query) {
        return switch (query.section()) {
            case OVERVIEW -> client.overview(query).withoutPolling().assertStatusCode(200).map(mapper::overview).get();
            case ARCHIVING -> client.archiving(query).withoutPolling().assertStatusCode(200).map(mapper::archiving).get();
            case SATURATION -> client.saturation(query).withoutPolling().assertStatusCode(200).map(mapper::saturation).get();
            case CONSUMERS -> client.consumers(query).withoutPolling().assertStatusCode(200).map(mapper::consumers).get();
            case CONSUMER_DETAIL -> client.consumerDetail(query).withoutPolling().assertStatusCode(200).map(mapper::consumerDetail).get();
            case MONITORING -> client.monitoring(query).withoutPolling().assertStatusCode(200).map(mapper::monitoring).get();
            case VERSION_ARCHIVING -> client.versionArchiving(query).withoutPolling().assertStatusCode(200).map(mapper::archiving).get();
            case CONSUMER_SATURATION -> client.consumerSaturation(query).withoutPolling().assertStatusCode(200).map(mapper::consumerSaturation).get();
            case ARCHIVING_AGREEMENTS -> client.archivingAgreements(query).withoutPolling().assertStatusCode(200).map(mapper::archivingAgreements).get();
            case CONSUMER_PURPOSES -> client.consumerPurposes(query).withoutPolling().assertStatusCode(200).map(mapper::consumerPurposes).get();
        };
    }
    @Override
    public DashboardScopeCounts scopeCounts(java.util.UUID producerId) {
        java.util.Set<java.util.UUID> all = new java.util.HashSet<>();
        java.util.Set<java.util.UUID> eligible = new java.util.HashSet<>();
        java.util.Set<java.util.UUID> active = new java.util.HashSet<>();
        final int limit = 50;
        int offset = 0;
        int total;
        do {
            var page = client.producerServices(offset, limit).withoutPolling().assertStatusCode(200).get();
            page.getResults().forEach(service -> {
                all.add(service.getId());
                // A live outgoing producer delegation is outside the Dashboard scope.
                // The BFF service list exposes active producer delegations.
                var delegation = service.getDelegation();
                if (delegation != null && !producerId.equals(delegation.getDelegate().getId())) return;
                var descriptor = service.getActiveDescriptor();
                if (descriptor != null && java.util.Set.of("PUBLISHED", "SUSPENDED", "ARCHIVING", "ARCHIVING_SUSPENDED")
                        .contains(descriptor.getState().getValue())) eligible.add(service.getId());
            });
            total = page.getPagination().getTotalCount();
            offset += limit;
        } while (offset < total);
        offset = 0;
        do {
            var page = client.producerPurposes(offset, limit).withoutPolling().assertStatusCode(200).get();
            page.getResults().stream().filter(purpose -> eligible.contains(purpose.getEservice().getId()))
                    .filter(purpose -> purpose.getVersions().stream().anyMatch(version -> "ACTIVE".equals(version.getState().getValue())))
                    .forEach(purpose -> active.add(purpose.getId()));
            total = page.getPagination().getTotalCount();
            offset += limit;
        } while (offset < total);
        return new DashboardScopeCounts(all.size(), eligible.size(), active.size());
    }
}
