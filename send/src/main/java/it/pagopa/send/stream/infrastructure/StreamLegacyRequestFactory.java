package it.pagopa.send.stream.infrastructure;

import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamCreationRequest;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamCreationRequestV23;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamCreationRequestV24;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamCreationRequestV25;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamCreationRequestV26;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamCreationRequestV27;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamCreationRequestV28;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamCreationRequestV29;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamRequestV23;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamRequestV24;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamRequestV25;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamRequestV26;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamRequestV27;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamRequestV28;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamRequestV29;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Richieste valide delle API legacy di pn-stream (v1.0, v2.3-v2.9), punto di partenza dei contract test:
 * ogni richiesta e' valida per contratto nella sua versione, cosi' che un fallimento sia attribuibile alla
 * mutazione applicata dal fuzzer e non al fixture.
 * <p>
 * Stream TIMELINE senza gruppi (consumabile da un'api-key senza gruppi) con il filtro {@code DEFAULT};
 * {@code groups} esiste da v2.3, {@code waitForAccepted} da v2.7; {@code replacedStreamId} resta assente,
 * perche' valorizzarlo disabiliterebbe un altro stream. L'update aggiunge {@code SEND_COURTESY_MESSAGE}.
 * <p>
 * Il titolo inizia con {@link #testStreamPrefix}: prefisso comune, versione, istante di avvio e
 * identificativo dell'esecuzione ({@code QE-LEGACY-V29-<epochMillis>-<runId>-<uuid>}), cosi' che ogni
 * classe di test rimuova gli stream creati da lei in questa esecuzione e, all'avvio, i residui di
 * esecuzioni interrotte ({@link #isLeftover}).
 */
@Component
public class StreamLegacyRequestFactory {

    public static final String TEST_STREAM_PREFIX = "QE-LEGACY-";

    /**
     * Cursore valido ({@code ^0\d{37}$}) per {@code consumeEventStream}.
     */
    public static final String LAST_EVENT_ID = "0".repeat(38);

    /**
     * Eta' minima di uno stream di test perche' la pulizia all'avvio lo consideri un residuo: uno stream
     * piu' recente puo' appartenere a un'esecuzione in corso sulla stessa PA.
     */
    static final Duration LEFTOVER_MIN_AGE = Duration.ofHours(2);

    private static final long RUN_START = Instant.now().toEpochMilli();
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);
    private static final String DEFAULT_FILTER = "DEFAULT";
    private static final String COURTESY_FILTER = "SEND_COURTESY_MESSAGE";

    public String testStreamPrefix(String version) {
        return TEST_STREAM_PREFIX + version + "-" + RUN_START + "-" + RUN_ID + "-";
    }

    /**
     * Stream di test della versione lasciato da un'esecuzione precedente: titolo di test con l'istante di
     * avvio dell'esecuzione anteriore di almeno {@link #LEFTOVER_MIN_AGE}.
     */
    public boolean isLeftover(String title, String version, Instant now) {
        String versionPrefix = TEST_STREAM_PREFIX + version + "-";
        if (title == null || !title.startsWith(versionPrefix)) {
            return false;
        }
        String runStart = title.substring(versionPrefix.length()).split("-", 2)[0];
        try {
            return Instant.ofEpochMilli(Long.parseLong(runStart)).isBefore(now.minus(LEFTOVER_MIN_AGE));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String testStreamTitle(String version) {
        return testStreamPrefix(version) + UUID.randomUUID();
    }

    public StreamCreationRequest creationRequestV10() {
        return new StreamCreationRequest()
                .title(testStreamTitle("V10"))
                .eventType(StreamCreationRequest.EventTypeEnum.TIMELINE)
                .filterValues(List.of(DEFAULT_FILTER));
    }

    public StreamCreationRequest updateRequestV10() {
        return new StreamCreationRequest()
                .title(testStreamTitle("V10"))
                .eventType(StreamCreationRequest.EventTypeEnum.TIMELINE)
                .filterValues(List.of(DEFAULT_FILTER, COURTESY_FILTER));
    }

    public StreamCreationRequestV23 creationRequestV23() {
        return new StreamCreationRequestV23()
                .title(testStreamTitle("V23"))
                .eventType(StreamCreationRequestV23.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER));
    }

    public StreamRequestV23 updateRequestV23() {
        return new StreamRequestV23()
                .title(testStreamTitle("V23"))
                .eventType(StreamRequestV23.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER, COURTESY_FILTER));
    }

    public StreamCreationRequestV24 creationRequestV24() {
        return new StreamCreationRequestV24()
                .title(testStreamTitle("V24"))
                .eventType(StreamCreationRequestV24.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER));
    }

    public StreamRequestV24 updateRequestV24() {
        return new StreamRequestV24()
                .title(testStreamTitle("V24"))
                .eventType(StreamRequestV24.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER, COURTESY_FILTER));
    }

    public StreamCreationRequestV25 creationRequestV25() {
        return new StreamCreationRequestV25()
                .title(testStreamTitle("V25"))
                .eventType(StreamCreationRequestV25.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER));
    }

    public StreamRequestV25 updateRequestV25() {
        return new StreamRequestV25()
                .title(testStreamTitle("V25"))
                .eventType(StreamRequestV25.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER, COURTESY_FILTER));
    }

    public StreamCreationRequestV26 creationRequestV26() {
        return new StreamCreationRequestV26()
                .title(testStreamTitle("V26"))
                .eventType(StreamCreationRequestV26.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER));
    }

    public StreamRequestV26 updateRequestV26() {
        return new StreamRequestV26()
                .title(testStreamTitle("V26"))
                .eventType(StreamRequestV26.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER, COURTESY_FILTER));
    }

    public StreamCreationRequestV27 creationRequestV27() {
        return new StreamCreationRequestV27()
                .title(testStreamTitle("V27"))
                .eventType(StreamCreationRequestV27.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER))
                .waitForAccepted(Boolean.TRUE);
    }

    public StreamRequestV27 updateRequestV27() {
        return new StreamRequestV27()
                .title(testStreamTitle("V27"))
                .eventType(StreamRequestV27.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER, COURTESY_FILTER))
                .waitForAccepted(Boolean.TRUE);
    }

    public StreamCreationRequestV28 creationRequestV28() {
        return new StreamCreationRequestV28()
                .title(testStreamTitle("V28"))
                .eventType(StreamCreationRequestV28.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER))
                .waitForAccepted(Boolean.TRUE);
    }

    public StreamRequestV28 updateRequestV28() {
        return new StreamRequestV28()
                .title(testStreamTitle("V28"))
                .eventType(StreamRequestV28.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER, COURTESY_FILTER))
                .waitForAccepted(Boolean.TRUE);
    }

    public StreamCreationRequestV29 creationRequestV29() {
        return new StreamCreationRequestV29()
                .title(testStreamTitle("V29"))
                .eventType(StreamCreationRequestV29.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER))
                .waitForAccepted(Boolean.TRUE);
    }

    public StreamRequestV29 updateRequestV29() {
        return new StreamRequestV29()
                .title(testStreamTitle("V29"))
                .eventType(StreamRequestV29.EventTypeEnum.TIMELINE)
                .groups(List.of())
                .filterValues(List.of(DEFAULT_FILTER, COURTESY_FILTER))
                .waitForAccepted(Boolean.TRUE);
    }
}
