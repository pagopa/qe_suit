package it.pagopa.interop.common.producer_dashboard.application;

import it.pagopa.interop.common.producer_dashboard.domain.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;

@Service
public class DashboardValidator {
    public void fields(DashboardValues actual, Map<DashboardField, Object> expected) {
        expected.forEach((field, value) -> {
            Object observed = actual.get(field);
            if (value instanceof TimeWindow window) {
                assertThat(observed).as(field.label()).isInstanceOf(Instant.class);
                assertThat((Instant) observed).as(field.label()).isBetween(window.from(), window.to());
            } else if (value instanceof Number && observed instanceof Number) {
                assertThat(new BigDecimal(observed.toString())).as(field.label())
                        .isEqualByComparingTo(new BigDecimal(value.toString()));
            } else {
                assertThat(observed).as(field.label()).isEqualTo(value);
            }
        });
    }

    public void rows(List<DashboardValues> actual, List<DashboardRowExpectation> expected, boolean exact) {
        List<DashboardValues> unmatched = new ArrayList<>(actual);
        for (DashboardRowExpectation item : expected) {
            List<DashboardValues> matches = actual.stream().filter(row -> matches(row, item.identity())).toList();
            if (!item.present()) {
                assertThat(matches).as("Unexpected dashboard row %s", item.identity()).isEmpty();
                continue;
            }
            assertThat(matches).as("Unique dashboard row %s", item.identity()).hasSize(1);
            fields(matches.get(0), item.fields());
            assertThat(unmatched.remove(matches.get(0))).as("Duplicate expected row %s", item.identity()).isTrue();
        }
        if (exact) assertThat(unmatched).as("Unexpected additional dashboard rows").isEmpty();
    }

    private boolean matches(DashboardValues row, Map<DashboardField, Object> identity) {
        return identity.entrySet().stream().allMatch(entry -> row.contains(entry.getKey()) &&
                Objects.equals(row.get(entry.getKey()), entry.getValue()));
    }

    public void deltas(DashboardValues initial, DashboardValues current, Map<DashboardField, Object> expected) {
        expected.forEach((field, value) -> {
            assertThat(current.get(field)).as(field.label()).isInstanceOf(Number.class);
            assertThat(initial.get(field)).as("Initial " + field.label()).isInstanceOf(Number.class);
            BigDecimal difference = new BigDecimal(current.get(field).toString()).subtract(new BigDecimal(initial.get(field).toString()));
            assertThat(difference).as("Variation of " + field.label()).isEqualByComparingTo(new BigDecimal(value.toString()));
        });
    }
}
