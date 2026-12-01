package it.pagopa.send.suite.contract.stream.legacy;

import io.restassured.response.Response;
import it.pagopa.send.generated.openapi.clients.streamlegacy.model.StreamListElement;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.function.Executable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Stream creati da una classe di contract test pn-stream legacy, da rimuovere: la PA ammette pochi
 * stream attivi. La classe passa le chiamate di list e remove della sua versione.
 * <p>
 * Uno stream conta come rimosso con 204, o se non esiste piu': 404, oppure in v1.0 un 400 con il codice
 * {@value #STREAM_NOT_FOUND_CODE} nel body, perche' la lambda di versioning v1.0 converte in 400 sia il
 * 404 sia il 403 del backend.
 */
@Slf4j
final class StreamLegacyTestStreams {

    static final String STREAM_NOT_FOUND_CODE = "PN_STREAM_STREAMNOTFOUND";
    private static final int REMOVED = 204;
    private static final int NOT_FOUND = 404;
    private static final int V10_NOT_FOUND = 400;

    private final Set<UUID> tracked = ConcurrentHashMap.newKeySet();
    private final Supplier<List<StreamListElement>> list;
    private final Function<UUID, Response> remove;
    private final boolean v10;

    StreamLegacyTestStreams(Supplier<List<StreamListElement>> list, Function<UUID, Response> remove, boolean v10) {
        this.list = list;
        this.remove = remove;
        this.v10 = v10;
    }

    /**
     * Caso positivo dell'operazione: la richiesta valida, senza mutazioni, prima dei casi di fuzzing.
     */
    static Stream<DynamicTest> withBaseline(String operation, Executable baseline, Stream<DynamicTest> fuzzCases) {
        return Stream.concat(Stream.of(baseline(operation, baseline)), fuzzCases);
    }

    static DynamicTest baseline(String operation, Executable baseline) {
        return DynamicTest.dynamicTest("[baseline] " + operation, baseline);
    }

    void track(UUID streamId) {
        tracked.add(streamId);
    }

    /**
     * Una create riuscita registra lo stream per la rimozione prima della verifica dello status, anche
     * quando era attesa un'altra risposta.
     */
    Consumer<Response> created(Consumer<Response> expectation) {
        return response -> {
            if (response.statusCode() == 200) {
                tracked.add(UUID.fromString(response.jsonPath().getString("streamId")));
            }
            expectation.accept(response);
        };
    }

    /**
     * Rimuove gli stream registrati; quelli non rimossi restano registrati per un tentativo successivo.
     *
     * @return i fallimenti, uno per stream
     */
    List<String> removeTracked() {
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

    /**
     * Rimuove gli stream di questa esecuzione riconosciuti dal titolo, compresi quelli di una create
     * accettata senza che la sua aspettativa li registrasse (mutazione valida per inferenza del framework).
     */
    void removeRunStreams(String runPrefix) {
        trackMatching(title -> title.startsWith(runPrefix));
        removeTracked();
    }

    /**
     * Pulizia all'avvio dei residui di esecuzioni interrotte: un fallimento non blocca la classe, perche'
     * gli stream della classe sono rimossi comunque; resta nei log.
     */
    void removeLeftovers(Predicate<String> isLeftover) {
        try {
            trackMatching(isLeftover);
            removeTracked().forEach(failure -> log.warn("Stream residuo non rimosso: {}", failure));
        } catch (RuntimeException e) {
            log.warn("Pulizia dei residui non eseguita", e);
        }
    }

    /**
     * Pulizia di fine classe: tenta sia la list sia la rimozione degli stream registrati, e segnala insieme
     * i fallimenti.
     */
    void removeAll(String runPrefix) {
        List<String> failures = new ArrayList<>();
        try {
            trackMatching(title -> title.startsWith(runPrefix));
        } catch (RuntimeException e) {
            failures.add("list degli stream: " + e);
        }
        failures.addAll(removeTracked());
        if (!failures.isEmpty()) {
            throw new IllegalStateException("Pulizia degli stream di test incompleta: " + failures);
        }
    }

    private void trackMatching(Predicate<String> title) {
        for (StreamListElement stream : list.get()) {
            if (title.test(stream.getTitle())) {
                tracked.add(stream.getStreamId());
            }
        }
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
