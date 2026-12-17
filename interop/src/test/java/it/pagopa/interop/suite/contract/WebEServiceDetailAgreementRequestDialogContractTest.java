package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebContractStages;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.attribute.domain.Attribute;
import it.pagopa.interop.common.attribute.domain.Attributes;
import it.pagopa.interop.common.delegation.domain.Delegation;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.application.command.UpdateEServiceDescriptorCommand;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.AgreementRequestDialog;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.AgreementUpgradeDialog;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceDetailPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Percorsi del dialog "Richiedi fruizione dell'e-service" e dei dialog collegati (completa, visualizza, aggiorna):
 * ente senza deleghe, delegato che sceglie l'ente fruitore tra sé stesso e i deleganti, e-service dell'ente stesso.
 * Dati reali preparati tramite journey: ogni factory crea e-service, attributo certificato richiesto e delega.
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
@DisplayName("Web Contract Test - Dettaglio e-service, dialog di richiesta di fruizione")
public class WebEServiceDetailAgreementRequestDialogContractTest {

    private static final Tenant PRODUCER = Tenant.COMUNE_DI_MILANO;
    // Fruitore delegante: delega la fruizione al delegato
    private static final Tenant DELEGATOR = Tenant.COMUNE_DI_COMUN_NUOVO;
    // Fruitore delegato: apre il catalogo e richiede la fruizione
    private static final Tenant DELEGATE = Tenant.COMUNE_DI_POZZALLO;
    // Secondo delegante senza bozza (anche erogatore dell'e-service): fa comparire "Richiedi fruizione" con più bozze
    private static final Tenant SECOND_DELEGATOR = Tenant.COMUNE_DI_MILANO;
    private static final int CONSUMER_THRESHOLD = 20;
    private static final int TOTAL_THRESHOLD = 40;

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private final EntityStore entityStore;

    /**
     * Ente semplice senza deleghe: il dialog chiede solo conferma, senza scelta dell'ente fruitore.
     */
    @TestFactory
    @DisplayName("Dialog di richiesta di fruizione per un ente senza deleghe")
    Stream<DynamicTest> requestDialogWithoutDelegations() {
        EService eService = publishEService(null);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica titolo del dialog di richiesta di fruizione",
                                page -> page.openAgreementRequestDialog(),
                                page -> page.agreementRequestDialog().title().readAndAssert(AgreementRequestDialog.TITLE)),
                        new WebScenario<>("Verifica descrizione di conferma",
                                page -> page.openAgreementRequestDialog(),
                                page -> page.agreementRequestDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_NO_DELEGATIONS)),
                        new WebScenario<>("Verifica assenza del campo ente fruitore",
                                page -> page.openAgreementRequestDialog(),
                                page -> Assertions.assertThat(page.agreementRequestDialog().consumerTenantInput().exists())
                                        .as("Campo 'Ente fruitore'").isFalse()),
                        new WebScenario<>("Verifica bottone Annulla",
                                page -> page.openAgreementRequestDialog(),
                                page -> page.agreementRequestDialog().cancelButton().readAndAssert(AgreementRequestDialog.BTN_CANCEL)),
                        new WebScenario<>("Verifica bottone Conferma",
                                page -> page.openAgreementRequestDialog(),
                                page -> page.agreementRequestDialog().confirmButton().readAndAssert(AgreementRequestDialog.BTN_CONFIRM))
                ));
    }

    /**
     * Descrizione del dialog aperto da "Richiedi fruizione" sulla versione attiva, come amministratore del delegato:
     * - il delegato ha ricevuto una delega di fruizione per l'e-service (dal delegante);
     * - il delegato non ha delegato la fruizione ad altri enti;
     * - il delegato non è l'erogatore (l'e-service è di PRODUCER);
     * - nessun fruitore possibile (delegato e delegante) ha una richiesta di fruizione.
     */
    @TestFactory
    @DisplayName("Dialog di richiesta di fruizione del delegato, descrizione")
    Stream<DynamicTest> requestDialogDelegateDescription() {
        EService eService = publishEServiceWithDelegation(null);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica descrizione per il delegato",
                                page -> page.openAgreementRequestDialog(),
                                page -> page.agreementRequestDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_DELEGATE))
                ));
    }

    /**
     * Delegato: né il delegante né il delegato possiedono l'attributo certificato richiesto.
     */
    @TestFactory
    @DisplayName("Dialog di richiesta di fruizione del delegato, nessun ente possiede gli attributi")
    Stream<DynamicTest> requestDialogDelegateWithoutAttributes() {
        EService eService = publishEServiceWithDelegation(null);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica etichetta del campo ente fruitore",
                                page -> page.openAgreementRequestDialog(),
                                page -> Assertions.assertThat(page.agreementRequestDialog().consumerTenantInput().getLabelText())
                                        .as("Etichetta campo ente fruitore")
                                        .startsWith(AgreementRequestDialog.CONSUMER_TENANT_LABEL)),
                        new WebScenario<>("Verifica delegante e delegato tra le opzioni dell’ente fruitore",
                                page -> {
                                    page.openAgreementRequestDialog();
                                    },
                                // Confronto per contenuto: il testo dell'opzione può includere altro oltre al nome dell'ente
                                page -> {
                                    List<String> options = page.agreementRequestDialog().consumerTenantOptionNames();
                                    Assertions.assertThat(options).as("Opzioni 'Ente fruitore': delegante")
                                            .anyMatch(option -> option.contains(DELEGATOR.getName()));
                                    Assertions.assertThat(options).as("Opzioni 'Ente fruitore': ente stesso (delegato)")
                                            .anyMatch(option -> option.contains(DELEGATE.getName()));
                                }),
                        new WebScenario<>("Verifica avviso delegante privo degli attributi certificati",
                                page -> page.openAgreementRequestDialog().selectConsumerTenant(DELEGATOR.getName()),
                                page -> assertAlert(page, AgreementRequestDialog.ALERT_DELEGATOR_WITHOUT_ATTRIBUTES)),
                        new WebScenario<>("Verifica Conferma non cliccabile con delegante privo degli attributi",
                                page -> page.openAgreementRequestDialog().selectConsumerTenant(DELEGATOR.getName()),
                                WebEServiceDetailAgreementRequestDialogContractTest::assertConfirmNotClickable),
                        new WebScenario<>("Verifica avviso delegato privo degli attributi certificati",
                                page -> page.openAgreementRequestDialog().selectConsumerTenant(DELEGATE.getName()),
                                page -> assertAlert(page, AgreementRequestDialog.ALERT_SELF_WITHOUT_ATTRIBUTES)),
                        new WebScenario<>("Verifica Conferma non cliccabile con delegato privo degli attributi",
                                page -> {
                                    page.openAgreementRequestDialog().selectConsumerTenant(DELEGATE.getName());
                                    page.agreementRequestDialog().confirmButton().click();
                                },
                                WebEServiceDetailAgreementRequestDialogContractTest::assertConfirmNotClickable)
                ));
    }

    /**
     * Delegato: il delegante possiede l'attributo certificato richiesto.
     */
    @TestFactory
    @DisplayName("Dialog di richiesta di fruizione del delegato, il delegante possiede gli attributi")
    Stream<DynamicTest> requestDialogDelegatorWithAttributes() {
        EService eService = publishEServiceWithDelegation(DELEGATOR);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica avviso delegante in possesso degli attributi certificati",
                                page -> page.openAgreementRequestDialog().selectConsumerTenant(DELEGATOR.getName()),
                                page -> assertAlert(page, AgreementRequestDialog.ALERT_DELEGATOR_WITH_ATTRIBUTES)),
                        new WebScenario<>("Verifica passaggio alla bozza confermando un delegante con gli attributi",
                                page -> selectAndConfirm(page, DELEGATOR),
                                page -> Assertions.assertThat(page.agreementRequestDialog().exists())
                                        .as("Dialog di richiesta di fruizione dopo 'Conferma'").isFalse())
                ));
    }

    /**
     * Delegato: il delegato stesso possiede l'attributo certificato richiesto (servizio destinato anche a sé).
     */
    @TestFactory
    @DisplayName("Dialog di richiesta di fruizione del delegato, il delegato stesso possiede gli attributi")
    Stream<DynamicTest> requestDialogDelegateItselfWithAttributes() {
        EService eService = publishEServiceWithDelegation(DELEGATE);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica assenza di avvisi con delegato in possesso degli attributi",
                                page -> page.openAgreementRequestDialog().selectConsumerTenant(DELEGATE.getName()),
                                page -> Assertions.assertThat(page.agreementRequestDialog().alert().exists())
                                        .as("Alert del dialog").isFalse()),
                        new WebScenario<>("Verifica passaggio alla bozza confermando il delegato con gli attributi",
                                page -> selectAndConfirm(page, DELEGATE),
                                page -> Assertions.assertThat(page.agreementRequestDialog().exists())
                                        .as("Dialog di richiesta di fruizione dopo 'Conferma'").isFalse())
                ));
    }

    //----------E-SERVICE DELL'ENTE STESSO (l'utente è anche erogatore)---------

    /**
     * Ente senza deleghe che è anche erogatore: la richiesta sarà approvata automaticamente, anche senza attributi.
     */
    @TestFactory
    @DisplayName("Dialog di richiesta di fruizione per un ente senza deleghe che è erogatore dell'e-service")
    Stream<DynamicTest> ownEServiceRequestDialogWithoutDelegations() {
        EService eService = publishOwnEService(null, false);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica descrizione di approvazione automatica sul proprio e-service",
                                page -> page.openAgreementRequestDialog(),
                                page -> page.agreementRequestDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_OWN_ESERVICE)),
                        new WebScenario<>("Verifica assenza del campo ente fruitore sul proprio e-service",
                                page -> page.openAgreementRequestDialog(),
                                page -> Assertions.assertThat(page.agreementRequestDialog().consumerTenantInput().exists())
                                        .as("Campo 'Ente fruitore'").isFalse()),
                        new WebScenario<>("Verifica bottone Annulla sul proprio e-service",
                                page -> page.openAgreementRequestDialog(),
                                page -> page.agreementRequestDialog().cancelButton().readAndAssert(AgreementRequestDialog.BTN_CANCEL)),
                        new WebScenario<>("Verifica bottone Conferma sul proprio e-service",
                                page -> page.openAgreementRequestDialog(),
                                page -> page.agreementRequestDialog().confirmButton().readAndAssert(AgreementRequestDialog.BTN_CONFIRM))
                ));
    }

    /**
     * Delegato erogatore dell'e-service: il delegante non possiede l'attributo, il delegato sceglie anche sé stesso.
     * Lo scenario con "Conferma" è l'ultimo perché crea la bozza della richiesta.
     */
    @TestFactory
    @DisplayName("Dialog di richiesta di fruizione del delegato erogatore dell'e-service, delegante senza attributi")
    Stream<DynamicTest> ownEServiceRequestDialogDelegateWithoutAttributes() {
        EService eService = publishOwnEService(null, true);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica descrizione per il delegato sul proprio e-service",
                                page -> page.openAgreementRequestDialog(),
                                page -> page.agreementRequestDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_DELEGATE_OWN_ESERVICE)),
                        new WebScenario<>("Verifica avviso delegante privo degli attributi del proprio e-service",
                                page -> page.openAgreementRequestDialog().selectConsumerTenant(DELEGATOR.getName()),
                                page -> assertAlert(page, AgreementRequestDialog.ALERT_DELEGATOR_WITHOUT_ATTRIBUTES_OWN_ESERVICE)),
                        new WebScenario<>("Verifica Conferma non cliccabile con delegante privo degli attributi sul proprio e-service",
                                page -> {
                                    page.openAgreementRequestDialog().selectConsumerTenant(DELEGATOR.getName());
                                    page.agreementRequestDialog().confirmButton().click();
                                },
                                WebEServiceDetailAgreementRequestDialogContractTest::assertConfirmNotClickable),
                        new WebScenario<>("Verifica avviso di approvazione automatica scegliendo il proprio ente",
                                page -> page.openAgreementRequestDialog().selectConsumerTenant(DELEGATE.getName()),
                                page -> assertAlert(page, AgreementRequestDialog.DESCRIPTION_OWN_ESERVICE)),
                        new WebScenario<>("Verifica passaggio alla bozza scegliendo il proprio ente",
                                page -> selectAndConfirm(page, DELEGATE),
                                page -> Assertions.assertThat(page.agreementRequestDialog().exists())
                                        .as("Dialog di richiesta di fruizione dopo 'Conferma'").isFalse())
                ));
    }

    /**
     * Delegato erogatore dell'e-service: il delegante possiede l'attributo, la richiesta è valutata sui suoi attributi.
     */
    @TestFactory
    @DisplayName("Dialog di richiesta di fruizione del delegato erogatore dell'e-service, delegante con attributi")
    Stream<DynamicTest> ownEServiceRequestDialogDelegatorWithAttributes() {
        EService eService = publishOwnEService(DELEGATOR, true);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica avviso attributi del delegante considerati sul proprio e-service",
                                page -> page.openAgreementRequestDialog().selectConsumerTenant(DELEGATOR.getName()),
                                page -> assertAlert(page, AgreementRequestDialog.ALERT_DELEGATOR_WITH_ATTRIBUTES_OWN_ESERVICE)),
                        new WebScenario<>("Verifica passaggio alla bozza confermando un delegante con gli attributi sul proprio e-service",
                                page -> selectAndConfirm(page, DELEGATOR),
                                page -> Assertions.assertThat(page.agreementRequestDialog().exists())
                                        .as("Dialog di richiesta di fruizione dopo 'Conferma'").isFalse())
                ));
    }

    //----------DOPPIO BOTTONE "Visualizza richiesta" + "Richiedi fruizione"---------

    /**
     * Compaiono esattamente i due bottoni quando: utente amministratore sulla versione attiva; almeno una richiesta
     * ACTIVE/SUSPENDED/PENDING su questa versione; richieste valide (non REJECTED/ARCHIVED) meno dei fruitori
     * possibili (ente + deleganti) e l'ente non è a sua volta delegante; nessuna bozza né richiesta aggiornabile.
     * Dati: delega da Comun Nuovo a Pozzallo e una richiesta ACTIVE di Pozzallo per sé (1 richiesta su 2 fruitori).
     */
    @TestFactory
    @DisplayName("Dettaglio con richiesta attiva del delegato e delegante senza richiesta: Visualizza richiesta + Richiedi fruizione")
    Stream<DynamicTest> activeAgreementDelegateButtons() {
        EService eService = publishEService(null);
        createApprovedDelegation(eService);
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Visualizza richiesta con richiesta attiva",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica bottone Richiedi fruizione con delegante senza richiesta",
                                page -> {},
                                page -> page.agreementButton().readAndAssert(EServiceDetailPage.BTN_REQUEST_AGREEMENT))
                ));
    }

    //----------PIÙ RICHIESTE ATTIVE (dialog "Visualizza richiesta")---------

    /**
     * Richieste attive del delegato per sé e per Comun Nuovo, secondo delegante (Milano) senza richiesta:
     * 2 richieste su 3 fruitori possibili, nessuna bozza. Compaiono "Visualizza richiesta" e "Richiedi fruizione";
     * con più richieste "Visualizza richiesta" apre il dialog di scelta dell'ente.
     * Lo scenario che clicca "Visualizza richiesta" nel dialog è l'ultimo perché lascia la pagina.
     */
    @TestFactory
    @DisplayName("Dettaglio con più richieste attive del delegato: dialog Visualizza richiesta")
    Stream<DynamicTest> activeAgreementsViewRequestDialog() {
        EService eService = publishEServiceWithRequests(AgreementState.ACTIVE, DELEGATOR, SECOND_DELEGATOR);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Visualizza richiesta con più richieste attive",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica bottone Richiedi fruizione con più richieste attive",
                                page -> {},
                                page -> page.agreementButton().readAndAssert(EServiceDetailPage.BTN_REQUEST_AGREEMENT)),
                        new WebScenario<>("Verifica titolo del dialog Visualizza richiesta",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().title().readAndAssert(AgreementRequestDialog.VIEW_TITLE)),
                        new WebScenario<>("Verifica descrizione del dialog Visualizza richiesta",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_VIEW)),
                        new WebScenario<>("Verifica etichetta del campo ente fruitore nel dialog Visualizza richiesta",
                                page -> page.openAgreementViewDialog(),
                                page -> Assertions.assertThat(page.agreementViewDialog().consumerTenantInput().getLabelText())
                                        .as("Etichetta campo ente fruitore")
                                        .startsWith(AgreementRequestDialog.CONSUMER_TENANT_LABEL)),
                        new WebScenario<>("Verifica bottone Annulla nel dialog Visualizza richiesta",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().cancelButton().readAndAssert(AgreementRequestDialog.BTN_CANCEL)),
                        new WebScenario<>("Verifica bottone Visualizza richiesta nel dialog",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().viewRequestButton().readAndAssert(AgreementRequestDialog.BTN_VIEW_REQUEST)),
                        new WebScenario<>("Verifica apertura della richiesta scegliendo l’ente nel dialog Visualizza richiesta",
                                page -> {
                                    AgreementRequestDialog dialog = page.openAgreementViewDialog();
                                    dialog.selectConsumerTenant(DELEGATOR.getName());
                                    dialog.viewRequestButton().click();
                                },
                                page -> Assertions.assertThat(page.agreementViewDialog().exists())
                                        .as("Dialog 'Visualizza richiesta' dopo il click su 'Visualizza richiesta'").isFalse())
                ));
    }

    //----------VERSIONE OBSOLETA (dialog "Aggiorna richiesta di fruizione")---------

    /**
     * Versione 1 obsoleta con richieste attive del delegato per sé e per Comun Nuovo; la versione 2 richiede un
     * attributo certificato nuovo che nessuno possiede. Si apre la versione 1.
     */
    @TestFactory
    @DisplayName("Versione obsoleta con più richieste: dialog Aggiorna richiesta, nessun ente possiede i nuovi attributi")
    Stream<DynamicTest> deprecatedVersionUpgradeDialogWithoutAttributes() {
        EService eService = publishDeprecatedVersionWithRequests();

        return asDelegate()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Visualizza richiesta sulla versione obsoleta",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica bottone Aggiorna a nuova versione sulla versione obsoleta",
                                page -> {},
                                page -> page.upgradeAgreementButton().readAndAssert(EServiceDetailPage.BTN_UPGRADE_AGREEMENT)),
                        new WebScenario<>("Verifica avviso della versione obsoleta",
                                page -> {},
                                page -> Assertions.assertThat(page.alertMessages())
                                        .as("Avvisi della pagina").contains(EServiceDetailPage.ALERT_DEPRECATED_VERSION)),
                        new WebScenario<>("Verifica titolo del dialog Aggiorna richiesta",
                                page -> page.openAgreementUpgradeRequestDialog(),
                                page -> page.agreementUpgradeRequestDialog().title().readAndAssert(AgreementRequestDialog.UPGRADE_TITLE)),
                        new WebScenario<>("Verifica descrizione del dialog Aggiorna richiesta",
                                page -> page.openAgreementUpgradeRequestDialog(),
                                page -> page.agreementUpgradeRequestDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_UPGRADE)),
                        new WebScenario<>("Verifica etichetta del campo ente fruitore nel dialog Aggiorna richiesta",
                                page -> page.openAgreementUpgradeRequestDialog(),
                                page -> Assertions.assertThat(page.agreementUpgradeRequestDialog().consumerTenantInput().getLabelText())
                                        .as("Etichetta campo ente fruitore")
                                        .startsWith(AgreementRequestDialog.CONSUMER_TENANT_LABEL)),
                        new WebScenario<>("Verifica bottone Annulla nel dialog Aggiorna richiesta",
                                page -> page.openAgreementUpgradeRequestDialog(),
                                page -> page.agreementUpgradeRequestDialog().cancelButton().readAndAssert(AgreementRequestDialog.BTN_CANCEL)),
                        new WebScenario<>("Verifica bottone Aggiorna richiesta nel dialog prima della scelta dell’ente",
                                page -> page.openAgreementUpgradeRequestDialog(),
                                page -> page.agreementUpgradeRequestDialog().upgradeRequestButton()
                                        .readAndAssert(AgreementRequestDialog.BTN_UPGRADE_REQUEST)),
                        new WebScenario<>("Verifica avviso delegante privo degli attributi della nuova versione",
                                page -> page.openAgreementUpgradeRequestDialog().selectConsumerTenant(DELEGATOR.getName()),
                                page -> assertUpgradeAlert(page, AgreementRequestDialog.ALERT_DELEGATOR_WITHOUT_ATTRIBUTES_NEW_VERSION)),
                        new WebScenario<>("Verifica Conferma non cliccabile con delegante privo degli attributi della nuova versione",
                                page -> page.openAgreementUpgradeRequestDialog().selectConsumerTenant(DELEGATOR.getName()),
                                page -> assertUpgradeConfirmNotClickable(page)),
                        new WebScenario<>("Verifica avviso delegato privo degli attributi della nuova versione",
                                page -> page.openAgreementUpgradeRequestDialog().selectConsumerTenant(DELEGATE.getName()),
                                page -> assertUpgradeAlert(page, AgreementRequestDialog.ALERT_SELF_WITHOUT_ATTRIBUTES_NEW_VERSION)),
                        new WebScenario<>("Verifica Conferma non cliccabile con delegato privo degli attributi della nuova versione",
                                page -> page.openAgreementUpgradeRequestDialog().selectConsumerTenant(DELEGATE.getName()),
                                page -> assertUpgradeConfirmNotClickable(page))
                ));
    }

    /**
     * Versione 1 obsoleta con richieste attive del delegato per sé e per Comun Nuovo; il nuovo attributo certificato
     * della versione 2 è posseduto da entrambi. "Aggiorna richiesta" apre il dialog "Aggiornamento richiesta di fruizione".
     */
    @TestFactory
    @DisplayName("Versione obsoleta con più richieste: dialog Aggiorna richiesta, enti in possesso dei nuovi attributi")
    Stream<DynamicTest> deprecatedVersionUpgradeDialogWithAttributes() {
        EService eService = publishDeprecatedVersionWithRequests(DELEGATOR, DELEGATE);

        return asDelegate()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica avviso delegante in possesso degli attributi della nuova versione",
                                page -> page.openAgreementUpgradeRequestDialog().selectConsumerTenant(DELEGATOR.getName()),
                                page -> assertUpgradeAlert(page, AgreementRequestDialog.ALERT_DELEGATOR_WITH_ATTRIBUTES_NEW_VERSION)),
                        new WebScenario<>("Verifica apertura dell’aggiornamento confermando un delegante con gli attributi",
                                page -> upgradeSelectAndConfirm(page, DELEGATOR),
                                page -> page.agreementUpgradeDialog().title().readAndAssert(AgreementUpgradeDialog.TITLE)),
                        new WebScenario<>("Verifica assenza di avvisi con delegato in possesso degli attributi della nuova versione",
                                page -> page.openAgreementUpgradeRequestDialog().selectConsumerTenant(DELEGATE.getName()),
                                page -> Assertions.assertThat(page.agreementUpgradeRequestDialog().alert().exists())
                                        .as("Alert del dialog").isFalse()),
                        new WebScenario<>("Verifica apertura dell’aggiornamento confermando il delegato con gli attributi",
                                page -> upgradeSelectAndConfirm(page, DELEGATE),
                                page -> page.agreementUpgradeDialog().title().readAndAssert(AgreementUpgradeDialog.TITLE))
                ));
    }

    /**
     * Versione obsoleta in archiviazione, fruitore: richieste attive del
     * delegato sulla v1 per sé e per Comun Nuovo, v2 pubblicata, v1 messa in archiviazione. Si apre la v1.
     */
    @TestFactory
    @DisplayName("Versione obsoleta in archiviazione con più richieste: Aggiorna a nuova versione")
    Stream<DynamicTest> archivingDeprecatedVersionUpgradeDialog() {
        EService eService = publishArchivingDeprecatedVersionWithRequests();

        return asDelegate()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica etichetta in archiviazione della versione per il fruitore",
                                page -> {},
                                page -> Assertions.assertThat(page.versionStateChipTexts())
                                        .as("Etichette della versione").contains(EServiceDetailPage.VERSION_STATE_ARCHIVING)),
                        new WebScenario<>("Verifica bottone Aggiorna a nuova versione sulla versione in archiviazione",
                                page -> {},
                                page -> page.upgradeAgreementButton().readAndAssert(EServiceDetailPage.BTN_UPGRADE_AGREEMENT)),
                        new WebScenario<>("Verifica link Vedi ultima versione sulla versione in archiviazione per il fruitore",
                                page -> {},
                                page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION)),
                        new WebScenario<>("Verifica avviso di versione in archiviazione per il fruitore",
                                page -> {},
                                page -> Assertions.assertThat(page.alertMessages())
                                        .as("Avvisi della pagina")
                                        .anyMatch(alert -> alert.matches(EServiceDetailPage.ALERT_ARCHIVING_VERSION_CONSUMER_PATTERN))),
                        new WebScenario<>("Verifica titolo del dialog Aggiorna richiesta sulla versione in archiviazione",
                                page -> page.openAgreementUpgradeRequestDialog(),
                                page -> page.agreementUpgradeRequestDialog().title().readAndAssert(AgreementRequestDialog.UPGRADE_TITLE)),
                        new WebScenario<>("Verifica descrizione del dialog Aggiorna richiesta sulla versione in archiviazione",
                                page -> page.openAgreementUpgradeRequestDialog(),
                                page -> page.agreementUpgradeRequestDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_UPGRADE)),
                        new WebScenario<>("Verifica bottone Aggiorna richiesta nel dialog sulla versione in archiviazione",
                                page -> page.openAgreementUpgradeRequestDialog(),
                                page -> page.agreementUpgradeRequestDialog().upgradeRequestButton()
                                        .readAndAssert(AgreementRequestDialog.BTN_UPGRADE_REQUEST))
                ));
    }

    /**
     * Versione sospesa, fruitore: richieste attive del delegato sulla v1 per sé e per
     * Comun Nuovo, poi l'erogatore sospende la v1. Con più richieste "Visualizza richiesta" apre il dialog di scelta
     * dell'ente. Lo scenario che clicca "Visualizza richiesta" nel dialog è l'ultimo perché lascia la pagina.
     */
    @TestFactory
    @DisplayName("Versione sospesa con più richieste: dialog Visualizza richiesta")
    Stream<DynamicTest> suspendedVersionViewRequestDialog() {
        EService eService = publishSuspendedVersionWithRequests();

        return asDelegate()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Visualizza richiesta sulla versione sospesa",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica avviso di versione sospesa per il fruitore",
                                page -> {},
                                page -> Assertions.assertThat(page.alertMessages())
                                        .as("Avvisi della pagina")
                                        .anyMatch(alert -> alert.contains(EServiceDetailPage.ALERT_SUSPENDED_NO_DATA_EXCHANGE_FRAGMENT))),
                        new WebScenario<>("Verifica titolo del dialog Visualizza richiesta sulla versione sospesa",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().title().readAndAssert(AgreementRequestDialog.VIEW_TITLE)),
                        new WebScenario<>("Verifica descrizione del dialog Visualizza richiesta sulla versione sospesa",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_VIEW)),
                        new WebScenario<>("Verifica bottone Visualizza richiesta nel dialog sulla versione sospesa",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().viewRequestButton().readAndAssert(AgreementRequestDialog.BTN_VIEW_REQUEST)),
                        new WebScenario<>("Verifica apertura della richiesta dal dialog sulla versione sospesa",
                                page -> {
                                    AgreementRequestDialog dialog = page.openAgreementViewDialog();
                                    dialog.selectConsumerTenant(DELEGATOR.getName());
                                    dialog.viewRequestButton().click();
                                },
                                page -> Assertions.assertThat(page.agreementViewDialog().exists())
                                        .as("Dialog 'Visualizza richiesta' dopo il click su 'Visualizza richiesta'").isFalse())
                ));
    }

    /**
     * Versione attiva di e-service in archiviazione, fruitore:
     * richieste attive del delegato per sé e per Comun Nuovo, poi l'erogatore mette in archiviazione l'e-service.
     * Con più richieste "Visualizza richiesta" apre il dialog di scelta dell'ente; lo scenario che clicca
     * "Visualizza richiesta" nel dialog è l'ultimo perché lascia la pagina.
     */
    @TestFactory
    @DisplayName("Versione attiva di e-service in archiviazione con più richieste: dialog Visualizza richiesta")
    Stream<DynamicTest> archivingEServiceViewRequestDialog() {
        EService eService = publishArchivingEServiceWithRequests();

        return asDelegate()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Visualizza richiesta sull’e-service in archiviazione",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica etichetta in archiviazione sull’e-service in archiviazione",
                                page -> {},
                                page -> Assertions.assertThat(page.versionStateChipTexts())
                                        .as("Etichette della versione").contains(EServiceDetailPage.VERSION_STATE_ARCHIVING)),
                        new WebScenario<>("Verifica avviso di e-service in archiviazione per il fruitore con più richieste",
                                page -> {},
                                page -> Assertions.assertThat(page.alertMessages())
                                        .as("Avvisi della pagina")
                                        .anyMatch(alert -> alert.matches(EServiceDetailPage.ALERT_ARCHIVING_ESERVICE_CONSUMER_PATTERN))),
                        new WebScenario<>("Verifica titolo del dialog Visualizza richiesta sull’e-service in archiviazione",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().title().readAndAssert(AgreementRequestDialog.VIEW_TITLE)),
                        new WebScenario<>("Verifica descrizione del dialog Visualizza richiesta sull’e-service in archiviazione",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_VIEW)),
                        new WebScenario<>("Verifica bottone Visualizza richiesta nel dialog sull’e-service in archiviazione",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().viewRequestButton().readAndAssert(AgreementRequestDialog.BTN_VIEW_REQUEST)),
                        new WebScenario<>("Verifica apertura della richiesta dal dialog sull’e-service in archiviazione",
                                page -> {
                                    AgreementRequestDialog dialog = page.openAgreementViewDialog();
                                    dialog.selectConsumerTenant(DELEGATOR.getName());
                                    dialog.viewRequestButton().click();
                                },
                                page -> Assertions.assertThat(page.agreementViewDialog().exists())
                                        .as("Dialog 'Visualizza richiesta' dopo il click su 'Visualizza richiesta'").isFalse())
                ));
    }

    /**
     * Versione obsoleta di e-service in archiviazione, fruitore:
     * richieste attive del delegato sulla v1 per sé e per Comun Nuovo, v2 pubblicata (la v1 resta obsoleta), poi
     * l'erogatore mette in archiviazione l'intero e-service. Si apre la v1. Lo scenario che clicca "Visualizza richiesta"
     * nel dialog è l'ultimo perché lascia la pagina.
     */
    @TestFactory
    @DisplayName("Versione obsoleta di e-service in archiviazione con più richieste: dialog Visualizza richiesta")
    Stream<DynamicTest> archivingEServiceDeprecatedVersionViewRequestDialog() {
        EService eService = publishArchivingEServiceDeprecatedVersionWithRequests();

        return asDelegate()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Visualizza richiesta sulla versione obsoleta di e-service in archiviazione",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica link Vedi ultima versione sulla versione obsoleta di e-service in archiviazione",
                                page -> {},
                                page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION)),
                        new WebScenario<>("Verifica etichetta in archiviazione sulla versione obsoleta di e-service in archiviazione",
                                page -> {},
                                page -> Assertions.assertThat(page.versionStateChipTexts())
                                        .as("Etichette della versione").contains(EServiceDetailPage.VERSION_STATE_ARCHIVING)),
                        new WebScenario<>("Verifica avviso sulla versione obsoleta di e-service in archiviazione per il fruitore con più richieste",
                                page -> {},
                                page -> Assertions.assertThat(page.alertMessages())
                                        .as("Avvisi della pagina")
                                        .anyMatch(alert -> alert.matches(EServiceDetailPage.ALERT_ARCHIVING_ESERVICE_DEPRECATED_VERSION_CONSUMER_PATTERN))),
                        new WebScenario<>("Verifica titolo del dialog Visualizza richiesta sulla versione obsoleta di e-service in archiviazione",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().title().readAndAssert(AgreementRequestDialog.VIEW_TITLE)),
                        new WebScenario<>("Verifica descrizione del dialog Visualizza richiesta sulla versione obsoleta di e-service in archiviazione",
                                page -> page.openAgreementViewDialog(),
                                page -> page.agreementViewDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_VIEW)),
                        new WebScenario<>("Verifica apertura della richiesta dal dialog sulla versione obsoleta di e-service in archiviazione",
                                page -> {
                                    AgreementRequestDialog dialog = page.openAgreementViewDialog();
                                    dialog.selectConsumerTenant(DELEGATOR.getName());
                                    dialog.viewRequestButton().click();
                                },
                                page -> Assertions.assertThat(page.agreementViewDialog().exists())
                                        .as("Dialog 'Visualizza richiesta' dopo il click su 'Visualizza richiesta'").isFalse())
                ));
    }

    private static void upgradeSelectAndConfirm(EServiceDetailPage page, Tenant consumer) {
        AgreementRequestDialog dialog = page.openAgreementUpgradeRequestDialog();
        dialog.selectConsumerTenant(consumer.getName());
        dialog.upgradeRequestButton().click();
    }

    private static void assertUpgradeAlert(EServiceDetailPage page, String expected) {
        Assertions.assertThat(page.agreementUpgradeRequestDialog().alert().read().replaceAll("\\s+", " ").trim())
                .as("Alert del dialog Aggiorna richiesta").isEqualTo(expected);
    }

    private static void assertUpgradeConfirmNotClickable(EServiceDetailPage page) {
        Assertions.assertThat(page.agreementUpgradeRequestDialog().upgradeRequestButton().isDisabled())
                .as("'Aggiorna richiesta' non cliccabile con ente privo degli attributi della nuova versione")
                .isTrue();
    }

    //----------TRE AZIONI ("Visualizza richiesta" + menu con "Richiedi fruizione" e "Completa richiesta")---------

    /**
     * Richiesta attiva del delegato per sé, bozza per conto di Comun Nuovo, secondo delegante (Milano) senza richiesta:
     * 2 richieste valide su 3 fruitori possibili. Con 3 azioni la UI mostra "Visualizza richiesta" come pulsante
     * principale e "Richiedi fruizione" e "Completa richiesta" in un menu, non come pulsanti separati.
     */
    @TestFactory
    @DisplayName("Dettaglio con richiesta attiva e bozza del delegato: Visualizza richiesta + menu con Richiedi fruizione e Completa richiesta")
    Stream<DynamicTest> activeAndDraftRequestsActionsMenu() {
        EService eService = publishEServiceWithActiveAndDraftRequests();

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica pulsante principale Visualizza richiesta con tre azioni",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT)),
                        new WebScenario<>("Verifica voce Richiedi fruizione nel menu delle azioni",
                                page -> {},
                                page -> Assertions.assertThat(page.openActionsMenuAndReadItems())
                                        .as("Voci del menu delle azioni").contains(EServiceDetailPage.BTN_REQUEST_AGREEMENT)),
                        new WebScenario<>("Verifica voce Completa richiesta nel menu delle azioni",
                                page -> {},
                                page -> Assertions.assertThat(page.openActionsMenuAndReadItems())
                                        .as("Voci del menu delle azioni").contains(EServiceDetailPage.BTN_COMPLETE_AGREEMENT)),
                        new WebScenario<>("Verifica assenza del pulsante separato Richiedi fruizione con tre azioni",
                                page -> {},
                                page -> Assertions.assertThat(page.agreementButton().exists())
                                        .as("Pulsante separato 'Richiedi fruizione'").isFalse()),
                        new WebScenario<>("Verifica assenza del pulsante separato Completa richiesta con tre azioni",
                                page -> {},
                                page -> Assertions.assertThat(page.completeAgreementButton().exists())
                                        .as("Pulsante separato 'Completa richiesta'").isFalse()),
                        new WebScenario<>("Verifica apertura del dialog di richiesta da Richiedi fruizione nel menu",
                                page -> page.clickActionsMenuItem(EServiceDetailPage.BTN_REQUEST_AGREEMENT),
                                page -> page.agreementRequestDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_DELEGATE_WITH_REQUESTS_PREFIX
                                                + eService.getName() + "."))
                ));
    }

    //----------RICHIESTE IN BOZZA ("Completa richiesta" + "Richiedi fruizione")---------
    // Regole UI: "Completa richiesta" con almeno una bozza su questa versione; "Richiedi fruizione" se le richieste
    // valide (bozze comprese) sono meno dei fruitori possibili (ente + deleganti). Senza deleghe i due bottoni
    // insieme non possono comparire, quindi ogni caso ha almeno un delegante senza bozza.

    /**
     * Una bozza del delegato per sé e un delegante senza richiesta: 1 richiesta su 2 fruitori possibili.
     */
    @TestFactory
    @DisplayName("Dettaglio con una richiesta in bozza del delegato e delegante senza richiesta")
    Stream<DynamicTest> draftRequestDialogDelegateWithOneDraft() {
        EService eService = publishEServiceWithRequests(AgreementState.DRAFT, null, DELEGATOR);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Completa richiesta con una richiesta in bozza",
                                page -> {},
                                page -> page.completeAgreementButton().readAndAssert(EServiceDetailPage.BTN_COMPLETE_AGREEMENT)),
                        new WebScenario<>("Verifica bottone Richiedi fruizione con una richiesta in bozza",
                                page -> {},
                                page -> page.agreementButton().readAndAssert(EServiceDetailPage.BTN_REQUEST_AGREEMENT)),
                        new WebScenario<>("Verifica descrizione per il delegato con una richiesta in bozza",
                                page -> page.openAgreementRequestDialog(),
                                page -> page.agreementRequestDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_DELEGATE))
                ));
    }

    /**
     * Delegato con più richieste in bozza (per sé e per Comun Nuovo) e un secondo delegante (Milano) senza richiesta:
     * 2 richieste su 3 fruitori possibili. "Completa richiesta" apre il dialog di scelta dell'ente.
     * Lo scenario con "Conferma" è l'ultimo perché apre la bozza esistente.
     */
    @TestFactory
    @DisplayName("Dettaglio con più richieste in bozza per un delegato")
    Stream<DynamicTest> draftRequestDialogDelegateWithDrafts() {
        EService eService = publishEServiceWithRequests(AgreementState.DRAFT, DELEGATOR, SECOND_DELEGATOR);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Completa richiesta con più richieste in bozza",
                                page -> {},
                                page -> page.completeAgreementButton().readAndAssert(EServiceDetailPage.BTN_COMPLETE_AGREEMENT)),
                        new WebScenario<>("Verifica bottone Richiedi fruizione con più richieste in bozza",
                                page -> {},
                                page -> page.agreementButton().readAndAssert(EServiceDetailPage.BTN_REQUEST_AGREEMENT)),
                        new WebScenario<>("Verifica titolo del dialog Completa richiesta",
                                page -> page.openAgreementCompletionDialog(),
                                page -> page.agreementCompletionDialog().title().readAndAssert(AgreementRequestDialog.COMPLETE_TITLE)),
                        new WebScenario<>("Verifica descrizione del dialog Completa richiesta",
                                page -> page.openAgreementCompletionDialog(),
                                page -> page.agreementCompletionDialog().description()
                                        .readAndAssert(AgreementRequestDialog.DESCRIPTION_COMPLETE)),
                        new WebScenario<>("Verifica etichetta del campo ente fruitore nel dialog Completa richiesta",
                                page -> page.openAgreementCompletionDialog(),
                                page -> Assertions.assertThat(page.agreementCompletionDialog().consumerTenantInput().getLabelText())
                                        .as("Etichetta campo ente fruitore")
                                        .startsWith(AgreementRequestDialog.CONSUMER_TENANT_LABEL)),
                        new WebScenario<>("Verifica bottone Annulla nel dialog Completa richiesta",
                                page -> page.openAgreementCompletionDialog(),
                                page -> page.agreementCompletionDialog().cancelButton().readAndAssert(AgreementRequestDialog.BTN_CANCEL)),
                        new WebScenario<>("Verifica bottone Conferma nel dialog Completa richiesta",
                                page -> page.openAgreementCompletionDialog(),
                                page -> page.agreementCompletionDialog().confirmButton().readAndAssert(AgreementRequestDialog.BTN_CONFIRM)),
                        new WebScenario<>("Verifica apertura della bozza esistente confermando il dialog Completa richiesta",
                                page -> {
                                    AgreementRequestDialog dialog = page.openAgreementCompletionDialog();
                                    dialog.selectConsumerTenant(DELEGATOR.getName());
                                    dialog.confirmButton().click();
                                },
                                page -> Assertions.assertThat(page.agreementCompletionDialog().exists())
                                        .as("Dialog 'Completa richiesta' dopo 'Conferma'").isFalse())
                ));
    }

    private static void selectAndConfirm(EServiceDetailPage page, Tenant consumer) {
        AgreementRequestDialog dialog = page.openAgreementRequestDialog();
        dialog.selectConsumerTenant(consumer.getName());
        dialog.confirmButton().click();
    }

    /**
     * Con un ente privo degli attributi il click su "Conferma" non produce effetti: il bottone non è disabilitato
     * (resta rosso) ma il dialog resta aperto.
     */
    private static void assertConfirmNotClickable(EServiceDetailPage page) {
        // Il click su "Conferma" non produce effetti: il dialog resta aperto e non si apre la bozza
        Awaitility.await()
                .alias("'Conferma' ha chiuso il dialog con ente privo degli attributi")
                .during(Duration.ofSeconds(3))
                .atMost(Duration.ofSeconds(5))
                .pollInterval(Duration.ofMillis(500))
                .until(() -> page.agreementRequestDialog().exists());
    }

    private static void assertAlert(EServiceDetailPage page, String expected) {
        Assertions.assertThat(page.agreementRequestDialog().alert().read().replaceAll("\\s+", " ").trim())
                .as("Alert del dialog").isEqualTo(expected);
    }

    /**
     * Pubblica un e-service; se {@code attributeOwner} non è null richiede un attributo certificato nuovo
     * e lo assegna a quell'ente.
     */
    private EService publishEService(Tenant attributeOwner) {
        UpdateEServiceDescriptorCommand updateCommand =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(CONSUMER_THRESHOLD, TOTAL_THRESHOLD);
        Attribute required = null;
        if (attributeOwner != null) {
            required = interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                    .createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
            updateCommand.attributes(Attributes.builder().certified(List.of(required)).build());
        }
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(updateCommand, EServiceDescriptorState.PUBLISHED);
        if (attributeOwner != null) {
            interopJourney.assignCertifiedAttribute(TenantRef.of(attributeOwner.getOrganizationId()), required.getRef());
        }
        return entityStore.getLastOrThrow(EService.class);
    }

    /**
     * E-service con attributo certificato richiesto e delega di fruizione dal delegante al delegato.
     * {@code attributeOwner}: ente a cui assegnare l'attributo, oppure null per non assegnarlo a nessuno.
     */
    private EService publishEServiceWithDelegation(Tenant attributeOwner) {
        UpdateEServiceDescriptorCommand updateCommand =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(CONSUMER_THRESHOLD, TOTAL_THRESHOLD);
        Attribute required = interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
        updateCommand.attributes(Attributes.builder().certified(List.of(required)).build());
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(updateCommand, EServiceDescriptorState.PUBLISHED);
        if (attributeOwner != null) {
            interopJourney.assignCertifiedAttribute(TenantRef.of(attributeOwner.getOrganizationId()), required.getRef());
        }

        EService eService = entityStore.getLastOrThrow(EService.class);
        // La delega di fruizione richiede che l'e-service pubblicato sia già visibile nel catalogo
        interopJourney.waitUntilEService(e -> e.getDescriptorOrThrow(1).getState() == EServiceDescriptorState.PUBLISHED);
        interopJourney
                .withConsumer(DELEGATOR, UserRole.ADMIN)
                .createConsumerDelegation(TenantRef.of(DELEGATE.getOrganizationId()), eService.getRef())
                .withConsumer(DELEGATE, UserRole.ADMIN)
                .approveConsumerDelegation(entityStore.getLastOrThrow(Delegation.class).getRef());
        return eService;
    }

    /**
     * E-service creato e pubblicato dal delegato stesso (utente del test, quindi anche erogatore), con un attributo
     * certificato richiesto creato da Milano. {@code attributeOwner}: ente a cui assegnare l'attributo, oppure null.
     * {@code withDelegation}: il delegante delega al delegato la fruizione dell'e-service.
     */
    private EService publishOwnEService(Tenant attributeOwner, boolean withDelegation) {
        UpdateEServiceDescriptorCommand updateCommand =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(CONSUMER_THRESHOLD, TOTAL_THRESHOLD);
        Attribute required = interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
        updateCommand.attributes(Attributes.builder().certified(List.of(required)).build());
        if (attributeOwner != null) {
            interopJourney.assignCertifiedAttribute(TenantRef.of(attributeOwner.getOrganizationId()), required.getRef());
        }
        interopJourney
                .withProducer(DELEGATE, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(updateCommand, EServiceDescriptorState.PUBLISHED);

        EService eService = entityStore.getLastOrThrow(EService.class);
        if (withDelegation) {
            // La delega di fruizione richiede che l'e-service pubblicato sia già visibile nel catalogo
            interopJourney.waitUntilEService(e -> e.getDescriptorOrThrow(1).getState() == EServiceDescriptorState.PUBLISHED);
            interopJourney
                    .withConsumer(DELEGATOR, UserRole.ADMIN)
                    .createConsumerDelegation(TenantRef.of(DELEGATE.getOrganizationId()), eService.getRef())
                    .withConsumer(DELEGATE, UserRole.ADMIN)
                    .approveConsumerDelegation(entityStore.getLastOrThrow(Delegation.class).getRef());
        }
        return eService;
    }

    /**
     * E-service di Milano senza attributi richiesti (la creazione della bozza verifica gli attributi certificati),
     * con una richiesta del delegato per sé nello stato {@code state}.
     * {@code delegatorWithRequest}: delegante (oppure null) per conto del quale il delegato crea una seconda richiesta.
     * {@code delegatorsWithoutRequest}: altri deleganti senza richiesta; rendono i fruitori possibili più delle
     * richieste, condizione per cui compare anche "Richiedi fruizione".
     */
    private EService publishEServiceWithRequests(AgreementState state, Tenant delegatorWithRequest,
                                                 Tenant... delegatorsWithoutRequest) {
        EService eService = publishEService(null);
        // linkAgreement vuole la Delegation del kernel: della delega salvata serve solo l'id
        it.pagopa.interop.common.kernel.domain.Delegation delegation = null;
        if (delegatorWithRequest != null) {
            delegation = it.pagopa.interop.common.kernel.domain.Delegation.builder()
                    .id(createApprovedDelegation(eService, delegatorWithRequest).getId())
                    .build();
        }
        for (Tenant delegator : delegatorsWithoutRequest) {
            createApprovedDelegation(eService, delegator);
        }
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, state);
        if (delegation != null) {
            interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, state, delegation);
        }
        return eService;
    }

    /**
     * E-service di Milano senza attributi con deleghe da Comun Nuovo e da Milano: richiesta ACTIVE del delegato per sé
     * e richiesta DRAFT per conto di Comun Nuovo, nessuna per Milano (2 richieste valide su 3 fruitori possibili).
     */
    private EService publishEServiceWithActiveAndDraftRequests() {
        EService eService = publishEService(null);
        it.pagopa.interop.common.kernel.domain.Delegation delegation = it.pagopa.interop.common.kernel.domain.Delegation.builder()
                .id(createApprovedDelegation(eService, DELEGATOR).getId())
                .build();
        createApprovedDelegation(eService, SECOND_DELEGATOR);
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE);
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.DRAFT, delegation);
        return eService;
    }

    /**
     * Versione 1 senza attributi con richieste ACTIVE del delegato per sé e per Comun Nuovo (delega accettata);
     * poi Milano pubblica la versione 2, che richiede un attributo certificato nuovo assegnato a {@code attributeOwners}.
     * Le richieste attive lasciano la versione 1 "obsoleta".
     */
    private EService publishDeprecatedVersionWithRequests(Tenant... attributeOwners) {
        Attribute required = interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
        for (Tenant owner : attributeOwners) {
            interopJourney.assignCertifiedAttribute(TenantRef.of(owner.getOrganizationId()), required.getRef());
        }

        EService eService = publishEService(null);
        it.pagopa.interop.common.kernel.domain.Delegation delegation = it.pagopa.interop.common.kernel.domain.Delegation.builder()
                .id(createApprovedDelegation(eService, DELEGATOR).getId())
                .build();
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE);
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE, delegation);

        UpdateEServiceDescriptorCommand newVersion =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(CONSUMER_THRESHOLD, TOTAL_THRESHOLD);
        newVersion.attributes(Attributes.builder().certified(List.of(required)).build());
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .addDescriptor(eService, EServiceDescriptorState.DRAFT)
                .updateDescriptor(newVersion, EServiceDescriptorState.PUBLISHED);
        return entityStore.getLastOrThrow(EService.class);
    }

    /**
     * Versione 1 senza attributi con richieste ACTIVE del delegato per sé e per Comun Nuovo; Milano pubblica la v2
     * (senza nuovi attributi) e, dopo aver atteso che la v1 risulti obsoleta per le richieste attive,
     * mette in archiviazione la sola v1.
     */
    private EService publishArchivingDeprecatedVersionWithRequests() {
        EService eService = publishEService(null);
        it.pagopa.interop.common.kernel.domain.Delegation delegation = it.pagopa.interop.common.kernel.domain.Delegation.builder()
                .id(createApprovedDelegation(eService, DELEGATOR).getId())
                .build();
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE);
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE, delegation);
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .addDescriptor(eService, EServiceDescriptorState.PUBLISHED)
                .waitUntilEService(e -> e.getDescriptorOrThrow(1).getState() == EServiceDescriptorState.DEPRECATED)
                .archiveFirstEServiceDescriptor(GracePeriodDays.NUMBER_30);
        return entityStore.getLastOrThrow(EService.class);
    }

    /**
     * Versione 1 senza attributi con richieste ACTIVE del delegato per sé e per Comun Nuovo; Milano pubblica la v2
     * (la v1 resta obsoleta per le richieste attive) e mette in archiviazione l'intero e-service.
     */
    private EService publishArchivingEServiceDeprecatedVersionWithRequests() {
        EService eService = publishEService(null);
        it.pagopa.interop.common.kernel.domain.Delegation delegation = it.pagopa.interop.common.kernel.domain.Delegation.builder()
                .id(createApprovedDelegation(eService, DELEGATOR).getId())
                .build();
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE);
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE, delegation);
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .addDescriptor(eService, EServiceDescriptorState.PUBLISHED)
                .archiveEService(GracePeriodDays.NUMBER_30);
        return entityStore.getLastOrThrow(EService.class);
    }

    /**
     * Versione 1 senza attributi con richieste ACTIVE del delegato per sé e per Comun Nuovo; poi Milano mette in
     * archiviazione l'intero e-service (la versione 1 resta attiva).
     */
    private EService publishArchivingEServiceWithRequests() {
        EService eService = publishEService(null);
        it.pagopa.interop.common.kernel.domain.Delegation delegation = it.pagopa.interop.common.kernel.domain.Delegation.builder()
                .id(createApprovedDelegation(eService, DELEGATOR).getId())
                .build();
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE);
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE, delegation);
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN).archiveEService(GracePeriodDays.NUMBER_30);
        return entityStore.getLastOrThrow(EService.class);
    }

    /**
     * Versione 1 senza attributi con richieste ACTIVE del delegato per sé e per Comun Nuovo; poi Milano sospende la v1.
     */
    private EService publishSuspendedVersionWithRequests() {
        EService eService = publishEService(null);
        it.pagopa.interop.common.kernel.domain.Delegation delegation = it.pagopa.interop.common.kernel.domain.Delegation.builder()
                .id(createApprovedDelegation(eService, DELEGATOR).getId())
                .build();
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE);
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE, delegation);
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .bringEServiceDescriptorToState(eService, 1, EServiceDescriptorState.SUSPENDED);
        return entityStore.getLastOrThrow(EService.class);
    }

    private WebContractStages.UserStage asDelegate() {
        return webContractValidator.as(User.getTenantAdmin(DELEGATE), DELEGATE);
    }

    /**
     * Parametri di path del dettaglio della versione 1 (obsoleta, sospesa o in archiviazione) invece della versione attiva.
     */
    private static String[] firstVersionPath(EService eService) {
        return new String[]{eService.getId().toString(), eService.getDescriptorOrThrow(1).getId().toString()};
    }

    /**
     * Parametri di path del dettaglio della versione attiva.
     */
    private static String[] activeVersionPath(EService eService) {
        return new String[]{eService.getId().toString(), eService.getActiveDescriptor().getId().toString()};
    }

    private void createApprovedDelegation(EService eService) {
        createApprovedDelegation(eService, DELEGATOR);
    }

    /**
     * Delega di fruizione dell'e-service dal delegante indicato al delegato, accettata dal delegato.
     * Restituisce la delega appena creata.
     */
    private Delegation createApprovedDelegation(EService eService, Tenant delegator) {
        interopJourney
                .withConsumer(delegator, UserRole.ADMIN)
                .createConsumerDelegation(TenantRef.of(DELEGATE.getOrganizationId()), eService.getRef());
        Delegation delegation = entityStore.getLastOrThrow(Delegation.class);
        interopJourney
                .withConsumer(DELEGATE, UserRole.ADMIN)
                .approveConsumerDelegation(delegation.getRef());
        return delegation;
    }
}
