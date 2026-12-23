package it.pagopa.interop.bff.eservice.infrastructure;

import io.restassured.builder.ResponseBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import it.pagopa.application.context.EntityStore;
import it.pagopa.application.context.LastApiResponseStore;
import it.pagopa.infrastructure.template.action.TestChainFactory;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.kernel.domain.EServiceRef;
import it.pagopa.interop.generated.openapi.clients.bff.ApiClient;
import it.pagopa.interop.generated.openapi.clients.bff.api.EservicesApi;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceArchivingSeed;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static io.restassured.http.Method.POST;
import static org.mockito.Mockito.*;

class BffEServiceArchivingTransportTest {
    @Test
    void submitsADelegatedArchivingRequestForTheWholeService() {
        var apiClient = mock(ApiClient.class);
        var api = mock(EservicesApi.class);
        var operation = mock(EservicesApi.SubmitDelegatedEServiceArchivingOper.class);
        var ref = EServiceRef.of(UUID.randomUUID());
        when(apiClient.eservices()).thenReturn(api);
        when(api.submitDelegatedEServiceArchiving()).thenReturn(operation);
        when(operation.eServiceIdPath(ref.id())).thenReturn(operation);
        when(operation.body(any())).thenReturn(operation);
        when(operation.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(new ResponseBuilder().setStatusCode(204).build());
        });
        var entities = mock(EntityStore.class);
        var lastApiResponseStore = mock(LastApiResponseStore.class);
        var restClient = new BffEServiceRestClient(
                new TestChainFactory(lastApiResponseStore, entities), apiClient);
        var gateway = new BffEServiceGateway(restClient, mock(BffEServiceDescriptorGateway.class),
                entities, mock(BffEServiceMapper.class), lastApiResponseStore, new BffEServiceRequestFactory());

        gateway.requestEServiceArchiving(ref, GracePeriodDays.NUMBER_60);

        var payload = ArgumentCaptor.forClass(EServiceArchivingSeed.class);
        verify(operation).eServiceIdPath(ref.id());
        verify(operation).body(payload.capture());
        assertThat(payload.getValue().getGracePeriodDays().getValue()).isEqualTo(60);
        assertThat(payload.getValue().getArchivingReason()).hasSizeBetween(10, 250);
        assertThat(EservicesApi.SubmitDelegatedEServiceArchivingOper.REQ_METHOD).isEqualTo(POST);
        assertThat(EservicesApi.SubmitDelegatedEServiceArchivingOper.REQ_URI)
                .isEqualTo("/eservices/{eServiceId}/submitDelegatedArchiving");
        verify(api, never()).scheduleArchiveEservice();
        verify(api, never()).submitDelegatedDescriptorArchiving();
        verify(operation, times(1)).execute(any());
        verifyNoInteractions(entities);
    }

    @Test
    void reportsRejectedDelegatedArchivingRequestsWithoutRetrying() {
        var apiClient = mock(ApiClient.class);
        var api = mock(EservicesApi.class);
        var operation = mock(EservicesApi.SubmitDelegatedEServiceArchivingOper.class);
        var ref = EServiceRef.of(UUID.randomUUID());
        when(apiClient.eservices()).thenReturn(api);
        when(api.submitDelegatedEServiceArchiving()).thenReturn(operation);
        when(operation.eServiceIdPath(ref.id())).thenReturn(operation);
        when(operation.body(any())).thenReturn(operation);
        when(operation.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(new ResponseBuilder().setStatusCode(403).build());
        });
        var entities = mock(EntityStore.class);
        var lastResponse = mock(LastApiResponseStore.class);
        var gateway = new BffEServiceGateway(
                new BffEServiceRestClient(new TestChainFactory(lastResponse, entities), apiClient),
                mock(BffEServiceDescriptorGateway.class), entities, mock(BffEServiceMapper.class), lastResponse,
                new BffEServiceRequestFactory());

        assertThatThrownBy(() -> gateway.requestEServiceArchiving(ref, GracePeriodDays.NUMBER_60))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining(ref.id().toString()).hasMessageContaining("403");
        verify(operation, times(1)).execute(any());
        verifyNoInteractions(entities);
    }

    @Test
    void archivesTheWholeServiceThroughItsOwnEndpointNotTheDescriptorEndpoint() {
        var apiClient = mock(ApiClient.class);
        var api = mock(EservicesApi.class);
        var operation = mock(EservicesApi.ScheduleArchiveEserviceOper.class);
        var ref = EServiceRef.of(UUID.randomUUID());
        when(apiClient.eservices()).thenReturn(api);
        when(api.scheduleArchiveEservice()).thenReturn(operation);
        when(operation.eServiceIdPath(ref.id())).thenReturn(operation);
        when(operation.body(any())).thenReturn(operation);
        when(operation.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(new ResponseBuilder().setStatusCode(204).build());
        });
        var entities = mock(EntityStore.class);
        var lastApiResponseStore = mock(LastApiResponseStore.class);
        var restClient = new BffEServiceRestClient(
                new TestChainFactory(lastApiResponseStore, entities), apiClient);
        var gateway = new BffEServiceGateway(restClient, mock(BffEServiceDescriptorGateway.class),
                entities, mock(BffEServiceMapper.class), lastApiResponseStore, new BffEServiceRequestFactory());

        gateway.tryToArchiveEService(ref, GracePeriodDays.NUMBER_60);

        var payload = ArgumentCaptor.forClass(EServiceArchivingSeed.class);
        verify(operation).body(payload.capture());
        assertThat(payload.getValue().getGracePeriodDays().getValue()).isEqualTo(60);
        assertThat(payload.getValue().getArchivingReason()).isNotBlank();
        assertThat(EservicesApi.ScheduleArchiveEserviceOper.REQ_URI).isEqualTo("/eservices/{eServiceId}/scheduleArchive");
        verify(api, never()).scheduleArchiveEserviceDescriptor();
        verify(operation, times(1)).execute(any());
    }

    @Test
    void submitsAndApprovesDelegatedArchivingThroughTheDedicatedEndpoints() {
        var apiClient = mock(ApiClient.class);
        var api = mock(EservicesApi.class);
        var submit = mock(EservicesApi.SubmitDelegatedEServiceArchivingOper.class);
        var approve = mock(EservicesApi.ApproveDelegatedEServiceArchivingOper.class);
        var details = mock(EservicesApi.GetProducerEServiceDetailsOper.class);
        var ref = EServiceRef.of(UUID.randomUUID());
        when(apiClient.eservices()).thenReturn(api);
        when(api.submitDelegatedEServiceArchiving()).thenReturn(submit);
        when(submit.eServiceIdPath(ref.id())).thenReturn(submit);
        when(submit.body(any())).thenReturn(submit);
        when(submit.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(new ResponseBuilder().setStatusCode(204).build());
        });
        when(api.getProducerEServiceDetails()).thenReturn(details);
        when(details.eserviceIdPath(ref.id())).thenReturn(details);
        var reads = new java.util.concurrent.atomic.AtomicInteger();
        when(details.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            String pending = reads.incrementAndGet() == 1 ? "" : """
                    ,"delegatedArchivingRequest":{
                      "requesterId":"%s","requestedAt":"2026-12-10T09:00:00Z",
                      "gracePeriodDays":60,"archivingReason":"test"
                    }
                    """.formatted(UUID.randomUUID());
            String body = """
                    {"id":"%s","name":"test","description":"test",
                     "technology":"REST","mode":"DELIVER","riskAnalysis":[]%s}
                    """.formatted(ref.id(), pending);
            return handler.apply(new ResponseBuilder().setStatusCode(200)
                    .setContentType(ContentType.JSON).setBody(body).build());
        });
        when(api.approveDelegatedEServiceArchiving()).thenReturn(approve);
        when(approve.eServiceIdPath(ref.id())).thenReturn(approve);
        when(approve.reqSpec(any())).thenReturn(approve);
        when(approve.execute(any())).thenAnswer(invocation -> {
            Function<Response, Response> handler = invocation.getArgument(0);
            return handler.apply(new ResponseBuilder().setStatusCode(204).build());
        });
        var entities = mock(EntityStore.class);
        var lastApiResponseStore = mock(LastApiResponseStore.class);
        var restClient = new BffEServiceRestClient(
                new TestChainFactory(lastApiResponseStore, entities), apiClient);
        var gateway = new BffEServiceGateway(restClient, mock(BffEServiceDescriptorGateway.class),
                entities, mock(BffEServiceMapper.class), lastApiResponseStore, mock(BffEServiceRequestFactory.class));

        gateway.submitDelegatedEServiceArchiving(ref, GracePeriodDays.NUMBER_60);
        gateway.approveDelegatedEServiceArchiving(ref);

        var payload = ArgumentCaptor.forClass(EServiceArchivingSeed.class);
        verify(submit).body(payload.capture());
        assertThat(payload.getValue().getGracePeriodDays().getValue()).isEqualTo(60);
        assertThat(payload.getValue().getArchivingReason()).isNotBlank();
        var order = inOrder(submit, details, approve);
        order.verify(submit).execute(any());
        order.verify(details, times(2)).execute(any());
        order.verify(approve).reqSpec(any());
        order.verify(approve).execute(any());
        assertThat(EservicesApi.SubmitDelegatedEServiceArchivingOper.REQ_URI)
                .isEqualTo("/eservices/{eServiceId}/submitDelegatedArchiving");
        assertThat(EservicesApi.ApproveDelegatedEServiceArchivingOper.REQ_URI)
                .isEqualTo("/eservices/{eServiceId}/approveDelegatedArchiving");
        verify(api, never()).scheduleArchiveEservice();
        verify(api, never()).scheduleArchiveEserviceDescriptor();
        verify(submit, times(1)).execute(any());
        verify(approve, times(1)).execute(any());
    }
}
