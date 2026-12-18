package it.pagopa.interop.producer_dashboard;

import it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardMapper;
import it.pagopa.interop.common.producer_dashboard.application.DashboardValidator;
import it.pagopa.interop.common.producer_dashboard.domain.DashboardValues;
import it.pagopa.interop.common.producer_dashboard.domain.TimeWindow;
import it.pagopa.interop.generated.openapi.clients.bff.model.Pagination;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerEServiceMonitoringConsumerPurposes;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerEServiceMonitoringConsumerPurposesItem;
import it.pagopa.interop.generated.openapi.clients.bff.model.PurposeVersionState;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static it.pagopa.interop.common.producer_dashboard.domain.DashboardField.PURPOSE_VERSION_CREATED_AT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BffDashboardPurposeVersionCreationTest {
    @Test
    void mapsTheCreationStampAndAllowsAnOmittedStamp() {
        String date = "2026-12-10T09:00:00Z";
        var dated = row().purposeVersionCreatedAt(date);
        var undated = row();
        var response = new ProducerEServiceMonitoringConsumerPurposes()
                .waitingForApprovalPurposes(0)
                .results(List.of(dated, undated))
                .pagination(new Pagination().offset(0).limit(10).totalCount(2));

        var rows = new BffDashboardMapper().consumerPurposes(response).rows();

        assertThat(rows.get(0).get(PURPOSE_VERSION_CREATED_AT)).isEqualTo(Instant.parse(date));
        assertThat(rows.get(1).contains(PURPOSE_VERSION_CREATED_AT)).isTrue();
        assertThat(rows.get(1).get(PURPOSE_VERSION_CREATED_AT)).isNull();
    }

    @Test
    void creationWindowRejectsALaterVersionAndAnAbsentStamp() {
        Instant from = Instant.parse("2026-12-10T09:00:00Z");
        var expected = Map.<it.pagopa.interop.common.producer_dashboard.domain.DashboardField, Object>of(
                PURPOSE_VERSION_CREATED_AT, new TimeWindow(from, from.plusSeconds(5)));
        var validator = new DashboardValidator();

        validator.fields(DashboardValues.of(PURPOSE_VERSION_CREATED_AT, from.plusSeconds(2)), expected);
        assertThatThrownBy(() -> validator.fields(
                DashboardValues.of(PURPOSE_VERSION_CREATED_AT, from.plusSeconds(60)), expected))
                .isInstanceOf(AssertionError.class);
        assertThatThrownBy(() -> validator.fields(
                DashboardValues.of(PURPOSE_VERSION_CREATED_AT, null), expected))
                .isInstanceOf(AssertionError.class);
    }

    private static ProducerEServiceMonitoringConsumerPurposesItem row() {
        return new ProducerEServiceMonitoringConsumerPurposesItem()
                .purposeId(UUID.randomUUID()).title("Finalità").dailyCalls(100L)
                .state(PurposeVersionState.ACTIVE).hasPendingQuotaChange(false);
    }
}
