package it.pagopa.interop.m2m.v3.infrastructure.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import io.restassured.filter.Filter;
import it.pagopa.application.TestKind;
import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.infrastructure.http.restassured.AcceptLanguageFilter;
import it.pagopa.application.context.TestContext;
import it.pagopa.infrastructure.http.restassured.TestPolicyFilterResolver;
import it.pagopa.interop.common.client.domain.Client;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.generated.openapi.clients.m2m.v3.ApiClient;
import it.pagopa.interop.generated.openapi.clients.m2m.v3.model.EServiceNameUpdateSeed;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.kernel.security.AccessToken;
import it.pagopa.kernel.security.DPoPProof;
import it.pagopa.kernel.security.DPoPProofService;
import it.pagopa.kernel.security.TokenType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.test.util.ReflectionTestUtils;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.time.Instant;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class M2Mv3AuthenticatedRequestFactoryTest {
    @Test
    @SuppressWarnings("unchecked")
    void obtainsANewTokenForEachRequest() throws Exception {
        ObjectProvider<TestContext> testContextProvider = mock(ObjectProvider.class);
        ObjectProvider<AuthSession> sessionProvider = mock(ObjectProvider.class);
        var testContext = mock(TestContext.class);
        var session = mock(AuthSession.class);
        var tokenProvider = mock(M2Mv3AccessTokenProvider.class);
        var client = Client.builder().build();
        var token = new M2Mv3AccessTokenContext(client, new AccessToken("token", TokenType.DPOP, 60),
                mock(KeyPair.class), Instant.now().plusSeconds(60));
        when(testContextProvider.getObject()).thenReturn(testContext);
        when(sessionProvider.getObject()).thenReturn(session);
        when(testContext.getCurrentTestKind()).thenReturn(TestKind.FLOW);
        when(session.getActor()).thenReturn(client);
        when(tokenProvider.create(client)).thenReturn(token);
        Filter filter = mock(Filter.class);
        ObjectProvider<CurrentChannel<Channel>> channelProvider = mock(ObjectProvider.class);
        CurrentChannel<Channel> channel = mock(CurrentChannel.class);
        when(channelProvider.getObject()).thenReturn(channel);
        when(channel.getCurrentLanguage()).thenReturn(Locale.ENGLISH);
        var factory = new M2Mv3AuthenticatedRequestFactory(testContextProvider, sessionProvider,
                new TestPolicyFilterResolver(filter, filter), tokenProvider, mock(DPoPProofService.class),
                channelProvider);
        ReflectionTestUtils.setField(factory, "basePath", "http://localhost");
        var first = (io.restassured.specification.FilterableRequestSpecification) factory.create().build();
        factory.create();
        var filters = first.getDefinedFilters();
        assertEquals(4, filters.size());
        assertInstanceOf(AcceptLanguageFilter.class, filters.get(0));
        assertInstanceOf(it.pagopa.infrastructure.http.restassured.DPoPAuthenticationFilter.class, filters.get(1));
        assertSame(filter, filters.get(2));
        assertInstanceOf(it.pagopa.infrastructure.http.restassured.HttpLoggingFilter.class, filters.get(3));
        var responseSpec = mock(io.restassured.specification.FilterableResponseSpecification.class);
        var context = mock(io.restassured.filter.FilterContext.class);
        filters.get(0).filter(first, responseSpec, context);
        assertEquals("en", first.getHeaders().getValue("Accept-Language"));
        verify(tokenProvider, times(2)).create(client);
        verify(session, times(2)).getActor();
        verifyNoMoreInteractions(session);
    }

    @Test
    @SuppressWarnings("unchecked")
    void sendsMergePatchBodiesAsUtf8() throws Exception {
        ObjectProvider<TestContext> testContextProvider = mock(ObjectProvider.class);
        ObjectProvider<AuthSession> sessionProvider = mock(ObjectProvider.class);
        var testContext = mock(TestContext.class);
        var session = mock(AuthSession.class);
        var tokenProvider = mock(M2Mv3AccessTokenProvider.class);
        var proofService = mock(DPoPProofService.class);
        var proof = mock(DPoPProof.class);
        var client = Client.builder().build();
        var token = new M2Mv3AccessTokenContext(client, new AccessToken("token", TokenType.DPOP, 60),
                mock(KeyPair.class), Instant.now().plusSeconds(60));
        when(testContextProvider.getObject()).thenReturn(testContext);
        when(sessionProvider.getObject()).thenReturn(session);
        when(testContext.getCurrentTestKind()).thenReturn(TestKind.FLOW);
        when(session.getActor()).thenReturn(client);
        when(tokenProvider.create(client)).thenReturn(token);
        when(proof.getJwt()).thenReturn("proof");
        when(proofService.buildDPoPProof(any(), any(), any(), any())).thenReturn(proof);
        ObjectProvider<CurrentChannel<Channel>> channelProvider = mock(ObjectProvider.class);
        CurrentChannel<Channel> channel = mock(CurrentChannel.class);
        when(channelProvider.getObject()).thenReturn(channel);
        when(channel.getCurrentLanguage()).thenReturn(Locale.ENGLISH);
        Filter passThrough = (request, response, context) -> context.next(request, response);

        List<String> contentTypes = new CopyOnWriteArrayList<>();
        List<byte[]> bodies = new CopyOnWriteArrayList<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                contentTypes.add(exchange.getRequestHeaders().getFirst("Content-Type"));
                bodies.add(exchange.getRequestBody().readAllBytes());
                exchange.sendResponseHeaders(204, -1);
            }
        });
        server.start();
        try {
            var factory = new M2Mv3AuthenticatedRequestFactory(testContextProvider, sessionProvider,
                    new TestPolicyFilterResolver(passThrough, passThrough), tokenProvider, proofService,
                    channelProvider);
            ReflectionTestUtils.setField(factory, "basePath", "http://127.0.0.1:" + server.getAddress().getPort());
            var apiClient = ApiClient.api(ApiClient.Config.apiConfig().reqSpecSupplier(factory::create));
            String name = "Servizio caffè";

            apiClient.eservices().updatePublishedEServiceName()
                    .eserviceIdPath(UUID.randomUUID())
                    .body(new EServiceNameUpdateSeed().name(name))
                    .execute(Function.identity());

            assertThat(contentTypes).singleElement().asString()
                    .isEqualToIgnoringCase("application/merge-patch+json; charset=UTF-8");
            assertThat(new ObjectMapper().readTree(new String(bodies.get(0), StandardCharsets.UTF_8)).path("name").asText())
                    .isEqualTo(name);
        } finally {
            server.stop(0);
        }
    }
}
