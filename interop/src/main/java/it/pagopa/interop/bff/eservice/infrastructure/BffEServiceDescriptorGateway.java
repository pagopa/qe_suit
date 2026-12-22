package it.pagopa.interop.bff.eservice.infrastructure;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.interop.bff.eservice.application.BffEServiceTemplateInstanceUpdateDescriptorCommand;
import it.pagopa.interop.bff.eservice.application.BffUpdateEServiceDescriptorCommand;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorGateway;
import it.pagopa.interop.common.eservice.application.command.UpdateEServiceDescriptorCommand;
import it.pagopa.interop.common.eservice.domain.*;
import it.pagopa.interop.common.kernel.domain.*;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static it.pagopa.interop.common.eservice.domain.EServiceDescriptorState.PUBLISHED;

@Service
@RequiredArgsConstructor
public class BffEServiceDescriptorGateway implements EServiceDescriptorGateway {
    private final BffEServiceRestClient restClient;
    private final EntityStore entityStore;
    private final BffEServiceDescriptorMapper mapper;
    private final BffEServiceDescriptorInterfaceGateway interfaceGateway;
    private final BffEServiceDescriptorArchiveGateway archiveGateway;
    private final BffEServiceDescriptorUpdateGateway updateGateway;
    private final BffEServiceRequestFactory requestFactory;

    @Override
    public EServiceDescriptor getEServiceDescriptor(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        return restClient.readDescriptor(serviceRef.id(), descriptorRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(descriptor -> {
                    Optional<EService> existing = entityStore.getById(serviceRef.id(), EService.class);
                    return mapper.toEServiceWithUpsert(descriptor, existing.orElse(null));
                })
                .updateContext()
                .map(service -> service.findDescriptor(descriptorRef.id()))
                .get();
    }

    @Override
    public EServiceDescriptor awaitDescriptorState(
            EServiceRef serviceRef,
            EServiceDescriptorRef descriptorRef,
            EServiceDescriptorState expectedState
    ) {
        return PollingUtils.pollUntil(
                () -> getEServiceDescriptor(serviceRef, descriptorRef),
                descriptor -> descriptor.getState() == expectedState
        );
    }

    @Override
    public EServiceDescriptor addDescriptor(EServiceRef serviceRef) {
        return restClient.addDescriptor(serviceRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(created -> getEServiceDescriptor(serviceRef, EServiceDescriptorRef.of(created.getId())))
                .get();
    }

    @Override
    public EServiceDescriptor publishDescriptor(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        restClient.publishDescriptor(serviceRef.id(), descriptorRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(ignored -> getEServiceDescriptor(serviceRef, descriptorRef))
                .get();
        return PollingUtils.pollUntil(
                () -> getEServiceDescriptor(serviceRef, descriptorRef),
                descriptor -> descriptor.getState() == PUBLISHED
        );
    }

    @Override
    public EServiceDescriptor publishDescriptorAwaitingApproval(
            EServiceRef serviceRef, EServiceDescriptorRef descriptorRef
    ) {
        restClient.publishDescriptor(serviceRef.id(), descriptorRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(ignored -> getEServiceDescriptor(serviceRef, descriptorRef))
                .get();
        return awaitDescriptorState(serviceRef, descriptorRef, EServiceDescriptorState.WAITING_FOR_APPROVAL);
    }

    @Override
    public EServiceDescriptor suspendDescriptor(EServiceRef eServiceRef, EServiceDescriptorRef descriptorRef) {
        EServiceDescriptorState expectedState = EServiceDescriptorTransitions.suspensionTarget(
                getEServiceDescriptor(eServiceRef, descriptorRef).getState()
        );
        restClient.suspendDescriptor(eServiceRef.id(), descriptorRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(ignored -> getEServiceDescriptor(eServiceRef, descriptorRef))
                .get();

        return PollingUtils.pollUntil(
                () -> getEServiceDescriptor(eServiceRef, descriptorRef),
                descriptor -> descriptor.getState() == expectedState
        );
    }

    @Override
    public EServiceDescriptor updateDescriptor(
            EServiceRef serviceRef,
            EServiceDescriptorRef descriptorRef,
            UpdateEServiceDescriptorCommand command
    ) {
        if (!(command instanceof BffUpdateEServiceDescriptorCommand bffCommand)) {
            throw new IllegalArgumentException("Command must be an instance of BffUpdateEServiceDescriptorCommand");
        }
        updateGateway.update(serviceRef, descriptorRef, bffCommand);
        EServiceDescriptor updated = PollingUtils.pollUntil(
                () -> getEServiceDescriptor(serviceRef, descriptorRef),
                descriptor -> descriptor.getDailyCallsPerConsumer().intValue()
                        == bffCommand.getBffPayload().getDailyCallsPerConsumer().intValue()
                        && descriptor.getDailyCallsTotal().intValue()
                        == bffCommand.getBffPayload().getDailyCallsTotal().intValue()
                        && BffEServiceDescriptorAttributeValidator.matches(
                        bffCommand.getBffPayload().getAttributes(), descriptor.getAttributes())
        );
        if (command.getApiInterface() != null) {
            return linkOpenApiInterface(serviceRef, descriptorRef, command.getApiInterface());
        }
        return updated;
    }

    @Override
    public EServiceDescriptor linkOpenApiInterface(EServiceRef eServiceRef, EServiceDescriptorRef descriptorRef, ApiInterface apiInterface) {
        return linkDocument(eServiceRef, descriptorRef, apiInterface.getPath(), DocumentKind.INTERFACE, apiInterface.getName());
    }

    @Override
    public void shouldFailToUploadInterface(
            EServiceRef eServiceRef,
            EServiceDescriptorRef descriptorRef,
            String interfaceResourcePath,
            SoapInterfaceUploadFailureReason reason
    ) {
        interfaceGateway.shouldFailToUploadInterface(eServiceRef, descriptorRef, interfaceResourcePath, reason);
    }

    @Override
    public EServiceDescriptor linkOpenApiCallbackInterface(
            EServiceRef serviceRef,
            EServiceDescriptorRef descriptorRef,
            ApiInterface apiInterface
    ) {
        return linkDocument(serviceRef, descriptorRef, apiInterface.getPath(), DocumentKind.ASYNC_EXCHANGE_CALLBACK_INTERFACE, apiInterface.getName());
    }

    private EServiceDescriptor linkDocument(
            EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, String path, DocumentKind kind, String name
    ) {
        return interfaceGateway.linkDocument(serviceRef, descriptorRef, path, kind, name);
    }

    @Override
    public EServiceDescriptor addDocument(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, String path, String name) {
        return linkDocument(serviceRef, descriptorRef, path, DocumentKind.DOCUMENT, name);
    }

    @Override
    public void archiveDescriptor(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, GracePeriodDays gracePeriodDays) {
        archiveGateway.archive(serviceRef, descriptorRef, gracePeriodDays);
    }

    @Override
    public EServiceDescriptor configureTemplateInstanceSOAPInterface(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, List<SoapAddressConfiguration> addresses) {
        return interfaceGateway.configureSOAP(serviceRef, descriptorRef, addresses);
    }

    @Override
    public void shouldFailToConfigureSOAPInterface(EServiceRef eServiceRef, EServiceDescriptorRef descriptorRef, List<SoapAddressConfiguration> addresses, EServiceTemplateSOAPInterfaceFailureReason reason) {
        interfaceGateway.shouldFailToConfigureSOAP(eServiceRef, descriptorRef, addresses, reason);
    }

    @Override
    public EServiceDescriptor configureTemplateInstanceRESTInterface(
            EServiceRef serviceRef, EServiceDescriptorRef descriptorRef,
            RestInterfaceConfiguration configuration
    ) {
        return interfaceGateway.configureREST(serviceRef, descriptorRef, configuration);
    }

    @Override
    public EServiceDescriptor downloadInterface(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        return interfaceGateway.downloadInterface(serviceRef, descriptorRef);
    }

    @Override
    public Optional<EServiceDescriptorInterface> readInterfaceSnapshot(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        return interfaceGateway.readSnapshot(serviceRef, descriptorRef);
    }

    @Override
    public Optional<EServiceDescriptorInterface> readInterfaceSnapshotAfterDelay(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        return interfaceGateway.readSnapshotAfterDelay(serviceRef, descriptorRef);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }

    @Override
    public void deleteDraftVersion(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        restClient.deleteDraftVersion(serviceRef.id(), descriptorRef.id())
                .withoutPolling().assertStatusCode(204);
        restClient.readDescriptor(serviceRef.id(), descriptorRef.id())
                .withPolling(PollingStrategy.UNTIL_ERROR).assertStatusCode(404);
    }

    @Override
    public void attemptProducerDescriptorDetailsRead(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        restClient.readDescriptor(serviceRef.id(), descriptorRef.id()).withoutPolling();
    }

    @Override
    public void attemptDescriptorExport(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        restClient.exportDescriptor(serviceRef.id(), descriptorRef.id()).withoutPolling();
    }

    @Override
    public void attemptValidDocumentUpload(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        interfaceGateway.attemptValidDocumentUpload(serviceRef, descriptorRef);
    }

    @Override
    public void attemptDocumentUpload(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, String path, String name) {
        interfaceGateway.attemptDocumentUpload(serviceRef, descriptorRef, path, name);
    }

    @Override
    public void attemptFileUpload(
            EServiceRef serviceRef,
            EServiceDescriptorRef descriptorRef,
            String path,
            DocumentKind kind,
            String name
    ) {
        interfaceGateway.attemptFileUpload(serviceRef, descriptorRef, path, kind, name);
    }

    @Override
    public void attemptDocumentRename(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, Document document, String newName) {
        interfaceGateway.attemptDocumentRename(serviceRef, descriptorRef, document.getId(), newName);
    }

    @Override
    public void attemptDocumentDeletion(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, Document document) {
        interfaceGateway.attemptDocumentDeletion(serviceRef, descriptorRef, document.getId());
    }

    @Override
    public void attemptDescriptorCreation(EServiceRef serviceRef) {
        restClient.addDescriptor(serviceRef.id()).withoutPolling();
    }

    @Override
    public void attemptDraftVersionDeletion(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        restClient.deleteDraftVersion(serviceRef.id(), descriptorRef.id()).withoutPolling();
    }

    @Override
    public void submitDelegatedArchivingRequest(
            EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, GracePeriodDays gracePeriodDays
    ) {
        restClient.submitDelegatedDescriptorArchiving(
                        serviceRef.id(), descriptorRef.id(), requestFactory.gracePeriodDaysRequest(gracePeriodDays)
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
    }

    @Override
    public void attemptDelegatedArchivingRequest(
            EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, GracePeriodDays gracePeriodDays
    ) {
        restClient.submitDelegatedDescriptorArchiving(
                serviceRef.id(), descriptorRef.id(), requestFactory.gracePeriodDaysRequest(gracePeriodDays)
        ).withoutPolling();
    }

    @Override
    public void attemptCancelDelegatedArchivingRequest(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        restClient.cancelDelegatedDescriptorArchiving(serviceRef.id(), descriptorRef.id()).withoutPolling();
    }

    @Override
    public void attemptDescriptorConfigurationUpdate(EService eService, EServiceDescriptor descriptor) {
        boolean isTemplateInstance = descriptor.getTemplateRef() != null || eService.getInstanceLabel() != null;
        if (isTemplateInstance) {
            switch (descriptor.getState()) {
                case DRAFT -> {
                    var command = (BffEServiceTemplateInstanceUpdateDescriptorCommand)
                            requestFactory.defaultUpdateDescriptorInstanceCommand(EServiceDescriptorState.DRAFT);
                    restClient.updateDraftDescriptorTemplateInstance(
                            eService.getId(), descriptor.getId(), command.getBffUpdateDraftServiceInstancePayload()
                    ).withoutPolling();
                }
                case PUBLISHED -> {
                    var command = (BffEServiceTemplateInstanceUpdateDescriptorCommand)
                            requestFactory.defaultUpdateDescriptorInstanceCommand(EServiceDescriptorState.PUBLISHED);
                    restClient.updateTemplateInstanceDescriptor(
                            eService.getId(), descriptor.getId(), command.getBffUpdatePublishedEServiceInstancePayload()
                    ).withoutPolling();
                }
                default -> throw new IllegalArgumentException(
                        "Unsupported template instance descriptor state for configuration update attempt: "
                                + descriptor.getState()
                );
            }
            return;
        }
        var command = (BffUpdateEServiceDescriptorCommand) requestFactory.defaultUpdateDescriptorCommand();
        restClient.updateDescriptor(eService.getId(), descriptor.getId(), command.getBffPayload()).withoutPolling();
    }

    @Override
    public void attemptDescriptorQuotasUpdate(
            EService eService, EServiceDescriptor descriptor, int dailyCallsPerConsumer, int dailyCallsTotal) {
        var updatedDescriptor = descriptor.toBuilder()
                .dailyCallsPerConsumer(dailyCallsPerConsumer)
                .dailyCallsTotal(dailyCallsTotal)
                .build();
        restClient.updateDescriptorQuotas(
                eService.getId(), descriptor.getId(), requestFactory.updateDescriptorQuotasRequest(updatedDescriptor)
        ).withoutPolling();
    }

    @Override
    public void attemptDescriptorPublication(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        restClient.publishDescriptor(serviceRef.id(), descriptorRef.id()).withoutPolling();
    }

    @Override
    public void attemptDescriptorSuspension(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        restClient.suspendDescriptor(serviceRef.id(), descriptorRef.id()).withoutPolling();
    }

    @Override
    public void attemptDescriptorActivation(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        restClient.activateDescriptor(serviceRef.id(), descriptorRef.id()).withoutPolling();
    }

    @Override
    public void attemptAgreementApprovalPolicyUpdate(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        restClient.updateAgreementApprovalPolicy(
                serviceRef.id(), descriptorRef.id(), requestFactory.agreementApprovalPolicyUpdateRequest()
        ).withoutPolling();
    }

    @Override
    public void attemptAttributesUpdate(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        restClient.updateDescriptorAttributes(
                serviceRef.id(), descriptorRef.id(), requestFactory.emptyDescriptorAttributesRequest()
        ).withoutPolling();
    }

    @Override
    public void attemptTemplateInstanceSOAPInterfaceConfiguration(
            EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, List<SoapAddressConfiguration> addresses
    ) {
        interfaceGateway.attemptConfigureSOAP(serviceRef, descriptorRef, addresses);
    }

    @Override
    public void attemptTemplateInstanceRESTInterfaceConfiguration(
            EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, RestInterfaceConfiguration configuration
    ) {
        interfaceGateway.attemptConfigureREST(serviceRef, descriptorRef, configuration);
    }
}
