package it.pagopa.interop.web.eservice.infrastructure;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.suit.component.Snackbar;
import it.pagopa.interop.common.eservice.application.EServiceGateway;
import it.pagopa.interop.common.eservice.application.command.EServiceCreationCommand;
import it.pagopa.interop.common.eservice.application.command.EServiceUpdateCommand;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceUpdateFailureReason;
import it.pagopa.interop.common.eservice.domain.EServiceCreationFailureReason;
import it.pagopa.interop.common.eservice.domain.EServiceArchivingFailureReason;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataCategory;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataField;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.eservice.domain.SoapInterfaceUploadFailureReason;
import it.pagopa.interop.common.eservice.infrastructure.PersonalDataUserMessage;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.EServiceDescriptorRef;
import it.pagopa.interop.common.kernel.domain.EServiceRef;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.web.eservice.application.WebEServiceCreationCommand;
import it.pagopa.interop.web.eservice.infrastructure.page.EServiceEditPage;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerEServiceDetailPage;
import it.pagopa.interop.web.eservice.infrastructure.page.component.EServiceArchivingDialog;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCreatePage;
import it.pagopa.interop.web.infrastructure.SnackbarErrorText;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import static org.assertj.core.api.Assertions.assertThat;

@Service
@RequiredArgsConstructor
public class WebEServiceGateway implements EServiceGateway {

    private static final String DEFAULT_ARCHIVING_REASON = "Archiviazione per sostituzione dell'e-service.";

    private final EServiceCreatePage eServiceCreatePage;
    private final EntityStore entityStore;
    private final WebEServiceGeneralDataGateway generalDataGateway;
    private final ProducerEServiceDetailPage producerEServiceDetailPage;
    private final EServiceEditPage eServiceEditPage;
    private final Snackbar snackbar;


    @Override
    public EService createEService(EServiceCreationCommand command) {
        if (!(command instanceof WebEServiceCreationCommand creationCommand))
            throw new IllegalArgumentException("Invalid command type");

        openEServiceCreation();

        generalDataGateway.fillEServiceGeneralData(creationCommand.getWebEServiceGeneralData());

        EService draftEService = generalDataGateway.readEServiceGeneralData();
        entityStore.upsert(command.getAlias(), draftEService);
        return draftEService;
    }

    @Override
    public void tryUpdateEServiceMetadata(EServiceRef eServiceRef, EServiceUpdateCommand command) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void tryUpdateDraftDescription(EServiceRef eServiceRef, EServiceDescriptorRef descriptorRef, String description) {
        eServiceEditPage.navigateTo(eServiceRef.id().toString(), descriptorRef.id().toString());
        eServiceEditPage.assertLoaded();
        eServiceEditPage.generalDataForm().setEServiceDescription(description);
        eServiceEditPage.saveDraftAndProceed();
    }

    @Override
    public void updateEServiceMetadata(EServiceRef eServiceRef, EServiceUpdateCommand command) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void shouldFailToUpdateEServiceMetadata(EServiceUpdateFailureReason reason) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void deleteEService(EService eService) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public EService getEService(EServiceRef eServiceRef) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void archiveEService(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        openEServiceArchivingDialog(eServiceRef);
        EServiceArchivingDialog dialog = producerEServiceDetailPage.getArchivingDialog();
        fillArchivingDialog(dialog, gracePeriodDays);
        dialog.getArchiveButton().click();
    }

    @Override
    public void tryToArchiveEService(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        archiveEService(eServiceRef, gracePeriodDays);
    }

    @Override
    public void requestEServiceArchiving(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        throw new UnsupportedOperationException("EService archiving requests are not supported on the WEB channel");
    }

    @Override
    public void submitDelegatedEServiceArchiving(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        throw new UnsupportedOperationException("Delegated EService archiving setup is not supported on the WEB channel");
    }

    @Override
    public void approveDelegatedEServiceArchiving(EServiceRef eServiceRef) {
        throw new UnsupportedOperationException("Delegated EService archiving setup is not supported on the WEB channel");
    }

    @Override
    public void cloneEService(EServiceRef eServiceRef, EServiceDescriptorRef descriptorRef) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void shouldFailToArchiveEService(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays, EServiceArchivingFailureReason reason) {
        String expectedMessage = expectedArchivingFailureMessage(reason);

        openEServiceArchivingDialog(eServiceRef);
        EServiceArchivingDialog dialog = producerEServiceDetailPage.getArchivingDialog();
        fillArchivingDialog(dialog, gracePeriodDays);
        dialog.getArchiveButton().click();

        assertArchivingRejection(expectedMessage, reason);
    }

    @Override
    public void shouldFailToRequestEServiceArchiving(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays, EServiceArchivingFailureReason reason) {
        String expectedMessage = expectedArchivingFailureMessage(reason);

        openEServiceArchivingDialog(eServiceRef);
        EServiceArchivingDialog dialog = producerEServiceDetailPage.getArchivingRequestDialog();
        fillArchivingDialog(dialog, gracePeriodDays);
        dialog.getRequestArchivingButton().click();

        assertArchivingRejection(expectedMessage, reason);
    }

    @Override
    public void shouldFailToImportSOAPEService(
            String eserviceName,
            String wsdlResourcePath,
            SoapInterfaceUploadFailureReason reason
    ) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void assertEServiceHasNoInterface(String eserviceName) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void assertEServiceNotAmongProducerEServices(String eserviceName) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void openEServiceCreation() {
        eServiceCreatePage.navigateTo();
        eServiceCreatePage.assertLoaded();
    }

    @Override
    public void openDraftEServiceGeneralData(EService eService) {
        eServiceEditPage.navigateTo(
                eService.getId().toString(), eService.getLastDraftDescriptor().getId().toString()
        );
        eServiceEditPage.assertDraftGeneralDataEditable();
    }

    @Override
    public void shouldFailToUpdateDraftEServiceDescription(String description, EServiceUpdateFailureReason reason) {
        eServiceEditPage.generalDataForm().setEServiceDescription(description).saveDraft();
    }

    @Override
    public void shouldFailToUpdateDraftEServiceName(String name, EServiceUpdateFailureReason reason) {
        eServiceEditPage.generalDataForm().setEServiceName(name).saveDraft();
    }

    @Override
    public void shouldFailToCreateEService(EServiceCreationCommand command, EServiceCreationFailureReason reason) {
        if (!(command instanceof WebEServiceCreationCommand creationCommand)) {
            throw new IllegalArgumentException("Invalid command type");
        }
        openEServiceCreation();
        generalDataGateway.fillEServiceGeneralData(creationCommand.getWebEServiceGeneralData());
        assertThat(snackbar.getErrorMessage())
                .as("EService creation rejection: %s", reason)
                .isNotBlank();
    }

    @Override
    public void shouldRejectLastOperationForPersonalData(EServicePersonalDataField field, EServicePersonalDataCategory category) {
        String message = SnackbarErrorText.mainMessage(snackbar.getErrorMessage());
        assertThat(PersonalDataUserMessage.matches(message, field, category))
                .as("Expected an error snackbar reporting personal data in %s for %s", field.property(), category)
                .isTrue();
    }

    @Override
    public String tryImportEServiceWithPersonalData(TenantRef producer, EServicePersonalDataField field,
                                                   EServicePersonalDataCategory category) {
        throw new UnsupportedOperationException("Personal-data import is not supported on the WEB channel");
    }

    private void openEServiceArchivingDialog(EServiceRef eServiceRef) {
        EService eService = entityStore.getById(eServiceRef.id(), EService.class)
                .orElseThrow(() -> new IllegalStateException("EService not found in scenario context: " + eServiceRef.id()));
        producerEServiceDetailPage.navigateTo(
                eService.getId().toString(), eService.getActiveDescriptor().getId().toString()
        );
        producerEServiceDetailPage.assertLoaded();
        producerEServiceDetailPage.getActionsMenuButton().click();
        producerEServiceDetailPage.getArchiveEServiceButton().click();
    }

    private void fillArchivingDialog(EServiceArchivingDialog dialog, GracePeriodDays gracePeriodDays) {
        dialog.setGracePeriodDays(gracePeriodDays);
        dialog.getContinueButton().click();
        dialog.setArchivingReason(DEFAULT_ARCHIVING_REASON);
    }

    private String expectedArchivingFailureMessage(EServiceArchivingFailureReason reason) {
        return switch (reason) {
            case ARCHIVING_BEFORE_DESCRIPTOR ->
                    "Non puoi archiviare l’e-service prima di una versione già in fase di archiviazione. Seleziona una durata più lunga.";
        };
    }

    private void assertArchivingRejection(String expectedMessage, EServiceArchivingFailureReason reason) {
        assertThat(snackbar.getErrorMessage())
                .as("EService archiving rejection: %s", reason)
                .isEqualTo(expectedMessage);
    }

    @Override
    public boolean supports(Channel delimiter) {
        return delimiter == Channel.WEB_BROWSER;
    }

    @Override
    public void attemptProducerEServiceDetailsRead(EServiceRef eServiceRef) {
        throw new UnsupportedOperationException("WebEServiceGateway does not support attemptProducerEServiceDetailsRead operation");
    }

    @Override
    public void attemptNameUpdate(EServiceRef eServiceRef, String name) {
        throw new UnsupportedOperationException("WebEServiceGateway does not support attemptNameUpdate operation");
    }

    @Override
    public void attemptDelegatedArchivingRequest(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        throw new UnsupportedOperationException("attemptDelegatedArchivingRequest is not supported on the WEB channel");
    }

    @Override
    public void submitDelegatedArchivingRequest(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        throw new UnsupportedOperationException("submitDelegatedArchivingRequest is not supported on the WEB channel");
    }

    @Override
    public void attemptCancelDelegatedArchivingRequest(EServiceRef eServiceRef) {
        throw new UnsupportedOperationException("attemptCancelDelegatedArchivingRequest is not supported on the WEB channel");
    }

    @Override
    public void attemptEServiceDeletion(EServiceRef eServiceRef) {
        throw new UnsupportedOperationException("attemptEServiceDeletion is not supported on the WEB channel");
    }

    @Override
    public void attemptDelegationFlagsUpdate(EServiceRef eServiceRef) {
        throw new UnsupportedOperationException("attemptDelegationFlagsUpdate is not supported on the WEB channel");
    }

    @Override
    public void attemptSignalHubUpdate(EServiceRef eServiceRef) {
        throw new UnsupportedOperationException("attemptSignalHubUpdate is not supported on the WEB channel");
    }

    @Override
    public void attemptPersonalDataFlagUpdate(EServiceRef eServiceRef) {
        throw new UnsupportedOperationException("attemptPersonalDataFlagUpdate is not supported on the WEB channel");
    }

    @Override
    public void attemptInstanceUpgrade(EServiceRef eServiceRef) {
        throw new UnsupportedOperationException("attemptInstanceUpgrade is not supported on the WEB channel");
    }

    @Override
    public void attemptDescriptionUpdate(EServiceRef eServiceRef, String description) {
        throw new UnsupportedOperationException("attemptDescriptionUpdate is not supported on the WEB channel");
    }

    @Override
    public void attemptPartialNameUpdate(EServiceRef eServiceRef, String name) {
        throw new UnsupportedOperationException("attemptPartialNameUpdate is not supported on the WEB channel");
    }

    @Override
    public void attemptEServiceImportFromFile(String filePath) {
        throw new UnsupportedOperationException("attemptEServiceImportFromFile is not supported on the WEB channel");
    }

    @Override
    public void attemptGeneralDataUpdateWithName(EServiceRef eServiceRef, String name) {
        throw new UnsupportedOperationException("attemptGeneralDataUpdateWithName is not supported on the WEB channel");
    }
}
