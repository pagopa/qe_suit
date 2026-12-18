package it.pagopa.interop.common.producer_dashboard.domain;

import java.time.Instant;

public record TimeWindow(Instant from, Instant to) {
    public TimeWindow {
        if (from == null || to == null || from.isAfter(to)) throw new IllegalArgumentException("Invalid time window");
    }
}
