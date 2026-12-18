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
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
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
@Execution(ExecutionMode.SAME_THREAD)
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

    @TestFactory
    Stream<DynamicTest> dashboardAuthorization() {
        // Prepare the fixtures once for both groups. Each supplier then creates a fresh
        // API operation only after authentication with the role under test.
        var subscribed = subscribedFixture();
        var archiving = archivingFixture();
        var calls = dashboardApiCalls(subscribed, archiving);

        return Stream.concat(
                validator.as(PRODUCER, ALLOWED_ROLES)
                        .apiCalls(calls)
                        .expectedStatus(DEFAULT_SUCCESS_STATUS_CODE)
                        .tests(),
                validator.as(PRODUCER, FORBIDDEN_ROLES)
                        .apiCalls(calls)
                        .expectedStatus(403)
                        .tests()
        );
    }

    /**
     * Order follows BffProducerDashboardContractTest: api#1 through api#10.
     * Path and query parameters are valid for the selected producer and fixture.
     */
    private Supplier<?>[] dashboardApiCalls(DashboardFixture subscribed, DashboardFixture archiving) {
        return new Supplier<?>[]{
                // api#1 - Overview
                () -> apiClient.producersDashboard().getProducerDashboard(),

                // api#2 - Overview archiving
                () -> apiClient.producersDashboard().getProducerDashboardArchiving()
                        .offsetQuery(OFFSET).limitQuery(LIMIT),

                // api#3 - Overview saturation
                () -> apiClient.producersDashboard().getProducerDashboardSaturation()
                        .offsetQuery(OFFSET).limitQuery(LIMIT)
                        .sortByQuery(SaturationSortBy.PERCENTAGE_DESC.getValue()),

                // api#4 - Overview consumers
                () -> apiClient.producersDashboard().getProducerDashboardConsumers()
                        .offsetQuery(OFFSET).limitQuery(LIMIT)
                        .sortByQuery(ProducerConsumersSortBy.NAME_ASC.getValue()),

                // api#5 - Consumer detail
                () -> apiClient.producersDashboard().getProducerDashboardConsumer()
                        .consumerIdPath(CONSUMER.getOrganizationId())
                        .offsetQuery(OFFSET).limitQuery(LIMIT)
                        .sortByQuery(ConsumerEServicesSortBy.NAME_ASC.getValue()),

                // api#6 - Monitoring
                () -> apiClient.producersDashboard().getProducerEServiceMonitoring()
                        .eserviceIdPath(subscribed.eserviceId())
                        .descriptorIdPath(subscribed.descriptorId()),

                // api#7 - Monitoring archiving
                () -> apiClient.producersDashboard().getProducerEServiceMonitoringArchiving()
                        .eserviceIdPath(archiving.eserviceId())
                        .offsetQuery(OFFSET).limitQuery(LIMIT),

                // api#8 - Monitoring saturation
                () -> apiClient.producersDashboard().getProducerEServiceMonitoringSaturation()
                        .eserviceIdPath(subscribed.eserviceId())
                        .descriptorIdPath(subscribed.descriptorId())
                        .offsetQuery(OFFSET).limitQuery(LIMIT)
                        .sortByQuery(SaturationSortBy.PERCENTAGE_DESC.getValue()),

                // api#9 - Monitoring archiving agreements
                () -> apiClient.producersDashboard().getProducerEServiceMonitoringArchivingAgreements()
                        .eserviceIdPath(archiving.eserviceId())
                        .descriptorIdPath(archiving.descriptorId())
                        .offsetQuery(OFFSET).limitQuery(LIMIT)
                        .sortByQuery(DateNameSortBy.DATE_DESC.getValue()),

                // api#10 - Monitoring consumer purposes
                () -> apiClient.producersDashboard().getProducerEServiceMonitoringConsumerPurposes()
                        .eserviceIdPath(subscribed.eserviceId())
                        .descriptorIdPath(subscribed.descriptorId())
                        .consumerIdPath(CONSUMER.getOrganizationId())
                        .offsetQuery(OFFSET).limitQuery(LIMIT)
                        .sortByQuery(DateNameSortBy.DATE_DESC.getValue())
                        .statesQuery(PurposeVersionState.ACTIVE.getValue(), PurposeVersionState.SUSPENDED.getValue())
                        .includeArchivedQuery(false)
        };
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
