package it.pagopa.interop.bff.eservice.infrastructure;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.interop.common.eservice.domain.*;
import it.pagopa.interop.common.kernel.domain.DocumentKind;
import it.pagopa.interop.common.kernel.domain.EServiceDescriptorRef;
import it.pagopa.interop.common.kernel.domain.EServiceRef;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerEServiceDescriptor;
import it.pagopa.utils.FileUtils;
import it.pagopa.utils.async.DelayUtils;
import it.pagopa.utils.async.PollingUtils;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class BffEServiceDescriptorInterfaceGateway {
    private final BffEServiceRestClient restClient;
    private final EntityStore entityStore;
    private final BffEServiceDescriptorMapper mapper;
    private final BffEServiceRequestFactory requestFactory;

    public EServiceDescriptor configureSOAP(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, List<SoapAddressConfiguration> addresses) {
        restClient.addEServiceTemplateInstanceInterfaceSoap(
                        serviceRef.id(), descriptorRef.id(), BffEServiceInterfacePayloadFactory.soapPayload(addresses)
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();

        return PollingUtils.pollUntil(
                () -> readAndUpdate(serviceRef, descriptorRef),
                descriptor -> descriptor.getInterfaceDocument() != null
        );
    }

    public EServiceDescriptor configureREST(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, RestInterfaceConfiguration configuration) {
        restClient.addEServiceTemplateInstanceInterfaceRest(
                        serviceRef.id(), descriptorRef.id(), BffEServiceInterfacePayloadFactory.restPayload(configuration)
                )
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();

        return PollingUtils.pollUntil(
                () -> readAndUpdate(serviceRef, descriptorRef),
                descriptor -> descriptor.getInterfaceDocument() != null
        );
    }

    public void shouldFailToConfigureSOAP(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, List<SoapAddressConfiguration> addresses, EServiceTemplateSOAPInterfaceFailureReason reason) {
        int expectedStatus = switch (reason) {
            case URL_COUNT_MISMATCH -> 409;
            case URL_NOT_ALLOWED, INVALID_INTERFACE_DATA -> 400;
        };

        restClient.addEServiceTemplateInstanceInterfaceSoap(
                        serviceRef.id(), descriptorRef.id(), BffEServiceInterfacePayloadFactory.soapPayload(addresses)
                )
                .withoutPolling()
                .assertStatusCode(expectedStatus);
    }

    public EServiceDescriptor downloadInterface(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        EService existing = entityStore.getById(serviceRef.id(), EService.class).orElse(null);
        ProducerEServiceDescriptor response = readDescriptor(serviceRef, descriptorRef);
        EService aggregate = mapper.toEServiceWithUpsert(response, existing);
        EServiceDescriptor metadata = aggregate.findDescriptor(descriptorRef.id());
        if (metadata == null || metadata.getInterfaceDocument() == null) {
            throw new IllegalStateException("Descriptor does not contain a root interface document");
        }
        EServiceDescriptor enriched = metadata.toBuilder()
                .interfaceDocument(metadata.getInterfaceDocument().withContent(
                        download(serviceRef, descriptorRef, metadata.getInterfaceDocument().getId())
                ))
                .build();
        aggregate.upsertDescriptor(enriched);
        entityStore.upsert(aggregate);
        return enriched;
    }

    public Optional<EServiceDescriptorInterface> readSnapshot(
            EServiceRef serviceRef,
            EServiceDescriptorRef descriptorRef
    ) {
        EServiceDescriptor descriptor = readDescriptorWithoutContext(serviceRef, descriptorRef);
        if (descriptor.getInterfaceDocument() == null) return Optional.empty();
        EServiceDescriptorInterface metadata = descriptor.getInterfaceDocument();
        return Optional.of(metadata.withContent(download(serviceRef, descriptorRef, metadata.getId())));
    }

    public Optional<EServiceDescriptorInterface> readSnapshotAfterDelay(
            EServiceRef serviceRef,
            EServiceDescriptorRef descriptorRef
    ) {
        DelayUtils.waitForSeconds(15);
        return readSnapshot(serviceRef, descriptorRef);
    }

    public EServiceDescriptor linkDocument(
            EServiceRef serviceRef,
            EServiceDescriptorRef descriptorRef,
            String path,
            DocumentKind kind,
            @Nullable String name
    ) {
        File document = FileUtils.loadClasspathResourceAsTempFile(path);
        String fileName;
//        fileName = Objects.requireNonNullElseGet(name, () -> RandomUtils.randomAlphanumericName("interface") + ".yaml");
        EService eService = entityStore.getById(serviceRef.id(), EService.class).orElse(null);
        EServiceDescriptor eServiceDescriptor = Objects.requireNonNull(eService).findDescriptor(descriptorRef.id());
        Tenant producer = Tenant.fromOrganizationId(UUID.fromString(Objects.requireNonNull(eService).getProducerId()));
        String separator = "_";
        fileName = kind == DocumentKind.DOCUMENT
                ? Objects.requireNonNullElseGet(name,
                        () -> it.pagopa.utils.RandomUtils.randomAlphanumericName("interface") + ".yaml")
                : "Specifica API" + separator + eService.getName() + separator + producer.getName()
                        + separator + "v" + Objects.requireNonNull(eServiceDescriptor).getVersion();
        DelayUtils.waitForSeconds(1);
        return restClient.addDocument(serviceRef.id(), descriptorRef.id(), kind.name(), fileName, document)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(created -> kind == DocumentKind.DOCUMENT
                        ? PollingUtils.pollUntil(
                                () -> readAndUpdate(serviceRef, descriptorRef),
                                descriptor -> descriptor.getDocs().stream()
                                        .anyMatch(doc -> doc.getId().equals(created.getId()))
                        )
                        : readAndUpdate(serviceRef, descriptorRef))
                .get();
    }

    public void shouldFailToUploadInterface(
            EServiceRef serviceRef,
            EServiceDescriptorRef descriptorRef,
            String interfaceResourcePath,
            SoapInterfaceUploadFailureReason reason
    ) {
        File document = FileUtils.loadClasspathResourceAsTempFile(interfaceResourcePath);
        String fileName = Path.of(interfaceResourcePath).getFileName().toString();
        var rawResponse = restClient.addDocument(
                        serviceRef.id(), descriptorRef.id(), DocumentKind.INTERFACE.name(), fileName, document
                )
                .withoutPolling()
                .assertStatusCode(400)
                .getRaw();
        BffSoapInterfaceProblemValidator.assertSoapInterfaceProblem(rawResponse, reason);
    }

    private EServiceDescriptor readAndUpdate(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        EService existing = entityStore.getById(serviceRef.id(), EService.class).orElse(null);
        EService aggregate = mapper.toEServiceWithUpsert(readDescriptor(serviceRef, descriptorRef), existing);
        entityStore.upsert(aggregate);
        return aggregate.findDescriptor(descriptorRef.id());
    }

    private ProducerEServiceDescriptor readDescriptor(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        return restClient.readDescriptor(serviceRef.id(), descriptorRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
    }

    private EServiceDescriptor readDescriptorWithoutContext(
            EServiceRef serviceRef,
            EServiceDescriptorRef descriptorRef
    ) {
        EServiceDescriptor descriptor = mapper.toEServiceDescriptor(readDescriptor(serviceRef, descriptorRef));
        EServiceDescriptorInterface document = descriptor.getInterfaceDocument();
        if (document == null) return descriptor;
        return descriptor.toBuilder().interfaceDocument(new EServiceDescriptorInterface(
                document.getMetadata(), serviceRef, descriptorRef, null
        )).build();
    }

    private byte[] download(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, UUID documentId) {
        return restClient.getEServiceDocumentById(serviceRef.id(), descriptorRef.id(), documentId)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
    }

    public void attemptValidDocumentUpload(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef) {
        attemptDocumentUpload(serviceRef, descriptorRef,
                "assets/eservice-template/openapi3-riferimenti.json", "Allegato di test");
    }

    public void attemptDocumentUpload(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, String path, String name) {
        attemptFileUpload(serviceRef, descriptorRef, path, DocumentKind.DOCUMENT, name);
    }

    public void attemptFileUpload(
            EServiceRef serviceRef,
            EServiceDescriptorRef descriptorRef,
            String path,
            DocumentKind kind,
            String name
    ) {
        File document = resolveDocumentFixtureFile(path);
        restClient.addDocument(serviceRef.id(), descriptorRef.id(), kind.name(), name, document)
                .withoutPolling();
    }

    public void attemptDocumentRename(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, UUID documentId, String newName) {
        restClient.updateDocument(serviceRef.id(), descriptorRef.id(), documentId,
                requestFactory.documentRenameRequest(newName)).withoutPolling();
    }

    public void attemptDocumentDeletion(EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, UUID documentId) {
        restClient.deleteDocument(serviceRef.id(), descriptorRef.id(), documentId).withoutPolling();
    }

    public void attemptConfigureSOAP(
            EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, List<SoapAddressConfiguration> addresses
    ) {
        restClient.addEServiceTemplateInstanceInterfaceSoap(
                serviceRef.id(), descriptorRef.id(), BffEServiceInterfacePayloadFactory.soapPayload(addresses)
        ).withoutPolling();
    }

    public void attemptConfigureREST(
            EServiceRef serviceRef, EServiceDescriptorRef descriptorRef, RestInterfaceConfiguration configuration
    ) {
        restClient.addEServiceTemplateInstanceInterfaceRest(
                serviceRef.id(), descriptorRef.id(), BffEServiceInterfacePayloadFactory.restPayload(configuration)
        ).withoutPolling();
    }

    private static File resolveDocumentFixtureFile(String fixturePath) {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        if (classLoader == null) {
            classLoader = BffEServiceDescriptorInterfaceGateway.class.getClassLoader();
        }
        for (String candidate : List.of(
                fixturePath,
                "assets/" + fixturePath,
                "assets/eservice/" + fixturePath,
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
}
