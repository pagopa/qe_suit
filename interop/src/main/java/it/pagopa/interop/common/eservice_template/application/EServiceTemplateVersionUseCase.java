package it.pagopa.interop.common.eservice_template.application;

import it.pagopa.interop.common.eservice.application.EServiceRiskAnalysisUseCase;
import it.pagopa.interop.common.eservice.domain.EServiceMode;
import it.pagopa.interop.common.eservice_template.application.command.PrepareEServiceTemplateForPublishingCommand;
import it.pagopa.interop.common.eservice.domain.SoapInterfaceUploadFailureReason;
import it.pagopa.interop.common.eservice_template.application.command.UpdateEServiceTemplateVersionCommand;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplate;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplateInterface;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplateVersion;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplateVersionState;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.EServiceRiskAnalysis;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.Document;
import it.pagopa.interop.common.kernel.domain.DocumentKind;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

import static it.pagopa.interop.common.eservice.domain.EServiceTechnology.REST;

@Service
@RequiredArgsConstructor
public class EServiceTemplateVersionUseCase {
    private final static String STANDARD_WSDL_PATH = "assets/eservice-template/soap11-due-indirizzi.wsdl";
    private final static String STANDARD_OPEN_API_PATH = "assets/origin-interface.yaml";

    private final EServiceTemplateVersionGateway eServiceTemplateVersionGateway;
    private final EServiceTemplateRequestFactory requestFactory;

    private final EServiceTemplateUseCase eServiceTemplateUseCase;
    private final EServiceRiskAnalysisUseCase eServiceRiskAnalysisUseCase;

    private final AuthSession authSession;

    public void deleteDraftVersion(EServiceTemplate template) {
        EServiceTemplateVersion draft = template.getLastDraftVersion();
        eServiceTemplateVersionGateway.deleteDraftVersion(template.getRef(), draft.getRef());
    }

    public void retireVersions(EServiceTemplate template) {
        for (var version : template.getVersions()) {
            switch (version.getState()) {
                case DRAFT -> eServiceTemplateVersionGateway.deleteDraftVersion(template.getRef(), version.getRef());
                case PUBLISHED -> eServiceTemplateVersionGateway.suspendVersion(template.getRef(), version.getRef());
                case SUSPENDED, ARCHIVED, DEPRECATED -> { }
                default -> throw new IllegalStateException("Cannot retire template version in state " + version.getState());
            }
        }
    }

    public EServiceTemplateVersion getVersion(EServiceTemplate eServiceTemplate, EServiceTemplateVersion version) {
        return eServiceTemplateVersionGateway.getEServiceTemplateVersion(eServiceTemplate.getRef(), version.getRef());
    }

    public EServiceTemplateVersion addVersion(EServiceTemplate eServiceTemplate) {
        return eServiceTemplateVersionGateway.addVersion(eServiceTemplate.getRef());
    }

    public void requestDocumentationUpload(EServiceTemplate template) {
        EServiceTemplateVersion draft = template.getLastDraftVersion();
        eServiceTemplateVersionGateway.requestDocumentUpload(
                template.getRef(), draft.getRef(), "assets/eservice-template/openapi3-riferimenti.json"
        );
    }

    public EServiceTemplateVersion publishVersion(EServiceTemplate eServiceTemplate, EServiceTemplateVersion version) {
        if (version.getState() == EServiceTemplateVersionState.PUBLISHED) {
            return version;
        }

        if (version.getState() != EServiceTemplateVersionState.DRAFT) {
            throw new IllegalStateException("Cannot publish a template version that is in state " + version.getState());
        }

        return eServiceTemplateVersionGateway.publishEServiceTemplateVersion(eServiceTemplate.getRef(), version.getRef());
    }

    public EServiceTemplateVersion prepareVersionForPublishing(
        PrepareEServiceTemplateForPublishingCommand command) {
        EServiceTemplate eServiceTemplate = command.eServiceTemplate();
        EServiceTemplateVersion version = command.version();
        String interfacePath = command.interfacePath();

        if (version.getState() == EServiceTemplateVersionState.PUBLISHED) return version;

        if (version.getState() != EServiceTemplateVersionState.DRAFT)
            throw new IllegalStateException("Cannot prepare a template version for publishing that is in state " + version.getState());

        if (version.getInterfaceDocument() == null) {
            String fixturePath = interfacePath == null
                ? (eServiceTemplate.getTechnology() == REST ? STANDARD_OPEN_API_PATH
                : STANDARD_WSDL_PATH)
                : interfacePath;
            eServiceTemplateVersionGateway.uploadInterface(eServiceTemplate.getRef(), version.getRef(), fixturePath);
        }
        if (eServiceTemplate.getRiskAnalyses().isEmpty() && EServiceMode.RECEIVE.equals(
            eServiceTemplate.getMode()
        )) {
            Tenant tenant = command.tenant() == null
                    ? authSession.getTenant()
                    : command.tenant();
            EServiceRiskAnalysis eServiceRiskAnalysis = command.eServiceRiskAnalysis() == null
                    ? eServiceRiskAnalysisUseCase.buildRiskAnalysis(tenant, true)
                    : command.eServiceRiskAnalysis();
            eServiceTemplateUseCase.uploadRiskAnalysis(eServiceTemplate, tenant.getTenantType(), eServiceRiskAnalysis);
        }
        return eServiceTemplateVersionGateway.getEServiceTemplateVersion(eServiceTemplate.getRef(), version.getRef());
    }

    public EServiceTemplateVersion updateDraftVersion(EServiceTemplate eServiceTemplate, EServiceTemplateVersion version, UpdateEServiceTemplateVersionCommand command) {
        return eServiceTemplateVersionGateway.updateDraftVersion(eServiceTemplate.getRef(), version.getRef(), command);
    }

    public EServiceTemplateVersion updateDraftVersion(EServiceTemplate eServiceTemplate, EServiceTemplateVersion version, Consumer<UpdateEServiceTemplateVersionCommand> config) {
        UpdateEServiceTemplateVersionCommand command = requestFactory.defaultUpdateTemplateVersionCommand();
        config.accept(command);

        return updateDraftVersion(eServiceTemplate, version, command);
    }

    public EServiceTemplateVersion uploadInterface(EServiceTemplate template, EServiceTemplateVersion version, String fixturePath) {
        eServiceTemplateVersionGateway.uploadInterface(template.getRef(), version.getRef(), fixturePath);
        return eServiceTemplateVersionGateway.getEServiceTemplateVersion(template.getRef(), version.getRef());
    }

    public void shouldFailToUploadInterface(EServiceTemplate template, EServiceTemplateVersion version, String fixturePath, SoapInterfaceUploadFailureReason reason) {
        eServiceTemplateVersionGateway.shouldFailToUploadInterface(template.getRef(), version.getRef(), fixturePath, reason);
    }

    public EServiceTemplateVersion publishEServiceTemplateVersion(EServiceTemplate template, EServiceTemplateVersion version) {
        eServiceTemplateVersionGateway.publishEServiceTemplateVersion(template.getRef(), version.getRef());
        return eServiceTemplateVersionGateway.getEServiceTemplateVersion(template.getRef(), version.getRef());
    }

    public void suspendEServiceTemplateVersion(EServiceTemplate template, EServiceTemplateVersion version) {
        eServiceTemplateVersionGateway.suspendVersion(template.getRef(), version.getRef());
    }

    public EServiceTemplateVersion getEServiceTemplateVersion(EServiceTemplate template, EServiceTemplateVersion version) {
        eServiceTemplateVersionGateway.getEServiceTemplateVersion(template.getRef(), version.getRef());
        return eServiceTemplateVersionGateway.getEServiceTemplateVersion(template.getRef(), version.getRef());
    }

    public EServiceTemplateInterface downloadInterface(EServiceTemplate template, EServiceTemplateVersion version) {
        return eServiceTemplateVersionGateway.downloadInterface(template.getRef(), version.getRef());
    }

    public void shouldHaveUnchangedInterface(EServiceTemplateVersion baseline) {
        EServiceTemplateInterface original = Objects.requireNonNull(
                baseline.getInterfaceDocument(), "La versione baseline non contiene un'interfaccia"
        );

        if (!original.hasDownloadedContent())
            throw new IllegalStateException("Il contenuto baseline dell'interfaccia non è stato scaricato");

        EServiceTemplateInterface current = eServiceTemplateVersionGateway.readCurrentInterface(
                original.getTemplateRef(), original.getVersionRef()
        ).orElseThrow(() -> new AssertionError("L'interfaccia del template non è più presente"));

        if (!original.getId().equals(current.getId()))
            throw new AssertionError("L'interfaccia del template è stata sostituita");

        if (!original.getMetadata().equals(current.getMetadata())
                || !Objects.equals(original.getTemplateRef(), current.getTemplateRef())
                || !Objects.equals(original.getVersionRef(), current.getVersionRef())) {
            throw new AssertionError("I metadati dell'interfaccia del template sono cambiati");
        }

        if (!java.util.Arrays.equals(original.getContent(), current.getContent()))
            throw new AssertionError("I byte dell'interfaccia del template sono cambiati");
    }

    public void attemptDraftVersionDescriptionUpdate(
            EServiceTemplate template, EServiceTemplateVersion version, String description
    ) {
        var command = requestFactory.defaultUpdateTemplateVersionCommand().description(description);
        eServiceTemplateVersionGateway.attemptDraftVersionUpdate(template.getRef(), version.getRef(), command);
    }

    public void attemptFileUpload(
            EServiceTemplate template,
            EServiceTemplateVersion version,
            String path,
            DocumentKind kind,
            String name
    ) {
        if (path == null || path.isBlank() || kind == null || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Template document fixture path, kind, and name must not be blank");
        }
        eServiceTemplateVersionGateway.attemptFileUpload(template.getRef(), version.getRef(), path, kind, name);
    }

    public EServiceTemplateVersion addDocument(
            EServiceTemplate template,
            EServiceTemplateVersion version,
            String path,
            String name
    ) {
        if (path == null || path.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Template document fixture path and name must not be blank");
        }
        return eServiceTemplateVersionGateway.addDocument(template.getRef(), version.getRef(), path, name);
    }

    public void attemptDocumentRename(
            EServiceTemplate template,
            EServiceTemplateVersion version,
            String documentName,
            String newName
    ) {
        List<Document> docs = version.getDocuments() != null ? version.getDocuments() : List.of();
        List<Document> matches = docs.stream()
                .filter(document -> documentName.equals(document.getPrettyName()))
                .toList();
        if (matches.size() != 1) {
            throw new IllegalStateException("Expected exactly one document named '" + documentName
                    + "' in template version " + version.getId() + ", found " + matches.size());
        }
        eServiceTemplateVersionGateway.attemptDocumentRename(
                template.getRef(), version.getRef(), matches.get(0).getId(), newName
        );
    }

    public void attemptMissingDocumentDownload(EServiceTemplate template, EServiceTemplateVersion version) {
        UUID missingDocumentId;
        do {
            missingDocumentId = UUID.randomUUID();
        } while (isPresentInVersion(version, missingDocumentId));
        eServiceTemplateVersionGateway.attemptDocumentDownload(template.getRef(), version.getRef(), missingDocumentId);
    }

    private static boolean isPresentInVersion(EServiceTemplateVersion version, UUID documentId) {
        if (version.getInterfaceDocument() != null && documentId.equals(version.getInterfaceDocument().getId())) {
            return true;
        }
        return version.getDocs() != null && version.getDocs().stream().anyMatch(doc -> documentId.equals(doc.id()));
    }
}
