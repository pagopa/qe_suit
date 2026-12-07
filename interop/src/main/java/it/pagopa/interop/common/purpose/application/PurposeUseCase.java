package it.pagopa.interop.common.purpose.application;

import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.kernel.domain.DelegationRef;
import it.pagopa.interop.common.kernel.domain.EServiceRiskAnalysis;
import it.pagopa.interop.common.purpose.domain.Purpose;
import it.pagopa.interop.common.purpose.domain.PurposeVersion;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplate;
import it.pagopa.interop.common.risk_analysis.domain.RiskAnalysisReviewMode;
import it.pagopa.interop.common.risk_analysis.domain.RiskAnalysisForm;

import it.pagopa.utils.async.PollingUtils;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class PurposeUseCase {
    private final PurposeGateway purposeGateway;
    private final PurposeCommandFactory purposeCommandFactory;
    private final EntityStore entityStore;

    public void shouldFailLinkToReceiveEService() {
        purposeGateway.shouldFailLinkToReceiveEService();
    }

    public Purpose getPurpose(Purpose purpose) {
        return purposeGateway.getPurpose(purpose.getRef());
    }

    public Purpose updatePurposeMetadata(
            Purpose purpose, String name, String description,
            Boolean isFreeOfCharge, String freeOfChargeReason, Integer dailyCalls) {
        purposeGateway.updatePurposeMetadata(
                purpose.getRef(), name, description, isFreeOfCharge, freeOfChargeReason, dailyCalls);

        return pollForUpdatedMetadata(purpose, name, description, isFreeOfCharge, freeOfChargeReason, dailyCalls);
    }

    public Purpose updateReversePurposeMetadata(
            Purpose purpose, String name, String description,
            Boolean isFreeOfCharge, String freeOfChargeReason, Integer dailyCalls) {
        purposeGateway.updateReversePurposeMetadata(
                purpose.getRef(), name, description, isFreeOfCharge, freeOfChargeReason, dailyCalls);

        return pollForUpdatedMetadata(purpose, name, description, isFreeOfCharge, freeOfChargeReason, dailyCalls);
    }

    public void tryToUpdatePurposeMetadata(
            Purpose purpose, String name, String description,
            Boolean isFreeOfCharge, String freeOfChargeReason, Integer dailyCalls) {
        purposeGateway.tryToUpdatePurposeMetadata(
                purpose.getRef(), name, description, isFreeOfCharge, freeOfChargeReason, dailyCalls);
    }

    public void tryToUpdateReversePurposeMetadata(
            Purpose purpose, String name, String description,
            Boolean isFreeOfCharge, String freeOfChargeReason, Integer dailyCalls) {
        purposeGateway.tryToUpdateReversePurposeMetadata(
                purpose.getRef(), name, description, isFreeOfCharge, freeOfChargeReason, dailyCalls);
    }

    public void shouldFailToUpdatePurposeMetadataAsMalformed() {
        purposeGateway.shouldFailToUpdatePurposeMetadataAsMalformed();
    }

    public void shouldFailToUpdatePurposeMetadataAsForbidden() {
        purposeGateway.shouldFailToUpdatePurposeMetadataAsForbidden();
    }

    public void shouldFailToUpdatePurposeMetadataAsConflict() {
        purposeGateway.shouldFailToUpdatePurposeMetadataAsConflict();
    }

    private Purpose pollForUpdatedMetadata(
            Purpose purpose, String name, String description,
            Boolean isFreeOfCharge, String freeOfChargeReason, Integer dailyCalls) {
        return PollingUtils.pollUntil(
                () -> getPurpose(purpose),
                refreshed -> Objects.equals(name, refreshed.getTitle())
                        && Objects.equals(description, refreshed.getDescription())
                        && (isFreeOfCharge == null
                        || Objects.equals(isFreeOfCharge, refreshed.getIsFreeOfCharge()))
                        && (freeOfChargeReason == null
                        || Objects.equals(freeOfChargeReason, refreshed.getFreeOfChargeReason()))
                        && (dailyCalls == null
                        || refreshed.getLastDraftVersion() != null
                        && Objects.equals(dailyCalls, refreshed.getLastDraftVersion().getDailyCalls())),
                "Purpose " + purpose.getId() + " metadata did not reach the requested values"
        );
    }

    public Purpose updatePurposeDailyCallsEstimateBeyondConsumerThreshold(Purpose purpose, int dailyCallsDelta) {
        PurposeVersion activeVersion = purpose.getLastActiveVersion();
        EService linkedEService = entityStore.getByIdOrThrow(purpose.getEserviceId(), EService.class);
        if (activeVersion == null) {
            throw new IllegalStateException("No active version found for purpose " + purpose.getId());
        }
        if (purpose.getLastWaitingForApprovalVersion() != null) {
            throw new IllegalStateException("Purpose already has a version waiting for approval: " + purpose.getId());
        }
        Integer threshold = linkedEService.getActiveDescriptor().getDailyCallsPerConsumer();
        return purposeGateway.updatePurposeDailyCalls(purpose.getRef(), threshold + dailyCallsDelta);
    }

    public Purpose updatePurposeDailyCalls(Purpose purpose, int dailyCalls) {
        return purposeGateway.updatePurposeDailyCalls(purpose.getRef(), dailyCalls);
    }

    public Purpose createPurpose(EService eService, Consumer<PurposeCreateCommand> commandConfig) {
        PurposeCreateCommand defaultCommand = purposeCommandFactory.validFullPopulatedCreateCommand(eService.getRef());
        commandConfig.accept(defaultCommand);

        return purposeGateway.createPurpose(defaultCommand);
    }

    public Purpose createPurpose(EService eService) {
        PurposeCreateCommand command = purposeCommandFactory.validFullPopulatedCreateCommand(eService.getRef());
        return purposeGateway.createPurpose(command);
    }

    public Purpose createReversePurpose(EService eService, EServiceRiskAnalysis riskAnalysis) {
        return purposeGateway.createReversePurpose(eService.getRef(), riskAnalysis.getRef());
    }

    public Purpose createPurposeFromTemplate(PurposeTemplate purposeTemplate, EService eService, Consumer<PurposeCreateCommand> commandConfig) {
        PurposeCreateCommand defaultCommand = purposeCommandFactory.validFullPopulatedCreateCommand(eService.getRef());
        commandConfig.accept(defaultCommand);

        return purposeGateway.createPurposeFromTemplate(purposeTemplate.getRef(), defaultCommand);
    }

    public Purpose createPurposeFromTemplate(PurposeTemplate purposeTemplate, EService eService) {
        return purposeGateway.createPurposeFromTemplate(purposeTemplate.getRef(), eService.getRef());
    }

    public Purpose activatePurpose(Purpose purpose, PurposeVersion purposeVersion, @Nullable DelegationRef delegationRef) {
        return purposeGateway.activatePurpose(purpose.getRef(), purposeVersion.getRef(), delegationRef);
    }

    public Purpose activateOrAwaitApproval(Purpose purpose, PurposeVersion version) {
        return purposeGateway.activateOrAwaitApproval(purpose.getRef(), version.getRef());
    }

    public Purpose rejectPurpose(Purpose purpose, PurposeVersion purposeVersion, String rejectionReason) {
        return purposeGateway.rejectPurpose(purpose.getRef(), purposeVersion.getRef(), rejectionReason);
    }

    public Purpose askForApprovalPurpose(Purpose purpose, PurposeVersion purposeVersion, @Nullable DelegationRef delegationRef) {
        return purposeGateway.askForApprovalPurpose(purpose.getRef(), purposeVersion.getRef(), delegationRef);
    }

    public Purpose suspendPurpose(Purpose purpose, PurposeVersion purposeVersion, @Nullable DelegationRef delegationRef) {
        return purposeGateway.suspendPurpose(purpose.getRef(), purposeVersion.getRef(), delegationRef);
    }

    public Purpose archivePurpose(Purpose purpose, PurposeVersion purposeVersion) {
        return purposeGateway.archivePurpose(purpose.getRef(), purposeVersion.getRef());
    }

    public void assignRiskAnalysisReviewers(
            Purpose purpose,
            RiskAnalysisReviewMode reviewMode,
            List<UUID> reviewerIds
    ) {
        purposeGateway.assignRiskAnalysisReviewers(purpose.getRef(), reviewMode, reviewerIds);
    }

    public void submitRiskAnalysis(Purpose purpose) {
        purposeGateway.submitRiskAnalysis(purpose.getRef());
    }

    public void submitRiskAnalysis(Purpose purpose, RiskAnalysisForm form) {
        purposeGateway.submitRiskAnalysis(purpose.getRef(), form);
    }

    public void signRiskAnalysis(Purpose purpose, int metadataVersionToSign) {
        purposeGateway.signRiskAnalysis(purpose.getRef(), metadataVersionToSign);
    }

    public void signRiskAnalysis(Purpose purpose) {
        purposeGateway.signRiskAnalysis(purpose.getRef());
    }

    public void rejectRiskAnalysis(Purpose purpose, String rejectionReason) {
        purposeGateway.rejectRiskAnalysis(purpose.getRef(), rejectionReason);
    }

    public RiskAnalysisForm getRiskAnalysisForm(Purpose purpose) {
        return purposeGateway.getRiskAnalysisForm(purpose.getRef());
    }

    public void saveRiskAnalysisForm(Purpose purpose, RiskAnalysisForm form) {
        purposeGateway.saveRiskAnalysisForm(purpose.getRef(), form);
    }

    // Proposta di refactor: https://pagopa.atlassian.net/browse/QA-19158
    public Purpose tryCreatePurpose(EService eService) {
        PurposeCreateCommand command = purposeCommandFactory.validFullPopulatedCreateCommand(eService.getRef());
        return purposeGateway.tryCreatePurpose(command);
    }

    // Proposta di refactor: https://pagopa.atlassian.net/browse/QA-19158
    public Purpose tryCreatePurposeFromTemplate(PurposeTemplate purposeTemplate, EService eService) {
        return purposeGateway.tryCreatePurposeFromTemplate(purposeTemplate.getRef(), eService.getRef());
    }
}
