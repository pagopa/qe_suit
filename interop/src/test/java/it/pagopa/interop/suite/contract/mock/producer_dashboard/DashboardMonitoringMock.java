package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.generated.openapi.clients.bff.model.*;
import it.pagopa.interop.suite.contract.mock.EServiceDocMock;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.*;

/** Deterministic monitoring fixtures, independent from the overview requests. */
public class DashboardMonitoringMock extends DashboardNavigationMock {

    public static final String SERVICE = "Anagrafe";
    public static final String ESERVICE_ID = eserviceId(SERVICE).toString();
    public static final String DESCRIPTOR_ID = descriptorId(SERVICE, "3").toString();
    public static final String PREVIOUS_DESCRIPTOR_ID = descriptorId(SERVICE, "2").toString();
    public static final String CONSUMER_ID = Tenant.COMUNE_DI_MILANO.getOrganizationId().toString();
    private static final String PUBLISHED_AT = "2026-10-01T10:00:00Z";

    @Override
    public void configure(ApiMockBuilder mock) {
        configureBase(mock);
        descriptorSupport(mock);
        mockMetrics(mock, "3", false);
        mockMonitoringSaturation(mock, "3", 0, 5, "PERCENTAGE_DESC", null, false, true);
        mockArchiving(mock, false);
    }

    protected void configureBase(ApiMockBuilder mock) {
        mock.baseUrl("${interop.web.mock.bff-base-url:${interop.api.base-url.bff}}");
    }

    protected void descriptorSupport(ApiMockBuilder mock) {
        descriptorSupport(mock, Tenant.PAGO_PA, TenantKind.GSP);
    }

    protected void descriptorSupport(ApiMockBuilder mock, Tenant owner, TenantKind ownerKind) {
        var service = eservice(SERVICE);
        var descriptors = monitoringDescriptors();
        var producer = new ProducerDescriptorEServiceProducer()
                .id(owner.getOrganizationId()).tenantKind(ownerKind);
        var eservice = new ProducerDescriptorEService()
                .id(service.getId()).name(service.getName()).description("Anagrafe QA")
                .producer(producer).technology(EServiceTechnology.REST).mode(EServiceMode.DELIVER)
                .riskAnalysis(List.of()).descriptors(descriptors)
                .hasProducerKeychain(false).hasProducerKeychainKeys(false);
        for (var descriptor : descriptors) {
            var details = new ProducerEServiceDescriptor()
                    .id(descriptor.getId()).version(descriptor.getVersion()).state(descriptor.getState())
                    .docs(List.of()).audience(List.of("https://qa.example.invalid"))
                    .voucherLifespan(600).dailyCallsPerConsumer(monitoringDailyCallsPerConsumer(descriptor.getVersion()))
                    .dailyCallsTotal("3".equals(descriptor.getVersion()) ? 650 : 800)
                    .agreementApprovalPolicy(AgreementApprovalPolicy.MANUAL)
                    .eservice(eservice).attributes(new DescriptorAttributes()
                            .certified(List.of()).declared(List.of()).verified(List.of()))
                    .publishedAt(PUBLISHED_AT);
            details.setInterface(new EServiceDocMock());
            mock.on(GET_PRODUCER_ESERVICE_DESCRIPTOR)
                    .id("monitoring-descriptor-" + descriptor.getVersion())
                    .pathParam("eserviceId", service.getId()).pathParam("descriptorId", descriptor.getId())
                    .respondWith(details);
        }
        mock.on(GET_PRODUCER_ESERVICE_DETAILS)
                .id("monitoring-eservice-details").pathParam("eserviceId", service.getId())
                .respondWith(new ProducerEServiceDetails().id(service.getId()).name(service.getName())
                        .description("Anagrafe QA").technology(EServiceTechnology.REST)
                        .mode(EServiceMode.DELIVER).riskAnalysis(List.of())
                        .latestActiveDescriptorId(descriptors.get(0).getId()));
    }

    protected int monitoringDailyCallsPerConsumer(String version) {
        return "3".equals(version) ? 100 : 200;
    }

    protected List<CompactDescriptor> monitoringDescriptors() {
        return List.of(descriptor(SERVICE, "3"),
                descriptor(SERVICE, "2").state(EServiceDescriptorState.ARCHIVING),
                descriptor(SERVICE, "1").state(EServiceDescriptorState.ARCHIVING));
    }

    protected ProducerEServiceMonitoring metrics(String version, boolean empty) {
        var result = new ProducerEServiceMonitoringMock(descriptorId(SERVICE, version));
        var byVersion = new com.fasterxml.jackson.databind.ObjectMapper().convertValue(
                java.util.Map.of("total", empty ? 0 : 28, "versions", List.of(
                        java.util.Map.of("descriptorId", DESCRIPTOR_ID, "version", "3", "consumersCount", empty ? 0 : 25),
                        java.util.Map.of("descriptorId", PREVIOUS_DESCRIPTOR_ID, "version", "2", "consumersCount", empty ? 0 : 2),
                        java.util.Map.of("descriptorId", descriptorId(SERVICE, "1").toString(), "version", "1", "consumersCount", empty ? 0 : 1))),
                ProducerEServiceMonitoringConsumersByVersion.class);
        if (!empty) byVersion.setMedianUpgradeDays(8);
        var byKind = new com.fasterxml.jackson.databind.ObjectMapper().convertValue(
                java.util.Map.of("total", empty ? 0 : 28, "pa", empty ? 0 : 20,
                        "gspScp", empty ? 0 : 5, "private", empty ? 0 : 3),
                ProducerEServiceMonitoringConsumersByKind.class);
        boolean current = "3".equals(version);
        return result.approvedDailyCalls(empty ? 0L : current ? 780L : 400L)
                .dailyCallsTotal(current ? 650L : 800L).percentage(empty ? 0 : current ? 120 : 50)
                .waitingForApprovalNewPurposes(empty ? 0 : current ? 4 : 2)
                .waitingForApprovalQuotaChanges(empty ? 0 : current ? 3 : 1)
                .pendingAgreements(empty ? 0 : 7)
                .consumersByVersion(byVersion).consumersByKind(byKind);
    }

    protected ApiMockBuilder.RuleBuilder metricsRule(ApiMockBuilder mock, String version) {
        return mock.on(GET_PRODUCER_ESERVICE_MONITORING).id("monitoring-metrics-" + version)
                .pathParam("eserviceId", ESERVICE_ID).pathParam("descriptorId", descriptorId(SERVICE, version));
    }

    protected void mockMetrics(ApiMockBuilder mock, String version, boolean empty) {
        metricsRule(mock, version).respondWith(metrics(version, empty)).mustBeCalled();
    }

    protected List<ProducerEServiceMonitoringSaturationItem> monitoringRows(String version) {
        if (!"3".equals(version)) {
            return List.of(saturationRow("Versione precedente A", 150, 300, 200, 1, 0),
                    saturationRow("Versione precedente B", 50, 100, 200, 2, 0));
        }
        var rows = new ArrayList<ProducerEServiceMonitoringSaturationItem>();
        rows.add(new ProducerEServiceMonitoringSaturationItem()
                .consumer(consumerRows().get(0).getConsumer()).activePurposesCount(2)
                .approvedDailyCalls(240L).dailyCallsPerConsumer(200L).percentage(120)
                .waitingForApprovalDailyCalls(30L));
        int[] percentages = {95, 80, 50, 25};
        for (int i = 0; i < percentages.length; i++) {
            rows.add(saturationRow("Ente %02d".formatted(i + 1), percentages[i], percentages[i], 100, 2, i == 0 ? 20 : 0));
        }
        IntStream.rangeClosed(5, 24).forEach(i -> rows.add(saturationRow("Ente %02d".formatted(i),
                29 - i, 29 - i, 100, 1, 0)));
        return rows;
    }

    private ProducerEServiceMonitoringSaturationItem saturationRow(String name, int percent,
            long calls, long threshold, int purposes, long pending) {
        return new ProducerEServiceMonitoringSaturationItem()
                .consumer(new CompactOrganization().id(stableId("consumer:" + name)).name(name))
                .activePurposesCount(purposes).approvedDailyCalls(calls).dailyCallsPerConsumer(threshold)
                .percentage(percent).waitingForApprovalDailyCalls(pending);
    }

    protected List<MonitoringSelectableVersion> otherVersions(String version) {
        return List.of("3", "2", "1").stream().filter(v -> !v.equals(version))
                .map(v -> new MonitoringSelectableVersion().descriptorId(descriptorId(SERVICE, v)).version(v)).toList();
    }

    protected ProducerEServiceMonitoringSaturation monitoringSaturation(String version,
            int offset, int limit, List<ProducerEServiceMonitoringSaturationItem> rows, boolean empty) {
        boolean current = "3".equals(version);
        return new ProducerEServiceMonitoringSaturation().eservice(eservice(SERVICE)).version(version)
                .otherVersions(otherVersions(version)).dailyCallsPerConsumer((long) monitoringDailyCallsPerConsumer(version))
                .dailyCallsTotal(current ? 650L : 800L).customizedQuotaConsumers(empty || !current ? 0 : 1)
                .activeConsumers(empty ? 0 : current ? 25 : 2)
                .results(rows.stream().skip(offset).limit(limit).toList())
                .pagination(new Pagination().offset(offset).limit(limit).totalCount(rows.size()));
    }

    protected void mockMonitoringSaturation(ApiMockBuilder mock, String version, int offset, int limit,
            String sort, String q, boolean empty, boolean required) {
        var all = empty ? List.<ProducerEServiceMonitoringSaturationItem>of() : monitoringRows(version);
        var rows = all.stream().filter(row -> q == null || row.getConsumer().getName().contains(q)).toList();
        if ("PERCENTAGE_ASC".equals(sort)) rows = new java.util.ArrayList<>(rows);
        if ("PERCENTAGE_ASC".equals(sort)) java.util.Collections.reverse(rows);
        var rule = mock.on(GET_PRODUCER_ESERVICE_MONITORING_SATURATION)
                .id("monitoring-saturation-" + version + "-" + offset + "-" + limit + "-" + sort
                        + (q == null ? "" : "-search-" + stableId(q)))
                .pathParam("eserviceId", ESERVICE_ID).pathParam("descriptorId", descriptorId(SERVICE, version))
                .query("offset", offset).query("limit", limit).query("sortBy", sort);
        if (q != null) rule.query("q", q);
        rule.respondWith(monitoringSaturation(version, offset, limit, rows, empty));
        if (required) rule.mustBeCalled();
    }

    protected String archivingDate(int days) {
        return REFERENCE_DATE.plusDays(days).atTime(12, 0).atZone(ROME).toInstant().toString();
    }

    protected void mockArchiving(ApiMockBuilder mock, boolean empty) {
        var rows = empty ? List.<MonitoringArchivingRow>of() : List.of(
                new MonitoringArchivingRowMock().eservice(eservice(SERVICE))
                        .descriptorId(descriptorId(SERVICE, "2")).version("2")
                        .consumersCount(25).archivableOn(archivingDate(15)),
                new MonitoringArchivingRowMock().eservice(eservice(SERVICE))
                        .descriptorId(descriptorId(SERVICE, "1")).version("1")
                        .consumersCount(1).archivableOn(archivingDate(30)));
        mock.on(GET_PRODUCER_ESERVICE_MONITORING_ARCHIVING).id("monitoring-archiving")
                .pathParam("eserviceId", ESERVICE_ID).query("offset", 0).query("limit", 50)
                .respondWith(new MonitoringArchivingMock().results(rows)
                        .pagination(new Pagination().offset(0).limit(50).totalCount(rows.size())))
                .mustBeCalled();
    }

    public static class GroupedVersionsMock extends DashboardMonitoringMock {
        private final int latestVersionConsumers;

        public GroupedVersionsMock() {
            this(2);
        }

        protected GroupedVersionsMock(int latestVersionConsumers) {
            this.latestVersionConsumers = latestVersionConsumers;
        }

        @Override protected List<CompactDescriptor> monitoringDescriptors() {
            var descriptors = new ArrayList<CompactDescriptor>();
            descriptors.add(descriptor(SERVICE, "4"));
            descriptors.addAll(super.monitoringDescriptors());
            return descriptors;
        }

        @Override protected ProducerEServiceMonitoring metrics(String version, boolean empty) {
            var result = super.metrics(version, empty);
            var byVersion = new com.fasterxml.jackson.databind.ObjectMapper().convertValue(
                    java.util.Map.of("total", 28 + latestVersionConsumers, "versions", List.of(
                            java.util.Map.of("descriptorId", descriptorId(SERVICE, "4").toString(), "version", "4", "consumersCount", latestVersionConsumers),
                            java.util.Map.of("descriptorId", DESCRIPTOR_ID, "version", "3", "consumersCount", 25)),
                            "olderVersionsConsumersCount", 3, "medianUpgradeDays", 8),
                    ProducerEServiceMonitoringConsumersByVersion.class);
            var byKind = new com.fasterxml.jackson.databind.ObjectMapper().convertValue(
                    java.util.Map.of("total", 28 + latestVersionConsumers, "pa", 20 + latestVersionConsumers, "gspScp", 5, "private", 3),
                    ProducerEServiceMonitoringConsumersByKind.class);
            return result.consumersByVersion(byVersion).consumersByKind(byKind);
        }
    }

    /** D5: one consumer on the latest version, independent of PIN-11863. */
    public static final class SingleConsumerVersionMock extends GroupedVersionsMock {
        public SingleConsumerVersionMock() {
            super(1);
        }
    }

    /** D3/D7: exactly one pending request of each kind (PIN-11855). */
    public static final class SinglePendingRequestsMock extends DashboardMonitoringMock {
        @Override protected ProducerEServiceMonitoring metrics(String version, boolean empty) {
            var result = super.metrics(version, empty);
            return empty ? result : result.waitingForApprovalQuotaChanges(1).pendingAgreements(1);
        }
    }

    public static final class RecoveryMock extends DashboardMonitoringMock {
        @Override protected void mockMetrics(ApiMockBuilder mock, String version, boolean empty) {
            metricsRule(mock, version).rawResponse(503, "application/problem+json",
                            "{\"type\":\"about:blank\",\"status\":503,\"title\":\"Service Unavailable\"}"
                                    .getBytes(java.nio.charset.StandardCharsets.UTF_8))
                    .thenRespondWith(metrics(version, false)).mustBeCalled();
        }
    }

    public static class EmptyMock extends DashboardMonitoringMock {
        @Override public void configure(ApiMockBuilder mock) {
            configureBase(mock);
            descriptorSupport(mock);
            mockMetrics(mock, "3", true);
            mockMonitoringSaturation(mock, "3", 0, 5, "PERCENTAGE_DESC", null, true, true);
            mockArchiving(mock, true);
        }
    }

    /** PIN-11846: zero consumers and pending requests, with a threshold of one daily call. */
    public static final class SingleDailyCallEmptyMock extends EmptyMock {
        @Override protected int monitoringDailyCallsPerConsumer(String version) {
            return "3".equals(version) ? 1 : super.monitoringDailyCallsPerConsumer(version);
        }
    }

    public static final class FullSaturationPagingMock extends DashboardMonitoringMock {
        @Override public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mockMonitoringSaturation(mock, "3", 0, 10, "PERCENTAGE_ASC", null, false, true);
            mockMonitoringSaturation(mock, "3", 10, 10, "PERCENTAGE_ASC", null, false, true);
            mockMonitoringSaturation(mock, "3", 0, 24, "PERCENTAGE_ASC", null, false, true);
        }
    }

    public static final class PollingMock extends DashboardMonitoringMock {
        @Override protected void mockMetrics(ApiMockBuilder mock, String version, boolean empty) {
            metricsRule(mock, version).respondWith(metrics(version, false))
                    .thenRespondWith(metrics(version, false).pendingAgreements(9)).mustBeCalled();
        }
    }

    public static final class FullSaturationMock extends DashboardMonitoringMock {
        @Override public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mockMonitoringSaturation(mock, "3", 0, 10, "PERCENTAGE_ASC", null, false, true);
        }
    }

    public static final class PendingAgreementsMock extends DashboardMonitoringMock {
        @Override public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mock.on(GET_PRODUCER_AGREEMENTS).id("monitoring-pending-agreements")
                    .query("offset", 0).query("limit", 10).query("eservicesIds", ESERVICE_ID)
                    .query("states", "PENDING")
                    .respondWith(new Agreements().results(agreements(SERVICE, "3", 7, AgreementState.PENDING))
                            .pagination(new Pagination().offset(0).limit(10).totalCount(7))).mustBeCalled();
        }
    }
    public static final class WholeEServiceArchivingMock extends DashboardMonitoringMock {
        @Override protected List<CompactDescriptor> monitoringDescriptors() {
            return super.monitoringDescriptors().stream()
                    .map(value -> value.state(EServiceDescriptorState.ARCHIVING)).toList();
        }

        @Override protected void mockArchiving(ApiMockBuilder mock, boolean empty) {
            var rows = IntStream.rangeClosed(1, 3).mapToObj(index -> {
                String version = String.valueOf(4 - index);
                return new MonitoringArchivingRowMock().eservice(eservice(SERVICE))
                        .descriptorId(descriptorId(SERVICE, version)).version(version)
                        .consumersCount(index).archivableOn(archivingDate(15));
            }).toList();
            mock.on(GET_PRODUCER_ESERVICE_MONITORING_ARCHIVING).id("monitoring-archiving")
                    .pathParam("eserviceId", ESERVICE_ID).query("offset", 0).query("limit", 50)
                    .respondWith(new MonitoringArchivingMock().results(rows)
                            .pagination(new Pagination().offset(0).limit(50).totalCount(3)))
                    .mustBeCalled();
        }
    }

    public static final class PendingPurposeRequestsMock extends DashboardMonitoringMock {
        @Override public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mock.on(GET_PRODUCER_PURPOSES).id("monitoring-pending-purposes")
                    .query("offset", 0).query("limit", 10)
                    .query("eservicesIds", ESERVICE_ID).query("states", "WAITING_FOR_APPROVAL")
                    .respondWith(new Purposes().results(purposes(true))
                            .pagination(new Pagination().offset(0).limit(10).totalCount(10)))
                    .mustBeCalled();
        }
    }

}
