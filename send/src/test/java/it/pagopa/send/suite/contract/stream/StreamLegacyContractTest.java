package it.pagopa.send.suite.contract.stream;

import io.restassured.filter.Filter;
import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.HttpContractStages;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.generated.openapi.clients.streamlegacy.ApiClient;
import it.pagopa.send.generated.openapi.clients.streamlegacy.api.EventsApi;
import it.pagopa.send.generated.openapi.clients.streamlegacy.api.StreamsApi;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.*;
import it.pagopa.send.stream.infrastructure.StreamLegacyRequestFactory;
import it.pagopa.send.stream.infrastructure.config.StreamLegacyApiContractConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Contract test delle API pn-stream legacy v1.0 e v2.3-v2.9 ({@code pn-stream-api-external-older-version.yaml}).
 * Ogni factory esegue la stessa operazione su tutte le versioni di {@link #versions}.
 * <p>
 * Con uno {@code streamId} inesistente le operazioni rispondono 404 (400 in v1.0), quindi ogni caso crea il
 * proprio stream; la PA ammette pochi stream attivi, percio' si rimuovono prima di ogni creazione.
 */
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, StreamLegacyApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ResourceLock("pn-stream-active-streams")
@SuppressWarnings("deprecation")
public class StreamLegacyContractTest {

    private static final UserAlias OWNER = UserAlias.COMUNE_1;
    private static final Consumer<Response> OK = status(200);
    private static final Consumer<Response> VALIDATION_ERROR = status(400);
    private static final Function<Response, Response> CREATED = response -> response.then().statusCode(200).extract().response();
    private static final String STREAM_NOT_FOUND_CODE = "PN_STREAM_STREAMNOTFOUND";
    private static final TargetExpression<Map<String, Object>> LAST_EVENT_ID = query -> query.get("lastEventId");
    /**
     * Lo spec ammette qualunque titolo ({@code ^.*$}).
     */
    private static final List<FuzzScenario> TITLE_ACCEPTED = List.of(
            FuzzScenario.REPLACED_WITH_EMPTY_STRING,
            FuzzScenario.REPLACED_WITH_BLANK_STRING,
            FuzzScenario.REPLACED_WITH_SQL_INJECTION,
            FuzzScenario.REPLACED_WITH_URL_INJECTION
    );

    private final SendHttpContractValidator validator;
    private final CurrentUserSession currentUserSession;
    private final UserProvider userProvider;
    private final List<Version<?, ?>> versions;
    private final Map<UUID, Function<UUID, Response>> createdStreams = new ConcurrentHashMap<>();

    public StreamLegacyContractTest(
            @Qualifier("streamLegacyApiClient") ApiClient apiClient,
            @Qualifier("streamLegacyHttpContractValidator") SendHttpContractValidator validator,
            StreamLegacyRequestFactory requestFactory,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        this.validator = validator;
        this.currentUserSession = currentUserSession;
        this.userProvider = userProvider;
        this.versions = versions(apiClient.streams(), apiClient.events(), requestFactory);
    }

    @TestFactory
    Stream<DynamicTest> createEventStream() {
        return forEachVersion(this::createTests);
    }

    /**
     * Senza parametri il fuzzer non ha nulla da mutare: resta la sola risposta documentata.
     */
    @TestFactory
    Stream<DynamicTest> listEventStreams() {
        return versions.stream().map(version -> DynamicTest.dynamicTest(version.name() + " list", () -> {
            asOwner();
            version.list().get().then().statusCode(200);
        }));
    }

    @TestFactory
    Stream<DynamicTest> retrieveEventStream() {
        return forEachVersion(version -> onNewStream(version, version.retrieve()).tests());
    }

    @TestFactory
    Stream<DynamicTest> updateEventStream() {
        return forEachVersion(this::updateTests);
    }

    @TestFactory
    Stream<DynamicTest> disableEventStream() {
        return forEachVersion(version -> version.disable() == null
                ? Stream.empty()
                : onNewStream(version, version.disable()).tests());
    }

    @TestFactory
    Stream<DynamicTest> removeEventStream() {
        return forEachVersion(version -> onNewStream(version, version.remove()).tests());
    }

    /**
     * {@code lastEventId} vuoto: 400 come impone lo spec (38 cifre), anche se il servizio oggi risponde 200.
     */
    @TestFactory
    Stream<DynamicTest> consumeEventStream() {
        return forEachVersion(version -> onNewStream(version, version.consume())
                .queryParams(() -> Map.<String, Object>of("lastEventId", StreamLegacyRequestFactory.LAST_EVENT_ID))
                .scenario(List.of(FuzzScenario.REPLACED_WITH_NULL, FuzzScenario.REMOVED), OK)
                .targets(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR, List.of(LAST_EVENT_ID))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, VALIDATION_ERROR, List.of(LAST_EVENT_ID))
                .targets(FuzzScenario.REPLACED_WITH_LONG_STRING, status(403), List.of(LAST_EVENT_ID))
                .tests());
    }

    @AfterAll
    void removeTestStreams() {
        removeCreatedStreams();
    }

    private <C, U> Stream<DynamicTest> createTests(Version<C, U> version) {
        return validator.as(OWNER)
                .apiCall(() -> version.create().apply(trackCreated(version.removeStream())))
                .payload(() -> {
                    removeCreatedStreams();
                    return version.creationRequest().get();
                })
                .scenario(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR)
                .targets(TITLE_ACCEPTED, OK, List.of(version.creationTitle()))
                .tests();
    }

    private <C, U> Stream<DynamicTest> updateTests(Version<C, U> version) {
        return validator.as(OWNER)
                .apiCall(version.update())
                .payload(version.updateRequest())
                .scenario(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR)
                .targets(TITLE_ACCEPTED, OK, List.of(version.updateTitle()))
                .pathParams(() -> newStream(version))
                .scenario(FuzzScenario.REPLACED_WITH_NIL_UUID, status(version.notFound()))
                .tests();
    }

    private HttpContractStages.PathParamsStage<Map<String, Object>> onNewStream(Version<?, ?> version, Supplier<?> operation) {
        return validator.as(OWNER)
                .apiCall(operation)
                .pathParams(() -> newStream(version))
                .scenario(FuzzScenario.REPLACED_WITH_NIL_UUID, status(version.notFound()));
    }

    private Stream<DynamicTest> forEachVersion(Function<Version<?, ?>, Stream<DynamicTest>> tests) {
        return versions.stream().flatMap(version -> tests.apply(version).map(test -> DynamicTest.dynamicTest(
                version.name() + " " + test.getDisplayName(), test.getTestSourceUri().orElse(null), test.getExecutable())));
    }

    private Map<String, Object> newStream(Version<?, ?> version) {
        removeCreatedStreams();
        UUID streamId = version.newStream();
        createdStreams.put(streamId, version.removeStream());
        return Map.of("streamId", streamId);
    }

    /**
     * Registra lo stream di ogni create riuscita, anche quando il caso si aspettava un errore.
     */
    private Filter trackCreated(Function<UUID, Response> removeStream) {
        return (request, response, context) -> {
            Response created = context.next(request, response);
            if (created.statusCode() == 200) {
                String streamId = Objects.requireNonNull(created.jsonPath().getString("streamId"), "create 200 senza streamId");
                createdStreams.put(UUID.fromString(streamId), removeStream);
            }
            return created;
        };
    }

    /**
     * Uno stream gia' assente conta come rimosso: 404, o 400 {@value #STREAM_NOT_FOUND_CODE} in v1.0.
     */
    private void removeCreatedStreams() {
        asOwner();
        List<String> failures = new ArrayList<>();
        createdStreams.forEach((streamId, removeStream) -> {
            try {
                Response response = removeStream.apply(streamId);
                int status = response.statusCode();
                if (status == 204 || status == 404 || (status == 400 && response.asString().contains(STREAM_NOT_FOUND_CODE))) {
                    createdStreams.remove(streamId);
                } else {
                    failures.add(streamId + ": " + status + " " + response.asString());
                }
            } catch (RuntimeException e) {
                failures.add(streamId + ": " + e);
            }
        });
        if (!failures.isEmpty()) {
            throw new IllegalStateException("Stream di test non rimossi: " + failures);
        }
    }

    private void asOwner() {
        currentUserSession.setUser(userProvider.resolve(OWNER));
    }

    private static Consumer<Response> status(int status) {
        return response -> response.then().statusCode(status);
    }

    /**
     * Le operazioni e le richieste di una versione: {@code C} richiesta di creazione, {@code U} di update.
     */
    private record Version<C, U>(
            String name,
            Function<Filter, ?> create,
            Supplier<C> creationRequest,
            TargetExpression<C> creationTitle,
            Function<C, UUID> createStream,
            Supplier<Response> list,
            Supplier<?> retrieve,
            Supplier<?> update,
            Supplier<U> updateRequest,
            TargetExpression<U> updateTitle,
            Supplier<?> disable,
            Supplier<?> remove,
            Function<UUID, Response> removeStream,
            Supplier<?> consume
    ) {
        UUID newStream() {
            return createStream.apply(creationRequest.get());
        }

        int notFound() {
            return "v1.0".equals(name) ? 400 : 404;
        }
    }

    private static List<Version<?, ?>> versions(StreamsApi streams, EventsApi events, StreamLegacyRequestFactory requests) {
        return List.of(
                new Version<>("v1.0",
                        filter -> streams.createEventStream().reqSpec(spec -> spec.addFilter(filter)),
                        requests::creationRequestV10, StreamCreationRequest::getTitle,
                        request -> streams.createEventStream().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreams().execute(Function.identity()),
                        streams::retrieveEventStream,
                        streams::updateEventStream, requests::updateRequestV10, StreamCreationRequest::getTitle,
                        null,
                        streams::removeEventStream,
                        streamId -> streams.removeEventStream().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStream),
                new Version<>("v2.3",
                        filter -> streams.createEventStreamV23().reqSpec(spec -> spec.addFilter(filter)),
                        requests::creationRequestV23, StreamCreationRequestV23::getTitle,
                        request -> streams.createEventStreamV23().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV23().execute(Function.identity()),
                        streams::retrieveEventStreamV23,
                        streams::updateEventStreamV23, requests::updateRequestV23, StreamRequestV23::getTitle,
                        streams::disableEventStreamV23,
                        streams::removeEventStreamV23,
                        streamId -> streams.removeEventStreamV23().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV23),
                new Version<>("v2.4",
                        filter -> streams.createEventStreamV24().reqSpec(spec -> spec.addFilter(filter)),
                        requests::creationRequestV24, StreamCreationRequestV24::getTitle,
                        request -> streams.createEventStreamV24().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV24().execute(Function.identity()),
                        streams::retrieveEventStreamV24,
                        streams::updateEventStreamV24, requests::updateRequestV24, StreamRequestV24::getTitle,
                        streams::disableEventStreamV24,
                        streams::removeEventStreamV24,
                        streamId -> streams.removeEventStreamV24().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV24),
                new Version<>("v2.5",
                        filter -> streams.createEventStreamV25().reqSpec(spec -> spec.addFilter(filter)),
                        requests::creationRequestV25, StreamCreationRequestV25::getTitle,
                        request -> streams.createEventStreamV25().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV25().execute(Function.identity()),
                        streams::retrieveEventStreamV25,
                        streams::updateEventStreamV25, requests::updateRequestV25, StreamRequestV25::getTitle,
                        streams::disableEventStreamV25,
                        streams::removeEventStreamV25,
                        streamId -> streams.removeEventStreamV25().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV25),
                new Version<>("v2.6",
                        filter -> streams.createEventStreamV26().reqSpec(spec -> spec.addFilter(filter)),
                        requests::creationRequestV26, StreamCreationRequestV26::getTitle,
                        request -> streams.createEventStreamV26().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV26().execute(Function.identity()),
                        streams::retrieveEventStreamV26,
                        streams::updateEventStreamV26, requests::updateRequestV26, StreamRequestV26::getTitle,
                        streams::disableEventStreamV26,
                        streams::removeEventStreamV26,
                        streamId -> streams.removeEventStreamV26().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV26),
                new Version<>("v2.7",
                        filter -> streams.createEventStreamV27().reqSpec(spec -> spec.addFilter(filter)),
                        requests::creationRequestV27, StreamCreationRequestV27::getTitle,
                        request -> streams.createEventStreamV27().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV27().execute(Function.identity()),
                        streams::retrieveEventStreamV27,
                        streams::updateEventStreamV27, requests::updateRequestV27, StreamRequestV27::getTitle,
                        streams::disableEventStreamV27,
                        streams::removeEventStreamV27,
                        streamId -> streams.removeEventStreamV27().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV27),
                new Version<>("v2.8",
                        filter -> streams.createEventStreamV28().reqSpec(spec -> spec.addFilter(filter)),
                        requests::creationRequestV28, StreamCreationRequestV28::getTitle,
                        request -> streams.createEventStreamV28().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV28().execute(Function.identity()),
                        streams::retrieveEventStreamV28,
                        streams::updateEventStreamV28, requests::updateRequestV28, StreamRequestV28::getTitle,
                        streams::disableEventStreamV28,
                        streams::removeEventStreamV28,
                        streamId -> streams.removeEventStreamV28().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV28),
                new Version<>("v2.9",
                        filter -> streams.createEventStreamV29().reqSpec(spec -> spec.addFilter(filter)),
                        requests::creationRequestV29, StreamCreationRequestV29::getTitle,
                        request -> streams.createEventStreamV29().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV29().execute(Function.identity()),
                        streams::retrieveEventStreamV29,
                        streams::updateEventStreamV29, requests::updateRequestV29, StreamRequestV29::getTitle,
                        streams::disableEventStreamV29,
                        streams::removeEventStreamV29,
                        streamId -> streams.removeEventStreamV29().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV29)
        );
    }
}
