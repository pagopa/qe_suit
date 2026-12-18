package it.pagopa.interop.common.producer_dashboard.domain;

import java.util.List;
import java.util.Objects;

public record DashboardSnapshot(DashboardValues indicators, List<DashboardValues> rows,
                                Integer offset, Integer limit, Integer totalCount,
                                List<String> otherVersions, List<DashboardValues> distribution) {
    public DashboardSnapshot {
        Objects.requireNonNull(indicators);
        rows = List.copyOf(rows);
        otherVersions = List.copyOf(otherVersions);
        distribution = List.copyOf(distribution);
    }

    public static DashboardSnapshot metrics(DashboardValues indicators) {
        return new DashboardSnapshot(indicators, List.of(), null, null, null, List.of(), List.of());
    }
}
