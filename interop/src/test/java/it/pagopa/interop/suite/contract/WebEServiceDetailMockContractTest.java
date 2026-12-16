package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebContractStages;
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
import it.pagopa.interop.generated.openapi.clients.bff.model.AgreementState;
import it.pagopa.interop.generated.openapi.clients.bff.model.ArchivingScope;
import it.pagopa.interop.generated.openapi.clients.bff.model.AttributeKind;
import it.pagopa.interop.generated.openapi.clients.bff.model.CatalogEServiceDescriptor;
import it.pagopa.interop.generated.openapi.clients.bff.model.CertifiedAttributesResponse;
import it.pagopa.interop.generated.openapi.clients.bff.model.CertifiedTenantAttribute;
import it.pagopa.interop.generated.openapi.clients.bff.model.DeclaredAttributesResponse;
import it.pagopa.interop.generated.openapi.clients.bff.model.DescriptorAttribute;
import it.pagopa.interop.generated.openapi.clients.bff.model.DescriptorAttributes;
import it.pagopa.interop.generated.openapi.clients.bff.model.VerifiedAttributesResponse;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactAgreement;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactDescriptor;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceDescriptorState;
import it.pagopa.interop.suite.contract.mock.ArchivingScheduleMock;
import it.pagopa.interop.suite.contract.mock.CatalogDescriptorEServiceMock;
import it.pagopa.interop.suite.contract.mock.CatalogEServiceDescriptorMock;
import it.pagopa.interop.suite.contract.mock.CompactAgreementMock;
import it.pagopa.interop.suite.contract.mock.CompactDescriptorMock;
import it.pagopa.interop.suite.contract.mock.EServiceDocMock;
import it.pagopa.interop.suite.contract.mock.MockIds;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.AgreementUpgradeDialog;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceEntryRequirementsPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceDetailPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.CREATE_AGREEMENT;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_CATALOG_ESERVICE_DESCRIPTOR;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_CERTIFIED_ATTRIBUTES;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_DECLARED_ATTRIBUTES;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_VERIFIED_ATTRIBUTES;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.UPGRADE_AGREEMENT;

/**
 * Combinazioni della richiesta di fruizione nel dettaglio e-service del catalogo,
 * ottenute con risposte BFF sintetiche: lo stato di e-service, versioni e richiesta arriva tutto da
 * GET_CATALOG_ESERVICE_DESCRIPTOR. Un mock per stato, uno scenario per obiettivo.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = "channel.web.browser=chrome"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("private-catalog")
@Tag("private-catalog-2")
@DisplayName("Web Contract Test - Dettaglio e-service, richiesta di fruizione con mock BFF")
public class WebEServiceDetailMockContractTest {

    // Il consumer dei CompactAgreementMock è Comune di Milano
    private static final Tenant PORTAL_USER = Tenant.COMUNE_DI_MILANO;
    private static final UUID ESERVICE_ID = MockIds.ESERVICE_ID;
    private static final UUID V1 = MockIds.DESCRIPTOR_V1_ID;
    private static final UUID V2 = MockIds.DESCRIPTOR_V2_ID;
    private static final String ARCHIVABLE_ON = "2027-01-30T00:00:00Z";
    private static final UUID CERTIFIED_ATTRIBUTE_1 = UUID.fromString("19657000-0000-4000-8000-000000000011");
    private static final UUID CERTIFIED_ATTRIBUTE_2 = UUID.fromString("19657000-0000-4000-8000-000000000012");
    private static final UUID VERIFIED_ATTRIBUTE_1 = UUID.fromString("19657000-0000-4000-8000-000000000021");
    private static final UUID VERIFIED_ATTRIBUTE_2 = UUID.fromString("19657000-0000-4000-8000-000000000022");

    private final WebBrowserContractValidator webContractValidator;

    //----------richiesta in bozza---------
    @ApiMock(DraftAgreementMock.class)
    @TestFactory
    @DisplayName("Verifica dettaglio con richiesta di fruizione in bozza")
    Stream<DynamicTest> draftAgreement() {
        return asPortalUser()
                .on(EServiceDetailPage.class, detailPath(V1))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Completa richiesta",
                                page -> {},
                                page -> page.completeAgreementButton().readAndAssert(EServiceDetailPage.BTN_COMPLETE_AGREEMENT)),
                        new WebScenario<>("Verifica presenza del bottone Richiedi fruizione",
                                page -> {},
                                page -> page.agreementButton().readAndAssert(EServiceDetailPage.BTN_REQUEST_AGREEMENT))
                ));
    }

    //----------richiesta attiva---------
    @ApiMock(ActiveAgreementMock.class)
    @TestFactory
    @DisplayName("Verifica dettaglio con richiesta di fruizione attiva")
    Stream<DynamicTest> activeAgreement() {
        return asPortalUser()
                .on(EServiceDetailPage.class, detailPath(V1))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Visualizza richiesta",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica assenza del bottone Richiedi fruizione",
                                page -> {},
                                page -> Assertions.assertThat(page.agreementButton().exists())
                                        .as("Bottone Richiedi fruizione").isFalse())
                ));
    }

    //----------versione obsoleta, richiesta aggiornabile---------
    @ApiMock(UpgradableAgreementMock.class)
    @TestFactory
    @DisplayName("Verifica dettaglio con richiesta aggiornabile a nuova versione")
    Stream<DynamicTest> upgradableAgreement() {
        return asPortalUser()
                .on(EServiceDetailPage.class, detailPath(V1))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Visualizza richiesta",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica bottone Aggiorna a nuova versione",
                                page -> {},
                                page -> page.upgradeAgreementButton().readAndAssert(EServiceDetailPage.BTN_UPGRADE_AGREEMENT)),
                        new WebScenario<>("Verifica avviso nuova versione disponibile",
                                page -> {},
                                page -> Assertions.assertThat(page.alertMessages())
                                        .as("Avvisi della pagina")
                                        .anyMatch(message -> message.contains(EServiceDetailPage.ALERT_NEW_VERSION_AVAILABLE_FRAGMENT))),
                        new WebScenario<>("Verifica apertura del dialog di aggiornamento della richiesta",
                                page -> page.upgradeAgreementButton().click(),
                                page -> page.agreementUpgradeDialog().title().readAndAssert(AgreementUpgradeDialog.TITLE)),
                        new WebScenario<>("Verifica azioni Annulla e Aggiorna nel dialog di aggiornamento",
                                page -> page.upgradeAgreementButton().click(),
                                page -> {
                                    AgreementUpgradeDialog dialog = page.agreementUpgradeDialog();
                                    dialog.cancelButton().readAndAssert(AgreementUpgradeDialog.BTN_CANCEL);
                                    dialog.upgradeButton().readAndAssert(AgreementUpgradeDialog.BTN_UPGRADE);
                                })
                ));
    }

    //----------versione in archiviazione, nessuna richiesta---------
    @ApiMock(ArchivingVersionWithoutAgreementMock.class)
    @TestFactory
    @DisplayName("Verifica dettaglio di versione in archiviazione senza richiesta")
    Stream<DynamicTest> archivingVersionWithoutAgreement() {
        return asPortalUser()
                .on(EServiceDetailPage.class, detailPath(V1))
                .tests(Stream.of(
                        new WebScenario<>("Verifica avviso di archiviazione che blocca nuove richieste",
                                page -> {},
                                page -> Assertions.assertThat(page.alertMessages())
                                        .as("Avvisi della pagina")
                                        .anyMatch(message -> message.contains(EServiceDetailPage.ALERT_ARCHIVING_NO_NEW_REQUESTS_FRAGMENT))),
                        new WebScenario<>("Verifica assenza del bottone Richiedi fruizione",
                                page -> {},
                                page -> Assertions.assertThat(page.agreementButton().exists())
                                        .as("Bottone Richiedi fruizione").isFalse()),
                        new WebScenario<>("Verifica link Vedi ultima versione",
                                page -> {},
                                page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION))
                ));
    }

    //----------versione in archiviazione, richiesta aggiornabile---------
    @ApiMock(ArchivingVersionUpgradableMock.class)
    @TestFactory
    @DisplayName("Verifica dettaglio di versione in archiviazione con richiesta aggiornabile")
    Stream<DynamicTest> archivingVersionWithUpgradableAgreement() {
        return asPortalUser()
                .on(EServiceDetailPage.class, detailPath(V1))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Aggiorna a nuova versione",
                                page -> {},
                                page -> page.upgradeAgreementButton().readAndAssert(EServiceDetailPage.BTN_UPGRADE_AGREEMENT)),
                        new WebScenario<>("Verifica avviso di archiviazione che rimanda alla nuova versione",
                                page -> {},
                                page -> Assertions.assertThat(page.alertMessages())
                                        .as("Avvisi della pagina")
                                        .anyMatch(message -> message.contains(EServiceDetailPage.ALERT_ARCHIVING_ONLY_NEW_VERSION_FRAGMENT)))
                ));
    }

    //----------Requisiti di accesso: requisito certificato posseduto (verde)---------
    @ApiMock(CertifiedRequirementOwnedMock.class)
    @TestFactory
    @DisplayName("Verifica requisito certificato posseduto (stato verde)")
    Stream<DynamicTest> certifiedRequirementOwned() {
        return asPortalUser()
                .on(EServiceDetailPage.class, detailPath(V1))
                .tests(Stream.of(
                        new WebScenario<>("Verifica messaggio attributo posseduto (verde)",
                                EServiceDetailPage::openEntryRequirementsTab,
                                page -> assertRequirementHint(page, EServiceEntryRequirementsPanel.REQUIREMENT_SATISFIED_HINT)),
                        new WebScenario<>("Verifica segno solo sull’attributo posseduto",
                                EServiceDetailPage::openEntryRequirementsTab,
                                page -> Assertions.assertThat(page.entryRequirementsPanel().ownedAttributeMarks())
                                        .as("Segni degli attributi posseduti").hasSize(1))
                ));
    }

    //----------Requisiti di accesso: requisito certificato non posseduto (rosso)---------
    @ApiMock(CertifiedRequirementMissingMock.class)
    @TestFactory
    @DisplayName("Verifica requisito certificato non posseduto (stato rosso)")
    Stream<DynamicTest> certifiedRequirementMissing() {
        return asPortalUser()
                .on(EServiceDetailPage.class, detailPath(V1))
                .tests(Stream.of(
                        new WebScenario<>("Verifica messaggio nessun attributo posseduto (rosso)",
                                EServiceDetailPage::openEntryRequirementsTab,
                                page -> assertRequirementHint(page, EServiceEntryRequirementsPanel.REQUIREMENT_MISSING_HINT)),
                        new WebScenario<>("Verifica nessun attributo segnato come posseduto",
                                EServiceDetailPage::openEntryRequirementsTab,
                                page -> Assertions.assertThat(page.entryRequirementsPanel().ownedAttributeMarks())
                                        .as("Segni degli attributi posseduti").isEmpty())
                ));
    }

    //----------Requisiti di accesso: requisito verificato da verificare (giallo)---------
    @ApiMock(VerifiedRequirementToVerifyMock.class)
    @TestFactory
    @DisplayName("Verifica requisito verificato da verificare (stato giallo)")
    Stream<DynamicTest> verifiedRequirementToVerify() {
        return asPortalUser()
                .on(EServiceDetailPage.class, detailPath(V1))
                .tests(Stream.of(
                        new WebScenario<>("Verifica messaggio attributi da verificare dall’erogatore (giallo)",
                                EServiceDetailPage::openEntryRequirementsTab,
                                page -> Assertions.assertThat(page.entryRequirementsPanel().certifiedRequirementCards())
                                        .extracting(card -> card.read())
                                        .as("Card dei requisiti")
                                        .anyMatch(text -> text.contains(EServiceEntryRequirementsPanel.VERIFIED_REQUIREMENT_LABEL)
                                                && text.contains(EServiceEntryRequirementsPanel.REQUIREMENT_TO_VERIFY_HINT_FRAGMENT)))
                ));
    }

    private static void assertRequirementHint(EServiceDetailPage page, String hint) {
        Assertions.assertThat(page.entryRequirementsPanel().certifiedRequirementCards())
                .extracting(card -> card.read())
                .as("Card dei requisiti")
                .anyMatch(text -> text.contains(hint));
    }

    private WebContractStages.UserStage asPortalUser() {
        return webContractValidator.as(User.getTenantAdmin(PORTAL_USER), PORTAL_USER);
    }

    /**
     * Parametri di path del dettaglio della versione indicata dell'e-service simulato.
     */
    private static String[] detailPath(UUID descriptorId) {
        return new String[]{ESERVICE_ID.toString(), descriptorId.toString()};
    }

    //==========MOCK==========

    /**
     * Requisito certificato con due attributi in OPPURE; il tenant connesso possiede il primo.
     */
    public static final class CertifiedRequirementOwnedMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            requirementsDetail(mock, new DescriptorAttributes()
                    .certified(List.of(List.of(
                            requiredAttribute(CERTIFIED_ATTRIBUTE_1, "QA-19657 certified attribute 1", AttributeKind.CERTIFIED),
                            requiredAttribute(CERTIFIED_ATTRIBUTE_2, "QA-19657 certified attribute 2", AttributeKind.CERTIFIED))))
                    .declared(List.of()).verified(List.of()));
            tenantAttributes(mock, List.of(new CertifiedTenantAttribute()
                    .kind(CertifiedTenantAttribute.KindEnum.CERTIFIED)
                    .id(CERTIFIED_ATTRIBUTE_1).name("QA-19657 certified attribute 1")
                    .description("Synthetic certified attribute")
                    .assignmentTimestamp("2026-10-01T10:00:00Z")));
        }
    }

    /**
     * Stesso requisito certificato; il tenant connesso non possiede nessuno dei due attributi.
     */
    public static final class CertifiedRequirementMissingMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            requirementsDetail(mock, new DescriptorAttributes()
                    .certified(List.of(List.of(
                            requiredAttribute(CERTIFIED_ATTRIBUTE_1, "QA-19657 certified attribute 1", AttributeKind.CERTIFIED),
                            requiredAttribute(CERTIFIED_ATTRIBUTE_2, "QA-19657 certified attribute 2", AttributeKind.CERTIFIED))))
                    .declared(List.of()).verified(List.of()));
            tenantAttributes(mock, List.of());
        }
    }

    /**
     * Requisito verificato con due attributi in OPPURE; il tenant connesso non ha attributi verificati.
     */
    public static final class VerifiedRequirementToVerifyMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            requirementsDetail(mock, new DescriptorAttributes()
                    .verified(List.of(List.of(
                            requiredAttribute(VERIFIED_ATTRIBUTE_1, "QA-19657 verified attribute 1", AttributeKind.VERIFIED),
                            requiredAttribute(VERIFIED_ATTRIBUTE_2, "QA-19657 verified attribute 2", AttributeKind.VERIFIED))))
                    .certified(List.of()).declared(List.of()));
            tenantAttributes(mock, List.of());
        }
    }

    /**
     * Descrittore V1 pubblicato senza richieste, con gli attributi richiesti indicati.
     */
    private static void requirementsDetail(ApiMockBuilder mock, DescriptorAttributes attributes) {
        common(mock);
        var v1 = new CompactDescriptorMock().id(V1).version("1").state(EServiceDescriptorState.PUBLISHED);
        descriptor(mock, V1, publishedDescriptor(V1, "1", List.of(v1), v1, false, List.of()).attributes(attributes));
    }

    /**
     * Attributi del tenant connesso (Comune di Milano): certificati indicati, nessun verificato o dichiarato.
     */
    private static void tenantAttributes(ApiMockBuilder mock, List<CertifiedTenantAttribute> certified) {
        UUID tenantId = PORTAL_USER.getOrganizationId();
        mock.on(GET_CERTIFIED_ATTRIBUTES).id("tenant-certified-attributes")
                .pathParam("tenantId", tenantId).respondWith(new CertifiedAttributesResponse().attributes(certified));
        mock.on(GET_VERIFIED_ATTRIBUTES).id("tenant-verified-attributes")
                .pathParam("tenantId", tenantId).respondWith(new VerifiedAttributesResponse().attributes(List.of()));
        mock.on(GET_DECLARED_ATTRIBUTES).id("tenant-declared-attributes")
                .pathParam("tenantId", tenantId).respondWith(new DeclaredAttributesResponse().attributes(List.of()));
    }

    private static DescriptorAttribute requiredAttribute(UUID id, String name, AttributeKind kind) {
        return new DescriptorAttribute().id(id).name(name).description("Synthetic required attribute")
                .explicitAttributeVerification(false).kind(kind);
    }

    public static final class DraftAgreementMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);
            var v1 = new CompactDescriptorMock().id(V1).version("1").state(EServiceDescriptorState.PUBLISHED);
            descriptor(mock, V1, publishedDescriptor(V1, "1", List.of(v1), v1, false,
                    List.of(new CompactAgreementMock().state(AgreementState.DRAFT).canBeUpgraded(false))));
        }
    }

    public static final class ActiveAgreementMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);
            var v1 = new CompactDescriptorMock().id(V1).version("1").state(EServiceDescriptorState.PUBLISHED);
            descriptor(mock, V1, publishedDescriptor(V1, "1", List.of(v1), v1, true,
                    List.of(new CompactAgreementMock().state(AgreementState.ACTIVE).canBeUpgraded(false))));
        }
    }

    public static final class UpgradableAgreementMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);
            var v1 = new CompactDescriptorMock().id(V1).version("1").state(EServiceDescriptorState.DEPRECATED);
            var v2 = new CompactDescriptorMock().id(V2).version("2").state(EServiceDescriptorState.PUBLISHED);
            List<CompactAgreement> agreements =
                    List.of(new CompactAgreementMock().state(AgreementState.ACTIVE).canBeUpgraded(true));
            var deprecated = publishedDescriptor(V1, "1", List.of(v1, v2), v2, true, agreements)
                    .state(EServiceDescriptorState.DEPRECATED)
                    .deprecatedAt("2026-11-01T10:00:00Z");
            descriptor(mock, V1, deprecated);
            latestDescriptor(mock, List.of(v1, v2), v2, true, agreements);
        }
    }

    public static final class ArchivingVersionWithoutAgreementMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);
            descriptor(mock, V1, archivingDescriptor(List.of()));
            latestDescriptor(mock, archivingVersions(), ARCHIVING_ACTIVE_VERSION, false, List.of());
        }
    }

    public static final class ArchivingVersionUpgradableMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            common(mock);
            List<CompactAgreement> agreements =
                    List.of(new CompactAgreementMock().state(AgreementState.ACTIVE).canBeUpgraded(true));
            descriptor(mock, V1, archivingDescriptor(agreements));
            latestDescriptor(mock, archivingVersions(), ARCHIVING_ACTIVE_VERSION, true, agreements);
        }
    }

    /**
     * Versione 1 in archiviazione (scope DESCRIPTOR) con versione 2 pubblicata come attiva.
     */
    private static final CompactDescriptor ARCHIVING_ACTIVE_VERSION =
            new CompactDescriptorMock().id(V2).version("2").state(EServiceDescriptorState.PUBLISHED);

    private static List<CompactDescriptor> archivingVersions() {
        var v1 = new CompactDescriptorMock().id(V1).version("1").state(EServiceDescriptorState.ARCHIVING)
                .archivableOn(ARCHIVABLE_ON);
        return List.of(v1, ARCHIVING_ACTIVE_VERSION);
    }

    private static CatalogEServiceDescriptor archivingDescriptor(List<CompactAgreement> agreements) {
        return publishedDescriptor(V1, "1", archivingVersions(), ARCHIVING_ACTIVE_VERSION, !agreements.isEmpty(), agreements)
                .state(EServiceDescriptorState.ARCHIVING)
                .deprecatedAt("2026-11-01T10:00:00Z")
                .archivingSchedule(new ArchivingScheduleMock()
                        .archivableOn(ARCHIVABLE_ON).startedAt("2026-12-01T10:00:00Z")
                        .scope(ArchivingScope.DESCRIPTOR));
    }

    private static CatalogEServiceDescriptor publishedDescriptor(
            UUID id, String version, List<CompactDescriptor> versions, CompactDescriptor active,
            boolean subscribed, List<CompactAgreement> agreements) {
        var descriptor = new CatalogEServiceDescriptorMock()
                .id(id).version(version)
                .description("Synthetic descriptor version " + version)
                .state(EServiceDescriptorState.PUBLISHED)
                .publishedAt("2026-10-01T10:00:00Z")
                .eservice(new CatalogDescriptorEServiceMock()
                        .descriptors(versions).activeDescriptor(active)
                        .isSubscribed(subscribed)
                        .agreements(agreements));
        descriptor.setInterface(new EServiceDocMock().id(MockIds.INTERFACE_V1_ID));
        return descriptor;
    }

    private static void descriptor(ApiMockBuilder mock, UUID descriptorId, CatalogEServiceDescriptor payload) {
        mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
                .id("catalog-descriptor")
                .pathParam("eserviceId", ESERVICE_ID)
                .pathParam("descriptorId", descriptorId)
                .respondWith(payload)
                .mustBeCalled();
    }

    /**
     * Versione 2, ultima attiva: il frontend la carica quando si visualizza una versione precedente
     * (link "Vedi ultima versione" e scelta dell'avviso). Stessi dati di e-service della versione visualizzata.
     */
    private static void latestDescriptor(ApiMockBuilder mock, List<CompactDescriptor> versions, CompactDescriptor active,
                                         boolean subscribed, List<CompactAgreement> agreements) {
        var latest = publishedDescriptor(V2, "2", versions, active, subscribed, agreements)
                .publishedAt("2026-11-01T10:00:00Z");
        latest.setInterface(new EServiceDocMock().id(MockIds.INTERFACE_V2_ID));
        mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
                .id("catalog-descriptor-v2")
                .pathParam("eserviceId", ESERVICE_ID)
                .pathParam("descriptorId", V2)
                .respondWith(latest);
    }

    private static void common(ApiMockBuilder mock) {
        mock.baseUrl("${interop.web.mock.bff-base-url:${interop.api.base-url.bff}}");
        // La consultazione del dettaglio non deve creare né aggiornare richieste di fruizione
        mock.on(CREATE_AGREEMENT).id("no-agreement-creation").mustNotBeCalled();
        mock.on(UPGRADE_AGREEMENT).id("no-agreement-upgrade").mustNotBeCalled();
    }
}
