package it.pagopa.interop.bff.purpose.infrastructure;

import it.pagopa.application.context.LastApiResponseStore;
import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.application.context.LastApiResponseStore;
import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.infrastructure.template.action.PollingAction;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.interop.bff.purpose.application.BffAssignRiskAnalysisReviewerCommand;
import it.pagopa.interop.bff.purpose.application.BffPurposeCloneCommand;
import it.pagopa.interop.bff.purpose.application.BffPurposeCreateCommand;
import it.pagopa.interop.bff.purpose.application.BffRejectRiskAnalysisCommand;
import it.pagopa.interop.bff.purpose.application.BffSignRiskAnalysisCommand;
import it.pagopa.interop.bff.purpose.application.BffSubmitRiskAnalysisCommand;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.DelegationRef;
import it.pagopa.interop.common.kernel.domain.EServiceRef;
import it.pagopa.interop.common.kernel.domain.EServiceRiskAnalysisRef;
import it.pagopa.interop.common.kernel.domain.PurposeRef;
import it.pagopa.interop.common.kernel.domain.PurposeTemplateRef;
import it.pagopa.interop.common.kernel.domain.PurposeVersionRef;
import it.pagopa.interop.common.purpose.application.AssignRiskAnalysisReviewerCommand;
import it.pagopa.interop.common.purpose.application.PurposeCloneCommand;
import it.pagopa.interop.common.purpose.application.PurposeCreateCommand;
import it.pagopa.interop.common.purpose.application.PurposeGateway;
import it.pagopa.interop.common.purpose.application.RejectRiskAnalysisCommand;
import it.pagopa.interop.common.purpose.application.SignRiskAnalysisCommand;
import it.pagopa.interop.common.purpose.application.SubmitRiskAnalysisCommand;
import it.pagopa.interop.common.purpose.domain.Purpose;
import it.pagopa.interop.generated.openapi.clients.bff.model.CreatedResource;
import it.pagopa.interop.common.purpose.domain.PurposeVersionState;
import it.pagopa.interop.generated.openapi.clients.bff.model.PatchPurposeUpdateContent;
import it.pagopa.interop.generated.openapi.clients.bff.model.PatchReversePurposeUpdateContent;
import it.pagopa.interop.common.purpose.domain.PurposeCreationFailureReason;
import it.pagopa.interop.common.purpose.domain.RiskAnalysisSigningState;
import it.pagopa.interop.generated.openapi.clients.bff.model.PurposeSeed;
import it.pagopa.interop.generated.openapi.clients.bff.model.PurposeVersionSeed;
import it.pagopa.interop.generated.openapi.clients.bff.model.RejectPurposeVersionPayload;
import it.pagopa.utils.async.PollingUtils;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import static org.assertj.core.api.Assertions.assertThat;

@Service
@RequiredArgsConstructor
public class BffPurposeGateway implements PurposeGateway {
    private static final String METADATA_VERSION_HEADER = "x-metadata-version";

    private final BffPurposeRestClient restClient;
    private final BffPurposeMapper mapper;
    private final BffPurposeCommandFactory commandFactory;
    private final LastApiResponseStore lastApiResponseStore;

    @Override
    public void shouldFailLinkToReceiveEService() {
        ApiResponse lastResponse = lastApiResponseStore.getLastResponse();
        Assertions.assertThat(lastResponse)
                .as("Risposta al tentativo di creare una finalità con e-service in ricezione")
                .isNotNull();
        Assertions.assertThat(lastResponse.getStatusCode())
                .as("La creazione della finalità con e-service in ricezione deve essere rifiutata con HTTP 409")
                .isEqualTo(400);
    }

    @Override
    public void shouldFailToUpdatePurposeMetadataAsMalformed() {
        assertThat(lastApiResponseStore.getLastResponse())
                .as("Risposta al tentativo di modifica dei metadati della finalita")
                .isNotNull()
                .extracting(ApiResponse::getStatusCode)
                .as("Modifica dei metadati della finalita malformata")
                .isEqualTo(400);
    }

    @Override
    public void shouldFailToUpdatePurposeMetadataAsForbidden() {
        assertThat(lastApiResponseStore.getLastResponse())
                .as("Risposta al tentativo di modifica dei metadati della finalita")
                .isNotNull()
                .extracting(ApiResponse::getStatusCode)
                .as("Modifica dei metadati della finalita vietata")
                .isEqualTo(403);
    }

    @Override
    public void shouldFailToUpdatePurposeMetadataAsConflict() {
        assertThat(lastApiResponseStore.getLastResponse())
                .as("Risposta al tentativo di modifica dei metadati della finalita")
                .isNotNull()
                .extracting(ApiResponse::getStatusCode)
                .as("Modifica dei metadati della finalita in conflitto")
                .isEqualTo(409);
    }

    @Override
    public Purpose getPurpose(PurposeRef purposeRef) {
        var action = restClient.getPurpose(purposeRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS);

        // Si accetta un cast esplicito perché, in ambito BFF, la risposta è sempre un ApiResponse
        String metadataVersionHeader = action.getRaw() instanceof ApiResponse apiResponse
                ? apiResponse.getHeader(METADATA_VERSION_HEADER)
                : null;
        Integer metadataVersion = metadataVersionHeader != null && !metadataVersionHeader.isBlank()
                ? Integer.valueOf(metadataVersionHeader.trim())
                : null;
        return action.map(bffPurpose -> {
                    Purpose mapped = mapper.toPurpose(bffPurpose);
                    return metadataVersion != null
                            ? mapped.toBuilder().metadataVersion(metadataVersion).build()
                            : mapped;
                })
                .updateContext()
                .get();
    }

    @Override
    public Purpose updatePurposeMetadata(
            PurposeRef purposeRef, String name, String description,
            @Nullable Boolean isFreeOfCharge, @Nullable String freeOfChargeReason, @Nullable Integer dailyCalls) {
        PatchPurposeUpdateContent payload = new PatchPurposeUpdateContent()
                .title(name)
                .description(description)
                .isFreeOfCharge(isFreeOfCharge)
                .freeOfChargeReason(freeOfChargeReason)
                .dailyCalls(dailyCalls);

        return restClient.patchUpdatePurpose(purposeRef.id(), payload)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(ignored -> getPurpose(purposeRef))
                .updateContext()
                .get();
    }

    @Override
    public Purpose updateReversePurposeMetadata(
            PurposeRef purposeRef, String name, String description,
            @Nullable Boolean isFreeOfCharge, @Nullable String freeOfChargeReason, @Nullable Integer dailyCalls) {
        PatchReversePurposeUpdateContent payload = new PatchReversePurposeUpdateContent()
                .title(name)
                .description(description)
                .isFreeOfCharge(isFreeOfCharge)
                .freeOfChargeReason(freeOfChargeReason)
                .dailyCalls(dailyCalls);

        return restClient.patchUpdateReversePurpose(purposeRef.id(), payload)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(ignored -> getPurpose(purposeRef))
                .updateContext()
                .get();
    }

    @Override
    public void tryToUpdatePurposeMetadata(
            PurposeRef purposeRef, String name, String description,
            @Nullable Boolean isFreeOfCharge, @Nullable String freeOfChargeReason, @Nullable Integer dailyCalls) {
        PatchPurposeUpdateContent payload = new PatchPurposeUpdateContent()
                .title(name)
                .description(description)
                .isFreeOfCharge(isFreeOfCharge)
                .freeOfChargeReason(freeOfChargeReason)
                .dailyCalls(dailyCalls);
        restClient.patchUpdatePurpose(purposeRef.id(), payload).withoutPolling();
    }

    @Override
    public void tryToUpdateReversePurposeMetadata(
            PurposeRef purposeRef, String name, String description,
            @Nullable Boolean isFreeOfCharge, @Nullable String freeOfChargeReason, @Nullable Integer dailyCalls) {
        PatchReversePurposeUpdateContent payload = new PatchReversePurposeUpdateContent()
                .title(name)
                .description(description)
                .isFreeOfCharge(isFreeOfCharge)
                .freeOfChargeReason(freeOfChargeReason)
                .dailyCalls(dailyCalls);
        restClient.patchUpdateReversePurpose(purposeRef.id(), payload).withoutPolling();
    }

    @Override
    public Purpose updatePurposeDailyCalls(PurposeRef purposeRef, int dailyCalls) {
        var response = restClient.createPurposeVersion(purposeRef.id(), new PurposeVersionSeed().dailyCalls(dailyCalls))
                .withPolling(PollingStrategy.UNTIL_SUCCESS);
        var createdVersion = response.get();
        return PollingUtils.pollUntil(
                () -> getPurpose(purposeRef),
                purpose -> purpose.findVersionById(createdVersion.getVersionId())
                        .map(version -> Integer.valueOf(dailyCalls).equals(version.getDailyCalls()))
                        .orElse(false)
        );
    }

    @Override
    public Purpose createPurpose(PurposeCreateCommand createCommand) {
        if (!(createCommand instanceof BffPurposeCreateCommand bffCommand)) {
            throw new IllegalArgumentException(
                    "Command must be an instance of " + BffPurposeCreateCommand.class.getSimpleName()
            );
        }

        PurposeSeed bffCreationPayload = bffCommand.getBffCreationPayload();
        return restClient.createPurpose(bffCreationPayload)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(createdResource -> getPurpose(PurposeRef.of(createdResource.getId())))
                .updateContext()
                .get();
    }

    @Override
    public void shouldFailToCreatePurpose(PurposeCreateCommand createCommand, PurposeCreationFailureReason reason) {
        if (!(createCommand instanceof BffPurposeCreateCommand bffCommand)) {
            throw new IllegalArgumentException(
                    "Command must be an instance of " + BffPurposeCreateCommand.class.getSimpleName()
            );
        }

        int expectedStatus = switch (reason) {
            case DUPLICATE_TITLE -> 409;
        };
        restClient.createPurpose(bffCommand.getBffCreationPayload())
                .withoutPolling()
                .assertStatusCode(expectedStatus);
    }

    @Override
    public Purpose createReversePurpose(EServiceRef eServiceRef, EServiceRiskAnalysisRef riskAnalysisRef) {
        return restClient.createReversePurpose(commandFactory.reverseCreationRequest(eServiceRef, riskAnalysisRef))
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(createdResource -> getPurpose(PurposeRef.of(createdResource.getId())))
                .updateContext()
                .get();
    }

    @Override
    public Purpose createPurposeFromTemplate(PurposeTemplateRef purposeTemplateRef, EServiceRef eServiceRef) {
        return restClient.createPurposeFromTemplate(
                        purposeTemplateRef.id(),
                        commandFactory.creationFromTemplateRequest(eServiceRef, purposeTemplateRef)
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(createdResource -> getPurpose(PurposeRef.of(createdResource.getId())))
                .updateContext()
                .get();
    }

    @Override
    public Purpose createPurposeFromTemplate(PurposeTemplateRef purposeTemplateRef, PurposeCreateCommand createCommand) {
        return restClient.createPurposeFromTemplate(
                        purposeTemplateRef.id(),
                        commandFactory.creationFromTemplateRequest(createCommand, purposeTemplateRef)
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(createdResource -> getPurpose(PurposeRef.of(createdResource.getId())))
                .updateContext()
                .get();
    }

    @Override
    public Purpose clonePurpose(PurposeRef purposeRef, PurposeCloneCommand cloneCommand) {
        if (!(cloneCommand instanceof BffPurposeCloneCommand bffCommand)) {
            throw new IllegalArgumentException(
                    "Command must be an instance of " + BffPurposeCloneCommand.class.getSimpleName()
            );
        }

        return restClient.clonePurpose(
                        purposeRef.id(),
                        bffCommand.getBffClonePayload()
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(clonedResource -> getPurpose(PurposeRef.of(clonedResource.getPurposeId())))
                .updateContext()
                .get();
    }

    @Override
    public Purpose assignRiskAnalysisReviewer(
            PurposeRef purposeRef,
            AssignRiskAnalysisReviewerCommand assignCommand
    ) {
        if (!(assignCommand instanceof BffAssignRiskAnalysisReviewerCommand bffCommand)) {
            throw new IllegalArgumentException(
                    "Command must be an instance of " + BffAssignRiskAnalysisReviewerCommand.class.getSimpleName()
            );
        }

        restClient.assignRiskAnalysisReviewer(
                        purposeRef.id(),
                        bffCommand.getBffAssignmentPayload()
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS);

        /* NOTA 20/11/2026: se il workflow di revisione è ADMIN_WRITES_REVIEWER_SIGNS,
         * allora lo stato atteso è DRAFT; se invece è REVIEWER_WRITEST_REVIEWER_SIGNS,
         * allora lo stato atteso è ASSIGNED.
         * I test pn-b2b-client [AWRS_ASSEGNAZIONE_16_1_ADMIN] e [RWRS_ASSEGNAZIONE_11_1_RUOLO]
         * chiariscono queste regole. */
        return PollingUtils.pollUntil(
                () -> getPurpose(purposeRef),
                purpose -> (purpose.getRiskAnalysisSigningState() == RiskAnalysisSigningState.ASSIGNED
                        || purpose.getRiskAnalysisSigningState() == RiskAnalysisSigningState.DRAFT)
                        && purpose.getRiskAnalysisReviewMode() == bffCommand.getReviewMode()
        );
    }

    @Override
    public Purpose submitRiskAnalysis(PurposeRef purposeRef, SubmitRiskAnalysisCommand submitCommand) {
        if (!(submitCommand instanceof BffSubmitRiskAnalysisCommand bffCommand)) {
            throw new IllegalArgumentException(
                    "Command must be an instance of " + BffSubmitRiskAnalysisCommand.class.getSimpleName()
            );
        }

        restClient.submitRiskAnalysis(
                        purposeRef.id(),
                        bffCommand.getBffSubmissionPayload()
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS);

        return PollingUtils.pollUntil(
                () -> getPurpose(purposeRef),
                purpose -> purpose.getRiskAnalysisSigningState() == RiskAnalysisSigningState.SUBMITTED
        );
    }

    @Override
    public Purpose signRiskAnalysis(PurposeRef purposeRef, SignRiskAnalysisCommand signCommand) {
        if (!(signCommand instanceof BffSignRiskAnalysisCommand bffCommand)) {
            throw new IllegalArgumentException(
                    "Command must be an instance of " + BffSignRiskAnalysisCommand.class.getSimpleName()
            );
        }

        restClient.signRiskAnalysis(
                        purposeRef.id(),
                        bffCommand.getBffSignPayload()
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS);

        return PollingUtils.pollUntil(
                () -> getPurpose(purposeRef),
                purpose -> purpose.getRiskAnalysisSigningState() == RiskAnalysisSigningState.SIGNED
        );
    }

    @Override
    public Purpose rejectRiskAnalysis(PurposeRef purposeRef, RejectRiskAnalysisCommand rejectCommand) {
        if (!(rejectCommand instanceof BffRejectRiskAnalysisCommand bffCommand)) {
            throw new IllegalArgumentException(
                    "Command must be an instance of " + BffRejectRiskAnalysisCommand.class.getSimpleName()
            );
        }

        restClient.rejectRiskAnalysis(
                        purposeRef.id(),
                        bffCommand.getBffRejectionPayload()
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS);

        return PollingUtils.pollUntil(
                () -> getPurpose(purposeRef),
                purpose -> purpose.getRiskAnalysisSigningState() == RiskAnalysisSigningState.REJECTED
        );
    }

    @Override
    public Purpose activatePurpose(PurposeRef purposeRef, PurposeVersionRef purposeVersionRef, @Nullable DelegationRef delegationRef) {
        it.pagopa.interop.generated.openapi.clients.bff.model.DelegationRef delegation = getDelegation(delegationRef);

        restClient.activatePurposeVersion(purposeRef.id(), purposeVersionRef.id(), delegation)
                .withPolling(PollingStrategy.UNTIL_SUCCESS);

        return PollingUtils.pollUntil(
                () -> getPurpose(purposeRef),
                purpose -> purpose.getLastActiveVersion() != null && purpose.getLastActiveVersion().getRef().equals(purposeVersionRef)
        );
    }

    @Override
    public Purpose rejectPurpose(PurposeRef purposeRef, PurposeVersionRef purposeVersionRef, String rejectionReason) {
        restClient.rejectPurposeVersion(
                purposeRef.id(), purposeVersionRef.id(), new RejectPurposeVersionPayload().rejectionReason(rejectionReason)
                ).withPolling(PollingStrategy.UNTIL_SUCCESS);

        return PollingUtils.pollUntil(
                () -> getPurpose(purposeRef),
                purpose -> purpose.findVersionById(purposeVersionRef.id())
                        .map(version -> version.getPurposeVersionState() == PurposeVersionState.REJECTED)
                        .orElse(false)
        );
    }

    @Override
    public Purpose askForApprovalPurpose(PurposeRef purposeRef, PurposeVersionRef purposeVersionRef, @Nullable DelegationRef delegationRef) {
        it.pagopa.interop.generated.openapi.clients.bff.model.DelegationRef delegation = getDelegation(delegationRef);

        restClient.activatePurposeVersion(purposeRef.id(), purposeVersionRef.id(), delegation)
                .withPolling(PollingStrategy.UNTIL_SUCCESS);

        return PollingUtils.pollUntil(
                () -> getPurpose(purposeRef),
                purpose -> purpose.getLastWaitingForApprovalVersion() != null && purpose.getLastWaitingForApprovalVersion().getRef().equals(purposeVersionRef)
        );
    }

    @Override
    public Purpose suspendPurpose(PurposeRef purposeRef, PurposeVersionRef purposeVersionRef, @Nullable DelegationRef delegationRef) {
        it.pagopa.interop.generated.openapi.clients.bff.model.DelegationRef delegation = getDelegation(delegationRef);

        restClient.suspendPurposeVersion(purposeRef.id(), purposeVersionRef.id(), delegation)
                .withPolling(PollingStrategy.UNTIL_SUCCESS);

        return PollingUtils.pollUntil(
                () -> getPurpose(purposeRef),
                purpose -> purpose.findVersionById(purposeVersionRef.id())
                                .orElseThrow(() -> new IllegalStateException("Purpose version not found"))
                                .getRef().equals(purposeVersionRef)
        );
    }

    @Override
    public Purpose archivePurpose(PurposeRef purposeRef, PurposeVersionRef purposeVersionRef) {
        restClient.archivePurposeVersion(purposeRef.id(), purposeVersionRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS);

        return PollingUtils.pollUntil(
                () -> getPurpose(purposeRef),
                purpose -> purpose.findVersionById(purposeVersionRef.id())
                        .map(version -> version.getPurposeVersionState() == PurposeVersionState.ARCHIVED)
                        .orElse(false)
        );
    }

    @Override
    public boolean supports(@NonNull Channel delimiter) {
        return delimiter == Channel.BFF;
    }

    @Override
    public Purpose tryCreatePurpose(PurposeCreateCommand createCommand) {
        if (!(createCommand instanceof BffPurposeCreateCommand bffCommand))
            throw new IllegalArgumentException("Command must be an instance of BffPurposeCreateCommand");

        PurposeSeed bffCreationPayload = bffCommand.getBffCreationPayload();
        var response = restClient.createPurpose(bffCreationPayload)
                .withoutPolling();

        return getPurpose(response);
    }

    @Override
    public Purpose tryCreatePurposeFromTemplate(PurposeTemplateRef purposeTemplateRef, EServiceRef eServiceRef) {
        var response = restClient.createPurposeFromTemplate(purposeTemplateRef.id(), commandFactory.creationFromTemplateRequest(eServiceRef, purposeTemplateRef))
                .withoutPolling();

        return getPurpose(response);
    }

    private Purpose getPurpose(
        PollingAction<CreatedResource> response) {
        if (!response.getRaw().isSuccess()) {
            return null;
        }

        return response
            .map(createdResource -> getPurpose(PurposeRef.of(createdResource.getId())))
            .updateContext()
            .get();
    }

    private static it.pagopa.interop.generated.openapi.clients.bff.model.@NonNull DelegationRef getDelegation(@org.jspecify.annotations.Nullable DelegationRef delegationRef) {
        it.pagopa.interop.generated.openapi.clients.bff.model.DelegationRef delegation = new it.pagopa.interop.generated.openapi.clients.bff.model.DelegationRef();
        delegation.setDelegationId(delegationRef != null ? delegationRef.id() : null);
        return delegation;
    }

    @Override
    public void attemptNameUpdate(PurposeRef purposeRef, String name) {
        restClient.updatePurpose(purposeRef.id(), commandFactory.updateRequest().title(name)).withoutPolling();
    }

    @Override
    public void attemptPurposeCloning(PurposeRef purposeRef, PurposeCloneCommand cloneCommand) {
        if (!(cloneCommand instanceof BffPurposeCloneCommand bffCommand)) {
            throw new IllegalArgumentException(
                    "Command must be an instance of " + BffPurposeCloneCommand.class.getSimpleName()
            );
        }
        restClient.clonePurpose(purposeRef.id(), bffCommand.getBffClonePayload()).withoutPolling();
    }

    @Override
    public void attemptRiskAnalysisSigning(PurposeRef purposeRef, SignRiskAnalysisCommand signCommand) {
        if (!(signCommand instanceof BffSignRiskAnalysisCommand bffCommand)) {
            throw new IllegalArgumentException(
                    "Command must be an instance of " + BffSignRiskAnalysisCommand.class.getSimpleName()
            );
        }
        restClient.signRiskAnalysis(purposeRef.id(), bffCommand.getBffSignPayload()).withoutPolling();
    }

    @Override
    public void attemptRiskAnalysisRejection(PurposeRef purposeRef, RejectRiskAnalysisCommand rejectCommand) {
        if (!(rejectCommand instanceof BffRejectRiskAnalysisCommand bffCommand)) {
            throw new IllegalArgumentException(
                    "Command must be an instance of " + BffRejectRiskAnalysisCommand.class.getSimpleName()
            );
        }
        restClient.rejectRiskAnalysis(purposeRef.id(), bffCommand.getBffRejectionPayload()).withoutPolling();
    }

    @Override
    public void attemptCreatePurpose(PurposeCreateCommand createCommand) {
        if (!(createCommand instanceof BffPurposeCreateCommand bffCommand)) {
            throw new IllegalArgumentException(
                    "Command must be an instance of " + BffPurposeCreateCommand.class.getSimpleName()
            );
        }
        restClient.createPurpose(bffCommand.getBffCreationPayload()).withoutPolling();
    }

    @Override
    public void attemptCreateReversePurpose(
            EServiceRef eServiceRef,
            EServiceRiskAnalysisRef riskAnalysisRef,
            String title
    ) {
        restClient.createReversePurpose(
                commandFactory.reverseCreationRequest(eServiceRef, riskAnalysisRef).title(title)
        ).withoutPolling();
    }

    @Override
    public void attemptCreatePurposeFromTemplate(
            PurposeTemplateRef purposeTemplateRef,
            PurposeCreateCommand createCommand
    ) {
        restClient.createPurposeFromTemplate(
                purposeTemplateRef.id(),
                commandFactory.creationFromTemplateRequest(createCommand, purposeTemplateRef)
        ).withoutPolling();
    }

    @Override
    public void attemptNameUpdateFromTemplate(
            PurposeTemplateRef purposeTemplateRef,
            PurposeRef purposeRef,
            String name
    ) {
        restClient.patchUpdatePurposeFromTemplate(
                purposeTemplateRef.id(),
                purposeRef.id(),
                commandFactory.patchFromTemplateRequest().title(name)
        ).withoutPolling();
    }

    @Override
    public void attemptRiskAnalysisFormUpdate(PurposeRef purposeRef) {
        restClient.editRiskAnalysisForm(
                purposeRef.id(),
                commandFactory.validRiskAnalysisFormSeed()
        ).withoutPolling();
    }

    @Override
    public void attemptUpdateWithRiskAnalysisFreeTextAnswer(PurposeRef purposeRef, String answerText) {
        restClient.updatePurpose(
                purposeRef.id(), commandFactory.updateRequestWithRiskAnalysisFreeTextAnswer(answerText)
        ).withoutPolling();
    }
}
