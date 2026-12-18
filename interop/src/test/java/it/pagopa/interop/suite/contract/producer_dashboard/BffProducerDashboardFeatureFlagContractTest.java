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
import it.pagopa.interop.generated.openapi.clients.bff.model.*;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * RBAC contract test for all ten producer dashboard BFF operations.
 * <p>
 * The same valid requests are executed with all permitted and denied roles.
 * Real producer-owned fixtures keep resource visibility independent of role checks.
 * No frontend mocks or process-service calls are used.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, BffApiContractConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Tag("producer-dashboard")
@Tag("authorization")
public class BffProducerDashboardFeatureFlagContractTest {

    // All six roles have configured users for this tenant.
    private static final Tenant PRODUCER = Tenant.COMUNE_DI_POZZALLO;
    private static final Tenant CONSUMER = Tenant.PAGO_PA;
    private static final int OFFSET = 0;
    private static final int LIMIT = 10;

    // Roles allowed by the BFF authorization layer: the feature flag answers 501.
    private static final List<UserRole> FLAG_CHECKED_ROLES =
            List.of(UserRole.ADMIN, UserRole.API, UserRole.SUPPORT, UserRole.VIEWER, UserRole.API_SECURITY);
    // Roles rejected by the BFF authorization layer before the feature flag is evaluated.
    private static final List<UserRole> UNAUTHORIZED_ROLES = List.of(UserRole.REVIEWER, UserRole.SECURITY);

    private final ApiClient apiClient;
    private final InteropHttpContractValidator validator;
    private final InteropJourney interopJourney;

    public BffProducerDashboardFeatureFlagContractTest(
            ApiClient apiClient,
            @Qualifier("bffInteropHttpContractValidator") InteropHttpContractValidator validator,
            InteropJourney interopJourney) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.interopJourney = interopJourney;
    }

    // Factory names match the BFF operationIds, as required by contract reporting.
    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    Stream<DynamicTest> getProducerDashboard() {
        return featureFlagTests(() -> apiClient.producersDashboard().getProducerDashboard());
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    Stream<DynamicTest> getProducerDashboardArchiving() {
        return featureFlagTests(() -> apiClient.producersDashboard().getProducerDashboardArchiving()
                .offsetQuery(OFFSET).limitQuery(LIMIT));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    Stream<DynamicTest> getProducerDashboardSaturation() {
        return featureFlagTests(() -> apiClient.producersDashboard().getProducerDashboardSaturation()
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(SaturationSortBy.PERCENTAGE_DESC.getValue()));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    Stream<DynamicTest> getProducerDashboardConsumers() {
        return featureFlagTests(() -> apiClient.producersDashboard().getProducerDashboardConsumers()
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(ProducerConsumersSortBy.NAME_ASC.getValue()));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    Stream<DynamicTest> getProducerDashboardConsumer() {
        return featureFlagTests(() -> apiClient.producersDashboard().getProducerDashboardConsumer()
                .consumerIdPath(CONSUMER.getOrganizationId())
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(ConsumerEServicesSortBy.NAME_ASC.getValue()));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    Stream<DynamicTest> getProducerEServiceMonitoring() {
        var subscribed = subscribedFixture();
        return featureFlagTests(() -> apiClient.producersDashboard().getProducerEServiceMonitoring()
                .eserviceIdPath(subscribed.eserviceId())
                .descriptorIdPath(subscribed.descriptorId()));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    Stream<DynamicTest> getProducerEServiceMonitoringArchiving() {
        var archiving = archivingFixture();
        return featureFlagTests(() -> apiClient.producersDashboard().getProducerEServiceMonitoringArchiving()
                .eserviceIdPath(archiving.eserviceId())
                .offsetQuery(OFFSET).limitQuery(LIMIT));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    Stream<DynamicTest> getProducerEServiceMonitoringSaturation() {
        var subscribed = subscribedFixture();
        return featureFlagTests(() -> apiClient.producersDashboard().getProducerEServiceMonitoringSaturation()
                .eserviceIdPath(subscribed.eserviceId())
                .descriptorIdPath(subscribed.descriptorId())
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(SaturationSortBy.PERCENTAGE_DESC.getValue()));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    Stream<DynamicTest> getProducerEServiceMonitoringArchivingAgreements() {
        var archiving = archivingFixture();
        return featureFlagTests(() -> apiClient.producersDashboard().getProducerEServiceMonitoringArchivingAgreements()
                .eserviceIdPath(archiving.eserviceId())
                .descriptorIdPath(archiving.descriptorId())
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(DateNameSortBy.DATE_DESC.getValue()));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    Stream<DynamicTest> getProducerEServiceMonitoringConsumerPurposes() {
        var subscribed = subscribedFixture();
        return featureFlagTests(() -> apiClient.producersDashboard().getProducerEServiceMonitoringConsumerPurposes()
                .eserviceIdPath(subscribed.eserviceId())
                .descriptorIdPath(subscribed.descriptorId())
                .consumerIdPath(CONSUMER.getOrganizationId())
                .offsetQuery(OFFSET).limitQuery(LIMIT)
                .sortByQuery(DateNameSortBy.DATE_DESC.getValue())
                .statesQuery(PurposeVersionState.ACTIVE.getValue(), PurposeVersionState.SUSPENDED.getValue())
                .includeArchivedQuery(false));
    }

    private Stream<DynamicTest> featureFlagTests(Supplier<?> call) {
        return Stream.concat(
                validator.as(PRODUCER, FLAG_CHECKED_ROLES)
                        .apiCalls(call)
                        .expectedStatus(501)
                        .tests(),
                validator.as(PRODUCER, UNAUTHORIZED_ROLES)
                        .apiCalls(call)
                        .expectedStatus(403)
                        .tests());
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

    private record DashboardFixture(UUID eserviceId, UUID descriptorId) {
    }
}
