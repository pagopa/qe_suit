package it.pagopa.infrastructure.contract.http;

import io.restassured.response.Response;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;

import java.util.List;
import java.util.function.Consumer;

public interface HttpContractPolicy {

    Consumer<Response> success();

    Consumer<Response> expectationFor(FuzzScenario scenario);

    boolean isSkipped(FuzzScenario scenario);

    /**
     * Whether the scenario is planned only at targets that declare a target-specific expectation
     * through {@code targets(...)}. Such scenarios are excluded everywhere else.
     */
    default boolean isOnlyOnDeclaredTargets(FuzzScenario scenario) {
        return false;
    }

    static Builder builder() {
        return new DefaultHttpContractPolicy.BuilderImpl();
    }

    interface Builder {

        Builder success(Consumer<Response> expectation);

        Builder successStatus(int status);

        Builder scenario(FuzzScenario scenario, Consumer<Response> expectation);

        Builder scenario(List<FuzzScenario> scenarios, Consumer<Response> expectation);

        Builder scenarioStatus(FuzzScenario scenario, int status);

        Builder scenarioStatus(List<FuzzScenario> scenarios, int status);

        Builder skipScenario(FuzzScenario scenario);

        Builder skipScenario(List<FuzzScenario> scenarios);

        /**
         * Plans the given scenarios only at targets where an invocation declares a target-specific
         * expectation. The scenarios still need an expectation or a skip for policy completeness.
         */
        Builder onlyOnDeclaredTargets(List<FuzzScenario> scenarios);

        HttpContractPolicy build();
    }
}
