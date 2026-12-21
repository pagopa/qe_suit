package it.pagopa.interop.suite.contract.producer_dashboard;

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
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static it.pagopa.interop.bff.infrastructure.config.BffApiContractConfig.DEFAULT_SUCCESS_STATUS_CODE;

/**
 * RBAC contract test for all ten producer dashboard BFF operations.
 *
 * The same valid requests are executed with all permitted and denied roles.
 * Real producer-owned fixtures keep resource visibility independent of role checks.
 * No frontend mocks or process-service calls are used.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, BffApiContractConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Tag("producer-dashboard")
@Tag("authorization")
public class BffProducerDashboardAuthorizationContractTest {

    // All six roles have configured users for this tenant.
    private static final Tenant PRODUCER = Tenant.COMUNE_DI_POZZALLO;
    private static final Tenant CONSUMER = Tenant.PAGO_PA;
    private static final int OFFSET = 0;
    private static final int LIMIT = 10;

    private static final List<UserRole> ALLOWED_ROLES =
            List.of(UserRole.ADMIN, UserRole.API, UserRole.SUPPORT, UserRole.VIEWER, UserRole.API_SECURITY);
    private static final List<UserRole> FORBIDDEN_ROLES =
            List.of(UserRole.REVIEWER, UserRole.SECURITY);

    private final ApiClient apiClient;
    private final InteropHttpContractValidator validator;
    private final InteropJourney interopJourney;

    public BffProducerDashboardAuthorizationContractTest(
            ApiClient apiClient,
            @Qualifier("bffInteropHttpContractValidator") InteropHttpContractValidator validator,
            InteropJourney interopJourney) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.interopJourney = interopJourney;
    }

    // Factory names match the BFF operationIds, as required by contract reporting.
    @TestFactory
    Stream<DynamicTest> getProducerDashboard() {
        return authorizationTests(() -> apiClient.producersDashboard().getProducerDashboard());
    }

    @TestFactory
    Stream<DynamicTest> getProducerDashboardArchiving() {
        return authorizationTests(() -> apiClient.producersDashboard().getProducerDashboardArchiving()
                .offsetQuery(OFFSET).limitQuery(LIMIT));
    }

    @TestFactory
    Stream<DynamicTest> getProducerDashboardSaturation() {
        return authorizationTests(() -> apiClient.producersDashboard().getProducerDashboardSaturation()
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(SaturationSortBy.PERCENTAGE_DESC.getValue()));
    }

    @TestFactory
    Stream<DynamicTest> getProducerDashboardConsumers() {
        return authorizationTests(() -> apiClient.producersDashboard().getProducerDashboardConsumers()
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(ProducerConsumersSortBy.NAME_ASC.getValue()));
    }

    @TestFactory
    Stream<DynamicTest> getProducerDashboardConsumer() {
        return authorizationTests(() -> apiClient.producersDashboard().getProducerDashboardConsumer()
                .consumerIdPath(CONSUMER.getOrganizationId())
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(ConsumerEServicesSortBy.NAME_ASC.getValue()));
    }

    @TestFactory
    Stream<DynamicTest> getProducerEServiceMonitoring() {
        var subscribed = subscribedFixture();
        return authorizationTests(() -> apiClient.producersDashboard().getProducerEServiceMonitoring()
                .eserviceIdPath(subscribed.eserviceId())
                .descriptorIdPath(subscribed.descriptorId()));
    }

    @TestFactory
    Stream<DynamicTest> getProducerEServiceMonitoringArchiving() {
        var archiving = archivingFixture();
        return authorizationTests(() -> apiClient.producersDashboard().getProducerEServiceMonitoringArchiving()
                .eserviceIdPath(archiving.eserviceId())
                .offsetQuery(OFFSET).limitQuery(LIMIT));
    }

    @TestFactory
    Stream<DynamicTest> getProducerEServiceMonitoringSaturation() {
        var subscribed = subscribedFixture();
        return authorizationTests(() -> apiClient.producersDashboard().getProducerEServiceMonitoringSaturation()
                .eserviceIdPath(subscribed.eserviceId())
                .descriptorIdPath(subscribed.descriptorId())
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(SaturationSortBy.PERCENTAGE_DESC.getValue()));
    }

    @TestFactory
    Stream<DynamicTest> getProducerEServiceMonitoringArchivingAgreements() {
        var archiving = archivingFixture();
        return authorizationTests(() -> apiClient.producersDashboard().getProducerEServiceMonitoringArchivingAgreements()
                .eserviceIdPath(archiving.eserviceId())
                .descriptorIdPath(archiving.descriptorId())
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(DateNameSortBy.DATE_DESC.getValue()));
    }

    @TestFactory
    Stream<DynamicTest> getProducerEServiceMonitoringConsumerPurposes() {
        var subscribed = subscribedFixture();
        return authorizationTests(() -> apiClient.producersDashboard().getProducerEServiceMonitoringConsumerPurposes()
                .eserviceIdPath(subscribed.eserviceId())
                .descriptorIdPath(subscribed.descriptorId())
                .consumerIdPath(CONSUMER.getOrganizationId())
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(DateNameSortBy.DATE_DESC.getValue())
                .statesQuery(PurposeVersionState.ACTIVE.getValue(), PurposeVersionState.SUSPENDED.getValue())
                .includeArchivedQuery(false));
    }

    // The supplier creates a fresh API operation only after authentication with the role under test.
    private Stream<DynamicTest> authorizationTests(Supplier<?> call) {
        return Stream.concat(
                validator.as(PRODUCER, ALLOWED_ROLES)
                        .apiCalls(call)
                        .expectedStatus(DEFAULT_SUCCESS_STATUS_CODE)
                        .tests(),
                validator.as(PRODUCER, FORBIDDEN_ROLES)
                        .apiCalls(call)
                        .expectedStatus(403)
                        .tests()
        );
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
                        && service.findDescriptor(fixture.descriptorId()).getState()
                                == EServiceDescriptorState.ARCHIVING);
        return fixture;
    }

    private record DashboardFixture(UUID eserviceId, UUID descriptorId) {}
}
