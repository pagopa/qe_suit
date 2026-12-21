package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebContractStages;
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
 * Ciclo di vita visto dal fruitore nel dettaglio e-service del catalogo, con dati reali:
 * versione sospesa ed e-service in archiviazione, con e senza richiesta di fruizione.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("private-catalog")
@Tag("private-catalog-2")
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

    //----------versione sospesa, nessuna richiesta---------
    @TestFactory
    @DisplayName("Verifica dettaglio con versione sospesa senza richiesta di fruizione")
    Stream<DynamicTest> suspendedVersionWithoutAgreement() {
        EService published = publishEService();
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .bringEServiceDescriptorToState(published, 1, EServiceDescriptorState.SUSPENDED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asPortalUser()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica avviso versione sospesa che blocca nuove richieste",
                                page -> {},
                                page -> assertAlertContains(page, EServiceDetailPage.ALERT_SUSPENDED_NO_NEW_REQUESTS_FRAGMENT)),
                        new WebScenario<>("Verifica assenza del bottone Richiedi fruizione",
                                page -> {},
                                page -> assertRequestAgreementAbsent(page))
                ));
    }

    //----------versione sospesa, con richiesta---------
    @TestFactory
    @DisplayName("Verifica dettaglio con versione sospesa e richiesta di fruizione attiva")
    Stream<DynamicTest> suspendedVersionWithAgreement() {
        EService published = publishEService();
        interopJourney.withConsumer(PORTAL_USER, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .bringEServiceDescriptorToState(published, 1, EServiceDescriptorState.SUSPENDED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asPortalUser()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Visualizza richiesta",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica avviso versione sospesa che blocca lo scambio di dati",
                                page -> {},
                                page -> assertAlertContains(page, EServiceDetailPage.ALERT_SUSPENDED_NO_DATA_EXCHANGE_FRAGMENT))
                ));
    }

    //----------e-service in archiviazione, nessuna richiesta---------
    @TestFactory
    @DisplayName("Verifica dettaglio con e-service in archiviazione senza richiesta di fruizione")
    Stream<DynamicTest> archivingEServiceWithoutAgreement() {
        publishEService();
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN).archiveEService(GracePeriodDays.NUMBER_30);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asPortalUser()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica avviso e-service in archiviazione che blocca nuove richieste",
                                page -> {},
                                page -> Assertions.assertThat(page.alertMessages())
                                        .as("Avvisi della pagina")
                                        .anyMatch(message -> message.contains(EServiceDetailPage.ALERT_ESERVICE_ARCHIVING_FRAGMENT)
                                                && message.contains(EServiceDetailPage.ALERT_ARCHIVING_NO_NEW_REQUESTS_FRAGMENT))),
                        new WebScenario<>("Verifica assenza del bottone Richiedi fruizione",
                                page -> {},
                                page -> assertRequestAgreementAbsent(page)),
                        // Non fruitore: testo completo dell'avviso ed etichetta "in archiviazione"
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

    //----------e-service in archiviazione, con richiesta---------
    @TestFactory
    @DisplayName("Verifica dettaglio con e-service in archiviazione e richiesta di fruizione attiva")
    Stream<DynamicTest> archivingEServiceWithAgreement() {
        EService published = publishEService();
        interopJourney.withConsumer(PORTAL_USER, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN).archiveEService(GracePeriodDays.NUMBER_30);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asPortalUser()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Visualizza richiesta",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica avviso e-service in archiviazione senza blocco della richiesta esistente",
                                page -> {},
                                page -> Assertions.assertThat(page.alertMessages())
                                        .as("Avvisi della pagina")
                                        .anyMatch(message -> message.contains(EServiceDetailPage.ALERT_ESERVICE_ARCHIVING_FRAGMENT)
                                                && !message.contains(EServiceDetailPage.ALERT_ARCHIVING_NO_NEW_REQUESTS_FRAGMENT))),
                        // Fruitore: testo completo dell'avviso ed etichetta "in archiviazione"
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

    //----------versione obsoleta di e-service in archiviazione, nessuna richiesta---------
    @TestFactory
    @DisplayName("Verifica versione obsoleta di e-service in archiviazione senza richiesta di fruizione")
    Stream<DynamicTest> deprecatedVersionOfArchivingEServiceWithoutAgreement() {
        EService published = publishEService();
        interopJourney.withConsumer(OTHER_CONSUMER, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        EService eService = publishSecondVersionAndArchive(published);

        return asPortalUser()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica link Vedi ultima versione",
                                page -> {},
                                page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION)),
                        new WebScenario<>("Verifica avviso e-service in archiviazione",
                                page -> {},
                                page -> assertAlertContains(page, EServiceDetailPage.ALERT_ESERVICE_ARCHIVING_FRAGMENT)),
                        // Non fruitore: testo completo dell'avviso ed etichetta "in archiviazione"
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

    //----------versione obsoleta di e-service in archiviazione, con richiesta---------
    @TestFactory
    @DisplayName("Verifica versione obsoleta di e-service in archiviazione con richiesta di fruizione")
    Stream<DynamicTest> deprecatedVersionOfArchivingEServiceWithAgreement() {
        EService published = publishEService();
        interopJourney.withConsumer(PORTAL_USER, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        EService eService = publishSecondVersionAndArchive(published);

        return asPortalUser()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Visualizza richiesta",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica link Vedi ultima versione",
                                page -> {},
                                page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION)),
                        new WebScenario<>("Verifica avviso e-service in archiviazione",
                                page -> {},
                                page -> assertAlertContains(page, EServiceDetailPage.ALERT_ESERVICE_ARCHIVING_FRAGMENT)),
                        // Fruitore: testo completo dell'avviso ed etichetta "in archiviazione"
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

    //----------versione obsoleta in archiviazione, non fruitore---------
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

        return asPortalUser()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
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
                        new WebScenario<>("Verifica stato obsoleta su una versione superata",
                                page -> {},
                                page -> {
                                    Assertions.assertThat(page.versionButton().read().trim()).as("Numero di versione").isEqualTo("1");
                                    Assertions.assertThat(page.versionStateChip().text().read()).as("Stato della versione")
                                            .contains(EServiceDetailPage.VERSION_STATE_DEPRECATED);
                                }),
                        new WebScenario<>("Verifica link Vedi ultima versione su una versione superata",
                                page -> {},
                                page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION)),
                        new WebScenario<>("Verifica apertura dell’ultima versione dal link",
                                page -> page.seeLatestVersionLink().click(),
                                page -> Assertions.assertThat(page.versionButton().read().trim()).as("Numero di versione").isEqualTo("2"))
                ));
    }

    @TestFactory
    Stream<DynamicTest> checkSuspendedVersionOnCatalog() {
        EService published = publishEService();
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .bringEServiceDescriptorToState(published, 1, EServiceDescriptorState.SUSPENDED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asPortalUser()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica stato sospeso della versione",
                                page -> {},
                                page -> Assertions.assertThat(page.versionStateChip().text().read()).as("Stato della versione")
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
     * Pubblica la v2 (la v1 con una richiesta attiva diventa obsoleta), attende che la v1 risulti obsoleta
     * e mette in archiviazione la sola v1.
     */
    private EService publishSecondVersionAndArchiveFirst(EService published) {
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .addDescriptor(published, EServiceDescriptorState.PUBLISHED)
                .waitUntilEService(e -> e.getDescriptorOrThrow(1).getState() == EServiceDescriptorState.DEPRECATED)
                .archiveFirstEServiceDescriptor(GracePeriodDays.NUMBER_30);
        return entityStore.getLastOrThrow(EService.class);
    }

    private WebContractStages.UserStage asPortalUser() {
        return webContractValidator.as(User.getTenantAdmin(PORTAL_USER), PORTAL_USER);
    }

    /**
     * Parametri di path del dettaglio della versione 1 (unica versione o versione obsoleta).
     */
    private static String[] firstVersionPath(EService eService) {
        return new String[]{eService.getId().toString(), eService.getDescriptorOrThrow(1).getId().toString()};
    }

    private static void assertAlertContains(EServiceDetailPage page, String fragment) {
        Assertions.assertThat(page.alertMessages())
                .as("Avvisi della pagina")
                .anyMatch(message -> message.contains(fragment));
    }

    private static void assertRequestAgreementAbsent(EServiceDetailPage page) {
        Assertions.assertThat(page.agreementButton().exists())
                .as("Bottone Richiedi fruizione")
                .isFalse();
    }
}
