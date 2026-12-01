package it.pagopa.send.stream.infrastructure;

import io.restassured.filter.Filter;
import io.restassured.response.Response;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.function.Executable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Stream creati da una classe di contract test pn-stream legacy, da rimuovere: la PA ammette pochi
 * stream attivi. La classe passa la chiamata di remove della sua versione.
 * <p>
 * Ogni create riuscita (200) e' registrata da {@link #creationTracker()}, qualunque sia l'aspettativa del
 * caso e anche se la mutazione ha tolto il prefisso di test dal titolo. Non c'e' una pulizia automatica
 * dei residui di esecuzioni interrotte: senza un'ownership verificabile potrebbe rimuovere gli stream
 * di un'altra esecuzione in corso sulla stessa PA. I residui hanno il titolo che inizia con
 * {@link StreamLegacyRequestFactory#TEST_STREAM_PREFIX} (salvo update con titolo mutato) e si rimuovono
 * a mano.
 * <p>
 * Uno stream conta come rimosso con 204, o se non esiste piu': 404, oppure in v1.0 un 400 con il codice
 * {@value #STREAM_NOT_FOUND_CODE} nel body, perche' la lambda di versioning v1.0 converte in 400 sia il
 * 404 sia il 403 del backend.
 */
public final class StreamLegacyTestStreams {

    static final String STREAM_NOT_FOUND_CODE = "PN_STREAM_STREAMNOTFOUND";
    private static final int CREATED = 200;
    private static final int REMOVED = 204;
    private static final int NOT_FOUND = 404;
    private static final int V10_NOT_FOUND = 400;

    private final Set<UUID> tracked = ConcurrentHashMap.newKeySet();
    private final Function<UUID, Response> remove;
    private final boolean v10;

    public StreamLegacyTestStreams(Function<UUID, Response> remove, boolean v10) {
        this.remove = remove;
        this.v10 = v10;
    }

    /**
     * Caso positivo dell'operazione: la richiesta valida, senza mutazioni, prima dei casi di fuzzing.
     */
    public static Stream<DynamicTest> withBaseline(String operation, Executable baseline, Stream<DynamicTest> fuzzCases) {
        return Stream.concat(Stream.of(baseline(operation, baseline)), fuzzCases);
    }

    public static DynamicTest baseline(String operation, Executable baseline) {
        return DynamicTest.dynamicTest("[baseline] " + operation, baseline);
    }

    /**
     * Filtro da aggiungere alla create ({@code reqSpec(spec -> spec.addFilter(...))}): registra lo stream di
     * ogni risposta 200 prima che il test ne verifichi lo status.
     */
    public Filter creationTracker() {
        return (request, response, context) -> {
            Response created = context.next(request, response);
            if (created.statusCode() == CREATED) {
                tracked.add(createdStreamId(created));
            }
            return created;
        };
    }

    private static UUID createdStreamId(Response created) {
        String body = created.asString();
        try {
            return UUID.fromString(created.jsonPath().getString("streamId"));
        } catch (RuntimeException e) {
            throw new IllegalStateException("Create riuscita (200) senza uno streamId valido, stream non tracciato: "
                    + body, e);
        }
    }

    public void track(UUID streamId) {
        tracked.add(streamId);
    }

    /**
     * Rimuove gli stream registrati prima di crearne un altro: se una rimozione fallisce, il caso fallisce
     * con la causa, invece di creare altri stream fino a esaurire la quota.
     */
    public void removeTrackedBeforeCreation() {
        List<String> failures = removeTracked();
        if (!failures.isEmpty()) {
            throw new IllegalStateException("Stream di test non rimossi, nessuna nuova creazione: " + failures);
        }
    }

    /**
     * Pulizia di fine classe: tenta tutte le rimozioni e segnala insieme i fallimenti.
     */
    public void removeAll() {
        List<String> failures = removeTracked();
        if (!failures.isEmpty()) {
            throw new IllegalStateException("Pulizia degli stream di test incompleta: " + failures);
        }
    }

    private List<String> removeTracked() {
        List<String> failures = new ArrayList<>();
        for (UUID streamId : List.copyOf(tracked)) {
            try {
                Response response = remove.apply(streamId);
                if (isRemoved(response.statusCode(), response.asString())) {
                    tracked.remove(streamId);
                } else {
                    failures.add(streamId + ": status " + response.statusCode() + " " + response.asString());
                }
            } catch (RuntimeException e) {
                failures.add(streamId + ": " + e);
            }
        }
        return failures;
    }

    private boolean isRemoved(int status, String body) {
        if (status == REMOVED) {
            return true;
        }
        if (v10) {
            return status == V10_NOT_FOUND && body != null && body.contains(STREAM_NOT_FOUND_CODE);
        }
        return status == NOT_FOUND;
    }
}
