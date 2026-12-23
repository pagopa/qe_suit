package it.pagopa.send.suite.contract.stream;

import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.HttpContractStages.PathParamsStage;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.generated.openapi.clients.stream.ApiClient;
import it.pagopa.send.generated.openapi.clients.stream.model.StreamCreationRequestV30;
import it.pagopa.send.generated.openapi.clients.stream.model.StreamMetadataResponseV30;
import it.pagopa.send.generated.openapi.clients.stream.model.StreamRequestV30;
import it.pagopa.send.stream.infrastructure.StreamCreatedTracker;
import it.pagopa.send.stream.infrastructure.StreamRequestFactory;
import it.pagopa.send.stream.infrastructure.config.StreamApiContractConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static it.pagopa.send.stream.infrastructure.config.StreamApiContractConfig.DEFAULT_SUCCESS_STATUS_CODE;
import static it.pagopa.send.stream.infrastructure.config.StreamApiContractConfig.REMOVE_SUCCESS_STATUS_CODE;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;

/**
 * Contract test (fuzzing) delle API B2B pn-stream v3.0 ({@code pn-stream-api-external.yaml}).
 * <p>
 * Checklist delle operazioni coperte:
 * <ol>
 *   <li>{@code createEventStreamV30}   POST   /streams                            payload            200</li>
 *   <li>{@code listEventStreamsV30}    GET    /streams                            baseline           200</li>
 *   <li>{@code retrieveEventStreamV30} GET    /streams/{streamId}                 pathParams         200</li>
 *   <li>{@code updateEventStreamV30}   PUT    /streams/{streamId}                 payload+pathParams 200</li>
 *   <li>{@code removeEventStreamV30}   DELETE /streams/{streamId}                 pathParams         204</li>
 *   <li>{@code disableEventStreamV30}  POST   /streams/{streamId}/action/disable  pathParams         200</li>
 *   <li>{@code consumeEventStreamV30}  GET    /streams/{streamId}/events          pathParams         200</li>
 * </ol>
 * Fuori scope: {@code GET /status} (healthcheck) e il fuzz della query {@code lastEventId}.
 * <p>
 * Ogni factory apre con un caso {@code [baseline]} che invoca l'operazione con una richiesta valida e
 * ne verifica lo status di successo documentato: il planner di contratto genera solo mutazioni, quindi
 * senza baseline il successo non sarebbe coperto (e {@code listEventStreamsV30}, senza scope da
 * mutare, non invierebbe alcuna richiesta).
 * <p>
 * Ogni caso che richiede uno {@code streamId} usa uno stream nuovo creato direttamente via
 * {@link ApiClient}. Lo spec ammette al massimo 10 stream attivi per PA: prima di ogni creazione si
 * rimuovono gli stream di test di questa esecuzione (token di run nel titolo, vedi
 * {@link StreamRequestFactory}, o tracciati da {@link StreamCreatedTracker}) e i residui scaduti di
 * run interrotte; gli stream di run concorrenti sulla stessa PA non vengono toccati.
 * {@link ResourceLock} serializza la classe solo nella JVM corrente ({@code @Execution} e' vietata sui
 * ContractTest da {@code ArchitectureRulesTest}); a inizio/fine classe si rimuovono i residui. Il purge
 * tenta tutte le rimozioni e segnala solo alla fine quelle fallite.
 * <p>
 * I supplier di payload/pathParams girano prima dell'autenticazione del caso: gli helper di fixture
 * impostano quindi da se' l'utenza in sessione.
 * <p>
 * Aspettative derivate dallo spec, da confermare al primo run annotando qui gli scostamenti.
 */
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, StreamApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ResourceLock("pn-stream-active-streams")
public class StreamContractTest {

    private static final UserAlias OWNER = UserAlias.COMUNE_1;

    private static final List<TargetExpression<StreamCreationRequestV30>> CREATION_NULLABLE_FIELDS = List.of(
            StreamCreationRequestV30::getFilterValues,
            StreamCreationRequestV30::getWaitForAccepted,
            StreamCreationRequestV30::getCommunicationType
    );

    /** {@code waitForAccepted} non e' modificabile in update: resta all'aspettativa di policy. */
    private static final List<TargetExpression<StreamRequestV30>> UPDATE_NULLABLE_FIELDS = List.of(
            StreamRequestV30::getFilterValues
    );

    private final ApiClient apiClient;
    private final SendHttpContractValidator httpContractValidator;
    private final SendHttpContractValidator createHttpContractValidator;
    private final SendHttpContractValidator removeHttpContractValidator;
    private final StreamRequestFactory requestFactory;
    private final StreamCreatedTracker createdTracker;
    private final CurrentUserSession currentUserSession;
    private final UserProvider userProvider;

    public StreamContractTest(
            @Qualifier("streamApiClient") ApiClient apiClient,
            @Qualifier("streamHttpContractValidator") SendHttpContractValidator httpContractValidator,
            @Qualifier("streamCreateHttpContractValidator") SendHttpContractValidator createHttpContractValidator,
            @Qualifier("streamRemoveHttpContractValidator") SendHttpContractValidator removeHttpContractValidator,
            StreamRequestFactory requestFactory,
            StreamCreatedTracker createdTracker,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        this.apiClient = apiClient;
        this.httpContractValidator = httpContractValidator;
        this.createHttpContractValidator = createHttpContractValidator;
        this.removeHttpContractValidator = removeHttpContractValidator;
        this.requestFactory = requestFactory;
        this.createdTracker = createdTracker;
        this.currentUserSession = currentUserSession;
        this.userProvider = userProvider;
    }

    @BeforeAll
    void purgeLeftoversFromPreviousRuns() {
        purgeTestStreams();
    }

    @AfterAll
    void purgeCreatedStreams() {
        purgeTestStreams();
    }

    @TestFactory
    Stream<DynamicTest> createEventStream() {
        DynamicTest baseline = baselineCase(DEFAULT_SUCCESS_STATUS_CODE, () -> {
            purgeTestStreams();
            Consumer<Response> expectation = createdTracker.tracking(expectSuccess());
            apiClient.streams().createEventStreamV30()
                    .body(requestFactory.creationRequest())
                    .execute(response -> {
                        expectation.accept(response);
                        return response;
                    });
        });
        return Stream.concat(Stream.of(baseline), createHttpContractValidator
                .as(OWNER)
                .apiCall(() -> apiClient.streams().createEventStreamV30())
                .payload(() -> {
                    purgeTestStreams();
                    return requestFactory.creationRequest();
                })
                .targets(FuzzScenario.REPLACED_WITH_NULL, createdTracker.tracking(expectSuccess()), CREATION_NULLABLE_FIELDS)
                .targets(FuzzScenario.REPLACED_WITH_URL_INJECTION, createdTracker.tracking(expectSuccess()),
                        List.of(StreamCreationRequestV30::getTitle))
                .tests());
    }

    @TestFactory
    Stream<DynamicTest> listEventStreams() {
        return Stream.of(baselineCase(DEFAULT_SUCCESS_STATUS_CODE, () -> {
            currentUserSession.setUser(userProvider.resolve(OWNER));
            apiClient.streams().listEventStreamsV30()
                    .execute(r -> r.then().statusCode(DEFAULT_SUCCESS_STATUS_CODE));
        }));
    }

    @TestFactory
    Stream<DynamicTest> retrieveEventStream() {
        DynamicTest baseline = baselineCase(DEFAULT_SUCCESS_STATUS_CODE, () -> {
            UUID streamId = freshStreamId();
            apiClient.streams().retrieveEventStreamV30()
                    .streamIdPath(streamId)
                    .execute(r -> r.then().statusCode(DEFAULT_SUCCESS_STATUS_CODE));
        });
        return withStreamIdExpectations(baseline, httpContractValidator
                .as(OWNER)
                .apiCall(() -> apiClient.streams().retrieveEventStreamV30())
                .pathParams(this::freshStreamPathParams));
    }

    @TestFactory
    Stream<DynamicTest> updateEventStream() {
        DynamicTest baseline = baselineCase(DEFAULT_SUCCESS_STATUS_CODE, () -> {
            UUID streamId = freshStreamId();
            apiClient.streams().updateEventStreamV30()
                    .streamIdPath(streamId)
                    .body(requestFactory.updateRequest())
                    .execute(r -> r.then().statusCode(DEFAULT_SUCCESS_STATUS_CODE));
        });
        return withStreamIdExpectations(baseline, httpContractValidator
                .as(OWNER)
                .apiCall(() -> apiClient.streams().updateEventStreamV30())
                .payload(requestFactory::updateRequest)
                .targets(FuzzScenario.REPLACED_WITH_NULL, expectSuccess(), UPDATE_NULLABLE_FIELDS)
                .targets(FuzzScenario.REPLACED_WITH_URL_INJECTION, expectSuccess(), List.of(StreamRequestV30::getTitle))
                .pathParams(this::freshStreamPathParams));
    }

    @TestFactory
    Stream<DynamicTest> removeEventStream() {
        DynamicTest baseline = baselineCase(REMOVE_SUCCESS_STATUS_CODE, () -> {
            UUID streamId = freshStreamId();
            apiClient.streams().removeEventStreamV30()
                    .streamIdPath(streamId)
                    .execute(r -> r.then().statusCode(REMOVE_SUCCESS_STATUS_CODE));
        });
        return withStreamIdExpectations(baseline, removeHttpContractValidator
                .as(OWNER)
                .apiCall(() -> apiClient.streams().removeEventStreamV30())
                .pathParams(this::freshStreamPathParams));
    }

    @TestFactory
    Stream<DynamicTest> disableEventStream() {
        DynamicTest baseline = baselineCase(DEFAULT_SUCCESS_STATUS_CODE, () -> {
            UUID streamId = freshStreamId();
            apiClient.streams().disableEventStreamV30()
                    .streamIdPath(streamId)
                    .execute(r -> r.then().statusCode(DEFAULT_SUCCESS_STATUS_CODE));
        });
        return withStreamIdExpectations(baseline, httpContractValidator
                .as(OWNER)
                .apiCall(() -> apiClient.streams().disableEventStreamV30())
                .pathParams(this::freshStreamPathParams));
    }

    @TestFactory
    Stream<DynamicTest> consumeEventStream() {
        DynamicTest baseline = baselineCase(DEFAULT_SUCCESS_STATUS_CODE, () -> {
            UUID streamId = freshStreamId();
            apiClient.events().consumeEventStreamV30()
                    .streamIdPath(streamId)
                    .execute(r -> r.then().statusCode(DEFAULT_SUCCESS_STATUS_CODE));
        });
        return withStreamIdExpectations(baseline, httpContractValidator
                .as(OWNER)
                .apiCall(() -> apiClient.events().consumeEventStreamV30())
                .pathParams(this::freshStreamPathParams));
    }

    private Map<String, Object> freshStreamPathParams() {
        return Map.of("streamId", freshStreamId());
    }

    /**
     * Rimuove gli stream di test e ne crea uno nuovo per l'ente, restituendone lo {@code streamId}.
     */
    private UUID freshStreamId() {
        purgeTestStreams();
        StreamMetadataResponseV30 created = apiClient.streams().createEventStreamV30()
                .body(requestFactory.creationRequest())
                .executeAs(r -> r.then().statusCode(DEFAULT_SUCCESS_STATUS_CODE).extract().response());
        return created.getStreamId();
    }

    /**
     * Rimuove gli stream di test dell'ente appartenenti a questa esecuzione (token di run nel titolo o
     * tracciati alla creazione, es. casi di fuzzing accettati con {@code title} mutato) e i residui
     * scaduti di run interrotte. Uno stream gia' assente non e' un errore. Ogni rimozione e' tentata
     * anche se una precedente fallisce; i fallimenti sono segnalati insieme alla fine.
     */
    private void purgeTestStreams() {
        currentUserSession.setUser(userProvider.resolve(OWNER));
        Instant now = Instant.now();
        List<UUID> toRemove = apiClient.streams().listEventStreamsV30()
                .executeAs(r -> r.then().statusCode(DEFAULT_SUCCESS_STATUS_CODE).extract().response())
                .stream()
                .filter(stream -> createdTracker.isTracked(stream.getStreamId())
                        || requestFactory.isOwnedByThisRun(stream.getTitle())
                        || requestFactory.isStaleTestStream(stream.getTitle(), now))
                .map(stream -> stream.getStreamId())
                .toList();

        AssertionError failure = null;
        for (UUID streamId : toRemove) {
            try {
                removeStream(streamId);
            } catch (RuntimeException | AssertionError error) {
                if (failure == null) {
                    failure = new AssertionError("Purge degli stream di test incompleto");
                }
                failure.addSuppressed(new AssertionError("Stream " + streamId + " non rimosso", error));
            }
        }
        if (failure != null) {
            throw failure;
        }
    }

    private void removeStream(UUID streamId) {
        apiClient.streams().removeEventStreamV30()
                .streamIdPath(streamId)
                .execute(r -> r.then().statusCode(anyOf(is(REMOVE_SUCCESS_STATUS_CODE), is(404))));
        createdTracker.forget(streamId);
    }

    /**
     * Aspettative dedicate sullo {@code streamId} (format uuid) delle operazioni che lo referenziano:
     * UUID malformato rifiutato in validazione, UUID nil valido ma inesistente. Il caso baseline apre
     * lo stream dei casi.
     */
    private static Stream<DynamicTest> withStreamIdExpectations(
            DynamicTest baseline, PathParamsStage<Map<String, Object>> stage) {
        List<TargetExpression<Map<String, Object>>> streamId = List.of(params -> params.get("streamId"));
        return Stream.concat(Stream.of(baseline), stage
                .targets(FuzzScenario.REPLACED_WITH_MALFORMED_UUID, expectValidationError(), streamId)
                .targets(FuzzScenario.REPLACED_WITH_NIL_UUID, expectNotFound(), streamId)
                .tests());
    }

    /** Caso di successo con richiesta valida: il planner di contratto genera solo casi di mutazione. */
    private static DynamicTest baselineCase(int expectedStatus, Executable body) {
        return DynamicTest.dynamicTest("[baseline] " + expectedStatus, body);
    }

    private static Consumer<Response> expectSuccess() {
        return response -> response.then().statusCode(DEFAULT_SUCCESS_STATUS_CODE);
    }

    private static Consumer<Response> expectValidationError() {
        return response -> response.then().statusCode(400);
    }

    /** Lo spec prevede 404 "Stream not found"; 403 se l'implementazione verifica prima l'ownership. */
    private static Consumer<Response> expectNotFound() {
        return response -> response.then().statusCode(404);
    }
}
