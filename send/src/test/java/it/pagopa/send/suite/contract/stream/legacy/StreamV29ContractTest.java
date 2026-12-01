package it.pagopa.send.suite.contract.stream.legacy;

import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.generated.openapi.clients.streamlegacy.ApiClient;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamCreationRequestV29;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamRequestV29;
import it.pagopa.send.stream.infrastructure.StreamLegacyRequestFactory;
import it.pagopa.send.stream.infrastructure.config.StreamLegacyApiContractConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestInstance;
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

import static it.pagopa.send.suite.contract.stream.legacy.StreamLegacyTestStreams.baseline;
import static it.pagopa.send.suite.contract.stream.legacy.StreamLegacyTestStreams.withBaseline;

/**
 * Contract test (fuzzing) delle API B2B pn-stream v2.9 ({@code pn-stream-api-external-older-version.yaml}):
 * ogni operazione parte dalla richiesta valida di {@link StreamLegacyRequestFactory}, che il fuzzer muta un
 * campo alla volta.
 * <ol>
 *   <li>{@code createEventStreamV29} POST /delivery-progresses/v2.9/streams</li>
 *   <li>{@code listEventStreamsV29} GET /delivery-progresses/v2.9/streams (senza parametri: solo la risposta documentata)</li>
 *   <li>{@code retrieveEventStreamV29} GET /delivery-progresses/v2.9/streams/{streamId}</li>
 *   <li>{@code updateEventStreamV29} PUT /delivery-progresses/v2.9/streams/{streamId}</li>
 *   <li>{@code disableEventStreamV29} POST /delivery-progresses/v2.9/streams/{streamId}/action/disable</li>
 *   <li>{@code removeEventStreamV29} DELETE /delivery-progresses/v2.9/streams/{streamId}</li>
 *   <li>{@code consumeEventStreamV29} GET /delivery-progresses/v2.9/streams/{streamId}/events</li>
 * </ol>
 * Aspettative di default in {@link StreamLegacyApiContractConfig}; qui solo quelle che se ne discostano,
 * osservate in esecuzione:
 * <ul>
 *   <li>{@code null} esplicito rifiutato (400) su tutto il payload: lo spec non ha campi {@code nullable};</li>
 *   <li>campo opzionale assente accettato (200);</li>
 *   <li>{@code title} vuoto, di soli spazi, con SQL o URL accettato (200): lo spec ammette {@code ^.*$};</li>
 *   <li>{@code lastEventId}: assente 200, {@code null} 400, vuoto 400 come impone lo spec (38 cifre), 5000 caratteri 403
 *       (WAF). Il cursore vuoto e' accettato in esecuzione (200): il caso resta rosso finche' il servizio
 *       non lo rifiuta;</li>
 * </ul>
 * Precondizione minima: con uno {@code streamId} inesistente le operazioni rispondono 404, quindi ogni
 * caso crea il proprio stream con una chiamata diretta. La PA ammette pochi stream attivi: prima di ogni
 * creazione e a fine classe si rimuovono quelli creati dalla classe.
 */
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, StreamLegacyApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ResourceLock("pn-stream-active-streams")
public class StreamV29ContractTest {

    private static final String VERSION = "V29";
    private static final UserAlias OWNER = UserAlias.COMUNE_1;
    private static final int REMOVED = 204;
    private static final Consumer<Response> OK = response -> response.then().statusCode(200);
    private static final Consumer<Response> VALIDATION_ERROR = response -> response.then().statusCode(400);
    private static final Consumer<Response> WAF_BLOCKED = response -> response.then().statusCode(403);
    private static final List<FuzzScenario> TITLE_ACCEPTED = List.of(
            FuzzScenario.REPLACED_WITH_EMPTY_STRING,
            FuzzScenario.REPLACED_WITH_BLANK_STRING,
            FuzzScenario.REPLACED_WITH_SQL_INJECTION,
            FuzzScenario.REPLACED_WITH_URL_INJECTION
    );

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final StreamLegacyRequestFactory requestFactory;
    private final CurrentUserSession currentUserSession;
    private final UserProvider userProvider;
    private final StreamLegacyTestStreams testStreams;

    public StreamV29ContractTest(
            @Qualifier("streamLegacyApiClient") ApiClient apiClient,
            @Qualifier("streamLegacyHttpContractValidator") SendHttpContractValidator validator,
            StreamLegacyRequestFactory requestFactory,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.requestFactory = requestFactory;
        this.currentUserSession = currentUserSession;
        this.userProvider = userProvider;
        this.testStreams = new StreamLegacyTestStreams(
                () -> apiClient.streams().listEventStreamsV29()
                        .executeAs(response -> response.then().statusCode(200).extract().response()),
                streamId -> apiClient.streams().removeEventStreamV29().streamIdPath(streamId)
                        .execute(response -> response),
                false
        );
    }

    @TestFactory
    Stream<DynamicTest> createEventStreamV29() {
        return withBaseline("createEventStreamV29", () -> {
                    asOwner();
                    testStreams.created(OK).accept(apiClient.streams().createEventStreamV29()
                            .body(creationRequest()).execute(response -> response));
                },
                validator.as(OWNER)
                        .apiCall(() -> apiClient.streams().createEventStreamV29())
                        .payload(this::creationRequest)
                        .scenario(FuzzScenario.REPLACED_WITH_NULL, testStreams.created(VALIDATION_ERROR))
                        .targets(FuzzScenario.REMOVED, testStreams.created(OK), List.of(
                                StreamCreationRequestV29::getFilterValues,
                                StreamCreationRequestV29::getWaitForAccepted))
                        .targets(TITLE_ACCEPTED, testStreams.created(OK), List.of(StreamCreationRequestV29::getTitle))
                        .tests());
    }

    /**
     * Operazione senza parametri: il fuzzer non ha nulla da mutare, resta il caso positivo.
     */
    @TestFactory
    Stream<DynamicTest> listEventStreamsV29() {
        return Stream.of(baseline("listEventStreamsV29", () -> {
            asOwner();
            apiClient.streams().listEventStreamsV29().execute(response -> response).then().statusCode(200);
        }));
    }

    @TestFactory
    Stream<DynamicTest> retrieveEventStreamV29() {
        return withBaseline("retrieveEventStreamV29", () -> {
                    UUID streamId = newStreamId();
                    apiClient.streams().retrieveEventStreamV29().streamIdPath(streamId)
                            .execute(response -> response).then().statusCode(200);
                },
                validator.as(OWNER)
                        .apiCall(() -> apiClient.streams().retrieveEventStreamV29())
                        .pathParams(this::newStream)
                        .tests());
    }

    @TestFactory
    Stream<DynamicTest> updateEventStreamV29() {
        return withBaseline("updateEventStreamV29", () -> {
                    UUID streamId = newStreamId();
                    apiClient.streams().updateEventStreamV29().streamIdPath(streamId)
                            .body(requestFactory.updateRequestV29()).execute(response -> response).then().statusCode(200);
                },
                validator.as(OWNER)
                        .apiCall(() -> apiClient.streams().updateEventStreamV29())
                        .payload(requestFactory::updateRequestV29)
                        .scenario(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR)
                        .targets(TITLE_ACCEPTED, OK, List.of(StreamRequestV29::getTitle))
                        .pathParams(this::newStream)
                        .tests());
    }

    @TestFactory
    Stream<DynamicTest> disableEventStreamV29() {
        return withBaseline("disableEventStreamV29", () -> {
                    UUID streamId = newStreamId();
                    apiClient.streams().disableEventStreamV29().streamIdPath(streamId)
                            .execute(response -> response).then().statusCode(200);
                },
                validator.as(OWNER)
                        .apiCall(() -> apiClient.streams().disableEventStreamV29())
                        .pathParams(this::newStream)
                        .tests());
    }

    @TestFactory
    Stream<DynamicTest> removeEventStreamV29() {
        return withBaseline("removeEventStreamV29", () -> {
                    UUID streamId = newStreamId();
                    apiClient.streams().removeEventStreamV29().streamIdPath(streamId)
                            .execute(response -> response).then().statusCode(REMOVED);
                },
                validator.as(OWNER)
                        .apiCall(() -> apiClient.streams().removeEventStreamV29())
                        .pathParams(this::newStream)
                        .tests());
    }

    @TestFactory
    Stream<DynamicTest> consumeEventStreamV29() {
        List<TargetExpression<Map<String, Object>>> lastEventId = List.of(query -> query.get("lastEventId"));
        return withBaseline("consumeEventStreamV29", () -> {
                    UUID streamId = newStreamId();
                    apiClient.events().consumeEventStreamV29().streamIdPath(streamId)
                            .lastEventIdQuery(StreamLegacyRequestFactory.LAST_EVENT_ID)
                            .execute(response -> response).then().statusCode(200);
                },
                validator.as(OWNER)
                        .apiCall(() -> apiClient.events().consumeEventStreamV29())
                        .pathParams(this::newStream)
                        .queryParams(() -> Map.<String, Object>of("lastEventId", StreamLegacyRequestFactory.LAST_EVENT_ID))
                        .scenario(List.of(FuzzScenario.REPLACED_WITH_NULL, FuzzScenario.REMOVED), OK)
                        .targets(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR, lastEventId)
                        .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, VALIDATION_ERROR, lastEventId)
                        .targets(FuzzScenario.REPLACED_WITH_LONG_STRING, WAF_BLOCKED, lastEventId)
                        .tests());
    }

    @BeforeAll
    void removeLeftoverStreams() {
        asOwner();
        testStreams.removeLeftovers(title -> requestFactory.isLeftover(title, VERSION, Instant.now()));
    }

    /**
     * Rimuove gli stream della classe, compresi quelli di una create accettata senza che la sua aspettativa
     * li registrasse: hanno il titolo di test di questa esecuzione.
     */
    @AfterAll
    void removeTestStreams() {
        asOwner();
        testStreams.removeAll(requestFactory.testStreamPrefix(VERSION));
    }

    /**
     * Uno stream attivo nuovo per il caso, creato con una chiamata diretta dopo aver rimosso quelli dei
     * casi precedenti.
     */
    private Map<String, Object> newStream() {
        return Map.of("streamId", newStreamId());
    }

    private UUID newStreamId() {
        asOwner();
        testStreams.removeTracked();
        UUID streamId = apiClient.streams().createEventStreamV29()
                .body(requestFactory.creationRequestV29())
                .executeAs(response -> response.then().statusCode(200).extract().response())
                .getStreamId();
        testStreams.track(streamId);
        return streamId;
    }

    /**
     * Prima di ogni create si rimuovono anche gli stream dell'esecuzione non registrati: una mutazione
     * che il framework considera valida usa l'aspettativa di successo di default, che non li registra.
     */
    private StreamCreationRequestV29 creationRequest() {
        asOwner();
        testStreams.removeRunStreams(requestFactory.testStreamPrefix(VERSION));
        return requestFactory.creationRequestV29();
    }

    private void asOwner() {
        currentUserSession.setUser(userProvider.resolve(OWNER));
    }
}
