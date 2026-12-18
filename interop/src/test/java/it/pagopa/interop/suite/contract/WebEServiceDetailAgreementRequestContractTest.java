package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebContractStages;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.attribute.domain.Attribute;
import it.pagopa.interop.common.attribute.domain.Attributes;
import it.pagopa.interop.common.delegation.application.command.ProducerDelegationCreationCommand;
import it.pagopa.interop.common.delegation.domain.Delegation;
import it.pagopa.interop.common.delegation.domain.DelegationState;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.application.command.UpdateEServiceDescriptorCommand;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.DelegationRef;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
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

/**
 * Richiesta di fruizione sul dettaglio e-service del catalogo, con dati reali preparati tramite journey.
 * Le combinazioni ottenute con risposte BFF sintetiche sono in {@link WebEServiceDetailMockContractTest}.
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
@DisplayName("Web Contract Test - Dettaglio e-service, richiesta di fruizione con dati reali")
public class WebEServiceDetailAgreementRequestContractTest {

    // Comune A: erogatore e delegante
    private static final Tenant PRODUCER = Tenant.COMUNE_DI_MILANO;
    // Comune B: delegato in erogazione, inoltra la richiesta di fruizione verso A e apre il catalogo
    private static final Tenant DELEGATE = Tenant.COMUNE_DI_POZZALLO;
    private static final int CONSUMER_THRESHOLD = 20;
    private static final int TOTAL_THRESHOLD = 40;

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private final EntityStore entityStore;

    /**
     * Sulla versione 2 compare solo "Visualizza richiesta": dopo la richiesta inoltrata "Richiedi fruizione" non c'è.
     * Sequenza: A crea v1 e v2, delega l'erogazione a B; B accetta la delega e inoltra la richiesta di fruizione
     * verso A, poi apre il dettaglio dal catalogo e verifica i bottoni.
     */
    @TestFactory
    @DisplayName("Verifica dettaglio del delegato in erogazione con richiesta di fruizione inoltrata")
    Stream<DynamicTest> checkDelegateWithAgreementRequestOnCatalog() {
        EService published = publishEService();
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN).addDescriptor(published, EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        interopJourney.createProducerDelegation(ProducerDelegationCreationCommand.builder()
                .delegator(PRODUCER)
                .delegate(DELEGATE)
                .eServiceRef(eService.getRef())
                .targetState(DelegationState.WAITING_FOR_APPROVAL)
                .build());
        DelegationRef delegationRef = entityStore.getLastOrThrow(Delegation.class).getRef();

        interopJourney.withProducer(DELEGATE, UserRole.ADMIN).approveProducerDelegation(delegationRef);
        // Dopo l'accettazione della delega, B inoltra la richiesta di fruizione verso A
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE);

        // La verifica dei bottoni è fatta dal delegato (Comune B)
        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica assenza del bottone Richiedi fruizione per il delegato",
                                page -> {},
                                page -> Assertions.assertThat(page.agreementButton().exists())
                                        .as("Bottone 'Richiedi fruizione'").isFalse()),
                        new WebScenario<>("Verifica bottone Visualizza richiesta per il delegato",
                                page -> {},
                                page -> page.viewAgreementButton().readAndAssert(EServiceDetailPage.BTN_VIEW_AGREEMENT))
                ));
    }

    /**
     * Richiesta di fruizione per un fruitore che soddisfa i requisiti (nessun attributo richiesto).
     */
    @TestFactory
    Stream<DynamicTest> checkAgreementRequestAvailableOnCatalog() {
        EService eService = publishEService();

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica Richiedi fruizione abilitato con requisiti soddisfatti",
                                page -> {},
                                page -> Assertions.assertThat(page.agreementButton().isDisabled())
                                        .as("'Richiedi fruizione' abilitato").isFalse()),
                        new WebScenario<>("Verifica assenza dell’avviso attributi mancanti con requisiti soddisfatti",
                                page -> {},
                                page -> Assertions.assertThat(page.missingAttributesAlert().exists())
                                        .as("Alert attributi mancanti").isFalse())
                ));
    }

    /**
     * Richiesta di fruizione per un fruitore privo dell'attributo certificato richiesto (error path prodotto dal test):
     * l'attributo è creato e richiesto dall'e-service ma non assegnato a DELEGATE.
     */
    @TestFactory
    Stream<DynamicTest> checkAgreementRequestWithMissingAttributesOnCatalog() {
        Attribute required = interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
        UpdateEServiceDescriptorCommand updateCommand =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(CONSUMER_THRESHOLD, TOTAL_THRESHOLD);
        updateCommand.attributes(Attributes.builder().certified(List.of(required)).build());
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(updateCommand, EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica avviso attributi mancanti",
                                page -> {},
                                page -> Assertions.assertThat(page.missingAttributesAlert().read())
                                        .as("Alert attributi mancanti")
                                        .contains(EServiceDetailPage.MISSING_ATTRIBUTES_FRAGMENT)),
                        // Senza attributi richiesti il bottone "Richiedi fruizione" non è presente
                        new WebScenario<>("Verifica assenza di Richiedi fruizione senza gli attributi richiesti",
                                page -> {
                                },
                                page -> Assertions.assertThat(page.agreementButton().exists())
                                        .as("Bottone 'Richiedi fruizione'").isFalse()),
                        new WebScenario<>("Verifica apertura della tab Requisiti di accesso dall’avviso attributi mancanti",
                                page -> page.missingAttributesLink().click(),
                                page -> Assertions.assertThat(page.entryRequirementsTab().isActive())
                                        .as("Tab 'Requisiti di accesso' attiva").isTrue())
                ));
    }

    /**
     * Requisito certificato con due attributi in OPPURE; DELEGATE possiede il primo (stato verde).
     */
    @TestFactory
    @DisplayName("Verifica requisito certificato posseduto (stato verde)")
    Stream<DynamicTest> checkCertifiedRequirementOwnedOnCatalog() {
        List<Attribute> requirement = createCertifiedRequirementWithTwoAttributes();
        interopJourney.assignCertifiedAttribute(TenantRef.of(DELEGATE.getOrganizationId()), requirement.get(0).getRef());
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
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

    /**
     * Requisito certificato con due attributi in OPPURE; DELEGATE non ne possiede nessuno (stato rosso).
     */
    @TestFactory
    @DisplayName("Verifica requisito certificato non posseduto (stato rosso)")
    Stream<DynamicTest> checkCertifiedRequirementMissingOnCatalog() {
        createCertifiedRequirementWithTwoAttributes();
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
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

    /**
     * Pubblica un e-service di PRODUCER che richiede due attributi certificati nello stesso gruppo (OPPURE).
     */
    private List<Attribute> createCertifiedRequirementWithTwoAttributes() {
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN);
        List<Attribute> requirement = List.of(
                interopJourney.createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED"),
                interopJourney.createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED"));
        UpdateEServiceDescriptorCommand updateCommand =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(CONSUMER_THRESHOLD, TOTAL_THRESHOLD);
        updateCommand.attributes(Attributes.builder().certified(requirement).build());
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(updateCommand, EServiceDescriptorState.PUBLISHED);
        return requirement;
    }

    private static void assertRequirementHint(EServiceDetailPage page, String hint) {
        Assertions.assertThat(page.entryRequirementsPanel().certifiedRequirementCards())
                .extracting(card -> card.read())
                .as("Card dei requisiti")
                .anyMatch(text -> text.contains(hint));
    }

    /**
     * Fruitore senza deleghe con una richiesta di fruizione ACTIVE sulla versione pubblicata.
     */
    @TestFactory
    @DisplayName("Verifica dettaglio con richiesta di fruizione attiva")
    Stream<DynamicTest> checkActiveAgreementOnCatalog() {
        EService eService = publishEService();
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.ACTIVE);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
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

    /**
     * Fruitore senza deleghe con una richiesta ACTIVE sulla versione 1; PRODUCER pubblica la versione 2 e la v1
     * diventa obsoleta. Si apre la versione 1.
     */
    @TestFactory
    @DisplayName("Verifica dettaglio con richiesta aggiornabile a nuova versione")
    Stream<DynamicTest> checkUpgradableAgreementOnCatalog() {
        EService published = publishEService();
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .addDescriptor(published, EServiceDescriptorState.PUBLISHED)
                .waitUntilEService(e -> e.getDescriptorOrThrow(1).getState() == EServiceDescriptorState.DEPRECATED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asDelegate()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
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

    /**
     * Fruitore senza deleghe con una richiesta ACTIVE sulla versione 1; PRODUCER pubblica la versione 2 (senza
     * attributi certificati) e, dopo che la v1 risulta obsoleta, la mette in archiviazione. Si apre la versione 1.
     */
    @TestFactory
    @DisplayName("Verifica dettaglio di versione in archiviazione con richiesta aggiornabile")
    Stream<DynamicTest> checkArchivingVersionWithUpgradableAgreementOnCatalog() {
        EService published = publishEService();
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .addDescriptor(published, EServiceDescriptorState.PUBLISHED)
                .waitUntilEService(e -> e.getDescriptorOrThrow(1).getState() == EServiceDescriptorState.DEPRECATED)
                .archiveFirstEServiceDescriptor(GracePeriodDays.NUMBER_30);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asDelegate()
                .on(EServiceDetailPage.class, firstVersionPath(eService))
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

    /**
     * Fruitore senza deleghe con una richiesta in bozza: 1 richiesta su 1 fruitore possibile, quindi solo
     * "Completa richiesta" e non "Richiedi fruizione".
     */
    @TestFactory
    @DisplayName("Verifica dettaglio con richiesta di fruizione in bozza")
    Stream<DynamicTest> checkDraftAgreementOnCatalog() {
        EService eService = publishEService();
        interopJourney.withConsumer(DELEGATE, UserRole.ADMIN).linkAgreement(eService, AgreementState.DRAFT);

        return asDelegate()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica bottone Completa richiesta",
                                page -> {},
                                page -> page.completeAgreementButton().readAndAssert(EServiceDetailPage.BTN_COMPLETE_AGREEMENT)),
                        new WebScenario<>("Verifica assenza del bottone Richiedi fruizione con una bozza e senza deleghe",
                                page -> {},
                                page -> Assertions.assertThat(page.agreementButton().exists())
                                        .as("Bottone 'Richiedi fruizione'").isFalse())
                ));
    }

    private EService publishEService() {
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(CONSUMER_THRESHOLD, TOTAL_THRESHOLD),
                        EServiceDescriptorState.PUBLISHED);
        return entityStore.getLastOrThrow(EService.class);
    }

    private WebContractStages.UserStage asDelegate() {
        return webContractValidator.as(User.getTenantAdmin(DELEGATE), DELEGATE);
    }

    /**
     * Parametri di path del dettaglio della versione attiva.
     */
    private static String[] activeVersionPath(EService eService) {
        return new String[]{eService.getId().toString(), eService.getActiveDescriptor().getId().toString()};
    }

    /**
     * Parametri di path del dettaglio della versione 1.
     */
    private static String[] firstVersionPath(EService eService) {
        return new String[]{eService.getId().toString(), eService.getDescriptorOrThrow(1).getId().toString()};
    }
}
