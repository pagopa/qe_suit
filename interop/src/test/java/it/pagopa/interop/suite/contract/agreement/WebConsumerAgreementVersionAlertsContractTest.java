package it.pagopa.interop.suite.contract.agreement;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.mocking.ApiMock;
import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;
import it.pagopa.infrastructure.suit.mocking.ApiMockScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.agreement.infrastructure.page.ConsumerAgreementPage;
import it.pagopa.interop.generated.openapi.clients.bff.model.ArchivingScope;
import it.pagopa.interop.generated.openapi.clients.bff.model.CertifiedAttributesResponse;
import it.pagopa.interop.generated.openapi.clients.bff.model.DeclaredAttributesResponse;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceDescriptorState;
import it.pagopa.interop.generated.openapi.clients.bff.model.Pagination;
import it.pagopa.interop.generated.openapi.clients.bff.model.Purposes;
import it.pagopa.interop.generated.openapi.clients.bff.model.VerifiedAttributesResponse;
import it.pagopa.interop.suite.contract.mock.AgreementMock;
import it.pagopa.interop.suite.contract.mock.AgreementsEServiceMock;
import it.pagopa.interop.suite.contract.mock.ArchivingScheduleMock;
import it.pagopa.interop.suite.contract.mock.CatalogDescriptorEServiceMock;
import it.pagopa.interop.suite.contract.mock.CatalogEServiceDescriptorMock;
import it.pagopa.interop.suite.contract.mock.CompactAgreementMock;
import it.pagopa.interop.suite.contract.mock.CompactDescriptorMock;
import it.pagopa.interop.suite.contract.mock.EServiceDocMock;
import it.pagopa.interop.suite.contract.mock.MockIds;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Browser contract for version alerts, using synthetic agreement and catalog data.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = "channel.web.browser=chrome"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebConsumerAgreementVersionAlertsContractTest {

    static final String AGREEMENT_ID = MockIds.AGREEMENT_ID.toString();
    static final String ESERVICE_ID = MockIds.ESERVICE_ID.toString();
    static final String DESCRIPTOR_V1_ID = MockIds.DESCRIPTOR_V1_ID.toString();
    static final String DESCRIPTOR_V2_ID = MockIds.DESCRIPTOR_V2_ID.toString();

    private static final String UPDATE_AVAILABLE = "Questa versione dell’e-service è obsoleta, ma è ancora attiva. È disponibile una nuova versione.";
    private static final String OBSOLETE = "Questa versione dell’e-service è obsoleta, ma è ancora attiva.";
    private static final String ESERVICE_ARCHIVING_PREFIX = "Questo e-service sarà archiviato il giorno ";

    private final WebBrowserContractValidator webContractValidator;

    @ApiMock(ArchivingDescriptorMock.class)
    @TestFactory
    Stream<DynamicTest> agreementOnArchivingDescriptorWithNewerVersionMustShowUpdateAvailableBanner() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(ConsumerAgreementPage.class, AGREEMENT_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Should see banner for agreement update to newer version",
                        page -> {
                        },
                        page ->
                                assertThat(readAlertMessages(page))
                                        .as("Agreement alert messages")
                                        .contains(UPDATE_AVAILABLE)
                                        .doesNotContain(OBSOLETE)
                )));
    }

    @ApiMock(ArchivingEServiceMock.class)
    @TestFactory
    Stream<DynamicTest> agreementOnOlderVersionOfArchivingEServiceMustShowObsoleteBanner() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(ConsumerAgreementPage.class, AGREEMENT_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Should see obsolete version banner when e-service is archiving",
                        page -> {
                        },
                        page ->
                                assertThat(readAlertMessages(page))
                                        .as("Agreement alert messages")
                                        .contains(OBSOLETE)
                                        .doesNotContain(UPDATE_AVAILABLE)
                )));
    }

    @ApiMock(ArchivingEServiceLatestVersionMock.class)
    @TestFactory
    Stream<DynamicTest> agreementOnLatestVersionOfArchivingEServiceMustNotShowAnyObsoleteBanner() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(ConsumerAgreementPage.class, AGREEMENT_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Should see no obsolete banner when e-service is archiving and agreement uses latest version",
                        page -> {
                        },
                        page ->
                                assertThat(readAlertMessages(page))
                                        .as("Agreement alert messages")
                                        .anyMatch(message -> message.startsWith(ESERVICE_ARCHIVING_PREFIX))
                                        .doesNotContain(UPDATE_AVAILABLE, OBSOLETE)
                )));
    }

    @ApiMock(ArchivingDescriptorAndEServiceMock.class)
    @TestFactory
    Stream<DynamicTest> agreementOnArchivingDescriptorOfArchivingEServiceMustShowObsoleteBanner() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(ConsumerAgreementPage.class, AGREEMENT_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Should see obsolete version banner when descriptor and e-service are archiving",
                        page -> {
                        },
                        page ->
                                assertThat(readAlertMessages(page))
                                        .as("Agreement alert messages")
                                        .contains(OBSOLETE)
                                        .doesNotContain(UPDATE_AVAILABLE)
                )));
    }

    private List<String> readAlertMessages(ConsumerAgreementPage page) {
        return page.alerts().stream()
                .map(alert -> alert.message().read())
                .toList();
    }

    // Scenario-specific values; reusable defaults live in contract.mock.
    private static final UUID CONSUMER_ID = Tenant.COMUNE_DI_MILANO.getOrganizationId();
    private static final UUID PRODUCER_ID = Tenant.PAGO_PA.getOrganizationId();
    private static final UUID AGREEMENT_UUID = MockIds.AGREEMENT_ID;
    private static final UUID ESERVICE_UUID = MockIds.ESERVICE_ID;
    private static final UUID V1 = MockIds.DESCRIPTOR_V1_ID;
    private static final UUID V2 = MockIds.DESCRIPTOR_V2_ID;
    private static final String ARCHIVABLE_ON = "2027-01-30T00:00:00Z";
    private static final String ARCHIVING_REASON = "Synthetic QA dataset: scheduled service retirement.";

    public static final class ArchivingDescriptorMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);

            var previousVersion = new CompactDescriptorMock()
                    .id(V1).version("1").state(EServiceDescriptorState.ARCHIVING)
                    .archivableOn(ARCHIVABLE_ON);
            var activeVersion = new CompactDescriptorMock()
                    .id(V2).version("2").state(EServiceDescriptorState.PUBLISHED);
            var versions = List.of(previousVersion, activeVersion);

            var agreement = new AgreementMock()
                    .descriptorId(V1)
                    .eservice(new AgreementsEServiceMock().version("1")
                            .activeDescriptor(activeVersion));

            var linked = new CatalogEServiceDescriptorMock()
                    .id(V1).version("1")
                    .description("Synthetic descriptor version 1")
                    .state(EServiceDescriptorState.ARCHIVING)
                    .publishedAt("2026-10-01T10:00:00Z")
                    .deprecatedAt("2026-11-01T10:00:00Z")
                    .archivingSchedule(new ArchivingScheduleMock()
                            .archivableOn(ARCHIVABLE_ON).startedAt("2026-12-01T10:00:00Z")
                            .scope(ArchivingScope.DESCRIPTOR))
                    .eservice(new CatalogDescriptorEServiceMock()
                            .descriptors(versions).activeDescriptor(activeVersion)
                            .isSubscribed(true)
                            .agreements(List.of(new CompactAgreementMock().canBeUpgraded(true))));
            linked.setInterface(new EServiceDocMock().id(MockIds.INTERFACE_V1_ID));

            var latest = new CatalogEServiceDescriptorMock()
                    .id(V2).version("2")
                    .description("Synthetic descriptor version 2")
                    .state(EServiceDescriptorState.PUBLISHED)
                    .publishedAt("2026-11-01T10:00:00Z")
                    .eservice(new CatalogDescriptorEServiceMock()
                            .descriptors(versions).activeDescriptor(activeVersion)
                            .isSubscribed(false)
                            .agreements(List.of()));
            latest.setInterface(new EServiceDocMock().id(MockIds.INTERFACE_V2_ID));

            mock.on(GET_AGREEMENT_BY_ID)
                    .id("agreement-detail")
                    .pathParam("agreementId", AGREEMENT_UUID)
                    .respondWith(agreement)
                    .mustBeCalled();

            mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
                    .id("descriptor-v1")
                    .pathParam("eserviceId", ESERVICE_UUID)
                    .pathParam("descriptorId", V1)
                    .respondWith(linked)
                    .mustBeCalled();

            mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
                    .id("descriptor-v2")
                    .pathParam("eserviceId", ESERVICE_UUID)
                    .pathParam("descriptorId", V2)
                    .respondWith(latest);
        }
    }

    public static final class ArchivingEServiceMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);

            var previousVersion = new CompactDescriptorMock()
                    .id(V1).version("1").state(EServiceDescriptorState.ARCHIVING)
                    .archivableOn(ARCHIVABLE_ON);
            var activeVersion = new CompactDescriptorMock()
                    .id(V2).version("2").state(EServiceDescriptorState.ARCHIVING)
                    .archivableOn(ARCHIVABLE_ON);
            var versions = List.of(previousVersion, activeVersion);

            var agreement = new AgreementMock()
                    .descriptorId(V1)
                    .eservice(new AgreementsEServiceMock().version("1")
                            .activeDescriptor(activeVersion));

            var linked = new CatalogEServiceDescriptorMock()
                    .id(V1).version("1")
                    .description("Synthetic descriptor version 1")
                    .state(EServiceDescriptorState.ARCHIVING)
                    .publishedAt("2026-10-01T10:00:00Z")
                    .deprecatedAt("2026-11-01T10:00:00Z")
                    .archivingSchedule(new ArchivingScheduleMock()
                            .archivableOn(ARCHIVABLE_ON).startedAt("2026-12-01T11:00:00Z")
                            .scope(ArchivingScope.ESERVICE))
                    .eservice(new CatalogDescriptorEServiceMock()
                            .descriptors(versions).activeDescriptor(activeVersion)
                            .isSubscribed(true)
                            .archivingReason(ARCHIVING_REASON)
                            .agreements(List.of(new CompactAgreementMock().canBeUpgraded(false))));
            linked.setInterface(new EServiceDocMock().id(MockIds.INTERFACE_V1_ID));

            var latest = new CatalogEServiceDescriptorMock()
                    .id(V2).version("2")
                    .description("Synthetic descriptor version 2")
                    .state(EServiceDescriptorState.ARCHIVING)
                    .publishedAt("2026-11-01T10:00:00Z")
                    .archivingSchedule(new ArchivingScheduleMock()
                            .archivableOn(ARCHIVABLE_ON).startedAt("2026-12-01T11:00:00Z")
                            .scope(ArchivingScope.ESERVICE))
                    .eservice(new CatalogDescriptorEServiceMock()
                            .descriptors(versions).activeDescriptor(activeVersion)
                            .isSubscribed(false)
                            .archivingReason(ARCHIVING_REASON)
                            .agreements(List.of()));
            latest.setInterface(new EServiceDocMock().id(MockIds.INTERFACE_V2_ID));

            mock.on(GET_AGREEMENT_BY_ID)
                    .id("agreement-detail")
                    .pathParam("agreementId", AGREEMENT_UUID)
                    .respondWith(agreement)
                    .mustBeCalled();

            mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
                    .id("descriptor-v1")
                    .pathParam("eserviceId", ESERVICE_UUID)
                    .pathParam("descriptorId", V1)
                    .respondWith(linked)
                    .mustBeCalled();

            mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
                    .id("descriptor-v2")
                    .pathParam("eserviceId", ESERVICE_UUID)
                    .pathParam("descriptorId", V2)
                    .respondWith(latest);
        }
    }

    public static final class ArchivingEServiceLatestVersionMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);

            var previousVersion = new CompactDescriptorMock()
                    .id(V1).version("1").state(EServiceDescriptorState.ARCHIVING)
                    .archivableOn(ARCHIVABLE_ON);
            var activeVersion = new CompactDescriptorMock()
                    .id(V2).version("2").state(EServiceDescriptorState.ARCHIVING)
                    .archivableOn(ARCHIVABLE_ON);
            var versions = List.of(previousVersion, activeVersion);

            var agreement = new AgreementMock()
                    .descriptorId(V2)
                    .eservice(new AgreementsEServiceMock().version("2")
                            .activeDescriptor(activeVersion));

            var linked = new CatalogEServiceDescriptorMock()
                    .id(V2).version("2")
                    .description("Synthetic descriptor version 2")
                    .state(EServiceDescriptorState.ARCHIVING)
                    .publishedAt("2026-11-01T10:00:00Z")
                    .archivingSchedule(new ArchivingScheduleMock()
                            .archivableOn(ARCHIVABLE_ON).startedAt("2026-12-01T11:00:00Z")
                            .scope(ArchivingScope.ESERVICE))
                    .eservice(new CatalogDescriptorEServiceMock()
                            .descriptors(versions).activeDescriptor(activeVersion)
                            .isSubscribed(true)
                            .archivingReason(ARCHIVING_REASON)
                            .agreements(List.of(new CompactAgreementMock().canBeUpgraded(false))));
            linked.setInterface(new EServiceDocMock().id(MockIds.INTERFACE_V2_ID));

            mock.on(GET_AGREEMENT_BY_ID)
                    .id("agreement-detail")
                    .pathParam("agreementId", AGREEMENT_UUID)
                    .respondWith(agreement)
                    .mustBeCalled();

            mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
                    .id("descriptor-v2")
                    .pathParam("eserviceId", ESERVICE_UUID)
                    .pathParam("descriptorId", V2)
                    .respondWith(linked)
                    .mustBeCalled();
        }
    }

    public static final class ArchivingDescriptorAndEServiceMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);

            var previousVersion = new CompactDescriptorMock()
                    .id(V1).version("1").state(EServiceDescriptorState.ARCHIVING)
                    .archivableOn(ARCHIVABLE_ON);
            var activeVersion = new CompactDescriptorMock()
                    .id(V2).version("2").state(EServiceDescriptorState.ARCHIVING)
                    .archivableOn(ARCHIVABLE_ON);
            var versions = List.of(previousVersion, activeVersion);

            var agreement = new AgreementMock()
                    .descriptorId(V1)
                    .eservice(new AgreementsEServiceMock().version("1")
                            .activeDescriptor(activeVersion));

            var linked = new CatalogEServiceDescriptorMock()
                    .id(V1).version("1")
                    .description("Synthetic descriptor version 1")
                    .state(EServiceDescriptorState.ARCHIVING)
                    .publishedAt("2026-10-01T10:00:00Z")
                    .deprecatedAt("2026-11-01T10:00:00Z")
                    .archivingSchedule(new ArchivingScheduleMock()
                            .archivableOn(ARCHIVABLE_ON).startedAt("2026-12-01T10:00:00Z")
                            .scope(ArchivingScope.DESCRIPTOR))
                    .eservice(new CatalogDescriptorEServiceMock()
                            .descriptors(versions).activeDescriptor(activeVersion)
                            .isSubscribed(true)
                            .archivingReason(ARCHIVING_REASON)
                            .agreements(List.of(new CompactAgreementMock().canBeUpgraded(false))));
            linked.setInterface(new EServiceDocMock().id(MockIds.INTERFACE_V1_ID));

            var latest = new CatalogEServiceDescriptorMock()
                    .id(V2).version("2")
                    .description("Synthetic descriptor version 2")
                    .state(EServiceDescriptorState.ARCHIVING)
                    .publishedAt("2026-11-01T10:00:00Z")
                    .archivingSchedule(new ArchivingScheduleMock()
                            .archivableOn(ARCHIVABLE_ON).startedAt("2026-12-01T11:00:00Z")
                            .scope(ArchivingScope.ESERVICE))
                    .eservice(new CatalogDescriptorEServiceMock()
                            .descriptors(versions).activeDescriptor(activeVersion)
                            .isSubscribed(false)
                            .archivingReason(ARCHIVING_REASON)
                            .agreements(List.of()));
            latest.setInterface(new EServiceDocMock().id(MockIds.INTERFACE_V2_ID));

            mock.on(GET_AGREEMENT_BY_ID)
                    .id("agreement-detail")
                    .pathParam("agreementId", AGREEMENT_UUID)
                    .respondWith(agreement)
                    .mustBeCalled();

            mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
                    .id("descriptor-v1")
                    .pathParam("eserviceId", ESERVICE_UUID)
                    .pathParam("descriptorId", V1)
                    .respondWith(linked)
                    .mustBeCalled();

            mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
                    .id("descriptor-v2")
                    .pathParam("eserviceId", ESERVICE_UUID)
                    .pathParam("descriptorId", V2)
                    .respondWith(latest);
        }
    }

    private static void common(ApiMockBuilder mock) {
        mock.baseUrl("${interop.web.mock.bff-base-url:${interop.api.base-url.bff}}");
        // Viewing details must not trigger an upgrade. Guard this distinct operation explicitly.
        mock.on(UPGRADE_AGREEMENT).id("no-agreement-upgrade").mustNotBeCalled();
        mock.on(GET_CERTIFIED_ATTRIBUTES).id("tenant-certified-attributes")
                .pathParam("tenantId", CONSUMER_ID).respondWith(new CertifiedAttributesResponse().attributes(List.of()));
        mock.on(GET_DECLARED_ATTRIBUTES).id("tenant-declared-attributes")
                .pathParam("tenantId", CONSUMER_ID).respondWith(new DeclaredAttributesResponse().attributes(List.of()));
        mock.on(GET_VERIFIED_ATTRIBUTES).id("tenant-verified-attributes")
                .pathParam("tenantId", CONSUMER_ID).respondWith(new VerifiedAttributesResponse().attributes(List.of()));
        mock.on(GET_CONSUMER_PURPOSES).id("agreement-purposes")
                .query("limit", 50).query("offset", 0).query("producersIds", PRODUCER_ID).query("eservicesIds", ESERVICE_UUID)
                .respondWith(new Purposes().results(List.of())
                        .pagination(new Pagination().offset(0).limit(50).totalCount(0)));
        mock.on(MARK_NOTIFICATIONS_AS_READ_BY_ENTITY_ID).id("mark-agreement-notifications-read")
                .pathParam("entityId", AGREEMENT_UUID).respondWithoutBody();
    }
}
