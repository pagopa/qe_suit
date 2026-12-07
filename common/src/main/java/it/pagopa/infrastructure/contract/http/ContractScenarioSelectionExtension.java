package it.pagopa.infrastructure.contract.http;

import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Stream;

public final class ContractScenarioSelectionExtension implements InvocationInterceptor {
    private static final Logger LOG = LoggerFactory.getLogger(ContractScenarioSelectionExtension.class);
    public static final String SCENARIOS_PARAMETER = "contract.fuzz.scenarios";

    @Override
    public <T> T interceptTestFactoryMethod(
            Invocation<T> invocation,
            ReflectiveInvocationContext<Method> invocationContext,
            ExtensionContext extensionContext
    ) throws Throwable {
        var configured = extensionContext.getConfigurationParameter(SCENARIOS_PARAMETER);
        if (configured.isEmpty()) {
            return invocation.proceed();
        }

        Set<FuzzScenario> selected = parseScenarios(configured.get());
        T result = invocation.proceed();
        if (!(result instanceof Stream<?> stream)) {
            throw new IllegalArgumentException(
                    SCENARIOS_PARAMETER + " only supports @TestFactory methods returning Stream<DynamicTest>: "
                            + extensionContext.getRequiredTestMethod()
            );
        }

        // Jupiter consumes the interceptor's result; preserve the factory's Stream return type.
        @SuppressWarnings("unchecked")
        T filtered = (T) stream.filter(node -> {
            if (!(node instanceof DynamicTest test)) {
                throw new IllegalArgumentException(
                        SCENARIOS_PARAMETER + " only supports DynamicTest nodes, not "
                                + (node == null ? "null" : node.getClass().getName())
                                + ": " + extensionContext.getRequiredTestMethod()
                );
            }
            if (!(test.getExecutable() instanceof ScenarioExecutable executable)) {
                LOG.warn("Excluding dynamic test '{}' from factory {} because its executable is not a "
                                + "ScenarioExecutable ({} is active)",
                        test.getDisplayName(), extensionContext.getRequiredTestMethod(), SCENARIOS_PARAMETER);
                return false;
            }
            return selected.contains(executable.scenario());
        });
        return filtered;
    }

    private static Set<FuzzScenario> parseScenarios(String configured) {
        Set<FuzzScenario> selected = EnumSet.noneOf(FuzzScenario.class);
        for (String token : configured.split(",", -1)) {
            String name = token.trim();
            try {
                selected.add(FuzzScenario.valueOf(name));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Invalid " + SCENARIOS_PARAMETER + " entry '" + name
                                + "'. Expected a non-empty, comma-separated list of scenario names. Allowed values: "
                                + Arrays.toString(FuzzScenario.values()),
                        e
                );
            }
        }
        return selected;
    }
}
