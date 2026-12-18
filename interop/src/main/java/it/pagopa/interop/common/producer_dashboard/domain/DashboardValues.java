package it.pagopa.interop.common.producer_dashboard.domain;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public final class DashboardValues {
    private final Map<DashboardField, Object> values;

    private DashboardValues(Map<DashboardField, Object> values) {
        this.values = Collections.unmodifiableMap(new EnumMap<>(values));
    }

    public static DashboardValues of(Object... pairs) {
        if (pairs.length % 2 != 0) throw new IllegalArgumentException("Expected field/value pairs");
        Map<DashboardField, Object> values = new EnumMap<>(DashboardField.class);
        for (int i = 0; i < pairs.length; i += 2) {
            DashboardField field = (DashboardField) pairs[i];
            if (values.containsKey(field)) throw new IllegalArgumentException("Duplicate field: " + field);
            values.put(field, pairs[i + 1]);
        }
        return new DashboardValues(values);
    }

    public Object get(DashboardField field) {
        if (!values.containsKey(field)) throw new IllegalArgumentException("Field not available: " + field);
        return values.get(field);
    }

    public boolean contains(DashboardField field) { return values.containsKey(field); }
    public Map<DashboardField, Object> asMap() { return values; }
}
