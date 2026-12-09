package it.pagopa.interop.common.eservice.infrastructure.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.application.EServiceUseCase;
import it.pagopa.interop.common.eservice.domain.*;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.utils.RandomUtils;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.common.kernel.domain.UserRole;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class EServiceSteps {
    private final EServiceDescriptorUseCase descriptorUseCase;
    private final InteropJourney interopJourney;
    private final EServiceUseCase eServiceUseCase;
    private final AuthSession authSession;
    private String lastImportedEServiceName;

    @When("l'erogatore tenta di importare un e-service con dati personali di categoria {personalDataCategory} nel campo \"{personalDataField}\"")
    public void tryImportEServiceWithPersonalData(EServicePersonalDataCategory category, EServicePersonalDataField field) {
        var producer = TenantRef.of(authSession.getTenant().getOrganizationId());
        lastImportedEServiceName = eServiceUseCase.tryImportEServiceWithPersonalData(producer, field, category);
    }

    @Then("l'importazione viene rifiutata per dati personali di categoria {personalDataCategory} nel campo \"{personalDataField}\"")
    public void shouldRejectImportForPersonalData(EServicePersonalDataCategory category, EServicePersonalDataField field) {
        eServiceUseCase.shouldRejectLastOperationForPersonalData(field, category);
    }

    @Given("un e-service SOAP in bozza creato dall'erogatore")
    public void createDraftSoapEService() {
        interopJourney.createEService(
                cmd -> cmd.technology(EServiceTechnology.SOAP),
                EServiceDescriptorState.DRAFT
        );
    }

    @When("l'erogatore tenta di importare un e-service SOAP con interfaccia {string} ottenendo un rifiuto per \"{soapInterfaceUploadFailureReason}\"")
    public void rejectSoapEServiceImport(String fixture, SoapInterfaceUploadFailureReason reason) {
        lastImportedEServiceName = RandomUtils.randomAlphanumericName("import-eservice", 20);
        interopJourney.shouldFailToImportSOAPEService(lastImportedEServiceName, "assets/wsdl/" + fixture, reason);
    }

    @Then("l'e-service importato non è presente tra gli e-service dell'erogatore")
    public void assertImportedEServiceNotPresentInProducerCatalog() {
        interopJourney.assertEServiceNotPresentInProducerCatalog(lastImportedEServiceName);
    }

    @Given("un e-service in modalità di {eServiceMode} creato e pubblicato da/dal {tenant}")
    public void createAndPublishEServiceWithMode(EServiceMode mode, Tenant producer) {
        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(command -> command.mode(mode), EServiceDescriptorState.PUBLISHED);
    }

    @Given("la versione {int} dell'{currentEService} (è )in fase di archiviazione con un periodo di preavviso di {gracePeriodDays} giorni")
    public void prepareArchivingDescriptor(int versionNumber, EService eService, GracePeriodDays gracePeriodDays) {
        descriptorUseCase.archiveDescriptor(
                eService,
                eService.findDescriptor(versionNumber).orElseThrow(() -> new IllegalStateException("Descriptor version not found")),
                gracePeriodDays
        );

        interopJourney.waitUntilEService(refreshed -> {
                    EServiceDescriptor descriptor = refreshed.findDescriptor(versionNumber).orElseThrow(() -> new IllegalStateException("Descriptor version not found"));
                    return descriptor.getState() == EServiceDescriptorState.ARCHIVING
                            && refreshed.getLatestDescriptor().getState() == EServiceDescriptorState.PUBLISHED;
                }
        );
    }

    @When("l'erogatore tenta di archiviare l'{currentEService} con un periodo di preavviso di {gracePeriodDays} giorni e una motivazione valida")
    public void archiveEService(EService eService, GracePeriodDays gracePeriodDays) {
        eServiceUseCase.archiveEService(eService, gracePeriodDays);
    }

    @Then("il sistema rifiuta l'archiviazione dell'{currentEService} da parte dell'erogatore con un periodo di preavviso di {gracePeriodDays} giorni e una motivazione valida")
    public void rejectEServiceArchiving(EService eService, GracePeriodDays gracePeriodDays) {
        eServiceUseCase.shouldFailToArchiveEService(
                eService, gracePeriodDays, EServiceArchivingFailureReason.ARCHIVING_BEFORE_DESCRIPTOR
        );
    }

    @Then("il sistema rifiuta la richiesta di archiviazione dell'{currentEService} da parte del delegato con un periodo di preavviso di {gracePeriodDays} giorni e una motivazione valida")
    public void rejectEServiceArchivingRequest(EService eService, GracePeriodDays gracePeriodDays) {
        eServiceUseCase.shouldFailToRequestEServiceArchiving(
                eService, gracePeriodDays, EServiceArchivingFailureReason.ARCHIVING_BEFORE_DESCRIPTOR
        );
    }
}
