package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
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
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.DelegationRef;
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
     * Sulla versione 2 compaiono sia "Richiedi fruizione" sia "Visualizza richiesta".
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
        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should show the request agreement button to the delegate",
                        page -> {},
                        page -> page.agreementButton().readAndAssert(EServiceDetailPage.BTN_REQUEST_AGREEMENT)),
                new WebScenario<>("Should show the view request button to the delegate",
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

        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should be able to request the agreement when requirements are met",
                        page -> {},
                        page -> Assertions.assertThat(page.agreementButton().isDisabled())
                                .as("'Richiedi fruizione' abilitato").isFalse()),
                new WebScenario<>("Should not see the missing attributes alert when requirements are met",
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

        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should see the missing attributes alert",
                        page -> {},
                        page -> Assertions.assertThat(page.missingAttributesAlert().read())
                                .as("Alert attributi mancanti")
                                .contains(EServiceDetailPage.MISSING_ATTRIBUTES_FRAGMENT)),
                // Figma p36/p62: senza attributi richiesti il bottone "Richiedi fruizione" non è presente
                new WebScenario<>("Should not show the agreement request button without the required attributes",
                        page -> {
                        },
                        page -> Assertions.assertThat(page.agreementButton().exists())
                                .as("Bottone 'Richiedi fruizione'").isFalse()),
                new WebScenario<>("Should open the entry requirements tab from the missing attributes alert",
                        page -> page.missingAttributesLink().click(),
                        page -> Assertions.assertThat(page.entryRequirementsTab().isActive())
                                .as("Tab 'Requisiti di accesso' attiva").isTrue())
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

    private Stream<DynamicTest> onCatalogDetail(EService eService, Stream<WebScenario<EServiceDetailPage>> scenarios) {
        return webContractValidator
                .as(User.getTenantAdmin(DELEGATE), DELEGATE)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(scenarios);
    }
}
