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
import it.pagopa.interop.generated.openapi.clients.bff.model.Agreement;
import it.pagopa.interop.generated.openapi.clients.bff.model.AgreementApprovalPolicy;
import it.pagopa.interop.generated.openapi.clients.bff.model.AgreementState;
import it.pagopa.interop.generated.openapi.clients.bff.model.AgreementsEService;
import it.pagopa.interop.generated.openapi.clients.bff.model.ArchivingSchedule;
import it.pagopa.interop.generated.openapi.clients.bff.model.ArchivingScope;
import it.pagopa.interop.generated.openapi.clients.bff.model.CatalogDescriptorEService;
import it.pagopa.interop.generated.openapi.clients.bff.model.CatalogEServiceDescriptor;
import it.pagopa.interop.generated.openapi.clients.bff.model.CertifiedAttributesResponse;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactAgreement;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactDescriptor;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactOrganization;
import it.pagopa.interop.generated.openapi.clients.bff.model.DeclaredAttributesResponse;
import it.pagopa.interop.generated.openapi.clients.bff.model.DescriptorAttributes;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceDescriptorState;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceDoc;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceMode;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceTechnology;
import it.pagopa.interop.generated.openapi.clients.bff.model.ExternalId;
import it.pagopa.interop.generated.openapi.clients.bff.model.GracePeriodDays;
import it.pagopa.interop.generated.openapi.clients.bff.model.Pagination;
import it.pagopa.interop.generated.openapi.clients.bff.model.Purposes;
import it.pagopa.interop.generated.openapi.clients.bff.model.TenantAttributes;
import it.pagopa.interop.generated.openapi.clients.bff.model.TenantKind;
import it.pagopa.interop.generated.openapi.clients.bff.model.VerifiedAttributesResponse;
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

    static final String AGREEMENT_ID = "19941000-0000-4000-8000-000000000001";
    static final String ESERVICE_ID = "19941000-0000-4000-8000-000000000002";
    static final String DESCRIPTOR_V1_ID = "19941000-0000-4000-8000-000000000003";
    static final String DESCRIPTOR_V2_ID = "19941000-0000-4000-8000-000000000004";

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

    // Test-local data: every value is declared on the actual generated BFF DTOs.
    private static final UUID CONSUMER_ID = Tenant.COMUNE_DI_MILANO.getOrganizationId();
    private static final UUID PRODUCER_ID = Tenant.PAGO_PA.getOrganizationId();
    private static final UUID AGREEMENT_UUID = UUID.fromString(AGREEMENT_ID);
    private static final UUID ESERVICE_UUID = UUID.fromString(ESERVICE_ID);
    private static final UUID V1 = UUID.fromString(DESCRIPTOR_V1_ID);
    private static final UUID V2 = UUID.fromString(DESCRIPTOR_V2_ID);
    private static final String ESERVICE_NAME = "QA-19941 - EService version alerts";
    private static final String AUDIENCE = "https://qa-19941.example.invalid/eservice";
    private static final String ARCHIVABLE_ON = "2027-01-30T00:00:00Z";
    private static final String ARCHIVING_REASON = "Synthetic QA dataset: scheduled service retirement.";

    public static final class ArchivingDescriptorMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);
            var agreement = agreementBase().descriptorId(V1)
                    .eservice(agreementEService().version("1").activeDescriptor(publishedV2()));
            var linked = descriptorV1().state(EServiceDescriptorState.ARCHIVING)
                    .archivingSchedule(descriptorSchedule())
                    .eservice(catalogBase().descriptors(List.of(archivingV1(), publishedV2()))
                            .activeDescriptor(publishedV2()).isSubscribed(true)
                            .agreements(List.of(compactAgreement().canBeUpgraded(true))));
            var latest = descriptorV2().state(EServiceDescriptorState.PUBLISHED)
                    .eservice(catalogBase().descriptors(List.of(archivingV1(), publishedV2()))
                            .activeDescriptor(publishedV2()).isSubscribed(false).agreements(List.of()));
            agreementDetail(mock, agreement);
            descriptorDetail(mock, "descriptor-v1", V1, linked).mustBeCalled();
            descriptorDetail(mock, "descriptor-v2", V2, latest);
        }
    }

    public static final class ArchivingEServiceMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);
            var agreement = agreementBase().descriptorId(V1)
                    .eservice(agreementEService().version("1").activeDescriptor(archivingV2()));
            var linked = descriptorV1().state(EServiceDescriptorState.ARCHIVING)
                    .archivingSchedule(eserviceSchedule())
                    .eservice(catalogBase().descriptors(List.of(archivingV1(), archivingV2()))
                            .activeDescriptor(archivingV2()).isSubscribed(true).archivingReason(ARCHIVING_REASON)
                            .agreements(List.of(compactAgreement().canBeUpgraded(false))));
            var latest = descriptorV2().state(EServiceDescriptorState.ARCHIVING)
                    .archivingSchedule(eserviceSchedule())
                    .eservice(catalogBase().descriptors(List.of(archivingV1(), archivingV2()))
                            .activeDescriptor(archivingV2()).isSubscribed(false).archivingReason(ARCHIVING_REASON)
                            .agreements(List.of()));
            agreementDetail(mock, agreement);
            descriptorDetail(mock, "descriptor-v1", V1, linked).mustBeCalled();
            descriptorDetail(mock, "descriptor-v2", V2, latest);
        }
    }

    public static final class ArchivingEServiceLatestVersionMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);
            var agreement = agreementBase().descriptorId(V2)
                    .eservice(agreementEService().version("2").activeDescriptor(archivingV2()));
            var linked = descriptorV2().state(EServiceDescriptorState.ARCHIVING)
                    .archivingSchedule(eserviceSchedule())
                    .eservice(catalogBase().descriptors(List.of(archivingV1(), archivingV2()))
                            .activeDescriptor(archivingV2()).isSubscribed(true).archivingReason(ARCHIVING_REASON)
                            .agreements(List.of(compactAgreement().canBeUpgraded(false))));
            agreementDetail(mock, agreement);
            descriptorDetail(mock, "descriptor-v2", V2, linked).mustBeCalled();
        }
    }

    public static final class ArchivingDescriptorAndEServiceMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);
            var agreement = agreementBase().descriptorId(V1)
                    .eservice(agreementEService().version("1").activeDescriptor(archivingV2()));
            var linked = descriptorV1().state(EServiceDescriptorState.ARCHIVING)
                    .archivingSchedule(descriptorSchedule())
                    .eservice(catalogBase().descriptors(List.of(archivingV1(), archivingV2()))
                            .activeDescriptor(archivingV2()).isSubscribed(true).archivingReason(ARCHIVING_REASON)
                            .agreements(List.of(compactAgreement().canBeUpgraded(false))));
            var latest = descriptorV2().state(EServiceDescriptorState.ARCHIVING)
                    .archivingSchedule(eserviceSchedule())
                    .eservice(catalogBase().descriptors(List.of(archivingV1(), archivingV2()))
                            .activeDescriptor(archivingV2()).isSubscribed(false).archivingReason(ARCHIVING_REASON)
                            .agreements(List.of()));

            mock.on(GET_AGREEMENT_BY_ID).id("agreement-detail").pathParam("agreementId", AGREEMENT_UUID)
                    .respondWith(agreement).mustBeCalled();

            mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
                    .id("descriptor-v1")
                    .pathParam("eserviceId", ESERVICE_UUID)
                    .pathParam("descriptorId", V1)
                    .respondWith(linked)
                    .mustBeCalled();

            mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR).id("descriptor-v2")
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

    private static void agreementDetail(ApiMockBuilder mock, Agreement agreement) {
        mock.on(GET_AGREEMENT_BY_ID).id("agreement-detail").pathParam("agreementId", AGREEMENT_UUID)
                .respondWith(agreement).mustBeCalled();
    }

    private static ApiMockBuilder.RuleBuilder descriptorDetail(ApiMockBuilder mock, String ruleId, UUID id,
                                                               CatalogEServiceDescriptor descriptor) {
        return mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR).id(ruleId)
                .pathParam("eserviceId", ESERVICE_UUID).pathParam("descriptorId", id).respondWith(descriptor);
    }

    private static Agreement agreementBase() {
        return new Agreement().id(AGREEMENT_UUID).producer(producer()).consumer(consumer())
                .state(AgreementState.ACTIVE).verifiedAttributes(List.of()).certifiedAttributes(List.of())
                .certifiedDiscreteAttributes(List.of()).declaredAttributes(List.of())
                .suspendedByConsumer(false).suspendedByProducer(false).suspendedByPlatform(false)
                .isContractPresent(false).consumerDocuments(List.of()).createdAt("2026-10-02T10:00:00Z")
                .updatedAt("2026-12-01T11:00:00Z").isDocumentReady(false);
    }

    private static CompactOrganization producer() {
        return new CompactOrganization().id(PRODUCER_ID).name("PagoPA").kind(TenantKind.GSP);
    }

    private static it.pagopa.interop.generated.openapi.clients.bff.model.Tenant consumer() {
        return new it.pagopa.interop.generated.openapi.clients.bff.model.Tenant().id(CONSUMER_ID)
                .selfcareId(Tenant.COMUNE_DI_MILANO.getSelfcareId())
                .externalId(new ExternalId().origin("IPA").value("c_f205"))
                .name("Comune di Milano").features(List.of())
                .attributes(new TenantAttributes().certified(List.of()).declared(List.of()).verified(List.of()))
                .createdAt("2026-10-01T10:00:00Z");
    }

    private static AgreementsEService agreementEService() {
        return new AgreementsEService().id(ESERVICE_UUID).name(ESERVICE_NAME);
    }

    private static CatalogDescriptorEService catalogBase() {
        return new CatalogDescriptorEService().id(ESERVICE_UUID).name(ESERVICE_NAME).producer(producer())
                .description("Synthetic dataset for version alert browser contracts.")
                .technology(EServiceTechnology.REST).mode(EServiceMode.DELIVER).riskAnalysis(List.of())
                .isMine(false).hasCertifiedAttributes(true).hasProducerKeychain(false).hasProducerKeychainKeys(false)
                .isSignalHubEnabled(false).isConsumerDelegable(false).isClientAccessDelegable(false)
                .personalData(false).asyncExchange(false);
    }

    private static CompactAgreement compactAgreement() {
        return new CompactAgreement().id(AGREEMENT_UUID).state(AgreementState.ACTIVE).consumerId(CONSUMER_ID);
    }

    private static CompactDescriptor archivingV1() {
        return new CompactDescriptor().id(V1).version("1").state(EServiceDescriptorState.ARCHIVING)
                .audience(List.of(AUDIENCE)).archivableOn(ARCHIVABLE_ON);
    }

    private static CompactDescriptor publishedV2() {
        return new CompactDescriptor().id(V2).version("2").state(EServiceDescriptorState.PUBLISHED).audience(List.of(AUDIENCE));
    }

    private static CompactDescriptor archivingV2() {
        return new CompactDescriptor().id(V2).version("2").state(EServiceDescriptorState.ARCHIVING)
                .audience(List.of(AUDIENCE)).archivableOn(ARCHIVABLE_ON);
    }

    private static CatalogEServiceDescriptor descriptorV1() {
        var descriptor = descriptorBase().id(V1).version("1").description("Synthetic descriptor version 1")
                .publishedAt("2026-10-01T10:00:00Z").deprecatedAt("2026-11-01T10:00:00Z");
        descriptor.setInterface(interfaceDoc("19941000-0000-4000-8000-000000000005"));
        return descriptor;
    }

    private static CatalogEServiceDescriptor descriptorV2() {
        var descriptor = descriptorBase().id(V2).version("2").description("Synthetic descriptor version 2")
                .publishedAt("2026-11-01T10:00:00Z");
        descriptor.setInterface(interfaceDoc("19941000-0000-4000-8000-000000000006"));
        return descriptor;
    }

    private static CatalogEServiceDescriptor descriptorBase() {
        return new CatalogEServiceDescriptor().docs(List.of())
                .attributes(new DescriptorAttributes().certified(List.of()).declared(List.of()).verified(List.of()))
                .audience(List.of(AUDIENCE)).voucherLifespan(60).dailyCallsPerConsumer(100).dailyCallsTotal(1000)
                .agreementApprovalPolicy(AgreementApprovalPolicy.AUTOMATIC);
    }

    private static EServiceDoc interfaceDoc(String id) {
        return new EServiceDoc().id(UUID.fromString(id)).name("openapi.yaml").prettyName("Specifica API")
                .contentType("application/yaml").checksum("a".repeat(64));
    }

    private static ArchivingSchedule descriptorSchedule() {
        return new ArchivingSchedule().archivableOn(ARCHIVABLE_ON).startedAt("2026-12-01T10:00:00Z")
                .scope(ArchivingScope.DESCRIPTOR).gracePeriodDays(GracePeriodDays.fromValue(60));
    }

    private static ArchivingSchedule eserviceSchedule() {
        return new ArchivingSchedule().archivableOn(ARCHIVABLE_ON).startedAt("2026-12-01T11:00:00Z")
                .scope(ArchivingScope.ESERVICE).gracePeriodDays(GracePeriodDays.fromValue(60));
    }
}
