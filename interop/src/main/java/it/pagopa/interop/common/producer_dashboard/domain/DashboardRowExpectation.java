package it.pagopa.interop.common.producer_dashboard.domain;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record DashboardRowExpectation(Map<DashboardField, Object> identity,
                                      Map<DashboardField, Object> fields, boolean present) {
    public DashboardRowExpectation {
        if (identity.isEmpty()) throw new IllegalArgumentException("Expected row identity cannot be empty");
        identity = Collections.unmodifiableMap(new LinkedHashMap<>(identity));
        fields = Collections.unmodifiableMap(new LinkedHashMap<>(fields));
    }
}
