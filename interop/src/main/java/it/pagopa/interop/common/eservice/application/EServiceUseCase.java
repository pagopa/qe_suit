package it.pagopa.interop.common.eservice.application;

import it.pagopa.interop.common.eservice.application.command.EServiceCreationCommand;
import it.pagopa.interop.common.eservice.application.command.EServiceUpdateCommand;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceArchivingFailureReason;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataCategory;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataField;
import it.pagopa.interop.common.eservice.domain.EServiceUpdateFailureReason;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.eservice.domain.SoapInterfaceUploadFailureReason;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

@Service
@RequiredArgsConstructor
public class EServiceUseCase {
    private final EServiceGateway eServiceGateway;
    private final EServiceRequestFactory requestFactory;

    public EService createEService(Consumer<EServiceCreationCommand> config) {
        EServiceCreationCommand creationCommand = requestFactory.defaultCreationEServiceCommand();
        config.accept(creationCommand);

        return createEService(creationCommand);
    }

    public EService createEService(EServiceCreationCommand creationCommand) {
        return eServiceGateway.createEService(creationCommand);
    }

    public void tryUpdateEServiceMetadata(EService eService, EServiceUpdateCommand command) {
        eServiceGateway.tryUpdateEServiceMetadata(eService.getRef(), command);
    }

    public void tryUpdateDraftDescription(EService eService, String description) {
        var draft = eService.findDraftDescriptor().orElseThrow(() ->
                new IllegalStateException("No draft descriptor for e-service " + eService.getId()));
        eServiceGateway.tryUpdateDraftDescription(eService.getRef(), draft.getRef(), description);
    }

    public void updateEServiceMetadata(EService eService, EServiceUpdateCommand command) {
        eServiceGateway.updateEServiceMetadata(eService.getRef(), command);
    }

    public void shouldFailToUpdateEServiceMetadata(EServiceUpdateFailureReason reason) {
        eServiceGateway.shouldFailToUpdateEServiceMetadata(reason);
    }

    public void deleteEService(EService eService) {
        eServiceGateway.deleteEService(eService);
    }

    public EService getEService(EService eService) {
        return eServiceGateway.getEService(eService.getRef());
    }

    public void archiveEService(EService eService, GracePeriodDays gracePeriodDays) {
        eServiceGateway.archiveEService(eService.getRef(), gracePeriodDays);
    }

    public void cloneEService(EService eService) {
        eServiceGateway.cloneEService(eService.getRef(), eService.getLatestDescriptor().getRef());
    }

    public void shouldFailToArchiveEService(EService eService, GracePeriodDays gracePeriodDays, EServiceArchivingFailureReason reason) {
        eServiceGateway.shouldFailToArchiveEService(eService.getRef(), gracePeriodDays, reason);
    }

    public void shouldFailToRequestEServiceArchiving(EService eService, GracePeriodDays gracePeriodDays, EServiceArchivingFailureReason reason) {
        eServiceGateway.shouldFailToRequestEServiceArchiving(eService.getRef(), gracePeriodDays, reason);
    }

    public void shouldFailToImportSOAPEService(
            String eserviceName,
            String wsdlResourcePath,
            SoapInterfaceUploadFailureReason reason
    ) {
        eServiceGateway.shouldFailToImportSOAPEService(eserviceName, wsdlResourcePath, reason);
    }

    public void assertEServiceNotPresentInProducerCatalog(String eserviceName) {
        eServiceGateway.assertEServiceNotPresentInProducerCatalog(eserviceName);
    }

    public void shouldRejectLastOperationForPersonalData(EServicePersonalDataField field, EServicePersonalDataCategory category) {
        eServiceGateway.shouldRejectLastOperationForPersonalData(field, category);
    }

    public void shouldHavePersistedDescription(EService eService, String expectedDescription) {
        assertThat(expectedDescription.equals(getEService(eService).getDescription()))
                .as("The persisted description of e-service %s matches the expected value", eService.getId())
                .isTrue();
    }

    public String tryImportEServiceWithPersonalData(TenantRef producer, EServicePersonalDataField field,
                                                    EServicePersonalDataCategory category) {
        return eServiceGateway.tryImportEServiceWithPersonalData(producer, field, category);
    }

}
