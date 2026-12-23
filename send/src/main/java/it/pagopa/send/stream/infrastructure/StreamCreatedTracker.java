package it.pagopa.send.stream.infrastructure;

import io.restassured.response.Response;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Registro degli stream creati dai contract test di {@code createEventStream}. Un caso di fuzzing
 * che muta il {@code title} e viene accettato crea uno stream senza il prefisso di test: qui lo si
 * traccia dalla risposta, cosi' che il purge del contract test possa rimuoverlo.
 */
@Component
public class StreamCreatedTracker {

    private final Set<UUID> trackedStreamIds = ConcurrentHashMap.newKeySet();

    /**
     * Avvolge un'aspettativa: una risposta 2xx (stream effettivamente creato, atteso o no) deve
     * contenere uno {@code streamId} valido, che viene tracciato prima di applicare l'aspettativa.
     * Una 2xx senza {@code streamId} fa fallire il caso: lo stream non sarebbe rimovibile.
     */
    public Consumer<Response> tracking(Consumer<Response> expectation) {
        return response -> {
            track(response);
            expectation.accept(response);
        };
    }

    public boolean isTracked(UUID streamId) {
        return trackedStreamIds.contains(streamId);
    }

    public void forget(UUID streamId) {
        trackedStreamIds.remove(streamId);
    }

    private void track(Response response) {
        if (response.statusCode() / 100 != 2) {
            return;
        }
        UUID streamId;
        try {
            streamId = UUID.fromString(response.jsonPath().getString("streamId"));
        } catch (RuntimeException malformed) {
            throw new AssertionError(
                    "Risposta " + response.statusCode() + " di creazione stream senza streamId valido: "
                            + response.asString(), malformed);
        }
        trackedStreamIds.add(streamId);
    }
}
