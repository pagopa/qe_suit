package it.pagopa.interop.common.eservice.application;

import it.pagopa.interop.common.eservice.application.command.EServiceCreationCommand;
import it.pagopa.interop.common.eservice.application.command.UpdateEServiceDescriptorCommand;
import it.pagopa.interop.common.attribute.domain.Attributes;
import it.pagopa.interop.common.eservice.domain.*;
import it.pagopa.interop.common.kernel.domain.ApiInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class EServiceDescriptorUseCase {
    private final EServiceDescriptorGateway eServiceDescriptorGateway;
    private final EServiceRequestFactory requestFactory;

    public EServiceDescriptor getDescriptor(EService eService, EServiceDescriptor descriptor) {
        return eServiceDescriptorGateway.getEServiceDescriptor(eService.getRef(), descriptor.getRef());
    }

    public EServiceDescriptor awaitState(EService eService, EServiceDescriptor descriptor, EServiceDescriptorState expectedState) {
        return eServiceDescriptorGateway.awaitDescriptorState(eService.getRef(), descriptor.getRef(), expectedState);
    }

    public EServiceDescriptor addDescriptor(EService eService) {
        return eServiceDescriptorGateway.addDescriptor(eService.getRef());
    }

    public EServiceDescriptor getOrCreateDescriptor(EService eService, int version) {
        return eService.findDescriptor(version).orElseGet(() -> {
            int latestVersion = eService.getDescriptors().stream()
                    .mapToInt(descriptor -> Integer.parseInt(descriptor.getVersion()))
                    .max().orElse(0);
            if (version != latestVersion + 1) {
                throw new IllegalArgumentException("You are trying to create version " + version
                        + " but the latest available version is " + latestVersion);
            }
            if (eService.findDraftDescriptor().isPresent()) {
                throw new IllegalArgumentException(
                        "The latest available version is in draft status; it is not possible to create another one."
                );
            }
            EServiceDescriptor created = addDescriptor(eService);
            eService.upsertDescriptor(created);
            return created;
        });
    }

    public EServiceDescriptor publishDescriptor(EService eService, EServiceDescriptor descriptor) {
        if (descriptor.getState() == EServiceDescriptorState.PUBLISHED) return descriptor;

        EServiceDescriptorTransitions.requireDirectTransition(descriptor.getState(), EServiceDescriptorState.PUBLISHED);

        return eServiceDescriptorGateway.publishDescriptor(eService.getRef(), descriptor.getRef());
    }

    public EServiceDescriptor publishDescriptorAwaitingApproval(EService eService, EServiceDescriptor descriptor) {
        EServiceDescriptorTransitions.requireDirectTransition(descriptor.getState(), EServiceDescriptorState.WAITING_FOR_APPROVAL);
        return eServiceDescriptorGateway.publishDescriptorAwaitingApproval(eService.getRef(), descriptor.getRef());
    }

    public EServiceDescriptor updateDescriptor(EService eService, EServiceDescriptor descriptor, UpdateEServiceDescriptorCommand command) {
        return eServiceDescriptorGateway.updateDescriptor(eService.getRef(), descriptor.getRef(), command);
    }

    public EServiceDescriptor updateRequiredAttributes(EService eService, EServiceDescriptor descriptor, Attributes attributes) {
        if (descriptor.getState() != EServiceDescriptorState.DRAFT) {
            throw new IllegalStateException("Required attributes can only be configured on a draft descriptor");
        }
        UpdateEServiceDescriptorCommand command = requestFactory.defaultUpdateDescriptorCommand();
        command.attributes(attributes);
        return updateDescriptor(eService, descriptor, command);
    }

    public EServiceDescriptor suspendDescriptor(EService eService, EServiceDescriptor descriptor) {
        EServiceDescriptorTransitions.suspensionTarget(descriptor.getState());
        return eServiceDescriptorGateway.suspendDescriptor(eService.getRef(), descriptor.getRef());
    }

    public EServiceDescriptor linkOpenApiInterface(EService eService, EServiceDescriptor descriptor, ApiInterface apiInterface) {
        return eServiceDescriptorGateway.linkOpenApiInterface(eService.getRef(), descriptor.getRef(), apiInterface);
    }

    public void shouldFailToUploadInterface(
            EService eService,
            EServiceDescriptor descriptor,
            String interfaceResourcePath,
            SoapInterfaceUploadFailureReason reason
    ) {
        eServiceDescriptorGateway.shouldFailToUploadInterface(
                eService.getRef(),
                descriptor.getRef(),
                interfaceResourcePath,
                reason
        );
    }

    public EServiceDescriptor archiveDescriptor(EService eService, EServiceDescriptor descriptor, GracePeriodDays gracePeriodDays) {
        eServiceDescriptorGateway.archiveDescriptor(eService.getRef(), descriptor.getRef(), gracePeriodDays);
        return descriptor;
    }

    public EServiceDescriptor prepareDescriptorForPublication(EService eService, EServiceDescriptor descriptor, Consumer<UpdateEServiceDescriptorCommand> config) {
        UpdateEServiceDescriptorCommand command = publicationCommand(descriptor);
        config.accept(command);
        return prepareDescriptorForPublication(eService, descriptor, command);
    }

    public EServiceDescriptor prepareDescriptorForPublication(EService eService, EServiceDescriptor descriptor, UpdateEServiceDescriptorCommand command) {
        if (descriptor.getState() != EServiceDescriptorState.DRAFT)
            throw new IllegalStateException("Cannot prepare a descriptor in state " + descriptor.getState());

        if (command == null) command = publicationCommand(descriptor);
        else if (command.getApiInterface() == null && descriptor.getInterfaceDocument() == null)
            command.apiInterface(requestFactory.prepareDescriptorForPublicationCommand().getApiInterface());

        return eServiceDescriptorGateway.updateDescriptor(eService.getRef(), descriptor.getRef(), command);
    }

    private UpdateEServiceDescriptorCommand publicationCommand(EServiceDescriptor descriptor) {
        UpdateEServiceDescriptorCommand command = requestFactory.prepareDescriptorForPublicationCommand();
        if (descriptor.getAgreementApprovalPolicy() != null) {
            command.agreementApprovalPolicy(descriptor.getAgreementApprovalPolicy());
        }
        if (descriptor.getDailyCallsPerConsumer() != null) {
            command.dailyCallsPerConsumer(descriptor.getDailyCallsPerConsumer());
        }
        if (descriptor.getDailyCallsTotal() != null) {
            command.dailyCallsTotal(descriptor.getDailyCallsTotal());
        }
        if (descriptor.getAttributes() != null) command.attributes(descriptor.getAttributes());
        if (descriptor.getAgreementApprovalPolicy() != null) command.agreementApprovalPolicy(descriptor.getAgreementApprovalPolicy());
        if (descriptor.getInterfaceDocument() != null) {
            command.apiInterface(null);
        }
        return command;
    }

    public EServiceCreationCommand getDefaultEServiceCreationCommand(boolean async) {
        EServiceCreationCommand command = requestFactory.defaultCreationEServiceCommand();
        command.isAsync(async);
        return command;
    }

    public UpdateEServiceDescriptorCommand getUpdateEServiceDescriptorCommand(int consumerThreshold, int totalThreshold) {
        UpdateEServiceDescriptorCommand command = requestFactory.defaultUpdateDescriptorCommand();
        command.dailyCallsPerConsumer(consumerThreshold);
        command.dailyCallsTotal(totalThreshold);
        return command;
    }

    public EServiceDescriptor configureTemplateInstanceSOAPInterface(
            EService eService,
            EServiceDescriptor descriptor,
            List<SoapAddressConfiguration> addresses
    ) {
        return eServiceDescriptorGateway.configureTemplateInstanceSOAPInterface(
                eService.getRef(), descriptor.getRef(), List.copyOf(addresses)
        );
    }

    public void shouldFailToConfigureSOAPInterface(
            EService eService,
            EServiceDescriptor descriptor,
            List<SoapAddressConfiguration> addresses,
            EServiceTemplateSOAPInterfaceFailureReason reason
    ) {
        var before = eServiceDescriptorGateway.readInterfaceSnapshot(eService.getRef(), descriptor.getRef());
        before.filter(snapshot -> !snapshot.hasDownloadedContent()).ifPresent(snapshot -> {
            throw new IllegalStateException("Snapshot interfaccia privo del contenuto binario scaricato");
        });

        eServiceDescriptorGateway.shouldFailToConfigureSOAPInterface(
                eService.getRef(), descriptor.getRef(), List.copyOf(addresses), reason
        );

        var after = eServiceDescriptorGateway.readInterfaceSnapshotAfterDelay(eService.getRef(), descriptor.getRef());
        assertSameSnapshot(before, after, reason);
    }

    public EServiceDescriptor configureTemplateInstanceRESTInterface(
            EService eService,
            EServiceDescriptor descriptor,
            RestInterfaceConfiguration configuration
    ) {
        return eServiceDescriptorGateway.configureTemplateInstanceRESTInterface(eService.getRef(), descriptor.getRef(), configuration);
    }

    public EServiceDescriptor downloadInterface(EService eService, EServiceDescriptor descriptor) {
        return eServiceDescriptorGateway.downloadInterface(eService.getRef(), descriptor.getRef());
    }

    public void deleteDraftVersion(EService eService) {
        EServiceDescriptor draft = eService.getLastDraftDescriptor();
        eServiceDescriptorGateway.deleteDraftVersion(eService.getRef(), draft.getRef());
    }

    private static void assertSameSnapshot(
            java.util.Optional<it.pagopa.interop.common.eservice.domain.EServiceDescriptorInterface> before,
            java.util.Optional<it.pagopa.interop.common.eservice.domain.EServiceDescriptorInterface> after,
            EServiceTemplateSOAPInterfaceFailureReason reason
    ) {
        if (before.isEmpty() != after.isEmpty()) {
            throw new AssertionError("La presenza dell'interfaccia è cambiata dopo il rifiuto (" + reason + ")");
        }
        if (before.isEmpty()) {
            return;
        }
        var original = before.orElseThrow();
        var current = after.orElseThrow();
        if (!original.hasDownloadedContent() || !current.hasDownloadedContent()) {
            throw new IllegalStateException("Snapshot interfaccia privo del contenuto binario scaricato");
        }
        if (!Objects.equals(original.getId(), current.getId())
                || !Objects.equals(original.getChecksum(), current.getChecksum())
                || !Objects.equals(original.getName(), current.getName())
                || !Objects.equals(original.getPrettyName(), current.getPrettyName())
                || !Objects.equals(original.getContentType(), current.getContentType())
                || !Objects.equals(original.getEServiceRef(), current.getEServiceRef())
                || !Objects.equals(original.getDescriptorRef(), current.getDescriptorRef())
                || !java.util.Arrays.equals(original.getContent(), current.getContent())) {
            throw new AssertionError("L'interfaccia è cambiata dopo il rifiuto (" + reason + ")");
        }
    }

    public void attemptProducerDescriptorDetailsRead(EService eService, EServiceDescriptor descriptor) {
        eServiceDescriptorGateway.attemptProducerDescriptorDetailsRead(eService.getRef(), descriptor.getRef());
    }

    public void attemptDescriptorExport(EService eService, EServiceDescriptor descriptor) {
        eServiceDescriptorGateway.attemptDescriptorExport(eService.getRef(), descriptor.getRef());
    }

    /**
     * Tenta di creare una nuova versione per l'e-service indicato.
     * <p>
     * NOTA (ERROR_085): l'endpoint BFF {@code POST /eservices/{eServiceId}/descriptors} non accetta la descrizione
     * in input ma clona i dati dalla versione precedente; la fattibilità dello scenario ERROR_085 è dubbia poiché
     * una versione precedente con link nella descrizione non potrebbe essere stata creata/pubblicata a monte.
     */
    public void attemptDescriptorCreation(EService eService) {
        eServiceDescriptorGateway.attemptDescriptorCreation(eService.getRef());
    }

    public void attemptDraftVersionDeletion(EService eService, EServiceDescriptor descriptor) {
        eServiceDescriptorGateway.attemptDraftVersionDeletion(eService.getRef(), descriptor.getRef());
    }

    public void submitDelegatedArchivingRequest(
            EService eService, EServiceDescriptor descriptor, GracePeriodDays gracePeriodDays
    ) {
        eServiceDescriptorGateway.submitDelegatedArchivingRequest(
                eService.getRef(), descriptor.getRef(), gracePeriodDays
        );
    }

    public void attemptDelegatedArchivingRequest(
            EService eService, EServiceDescriptor descriptor, GracePeriodDays gracePeriodDays
    ) {
        eServiceDescriptorGateway.attemptDelegatedArchivingRequest(
                eService.getRef(), descriptor.getRef(), gracePeriodDays
        );
    }

    public void attemptCancelDelegatedArchivingRequest(EService eService, EServiceDescriptor descriptor) {
        eServiceDescriptorGateway.attemptCancelDelegatedArchivingRequest(eService.getRef(), descriptor.getRef());
    }

    public void attemptDescriptorConfigurationUpdate(EService eService, EServiceDescriptor descriptor) {
        eServiceDescriptorGateway.attemptDescriptorConfigurationUpdate(eService, descriptor);
    }

    public void attemptDescriptorQuotasUpdate(
            EService eService, EServiceDescriptor descriptor, int dailyCallsPerConsumer, int dailyCallsTotal) {
        eServiceDescriptorGateway.attemptDescriptorQuotasUpdate(eService, descriptor, dailyCallsPerConsumer, dailyCallsTotal);
    }

    public void attemptDescriptorPublication(EService eService, EServiceDescriptor descriptor) {
        eServiceDescriptorGateway.attemptDescriptorPublication(eService.getRef(), descriptor.getRef());
    }

    public void attemptDescriptorSuspension(EService eService, EServiceDescriptor descriptor) {
        eServiceDescriptorGateway.attemptDescriptorSuspension(eService.getRef(), descriptor.getRef());
    }

    public void attemptDescriptorActivation(EService eService, EServiceDescriptor descriptor) {
        eServiceDescriptorGateway.attemptDescriptorActivation(eService.getRef(), descriptor.getRef());
    }

    public void attemptAgreementApprovalPolicyUpdate(EService eService, EServiceDescriptor descriptor) {
        eServiceDescriptorGateway.attemptAgreementApprovalPolicyUpdate(eService.getRef(), descriptor.getRef());
    }

    public void attemptAttributesUpdate(EService eService, EServiceDescriptor descriptor) {
        eServiceDescriptorGateway.attemptAttributesUpdate(eService.getRef(), descriptor.getRef());
    }

    public void attemptTemplateInstanceSOAPInterfaceConfiguration(
            EService eService, EServiceDescriptor descriptor, List<SoapAddressConfiguration> addresses
    ) {
        eServiceDescriptorGateway.attemptTemplateInstanceSOAPInterfaceConfiguration(
                eService.getRef(), descriptor.getRef(), List.copyOf(addresses)
        );
    }

    public void attemptTemplateInstanceRESTInterfaceConfiguration(EService eService, EServiceDescriptor descriptor) {
        RestInterfaceConfiguration validConfig = new RestInterfaceConfiguration(
                List.of("https://erogatore.example/api"),
                "Erogatore",
                "support@erogatore.example",
                "https://erogatore.example",
                "https://erogatore.example/terms"
        );
        eServiceDescriptorGateway.attemptTemplateInstanceRESTInterfaceConfiguration(
                eService.getRef(), descriptor.getRef(), validConfig
        );
    }
}
