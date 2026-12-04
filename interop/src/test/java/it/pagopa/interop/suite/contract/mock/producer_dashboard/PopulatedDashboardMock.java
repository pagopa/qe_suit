package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;
import it.pagopa.infrastructure.suit.mocking.ApiMockScenario;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactEServiceLight;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactOrganization;
import it.pagopa.interop.generated.openapi.clients.bff.model.MonitoringArchivingRow;
import it.pagopa.interop.generated.openapi.clients.bff.model.Pagination;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardAlignment;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardEservices;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardSaturationItem;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerDashboardSaturationSummary;
import it.pagopa.interop.common.kernel.domain.Tenant;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_PRODUCER_DASHBOARD;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_PRODUCER_DASHBOARD_ARCHIVING;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_PRODUCER_DASHBOARD_CONSUMERS;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_PRODUCER_DASHBOARD_SATURATION;

public class PopulatedDashboardMock implements ApiMockScenario {

    public static final ZoneId ROME = ZoneId.of("Europe/Rome");
    public static final LocalDate REFERENCE_DATE = LocalDate.now(ROME);

    @Override
    public void configure(ApiMockBuilder mock) {
        mockDashboardMetrics(mock);
        mockDashboardConsumers(mock);
        mockDashboardSaturation(mock);
        mockDashboardArchiving(mock);
    }

    private void mockDashboardMetrics(ApiMockBuilder mock) {
        var dashboard = new ProducerDashboardMock()
                .eservices(new ProducerDashboardEservices()
                        .total(25)
                        .published(15)
                        .suspended(5)
                        .archiving(3)
                        .archivingSuspended(2))
                .pendingAgreements(7)
                .waitingForApprovalPurposes(12)
                .activeAgreements(40)
                .alignment(new ProducerDashboardAlignment()
                        .aligned(30)
                        .agreementWithoutPurposes(10)
                        .purposesWithoutAgreement(4))
                .averageActivePurposesPerEService(3.2);

        mock.on(GET_PRODUCER_DASHBOARD)
                .id("dashboard-metrics")
                .respondWith(dashboard)
                .mustBeCalled();
    }

    private void mockDashboardConsumers(ApiMockBuilder mock) {
        var consumer = new ProducerDashboardConsumerItemMock()
                .consumer(new CompactOrganization()
                        .id(Tenant.COMUNE_DI_MILANO.getOrganizationId())
                        .name("Comune di Milano"))
                .eservicesCount(3)
                .activePurposesCount(7);

        mock.on(GET_PRODUCER_DASHBOARD_CONSUMERS)
                .id("dashboard-consumers-preview")
                .query("offset", 0)
                .query("limit", 1)
                .respondWith(new ProducerDashboardConsumersMock()
                        .totalConsumers(24)
                        .results(List.of(consumer))
                        .pagination(new Pagination().offset(0).limit(1).totalCount(24)))
                .mustBeCalled();
    }

    private void mockDashboardSaturation(ApiMockBuilder mock) {
        var rows = List.of(
                saturation("Anagrafe", "3", 12, 600, 500, 120, 80),
                saturation("Tributi", "2", 8, 475, 500, 95, 35),
                saturation("Catasto", "3", 6, 400, 500, 80, 20),
                saturation("Protocollo", "4", 4, 250, 500, 50, 0),
                saturation("Pagamenti", "1", 3, 125, 500, 25, 0)
        );

        mock.on(GET_PRODUCER_DASHBOARD_SATURATION)
                .id("dashboard-saturation-preview")
                .query("offset", 0)
                .query("limit", 5)
                .query("sortBy", "PERCENTAGE_DESC")
                .respondWith(new ProducerDashboardSaturationMock()
                        .summary(new ProducerDashboardSaturationSummary()
                                .overThreshold(1).nearThreshold(1).total(25))
                        .results(rows)
                        .pagination(new Pagination().offset(0).limit(5).totalCount(25)))
                .mustBeCalled();
    }

    private void mockDashboardArchiving(ApiMockBuilder mock) {
        var rows = List.of(
                wholeEServiceArchiving("Catasto", 6, 9),
                versionArchiving("Tributi", "2", 5, 15),
                versionArchiving("Toponomastica", "1", 2, 30),
                wholeEServiceArchiving("Edilizia", 3, 45),
                versionArchiving("Archivio", "2", 4, 62)
        );

        for (int limit = rows.size(); limit <= 50; limit++) {
            mock.on(GET_PRODUCER_DASHBOARD_ARCHIVING)
                    .id("dashboard-archiving-limit-" + limit)
                    .query("offset", 0)
                    .query("limit", limit)
                    .respondWith(new MonitoringArchivingMock()
                            .results(rows)
                            .pagination(new Pagination()
                                    .offset(0).limit(limit).totalCount(rows.size())));
        }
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

    private CompactEServiceLight eservice(String name) {
        return new CompactEServiceLight()
                .id(UUID.nameUUIDFromBytes(("eservice:" + name).getBytes(StandardCharsets.UTF_8)))
                .name(name);
    }

    private UUID descriptorId(String name, String version) {
        return UUID.nameUUIDFromBytes(("descriptor:" + name + ":" + version)
                .getBytes(StandardCharsets.UTF_8));
    }

    private String archivableOn(int days) {
        return REFERENCE_DATE.plusDays(days).atTime(12, 0).atZone(ROME).toInstant().toString();
    }
}
