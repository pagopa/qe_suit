package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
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

import java.util.stream.Stream;

/**
 * Ciclo di vita visto dal fruitore nel dettaglio e-service del catalogo (Figma p68-p73), con dati reali:
 * versione sospesa ed e-service in archiviazione, con e senza richiesta di fruizione.
 * Testi degli avvisi e selettori mappati dal Figma, da confermare al primo run.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("private-catalog")
@DisplayName("Web Contract Test - Dettaglio e-service, ciclo di vita con dati reali")
public class WebEServiceDetailLifecycleContractTest {

    private static final Tenant PRODUCER = Tenant.COMUNE_DI_MILANO;
    // Fruitore che apre il dettaglio dal catalogo
    private static final Tenant PORTAL_USER = Tenant.COMUNE_DI_POZZALLO;
    // Altro fruitore: tiene in vita la v1 come obsoleta quando il portal user non ha richieste
    private static final Tenant OTHER_CONSUMER = Tenant.PAGO_PA;
    private static final int CONSUMER_THRESHOLD = 20;
    private static final int TOTAL_THRESHOLD = 40;

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private final EntityStore entityStore;

    //----------p68: versione sospesa, nessuna richiesta---------
    @TestFactory
    @DisplayName("Verifica dettaglio con versione sospesa senza richiesta di fruizione (Figma p68)")
    Stream<DynamicTest> suspendedVersionWithoutAgreement() {
        EService published = publishEService();
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .bringEServiceDescriptorToState(published, 1, EServiceDescriptorState.SUSPENDED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return onFirstVersion(eService, Stream.of(
                new WebScenario<>("Should show the suspended version alert blocking new requests",
                        page -> {},
                        page -> assertAlertContains(page, EServiceDetailPage.ALERT_SUSPENDED_NO_NEW_REQUESTS_FRAGMENT)),
                new WebScenario<>("Should not show the request agreement button",
                        page -> {},
                        page -> assertRequestAgreementAbsent(page))
        ));
    }

    //----------p69: versione sospesa, con richiesta---------
    @TestFactory
    @DisplayName("Verifica dettaglio con versione sospesa e richiesta di fruizione attiva (Figma p69)")
    Stream<DynamicTest> suspendedVersionWithAgreement() {
        EService published = publishEService();
        interopJourney.withConsumer(PORTAL_USER, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .bringEServiceDescriptorToState(published, 1, EServiceDescriptorState.SUSPENDED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return onFirstVersion(eService, Stream.of(
                new WebScenario<>("Should show the view request button",
                        page -> {},
                        page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                new WebScenario<>("Should show the suspended version alert blocking data exchange",
                        page -> {},
                        page -> assertAlertContains(page, EServiceDetailPage.ALERT_SUSPENDED_NO_DATA_EXCHANGE_FRAGMENT))
        ));
    }

    //----------p70: e-service in archiviazione, nessuna richiesta---------
    @TestFactory
    @DisplayName("Verifica dettaglio con e-service in archiviazione senza richiesta di fruizione (Figma p70)")
    Stream<DynamicTest> archivingEServiceWithoutAgreement() {
        publishEService();
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN).archiveEService(GracePeriodDays.NUMBER_30);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return onFirstVersion(eService, Stream.of(
                new WebScenario<>("Should show the e-service archiving alert blocking new requests",
                        page -> {},
                        page -> Assertions.assertThat(page.alertMessages())
                                .as("Detail alerts")
                                .anyMatch(message -> message.contains(EServiceDetailPage.ALERT_ESERVICE_ARCHIVING_FRAGMENT)
                                        && message.contains(EServiceDetailPage.ALERT_ARCHIVING_NO_NEW_REQUESTS_FRAGMENT))),
                new WebScenario<>("Should not show the request agreement button",
                        page -> {},
                        page -> assertRequestAgreementAbsent(page)),
                // Figma "Versione attiva di e-service in archiviazione", non fruitore: testo completo ed etichetta
                new WebScenario<>("Verifica testo completo dell’avviso di e-service in archiviazione per un non fruitore",
                        page -> {},
                        page -> Assertions.assertThat(page.alertMessages())
                                .as("Avvisi della pagina")
                                .anyMatch(alert -> alert.matches(EServiceDetailPage.ALERT_ARCHIVING_ESERVICE_NOT_CONSUMER_PATTERN))),
                new WebScenario<>("Verifica etichetta in archiviazione della versione attiva per un non fruitore",
                        page -> {},
                        page -> Assertions.assertThat(page.versionStateChipTexts())
                                .as("Etichette della versione").contains(EServiceDetailPage.VERSION_STATE_ARCHIVING))
        ));
    }

    //----------p71: e-service in archiviazione, con richiesta---------
    @TestFactory
    @DisplayName("Verifica dettaglio con e-service in archiviazione e richiesta di fruizione attiva (Figma p71)")
    Stream<DynamicTest> archivingEServiceWithAgreement() {
        EService published = publishEService();
        interopJourney.withConsumer(PORTAL_USER, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN).archiveEService(GracePeriodDays.NUMBER_30);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return onFirstVersion(eService, Stream.of(
                new WebScenario<>("Should show the view request button",
                        page -> {},
                        page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                new WebScenario<>("Should show the e-service archiving alert without blocking the existing request",
                        page -> {},
                        page -> Assertions.assertThat(page.alertMessages())
                                .as("Detail alerts")
                                .anyMatch(message -> message.contains(EServiceDetailPage.ALERT_ESERVICE_ARCHIVING_FRAGMENT)
                                        && !message.contains(EServiceDetailPage.ALERT_ARCHIVING_NO_NEW_REQUESTS_FRAGMENT))),
                // Figma "Versione attiva di e-service in archiviazione", fruitore: testo completo ed etichetta
                new WebScenario<>("Verifica testo completo dell’avviso di e-service in archiviazione per il fruitore",
                        page -> {},
                        page -> Assertions.assertThat(page.alertMessages())
                                .as("Avvisi della pagina")
                                .anyMatch(alert -> alert.matches(EServiceDetailPage.ALERT_ARCHIVING_ESERVICE_CONSUMER_PATTERN))),
                new WebScenario<>("Verifica etichetta in archiviazione della versione attiva per il fruitore",
                        page -> {},
                        page -> Assertions.assertThat(page.versionStateChipTexts())
                                .as("Etichette della versione").contains(EServiceDetailPage.VERSION_STATE_ARCHIVING))
        ));
    }

    //----------p72: versione obsoleta di e-service in archiviazione, nessuna richiesta---------
    @TestFactory
    @DisplayName("Verifica versione obsoleta di e-service in archiviazione senza richiesta di fruizione (Figma p72)")
    Stream<DynamicTest> deprecatedVersionOfArchivingEServiceWithoutAgreement() {
        EService published = publishEService();
        interopJourney.withConsumer(OTHER_CONSUMER, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        EService eService = publishSecondVersionAndArchive(published);

        return onFirstVersion(eService, Stream.of(
                new WebScenario<>("Should show the link to the latest version",
                        page -> {},
                        page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION)),
                new WebScenario<>("Should show the e-service archiving alert",
                        page -> {},
                        page -> assertAlertContains(page, EServiceDetailPage.ALERT_ESERVICE_ARCHIVING_FRAGMENT)),
                // Figma "Versione obsoleta di e-service in archiviazione", non fruitore: testo completo ed etichetta
                new WebScenario<>("Verifica testo completo dell’avviso sulla versione obsoleta di e-service in archiviazione per un non fruitore",
                        page -> {},
                        page -> Assertions.assertThat(page.alertMessages())
                                .as("Avvisi della pagina")
                                .anyMatch(alert -> alert.matches(EServiceDetailPage.ALERT_ARCHIVING_ESERVICE_NOT_CONSUMER_PATTERN))),
                new WebScenario<>("Verifica etichetta in archiviazione sulla versione obsoleta per un non fruitore",
                        page -> {},
                        page -> Assertions.assertThat(page.versionStateChipTexts())
                                .as("Etichette della versione").contains(EServiceDetailPage.VERSION_STATE_ARCHIVING))
        ));
    }

    //----------p73: versione obsoleta di e-service in archiviazione, con richiesta---------
    @TestFactory
    @DisplayName("Verifica versione obsoleta di e-service in archiviazione con richiesta di fruizione (Figma p73)")
    Stream<DynamicTest> deprecatedVersionOfArchivingEServiceWithAgreement() {
        EService published = publishEService();
        interopJourney.withConsumer(PORTAL_USER, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        EService eService = publishSecondVersionAndArchive(published);

        return onFirstVersion(eService, Stream.of(
                new WebScenario<>("Should show the view request button",
                        page -> {},
                        page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                new WebScenario<>("Should show the link to the latest version",
                        page -> {},
                        page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION)),
                new WebScenario<>("Should show the e-service archiving alert",
                        page -> {},
                        page -> assertAlertContains(page, EServiceDetailPage.ALERT_ESERVICE_ARCHIVING_FRAGMENT)),
                // Figma "Versione obsoleta di e-service in archiviazione", fruitore: testo completo ed etichetta
                new WebScenario<>("Verifica testo completo dell’avviso sulla versione obsoleta di e-service in archiviazione per il fruitore",
                        page -> {},
                        page -> Assertions.assertThat(page.alertMessages())
                                .as("Avvisi della pagina")
                                .anyMatch(alert -> alert.matches(EServiceDetailPage.ALERT_ARCHIVING_ESERVICE_DEPRECATED_VERSION_CONSUMER_PATTERN))),
                new WebScenario<>("Verifica etichetta in archiviazione sulla versione obsoleta per il fruitore",
                        page -> {},
                        page -> Assertions.assertThat(page.versionStateChipTexts())
                                .as("Etichette della versione").contains(EServiceDetailPage.VERSION_STATE_ARCHIVING))
        ));
    }

    //----------versione obsoleta in archiviazione, non fruitore (Figma "Versione obsoleta in archiviazione")---------
    /**
     * Archiviazione della sola versione obsoleta (non dell'intero e-service): un altro fruitore ha una richiesta attiva
     * sulla v1, la v2 è pubblicata e la v1 viene messa in archiviazione. L'utente, senza richiesta, apre la v1.
     */
    @TestFactory
    @DisplayName("Verifica versione obsoleta in archiviazione per un non fruitore")
    Stream<DynamicTest> archivingDeprecatedVersionNotConsumer() {
        EService published = publishEService();
        interopJourney.withConsumer(OTHER_CONSUMER, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        EService eService = publishSecondVersionAndArchiveFirst(published);

        return onFirstVersion(eService, Stream.of(
                new WebScenario<>("Verifica etichetta in archiviazione della versione",
                        page -> {},
                        page -> Assertions.assertThat(page.versionStateChipTexts())
                                .as("Etichette della versione").contains(EServiceDetailPage.VERSION_STATE_ARCHIVING)),
                new WebScenario<>("Verifica link Vedi ultima versione sulla versione in archiviazione",
                        page -> {},
                        page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION)),
                new WebScenario<>("Verifica avviso di versione in archiviazione per un non fruitore",
                        page -> {},
                        page -> Assertions.assertThat(page.alertMessages())
                                .as("Avvisi della pagina")
                                .anyMatch(alert -> alert.matches(EServiceDetailPage.ALERT_ARCHIVING_VERSION_NOT_CONSUMER_PATTERN))),
                new WebScenario<>("Verifica assenza di Richiedi fruizione sulla versione in archiviazione",
                        page -> {},
                        page -> Assertions.assertThat(page.agreementButton().exists())
                                .as("Pulsante 'Richiedi fruizione'").isFalse())
        ));
    }

    /**
     * Versione 1 superata dalla versione 2: un accordo attivo di un altro fruitore sulla v1
     * fa sì che alla pubblicazione della v2 la v1 resti consultabile come "obsoleta" invece di essere archiviata.
     */
    @TestFactory
    Stream<DynamicTest> checkDeprecatedVersionOnCatalog() {
        EService published = publishEService();
        interopJourney.withConsumer(Tenant.PAGO_PA, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN).addDescriptor(published, EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);
        String firstVersionId = eService.getDescriptorOrThrow(1).getId().toString();

        return webContractValidator
                .as(User.getTenantAdmin(PORTAL_USER), PORTAL_USER)
                .on(EServiceDetailPage.class, eService.getId().toString(), firstVersionId)
                .tests(Stream.of(
                        new WebScenario<>("Should see the deprecated state on a superseded version",
                                page -> {},
                                page -> {
                                    Assertions.assertThat(page.versionButton().read().trim()).as("Version number").isEqualTo("1");
                                    Assertions.assertThat(page.versionStateChip().text().read()).as("Version state")
                                            .contains(EServiceDetailPage.VERSION_STATE_DEPRECATED);
                                }),
                        new WebScenario<>("Should see the link to the latest version on a superseded version",
                                page -> {},
                                page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION)),
                        new WebScenario<>("Should open the latest version from the link",
                                page -> page.seeLatestVersionLink().click(),
                                page -> Assertions.assertThat(page.versionButton().read().trim()).as("Version number").isEqualTo("2"))
                ));
    }

    @TestFactory
    Stream<DynamicTest> checkSuspendedVersionOnCatalog() {
        EService published = publishEService();
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .bringEServiceDescriptorToState(published, 1, EServiceDescriptorState.SUSPENDED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return onFirstVersion(eService, Stream.of(
                new WebScenario<>("Should see the suspended state of the version",
                        page -> {},
                        page -> Assertions.assertThat(page.versionStateChip().text().read()).as("Version state")
                                .isEqualTo(EServiceDetailPage.VERSION_STATE_SUSPENDED))
        ));
    }

    //==========SUPPORTO==========

    private EService publishEService() {
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(CONSUMER_THRESHOLD, TOTAL_THRESHOLD),
                        EServiceDescriptorState.PUBLISHED);
        return entityStore.getLastOrThrow(EService.class);
    }

    /**
     * Pubblica la v2 (la v1 con una richiesta attiva diventa obsoleta) e mette l'intero e-service in archiviazione.
     */
    private EService publishSecondVersionAndArchive(EService published) {
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .addDescriptor(published, EServiceDescriptorState.PUBLISHED)
                .archiveEService(GracePeriodDays.NUMBER_30);
        return entityStore.getLastOrThrow(EService.class);
    }

    /**
     * Pubblica la v2 (la v1 con una richiesta attiva diventa obsoleta) e mette in archiviazione la sola v1.
     */
    private EService publishSecondVersionAndArchiveFirst(EService published) {
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .addDescriptor(published, EServiceDescriptorState.PUBLISHED)
                .archiveFirstEServiceDescriptor(GracePeriodDays.NUMBER_30);
        return entityStore.getLastOrThrow(EService.class);
    }

    /**
     * Apre il dettaglio della versione 1: unica versione per p68-p71, versione obsoleta per p72-p73.
     */
    private Stream<DynamicTest> onFirstVersion(EService eService, Stream<WebScenario<EServiceDetailPage>> scenarios) {
        return webContractValidator
                .as(User.getTenantAdmin(PORTAL_USER), PORTAL_USER)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getDescriptorOrThrow(1).getId().toString())
                .tests(scenarios);
    }

    private static void assertAlertContains(EServiceDetailPage page, String fragment) {
        Assertions.assertThat(page.alertMessages())
                .as("Detail alerts")
                .anyMatch(message -> message.contains(fragment));
    }

    private static void assertRequestAgreementAbsent(EServiceDetailPage page) {
        Assertions.assertThat(page.agreementButton().exists())
                .as("Request agreement button")
                .isFalse();
    }
}
