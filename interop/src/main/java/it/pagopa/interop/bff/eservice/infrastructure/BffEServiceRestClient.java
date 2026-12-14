package it.pagopa.interop.bff.eservice.infrastructure;

import io.restassured.RestAssured;
import it.pagopa.infrastructure.template.RestClient;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.infrastructure.template.action.TestChainFactory;
import it.pagopa.interop.generated.openapi.clients.bff.ApiClient;
import it.pagopa.interop.generated.openapi.clients.bff.api.EservicesApi;
import it.pagopa.interop.generated.openapi.clients.bff.model.*;
import jakarta.annotation.Nonnull;
import org.springframework.stereotype.Component;

import java.io.File;
import java.net.URI;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Component
public class BffEServiceRestClient extends RestClient {

    private final EservicesApi eservicesApi;

    public BffEServiceRestClient(TestChainFactory chainFactory, ApiClient apiClient) {
        super(chainFactory);
        this.eservicesApi = apiClient.eservices();
    }

    public TestChain<CreatedEServiceDescriptor> createEService(@Nonnull EServiceSeed payload) {
        return execute(() -> eservicesApi.createEService().body(payload).execute(Function.identity()), CreatedEServiceDescriptor.class);
    }

    public TestChain<CreatedResource> updateEServiceMetadata(@Nonnull UUID eServiceId, @Nonnull PatchUpdateEServiceSeed payload) {
        return execute(
                () -> eservicesApi.patchUpdateEServiceById()
                        .eServiceIdPath(eServiceId)
                        .body(payload)
                        .execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<CreatedEServiceDescriptor> createEServiceInstanceFromTemplate(@Nonnull UUID templateId, @Nonnull InstanceEServiceSeed payload) {
        return execute(
                () -> eservicesApi.createEServiceInstanceFromTemplate().templateIdPath(templateId).body(payload).execute(Function.identity()),
                CreatedEServiceDescriptor.class
        );
    }

    public TestChain<CreatedResource> updateDraftDescriptorTemplateInstance(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull UpdateEServiceDescriptorTemplateInstanceSeed payload) {
        return execute(
                () -> eservicesApi.updateDraftDescriptorTemplateInstance().eServiceIdPath(eserviceId).descriptorIdPath(descriptorId).body(payload).execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<CreatedResource> updateTemplateInstanceDescriptor(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull UpdateEServiceTemplateInstanceDescriptorQuotas payload) {
        return execute(
                () -> eservicesApi.updateTemplateInstanceDescriptor().eServiceIdPath(eserviceId).descriptorIdPath(descriptorId).body(payload).execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<CreatedResource> addDescriptor(@Nonnull UUID eserviceId) {
        return execute(
                () -> eservicesApi.createDescriptor().eServiceIdPath(eserviceId).reqSpec(reqSpec -> reqSpec.setContentType("application/json")).execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<CreatedResource> updateDescriptor(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull UpdateEServiceDescriptorSeed payload) {
        return execute(
                () -> eservicesApi.updateDraftDescriptor().eServiceIdPath(eserviceId).descriptorIdPath(descriptorId).body(payload).execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<CreatedResource> updateDescriptorQuotas(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull UpdateEServiceDescriptorQuotas payload) {
        return execute(
                () -> eservicesApi.updateDescriptor().eServiceIdPath(eserviceId).descriptorIdPath(descriptorId).body(payload).execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<ProducerEServiceDetails> readEService(@Nonnull UUID eserviceId) {
        return execute(() -> eservicesApi.getProducerEServiceDetails().eserviceIdPath(eserviceId).execute(Function.identity()), ProducerEServiceDetails.class);
    }

    public TestChain<Void> addRiskAnalysis(@Nonnull UUID eserviceId, @Nonnull EServiceRiskAnalysisSeed payload) {
        return execute(() -> eservicesApi.addRiskAnalysisToEService().eServiceIdPath(eserviceId).body(payload).execute(Function.identity()), Void.class);
    }

    public TestChain<Void> updateRiskAnalysis(
            @Nonnull UUID eserviceId,
            @Nonnull UUID riskAnalysisId,
            @Nonnull EServiceRiskAnalysisSeed payload
    ) {
        return execute(
                () -> eservicesApi.updateEServiceRiskAnalysis()
                        .eServiceIdPath(eserviceId)
                        .riskAnalysisIdPath(riskAnalysisId)
                        .body(payload)
                        .execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<ProducerEServiceDescriptor> readDescriptor(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId) {
        return execute(
                () -> eservicesApi.getProducerEServiceDescriptor().eserviceIdPath(eserviceId).descriptorIdPath(descriptorId).execute(Function.identity()),
                ProducerEServiceDescriptor.class
        );
    }

    public TestChain<Void> scheduleArchiveEservice(@Nonnull UUID eserviceId, @Nonnull EServiceArchivingSeed payload) {
        return execute(() -> eservicesApi.scheduleArchiveEservice().eServiceIdPath(eserviceId).body(payload).execute(Function.identity()), Void.class);
    }

    public TestChain<Void> submitDelegatedEServiceArchiving(@Nonnull UUID eserviceId, @Nonnull EServiceArchivingSeed payload) {
        return execute(() -> eservicesApi.submitDelegatedEServiceArchiving().eServiceIdPath(eserviceId).body(payload).execute(Function.identity()), Void.class);
    }

    public TestChain<Void> approveDelegatedEServiceArchiving(
            @Nonnull UUID eserviceId) {
        return execute(
                () -> eservicesApi.approveDelegatedEServiceArchiving()
                        .eServiceIdPath(eserviceId)
                        .reqSpec(reqSpec -> reqSpec.setContentType("application/json"))
                        .execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<Void> suspendDescriptor(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId) {
        return execute(
                () -> eservicesApi.suspendDescriptor()
                        .eServiceIdPath(eserviceId)
                        .descriptorIdPath(descriptorId)
                        .reqSpec(reqSpec -> reqSpec.setContentType("application/json"))
                        .execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<CreatedEServiceDescriptor> cloneEService(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId) {
        return execute(
                () -> eservicesApi.cloneEServiceByDescriptor()
                        .eServiceIdPath(eserviceId)
                        .descriptorIdPath(descriptorId)
                        .execute(Function.identity()),
                CreatedEServiceDescriptor.class
        );
    }

    public TestChain<Void> deleteEService(@Nonnull UUID eserviceId) {
        return execute(() -> eservicesApi.deleteEService().eServiceIdPath(eserviceId).execute(Function.identity()), Void.class);
    }

    public TestChain<Void> scheduleArchiveEserviceDescriptor(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull GracePeriodDaysSeed payload) {
        return execute(
                () -> eservicesApi.scheduleArchiveEserviceDescriptor().eServiceIdPath(eserviceId).descriptorIdPath(descriptorId).body(payload).execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<CreatedResource> addEServiceTemplateInstanceInterfaceSoap(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull Map<String, Object> payload) {
        return execute(
                () -> eservicesApi.addEServiceTemplateInstanceInterfaceSoap().eServiceIdPath(eserviceId).descriptorIdPath(descriptorId)
                        .reqSpec(builder -> builder.setContentType("application/json").setBody(payload)).execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<CreatedResource> addEServiceTemplateInstanceInterfaceRest(@Nonnull UUID eserviceId,@Nonnull UUID descriptorId, @Nonnull Map<String, Object> payload) {
        return execute(
                () -> eservicesApi.addEServiceTemplateInstanceInterfaceRest().eServiceIdPath(eserviceId).descriptorIdPath(descriptorId)
                        .reqSpec(builder -> builder.setContentType("application/json").setBody(payload)).execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<byte[]> getEServiceDocumentById(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull UUID documentId) {
        return execute(
                () -> eservicesApi.getEServiceDocumentById().eServiceIdPath(eserviceId).descriptorIdPath(descriptorId).documentIdPath(documentId).execute(Function.identity()),
                byte[].class
        );
    }

    public TestChain<Void> publishDescriptor(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId) {
        return execute(
                () -> eservicesApi.publishDescriptor().eServiceIdPath(eserviceId).descriptorIdPath(descriptorId)
                        .reqSpec(reqSpec -> reqSpec.setContentType("application/json")).execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<CreatedResource> addDocument(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull String documentKind, @Nonnull String documentName, @Nonnull File document) {
        return execute(
                () -> eservicesApi.createEServiceDocument().eServiceIdPath(eserviceId).descriptorIdPath(descriptorId)
                        .kindForm(documentKind).prettyNameForm(documentName)
                        .reqSpec(reqSpec -> reqSpec.addMultiPart("doc", document, "application/octet-stream"))
                        .execute(Function.identity()),
                CreatedResource.class
        );
    }

    public TestChain<PresignedUrl> getImportEservicePresignedUrl(@Nonnull String fileName) {
        return execute(() -> eservicesApi.getImportEservicePresignedUrl().fileNameQuery(fileName).execute(Function.identity()), PresignedUrl.class);
    }

    public TestChain<Void> uploadToPresignedUrl(@Nonnull URI presignedUrl, @Nonnull byte[] zipContent) {
        return execute(
                () -> RestAssured.given().urlEncodingEnabled(false).contentType("application/octet-stream").body(zipContent).put(presignedUrl.toString()),
                Void.class
        );
    }

    public TestChain<CreatedEServiceDescriptor> importEService(@Nonnull FileResource payload) {
        return execute(() -> eservicesApi.importEService().body(payload).execute(Function.identity()), CreatedEServiceDescriptor.class);
    }

    public TestChain<ProducerEServices> getProducerEServices(@Nonnull String queryName) {
        return execute(
                () -> eservicesApi.getProducerEServices().qQuery(queryName).offsetQuery(0).limitQuery(10).execute(Function.identity()),
                ProducerEServices.class
        );
    }

    public TestChain<Void> deleteDraftVersion(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId) {
        return execute(
                () -> eservicesApi.deleteDraft().eServiceIdPath(eserviceId).descriptorIdPath(descriptorId).execute(Function.identity()),
                Void.class
        );
    }

    public TestChain<FileResource> exportDescriptor(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId) {
        return execute(
                () -> eservicesApi.exportEServiceDescriptor().eserviceIdPath(eserviceId).descriptorIdPath(descriptorId).execute(Function.identity()),
                FileResource.class
        );
    }

    public TestChain<EServiceDoc> updateDocument(
            @Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull UUID documentId,
            @Nonnull UpdateEServiceDescriptorDocumentSeed payload
    ) {
        return execute(() -> eservicesApi.updateEServiceDocumentById().eServiceIdPath(eserviceId)
                .descriptorIdPath(descriptorId).documentIdPath(documentId).body(payload)
                .execute(Function.identity()), EServiceDoc.class);
    }

    public TestChain<CreatedResource> updateEServiceTemplateInstance(@Nonnull UUID eserviceId, @Nonnull UpdateEServiceTemplateInstanceSeed payload) {
        return execute(() -> eservicesApi.updateEServiceTemplateInstanceById().eServiceIdPath(eserviceId)
                .body(payload).execute(Function.identity()), CreatedResource.class);
    }

    public TestChain<CreatedResource> updateEServiceInstanceLabel(@Nonnull UUID eserviceId, @Nonnull EServiceInstanceLabelUpdateSeed payload) {
        return execute(() -> eservicesApi.updateEServiceInstanceLabelAfterPublication().eServiceIdPath(eserviceId)
                .body(payload).execute(Function.identity()), CreatedResource.class);
    }

    public TestChain<Void> updateName(@Nonnull UUID eserviceId, @Nonnull EServiceNameUpdateSeed payload) {
        return execute(() -> eservicesApi.updateEServiceName().eServiceIdPath(eserviceId)
                .body(payload).execute(Function.identity()), Void.class);
    }

    public TestChain<Void> submitDelegatedEServiceArchiving(@Nonnull UUID eserviceId, @Nonnull EServiceArchivingSeed payload) {
        return execute(() -> eservicesApi.submitDelegatedEServiceArchiving().eServiceIdPath(eserviceId)
                .body(payload).execute(Function.identity()), Void.class);
    }

    public TestChain<Void> updateDescription(@Nonnull UUID eserviceId, @Nonnull EServiceDescriptionUpdateSeed payload) {
        return execute(() -> eservicesApi.updateEServiceDescription().eServiceIdPath(eserviceId)
                .body(payload).execute(Function.identity()), Void.class);
    }

    public TestChain<CreatedResource> partialUpdateEService(@Nonnull UUID eserviceId, @Nonnull PatchUpdateEServiceSeed payload) {
        return execute(() -> eservicesApi.patchUpdateEServiceById().eServiceIdPath(eserviceId)
                .body(payload).execute(Function.identity()), CreatedResource.class);
    }

    public TestChain<Void> deleteDocument(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull UUID documentId) {
        return execute(() -> eservicesApi.deleteEServiceDocumentById()
                .eServiceIdPath(eserviceId)
                .descriptorIdPath(descriptorId)
                .documentIdPath(documentId)
                .execute(Function.identity()), Void.class);
    }

    public TestChain<Void> submitDelegatedDescriptorArchiving(
            @Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull GracePeriodDaysSeed payload
    ) {
        return execute(() -> eservicesApi.submitDelegatedDescriptorArchiving()
                .eServiceIdPath(eserviceId)
                .descriptorIdPath(descriptorId)
                .body(payload)
                .execute(Function.identity()), Void.class);
    }

    public TestChain<Void> cancelDelegatedEServiceArchiving(@Nonnull UUID eserviceId) {
        return execute(() -> eservicesApi.cancelDelegatedEServiceArchiving()
                .eServiceIdPath(eserviceId)
                .execute(Function.identity()), Void.class);
    }

    public TestChain<Void> cancelDelegatedDescriptorArchiving(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId) {
        return execute(() -> eservicesApi.cancelDelegatedDescriptorArchiving()
                .eServiceIdPath(eserviceId)
                .descriptorIdPath(descriptorId)
                .execute(Function.identity()), Void.class);
    }

    public TestChain<Void> activateDescriptor(@Nonnull UUID eserviceId, @Nonnull UUID descriptorId) {
        return execute(() -> eservicesApi.activateDescriptor()
                .eServiceIdPath(eserviceId)
                .descriptorIdPath(descriptorId)
                .reqSpec(reqSpec -> reqSpec.setContentType("application/json"))
                .execute(Function.identity()), Void.class);
    }

    public TestChain<CreatedResource> updateAgreementApprovalPolicy(
            @Nonnull UUID eserviceId,
            @Nonnull UUID descriptorId,
            @Nonnull UpdateEServiceDescriptorAgreementApprovalPolicySeed payload
    ) {
        return execute(() -> eservicesApi.updateAgreementApprovalPolicy()
                .eServiceIdPath(eserviceId)
                .descriptorIdPath(descriptorId)
                .body(payload)
                .execute(Function.identity()), CreatedResource.class);
    }

    public TestChain<Void> updateDescriptorAttributes(
            @Nonnull UUID eserviceId, @Nonnull UUID descriptorId, @Nonnull DescriptorAttributesSeed payload
    ) {
        return execute(() -> eservicesApi.updateDescriptorAttributes()
                .eServiceIdPath(eserviceId)
                .descriptorIdPath(descriptorId)
                .body(payload)
                .execute(Function.identity()), Void.class);
    }

    public TestChain<CreatedResource> updateEServiceDelegationFlags(
            @Nonnull UUID eserviceId, @Nonnull EServiceDelegationFlagsUpdateSeed payload
    ) {
        return execute(() -> eservicesApi.updateEServiceDelegationFlags()
                .eServiceIdPath(eserviceId)
                .body(payload)
                .execute(Function.identity()), CreatedResource.class);
    }

    public TestChain<Void> updateEServiceSignalHubFlag(
            @Nonnull UUID eserviceId, @Nonnull EServiceSignalHubUpdateSeed payload
    ) {
        return execute(() -> eservicesApi.updateEServiceSignalHubFlag()
                .eServiceIdPath(eserviceId)
                .body(payload)
                .execute(Function.identity()), Void.class);
    }

    public TestChain<Void> updateEServicePersonalDataFlag(
            @Nonnull UUID eserviceId, @Nonnull EServicePersonalDataFlagUpdateSeed payload
    ) {
        return execute(() -> eservicesApi.updateEServicePersonalDataFlagAfterPublication()
                .eServiceIdPath(eserviceId)
                .body(payload)
                .execute(Function.identity()), Void.class);
    }

    public TestChain<CreatedResource> upgradeEServiceInstance(@Nonnull UUID eserviceId) {
        return execute(() -> eservicesApi.upgradeEServiceInstance()
                .eServiceIdPath(eserviceId)
                .reqSpec(reqSpec -> reqSpec.setContentType("application/json"))
                .execute(Function.identity()), CreatedResource.class);
    }

    public TestChain<CreatedResource> updateEService(@Nonnull UUID eServiceId, @Nonnull UpdateEServiceSeed payload) {
        return execute(() -> eservicesApi.updateEServiceById()
                .eServiceIdPath(eServiceId)
                .body(payload)
                .execute(Function.identity()), CreatedResource.class);
    }
}
