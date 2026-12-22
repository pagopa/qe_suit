package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;
import it.pagopa.infrastructure.suit.mocking.ApiMockScenario;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactEServiceLight;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactOrganization;
import it.pagopa.interop.generated.openapi.clients.bff.model.MonitoringArchivingRow;
import it.pagopa.interop.generated.openapi.clients.bff.model.Pagination;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboard;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardAlignment;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardConsumerItem;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardConsumers;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardSaturation;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardEservices;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardSaturationItem;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardSaturationSummary;
import it.pagopa.interop.common.kernel.domain.Tenant;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.UUID;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_PRODUCER_DASHBOARD;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_PRODUCER_DASHBOARD_ARCHIVING;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_PRODUCER_DASHBOARD_CONSUMERS;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_PRODUCER_DASHBOARD_SATURATION;

public class PopulatedDashboardMock implements ApiMockScenario {

    public static final ZoneId ROME = ZoneId.of("Europe/Rome");
    public static final LocalDate REFERENCE_DATE = LocalDate.now(ROME);

    /** P2: one pending agreement, independently of other dashboard metrics (PIN-11848). */
    public static final class SinglePendingAgreementMock extends PopulatedDashboardMock {
        @Override
        protected ProducerDashboard dashboardMetrics() {
            return super.dashboardMetrics().pendingAgreements(1);
        }
    }

    @Override
    public void configure(ApiMockBuilder mock) {
        mock.baseUrl("${interop.web.mock.bff-base-url:${interop.api.base-url.bff}}");
        mockDashboardMetrics(mock);
        forbidDashboardConsumersPreview(mock);
        mockDashboardSaturation(mock);
        mockDashboardArchiving(mock);
    }

    protected ProducerDashboard dashboardMetrics() {
        return new ProducerDashboardMock()
                .eservices(new ProducerDashboardEservices()
                        .total(25)
                        .published(15)
                        .suspended(5)
                        .archiving(3)
                        .archivingSuspended(2))
                .pendingAgreements(7)
                .waitingForApprovalPurposes(12)
                .consumersWithActiveOrSuspendedAgreements(consumerRows().size())
                .alignment(new ProducerDashboardAlignment()
                        .aligned(30)
                        .agreementWithoutPurposes(10)
                        .purposesWithoutAgreement(4))
                .averageActivePurposesPerEService(3.2);
    }

    protected void mockDashboardMetrics(ApiMockBuilder mock) {
        mock.on(GET_PRODUCER_DASHBOARD)
                .id("dashboard-metrics")
                .respondWith(dashboardMetrics())
                .mustBeCalled();
    }

    protected List<ProducerDashboardConsumerItem> consumerRows() {
        var rows = new ArrayList<ProducerDashboardConsumerItem>();
        rows.add(new ProducerDashboardConsumerItemMock()
                .consumer(new CompactOrganization()
                        .id(Tenant.COMUNE_DI_MILANO.getOrganizationId())
                        .name("Comune di Milano"))
                .eservicesCount(3)
                .activePurposesCount(7));
        IntStream.rangeClosed(1, 23).forEach(i -> {
            String name = "Ente %02d".formatted(i);
            rows.add(new ProducerDashboardConsumerItemMock()
                    .consumer(new CompactOrganization().id(stableId("consumer:" + name)).name(name))
                    .eservicesCount(i <= 18 ? 2 : 1)
                    .activePurposesCount(i == 3 ? 0 : i <= 4 ? 4 : 3));
        });
        return rows;
    }

    protected ProducerDashboardConsumers consumersResponse(int offset, int limit) {
        var rows = consumerRows();
        return new ProducerDashboardConsumersMock()
                .totalConsumers(rows.size())
                .results(page(rows, offset, limit))
                .pagination(new Pagination().offset(offset).limit(limit).totalCount(rows.size()));
    }

    /** PIN-11827: P4 reads the count from the metrics response, not a list preview. */
    protected void forbidDashboardConsumersPreview(ApiMockBuilder mock) {
        mock.on(GET_PRODUCER_DASHBOARD_CONSUMERS)
                .id("dashboard-consumers-preview-removed")
                .query("offset", 0)
                .query("limit", 1)
                .mustNotBeCalled();
    }

    protected List<ProducerDashboardSaturationItem> saturationRows() {
        var rows = new ArrayList<>(List.of(
                saturation("Anagrafe", "3", 12, 600, 500, 120, 80),
                saturation("Tributi", "2", 8, 475, 500, 95, 35),
                saturation("Catasto", "3", 6, 400, 500, 80, 20),
                saturation("Protocollo", "4", 4, 250, 500, 50, 0),
                saturation("Pagamenti", "1", 3, 125, 500, 25, 0)
        ));
        IntStream.rangeClosed(1, 20).forEach(i -> {
            int percentage = 25 - i;
            rows.add(saturation("Servizio %02d".formatted(i), "1",
                    i <= 7 ? 3 : 2, percentage * 5L, 500, percentage, 0));
        });
        return rows;
    }

    protected ProducerDashboardSaturation saturationResponse(int offset, int limit) {
        var rows = saturationRows();
        return new ProducerDashboardSaturationMock()
                .summary(new ProducerDashboardSaturationSummary()
                        .overThreshold(1).nearThreshold(1).total(rows.size()))
                .results(page(rows, offset, limit))
                .pagination(new Pagination().offset(offset).limit(limit).totalCount(rows.size()));
    }

    protected void mockDashboardSaturation(ApiMockBuilder mock) {
        mockSaturationPage(mock, 0, 5);
    }

    protected void mockSaturationPage(ApiMockBuilder mock, int offset, int limit) {
        mock.on(GET_PRODUCER_DASHBOARD_SATURATION)
                .id("dashboard-saturation-" + offset + "-" + limit)
                .query("offset", offset)
                .query("limit", limit)
                .query("sortBy", "PERCENTAGE_DESC")
                .respondWith(saturationResponse(offset, limit))
                .mustBeCalled();
    }

    private static <T> List<T> page(List<T> rows, int offset, int limit) {
        return rows.stream().skip(offset).limit(limit).toList();
    }

    protected void mockDashboardArchiving(ApiMockBuilder mock) {
        var rows = List.of(
                wholeEServiceArchiving("Catasto", 6, 9),
                versionArchiving("Tributi", "2", 5, 15),
                versionArchiving("Toponomastica", "1", 2, 30),
                wholeEServiceArchiving("Edilizia", 3, 45),
                versionArchiving("Archivio", "2", 4, 62)
        );

        int limit = 5;
        mock.on(GET_PRODUCER_DASHBOARD_ARCHIVING)
                .id("dashboard-archiving")
                .query("offset", 0)
                .query("limit", limit)
                .respondWith(new MonitoringArchivingMock()
                        .results(rows)
                        .pagination(new Pagination()
                                .offset(0).limit(limit).totalCount(rows.size())))
                .mustBeCalled();
    }

    private ProducerDashboardSaturationItem saturation(
            String name, String version, int purposes, long approvedCalls,
            long totalCalls, int percentage, long pendingCalls) {
        return new ProducerDashboardSaturationItemMock()
                .eservice(eservice(name))
                .descriptorId(descriptorId(name, version))
                .version(version)
                .activePurposesCount(purposes)
                .approvedDailyCalls(approvedCalls)
                .dailyCallsTotal(totalCalls)
                .percentage(percentage)
                .waitingForApprovalDailyCalls(pendingCalls);
    }

    private MonitoringArchivingRow wholeEServiceArchiving(
            String name, int consumers, int days) {
        return new MonitoringArchivingRowMock()
                .eservice(eservice(name))
                .consumersCount(consumers)
                .archivableOn(archivableOn(days));
    }

    private MonitoringArchivingRow versionArchiving(
            String name, String version, int consumers, int days) {
        return wholeEServiceArchiving(name, consumers, days)
                .descriptorId(descriptorId(name, version))
                .version(version);
    }

    protected CompactEServiceLight eservice(String name) {
        return new CompactEServiceLight().id(eserviceId(name)).name(name);
    }

    public static UUID eserviceId(String name) {
        return stableId("eservice:" + name);
    }

    public static UUID descriptorId(String name, String version) {
        return stableId("descriptor:" + name + ":" + version);
    }

    protected static UUID stableId(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }

    private String archivableOn(int days) {
        return REFERENCE_DATE.plusDays(days).atTime(12, 0).atZone(ROME).toInstant().toString();
    }
}
