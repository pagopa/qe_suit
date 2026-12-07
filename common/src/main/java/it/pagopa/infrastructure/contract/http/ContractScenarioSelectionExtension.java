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
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

public final class ContractScenarioSelectionExtension implements InvocationInterceptor {
    private static final Logger LOG = LoggerFactory.getLogger(ContractScenarioSelectionExtension.class);
    public static final String INCLUDE_PARAMETER = "contract.fuzz.scenarios.include";
    public static final String EXCLUDE_PARAMETER = "contract.fuzz.scenarios.exclude";

    @Override
    public <T> T interceptTestFactoryMethod(
            Invocation<T> invocation,
            ReflectiveInvocationContext<Method> invocationContext,
            ExtensionContext extensionContext
    ) throws Throwable {
        var configuredInclude = extensionContext.getConfigurationParameter(INCLUDE_PARAMETER);
        var configuredExclude = extensionContext.getConfigurationParameter(EXCLUDE_PARAMETER);
        if (configuredInclude.isEmpty() && configuredExclude.isEmpty()) {
            return invocation.proceed();
        }

        Optional<Set<FuzzScenario>> included = configuredInclude
                .map(value -> parseScenarios(INCLUDE_PARAMETER, value))
                .filter(selected -> !selected.isEmpty());
        Set<FuzzScenario> excluded = configuredExclude
                .map(value -> parseScenarios(EXCLUDE_PARAMETER, value))
                .orElseGet(() -> EnumSet.noneOf(FuzzScenario.class));
        included.ifPresent(selected -> rejectOverlap(selected, excluded));
        String activeParameters = activeParameters(configuredInclude.isPresent(), configuredExclude.isPresent());

        T result = invocation.proceed();
        if (!(result instanceof Stream<?> stream)) {
            throw new IllegalArgumentException(
                    activeParameters + " only supports @TestFactory methods returning Stream<DynamicTest>: "
                            + extensionContext.getRequiredTestMethod()
            );
        }

        // Jupiter consumes the interceptor's result; preserve the factory's Stream return type.
        @SuppressWarnings("unchecked")
        T filtered = (T) stream.filter(node -> {
            if (!(node instanceof DynamicTest test)) {
                throw new IllegalArgumentException(
                        activeParameters + " only supports DynamicTest nodes, not "
                                + (node == null ? "null" : node.getClass().getName())
                                + ": " + extensionContext.getRequiredTestMethod()
                );
            }
            if (!(test.getExecutable() instanceof ScenarioExecutable executable)) {
                // An unmarked test belongs to no excluded scenario: only an inclusion list removes it.
                if (included.isEmpty()) {
                    return true;
                }
                LOG.warn("Excluding dynamic test '{}' from factory {} because its executable is not a "
                                + "ScenarioExecutable ({} is active)",
                        test.getDisplayName(), extensionContext.getRequiredTestMethod(), INCLUDE_PARAMETER);
                return false;
            }
            FuzzScenario scenario = executable.scenario();
            return included.map(selected -> selected.contains(scenario)).orElse(true)
                    && !excluded.contains(scenario);
        });
        return filtered;
    }

    private static Set<FuzzScenario> parseScenarios(String parameter, String configured) {
        Set<FuzzScenario> scenarios = EnumSet.noneOf(FuzzScenario.class);
        if (configured.isBlank()) {
            return scenarios;
        }
        for (String token : configured.split(",", -1)) {
            String name = token.trim();
            try {
                scenarios.add(FuzzScenario.valueOf(name));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Invalid " + parameter + " entry '" + name
                                + "'. Expected a comma-separated list of non-empty scenario names, or a blank value. Allowed values: "
                                + Arrays.toString(FuzzScenario.values()),
                        e
                );
            }
        }
        return scenarios;
    }

    private static void rejectOverlap(Set<FuzzScenario> included, Set<FuzzScenario> excluded) {
        Set<FuzzScenario> overlap = EnumSet.copyOf(included);
        overlap.retainAll(excluded);
        if (!overlap.isEmpty()) {
            throw new IllegalArgumentException(
                    "Scenarios " + overlap + " are listed in both " + INCLUDE_PARAMETER + " and "
                            + EXCLUDE_PARAMETER + ". Remove them from one of the two parameters."
            );
        }
    }

    private static String activeParameters(boolean include, boolean exclude) {
        if (include && exclude) {
            return INCLUDE_PARAMETER + " and " + EXCLUDE_PARAMETER;
        }
        return include ? INCLUDE_PARAMETER : EXCLUDE_PARAMETER;
    }
}
