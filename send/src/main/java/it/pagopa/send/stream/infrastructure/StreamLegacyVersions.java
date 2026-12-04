package it.pagopa.send.stream.infrastructure;

import io.restassured.response.Response;
import it.pagopa.send.generated.openapi.clients.streamlegacy.ApiClient;
import it.pagopa.send.generated.openapi.clients.streamlegacy.api.EventsApi;
import it.pagopa.send.generated.openapi.clients.streamlegacy.api.StreamsApi;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Le versioni delle API pn-stream legacy (v1.0, v2.3-v2.9).
 */
@Component
@SuppressWarnings("deprecation")
public class StreamLegacyVersions {

    private static final Function<Response, Response> CREATED = response -> response.then().statusCode(200).extract().response();

    private final List<StreamLegacyVersion<?, ?>> versions;

    public StreamLegacyVersions(@Qualifier("streamLegacyApiClient") ApiClient apiClient, StreamLegacyRequestFactory requests) {
        this.versions = versions(apiClient.streams(), apiClient.events(), requests);
    }

    public List<StreamLegacyVersion<?, ?>> all() {
        return versions;
    }

    /**
     * Rimuove tutti gli stream della PA corrente. La lista non riporta la versione dello stream e il servizio lo
     * rimuove solo con l'API della sua versione: si prova prima {@code first}, poi le altre.
     */
    public void removeAllStreams(StreamLegacyVersion<?, ?> first) {
        List<StreamLegacyVersion<?, ?>> attempts = Stream.concat(Stream.of(first), versions.stream()).distinct().toList();
        List<String> notRemoved = first.list().get().then().statusCode(200).extract()
                .jsonPath().getList("streamId", String.class).stream()
                .filter(streamId -> attempts.stream().noneMatch(version -> removed(version, streamId)))
                .toList();
        if (!notRemoved.isEmpty()) {
            throw new IllegalStateException("Stream non rimossi: " + notRemoved);
        }
    }

    private static boolean removed(StreamLegacyVersion<?, ?> version, String streamId) {
        int status = version.removeStream().apply(UUID.fromString(streamId)).statusCode();
        return status == 204 || status == 404;
    }

    private static List<StreamLegacyVersion<?, ?>> versions(StreamsApi streams, EventsApi events, StreamLegacyRequestFactory requests) {
        return List.of(
                new StreamLegacyVersion<>("v1.0",
                        streams::createEventStream, requests::creationRequestV10, StreamCreationRequest::getTitle,
                        request -> streams.createEventStream().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreams().execute(Function.identity()),
                        streams::retrieveEventStream,
                        streams::updateEventStream, requests::updateRequestV10, StreamCreationRequest::getTitle,
                        null,
                        streams::removeEventStream,
                        streamId -> streams.removeEventStream().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStream),
                new StreamLegacyVersion<>("v2.3",
                        streams::createEventStreamV23, requests::creationRequestV23, StreamCreationRequestV23::getTitle,
                        request -> streams.createEventStreamV23().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV23().execute(Function.identity()),
                        streams::retrieveEventStreamV23,
                        streams::updateEventStreamV23, requests::updateRequestV23, StreamRequestV23::getTitle,
                        streams::disableEventStreamV23,
                        streams::removeEventStreamV23,
                        streamId -> streams.removeEventStreamV23().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV23),
                new StreamLegacyVersion<>("v2.4",
                        streams::createEventStreamV24, requests::creationRequestV24, StreamCreationRequestV24::getTitle,
                        request -> streams.createEventStreamV24().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV24().execute(Function.identity()),
                        streams::retrieveEventStreamV24,
                        streams::updateEventStreamV24, requests::updateRequestV24, StreamRequestV24::getTitle,
                        streams::disableEventStreamV24,
                        streams::removeEventStreamV24,
                        streamId -> streams.removeEventStreamV24().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV24),
                new StreamLegacyVersion<>("v2.5",
                        streams::createEventStreamV25, requests::creationRequestV25, StreamCreationRequestV25::getTitle,
                        request -> streams.createEventStreamV25().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV25().execute(Function.identity()),
                        streams::retrieveEventStreamV25,
                        streams::updateEventStreamV25, requests::updateRequestV25, StreamRequestV25::getTitle,
                        streams::disableEventStreamV25,
                        streams::removeEventStreamV25,
                        streamId -> streams.removeEventStreamV25().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV25),
                new StreamLegacyVersion<>("v2.6",
                        streams::createEventStreamV26, requests::creationRequestV26, StreamCreationRequestV26::getTitle,
                        request -> streams.createEventStreamV26().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV26().execute(Function.identity()),
                        streams::retrieveEventStreamV26,
                        streams::updateEventStreamV26, requests::updateRequestV26, StreamRequestV26::getTitle,
                        streams::disableEventStreamV26,
                        streams::removeEventStreamV26,
                        streamId -> streams.removeEventStreamV26().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV26),
                new StreamLegacyVersion<>("v2.7",
                        streams::createEventStreamV27, requests::creationRequestV27, StreamCreationRequestV27::getTitle,
                        request -> streams.createEventStreamV27().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV27().execute(Function.identity()),
                        streams::retrieveEventStreamV27,
                        streams::updateEventStreamV27, requests::updateRequestV27, StreamRequestV27::getTitle,
                        streams::disableEventStreamV27,
                        streams::removeEventStreamV27,
                        streamId -> streams.removeEventStreamV27().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV27),
                new StreamLegacyVersion<>("v2.8",
                        streams::createEventStreamV28, requests::creationRequestV28, StreamCreationRequestV28::getTitle,
                        request -> streams.createEventStreamV28().body(request).executeAs(CREATED).getStreamId(),
                        () -> streams.listEventStreamsV28().execute(Function.identity()),
                        streams::retrieveEventStreamV28,
                        streams::updateEventStreamV28, requests::updateRequestV28, StreamRequestV28::getTitle,
                        streams::disableEventStreamV28,
                        streams::removeEventStreamV28,
                        streamId -> streams.removeEventStreamV28().streamIdPath(streamId).execute(Function.identity()),
                        events::consumeEventStreamV28),
                new StreamLegacyVersion<>("v2.9",
                        streams::createEventStreamV29, requests::creationRequestV29, StreamCreationRequestV29::getTitle,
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
