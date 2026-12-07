package it.pagopa.interop.producer_dashboard;

import it.pagopa.interop.common.producer_dashboard.application.DashboardValidator;
import it.pagopa.interop.common.producer_dashboard.domain.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import static it.pagopa.interop.common.producer_dashboard.domain.DashboardField.*;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DashboardValidatorTest {
    private final DashboardValidator validator = new DashboardValidator();
    private final UUID service = UUID.randomUUID();
    private final DashboardValues row = DashboardValues.of(ESERVICE, service, VERSION, "1", APPROVED_CALLS, 250L);
    private final DashboardRowExpectation expected = new DashboardRowExpectation(Map.of(ESERVICE, service, VERSION, "1"), Map.of(APPROVED_CALLS, 250), true);

    @Test
    void acceptsEquivalentNumericTypes() { validator.rows(List.of(row), List.of(expected), true); }

    @Test
    void exactRowsRejectAdditionalResults() {
        var additional = DashboardValues.of(ESERVICE, UUID.randomUUID(), VERSION, "1", APPROVED_CALLS, 0);
        assertThatThrownBy(() -> validator.rows(List.of(row, additional), List.of(expected), true)).isInstanceOf(AssertionError.class);
        validator.rows(List.of(row, additional), List.of(expected), false);
    }

    @Test
    void rejectsDuplicateIdentityAndUnexpectedPresence() {
        assertThatThrownBy(() -> validator.rows(List.of(row, row), List.of(expected), false)).isInstanceOf(AssertionError.class);
        var absent = new DashboardRowExpectation(expected.identity(), Map.of(), false);
        assertThatThrownBy(() -> validator.rows(List.of(row), List.of(absent), false)).isInstanceOf(AssertionError.class);
        validator.rows(List.of(), List.of(absent), false);
    }

    @Test
    void checksDeltaFromIndependentBaseline() {
        validator.deltas(DashboardValues.of(APPROVED_CALLS, 100), DashboardValues.of(APPROVED_CALLS, 250L), Map.of(APPROVED_CALLS, new BigDecimal("150")));
        assertThatThrownBy(() -> validator.deltas(DashboardValues.of(APPROVED_CALLS, 100), DashboardValues.of(APPROVED_CALLS, 250L), Map.of(APPROVED_CALLS, 151))).isInstanceOf(AssertionError.class);
    }
}
