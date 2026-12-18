package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;
import it.pagopa.infrastructure.suit.mocking.OperationMetadata;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.generated.openapi.clients.bff.model.*;
import it.pagopa.interop.suite.contract.mock.CompactAgreementMock;
import it.pagopa.interop.suite.contract.mock.CompactDescriptorMock;
import it.pagopa.interop.suite.contract.mock.CompactOrganizationMock;

import java.util.List;
import java.util.stream.IntStream;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.*;

public abstract class DashboardNavigationMock extends PopulatedDashboardMock {

    private static final int LIST_LIMIT = 10;
    protected static final int DESTINATION_LIMIT = 12;
    private static final String PUBLISHED_AT = "2026-10-01T10:00:00Z";

    public static final class EServicesMock extends DashboardNavigationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            var rows = saturationRows().stream().limit(DESTINATION_LIMIT)
                    .map(row -> new ProducerEService()
                            .id(row.getEservice().getId()).name(row.getEservice().getName())
                            .mode(EServiceMode.DELIVER).isTemplateInstance(false)
                            .activeDescriptor(new CompactProducerDescriptor()
                                    .id(row.getDescriptorId()).version(row.getVersion())
                                    .state(EServiceDescriptorState.PUBLISHED)
                                    .audience(List.of("https://qa.example.invalid"))))
                    .toList();
            mock.on(GET_PRODUCER_ESERVICES)
                    .id("destination-eservices")
                    .query("offset", 0).query("limit", DESTINATION_LIMIT)
                    .respondWith(new ProducerEServices().results(rows)
                            .pagination(destinationPagination(25)))
                    .mustBeCalled();
        }
    }

    public static final class PendingAgreementsMock extends DashboardNavigationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mock.on(GET_PRODUCER_AGREEMENTS)
                    .id("destination-pending-agreements")
                    .query("offset", 0).query("limit", LIST_LIMIT)
                    .query("states", "PENDING")
                    .respondWith(new Agreements().results(agreements("Anagrafe", "3", 7, AgreementState.PENDING))
                            .pagination(pagination(7)))
                    .mustBeCalled();
        }
    }

    public static final class PendingPurposesMock extends DashboardNavigationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mock.on(GET_PRODUCER_PURPOSES)
                    .id("destination-pending-purposes")
                    .query("offset", 0).query("limit", LIST_LIMIT)
                    .query("states", "WAITING_FOR_APPROVAL")
                    .respondWith(new Purposes().results(purposes(true, LIST_LIMIT))
                            .pagination(pagination(12)))
                    .mustBeCalled();
        }
    }

    /** PIN-11823: a coherent response whose total exceeds one page. */
    public static final class PendingAgreementCountMock extends DashboardNavigationMock {
        @Override protected ProducerDashboard dashboardMetrics() {
            return super.dashboardMetrics().pendingAgreements(17);
        }

        @Override public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            var rows = agreements("Anagrafe", "3", 17, AgreementState.PENDING);
            mock.on(GET_PRODUCER_AGREEMENTS)
                    .id("destination-agreements-count")
                    .query("offset", 0).query("limit", LIST_LIMIT).query("states", "PENDING")
                    .respondWith(new Agreements().results(rows.stream().limit(LIST_LIMIT).toList())
                            .pagination(pagination(rows.size())))
                    .mustBeCalled();
        }
    }

    /** PIN-11823: presentation only; PIN-11843 remains covered by the strict navigation mock. */
    public static final class PendingPurposeCountMock extends DashboardNavigationMock {
        @Override public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            var rows = purposes(true, 12);
            var response = new Purposes().results(rows.stream().limit(LIST_LIMIT).toList())
                    .pagination(pagination(rows.size()));
            mock.on(GET_PRODUCER_PURPOSES)
                    .id("destination-purposes-count")
                    .query("offset", 0).query("limit", LIST_LIMIT)
                    .query("states", "WAITING_FOR_APPROVAL")
                    .respondWith(response);

            // Match the known PIN-11843 variant locally, not in the strict contract test.
            var operation = GET_PRODUCER_PURPOSES.metadata();
            var parameters = new java.util.ArrayList<>(operation.parameters());
            if (parameters.stream().noneMatch(p -> p.in().equals("query") && p.name().equals("producersIds"))) {
                parameters.add(new OperationMetadata.Parameter("producersIds", "query", false,
                        "form", true, false, true,
                        "{\"type\":\"array\",\"items\":{\"type\":\"string\",\"format\":\"uuid\"}}"));
            }
            var legacyOperation = new OperationMetadata(operation.operationId(), operation.method(),
                    operation.path(), parameters, operation.responses());
            mock.on(() -> legacyOperation)
                    .id("destination-purposes-count-legacy-query")
                    .query("offset", 0).query("limit", LIST_LIMIT)
                    .query("states", "WAITING_FOR_APPROVAL")
                    .query("producersIds", Tenant.PAGO_PA.getOrganizationId())
                    .respondWith(response);
        }
    }

    public static final class ReceivedPurposesMock extends DashboardNavigationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mock.on(GET_PRODUCER_PURPOSES)
                    .id("destination-received-purposes")
                    .query("offset", 0).query("limit", LIST_LIMIT)
                    .respondWith(new Purposes().results(purposes(false, LIST_LIMIT))
                            .pagination(pagination(92)))
                    .mustBeCalled();
        }
    }

    public static final class ConsumersMock extends DashboardNavigationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mock.on(GET_PRODUCER_DASHBOARD_CONSUMERS)
                    .id("destination-consumers")
                    .query("offset", 0).query("limit", LIST_LIMIT)
                    .query("sortBy", "NAME_ASC")
                    .respondWith(consumersResponse(0, LIST_LIMIT))
                    .mustBeCalled();
        }
    }

    public static final class SaturationMock extends DashboardNavigationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            var rows = new java.util.ArrayList<>(saturationRows());
            java.util.Collections.reverse(rows);
            mock.on(GET_PRODUCER_DASHBOARD_SATURATION)
                    .id("destination-saturation")
                    .query("offset", 0).query("limit", LIST_LIMIT)
                    .query("sortBy", "PERCENTAGE_ASC")
                    .respondWith(new ProducerDashboardSaturationMock()
                            .summary(new ProducerDashboardSaturationSummary()
                                    .overThreshold(1).nearThreshold(1).total(rows.size()))
                            .results(rows.stream().limit(LIST_LIMIT).toList())
                            .pagination(pagination(rows.size())))
                    .mustBeCalled();
        }
    }

    public static final class ArchivingAgreementsMock extends DashboardNavigationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mock.on(GET_PRODUCER_AGREEMENTS)
                    .id("destination-archiving-agreements")
                    .query("offset", 0).query("limit", LIST_LIMIT)
                    .query("eservicesIds", eserviceId("Catasto"))
                    .query("states", "ACTIVE", "ARCHIVED", "PENDING", "SUSPENDED", "REJECTED")
                    .respondWith(new Agreements().results(agreements("Catasto", "3", 6, AgreementState.ACTIVE))
                            .pagination(pagination(6)))
                    .mustBeCalled();
        }
    }

    public static final class MonitoringMock extends DashboardNavigationMock {
        @Override
        public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mock.include(new DashboardMonitoringMock());
        }
    }

    private static Pagination pagination(int total) {
        return new Pagination().offset(0).limit(LIST_LIMIT).totalCount(total);
    }

    protected static Pagination destinationPagination(int total) {
        return new Pagination().offset(0).limit(DESTINATION_LIMIT).totalCount(total);
    }

    protected List<AgreementListEntry> agreements(String name, String version, int count, AgreementState state) {
        return consumerRows().stream().limit(count)
                .map(row -> new AgreementListEntry()
                        .id(stableId("agreement:" + name + ":" + row.getConsumer().getId()))
                        .consumer(row.getConsumer())
                        .eservice(new CompactEService().id(eserviceId(name)).name(name)
                                .producer(new CompactOrganizationMock()))
                        .descriptor(descriptor(name, version))
                        .state(state).canBeUpgraded(false).hasUnreadNotifications(false))
                .toList();
    }

    protected List<Purpose> purposes(boolean pending) {
        return purposes(pending, LIST_LIMIT);
    }

    protected List<Purpose> purposes(boolean pending, int limit) {
        var consumers = consumerRows();
        return IntStream.rangeClosed(1, limit).mapToObj(i -> {
            var consumer = consumers.get(i - 1).getConsumer();
            var version = new PurposeVersion().id(stableId("purpose-version:" + i))
                    .state(pending ? PurposeVersionState.WAITING_FOR_APPROVAL : PurposeVersionState.ACTIVE)
                    .dailyCalls(5).createdAt(PUBLISHED_AT);
            var purpose = new Purpose().id(stableId("purpose:" + i))
                    .title("Finalità " + i).description("Finalità QA")
                    .consumer(consumer)
                    .eservice(new CompactPurposeEService().id(eserviceId("Anagrafe")).name("Anagrafe")
                            .producer(new CompactOrganizationMock()).descriptor(descriptor("Anagrafe", "3"))
                            .mode(EServiceMode.DELIVER))
                    .agreement(new CompactAgreementMock().consumerId(consumer.getId())
                            .id(stableId("agreement:Anagrafe:" + consumer.getId()))
                            .canBeUpgraded(false))
                    .versions(List.of(version)).clients(List.of()).isFreeOfCharge(true)
                    .dailyCallsPerConsumer(100).dailyCallsTotal(500)
                    .hasUnreadNotifications(false).isDocumentReady(true);
            return pending ? purpose.waitingForApprovalVersion(version) : purpose.currentVersion(version);
        }).toList();
    }

    protected CompactDescriptor descriptor(String name, String version) {
        return new CompactDescriptorMock().id(descriptorId(name, version)).version(version)
                .state(EServiceDescriptorState.PUBLISHED);
    }
}
