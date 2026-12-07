package it.pagopa.infrastructure.contract.http;

import io.restassured.response.Response;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import org.junit.jupiter.api.DynamicTest;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

public interface HttpContractStages {

    interface TestsStage {
        Stream<DynamicTest> tests();
    }

    interface ApiCallSelectionStage {
        ApiCallStage apiCall(Supplier<?> operationSupplier);
    }

    /**
     * Stage della modalita' autorizzazione: dichiara le operazioni da provare con ciascuna delle
     * identita' gia' selezionate. Non genera mutazioni fuzzing e non valida ne' corregge payload
     * o parametri: il chiamante li prepara dentro ciascun supplier.
     */
    interface AuthorizationApiCallsStage {
        AuthorizationTestsStage apiCalls(Supplier<?>... operationSuppliers);
    }

    interface AuthorizationTestsStage extends TestsStage {
        /**
         * Facoltativo: omesso, lo status atteso e' {@code 403}. Vale per l'intera dichiarazione.
         */
        AuthorizationTestsStage expectedStatus(int status);

        /**
         * Verifica che lo status <strong>non</strong> sia quello indicato.
         * Serve a verificare che un'utenza autorizzata non venga respinta,
         * senza dover conoscere lo status esatto che l'endpoint restituisce per quella chiamata
         * (200, 400, 404, ... dipende dalla logica di business, non dall'autorizzazione).
         * <p>
         * Mutuamente esclusivo con {@link #expectedStatus(int)}: vince l'ultimo invocato.
         */
        AuthorizationTestsStage expectedStatusNot(int status);
    }

    interface ApiCallStage extends TestsStage {
        default <T> PayloadStage<T> payload(T payload) {
            return payload(() -> payload);
        }

        <T> PayloadStage<T> payload(Supplier<T> payloadSupplier);

        default <T> PathParamsStage<T> pathParams(T pathParams) {
            return pathParams(() -> pathParams);
        }

        default PathParamsStage<Map<String, ?>> pathParams(Map<String, ?> pathParams) {
            return pathParams(() -> pathParams);
        }

        <T> PathParamsStage<T> pathParams(Supplier<T> pathParamsSupplier);

        default <Q> QueryParamsStage<Q> queryParams(Q queryParams) {
            return queryParams(() -> queryParams);
        }

        default QueryParamsStage<Map<String, ?>> queryParams(Map<String, ?> queryParams) {
            return queryParams(() -> queryParams);
        }

        <Q> QueryParamsStage<Q> queryParams(Supplier<Q> queryParamsSupplier);
    }

    interface PayloadStage<T> extends TestsStage {
        /**
         * Allows personal-data scenarios only at the given payload targets. They are excluded
         * from all targets by default and from path and query scopes.
         */
        PayloadStage<T> allowPersonalDataAt(List<TargetExpression<T>> targets);

        PayloadStage<T> scenario(FuzzScenario scenario, Consumer<Response> expectation);

        PayloadStage<T> scenario(List<FuzzScenario> scenarios, Consumer<Response> expectation);

        PayloadStage<T> targets(FuzzScenario scenario, Consumer<Response> expectation, List<TargetExpression<T>> targets);

        PayloadStage<T> targets(List<FuzzScenario> scenarios, Consumer<Response> expectation, List<TargetExpression<T>> targets);

        default <P> PathParamsStage<P> pathParams(P pathParams) {
            return pathParams(() -> pathParams);
        }

        default PathParamsStage<Map<String, ?>> pathParams(Map<String, ?> pathParams) {
            return pathParams(() -> pathParams);
        }

        <P> PathParamsStage<P> pathParams(Supplier<P> pathParamsSupplier);

        default <Q> QueryParamsStage<Q> queryParams(Q queryParams) {
            return queryParams(() -> queryParams);
        }

        default QueryParamsStage<Map<String, ?>> queryParams(Map<String, ?> queryParams) {
            return queryParams(() -> queryParams);
        }

        <Q> QueryParamsStage<Q> queryParams(Supplier<Q> queryParamsSupplier);
    }

    interface PathParamsStage<T> extends TestsStage {
        PathParamsStage<T> scenario(FuzzScenario scenario, Consumer<Response> expectation);

        PathParamsStage<T> scenario(List<FuzzScenario> scenarios, Consumer<Response> expectation);

        PathParamsStage<T> targets(FuzzScenario scenario, Consumer<Response> expectation, List<TargetExpression<T>> targets);

        PathParamsStage<T> targets(List<FuzzScenario> scenarios, Consumer<Response> expectation, List<TargetExpression<T>> targets);

        default <P> PayloadStage<P> payload(P payload) {
            return payload(() -> payload);
        }

        <P> PayloadStage<P> payload(Supplier<P> payloadSupplier);

        default <Q> QueryParamsStage<Q> queryParams(Q queryParams) {
            return queryParams(() -> queryParams);
        }

        default QueryParamsStage<Map<String, ?>> queryParams(Map<String, ?> queryParams) {
            return queryParams(() -> queryParams);
        }

        <Q> QueryParamsStage<Q> queryParams(Supplier<Q> queryParamsSupplier);
    }

    interface QueryParamsStage<T> extends TestsStage {
        QueryParamsStage<T> scenario(FuzzScenario scenario, Consumer<Response> expectation);

        QueryParamsStage<T> scenario(List<FuzzScenario> scenarios, Consumer<Response> expectation);

        QueryParamsStage<T> targets(FuzzScenario scenario, Consumer<Response> expectation, List<TargetExpression<T>> targets);

        QueryParamsStage<T> targets(List<FuzzScenario> scenarios, Consumer<Response> expectation, List<TargetExpression<T>> targets);

        default <P> PayloadStage<P> payload(P payload) {
            return payload(() -> payload);
        }

        <P> PayloadStage<P> payload(Supplier<P> payloadSupplier);

        default <P> PathParamsStage<P> pathParams(P pathParams) {
            return pathParams(() -> pathParams);
        }

        default PathParamsStage<Map<String, ?>> pathParams(Map<String, ?> pathParams) {
            return pathParams(() -> pathParams);
        }

        <P> PathParamsStage<P> pathParams(Supplier<P> pathParamsSupplier);
    }
}
