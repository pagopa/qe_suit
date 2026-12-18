package it.pagopa.interop.common.journey.infrastructure;

import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorLifecycleUseCase;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.application.EServiceRequestFactory;
import it.pagopa.interop.common.eservice.application.EServiceRiskAnalysisUseCase;
import it.pagopa.interop.common.eservice.application.EServiceUseCase;
import it.pagopa.interop.common.eservice.application.command.EServiceUpdateCommand;
import it.pagopa.interop.common.kernel.domain.EServiceRiskAnalysis;
import it.pagopa.interop.common.eservice.application.command.EServiceCreationCommand;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptor;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.EServiceUpdateFailureReason;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.eservice.domain.SoapInterfaceUploadFailureReason;
import it.pagopa.interop.common.journey.application.EServiceJourney;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.agreement.domain.AgreementApprovalPolicy;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.EServiceRiskAnalysis;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;
import java.util.function.Predicate;

@Component
@RequiredArgsConstructor
public class EServiceJourneyImpl implements EServiceJourney<EServiceJourneyImpl> {

    private final EServiceUseCase eServiceUseCase;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private final EServiceDescriptorLifecycleUseCase lifecycle;
    private final EntityStore entityStore;
    private final EServiceRiskAnalysisUseCase eServiceRiskAnalysisUseCase;
    private final AuthSession authSession;
    private final EServiceRequestFactory requestFactory;

    @Override
    public EServiceJourneyImpl createPublishedEServiceWithManualAgreementApproval(Tenant producer) {
        authSession.set(User.getTenantAdmin(producer), producer);
        EService service = eServiceUseCase.createEService(requestFactory.defaultCreationEServiceCommand());
        var command = requestFactory.defaultUpdateDescriptorCommand()
                .agreementApprovalPolicy(AgreementApprovalPolicy.MANUAL);
        lifecycle.bringToState(service, service.getLastDraftDescriptor(),
                EServiceDescriptorState.PUBLISHED, command);
        return this;
    }

    @Override
    public EServiceJourneyImpl createEService(EServiceCreationCommand command, EServiceDescriptorState targetState) {
        rejectUnattendedApprovalSetup(targetState);
        lifecycle.validateCanReachState(EServiceDescriptorState.DRAFT, targetState);
        EService eService = eServiceUseCase.createEService(command);
        return bringDescriptorToState(eService, targetState);
    }

    @Override
    public EServiceJourneyImpl createEService(Consumer<EServiceCreationCommand> commandConfig, EServiceDescriptorState targetState) {
        var defaultCommand = requestFactory.defaultCreationEServiceCommand();
        commandConfig.accept(defaultCommand);
        return createEService(defaultCommand, targetState);
    }

    @Override
    public EServiceJourneyImpl updateEServiceMetadata(Consumer<EServiceUpdateCommand> commandConfig) {
        EServiceUpdateCommand command = requestFactory.defaultUpdateEServiceCommand();
        commandConfig.accept(command);
        return updateEServiceMetadata(command);
    }

    @Override
    public EServiceJourneyImpl updateEServiceMetadata(EServiceUpdateCommand command) {
        String alias = command.getAlias();
        EService eService = alias != null
                ? entityStore.getByAliasOrThrow(alias, EService.class)
                : entityStore.getLastOrThrow(EService.class);
        eServiceUseCase.updateEServiceMetadata(eService, command);
        return this;
    }

    @Override
    public EServiceJourneyImpl tryUpdateEServiceMetadata(EServiceUpdateCommand command) {
        String alias = command.getAlias();
        EService eService = alias != null
                ? entityStore.getByAliasOrThrow(alias, EService.class)
                : entityStore.getLastOrThrow(EService.class);
        eServiceUseCase.tryUpdateEServiceMetadata(eService, command);
        return this;
    }

    @Override
    public EServiceJourneyImpl tryUpdateEServiceMetadata(Consumer<EServiceUpdateCommand> command) {
        EServiceUpdateCommand defaultCommand = requestFactory.defaultUpdateEServiceCommand();
        command.accept(defaultCommand);
        return tryUpdateEServiceMetadata(defaultCommand);
    }

    @Override
    public EServiceJourneyImpl shouldFailToUpdateEServiceMetadata(EServiceUpdateFailureReason reason) {
        eServiceUseCase.shouldFailToUpdateEServiceMetadata(reason);
        return this;
    }

    @Override
    public EServiceJourneyImpl addRiskAnalysis() {
        return addRiskAnalysis(null, null);
    }

    @Override
    public EServiceJourneyImpl addRiskAnalysis(String name, String alias) {
        EService eService = entityStore.getLastOrThrow(EService.class);
        EServiceRiskAnalysis riskAnalysis =
                eServiceRiskAnalysisUseCase.addLatestRiskAnalysis(authSession.getTenant(), eService, true, name);
        if (alias != null && !alias.isBlank()) {
            // L'upsert della entity a meno dell'alias, come da linee guida architetturali,
            // è riservato al gateway; qui si gestisce solo il caso in cui ci sia un alias.
            entityStore.upsert(alias, riskAnalysis);
        }
        return this;
    }

    @Override
    public EServiceJourneyImpl archiveEService(GracePeriodDays gracePeriodDays) {
        EService eService = entityStore.getLastOrThrow(EService.class);
        eServiceUseCase.archiveEService(eService, gracePeriodDays);
        return this;
    }

    @Override
    public EServiceJourneyImpl requestEServiceArchiving(GracePeriodDays gracePeriodDays) {
        return requestEServiceArchiving(entityStore.getLastOrThrow(EService.class), gracePeriodDays);
    }

    @Override
    public EServiceJourneyImpl requestEServiceArchiving(EService eService, GracePeriodDays gracePeriodDays) {
        eServiceUseCase.requestEServiceArchiving(eService, gracePeriodDays);
        return this;
    }

    @Override
    public EServiceJourneyImpl cloneEService() {
        EService eService = entityStore.getLastOrThrow(EService.class);
        eServiceUseCase.cloneEService(eService);
        return this;
    }

    @Override
    public EServiceJourneyImpl waitUntilEService(Predicate<EService> predicate) {
        EService eService = entityStore.getLastOrThrow(EService.class);
        PollingUtils.pollUntil(() -> {
            eService.getDescriptors().forEach(descriptor -> eServiceDescriptorUseCase.getDescriptor(eService, descriptor));
            return eServiceUseCase.getEService(eService);
        }, predicate);
        return this;
    }

    @Override
    public EServiceJourneyImpl waitUntilEService(String alias, Predicate<EService> predicate) {
        EService eService = entityStore.getByAliasOrThrow(alias, EService.class);
        PollingUtils.pollUntil(() -> {
            eService.getDescriptors().forEach(descriptor -> eServiceDescriptorUseCase.getDescriptor(eService, descriptor));
            return eServiceUseCase.getEService(eService);
        }, predicate);
        return this;
    }

    @Override
    public EServiceJourneyImpl shouldFailToImportSOAPEService(
            String eserviceName,
            String wsdlResourcePath,
            SoapInterfaceUploadFailureReason reason
    ) {
        eServiceUseCase.shouldFailToImportSOAPEService(eserviceName, wsdlResourcePath, reason);
        return this;
    }

    @Override
    public EServiceJourneyImpl assertEServiceNotPresentInProducerCatalog(String eserviceName) {
        eServiceUseCase.assertEServiceNotPresentInProducerCatalog(eserviceName);
        return this;
    }

    private EServiceJourneyImpl bringDescriptorToState(EService eService, EServiceDescriptorState targetState) {
        EServiceDescriptor updated = lifecycle.bringToState(
                eService, eService.getLastDraftDescriptor(), targetState
        );
        eService.upsertDescriptor(updated);
        entityStore.upsert(eService);
        return this;
    }

    private static void rejectUnattendedApprovalSetup(EServiceDescriptorState targetState) {
        if (targetState == EServiceDescriptorState.WAITING_FOR_APPROVAL) {
            throw new UnsupportedOperationException(
                    "WAITING_FOR_APPROVAL requires an active producer delegation and the delegate actor"
            );
        }
    }
}