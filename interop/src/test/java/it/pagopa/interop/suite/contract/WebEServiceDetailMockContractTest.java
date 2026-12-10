package it.pagopa.interop.suite.contract;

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
import it.pagopa.interop.generated.openapi.clients.bff.model.CatalogEServiceDescriptor;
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
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.UPGRADE_AGREEMENT;

/**
 * Combinazioni della richiesta di fruizione nel dettaglio e-service del catalogo (Figma p59-p67),
 * ottenute con risposte BFF sintetiche: lo stato di e-service, versioni e richiesta arriva tutto da
 * GET_CATALOG_ESERVICE_DESCRIPTOR. Un mock per stato, uno scenario per obiettivo.
 * Selettori e testi degli avvisi mappati da Figma, da confermare al primo run.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = "channel.web.browser=chrome"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("private-catalog")
@DisplayName("Web Contract Test - Dettaglio e-service, richiesta di fruizione con mock BFF")
public class WebEServiceDetailMockContractTest {

    // Il consumer dei CompactAgreementMock è Comune di Milano
    private static final Tenant PORTAL_USER = Tenant.COMUNE_DI_MILANO;
    private static final UUID ESERVICE_ID = MockIds.ESERVICE_ID;
    private static final UUID V1 = MockIds.DESCRIPTOR_V1_ID;
    private static final UUID V2 = MockIds.DESCRIPTOR_V2_ID;
    private static final String ARCHIVABLE_ON = "2027-01-30T00:00:00Z";

    private final WebBrowserContractValidator webContractValidator;

    //----------p59: richiesta in bozza---------
    @ApiMock(DraftAgreementMock.class)
    @TestFactory
    @DisplayName("Verifica dettaglio con richiesta di fruizione in bozza (Figma p59)")
    Stream<DynamicTest> draftAgreement() {
        return onDetail(V1, Stream.of(
                new WebScenario<>("Should show the complete request button",
                        page -> {},
                        page -> page.completeAgreementButton().readAndAssert(EServiceDetailPage.BTN_COMPLETE_AGREEMENT)),
                new WebScenario<>("Should still show the request agreement button",
                        page -> {},
                        page -> page.agreementButton().readAndAssert(EServiceDetailPage.BTN_REQUEST_AGREEMENT))
        ));
    }

    //----------p61: richiesta attiva---------
    @ApiMock(ActiveAgreementMock.class)
    @TestFactory
    @DisplayName("Verifica dettaglio con richiesta di fruizione attiva (Figma p61)")
    Stream<DynamicTest> activeAgreement() {
        return onDetail(V1, Stream.of(
                new WebScenario<>("Should show the view request button",
                        page -> {},
                        page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                new WebScenario<>("Should not show the request agreement button",
                        page -> {},
                        page -> Assertions.assertThat(page.agreementButton().exists())
                                .as("Request agreement button").isFalse())
        ));
    }

    //----------p64-p65: versione obsoleta, richiesta aggiornabile---------
    @ApiMock(UpgradableAgreementMock.class)
    @TestFactory
    @DisplayName("Verifica dettaglio con richiesta aggiornabile a nuova versione (Figma p64-p65)")
    Stream<DynamicTest> upgradableAgreement() {
        return onDetail(V1, Stream.of(
                new WebScenario<>("Should show the view request button",
                        page -> {},
                        page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                new WebScenario<>("Should show the upgrade to new version button",
                        page -> {},
                        page -> page.upgradeAgreementButton().readAndAssert(EServiceDetailPage.BTN_UPGRADE_AGREEMENT)),
                new WebScenario<>("Should show the new version available alert",
                        page -> {},
                        page -> Assertions.assertThat(page.alertMessages())
                                .as("Detail alerts")
                                .anyMatch(message -> message.contains(EServiceDetailPage.ALERT_NEW_VERSION_AVAILABLE_FRAGMENT))),
                new WebScenario<>("Should open the agreement upgrade dialog",
                        page -> page.upgradeAgreementButton().click(),
                        page -> page.agreementUpgradeDialog().title().readAndAssert(AgreementUpgradeDialog.TITLE)),
                new WebScenario<>("Should show cancel and upgrade actions in the upgrade dialog",
                        page -> page.upgradeAgreementButton().click(),
                        page -> {
                            AgreementUpgradeDialog dialog = page.agreementUpgradeDialog();
                            dialog.cancelButton().readAndAssert(AgreementUpgradeDialog.BTN_CANCEL);
                            dialog.upgradeButton().readAndAssert(AgreementUpgradeDialog.BTN_UPGRADE);
                        })
        ));
    }

    //----------p66: versione in archiviazione, nessuna richiesta---------
    @ApiMock(ArchivingVersionWithoutAgreementMock.class)
    @TestFactory
    @DisplayName("Verifica dettaglio di versione in archiviazione senza richiesta (Figma p66)")
    Stream<DynamicTest> archivingVersionWithoutAgreement() {
        return onDetail(V1, Stream.of(
                new WebScenario<>("Should show the archiving alert that blocks new requests",
                        page -> {},
                        page -> Assertions.assertThat(page.alertMessages())
                                .as("Detail alerts")
                                .anyMatch(message -> message.contains(EServiceDetailPage.ALERT_ARCHIVING_NO_NEW_REQUESTS_FRAGMENT))),
                new WebScenario<>("Should not show the request agreement button",
                        page -> {},
                        page -> Assertions.assertThat(page.agreementButton().exists())
                                .as("Request agreement button").isFalse()),
                new WebScenario<>("Should show the link to the latest version",
                        page -> {},
                        page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION))
        ));
    }

    //----------p67: versione in archiviazione, richiesta aggiornabile---------
    @ApiMock(ArchivingVersionUpgradableMock.class)
    @TestFactory
    @DisplayName("Verifica dettaglio di versione in archiviazione con richiesta aggiornabile (Figma p67)")
    Stream<DynamicTest> archivingVersionWithUpgradableAgreement() {
        return onDetail(V1, Stream.of(
                new WebScenario<>("Should show the upgrade to new version button",
                        page -> {},
                        page -> page.upgradeAgreementButton().readAndAssert(EServiceDetailPage.BTN_UPGRADE_AGREEMENT)),
                new WebScenario<>("Should show the archiving alert pointing to the new version",
                        page -> {},
                        page -> Assertions.assertThat(page.alertMessages())
                                .as("Detail alerts")
                                .anyMatch(message -> message.contains(EServiceDetailPage.ALERT_ARCHIVING_ONLY_NEW_VERSION_FRAGMENT)))
        ));
    }

    private Stream<DynamicTest> onDetail(UUID descriptorId, Stream<WebScenario<EServiceDetailPage>> scenarios) {
        return webContractValidator
                .as(User.getTenantAdmin(PORTAL_USER), PORTAL_USER)
                .on(EServiceDetailPage.class, ESERVICE_ID.toString(), descriptorId.toString())
                .tests(scenarios);
    }

    //==========MOCK==========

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
