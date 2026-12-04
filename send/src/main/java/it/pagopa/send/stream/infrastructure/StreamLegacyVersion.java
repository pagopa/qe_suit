package it.pagopa.send.stream.infrastructure;

import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.TargetExpression;

import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Operazioni e richieste di una versione pn-stream legacy: {@code C} richiesta di creazione, {@code U} di update.
 * {@code disable} e' {@code null} se la versione non ha l'operazione.
 */
public record StreamLegacyVersion<C, U>(
        String name,
        Supplier<?> create,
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

    public UUID newStream() {
        return createStream.apply(creationRequest.get());
    }

    /**
     * Status per uno {@code streamId} inesistente.
     */
    public int notFound() {
        return "v1.0".equals(name) ? 400 : 404;
    }
}
