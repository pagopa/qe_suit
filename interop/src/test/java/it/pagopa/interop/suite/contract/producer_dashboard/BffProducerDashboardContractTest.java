package it.pagopa.interop.suite.contract.producer_dashboard;

import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.HttpContractStages.QueryParamsStage;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.bff.infrastructure.config.BffApiContractConfig;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.infrastructure.contract.InteropHttpContractValidator;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.generated.openapi.clients.bff.ApiClient;
import it.pagopa.interop.generated.openapi.clients.bff.model.ConsumerEServicesSortBy;
import it.pagopa.interop.generated.openapi.clients.bff.model.DateNameSortBy;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerConsumersSortBy;
import it.pagopa.interop.generated.openapi.clients.bff.model.PurposeVersionState;
import it.pagopa.interop.generated.openapi.clients.bff.model.SaturationSortBy;
import lombok.Getter;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static it.pagopa.infrastructure.fuzzing.FuzzScenario.*;
import static it.pagopa.interop.bff.infrastructure.config.BffApiContractConfig.DEFAULT_SUCCESS_STATUS_CODE;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, BffApiContractConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Tag("producer-dashboard")
public class BffProducerDashboardContractTest {

    private static final Tenant PRODUCER = Tenant.COMUNE_DI_MILANO;
    private static final Tenant CONSUMER = Tenant.PAGO_PA;
    private static final int OFFSET = 0;
    private static final int LIMIT = 10;
    private static final String SEARCH = "a";
    private static final Consumer<Response> OK = response -> response.then().statusCode(DEFAULT_SUCCESS_STATUS_CODE);
    private static final Consumer<Response> BAD_REQUEST = response -> response.then().statusCode(400);
    private static final Consumer<Response> EMPTY_PAGE = response -> response.then()
            .statusCode(DEFAULT_SUCCESS_STATUS_CODE).body("pagination.totalCount", is(0));

    private final ApiClient apiClient;
    private final InteropHttpContractValidator httpContractValidator;
    private final InteropJourney interopJourney;

    public BffProducerDashboardContractTest(ApiClient apiClient,
            @Qualifier("bffInteropHttpContractValidator") InteropHttpContractValidator httpContractValidator,
            InteropJourney interopJourney) {
        this.apiClient = apiClient;
        this.httpContractValidator = httpContractValidator;
        this.interopJourney = interopJourney;
    }

    @TestFactory
    Stream<DynamicTest> getProducerDashboard() {
        // The operation has no request parameters: an empty fuzz scope would generate no tests.
        return Stream.of(baseline(() -> apiClient.producersDashboard().getProducerDashboard()
                .execute(Function.identity())));
    }

    @TestFactory
    Stream<DynamicTest> getProducerDashboardArchiving() {
        var query = httpContractValidator.as(PRODUCER, UserRole.ADMIN)
                .apiCall(() -> apiClient.producersDashboard().getProducerDashboardArchiving())
                .queryParams(this::paginationQuery);
        return withBaseline(() -> apiClient.producersDashboard().getProducerDashboardArchiving()
                .offsetQuery(OFFSET).limitQuery(LIMIT).execute(Function.identity()),
                pagination(query).tests());
    }

    @TestFactory
    Stream<DynamicTest> getProducerDashboardSaturation() {
        var query = httpContractValidator.as(PRODUCER, UserRole.ADMIN)
                .apiCall(() -> apiClient.producersDashboard().getProducerDashboardSaturation())
                .queryParams(() -> searchQuery(SaturationSortBy.PERCENTAGE_DESC));
        return withBaseline(() -> apiClient.producersDashboard().getProducerDashboardSaturation()
                .offsetQuery(OFFSET).limitQuery(LIMIT).qQuery(SEARCH)
                .sortByQuery(SaturationSortBy.PERCENTAGE_DESC.getValue()).execute(Function.identity()),
                searchable(query).tests());
    }

    @TestFactory
    Stream<DynamicTest> getProducerDashboardConsumers() {
        var query = httpContractValidator.as(PRODUCER, UserRole.ADMIN)
                .apiCall(() -> apiClient.producersDashboard().getProducerDashboardConsumers())
                .queryParams(() -> searchQuery(ProducerConsumersSortBy.NAME_ASC));
        return withBaseline(() -> apiClient.producersDashboard().getProducerDashboardConsumers()
                .offsetQuery(OFFSET).limitQuery(LIMIT).qQuery(SEARCH)
                .sortByQuery(ProducerConsumersSortBy.NAME_ASC.getValue()).execute(Function.identity()),
                searchable(query).tests());
    }

    @TestFactory
    Stream<DynamicTest> getProducerDashboardConsumer() {
        subscribedFixture();
        var query = httpContractValidator.as(PRODUCER, UserRole.ADMIN)
                .apiCall(() -> apiClient.producersDashboard().getProducerDashboardConsumer())
                .pathParams(() -> new LinkedHashMap<>(Map.of("consumerId", CONSUMER.getOrganizationId())))
                // A syntactically valid consumer UUID without a relationship returns an empty page.
                .targets(REPLACED_WITH_NIL_UUID, EMPTY_PAGE, List.of(path -> path.get("consumerId")))
                .queryParams(() -> searchQuery(ConsumerEServicesSortBy.NAME_ASC));
        return withBaseline(() -> apiClient.producersDashboard().getProducerDashboardConsumer()
                .consumerIdPath(CONSUMER.getOrganizationId())
                .offsetQuery(OFFSET).limitQuery(LIMIT).qQuery(SEARCH)
                .sortByQuery(ConsumerEServicesSortBy.NAME_ASC.getValue()).execute(Function.identity()),
                searchable(query).tests());
    }

    @TestFactory
    Stream<DynamicTest> getProducerEServiceMonitoring() {
        var fixture = publishedFixture();
        var fuzz = httpContractValidator.as(PRODUCER, UserRole.ADMIN)
                .apiCall(() -> apiClient.producersDashboard().getProducerEServiceMonitoring())
                .pathParams(fixture::descriptorPath).tests();
        return withBaseline(() -> apiClient.producersDashboard().getProducerEServiceMonitoring()
                .eserviceIdPath(fixture.eserviceId()).descriptorIdPath(fixture.descriptorId())
                .execute(Function.identity()), fuzz);
    }

    @TestFactory
    Stream<DynamicTest> getProducerEServiceMonitoringArchiving() {
        var fixture = archivingFixture();
        var query = httpContractValidator.as(PRODUCER, UserRole.ADMIN)
                .apiCall(() -> apiClient.producersDashboard().getProducerEServiceMonitoringArchiving())
                .pathParams(() -> Map.of("eserviceId", fixture.eserviceId()))
                .queryParams(this::paginationQuery);
        return withBaseline(() -> apiClient.producersDashboard().getProducerEServiceMonitoringArchiving()
                .eserviceIdPath(fixture.eserviceId()).offsetQuery(OFFSET).limitQuery(LIMIT)
                .execute(Function.identity()), pagination(query).tests());
    }

    @TestFactory
    Stream<DynamicTest> getProducerEServiceMonitoringSaturation() {
        var fixture = subscribedFixture();
        var query = httpContractValidator.as(PRODUCER, UserRole.ADMIN)
                .apiCall(() -> apiClient.producersDashboard().getProducerEServiceMonitoringSaturation())
                .pathParams(fixture::descriptorPath)
                .queryParams(() -> searchQuery(SaturationSortBy.PERCENTAGE_DESC));
        return withBaseline(() -> apiClient.producersDashboard().getProducerEServiceMonitoringSaturation()
                .eserviceIdPath(fixture.eserviceId()).descriptorIdPath(fixture.descriptorId())
                .offsetQuery(OFFSET).limitQuery(LIMIT).qQuery(SEARCH)
                .sortByQuery(SaturationSortBy.PERCENTAGE_DESC.getValue()).execute(Function.identity()),
                searchable(query).tests());
    }

    @TestFactory
    Stream<DynamicTest> getProducerEServiceMonitoringArchivingAgreements() {
        var fixture = archivingFixture();
        var query = httpContractValidator.as(PRODUCER, UserRole.ADMIN)
                .apiCall(() -> apiClient.producersDashboard().getProducerEServiceMonitoringArchivingAgreements())
                .pathParams(fixture::descriptorPath)
                .queryParams(() -> searchQuery(DateNameSortBy.DATE_DESC));
        return withBaseline(() -> apiClient.producersDashboard().getProducerEServiceMonitoringArchivingAgreements()
                .eserviceIdPath(fixture.eserviceId()).descriptorIdPath(fixture.descriptorId())
                .offsetQuery(OFFSET).limitQuery(LIMIT).qQuery(SEARCH)
                .sortByQuery(DateNameSortBy.DATE_DESC.getValue()).execute(Function.identity()),
                searchable(query).tests());
    }

    @TestFactory
    Stream<DynamicTest> getProducerEServiceMonitoringConsumerPurposes() {
        var fixture = subscribedFixture();
        var query = httpContractValidator.as(PRODUCER, UserRole.ADMIN)
                .apiCall(() -> apiClient.producersDashboard().getProducerEServiceMonitoringConsumerPurposes())
                .pathParams(() -> {
                    var path = new LinkedHashMap<>(fixture.descriptorPath());
                    path.put("consumerId", CONSUMER.getOrganizationId());
                    return path;
                })
                .targets(REPLACED_WITH_NIL_UUID, EMPTY_PAGE, List.of(path -> path.get("consumerId")))
                .queryParams(PurposesQuery::new);
        var fuzz = search(pagination(query, PurposesQuery::getOffset, PurposesQuery::getLimit),
                PurposesQuery::getQ, PurposesQuery::getSortBy)
                // Optional does not mean nullable: omitted filters use their defaults,
                // while explicit null query values are invalid for an enum array or a boolean.
                .targets(REMOVED, OK, List.of(PurposesQuery::getStates, PurposesQuery::getIncludeArchived))
                .targets(REPLACED_WITH_NULL, BAD_REQUEST,
                        List.of(PurposesQuery::getStates, PurposesQuery::getIncludeArchived))
                // Removing one item leaves a valid non-empty array; null is not a valid enum item.
                .targets(REMOVED, OK, List.of(p -> p.getStates().get(0), p -> p.getStates().get(1)))
                .targets(REPLACED_WITH_NULL, BAD_REQUEST,
                        List.of(p -> p.getStates().get(0), p -> p.getStates().get(1)))
                .tests();
        return withBaseline(() -> apiClient.producersDashboard().getProducerEServiceMonitoringConsumerPurposes()
                .eserviceIdPath(fixture.eserviceId()).descriptorIdPath(fixture.descriptorId())
                .consumerIdPath(CONSUMER.getOrganizationId())
                .offsetQuery(OFFSET).limitQuery(LIMIT).qQuery(SEARCH)
                .sortByQuery(DateNameSortBy.DATE_DESC.getValue())
                .statesQuery(PurposeVersionState.ACTIVE.getValue(), PurposeVersionState.SUSPENDED.getValue())
                .includeArchivedQuery(false).execute(Function.identity()), fuzz);
    }

    private Map<String, Object> paginationQuery() {
        var query = new LinkedHashMap<String, Object>();
        query.put("offset", OFFSET);
        query.put("limit", LIMIT);
        return query;
    }

    private Map<String, Object> searchQuery(Enum<?> sortBy) {
        var query = paginationQuery();
        query.put("q", SEARCH);
        query.put("sortBy", sortBy);
        return query;
    }

    private QueryParamsStage<Map<String, Object>> pagination(QueryParamsStage<Map<String, Object>> stage) {
        return pagination(stage, p -> p.get("offset"), p -> p.get("limit"));
    }

    private QueryParamsStage<Map<String, Object>> searchable(QueryParamsStage<Map<String, Object>> stage) {
        return search(pagination(stage), p -> p.get("q"), p -> p.get("sortBy"));
    }

    private <T> QueryParamsStage<T> pagination(QueryParamsStage<T> stage,
            TargetExpression<T> offset, TargetExpression<T> limit) {
        // The generic validator assumes optional query parameters; the dashboard requires both.
        return stage.targets(List.of(REMOVED, REPLACED_WITH_NULL), BAD_REQUEST, List.of(offset, limit))
                .targets(List.of(REPLACED_WITH_ZERO, REPLACED_WITH_MAX_VALUE), OK, List.of(offset));
    }

    private <T> QueryParamsStage<T> search(QueryParamsStage<T> stage,
            TargetExpression<T> q, TargetExpression<T> sortBy) {
        // Both query parameters are optional, but sortBy is a non-nullable enum.
        // On the wire q=null is the literal search string "null", not a JSON null.
        return stage.targets(REMOVED, OK, List.of(q, sortBy))
                .targets(REPLACED_WITH_NULL, OK, List.of(q))
                .targets(REPLACED_WITH_NULL, BAD_REQUEST, List.of(sortBy))
                .targets(List.of(REPLACED_WITH_EMPTY_STRING, REPLACED_WITH_BLANK_STRING,
                        REPLACED_WITH_WRONG_TYPE_NUMBER, REPLACED_WITH_URL_INJECTION), OK, List.of(q))
                // Follow the existing BFF catalog query expectation for oversized search strings.
                .targets(REPLACED_WITH_LONG_STRING, response -> response.then().statusCode(403), List.of(q));
    }

    private DynamicTest baseline(Supplier<Response> validRequest) {
        return dynamicTest("[baseline] valid request", () -> {
            interopJourney.withProducer(PRODUCER, UserRole.ADMIN);
            OK.accept(validRequest.get());
        });
    }

    private Stream<DynamicTest> withBaseline(Supplier<Response> validRequest, Stream<DynamicTest> fuzz) {
        return Stream.concat(Stream.of(baseline(validRequest)), fuzz);
    }

    private DashboardFixture publishedFixture() {
        EService service = interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED).get(EService.class);
        return new DashboardFixture(service.getId(), service.getActiveDescriptor().getId());
    }

    private DashboardFixture subscribedFixture() {
        EService service = interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED).get(EService.class);
        interopJourney.withConsumer(CONSUMER, UserRole.ADMIN).linkAgreement(service, AgreementState.ACTIVE);
        return new DashboardFixture(service.getId(), service.getActiveDescriptor().getId());
    }

    private DashboardFixture archivingFixture() {
        var fixture = subscribedFixture();
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .archiveEService(GracePeriodDays.NUMBER_30)
                .waitUntilEService(service -> service.getId().equals(fixture.eserviceId())
                        && service.findDescriptor(fixture.descriptorId()) != null
                        && service.findDescriptor(fixture.descriptorId()).getState() == EServiceDescriptorState.ARCHIVING);
        return fixture;
    }

    private record DashboardFixture(UUID eserviceId, UUID descriptorId) {
        Map<String, UUID> descriptorPath() {
            return Map.of("eserviceId", eserviceId, "descriptorId", descriptorId);
        }
    }

    // Typed list getters allow the shared fuzzing framework to target individual enum elements.
    @Getter
    public static final class PurposesQuery {
        private final Integer offset = OFFSET;
        private final Integer limit = LIMIT;
        private final String q = SEARCH;
        private final DateNameSortBy sortBy = DateNameSortBy.DATE_DESC;
        private final List<PurposeVersionState> states = List.of(PurposeVersionState.ACTIVE, PurposeVersionState.SUSPENDED);
        private final Boolean includeArchived = false;
    }
}
