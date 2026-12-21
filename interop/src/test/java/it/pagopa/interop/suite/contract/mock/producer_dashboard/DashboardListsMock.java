package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;
import it.pagopa.infrastructure.suit.mocking.OperationMetadata;
import it.pagopa.interop.generated.openapi.clients.bff.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.*;

/** Each concrete fixture declares only the requests needed by its scenario. */
public abstract class DashboardListsMock extends DashboardMonitoringMock {
    protected enum Kind { CONSUMERS, CONSUMER_DETAIL, SATURATION, MONITORING_SATURATION, ARCHIVING, PURPOSES }
    protected enum Mode { RENDER, SEARCH, SORT, PAGING, EMPTY, NO_RELATIONSHIP, VERSION, STATES, SUSPENDED, WAITING, REJECTED, ARCHIVED, COMBINED, RECOVERY }
    public static final String NO_MATCH = "Nessuna corrispondenza QA";
    public static final String ARCHIVING_DESCRIPTOR_ID = PREVIOUS_DESCRIPTOR_ID;
    public static final String OLDEST_DESCRIPTOR_ID = descriptorId(SERVICE, "1").toString();
    public static final String ATTRIBUTE_NAME = "Comuni oltre 50.000 abitanti";

    private final Kind kind;
    private final Mode mode;

    protected DashboardListsMock(Kind kind, Mode mode) {
        this.kind = kind;
        this.mode = mode;
    }

    @Override public void configure(ApiMockBuilder mock) {
        configureBase(mock);
        if (kind == Kind.MONITORING_SATURATION || kind == Kind.ARCHIVING || kind == Kind.PURPOSES) {
            descriptorSupport(mock);
        }
        registerList(mock, kind, mode);
    }

    protected void registerList(ApiMockBuilder mock, Kind kind, Mode mode) {
        String version = kind == Kind.ARCHIVING ? "2" : "3";
        String sort = defaultSort(kind);
        register(mock, kind, version, 0, 10, sort, null, false, null,
                mode == Mode.EMPTY, mode == Mode.NO_RELATIONSHIP, true);
        switch (mode) {
            case RECOVERY -> register(mock, kind, version, 0, 10, sort, search(kind), false, null,
                    false, false, true, true);
            case SEARCH -> {
                register(mock, kind, version, 0, 10, sort, search(kind), false, null, false, false, true);
                register(mock, kind, version, 0, 10, sort, NO_MATCH, false, null, false, false, true);
            }
            case SORT -> register(mock, kind, version, 0, 10, reverseSort(kind), null,
                    false, null, false, false, true);
            case PAGING -> {
                register(mock, kind, version, 10, 10, sort, null, false, null, false, false, true);
                register(mock, kind, version, 0, 24, sort, null, false, null, false, false, true);
            }
            case VERSION -> register(mock, kind, kind == Kind.ARCHIVING ? "1" : "2", 0, 10, sort,
                    null, false, null, false, false, true);
            case STATES -> register(mock, kind, version, 0, 10, sort, null,
                    false, "ACTIVE", false, false, true);
            case SUSPENDED -> register(mock, kind, version, 0, 10, sort, null,
                    false, "SUSPENDED", false, false, true);
            case WAITING -> register(mock, kind, version, 0, 10, sort, null,
                    false, "WAITING_FOR_APPROVAL", false, false, true);
            case REJECTED -> register(mock, kind, version, 0, 10, sort, null,
                    false, "REJECTED", false, false, true);
            case COMBINED -> register(mock, kind, version, 0, 10, sort, null,
                    true, "ACTIVE,SUSPENDED", false, false, true);
            case ARCHIVED -> register(mock, kind, version, 0, 10, sort, null,
                    true, null, false, false, true);
            default -> { }
        }
    }

    protected static String defaultSort(Kind kind) {
        return switch (kind) {
            case CONSUMERS, CONSUMER_DETAIL -> "NAME_ASC";
            case SATURATION, MONITORING_SATURATION -> "PERCENTAGE_ASC";
            case ARCHIVING, PURPOSES -> "DATE_DESC";
        };
    }

    private static String reverseSort(Kind kind) {
        return switch (kind) {
            case CONSUMERS, CONSUMER_DETAIL -> "NAME_DESC";
            case SATURATION, MONITORING_SATURATION -> "PERCENTAGE_DESC";
            case ARCHIVING, PURPOSES -> "DATE_ASC";
        };
    }

    private static String search(Kind kind) {
        return switch (kind) {
            case CONSUMERS, MONITORING_SATURATION, ARCHIVING -> "Comune di Milano";
            case CONSUMER_DETAIL, SATURATION -> "Anagrafe";
            case PURPOSES -> "Consultazione anagrafica";
        };
    }

    protected void register(ApiMockBuilder mock, Kind kind, String version, int offset, int limit,
            String sort, String q, boolean includeArchived, String state, boolean empty,
            boolean noRelationship, boolean required) {
        register(mock, kind, version, offset, limit, sort, q, includeArchived, state, empty, noRelationship, required, false);
    }

    private void register(ApiMockBuilder mock, Kind kind, String version, int offset, int limit,
            String sort, String q, boolean includeArchived, String state, boolean empty,
            boolean noRelationship, boolean required, boolean recovery) {
        String id = ruleId(kind, version, offset, limit, sort, q, includeArchived, state);
        ApiMockBuilder.RuleBuilder rule;
        Object response;
        switch (kind) {
            case CONSUMERS -> {
                var rows = select(consumerRows(), row -> row.getConsumer().getName(), q, sort.equals("NAME_DESC"));
                response = new ProducerDashboardConsumersMock().totalConsumers(consumerRows().size())
                        .results(page(rows, offset, limit)).pagination(pagination(offset, limit, rows.size()));
                rule = mock.on(GET_PRODUCER_DASHBOARD_CONSUMERS);
            }
            case CONSUMER_DETAIL -> {
                var rows = noRelationship ? List.<ProducerDashboardConsumerEService>of()
                        : select(consumerEServices(), row -> row.getEservice().getName(), q, sort.equals("NAME_DESC"));
                var payload = new ProducerDashboardConsumer().eservicesCount(noRelationship ? 0 : consumerEServices().size())
                        .results(page(rows, offset, limit)).pagination(pagination(offset, limit, rows.size()));
                if (!noRelationship) payload.consumer(consumerRows().get(0).getConsumer());
                response = payload;
                rule = mock.on(GET_PRODUCER_DASHBOARD_CONSUMER).pathParam("consumerId", CONSUMER_ID);
            }
            case SATURATION -> {
                var rows = select(saturationRows(), row -> row.getEservice().getName(), q, sort.equals("PERCENTAGE_ASC"));
                response = new ProducerDashboardSaturationMock()
                        .summary(new ProducerDashboardSaturationSummary().overThreshold(1).nearThreshold(1).total(25))
                        .results(page(rows, offset, limit)).pagination(pagination(offset, limit, rows.size()));
                rule = mock.on(GET_PRODUCER_DASHBOARD_SATURATION);
            }
            case MONITORING_SATURATION -> {
                var rows = select(monitoringRows(version), row -> row.getConsumer().getName(), q, sort.equals("PERCENTAGE_ASC"));
                response = monitoringSaturation(version, offset, limit, rows, false);
                rule = mock.on(GET_PRODUCER_ESERVICE_MONITORING_SATURATION)
                        .pathParam("eserviceId", ESERVICE_ID).pathParam("descriptorId", descriptorId(SERVICE, version));
            }
            case ARCHIVING -> {
                var rows = empty ? List.<ProducerEServiceMonitoringArchivingAgreementsItem>of()
                        : select(archivingConsumers(version), row -> row.getConsumer().getName(), q, sort.equals("DATE_ASC"));
                response = new ProducerEServiceMonitoringArchivingAgreements().eservice(eservice(SERVICE)).version(version)
                        .otherVersions(List.of(new MonitoringSelectableVersion()
                                .descriptorId(descriptorId(SERVICE, version.equals("2") ? "1" : "2"))
                                .version(version.equals("2") ? "1" : "2")))
                        .archivableOn(archivingDate(version.equals("2") ? 15 : 30))
                        .results(page(rows, offset, limit)).pagination(pagination(offset, limit, rows.size()));
                rule = mock.on(GET_PRODUCER_ESERVICE_MONITORING_ARCHIVING_AGREEMENTS)
                        .pathParam("eserviceId", ESERVICE_ID).pathParam("descriptorId", descriptorId(SERVICE, version));
            }
            case PURPOSES -> {
                var rows = noRelationship ? List.<ProducerEServiceMonitoringConsumerPurposesItem>of()
                        : select(purposeRows(includeArchived, state), ProducerEServiceMonitoringConsumerPurposesItem::getTitle,
                                q, sort.equals("DATE_ASC"));
                response = purposesResponse(version, rows, offset, limit, noRelationship, 120, 2, true);
                rule = mock.on(GET_PRODUCER_ESERVICE_MONITORING_CONSUMER_PURPOSES)
                        .pathParam("eserviceId", ESERVICE_ID).pathParam("descriptorId", descriptorId(SERVICE, version))
                        .pathParam("consumerId", CONSUMER_ID).query("includeArchived", includeArchived);
                if (state != null) rule.query("states", (Object[]) state.split(","));
            }
            default -> throw new IllegalStateException("Unsupported list " + kind);
        }
        rule.id(id).query("offset", offset).query("limit", limit).query("sortBy", sort);
        if (q != null) rule.query("q", q);
        if (recovery) {
            rule.rawResponse(503, "application/problem+json",
                    "{\"type\":\"about:blank\",\"status\":503,\"title\":\"Service Unavailable\"}"
                            .getBytes(java.nio.charset.StandardCharsets.UTF_8)).thenRespondWith(response);
        } else {
            rule.respondWith(response);
        }
        if (required) rule.mustBeCalled();
    }

    private static String ruleId(Kind kind, String version, int offset, int limit, String sort,
            String q, boolean archived, String state) {
        return "list-" + kind.name().toLowerCase(java.util.Locale.ROOT) + "-" + version + "-" + offset + "-" + limit
                + "-" + sort + (q == null ? "" : "-q-" + stableId(q)) + (archived ? "-archived" : "")
                + (state == null ? "" : "-" + state.replace(',', '-'));
    }

    @Override
    protected List<ProducerDashboardConsumerItem> consumerRows() {
        var rows = super.consumerRows();
        rows.get(0).eservicesCount(25).activePurposesCount(26);
        return rows;
    }

    private List<ProducerDashboardConsumerEService> consumerEServices() {
        return saturationRows().stream().map(row -> new ProducerDashboardConsumerEService()
                .eservice(row.getEservice()).descriptorId(row.getDescriptorId()).version(row.getVersion())
                .agreement(new MonitoringAgreement().id(stableId("agreement:" + row.getEservice().getName() + ":" + CONSUMER_ID))
                        .state(row.getEservice().getName().equals("Catasto") ? AgreementState.SUSPENDED : AgreementState.ACTIVE))
                .activePurposesCount(row.getEservice().getName().equals(SERVICE) ? 2 : 1)
                .approvedDailyCalls(row.getEservice().getName().equals(SERVICE) ? 240L : 25L))
                .sorted(Comparator.comparing(row -> row.getEservice().getName())).toList();
    }

    protected List<ProducerEServiceMonitoringArchivingAgreementsItem> archivingConsumers(String version) {
        if (version.equals("1")) {
            return List.of(new ProducerEServiceMonitoringArchivingAgreementsItem()
                    .agreement(new MonitoringAgreement().id(stableId("archive:oldest")).state(AgreementState.SUSPENDED))
                    .consumer(new CompactOrganization().id(stableId("oldest-consumer")).name("Fruitore versione precedente"))
                    .submittedAt("2026-09-10T10:00:00Z"));
        }
        var rows = monitoringRows("3");
        return IntStream.range(0, rows.size()).mapToObj(i -> new ProducerEServiceMonitoringArchivingAgreementsItem()
                .agreement(new MonitoringAgreement().id(stableId("archive:" + i))
                        .state(i < 2 ? AgreementState.ACTIVE : AgreementState.SUSPENDED))
                .consumer(rows.get(i).getConsumer()).submittedAt(date(i))).toList();
    }

    protected List<ProducerEServiceMonitoringConsumerPurposesItem> purposeRows(boolean archived, String state) {
        var rows = new ArrayList<ProducerEServiceMonitoringConsumerPurposesItem>();
        rows.add(purpose("Consultazione anagrafica", 100, PurposeVersionState.ACTIVE, 0).hasPendingQuotaChange(true));
        rows.add(purpose("Lettura anagrafe", 140, PurposeVersionState.ACTIVE, 1));
        rows.add(purpose("Sospesa dal fruitore", 0, PurposeVersionState.SUSPENDED, 2).suspendedByConsumer(true).hasPendingQuotaChange(true));
        rows.add(purpose("Sospesa dall'erogatore", 0, PurposeVersionState.SUSPENDED, 3).suspendedByProducer(true));
        rows.add(purpose("Sospesa da entrambi", 0, PurposeVersionState.SUSPENDED, 4)
                .suspendedByConsumer(true).suspendedByProducer(true));
        rows.add(purpose("Da approvare", 30, PurposeVersionState.WAITING_FOR_APPROVAL, 5));
        rows.add(purpose("Rifiutata", 0, PurposeVersionState.REJECTED, 6));
        IntStream.rangeClosed(8, 25).forEach(i -> rows.add(purpose("Finalità %02d".formatted(i), 0,
                PurposeVersionState.SUSPENDED, i - 1).suspendedByProducer(true)));
        if (archived) rows.add(0, purpose("Finalità archiviata", 0, PurposeVersionState.ARCHIVED, -1));
        return rows.stream().filter(row -> state == null || java.util.Arrays.asList(state.split(",")).contains(row.getState().toString())).toList();
    }

    protected ProducerEServiceMonitoringConsumerPurposesItem purpose(String name, long calls,
            PurposeVersionState state, int days) {
        return new ProducerEServiceMonitoringConsumerPurposesItem().purposeId(stableId("purpose:" + name))
                .title(name).dailyCalls(calls).state(state).purposeVersionCreatedAt(date(days)).hasPendingQuotaChange(false);
    }

    protected ProducerEServiceMonitoringConsumerPurposes purposesResponse(String version,
            List<ProducerEServiceMonitoringConsumerPurposesItem> rows, int offset, int limit,
            boolean noRelationship, int percent, int waiting, boolean custom) {
        long threshold = custom ? 200L : 100L;
        var result = new ProducerEServiceMonitoringConsumerPurposes().eservice(eservice(SERVICE)).version(version)
                .dailyCallsPerConsumer(threshold).approvedDailyCalls(noRelationship ? 0L : threshold * percent / 100)
                .percentage(noRelationship ? 0 : percent).waitingForApprovalPurposes(noRelationship ? 0 : waiting)
                .results(page(rows, offset, limit)).pagination(pagination(offset, limit, rows.size()));
        if (!noRelationship) result.consumer(consumerRows().get(0).getConsumer());
        if (custom && !noRelationship) result.customizedByAttribute(new CompactAttribute()
                .id(stableId("attribute:" + ATTRIBUTE_NAME)).name(ATTRIBUTE_NAME).kind(AttributeKind.CERTIFIED));
        return result;
    }

    private static String date(int days) {
        return LocalDate.of(2026, 11, 25).minusDays(days) + "T10:00:00Z";
    }

    private static Pagination pagination(int offset, int limit, int count) {
        return new Pagination().offset(offset).limit(limit).totalCount(count);
    }

    private static <T> List<T> page(List<T> rows, int offset, int limit) {
        return rows.stream().skip(offset).limit(limit).toList();
    }

    private static <T> List<T> select(List<T> source, java.util.function.Function<T, String> name,
            String q, boolean reverse) {
        var rows = new ArrayList<>(source.stream().filter(row -> q == null || name.apply(row).contains(q)).toList());
        if (reverse) Collections.reverse(rows);
        return rows;
    }

    public static final class ConsumersRenderMock extends DashboardListsMock {
        public ConsumersRenderMock() { super(Kind.CONSUMERS, Mode.RENDER); }
    }

    public static final class ConsumersSearchMock extends DashboardListsMock {
        public ConsumersSearchMock() { super(Kind.CONSUMERS, Mode.SEARCH); }
    }

    public static final class ConsumersSortMock extends DashboardListsMock {
        public ConsumersSortMock() { super(Kind.CONSUMERS, Mode.SORT); }
    }

    public static final class ConsumersPagingMock extends DashboardListsMock {
        public ConsumersPagingMock() { super(Kind.CONSUMERS, Mode.PAGING); }
    }

    public static final class ConsumerDetailRenderMock extends DashboardListsMock {
        public ConsumerDetailRenderMock() { super(Kind.CONSUMER_DETAIL, Mode.RENDER); }
    }

    public static final class ConsumerDetailSearchMock extends DashboardListsMock {
        public ConsumerDetailSearchMock() { super(Kind.CONSUMER_DETAIL, Mode.SEARCH); }
    }

    public static final class ConsumerDetailSortMock extends DashboardListsMock {
        public ConsumerDetailSortMock() { super(Kind.CONSUMER_DETAIL, Mode.SORT); }
    }

    public static final class ConsumerDetailPagingMock extends DashboardListsMock {
        public ConsumerDetailPagingMock() { super(Kind.CONSUMER_DETAIL, Mode.PAGING); }
    }

    public static final class ConsumerDetailNoRelationshipMock extends DashboardListsMock {
        public ConsumerDetailNoRelationshipMock() { super(Kind.CONSUMER_DETAIL, Mode.NO_RELATIONSHIP); }
    }

    public static final class SaturationRenderMock extends DashboardListsMock {
        public SaturationRenderMock() { super(Kind.SATURATION, Mode.RENDER); }
    }

    public static final class SaturationSearchMock extends DashboardListsMock {
        public SaturationSearchMock() { super(Kind.SATURATION, Mode.SEARCH); }
    }

    public static final class SaturationSortMock extends DashboardListsMock {
        public SaturationSortMock() { super(Kind.SATURATION, Mode.SORT); }
    }

    public static final class SaturationPagingMock extends DashboardListsMock {
        public SaturationPagingMock() { super(Kind.SATURATION, Mode.PAGING); }
    }

    public static final class MonitoringSaturationRenderMock extends DashboardListsMock {
        public MonitoringSaturationRenderMock() { super(Kind.MONITORING_SATURATION, Mode.RENDER); }
    }

    public static final class MonitoringSaturationSearchMock extends DashboardListsMock {
        public MonitoringSaturationSearchMock() { super(Kind.MONITORING_SATURATION, Mode.SEARCH); }
    }

    public static final class MonitoringSaturationSortMock extends DashboardListsMock {
        public MonitoringSaturationSortMock() { super(Kind.MONITORING_SATURATION, Mode.SORT); }
    }

    public static final class MonitoringSaturationPagingMock extends DashboardListsMock {
        public MonitoringSaturationPagingMock() { super(Kind.MONITORING_SATURATION, Mode.PAGING); }
    }

    public static final class MonitoringSaturationVersionMock extends DashboardListsMock {
        public MonitoringSaturationVersionMock() { super(Kind.MONITORING_SATURATION, Mode.VERSION); }
    }

    public static final class ArchivingRenderMock extends DashboardListsMock {
        public ArchivingRenderMock() { super(Kind.ARCHIVING, Mode.RENDER); }
    }

    /**
     * D10 presentation only (PIN-11859). The two exact request variants keep this
     * rendering test independent of PIN-11839. The existing contract mocks remain strict.
     */
    public abstract static class ArchivingPresentationMock extends DashboardListsMock {
        private final int total;

        protected ArchivingPresentationMock(int total) {
            super(Kind.ARCHIVING, Mode.RENDER);
            this.total = total;
        }

        @Override public void configure(ApiMockBuilder mock) {
            configureBase(mock);
            descriptorSupport(mock);
            var rows = archivingConsumers("2").stream().limit(total).toList();
            var response = new ProducerEServiceMonitoringArchivingAgreements()
                    .eservice(eservice(SERVICE)).version("2")
                    .otherVersions(List.of(new MonitoringSelectableVersion()
                            .descriptorId(descriptorId(SERVICE, "1")).version("1")))
                    .archivableOn(archivingDate(15))
                    .results(rows.stream().limit(10).toList())
                    .pagination(new Pagination().offset(0).limit(10).totalCount(rows.size()));

            mock.on(GET_PRODUCER_ESERVICE_MONITORING_ARCHIVING_AGREEMENTS)
                    .id("d10-presentation-strict")
                    .pathParam("eserviceId", ESERVICE_ID).pathParam("descriptorId", PREVIOUS_DESCRIPTOR_ID)
                    .query("offset", 0).query("limit", 10).query("sortBy", "DATE_DESC")
                    .respondWith(response);
            // Only this presentation fixture accepts the known PIN-11839 request variant.
            // ApiMockBuilder validates query names against operation metadata, so explicitly
            // extend a local copy rather than weakening the generated OpenAPI or the builder.
            var operation = GET_PRODUCER_ESERVICE_MONITORING_ARCHIVING_AGREEMENTS.metadata();
            var parameters = new ArrayList<>(operation.parameters());
            for (String name : List.of("eserviceId", "descriptorId")) {
                if (parameters.stream().noneMatch(p -> p.in().equals("query") && p.name().equals(name))) {
                    parameters.add(new OperationMetadata.Parameter(name, "query", false,
                            "form", true, false, false, "{\"type\":\"string\",\"format\":\"uuid\"}"));
                }
            }
            var legacyOperation = new OperationMetadata(operation.operationId(), operation.method(),
                    operation.path(), parameters, operation.responses());
            mock.on(() -> legacyOperation)
                    .id("d10-presentation-legacy-query")
                    .pathParam("eserviceId", ESERVICE_ID).pathParam("descriptorId", PREVIOUS_DESCRIPTOR_ID)
                    .query("offset", 0).query("limit", 10).query("sortBy", "DATE_DESC")
                    .query("eserviceId", ESERVICE_ID).query("descriptorId", PREVIOUS_DESCRIPTOR_ID)
                    .respondWith(response);
        }
    }

    public static final class ArchivingSingleConsumerPresentationMock extends ArchivingPresentationMock {
        public ArchivingSingleConsumerPresentationMock() { super(1); }
    }

    public static final class ArchivingNineConsumersPresentationMock extends ArchivingPresentationMock {
        public ArchivingNineConsumersPresentationMock() { super(9); }
    }

    public static final class ArchivingElevenConsumersPresentationMock extends ArchivingPresentationMock {
        public ArchivingElevenConsumersPresentationMock() { super(11); }
    }

    public static final class ArchivingSearchMock extends DashboardListsMock {
        public ArchivingSearchMock() { super(Kind.ARCHIVING, Mode.SEARCH); }
    }

    public static final class ArchivingSortMock extends DashboardListsMock {
        public ArchivingSortMock() { super(Kind.ARCHIVING, Mode.SORT); }
    }

    public static final class ArchivingPagingMock extends DashboardListsMock {
        public ArchivingPagingMock() { super(Kind.ARCHIVING, Mode.PAGING); }
    }

    public static final class ArchivingEmptyMock extends DashboardListsMock {
        public ArchivingEmptyMock() { super(Kind.ARCHIVING, Mode.EMPTY); }
    }

    public static final class ArchivingVersionMock extends DashboardListsMock {
        public ArchivingVersionMock() { super(Kind.ARCHIVING, Mode.VERSION); }
    }

    public static final class PurposesRenderMock extends DashboardListsMock {
        public PurposesRenderMock() { super(Kind.PURPOSES, Mode.RENDER); }
    }

    public static final class PurposesSearchMock extends DashboardListsMock {
        public PurposesSearchMock() { super(Kind.PURPOSES, Mode.SEARCH); }
    }

    public static final class PurposesSortMock extends DashboardListsMock {
        public PurposesSortMock() { super(Kind.PURPOSES, Mode.SORT); }
    }

    public static final class PurposesPagingMock extends DashboardListsMock {
        public PurposesPagingMock() { super(Kind.PURPOSES, Mode.PAGING); }
    }

    public static final class PurposesNoRelationshipMock extends DashboardListsMock {
        public PurposesNoRelationshipMock() { super(Kind.PURPOSES, Mode.NO_RELATIONSHIP); }
    }

    public static final class PurposesStatesMock extends DashboardListsMock {
        public PurposesStatesMock() { super(Kind.PURPOSES, Mode.STATES); }
    }

    public static final class PurposesCombinedFiltersMock extends DashboardListsMock {
        public PurposesCombinedFiltersMock() { super(Kind.PURPOSES, Mode.COMBINED); }
    }

    public static final class PurposesArchivedMock extends DashboardListsMock {
        public PurposesArchivedMock() { super(Kind.PURPOSES, Mode.ARCHIVED); }
    }

    public abstract static class WarningMock extends DashboardListsMock {
        private final int percent;
        private final int waiting;
        private final boolean custom;

        protected WarningMock(int percent, int waiting, boolean custom) {
            super(Kind.PURPOSES, Mode.RENDER);
            this.percent = percent;
            this.waiting = waiting;
            this.custom = custom;
        }

        @Override public void configure(ApiMockBuilder mock) {
            configureBase(mock);
            var rows = List.of(purpose("Consultazione anagrafica", (custom ? 200L : 100L) * percent / 100,
                    PurposeVersionState.ACTIVE, 0));
            if (waiting > 0) rows = List.of(rows.get(0), purpose("Da approvare", 20,
                    PurposeVersionState.WAITING_FOR_APPROVAL, 1));
            mock.on(GET_PRODUCER_ESERVICE_MONITORING_CONSUMER_PURPOSES)
                    .id("purpose-warning").pathParam("eserviceId", ESERVICE_ID)
                    .pathParam("descriptorId", DESCRIPTOR_ID).pathParam("consumerId", CONSUMER_ID)
                    .query("offset", 0).query("limit", 10).query("sortBy", "DATE_DESC")
                    .query("includeArchived", false)
                    .respondWith(purposesResponse("3", rows, 0, 10, false, percent, waiting, custom)).mustBeCalled();
        }
    }

    public static final class WarningBelowMock extends WarningMock {
        public WarningBelowMock() { super(65, 1, false); }
    }
    public static final class WarningAboveMock extends WarningMock {
        public WarningAboveMock() { super(120, 1, true); }
    }
    public static final class NoWarningBelowMock extends WarningMock {
        public NoWarningBelowMock() { super(65, 0, false); }
    }
    public static final class NoWarningAboveMock extends WarningMock {
        public NoWarningAboveMock() { super(120, 0, true); }
    }
    public static final class PurposesSuspendedMock extends DashboardListsMock {
        public PurposesSuspendedMock() { super(Kind.PURPOSES, Mode.SUSPENDED); }
    }

    public static final class PurposesWaitingMock extends DashboardListsMock {
        public PurposesWaitingMock() { super(Kind.PURPOSES, Mode.WAITING); }
    }

    public static final class PurposesRejectedMock extends DashboardListsMock {
        public PurposesRejectedMock() { super(Kind.PURPOSES, Mode.REJECTED); }
    }

    public static final class ConsumersRecoveryMock extends DashboardListsMock {
        public ConsumersRecoveryMock() { super(Kind.CONSUMERS, Mode.RECOVERY); }
    }

    public static final class ConsumerDetailRecoveryMock extends DashboardListsMock {
        public ConsumerDetailRecoveryMock() { super(Kind.CONSUMER_DETAIL, Mode.RECOVERY); }
    }

    public static final class SaturationRecoveryMock extends DashboardListsMock {
        public SaturationRecoveryMock() { super(Kind.SATURATION, Mode.RECOVERY); }
    }

    public static final class MonitoringSaturationRecoveryMock extends DashboardListsMock {
        public MonitoringSaturationRecoveryMock() { super(Kind.MONITORING_SATURATION, Mode.RECOVERY); }
    }

    public static final class ArchivingRecoveryMock extends DashboardListsMock {
        public ArchivingRecoveryMock() { super(Kind.ARCHIVING, Mode.RECOVERY); }
    }

    public static final class PurposesRecoveryMock extends DashboardListsMock {
        public PurposesRecoveryMock() { super(Kind.PURPOSES, Mode.RECOVERY); }
    }

    /** D11 is bound to the agreement's descriptor (PIN-11864). */
    public static final class PurposesFixedVersionMock extends DashboardListsMock {
        public PurposesFixedVersionMock() { super(Kind.PURPOSES, Mode.RENDER); }

        @Override public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mock.on(GET_PRODUCER_ESERVICE_MONITORING_CONSUMER_PURPOSES)
                    .id("purpose-version-2-forbidden").pathParam("eserviceId", ESERVICE_ID)
                    .pathParam("descriptorId", descriptorId(SERVICE, "2")).pathParam("consumerId", CONSUMER_ID)
                    .query("offset", 0).query("limit", 10).query("sortBy", "DATE_DESC")
                    .query("includeArchived", false)
                    .mustNotBeCalled();
        }
    }


    /** Business case: absent creation date must not block rendering of other finalities. */
    public static final class PurposesMissingDateMock extends DashboardListsMock {
        public PurposesMissingDateMock() { super(Kind.PURPOSES, Mode.RENDER); }
        @Override protected List<ProducerEServiceMonitoringConsumerPurposesItem> purposeRows(boolean archived, String state) {
            var rows = super.purposeRows(archived, state);
            rows.stream().filter(row -> "Lettura anagrafe".equals(row.getTitle()))
                    .forEach(row -> row.setPurposeVersionCreatedAt(null));
            return rows;
        }
    }

    /** D9: both an active agreement with a pending purpose and one without purposes are visible. */
    public static final class ZeroApprovedCallsMock extends DashboardListsMock {
        public ZeroApprovedCallsMock() { super(Kind.MONITORING_SATURATION, Mode.RENDER); }
        @Override protected List<ProducerEServiceMonitoringSaturationItem> monitoringRows(String version) {
            return List.of(
                new ProducerEServiceMonitoringSaturationItem()
                    .consumer(new CompactOrganization().id(stableId("zero-pending")).name("Fruitore in attesa"))
                    .activePurposesCount(1).approvedDailyCalls(0L).dailyCallsPerConsumer(100L).percentage(0)
                    .waitingForApprovalDailyCalls(30L),
                new ProducerEServiceMonitoringSaturationItem()
                    .consumer(new CompactOrganization().id(stableId("zero-purpose")).name("Fruitore senza finalità"))
                    .activePurposesCount(0).approvedDailyCalls(0L).dailyCallsPerConsumer(100L).percentage(0)
                    .waitingForApprovalDailyCalls(0L));
        }
        @Override protected ProducerEServiceMonitoringSaturation monitoringSaturation(String version, int offset,
                int limit, List<ProducerEServiceMonitoringSaturationItem> rows, boolean empty) {
            return super.monitoringSaturation(version, offset, limit, rows, empty)
                    .activeConsumers(2).customizedQuotaConsumers(0);
        }
    }
}
