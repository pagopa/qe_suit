package it.pagopa.infrastructure.contract.http;

import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import org.junit.jupiter.api.function.Executable;

import java.util.Objects;

final class ScenarioExecutable implements Executable {
    private final FuzzScenario scenario;
    private final Executable delegate;

    ScenarioExecutable(FuzzScenario scenario, Executable delegate) {
        this.scenario = Objects.requireNonNull(scenario, "scenario must not be null");
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    FuzzScenario scenario() {
        return scenario;
    }

    @Override
    public void execute() throws Throwable {
        delegate.execute();
    }
}
