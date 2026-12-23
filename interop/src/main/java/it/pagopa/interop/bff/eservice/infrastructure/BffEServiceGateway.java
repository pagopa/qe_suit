package it.pagopa.interop.bff.eservice.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import it.pagopa.application.context.EntityStore;
import it.pagopa.application.context.LastApiResponseStore;
import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.infrastructure.fuzzing.PersonalDataSample;
import it.pagopa.infrastructure.template.action.ResponseFinalizer;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.interop.bff.eservice.application.BffEServiceCreationCommand;
import it.pagopa.interop.bff.eservice.application.BffEServiceUpdateCommand;
import it.pagopa.interop.common.eservice.application.EServiceGateway;
import it.pagopa.interop.common.eservice.application.command.EServiceCreationCommand;
import it.pagopa.interop.common.eservice.application.command.EServiceUpdateCommand;
import it.pagopa.interop.common.eservice.domain.*;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.EServiceDescriptorRef;
import it.pagopa.interop.common.kernel.domain.EServiceRef;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceArchivingSeed;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.generated.openapi.clients.bff.model.*;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactProducerDescriptor;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceArchivingSeed;
import it.pagopa.interop.generated.openapi.clients.bff.model.FileResource;
import it.pagopa.interop.generated.openapi.clients.bff.model.PresignedUrl;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerEService;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerEServiceDescriptor;
import it.pagopa.interop.generated.openapi.clients.bff.model.ProducerEServices;
import it.pagopa.utils.FileUtils;
import it.pagopa.utils.RandomUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.instancio.Instancio;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;
import java.util.*;
import java.util.stream.Stream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;

@Service
@RequiredArgsConstructor
public class BffEServiceGateway implements EServiceGateway {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final Duration ABSENCE_WINDOW = Duration.ofSeconds(5);
    private static final Duration ABSENCE_POLL_INTERVAL = Duration.ofSeconds(1);

    private final BffEServiceRestClient restClient;
    private final BffEServiceDescriptorGateway descriptorGateway;
    private final EntityStore entityStore;
    private final BffEServiceMapper mapper;
    private final LastApiResponseStore lastApiResponseStore;
    private final BffEServiceRequestFactory requestFactory;

    @Override
    public EService createEService(EServiceCreationCommand command) {
        if (!(command instanceof BffEServiceCreationCommand bffCommand))
            throw new IllegalArgumentException("Command must be an instance of BffEServiceCreationCommand");

        return restClient.createEService(bffCommand.getBffCreationPayload())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(createdEServiceDescriptor -> {
                    final EServiceRef eServiceRef = EServiceRef.of(createdEServiceDescriptor.getId());
                    final EServiceDescriptorRef descriptorRef = EServiceDescriptorRef.of(createdEServiceDescriptor.getDescriptorId());

                    final EServiceDescriptor createdDescriptor = descriptorGateway.getEServiceDescriptor(eServiceRef, descriptorRef);
                    final EService savedEService = getEService(eServiceRef);
                    savedEService.upsertDescriptor(createdDescriptor);

                    return savedEService;
                })
                .updateContext(command.getAlias())
                .get();
    }

    @Override
    public void tryUpdateEServiceMetadata(EServiceRef eServiceRef, EServiceUpdateCommand command) {
        if (!(command instanceof BffEServiceUpdateCommand bffCommand))
            throw new IllegalArgumentException("Command must be an instance of BffEServiceUpdateCommand");
        restClient.updateEServiceMetadata(eServiceRef.id(), bffCommand.getBffUpdatePayload()).withoutPolling();
    }

    @Override
    public void tryUpdateDraftDescription(EServiceRef eServiceRef, EServiceDescriptorRef descriptorRef, String description) {
        throw new UnsupportedOperationException("Draft description attempt is not supported on the BFF channel; use the metadata update");
    }

    @Override
    public void shouldRejectLastOperationForPersonalData(EServicePersonalDataField field, EServicePersonalDataCategory category) {
        var response = lastApiResponseStore.getLastResponse();
        assertThat(response).as("Response of the e-service operation under test").isNotNull();
        BffPersonalDataProblemValidator.assertClassified(response, field, category);
    }

    @Override
    public void updateEServiceMetadata(EServiceRef eServiceRef, EServiceUpdateCommand command) {
        if (!(command instanceof BffEServiceUpdateCommand bffCommand))
            throw new IllegalArgumentException("Command must be an instance of BffEServiceUpdateCommand");

        restClient.updateEServiceMetadata(eServiceRef.id(), bffCommand.getBffUpdatePayload())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();

        PollingUtils.pollUntil(
                () -> getEService(eServiceRef),
                eService -> matchesUpdate(eService, bffCommand),
                "I metadati aggiornati dell'e-service " + eServiceRef.id() + " non sono diventati visibili"
        );
    }

    @Override
    public void shouldFailToUpdateEServiceMetadata(EServiceUpdateFailureReason reason) {
        var expected = switch (reason) {
            case INVALID_DATA, NOT_ALLOWED -> 400;
            case CONFLICT, OUT_OF_DRAFT_OPERATION_FIELD -> 409;
            case UNAUTHORIZED -> 403;
            default -> throw new UnsupportedOperationException("Unsupported EServiceUpdateFailureReason: " + reason);
        };
        var actual = lastApiResponseStore.getLastResponse().getStatusCode();
        assertThat(actual).isEqualTo(expected);
    }

    @Override
    public void deleteEService(EService eService) {
        restClient.deleteEService(eService.getId())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
    }

    @Override
    public EService getEService(EServiceRef eServiceRef) {
        return restClient.readEService(eServiceRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(eServiceDetails -> {
                    Optional<EService> maybeEService = entityStore.getById(eServiceRef.id(), EService.class);
                    return mapper.toEServicePreservingDescriptors(eServiceDetails, maybeEService.orElse(null));
                })
                .updateContext()
                .get();
    }

    @Override
    public void archiveEService(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        restClient.scheduleArchiveEservice(eServiceRef.id(), archivingSeed(gracePeriodDays))
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
    }

    @Override
    public void tryToArchiveEService(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        EServiceArchivingSeed payload = archivingSeed(gracePeriodDays);
        restClient.scheduleArchiveEservice(eServiceRef.id(), payload)
                .withoutPolling()
                .get();
    }

    @Override
    public void requestEServiceArchiving(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        var response = restClient.submitDelegatedEServiceArchiving(eServiceRef.id(), archivingSeed(gracePeriodDays))
                .withoutPolling().getRaw();
        if (!response.isSuccess()) {
            String status = response instanceof ApiResponse apiResponse
                    ? Integer.toString(apiResponse.getStatusCode()) : "unknown";
            throw new IllegalStateException("Delegated archiving request for e-service "
                    + eServiceRef.id() + " failed (HTTP " + status + ")");
        }
    }

    @Override
    public void submitDelegatedEServiceArchiving(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        restClient.submitDelegatedEServiceArchiving(eServiceRef.id(), archivingSeed(gracePeriodDays))
                .withoutPolling()
                .assertStatusCode(204)
                .get();
    }

    @Override
    public void approveDelegatedEServiceArchiving(EServiceRef eServiceRef) {
        // Submission writes an event; approval reads the asynchronously updated read model.
        // Poll the read-only endpoint as owner, not the non-idempotent approval POST.
        PollingUtils.pollUntil(
                () -> restClient.readEService(eServiceRef.id()).withoutPolling().assertStatusCode(200).get(),
                details -> {
                    var request = details.getDelegatedArchivingRequest();
                    return request != null && request.getDescriptorId() == null
                            && request.getAcceptedAt() == null && request.getRejectedAt() == null;
                },
                "Pending whole e-service archiving request not visible for " + eServiceRef.id()
        );
        restClient.approveDelegatedEServiceArchiving(eServiceRef.id())
                .withoutPolling()
                .assertStatusCode(204)
                .get();
    }

    private EServiceArchivingSeed archivingSeed(GracePeriodDays gracePeriodDays) {
        return Instancio.of(EServiceArchivingSeed.class)
                .set(field(EServiceArchivingSeed::getGracePeriodDays), it.pagopa.interop.generated.openapi.clients.bff.model.GracePeriodDays.fromValue(gracePeriodDays.getDays()))
                .set(field(EServiceArchivingSeed::getArchivingReason), RandomUtils.randomAlphanumericName("archiving-reason"))
                .create();
    }

    @Override
    public void cloneEService(EServiceRef eServiceRef, EServiceDescriptorRef descriptorRef) {
        restClient.cloneEService(eServiceRef.id(), descriptorRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(createdEServiceDescriptor -> {
                    final EServiceRef clonedEServiceRef = EServiceRef.of(createdEServiceDescriptor.getId());
                    final EServiceDescriptorRef clonedDescriptorRef = EServiceDescriptorRef.of(createdEServiceDescriptor.getDescriptorId());

                    final EServiceDescriptor createdDescriptor = descriptorGateway.getEServiceDescriptor(clonedEServiceRef, clonedDescriptorRef);
                    final EService clonedEService = getEService(clonedEServiceRef);
                    clonedEService.upsertDescriptor(createdDescriptor);

                    return clonedEService;
                })
                .updateContext()
                .get();
    }

    @Override
    public void shouldFailToArchiveEService(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays, EServiceArchivingFailureReason reason) {
        throw new UnsupportedOperationException("Verification of EService archiving rejection is not supported on the BFF channel");
    }

    @Override
    public void shouldFailToRequestEServiceArchiving(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays, EServiceArchivingFailureReason reason) {
        throw new UnsupportedOperationException("Verification of delegated EService archiving request rejection is not supported on the BFF channel");
    }

    @Override
    public void shouldFailToImportSOAPEService(
            String eserviceName,
            String wsdlResourcePath,
            SoapInterfaceUploadFailureReason reason
    ) {
        byte[] zipBytes = buildSoapImportZip(eserviceName, wsdlResourcePath);
        var rawResponse = uploadAndImport(eserviceName + ".zip", zipBytes).assertStatusCode(400).getRaw();
        BffSoapInterfaceProblemValidator.assertSoapInterfaceProblem(rawResponse, reason);
    }

    @Override
    public String tryImportEServiceWithPersonalData(TenantRef producer, EServicePersonalDataField field,
                                                    EServicePersonalDataCategory category) {
        String neutralName = RandomUtils.randomAlphanumericName("e-service-IMPORTED", 15);
        String sample = PersonalDataSample.valueOf(category.name()).uniqueValue();
        String importedName = field == EServicePersonalDataField.NAME ? sample : neutralName;
        byte[] archive = buildPersonalDataImportZip(neutralName, field, sample);
        var response = (ApiResponse) uploadAndImport(neutralName + ".zip", archive).getRaw();
        if (response.is2xxSuccessful()) {
            var created = response.as(CreatedEServiceDescriptor.class);
            entityStore.upsert(EService.builder()
                    .id(Objects.requireNonNull(created.getId(), "Import succeeded without an e-service ID"))
                    .producerId(producer.id().toString())
                    .descriptors(List.of())
                    .build());
        }
        return importedName;
    }

    private ResponseFinalizer<CreatedEServiceDescriptor> uploadAndImport(
            String zipFileName, byte[] zipBytes) {
        PresignedUrl presignedUrl = restClient.getImportEservicePresignedUrl(zipFileName)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
        // DEV. NOTE 10/12/2026: timeout allargato poiché spesso si riscontrava timeout
        // durante le esecuzioni in parallelo
        restClient.uploadToPresignedUrl(presignedUrl.getUrl(), zipBytes)
                .withPolling(PollingStrategy.UNTIL_SUCCESS, Duration.ofSeconds(90), Duration.ofSeconds(1))
                .get();
        FileResource fileResource = new FileResource().filename(zipFileName).url(presignedUrl.getUrl());
        return restClient.importEService(fileResource).withoutPolling();
    }

    @Override
    public void assertEServiceHasNoInterface(String eserviceName) {
        ProducerEServices producerEServices = restClient.getProducerEServices(eserviceName)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
        List<ProducerEService> matchingEServices = producerEServices.getResults().stream()
                .filter(eService -> eserviceName.equals(eService.getName()))
                .toList();
        for (ProducerEService eService : matchingEServices) {
            Stream.of(eService.getDraftDescriptor(), eService.getActiveDescriptor())
                    .filter(Objects::nonNull)
                    .map(CompactProducerDescriptor::getId)
                    .distinct()
                    .forEach(descriptorId -> {
                        ProducerEServiceDescriptor descriptor = restClient.readDescriptor(eService.getId(), descriptorId)
                                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                                .get();
                        assertThat(descriptor.getInterface())
                                .as("L'e-service importato '%s' (descriptor %s) non deve avere alcun file di interfaccia associato",
                                        eserviceName, descriptorId)
                                .isNull();
                    });
        }
    }

    @Override
    public void assertEServiceNotAmongProducerEServices(String eserviceName) {
        assertEServiceNotAmongProducerEServices(eserviceName, ABSENCE_WINDOW, ABSENCE_POLL_INTERVAL);
    }

    // The producer list is served by an asynchronously updated read model: an e-service wrongly persisted
    // may become searchable only after a delay, so absence must hold on fresh scans across the whole window.
    void assertEServiceNotAmongProducerEServices(String eserviceName, Duration window, Duration interval) {
        long observations = window.toMillis() / interval.toMillis();
        for (long i = 0; i <= observations; i++) {
            if (i > 0) {
                sleep(interval);
            }
            assertThat(scanProducerEServiceNames(eserviceName))
                    .as("L'e-service '%s' non deve essere presente tra gli e-service dell'erogatore (osservazione %s di %s)",
                            eserviceName, i + 1, observations + 1)
                    .doesNotContain(eserviceName);
        }
    }

    private List<String> scanProducerEServiceNames(String eserviceName) {
        final int limit = 50;
        // Personal-data samples may contain characters such as '@' that the search might not match;
        // query by the unique alphanumeric suffix and compare the full name.
        String[] tokens = eserviceName.trim().split("\\s+");
        String query = tokens[tokens.length - 1];
        List<String> foundNames = new ArrayList<>();
        int offset = 0;
        int total;
        do {
            ProducerEServices page = restClient.getProducerEServices(query, offset, limit)
                    .withPolling(PollingStrategy.UNTIL_SUCCESS)
                    .get();
            page.getResults().forEach(eService -> foundNames.add(eService.getName()));
            total = page.getPagination().getTotalCount();
            offset += limit;
        } while (offset < total);
        return foundNames;
    }

    private static void sleep(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while observing the producer e-services", e);
        }
    }

    private byte[] buildSoapImportZip(String eserviceName, String wsdlResourcePath) {
        String wsdlFileName = Path.of(wsdlResourcePath).getFileName().toString();
        Map<String, Object> descriptor = new LinkedHashMap<>();
        descriptor.put("description", "Descrizione valida della versione e-service SOAP");
        descriptor.put("interface", Map.of("prettyName", "Interfaccia WSDL SOAP", "path", wsdlFileName));
        descriptor.put("docs", List.of());
        descriptor.put("audience", List.of("QA"));
        descriptor.put("voucherLifespan", 60);
        descriptor.put("dailyCallsPerConsumer", 10);
        descriptor.put("dailyCallsTotal", 100);
        descriptor.put("agreementApprovalPolicy", "AUTOMATIC");
        Map<String, Object> configuration = new LinkedHashMap<>();
        configuration.put("name", eserviceName);
        configuration.put("description", "Descrizione valida per importazione e-service SOAP");
        configuration.put("technology", "SOAP");
        configuration.put("mode", "DELIVER");
        configuration.put("descriptor", descriptor);
        configuration.put("riskAnalysis", List.of());
        return buildImportZip(configuration, Map.of(wsdlFileName, wsdlResourcePath));
    }

    static byte[] buildPersonalDataImportZip(String neutralName, EServicePersonalDataField field, String sample) {
        try (InputStream template = openAsset("assets/eservice-import/configuration.json")) {
            ObjectNode configuration = OBJECT_MAPPER.readValue(template, ObjectNode.class);
            configuration.put("name", neutralName);
            configuration.put(field.property(), sample);
            Map<String, String> assets = new LinkedHashMap<>();
            assets.put("origin-interface.yaml", "assets/origin-interface.yaml");
            assets.put("documents/pdf-4mb.pdf", "assets/allegato-a.pdf");
            return buildImportZip(configuration, assets);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to load the e-service import template", e);
        }
    }

    private static InputStream openAsset(String path) throws IOException {
        InputStream asset = BffEServiceGateway.class.getClassLoader().getResourceAsStream(path);
        if (asset == null) {
            throw new IOException("Missing e-service import asset: " + path);
        }
        return asset;
    }

    private static byte[] buildImportZip(Object configuration, Map<String, String> assets) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos)) {
            zos.putNextEntry(new ZipEntry("configuration.json"));
            zos.write(OBJECT_MAPPER.writeValueAsBytes(configuration));
            zos.closeEntry();
            for (var entry : assets.entrySet()) {
                zos.putNextEntry(new ZipEntry(entry.getKey()));
                try (InputStream asset = openAsset(entry.getValue())) {
                    asset.transferTo(zos);
                }
                zos.closeEntry();
            }
            zos.finish();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to build the e-service import ZIP", e);
        }
    }

    @Override
    public void openEServiceCreation() {
        throw new UnsupportedOperationException("Opening EService creation is not supported on the BFF channel");
    }

    @Override
    public void openDraftEServiceGeneralData(EService eService) {
        throw new UnsupportedOperationException("Opening draft EService editing is not supported on the BFF channel");
    }

    @Override
    public void shouldFailToUpdateDraftEServiceDescription(String description, EServiceUpdateFailureReason reason) {
        throw new UnsupportedOperationException("Attempting draft EService description update is not supported on the BFF channel");
    }

    @Override
    public void shouldFailToUpdateDraftEServiceName(String name, EServiceUpdateFailureReason reason) {
        throw new UnsupportedOperationException("Attempting draft EService name update is not supported on the BFF channel");
    }

    @Override
    public void shouldFailToCreateEService(EServiceCreationCommand command, EServiceCreationFailureReason reason) {
        if (!(command instanceof BffEServiceCreationCommand bffCommand))
            throw new IllegalArgumentException("Command must be an instance of BffEServiceCreationCommand");
        restClient.createEService(bffCommand.getBffCreationPayload()).withoutPolling();
    }

    @Override
    public boolean supports(Channel delimiter) {
        return delimiter == Channel.BFF;
    }

    private static boolean matchesUpdate(EService actual, BffEServiceUpdateCommand command) {
        var requested = command.getBffUpdatePayload();
        return isApplied(actual.getName(), requested.getName())
                && isApplied(actual.getDescription(), requested.getDescription())
                && isApplied(
                actual.getTechnology() == null ? null : actual.getTechnology().getValue(),
                requested.getTechnology() == null ? null : requested.getTechnology().getValue()
        )
                && isApplied(
                actual.getMode() == null ? null : actual.getMode().getValue(),
                requested.getMode() == null ? null : requested.getMode().getValue()
        )
                && isApplied(actual.getIsSignalHubEnabled(), requested.getIsSignalHubEnabled())
                && isApplied(actual.getIsConsumerDelegable(), requested.getIsConsumerDelegable())
                && isApplied(actual.getIsClientAccessDelegable(), requested.getIsClientAccessDelegable())
                && isApplied(actual.getPersonalData(), requested.getPersonalData())
                && isApplied(actual.getAsyncExchange(), requested.getAsyncExchange());
    }

    private static <T> boolean isApplied(T actual, T requested) {
        return requested == null || Objects.equals(actual, requested);
    }

    @Override
    public void attemptProducerEServiceDetailsRead(EServiceRef eServiceRef) {
        restClient.readEService(eServiceRef.id()).withoutPolling();
    }

    @Override
    public void attemptNameUpdate(EServiceRef eServiceRef, String name) {
        restClient.updateName(eServiceRef.id(), requestFactory.updateNameRequest().name(name)).withoutPolling();
    }

    @Override
    public void attemptDelegatedArchivingRequest(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        restClient.submitDelegatedEServiceArchiving(eServiceRef.id(), requestFactory.archivingRequest(gracePeriodDays))
                .withoutPolling();
    }

    @Override
    public void submitDelegatedArchivingRequest(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays) {
        restClient.submitDelegatedEServiceArchiving(eServiceRef.id(), requestFactory.archivingRequest(gracePeriodDays))
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
    }

    @Override
    public void attemptCancelDelegatedArchivingRequest(EServiceRef eServiceRef) {
        restClient.cancelDelegatedEServiceArchiving(eServiceRef.id()).withoutPolling();
    }

    @Override
    public void attemptEServiceDeletion(EServiceRef eServiceRef) {
        restClient.deleteEService(eServiceRef.id()).withoutPolling();
    }

    @Override
    public void attemptDelegationFlagsUpdate(EServiceRef eServiceRef) {
        restClient.updateEServiceDelegationFlags(eServiceRef.id(), requestFactory.delegationFlagsUpdateRequest())
                .withoutPolling();
    }

    @Override
    public void attemptSignalHubUpdate(EServiceRef eServiceRef) {
        restClient.updateEServiceSignalHubFlag(eServiceRef.id(), requestFactory.signalHubUpdateRequest())
                .withoutPolling();
    }

    @Override
    public void attemptPersonalDataFlagUpdate(EServiceRef eServiceRef) {
        restClient.updateEServicePersonalDataFlag(eServiceRef.id(), requestFactory.personalDataFlagUpdateRequest())
                .withoutPolling();
    }

    @Override
    public void attemptInstanceUpgrade(EServiceRef eServiceRef) {
        restClient.upgradeEServiceInstance(eServiceRef.id()).withoutPolling();
    }

    @Override
    public void attemptDescriptionUpdate(EServiceRef eServiceRef, String description) {
        restClient.updateDescription(eServiceRef.id(), requestFactory.updateDescriptionRequest().description(description))
                .withoutPolling();
    }

    @Override
    public void attemptPartialNameUpdate(EServiceRef eServiceRef, String name) {
        restClient.partialUpdateEService(eServiceRef.id(), requestFactory.partialNameUpdateRequest(name)).withoutPolling();
    }

    @Override
    public void attemptEServiceImportFromFile(String filePath) {
        File zipFile = resolveImportFixtureFile(filePath);
        String zipFileName = Path.of(filePath).getFileName().toString();
        byte[] zipBytes;
        try {
            zipBytes = Files.readAllBytes(zipFile.toPath());
        } catch (IOException e) {
            throw new UncheckedIOException("Errore nella lettura del file ZIP di importazione E-Service: " + filePath, e);
        }
        PresignedUrl presignedUrl = restClient.getImportEservicePresignedUrl(zipFileName)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
        restClient.uploadToPresignedUrl(presignedUrl.getUrl(), zipBytes)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
        FileResource fileResource = new FileResource().filename(zipFileName).url(presignedUrl.getUrl());
        restClient.importEService(fileResource).withoutPolling();
    }

    private static File resolveImportFixtureFile(String fixturePath) {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        if (classLoader == null) {
            classLoader = BffEServiceGateway.class.getClassLoader();
        }
        for (String candidate : List.of(fixturePath, "assets/" + fixturePath, "assets/eservice/" + fixturePath)) {
            String normalized = candidate.startsWith("/") ? candidate.substring(1) : candidate;
            if (classLoader.getResource(normalized) != null) {
                return FileUtils.loadClasspathResourceAsTempFile(normalized);
            }
        }
        throw new IllegalStateException("Risorsa non trovata nel classpath: " + fixturePath);
    }

    @Override
    public void attemptGeneralDataUpdateWithName(EServiceRef eServiceRef, String name) {
        restClient.updateEService(eServiceRef.id(), requestFactory.updateRequest().name(name)).withoutPolling();
    }
}
