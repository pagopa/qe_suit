package it.pagopa.interop.common.agreement.infrastructure.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.common.agreement.application.AgreementUseCase;
import it.pagopa.interop.common.agreement.domain.Agreement;
import it.pagopa.interop.common.agreement.domain.AgreementCreationFailureReason;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptor;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.Tenant;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public class AgreementSteps {
    private final AgreementUseCase agreementUseCase;
    private final AuthSession authSession;
    private final EntityStore entityStore;
    private final InteropJourney interopJourney;

    @When("l'erogatore accede ai dettagli della richiesta di fruizione ricevuta")
    public void viewProducerAgreementDetails() {
        Agreement agreement = entityStore.getLastOrThrow(Agreement.class);
        Tenant tenant = Tenant.fromOrganizationId(agreement.getProducerId());
        authSession.set(tenant);
        agreementUseCase.viewProducerAgreementDetails(agreement);
    }

    @When("il fruitore accede ai dettagli della richiesta di fruizione inoltrata")
    public void viewConsumerAgreementDetails() {
        Agreement agreement = entityStore.getLastOrThrow(Agreement.class);
        Tenant tenant = Tenant.fromOrganizationId(agreement.getConsumerId());
        authSession.set(tenant);
        agreementUseCase.viewConsumerAgreementDetails(agreement);
    }

    @When("l'erogatore approva la richiesta di fruizione")
    public void approveAgreement() {
        Agreement agreement = entityStore.getLastOrThrow(Agreement.class);
        Tenant producer = Tenant.fromOrganizationId(agreement.getProducerId());
        authSession.set(producer);
        viewProducerAgreementDetails();
        agreementUseCase.activateAgreement(agreement);
    }

    @Then("l'erogatore può scaricare il documento della richiesta di fruizione solo quanto è pronto")
    public void verifyAgreementDownloadAvailabilityForProducer() {
        viewProducerAgreementDetails();
        agreementUseCase.verifyProducerAgreementDownloadAvailability(entityStore.getLastOrThrow(Agreement.class));
    }

    @Then("il fruitore può scaricare il documento della richiesta di fruizione solo quanto è pronto")
    public void verifyAgreementDownloadAvailabilityForConsumer() {
        viewConsumerAgreementDetails();
        agreementUseCase.verifyConsumerAgreementDownloadAvailability(entityStore.getLastOrThrow(Agreement.class));
    }

    // TODO 10/11/2026 attualmente inutilizzato, valutarne rimozione
    @Given("associa un Agreement in stato DRAFT all'{currentEService}")
    public void createAgreement(EService eService) {
        agreementUseCase.createAgreement(eService, eService.getLastDraftDescriptor());
    }

    @Given("una richiesta di fruizione (in ){agreementState} verso l'{currentEService} da parte di/del {tenant}")
    public void createAgreement(AgreementState agreementState, EService eService, Tenant consumer) {
        authSession.set(consumer);
        agreementUseCase.createAgreement(eService, eService.getActiveDescriptor(), agreementState, null);
    }

    @Given("{eServiceByAlias} del/di {tenant} sottoscritto da/dal {tenant} con (una )richiesta di fruizione (in ){agreementState}")
    public void createAgreement(EService eService, Tenant producer, Tenant consumer, AgreementState targetState) {
        interopJourney
                .withConsumer(consumer)
                .linkAgreement(eService, targetState);
    }

    @Given("l'e-service del/di {tenant} sottoscritto da/dal {tenant} con (una )richiesta di fruizione (in ){agreementState}")
    public void createAgreement(Tenant producer, Tenant consumer, AgreementState targetState) {
        EService eService = entityStore.getLastOrThrow(EService.class);
        interopJourney
                .withConsumer(consumer)
                .linkAgreement(eService, targetState);
    }

    @When("{tenant} invia una richiesta di fruizione verso l'e-service")
    public void createAgreement(Tenant consumer) {
        authSession.set(consumer);
        EService eService = entityStore.getLastOrThrow(EService.class);
        agreementUseCase.submitAgreement(
                agreementUseCase.createAgreement(eService, eService.getActiveDescriptor())
        );
    }

    @When("{tenant} tenta di creare una richiesta di fruizione verso l'e-service")
    public void tryToCreateAgreement(Tenant consumer) {
        authSession.set(consumer);
        EService eService = entityStore.getLastOrThrow(EService.class);
        agreementUseCase.tryToCreateAgreement(eService, eService.getActiveDescriptor());
    }

    @Then("la richiesta di creazione fallisce come operazione errata")
    public void shouldFailToCreateAgreementAsMalformed() {
        agreementUseCase.shouldFailToCreateAgreementAsMalformed();
    }

    @When("il sistema impedisce a/al {tenant} di inoltrare una richiesta di fruizione per la {currentArchivedEServiceDescriptor} dell'{currentEService}")
    @When("il sistema impedisce a/al {tenant} di inoltrare una richiesta di fruizione per la {currentDeprecatedEServiceDescriptor} dell'{currentEService}")
    public void createAgreement(Tenant consumer, EServiceDescriptor eServiceDescriptor, EService eService) {
        authSession.set(consumer);
        AgreementCreationFailureReason reason = switch (eServiceDescriptor.getState()){
            case DRAFT,SUSPENDED,ARCHIVING_SUSPENDED, WAITING_FOR_APPROVAL -> AgreementCreationFailureReason.ESERVICE_INVALID_STATE;
            case DEPRECATED -> AgreementCreationFailureReason.DEPRECATED_VERSION;
            case ARCHIVED -> AgreementCreationFailureReason.ARCHIVED_STATE;
            default -> throw new IllegalArgumentException("Status not among the ones to be handled");
        };
        agreementUseCase.shouldFailToCreateAgreement(eService, eServiceDescriptor, reason);
    }

    @Then("la richiesta di fruizione risulta (in ){agreementState}")
    public void checkAgreementState(AgreementState agreementState) {
        Agreement agreement = entityStore.getLastOrThrow(Agreement.class);
        agreementUseCase.awaitState(agreement, Set.of(agreementState));
    }
}
