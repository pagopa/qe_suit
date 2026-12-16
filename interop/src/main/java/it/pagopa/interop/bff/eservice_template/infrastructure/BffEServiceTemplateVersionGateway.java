package it.pagopa.interop.bff.eservice_template.infrastructure;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.interop.bff.eservice.infrastructure.BffSoapInterfaceProblemValidator;
import it.pagopa.interop.bff.eservice_template.application.BffUpdateEServiceTemplateVersionCommand;
import it.pagopa.interop.common.eservice.domain.SoapInterfaceUploadFailureReason;
import it.pagopa.interop.common.eservice_template.application.EServiceTemplateVersionGateway;
import it.pagopa.interop.common.eservice_template.application.command.UpdateEServiceTemplateVersionCommand;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplate;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplateInterface;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplateVersion;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplateVersionState;
import it.pagopa.interop.common.kernel.domain.*;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.DocumentKind;
import it.pagopa.interop.common.kernel.domain.EServiceTemplateRef;
import it.pagopa.interop.common.kernel.domain.EServiceTemplateVersionRef;
import it.pagopa.interop.generated.openapi.clients.bff.model.UpdateEServiceTemplateVersionDocumentSeed;
import it.pagopa.utils.FileUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BffEServiceTemplateVersionGateway implements EServiceTemplateVersionGateway {

    private final BffEServiceTemplateRestClient restClient;
    private final EntityStore entityStore;
    private final BffEServiceTemplateMappingService assembler;
    private final BffEServiceTemplateLifecycleRestClient lifecycleClient;

    @Override
    public void deleteDraftVersion(EServiceTemplateRef templateRef, EServiceTemplateVersionRef versionRef) {
        lifecycleClient.deleteDraftVersion(templateRef.id(), versionRef.versionId())
                .withPolling(PollingStrategy.UNTIL_SUCCESS).get();
        restClient.getEServiceTemplateVersion(templateRef.id(), versionRef.versionId())
                .withPolling(PollingStrategy.UNTIL_ERROR).assertStatusCode(404);
    }

    @Override
    public void suspendVersion(EServiceTemplateRef templateRef, EServiceTemplateVersionRef versionRef) {
        lifecycleClient.suspendVersion(templateRef.id(), versionRef.versionId())
                .withPolling(PollingStrategy.UNTIL_SUCCESS).get();
    }

    @Override
    public EServiceTemplateVersion getEServiceTemplateVersion(EServiceTemplateRef templateRef, EServiceTemplateVersionRef versionRef) {
        return restClient.getEServiceTemplateVersion(templateRef.id(), versionRef.versionId())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(versionDetails -> {
                    Optional<EServiceTemplate> maybeTemplate = entityStore.getById(templateRef.id(), EServiceTemplate.class);
                    return assembler.toEServiceTemplate(versionDetails, maybeTemplate.orElse(null));
                })
                .updateContext()
                .map(template -> {
                    EServiceTemplateVersion foundVersion = template.findVersion(versionRef.versionId());
                    if (foundVersion == null) {
                        throw new IllegalStateException("Template version not found after upsert");
                    }
                    return foundVersion;
                })
                .get();
    }

    @Override
    public EServiceTemplateVersion addVersion(EServiceTemplateRef templateRef) {
        return restClient.createVersion(templateRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(createdResource -> getEServiceTemplateVersion(templateRef, EServiceTemplateVersionRef.of(createdResource.getId())))
                .get();
    }

    @Override
    public EServiceTemplateVersion publishEServiceTemplateVersion(EServiceTemplateRef templateRef, EServiceTemplateVersionRef versionRef) {
        restClient.publishEServiceTemplateVersion(templateRef.id(), versionRef.versionId())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(ignored -> getEServiceTemplateVersion(templateRef, versionRef))
                .get();

        return PollingUtils.pollUntil(
                () -> getEServiceTemplateVersion(templateRef, versionRef),
                version -> version.getState() == EServiceTemplateVersionState.PUBLISHED
        );
    }

    @Override
    public EServiceTemplateVersion uploadInterface(EServiceTemplateRef templateRef, EServiceTemplateVersionRef versionRef, String fixturePath) {
        File document = FileUtils.loadClasspathResourceAsTempFile(fixturePath);
        EServiceTemplate eServiceTemplate = entityStore.getById(templateRef.id(), EServiceTemplate.class).orElse(null);
        Tenant producer = Tenant.fromOrganizationId(Objects.requireNonNull(eServiceTemplate).getCreatorId());
        String lastVersion = eServiceTemplate.getLastDraftVersion().getVersion();
        String prettyName = "Specifica API_" + Objects.requireNonNull(eServiceTemplate).getName() + "_" + producer.getName() +"_v" + lastVersion;
        var created = restClient.createEServiceTemplateDocument(
                        templateRef.id(), versionRef.versionId(), DocumentKind.INTERFACE.name(), prettyName, document
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();

        return PollingUtils.pollUntil(
                () -> getEServiceTemplateVersion(templateRef, versionRef),
                current -> Optional.ofNullable(current.getInterfaceDocument())
                        .map(metadata -> metadata.getId().equals(created.getId()))
                        .orElse(false),
                "EService template interface was not visible after upload"
        );
    }

    @Override
    public void shouldFailToUploadInterface(
            EServiceTemplateRef templateRef,
            EServiceTemplateVersionRef versionRef,
            String fixturePath,
            SoapInterfaceUploadFailureReason reason
    ) {
        File document = FileUtils.loadClasspathResourceAsTempFile(fixturePath);
        String prettyName = Path.of(fixturePath).getFileName().toString();
        var rawResponse = restClient.createEServiceTemplateDocument(
                        templateRef.id(), versionRef.versionId(), DocumentKind.INTERFACE.name(), prettyName, document
                )
                .withoutPolling()
                .assertStatusCode(400)
                .getRaw();
        BffSoapInterfaceProblemValidator.assertSoapInterfaceProblem(rawResponse, reason);
    }

    @Override
    public EServiceTemplateVersion addDocument(
            EServiceTemplateRef templateRef,
            EServiceTemplateVersionRef versionRef,
            String fixturePath,
            String documentName
    ) {
        File document = resolveTemplateFixtureFile(fixturePath);
        var created = restClient.createEServiceTemplateDocument(
                        templateRef.id(),
                        versionRef.versionId(),
                        DocumentKind.DOCUMENT.name(),
                        documentName,
                        document
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();

        return PollingUtils.pollUntil(
                () -> getEServiceTemplateVersion(templateRef, versionRef),
                current -> current.getDocs().stream().anyMatch(doc -> created.getId().equals(doc.id())),
                "EService template document was not visible after upload"
        );
    }

    @Override
    public void requestDocumentUpload(EServiceTemplateRef templateRef, EServiceTemplateVersionRef versionRef, String fixturePath) {
        File document = FileUtils.loadClasspathResourceAsTempFile(fixturePath);
        restClient.createEServiceTemplateDocument(templateRef.id(), versionRef.versionId(),
                DocumentKind.DOCUMENT.name(), Path.of(fixturePath).getFileName().toString(), document)
                .withoutPolling();
    }

    @Override
    public void attemptFileUpload(
            EServiceTemplateRef templateRef,
            EServiceTemplateVersionRef versionRef,
            String fixturePath,
            DocumentKind kind,
            String documentName
    ) {
        File document = resolveTemplateFixtureFile(fixturePath);
        restClient.createEServiceTemplateDocument(
                templateRef.id(),
                versionRef.versionId(),
                kind.name(),
                documentName,
                document
        ).withoutPolling();
    }

    @Override
    public void attemptDocumentRename(
            EServiceTemplateRef templateRef,
            EServiceTemplateVersionRef versionRef,
            UUID documentId,
            String newName
    ) {
        restClient.updateEServiceTemplateDocument(
                templateRef.id(),
                versionRef.versionId(),
                documentId,
                new UpdateEServiceTemplateVersionDocumentSeed().prettyName(newName)
        ).withoutPolling();
    }

    @Override
    public void attemptDocumentDownload(
            EServiceTemplateRef templateRef,
            EServiceTemplateVersionRef versionRef,
            UUID documentId
    ) {
        restClient.getEServiceTemplateDocumentById(
                templateRef.id(),
                versionRef.versionId(),
                documentId
        ).withoutPolling();
    }

    private static File resolveTemplateFixtureFile(String fixturePath) {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        if (classLoader == null) {
            classLoader = BffEServiceTemplateVersionGateway.class.getClassLoader();
        }
        for (String candidate : List.of(
                fixturePath,
                "assets/" + fixturePath,
                "assets/eservice-template/" + fixturePath,
                "assets/wsdl/" + fixturePath
        )) {
            String normalized = candidate.startsWith("/") ? candidate.substring(1) : candidate;
            if (classLoader.getResource(normalized) != null) {
                return FileUtils.loadClasspathResourceAsTempFile(normalized);
            }
        }
        throw new IllegalStateException("Risorsa non trovata nel classpath: " + fixturePath);
    }

    @Override
    public EServiceTemplateVersion updateDraftVersion(
            EServiceTemplateRef templateRef,
            EServiceTemplateVersionRef versionRef,
            UpdateEServiceTemplateVersionCommand command
    ) {
        if (!(command instanceof BffUpdateEServiceTemplateVersionCommand bffCommand))
            throw new IllegalArgumentException("Command must be an instance of " + BffUpdateEServiceTemplateVersionCommand.class.getSimpleName());

        return restClient.updateDraftVersion(templateRef.id(), versionRef.versionId(), bffCommand.getBffPayload())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(ignored -> getEServiceTemplateVersion(templateRef, versionRef))
                .get();
    }

    @Override
    public EServiceTemplateInterface downloadInterface(EServiceTemplateRef templateRef, EServiceTemplateVersionRef versionRef) {
        EServiceTemplateVersion templateVersion = getEServiceTemplateVersion(templateRef, versionRef);
        EServiceTemplateInterface metadata = Optional.ofNullable(templateVersion.getInterfaceDocument())
                .orElseThrow(() -> new IllegalStateException("La versione del template non ha un'interfaccia"));

        byte[] content = download(templateRef.id(), versionRef.versionId(), metadata.getId());

        EServiceTemplateInterface downloaded = metadata.withContent(content);
        EServiceTemplate enriched = replaceInterface(templateRef, versionRef, downloaded);
        entityStore.upsert(enriched);

        return downloaded;
    }

    @Override
    public Optional<EServiceTemplateInterface> readCurrentInterface(EServiceTemplateRef templateRef, EServiceTemplateVersionRef versionRef) {
        EServiceTemplateVersion templateVersion = getEServiceTemplateVersion(templateRef, versionRef);
        EServiceTemplateInterface metadata = Optional.ofNullable(templateVersion.getInterfaceDocument())
                .orElseThrow(() -> new IllegalStateException("La versione del template non ha un'interfaccia"));

        return Optional.of(metadata.withContent(
                download(templateRef.id(), versionRef.versionId(), metadata.getId())
        ));
    }

    private byte[] download(UUID templateId, UUID versionId, UUID documentId) {
        return restClient.getEServiceTemplateDocumentById(templateId, versionId, documentId)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
    }

    private EServiceTemplate replaceInterface(EServiceTemplateRef templateRef, EServiceTemplateVersionRef versionRef, EServiceTemplateInterface document) {
        EServiceTemplate template = this.entityStore.getById(templateRef.id(), EServiceTemplate.class)
                .orElseThrow(() -> new IllegalStateException("Template not found in entity store"));

        List<EServiceTemplateVersion> versions = template.getVersions().stream()
                .map(version -> version.getId().equals(versionRef.versionId())
                        ? version.toBuilder().interfaceDocument(document).build()
                        : version)
                .toList();

        return template.toBuilder().clearVersions().versions(versions).build();
    }

    @Override
    public boolean supports(@NonNull Channel delimiter) {
        return delimiter == Channel.BFF;
    }

    @Override
    public void attemptDraftVersionUpdate(EServiceTemplateRef templateRef, EServiceTemplateVersionRef versionRef,
                                         UpdateEServiceTemplateVersionCommand command) {
        if (!(command instanceof BffUpdateEServiceTemplateVersionCommand bffCommand))
            throw new IllegalArgumentException("Command must be an instance of " + BffUpdateEServiceTemplateVersionCommand.class.getSimpleName());

        restClient.updateDraftVersion(templateRef.id(), versionRef.versionId(), bffCommand.getBffPayload())
                .withoutPolling();
    }
}
