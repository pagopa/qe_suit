package it.pagopa.interop.common.producer_dashboard.domain;

import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.purpose.domain.PurposeVersionState;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record DashboardQuery(DashboardSection section, Tenant producer, UUID eserviceId,
                             UUID descriptorId, UUID consumerId, int offset, int limit,
                             String keyword, String sortBy, List<PurposeVersionState> states,
                             Boolean includeArchived) {
    public DashboardQuery {
        Objects.requireNonNull(section);
        Objects.requireNonNull(producer);
        states = List.copyOf(states);
        if (offset < 0 || limit < 1 || limit > 50) throw new IllegalArgumentException("Invalid dashboard pagination");
    }

    public static DashboardQuery of(DashboardSection section, Tenant producer, UUID eserviceId,
                                    UUID descriptorId, UUID consumerId) {
        return new DashboardQuery(section, producer, eserviceId, descriptorId, consumerId,
                0, 50, null, null, List.of(), null);
    }

    public DashboardQuery withCriteria(int newOffset, int newLimit, String q, String sort,
                                      List<PurposeVersionState> newStates, Boolean archived) {
        return new DashboardQuery(section, producer, eserviceId, descriptorId, consumerId,
                newOffset, newLimit, q, sort, newStates, archived);
    }

    public DashboardQuery withOffset(int newOffset) {
        return withCriteria(newOffset, limit, keyword, sortBy, states, includeArchived);
    }
}
