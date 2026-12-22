package it.pagopa.interop.common.purpose.application;

import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.DelegationRef;
import it.pagopa.interop.common.kernel.domain.EServiceRef;
import it.pagopa.interop.common.kernel.domain.EServiceRiskAnalysisRef;
import it.pagopa.interop.common.kernel.domain.PurposeRef;
import it.pagopa.interop.common.kernel.domain.PurposeTemplateRef;
import it.pagopa.interop.common.kernel.domain.PurposeVersionRef;
import it.pagopa.interop.common.purpose.domain.Purpose;
import it.pagopa.interop.common.purpose.domain.PurposeCreationFailureReason;
import it.pagopa.interop.common.risk_analysis.domain.RiskAnalysisReviewMode;
import it.pagopa.interop.common.risk_analysis.domain.RiskAnalysisForm;
import jakarta.annotation.Nullable;
import org.springframework.plugin.core.Plugin;

import java.util.List;
import java.util.UUID;

public interface PurposeGateway extends Plugin<Channel> {
    /**
     * Verifica il rifiuto dell'ultimo tentativo di associare un e-service in ricezione.
     * Il tentativo deve corrispondere all'ultima chiamata effettuata in piattaforma.
     */
    void shouldFailLinkToReceiveEService();

    Purpose getPurpose(PurposeRef purposeRef);

    Purpose updatePurposeMetadata(
            PurposeRef purposeRef, String name, String description,
            @Nullable Boolean isFreeOfCharge, @Nullable String freeOfChargeReason, @Nullable Integer dailyCalls);

    Purpose updateReversePurposeMetadata(
            PurposeRef purposeRef, String name, String description,
            @Nullable Boolean isFreeOfCharge, @Nullable String freeOfChargeReason, @Nullable Integer dailyCalls);

    void tryToUpdatePurposeMetadata(
            PurposeRef purposeRef, String name, String description,
            @Nullable Boolean isFreeOfCharge, @Nullable String freeOfChargeReason, @Nullable Integer dailyCalls);

    void tryToUpdateReversePurposeMetadata(
            PurposeRef purposeRef, String name, String description,
            @Nullable Boolean isFreeOfCharge, @Nullable String freeOfChargeReason, @Nullable Integer dailyCalls);

    void shouldFailToUpdatePurposeMetadataAsMalformed();

    void shouldFailToUpdatePurposeMetadataAsForbidden();

    void shouldFailToUpdatePurposeMetadataAsConflict();

    Purpose updatePurposeDailyCalls(PurposeRef purposeRef, int dailyCalls);

    Purpose createPurpose(PurposeCreateCommand createCommand);

    void shouldFailToCreatePurpose(PurposeCreateCommand createCommand, PurposeCreationFailureReason reason);

    Purpose createReversePurpose(EServiceRef eServiceRef, EServiceRiskAnalysisRef riskAnalysisRef);

    Purpose createPurposeFromTemplate(PurposeTemplateRef purposeTemplateRef, EServiceRef eServiceRef);

    Purpose createPurposeFromTemplate(PurposeTemplateRef purposeTemplateRef, PurposeCreateCommand createCommand);

    Purpose clonePurpose(PurposeRef purposeRef, PurposeCloneCommand cloneCommand);

    Purpose assignRiskAnalysisReviewer(PurposeRef purposeRef, AssignRiskAnalysisReviewerCommand assignCommand);

    Purpose submitRiskAnalysis(PurposeRef purposeRef, SubmitRiskAnalysisCommand submitCommand);

    Purpose signRiskAnalysis(PurposeRef purposeRef, SignRiskAnalysisCommand signCommand);

    Purpose rejectRiskAnalysis(PurposeRef purposeRef, RejectRiskAnalysisCommand rejectCommand);

    Purpose activatePurpose(PurposeRef purposeRef, PurposeVersionRef purposeVersionRef, @Nullable DelegationRef delegationRef);

    default Purpose activateOrAwaitApproval(PurposeRef purposeRef, PurposeVersionRef versionRef) {
        throw new UnsupportedOperationException("Activate-or-await-approval is not supported by this channel");
    }

    Purpose rejectPurpose(PurposeRef purposeRef, PurposeVersionRef purposeVersionRef, String rejectionReason);

    Purpose askForApprovalPurpose(PurposeRef purposeRef, PurposeVersionRef purposeVersionRef, @Nullable DelegationRef delegationRef);

    Purpose suspendPurpose(PurposeRef purposeRef, PurposeVersionRef purposeVersionRef, @Nullable DelegationRef delegationRef);

    Purpose archivePurpose(PurposeRef purposeRef, PurposeVersionRef purposeVersionRef);


    void assignRiskAnalysisReviewers(PurposeRef purposeRef, RiskAnalysisReviewMode reviewMode, List<UUID> reviewerIds);

    void submitRiskAnalysis(PurposeRef purposeRef);

    default void submitRiskAnalysis(PurposeRef purposeRef, RiskAnalysisForm form) {
        throw new UnsupportedOperationException("Submission with an explicit risk-analysis form is not supported by this gateway");
    }
    default void deletePurpose(PurposeRef purposeRef) {
        throw new UnsupportedOperationException("Purpose deletion is not supported by this gateway implementation");
    }
    RiskAnalysisForm getRiskAnalysisForm(PurposeRef purposeRef);

    void saveRiskAnalysisForm(PurposeRef purposeRef, RiskAnalysisForm form);

    void signRiskAnalysis(PurposeRef purposeRef, int metadataVersionToSign);

    void signRiskAnalysis(PurposeRef purposeRef);

    void rejectRiskAnalysis(PurposeRef purposeRef, String rejectionReason);

    void attemptNameUpdate(PurposeRef purposeRef, String name);

    void attemptPurposeCloning(PurposeRef purposeRef, PurposeCloneCommand cloneCommand);

    void attemptRiskAnalysisSigning(PurposeRef purposeRef, SignRiskAnalysisCommand signCommand);

    void attemptRiskAnalysisRejection(PurposeRef purposeRef, RejectRiskAnalysisCommand rejectCommand);

    void attemptCreatePurpose(PurposeCreateCommand createCommand);

    void attemptCreateReversePurpose(
        EServiceRef eServiceRef,
        EServiceRiskAnalysisRef riskAnalysisRef,
        String title
    );

    void attemptCreatePurposeFromTemplate(
        PurposeTemplateRef purposeTemplateRef,
        PurposeCreateCommand createCommand
    );

    void attemptNameUpdateFromTemplate(
        PurposeTemplateRef purposeTemplateRef,
        PurposeRef purposeRef,
        String name
    );

    void attemptRiskAnalysisFormUpdate(PurposeRef purposeRef);

    // Proposta di refactor: https://pagopa.atlassian.net/browse/QA-19158
    /**
     * Tenta la creazione di una finalità senza polling.
     *
     * @param createCommand il comando contenente i dati per la creazione della finalità
     * @return la {@link Purpose} creata e aggiornata nel contesto se la chiamata ha esito positivo;
     *         {@code null} se la chiamata fallisce (esito non di successo)
     */
    Purpose tryCreatePurpose(PurposeCreateCommand createCommand);

    // Proposta di refactor: https://pagopa.atlassian.net/browse/QA-19158
    /**
     * Tenta la creazione di una finalità a partire da un template di finalità senza polling.
     *
     * @param purposeTemplateRef il riferimento al template di finalità
     * @param eServiceRef il riferimento all'e-service da associare
     * @return la {@link Purpose} creata e aggiornata nel contesto se la chiamata ha esito positivo;
     *         {@code null} se la chiamata fallisce (esito non di successo)
     */
    Purpose tryCreatePurposeFromTemplate(PurposeTemplateRef purposeTemplateRef, EServiceRef eServiceRef);

    void attemptUpdateWithRiskAnalysisFreeTextAnswer(PurposeRef purposeRef, String answerText);
}
