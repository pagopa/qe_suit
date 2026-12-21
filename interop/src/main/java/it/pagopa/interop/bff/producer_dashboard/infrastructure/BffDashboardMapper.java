package it.pagopa.interop.bff.producer_dashboard.infrastructure;

import it.pagopa.interop.generated.openapi.clients.bff.model.*;
import it.pagopa.interop.common.producer_dashboard.domain.*;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import static it.pagopa.interop.common.producer_dashboard.domain.DashboardField.*;
import static it.pagopa.interop.common.producer_dashboard.domain.DashboardValues.of;

@Component
public class BffDashboardMapper {
    public DashboardSnapshot overview(ProducerDashboard dto) {
        var es = dto.getEservices();
        var alignment = dto.getAlignment();
        return DashboardSnapshot.metrics(of(ESERVICES_TOTAL, es.getTotal(), ESERVICES_ACTIVE, es.getPublished(),
                ESERVICES_SUSPENDED, es.getSuspended(), ESERVICES_ARCHIVING, es.getArchiving(),
                ESERVICES_ARCHIVING_SUSPENDED, es.getArchivingSuspended(), PENDING_AGREEMENTS, dto.getPendingAgreements(),
                PENDING_PURPOSES, dto.getWaitingForApprovalPurposes(), CONSUMERS_WITH_ACTIVE_OR_SUSPENDED_AGREEMENTS, dto.getConsumersWithActiveOrSuspendedAgreements(),
                ALIGNED, alignment.getAligned(), AGREEMENT_WITHOUT_PURPOSES, alignment.getAgreementWithoutPurposes(),
                PURPOSES_WITHOUT_AGREEMENT, alignment.getPurposesWithoutAgreement(), AVERAGE_PURPOSES, dto.getAverageActivePurposesPerEService()));
    }

    public DashboardSnapshot archiving(MonitoringArchiving dto) {
        return page(of(), dto.getResults().stream().map(row -> of(ESERVICE, row.getEservice().getId(),
                VERSION, row.getVersion() == null ? "tutte le versioni" : row.getVersion(),
                CONSUMERS_COUNT, row.getConsumersCount(), ARCHIVING_DATE, instant(row.getArchivableOn()))).toList(), dto.getPagination());
    }

    public DashboardSnapshot saturation(ProducerDashboardSaturation dto) {
        var summary = dto.getSummary();
        return page(of(OVER_THRESHOLD, summary.getOverThreshold(), NEAR_THRESHOLD, summary.getNearThreshold(),
                TOTAL_VERSIONS, summary.getTotal()), dto.getResults().stream().map(row -> of(
                ESERVICE, row.getEservice().getId(), VERSION, row.getVersion(), COUNTED_PURPOSES, row.getActivePurposesCount(),
                APPROVED_CALLS, row.getApprovedDailyCalls(), TOTAL_CALLS, row.getDailyCallsTotal(),
                PERCENTAGE, row.getPercentage(), PENDING_CALLS, row.getWaitingForApprovalDailyCalls())).toList(), dto.getPagination());
    }

    public DashboardSnapshot consumers(ProducerDashboardConsumers dto) {
        return page(of(CONSUMERS_TOTAL, dto.getTotalConsumers()), dto.getResults().stream().map(row -> of(
                CONSUMER, row.getConsumer().getId(), ESERVICES_COUNT, row.getEservicesCount(),
                COUNTED_PURPOSES_COUNT, row.getActivePurposesCount())).toList(), dto.getPagination());
    }

    public DashboardSnapshot consumerDetail(ProducerDashboardConsumer dto) {
        return page(of(CONSUMER, dto.getConsumer() == null ? null : dto.getConsumer().getId(),
                CONSUMED_ESERVICES, dto.getEservicesCount()), dto.getResults().stream().map(row -> of(
                ESERVICE, row.getEservice().getId(), VERSION, row.getVersion(), AGREEMENT, row.getAgreement().getId(),
                AGREEMENT_STATE, row.getAgreement().getState().getValue(), COUNTED_PURPOSES, row.getActivePurposesCount(),
                APPROVED_CALLS, row.getApprovedDailyCalls())).toList(), dto.getPagination());
    }

    public DashboardSnapshot monitoring(ProducerEServiceMonitoring dto) {
        var versions = dto.getConsumersByVersion();
        var kinds = dto.getConsumersByKind();
        List<DashboardValues> distribution = new ArrayList<>(versions.getVersions().stream().map(row ->
                of(VERSION, row.getVersion(), CONSUMERS_COUNT, row.getConsumersCount())).toList());
        if (versions.getOlderVersionsConsumersCount() != null) distribution.add(of(VERSION, "versioni precedenti",
                CONSUMERS_COUNT, versions.getOlderVersionsConsumersCount()));
        return new DashboardSnapshot(of(APPROVED_CALLS, dto.getApprovedDailyCalls(), TOTAL_CALLS, dto.getDailyCallsTotal(),
                PERCENTAGE, dto.getPercentage(), NEW_PURPOSES, dto.getWaitingForApprovalNewPurposes(),
                QUOTA_CHANGES, dto.getWaitingForApprovalQuotaChanges(), ACTIVE_CONSUMERS, versions.getTotal(),
                MEDIAN_UPGRADE, versions.getMedianUpgradeDays(), BY_KIND_TOTAL, kinds.getTotal(), BY_KIND_PA, kinds.getPa(),
                BY_KIND_GSP, kinds.getGspScp(), BY_KIND_PRIVATE, kinds.getPrivate(), PENDING_AGREEMENTS, dto.getPendingAgreements()),
                List.of(), null, null, null, List.of(), distribution);
    }

    public DashboardSnapshot consumerSaturation(ProducerEServiceMonitoringSaturation dto) {
        var rows = dto.getResults().stream().map(row -> of(CONSUMER, row.getConsumer().getId(),
                COUNTED_PURPOSES, row.getActivePurposesCount(), APPROVED_CALLS, row.getApprovedDailyCalls(),
                CONSUMER_LIMIT, row.getDailyCallsPerConsumer(), PERCENTAGE, row.getPercentage(),
                PENDING_CALLS, row.getWaitingForApprovalDailyCalls())).toList();
        return page(of(SELECTED_VERSION, dto.getVersion(), TOTAL_THRESHOLD, dto.getDailyCallsTotal(), CONSUMER_THRESHOLD, dto.getDailyCallsPerConsumer(),
                ACTIVE_CONSUMERS, dto.getActiveConsumers(), CUSTOM_QUOTA_CONSUMERS, dto.getCustomizedQuotaConsumers()),
                rows, dto.getPagination(), dto.getOtherVersions().stream().map(MonitoringSelectableVersion::getVersion).toList());
    }

    public DashboardSnapshot archivingAgreements(ProducerEServiceMonitoringArchivingAgreements dto) {
        return page(of(SELECTED_VERSION, dto.getVersion(), ARCHIVING_DATE, instant(dto.getArchivableOn()), OTHER_VERSIONS_COUNT, dto.getOtherVersions().size()),
                dto.getResults().stream().map(row -> of(AGREEMENT, row.getAgreement().getId(), CONSUMER, row.getConsumer().getId(),
                        AGREEMENT_STATE, row.getAgreement().getState().getValue(), SUBMITTED_AT, instant(row.getSubmittedAt()))).toList(),
                dto.getPagination(), dto.getOtherVersions().stream().map(MonitoringSelectableVersion::getVersion).toList());
    }

    public DashboardSnapshot consumerPurposes(ProducerEServiceMonitoringConsumerPurposes dto) {
        return page(of(SELECTED_VERSION, dto.getVersion(), CONSUMER, dto.getConsumer() == null ? null : dto.getConsumer().getId(),
                CONSUMER_LIMIT, dto.getDailyCallsPerConsumer(), APPROVED_CALLS, dto.getApprovedDailyCalls(),
                PERCENTAGE, dto.getPercentage(), ATTRIBUTE, dto.getCustomizedByAttribute() == null ? null : dto.getCustomizedByAttribute().getId(),
                APPROVAL_WARNING, dto.getWaitingForApprovalPurposes() > 0),
                dto.getResults().stream().map(row -> of(PURPOSE, row.getPurposeId(), PURPOSE_STATE, row.getState().getValue(),
                        DAILY_CALLS, row.getDailyCalls(), PENDING_QUOTA_CHANGE, row.getHasPendingQuotaChange(),
                        PURPOSE_VERSION_CREATED_AT, instant(row.getPurposeVersionCreatedAt()))).toList(), dto.getPagination());
    }

    private DashboardSnapshot page(DashboardValues metrics, List<DashboardValues> rows, Pagination p) {
        return page(metrics, rows, p, List.of());
    }

    private DashboardSnapshot page(DashboardValues metrics, List<DashboardValues> rows, Pagination p, List<String> versions) {
        return new DashboardSnapshot(metrics, rows, p.getOffset(), p.getLimit(), p.getTotalCount(), versions, List.of());
    }

    private static Instant instant(String value) { return value == null ? null : Instant.parse(value); }
}
