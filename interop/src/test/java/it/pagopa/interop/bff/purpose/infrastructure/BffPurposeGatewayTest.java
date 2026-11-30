package it.pagopa.interop.bff.purpose.infrastructure;

import io.restassured.builder.ResponseBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import it.pagopa.application.context.LastApiResponseStore;
import it.pagopa.infrastructure.context.InMemoryEntityStore;
import it.pagopa.infrastructure.context.InMemoryLastApiResponseStore;
import it.pagopa.interop.bff.purpose.application.BffPurposeCloneCommand;
import it.pagopa.infrastructure.template.action.TestChainFactory;
import it.pagopa.interop.common.kernel.domain.PurposeTemplateRef;
import it.pagopa.interop.common.purpose.application.PurposeCreateCommand;
import it.pagopa.interop.common.purpose.domain.Purpose;
import it.pagopa.interop.common.purpose.domain.PurposeVersion;
import it.pagopa.interop.common.purpose.domain.PurposeVersionState;
import it.pagopa.interop.generated.openapi.clients.bff.ApiClient;
import it.pagopa.interop.generated.openapi.clients.bff.api.PurposesApi;
import it.pagopa.interop.generated.openapi.clients.bff.model.PurposeFromTemplateSeed;
import it.pagopa.interop.generated.openapi.clients.bff.model.PurposeCloneSeed;
import it.pagopa.interop.generated.openapi.clients.bff.model.PurposeVersionSeed;
import it.pagopa.interop.generated.openapi.clients.bff.model.PatchReversePurposeUpdateContent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class BffPurposeGatewayTest {
    private final InMemoryEntityStore store = new InMemoryEntityStore();
    private final ApiClient apiClient = mock(ApiClient.class);
    private final PurposesApi api = mock(PurposesApi.class);
    private final PurposesApi.CreatePurposeVersionOper create = mock(PurposesApi.CreatePurposeVersionOper.class);
    private final PurposesApi.CreatePurposeFromTemplateOper createFromTemplate =
            mock(PurposesApi.CreatePurposeFromTemplateOper.class);
    private final PurposesApi.ArchivePurposeVersionOper archiveVersion =
            mock(PurposesApi.ArchivePurposeVersionOper.class);
    private final PurposesApi.GetPurposeOper read = mock(PurposesApi.GetPurposeOper.class);
    private final PurposesApi.PatchUpdateReversePurposeOper patchReversePurpose =
            mock(PurposesApi.PatchUpdateReversePurposeOper.class);
    private final BffPurposeMapper mapper = mock(BffPurposeMapper.class);
    private final BffPurposeCommandFactory commandFactory = mock(BffPurposeCommandFactory.class);
    private final UUID newVersionId = UUID.randomUUID();
    private final PurposeVersion active = PurposeVersion.builder().id(UUID.randomUUID())
            .createdAt(Instant.EPOCH).purposeVersionState(PurposeVersionState.ACTIVE).dailyCalls(10).build();
    private final Purpose original = Purpose.builder().id(UUID.randomUUID()).version(active).build();
    private final Purpose updated = original.toBuilder().version(active.toBuilder().id(newVersionId)
            .purposeVersionState(PurposeVersionState.WAITING_FOR_APPROVAL).dailyCalls(51).build()).build();
    private BffPurposeGateway gateway;

    @BeforeEach
    void setUp() {
        when(apiClient.purposes()).thenReturn(api);
        when(api.createPurposeVersion()).thenReturn(create);
        when(create.purposeIdPath(original.getId())).thenReturn(create);
        when(create.body(any())).thenReturn(create);
        when(api.createPurposeFromTemplate()).thenReturn(createFromTemplate);
        when(createFromTemplate.body(any())).thenReturn(createFromTemplate);
        when(api.archivePurposeVersion()).thenReturn(archiveVersion);
        when(archiveVersion.purposeIdPath(original.getId())).thenReturn(archiveVersion);
        when(archiveVersion.versionIdPath(active.getId())).thenReturn(archiveVersion);
        when(archiveVersion.reqSpec(any())).thenReturn(archiveVersion);
        when(api.getPurpose()).thenReturn(read);
        when(read.purposeIdPath(original.getId())).thenReturn(read);
        when(api.patchUpdateReversePurpose()).thenReturn(patchReversePurpose);
        when(patchReversePurpose.purposeIdPath(original.getId())).thenReturn(patchReversePurpose);
        when(patchReversePurpose.body(any())).thenReturn(patchReversePurpose);
        gateway = new BffPurposeGateway(
                new BffPurposeRestClient(new TestChainFactory(mock(LastApiResponseStore.class), store), apiClient),
                mapper, commandFactory, mock(LastApiResponseStore.class));
        store.upsert("purpose", original);
    }

    @Test
    void createsTheVersionOnceAndWaitsForItsExactIdBeforeRefreshingTheAliasedContext() {
        when(create.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(response(200, "{\"purposeId\":\"" + original.getId()
                    + "\",\"versionId\":\"" + newVersionId + "\"}"));
        });
        when(read.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(response(200, "{}"));
        });
        Purpose unrelatedWaiting = original.toBuilder().version(updated.getLastWaitingForApprovalVersion().toBuilder()
                .id(UUID.randomUUID()).build()).build();
        when(mapper.toPurpose(any())).thenReturn(unrelatedWaiting, updated);

        assertThat(gateway.updatePurposeDailyCalls(original.getRef(), 51)).isSameAs(updated);

        verify(create).purposeIdPath(original.getId());
        verify(create).body(new PurposeVersionSeed().dailyCalls(51));
        verify(create).execute(any());
        verify(read, times(2)).execute(any());
        assertThat(store.getByAliasOrThrow("purpose", Purpose.class)).isSameAs(updated);
        assertThat(updated.getLastActiveVersion()).isSameAs(active);
    }

    @Test
    void patchesReversePurposeMetadataAndRefreshesTheAliasedContext() {
        Purpose renamed = original.toBuilder().title("new title").description("new description").build();
        when(patchReversePurpose.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(response(200, "{\"id\":\"" + original.getId() + "\"}"));
        });
        when(read.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(response(200, "{}"));
        });
        when(mapper.toPurpose(any())).thenReturn(renamed);

        assertThat(gateway.updateReversePurposeMetadata(
                original.getRef(), "new title", "new description", false, "fee exemption", 123))
                .isSameAs(renamed);

        verify(api).patchUpdateReversePurpose();
        verify(patchReversePurpose).purposeIdPath(original.getId());
        verify(patchReversePurpose).body(
                new PatchReversePurposeUpdateContent().title("new title").description("new description")
                        .isFreeOfCharge(false).freeOfChargeReason("fee exemption").dailyCalls(123));
        verify(patchReversePurpose).execute(any());
        verify(read).execute(any());
        assertThat(store.getByAliasOrThrow("purpose", Purpose.class)).isSameAs(renamed);
    }

    @Test
    void createsPurposeFromTemplateWithTheConfiguredCommandAndRefreshesContext() {
        PurposeTemplateRef templateRef = PurposeTemplateRef.of(UUID.randomUUID());
        PurposeCreateCommand command = mock(PurposeCreateCommand.class);
        PurposeFromTemplateSeed payload = new PurposeFromTemplateSeed()
                .title("purpose title")
                .dailyCalls(51)
                .eserviceId(UUID.randomUUID())
                .consumerId(UUID.randomUUID());

        when(createFromTemplate.purposeTemplateIdPath(templateRef.id())).thenReturn(createFromTemplate);
        when(commandFactory.creationFromTemplateRequest(command, templateRef)).thenReturn(payload);
        when(createFromTemplate.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(response(201, "{\"id\":\"" + original.getId() + "\"}"));
        });
        when(read.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(response(200, "{}"));
        });
        when(mapper.toPurpose(any())).thenReturn(original);

        assertThat(gateway.createPurposeFromTemplate(templateRef, command)).isSameAs(original);

        verify(commandFactory).creationFromTemplateRequest(command, templateRef);
        verify(createFromTemplate).purposeTemplateIdPath(templateRef.id());
        verify(createFromTemplate).body(payload);
        verify(createFromTemplate).execute(any());
        verify(read).execute(any());
        assertThat(store.getByAliasOrThrow("purpose", Purpose.class)).isSameAs(original);
    }

    @Test
    void archivesTheRequestedVersionAndRefreshesTheAliasedContext() {
        Purpose archived = original.toBuilder().clearVersions().version(active.toBuilder()
                .purposeVersionState(PurposeVersionState.ARCHIVED).build()).build();
        when(archiveVersion.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(response(200, "{}"));
        });
        when(read.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(response(200, "{}"));
        });
        when(mapper.toPurpose(any())).thenReturn(archived);

        assertThat(gateway.archivePurpose(original.getRef(), active.getRef())).isSameAs(archived);

        verify(archiveVersion).purposeIdPath(original.getId());
        verify(archiveVersion).versionIdPath(active.getId());
        verify(archiveVersion).reqSpec(any());
        verify(archiveVersion).execute(any());
        verify(read).execute(any());
        assertThat(store.getByAliasOrThrow("purpose", Purpose.class)).isSameAs(archived);
    }

    private Response response(int status, String body) {
        return new ResponseBuilder().setStatusCode(status).setContentType(ContentType.JSON).setBody(body).build();
    }

    @Test
    void attemptsCloningOnceAndPreservesTheErrorResponseAndExistingContext() {
        var clone = mock(PurposesApi.ClonePurposeOper.class, RETURNS_SELF);
        var responses = new InMemoryLastApiResponseStore();
        var payload = new PurposeCloneSeed()
                .eserviceId(UUID.randomUUID());
        var command = new BffPurposeCloneCommand(payload);
        var lastApiResponseStore = mock(LastApiResponseStore.class);
        var adapter = new BffPurposeGateway(
                new BffPurposeRestClient(new TestChainFactory(responses, store), apiClient),
                mapper, commandFactory, lastApiResponseStore);
        when(api.clonePurpose()).thenReturn(clone);
        when(clone.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(response(409, "{\"userMessage\":\"Duplicate title\"}"));
        });

        adapter.attemptPurposeCloning(original.getRef(), command);

        verify(api).clonePurpose();
        verify(clone).purposeIdPath(original.getId());
        verify(clone).body(payload);
        verify(clone).execute(any());
        verify(api, never()).getPurpose();
        verifyNoInteractions(mapper);
        assertThat(responses.getLastResponse().getStatusCode()).isEqualTo(409);
        assertThat(responses.getLastResponse().getRawContent()).contains("Duplicate title");
        assertThat(store.getByAliasOrThrow("purpose", Purpose.class)).isSameAs(original);
    }

    @Test
    void attemptsRiskAnalysisAnswerUpdateOnceAndPreservesTheErrorForTheThen() {
        var update = mock(PurposesApi.UpdatePurposeOper.class, RETURNS_SELF);
        var responses = new InMemoryLastApiResponseStore();
        var payload = new it.pagopa.interop.generated.openapi.clients.bff.model.PurposeUpdateContent();
        var adapter = new BffPurposeGateway(
                new BffPurposeRestClient(new TestChainFactory(responses, store), apiClient),
                mapper, commandFactory, responses);
        String answer = "Reason https://example.org";
        when(commandFactory.updateRequestWithRiskAnalysisFreeTextAnswer(answer)).thenReturn(payload);
        when(api.updatePurpose()).thenReturn(update);
        when(update.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(response(400, "{\"userMessage\":\"Remove the link\"}"));
        });

        adapter.attemptUpdateWithRiskAnalysisFreeTextAnswer(original.getRef(), answer);

        verify(update).purposeIdPath(original.getId());
        verify(update).body(payload);
        verify(update).execute(any());
        verify(api, never()).getPurpose();
        verify(api, never()).editRiskAnalysisForm();
        verifyNoInteractions(mapper);
        assertThat(responses.getLastResponse().getStatusCode()).isEqualTo(400);
        assertThat(responses.getLastResponse().getRawContent()).contains("Remove the link");
        assertThat(store.getByAliasOrThrow("purpose", Purpose.class)).isSameAs(original);
    }
}
