package it.pagopa.infrastructure.contract.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import it.pagopa.infrastructure.fuzzing.DefaultFuzzEngine;
import it.pagopa.infrastructure.fuzzing.FuzzEngine;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.infrastructure.fuzzing.JacksonFuzzMutationApplier;
import it.pagopa.infrastructure.fuzzing.NullAndMissingRule;
import it.pagopa.infrastructure.fuzzing.ScalarRule;
import it.pagopa.infrastructure.objectgraph.DefaultObjectGraphDecomposer;
import it.pagopa.infrastructure.objectgraph.JacksonObjectDecomposer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Declared-targets-only scenarios are independent of any specific mutation semantics:
 * the tests use an ordinary scalar scenario.
 */
class HttpContractDeclaredTargetsTest {
    private static final FuzzScenario CLOSED = FuzzScenario.REPLACED_WITH_URL_INJECTION;
    private static final Consumer<Response> DECLARED = response -> {};

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DefaultObjectGraphDecomposer decomposer =
            new DefaultObjectGraphDecomposer(new JacksonObjectDecomposer(objectMapper));
    private final FuzzEngine engine = new DefaultFuzzEngine(
            decomposer, objectMapper, new JacksonFuzzMutationApplier(objectMapper),
            List.of(new NullAndMissingRule(), new ScalarRule()));
    private final Payload payload = new Payload("valid name", "valid description", 7);

    @Test
    void closedScenarioIsExcludedWithoutDeclaredTargetsAndOtherCasesAreUnchanged() {
        List<String> open = names(validator(policy(false, false)).apiCall(RecordingOper::new)
                .payload(payload).pathParams(Map.of("name", "path name")).tests().toList());
        List<String> closed = names(validator(policy(true, false)).apiCall(RecordingOper::new)
                .payload(payload).pathParams(Map.of("name", "path name")).tests().toList());

        assertTrue(open.stream().anyMatch(name -> name.contains(CLOSED.name())));
        assertTrue(closed.stream().noneMatch(name -> name.contains(CLOSED.name())));
        assertEquals(open.stream().filter(name -> !name.contains(CLOSED.name())).toList(), closed);
    }

    @Test
    void closedScenarioIsPlannedOnlyAtDeclaredPayloadTargets() {
        List<String> closed = names(validator(policy(true, false)).apiCall(RecordingOper::new)
                .payload(payload)
                .targets(CLOSED, DECLARED, List.of(Payload::getName))
                .pathParams(Map.of("name", "path name"))
                .tests().toList()).stream()
                .filter(name -> name.contains(CLOSED.name()))
                .toList();

        assertEquals(List.of("[payload] " + CLOSED + " @ /name"), closed);
    }

    @Test
    void declaredTargetWithoutGeneratedCaseFails() {
        assertThrows(ContractHttpException.class, () -> validator(policy(true, false)).apiCall(RecordingOper::new)
                .payload(payload)
                .targets(CLOSED, DECLARED, List.of(Payload::getCount))
                .tests().toList());
    }

    @Test
    void skippedClosedScenarioIsNotPlannedEvenWhenDeclared() {
        List<String> names = names(validator(policy(true, true)).apiCall(RecordingOper::new)
                .payload(payload)
                .targets(CLOSED, DECLARED, List.of(Payload::getCount))
                .tests().toList());

        assertTrue(names.stream().noneMatch(name -> name.contains(CLOSED.name())));
    }

    @Test
    void builderRejectsDuplicateClosedScenarios() {
        assertThrows(ContractHttpException.class, () -> HttpContractPolicy.builder()
                .onlyOnDeclaredTargets(List.of(CLOSED, CLOSED)));
    }

    private HttpContractValidator validator(HttpContractPolicy policy) {
        return new HttpContractValidator(objectMapper, engine, engine, engine, decomposer, policy);
    }

    private static HttpContractPolicy policy(boolean closed, boolean skipped) {
        HttpContractPolicy.Builder builder = HttpContractPolicy.builder().success(response -> {});
        for (FuzzScenario scenario : FuzzScenario.values()) {
            builder.scenario(scenario, response -> {});
        }
        if (closed) {
            builder.onlyOnDeclaredTargets(List.of(CLOSED));
        }
        if (skipped) {
            builder.skipScenario(CLOSED);
        }
        return builder.build();
    }

    private static List<String> names(List<DynamicTest> tests) {
        return tests.stream().map(DynamicTest::getDisplayName).toList();
    }

    public static class Payload {
        private final String name;
        private final String description;
        private final Integer count;

        Payload(String name, String description, Integer count) {
            this.name = name;
            this.description = description;
            this.count = count;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public Integer getCount() { return count; }
    }

    public static class RecordingOper {
        public RecordingOper reqSpec(Consumer<RequestSpecBuilder> customizer) {
            customizer.accept(new RequestSpecBuilder());
            return this;
        }

        public <T> T execute(Function<Response, T> handler) {
            return handler.apply(mock(Response.class));
        }
    }
}
