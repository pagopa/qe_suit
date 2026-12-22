package it.pagopa.interop.bff.purpose.infrastructure;

import it.pagopa.infrastructure.template.RestClient;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.infrastructure.template.action.TestChainFactory;
import it.pagopa.interop.generated.openapi.clients.bff.ApiClient;
import it.pagopa.interop.generated.openapi.clients.bff.api.PurposesApi;
import it.pagopa.interop.generated.openapi.clients.bff.model.*;
import jakarta.annotation.Nonnull;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Function;

@Component
public class BffPurposeRestClient extends RestClient {

    private final PurposesApi purposesApi;

    public BffPurposeRestClient(TestChainFactory chainFactory, ApiClient apiClient) {
        super(chainFactory);
        this.purposesApi = apiClient.purposes();
    }

    public TestChain<Purpose> getPurpose(@Nonnull UUID purposeId) {
        return execute(
                () -> purposesApi.getPurpose().purposeIdPath(purposeId).execute(Function.identity()),
                Purpose.class
        );
    }

    public TestChain<CreatedResource> patchUpdatePurpose(@Nonnull UUID purposeId, @Nonnull PatchPurposeUpdateContent payload) {
        return execute(
                () -> purposesApi.patchUpdatePurpose()
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<CreatedResource> patchUpdateReversePurpose(
            @Nonnull UUID purposeId, @Nonnull PatchReversePurposeUpdateContent payload) {
        return execute(
                () -> purposesApi.patchUpdateReversePurpose()
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<CreatedResource> createPurpose(@Nonnull PurposeSeed payload) {
        return execute(
                () -> purposesApi.createPurpose().body(payload).execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<PurposeVersionResource> createPurposeVersion(@Nonnull UUID purposeId, @Nonnull PurposeVersionSeed payload) {
        return execute(
                () -> purposesApi.createPurposeVersion()
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                PurposeVersionResource.class
        );
    }

    public TestChain<CreatedResource> createReversePurpose(@Nonnull PurposeEServiceSeed payload) {
        return execute(
                () -> purposesApi.createPurposeForReceiveEservice().body(payload).execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<CreatedResource> createPurposeFromTemplate(@Nonnull UUID purposeTemplateId, @Nonnull PurposeFromTemplateSeed payload) {
        return execute(
                () -> purposesApi.createPurposeFromTemplate()
                        .purposeTemplateIdPath(purposeTemplateId)
                        .body(payload)
                        .execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<PurposeVersionResource> activatePurposeVersion(@Nonnull UUID purposeId, @Nonnull UUID versionId, DelegationRef delegationRef) {
        return execute(
                () -> purposesApi.activatePurposeVersion()
                        .purposeIdPath(purposeId)
                        .versionIdPath(versionId)
                        .body(delegationRef)
                        .execute(Function.identity()),
                PurposeVersionResource.class
        );
    }

    public TestChain<Void> rejectPurposeVersion(@Nonnull UUID purposeId, @Nonnull UUID versionId, @Nonnull RejectPurposeVersionPayload payload) {
        return execute(
                () -> purposesApi.rejectPurposeVersion()
                        .purposeIdPath(purposeId)
                        .versionIdPath(versionId)
                        .body(payload)
                        .execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<PurposeVersionResource> suspendPurposeVersion(@Nonnull UUID purposeId, @Nonnull UUID versionId, DelegationRef delegationRef) {
        return execute(
                () -> purposesApi.suspendPurposeVersion()
                        .purposeIdPath(purposeId)
                        .versionIdPath(versionId)
                        .body(delegationRef)
                        .execute(Function.identity()),
                PurposeVersionResource.class
        );
    }

    public TestChain<PurposeVersionResource> archivePurposeVersion(@Nonnull UUID purposeId, @Nonnull UUID versionId) {
        return execute(
                () -> purposesApi.archivePurposeVersion()
                        .purposeIdPath(purposeId)
                        .versionIdPath(versionId)
                        .reqSpec(reqSpec -> reqSpec.setContentType("application/json; charset=UTF-8"))
                        .execute(Function.identity()),
                PurposeVersionResource.class
        );
    }

    public TestChain<Void> deletePurpose(@Nonnull UUID purposeId) {
        return execute(
                () -> purposesApi.deletePurpose().purposeIdPath(purposeId).execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<RiskAnalysisFormConfig> retrieveLatestRiskAnalysisConfiguration(TenantKind tenantKind){
        return execute(
                () -> purposesApi.retrieveLatestRiskAnalysisConfiguration()
                        .tenantKindQuery(tenantKind)
                        .execute(Function.identity()),
                RiskAnalysisFormConfig.class
        );
    }

    public TestChain<Purpose> updatePurpose(@Nonnull UUID purposeId, @Nonnull PurposeUpdateContent payload) {
        return execute(
                () -> purposesApi.updatePurpose().purposeIdPath(purposeId).body(payload).execute(Function.identity()),
                Purpose.class
        );
    }

    public TestChain<PurposeVersionResource> clonePurpose(@Nonnull UUID purposeId, @Nonnull PurposeCloneSeed payload) {
        return execute(
                () -> purposesApi.clonePurpose()
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                PurposeVersionResource.class
        );
    }

    public TestChain<Void> assignRiskAnalysisReviewer(@Nonnull UUID purposeId, @Nonnull RiskAnalysisAssignmentSeed payload) {
        return execute(
                () -> purposesApi.assignRiskAnalysisReviewer()
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<Void> submitRiskAnalysis(@Nonnull UUID purposeId, @Nonnull RiskAnalysisSubmissionSeed payload) {
        return execute(
                () -> purposesApi.submitRiskAnalysis()
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<Void> signRiskAnalysis(@Nonnull UUID purposeId, @Nonnull RiskAnalysisSignSeed payload) {
        return execute(
                () -> purposesApi.signRiskAnalysis()
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<Void> rejectRiskAnalysis(@Nonnull UUID purposeId, @Nonnull RiskAnalysisRejectionSeed payload) {
        return execute(
                () -> purposesApi.rejectRiskAnalysis()
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<PurposeVersionResource> patchUpdatePurposeFromTemplate(
            @Nonnull UUID purposeTemplateId,
            @Nonnull UUID purposeId,
            @Nonnull PatchPurposeUpdateFromTemplateContent payload
    ) {
        return execute(
                () -> purposesApi.patchUpdatePurposeFromTemplate()
                        .purposeTemplateIdPath(purposeTemplateId)
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                PurposeVersionResource.class
        );
    }

    public TestChain<Void> editRiskAnalysisForm(
            @Nonnull UUID purposeId,
            @Nonnull RiskAnalysisFormSeed payload
    ) {
        return execute(
                () -> purposesApi.editRiskAnalysisForm()
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<Void> assignRiskAnalysisReviewers(
            @Nonnull UUID purposeId,
            @Nonnull RiskAnalysisAssignmentSeed payload
    ) {
        return execute(
                () -> purposesApi.assignRiskAnalysisReviewer()
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                Void.class
        );
    }



    public TestChain<Void> saveRiskAnalysisForm(
            @Nonnull UUID purposeId, @Nonnull RiskAnalysisFormSeed payload
    ) {
        return execute(
                () -> purposesApi.editRiskAnalysisForm()
                        .purposeIdPath(purposeId)
                        .body(payload)
                        .execute(Function.identity()),
                Void.class
        );
    }
}
