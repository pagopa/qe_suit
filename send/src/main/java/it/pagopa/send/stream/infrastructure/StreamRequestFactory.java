package it.pagopa.send.stream.infrastructure;

import it.pagopa.send.generated.openapi.clients.stream.model.CommunicationType;
import it.pagopa.send.generated.openapi.clients.stream.model.StreamCreationRequestV30;
import it.pagopa.send.generated.openapi.clients.stream.model.StreamRequestV30;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Richieste baseline delle operazioni di pn-stream v3.0, valide per contratto: un fallimento del
 * contract test deve essere sempre attribuibile alla mutazione applicata dal fuzzer, non al fixture.
 * <p>
 * Gli stream creati dai test hanno titolo {@code QE-CONTRACT-<epochSecond>-<runId>-<random>}: il
 * token di run ({@code <epochSecond>-<runId>}) e' generato una volta per contesto Spring, cosi' che il
 * purge rimuova solo gli stream della propria esecuzione (limite di 10 stream attivi per PA) senza
 * toccare quelli di run concorrenti sulla stessa PA. Gli stream di altre run piu' vecchi di
 * {@link #STALE_AFTER} (o con titolo legacy senza timestamp) sono residui di run interrotte e possono
 * essere rimossi.
 */
@Component
public class StreamRequestFactory {

    public static final String TEST_STREAM_PREFIX = "QE-CONTRACT-";

    /** Eta' oltre la quale uno stream di test di un'altra run e' considerato un residuo. */
    static final Duration STALE_AFTER = Duration.ofHours(3);

    /** Il flag non e' modificabile in update: creazione e update devono usare lo stesso valore. */
    static final boolean WAIT_FOR_ACCEPTED = true;

    private final String runPrefix;

    public StreamRequestFactory() {
        this.runPrefix = TEST_STREAM_PREFIX + Instant.now().getEpochSecond() + "-" + randomHex() + "-";
    }

    public String testStreamTitle() {
        return runPrefix + randomHex();
    }

    /** Stream creato da questa esecuzione (stesso token di run). */
    public boolean isOwnedByThisRun(String title) {
        return title != null && title.startsWith(runPrefix);
    }

    /**
     * Stream di test di un'altra esecuzione abbandonato: timestamp di run piu' vecchio di
     * {@link #STALE_AFTER}, oppure non leggibile (formato legacy {@code QE-CONTRACT-<uuid>}).
     */
    public boolean isStaleTestStream(String title, Instant now) {
        if (title == null || !title.startsWith(TEST_STREAM_PREFIX) || isOwnedByThisRun(title)) {
            return false;
        }
        String rest = title.substring(TEST_STREAM_PREFIX.length());
        int separator = rest.indexOf('-');
        if (separator <= 0) {
            return true;
        }
        try {
            Instant createdAt = Instant.ofEpochSecond(Long.parseLong(rest.substring(0, separator)));
            return createdAt.isBefore(now.minus(STALE_AFTER));
        } catch (RuntimeException notATimestamp) {
            return true;
        }
    }

    /**
     * Stream TIMELINE senza gruppi (consumabile da api-key senza gruppi) con il solo placeholder
     * {@code DEFAULT}. {@code replacedStreamId} e' volutamente assente: valorizzarlo disabiliterebbe
     * uno stream esistente.
     */
    public StreamCreationRequestV30 creationRequest() {
        return new StreamCreationRequestV30()
                .title(testStreamTitle())
                .eventType(StreamCreationRequestV30.EventTypeEnum.TIMELINE)
                .groups(new ArrayList<>())
                .filterValues(new ArrayList<>(List.of("DEFAULT")))
                .waitForAccepted(WAIT_FOR_ACCEPTED)
                .communicationType(CommunicationType.LEGAL);
    }

    /**
     * Update compatibile con lo stream creato da {@link #creationRequest()}: stessi gruppi (vuoti),
     * stesso {@code waitForAccepted}, filtro esteso con {@code SEND_COURTESY_MESSAGE}.
     */
    public StreamRequestV30 updateRequest() {
        return new StreamRequestV30()
                .title(testStreamTitle())
                .eventType(StreamRequestV30.EventTypeEnum.TIMELINE)
                .groups(new ArrayList<>())
                .filterValues(new ArrayList<>(List.of("DEFAULT", "SEND_COURTESY_MESSAGE")))
                .waitForAccepted(WAIT_FOR_ACCEPTED);
    }

    private static String randomHex() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
