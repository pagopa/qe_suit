package it.pagopa.infrastructure.contract.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import it.pagopa.infrastructure.fuzzing.*;
import it.pagopa.infrastructure.objectgraph.NodePath;
import it.pagopa.infrastructure.objectgraph.ObjectGraphDecomposer;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class HttpContractValidatorCaseGenerationTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void payloadAndPathParamsCasesMutateExactlyOneRequestPartAndUseFreshOperation() throws Throwable {
        FuzzEngine payloadFuzzEngine = source -> {
            JsonNode payload = objectMapper.createObjectNode().put("name", "");
            return List.of(new FuzzCase(
                    path("/name"),
                    new FuzzMutation(FuzzScenario.REPLACED_WITH_EMPTY_STRING, FuzzMutationKind.REPLACE, ""),
                    payload
            ));
        };
        FuzzEngine pathParamsFuzzEngine = source -> {
            JsonNode params = objectMapper.createObjectNode().put("agreementId", "not-a-valid-uuid");
            return List.of(new FuzzCase(
                    path("/agreementId"),
                    new FuzzMutation(FuzzScenario.REPLACED_WITH_MALFORMED_UUID, FuzzMutationKind.REPLACE, "not-a-valid-uuid"),
                    params
            ));
        };

        HttpContractValidator contract = new HttpContractValidator(
                objectMapper,
                payloadFuzzEngine,
                pathParamsFuzzEngine,
                createDecomposer(),
                completePolicy()
        );

        List<RecordingOper> operations = new ArrayList<>();
        AtomicInteger counter = new AtomicInteger();

        var tests = contract.apiCall(() -> {
                    RecordingOper operation = new RecordingOper("op-" + counter.incrementAndGet());
                    operations.add(operation);
                    return operation;
                })
                .payload(new Payload("valid"))
                .pathParams(new PathParams("valid-uuid"))
                .tests()
                .toList();

        assertEquals(2, tests.size());
        assertEquals("[payload] REPLACED_WITH_EMPTY_STRING @ /name", tests.get(0).getDisplayName());
        assertEquals(FuzzScenario.REPLACED_WITH_EMPTY_STRING,
                assertInstanceOf(ScenarioExecutable.class, tests.get(0).getExecutable()).scenario());
        assertEquals(FuzzScenario.REPLACED_WITH_MALFORMED_UUID,
                assertInstanceOf(ScenarioExecutable.class, tests.get(1).getExecutable()).scenario());
        assertTrue(tests.stream().allMatch(test -> test.getTestSourceUri().isEmpty()));

        tests.get(0).getExecutable().execute();
        tests.get(1).getExecutable().execute();

        assertEquals(2, operations.size());
        assertNotEquals(operations.get(0).id, operations.get(1).id);

        RecordingOper payloadMutated = operations.stream()
                .filter(o -> "valid-uuid".equals(o.pathAgreementId))
                .findFirst()
                .orElseThrow();

        RecordingOper pathMutated = operations.stream()
                .filter(o -> "not-a-valid-uuid".equals(o.pathAgreementId))
                .findFirst()
                .orElseThrow();

        assertEquals("{\"name\":\"\"}", payloadMutated.capturedBody);
        assertEquals("{\"name\":\"valid\"}", pathMutated.capturedBody);
    }

    @Test
    void failingExpectationIncludesDetailedDiagnostics() {
        FuzzEngine payloadFuzzEngine = source -> List.of(new FuzzCase(
                path("/name"),
                new FuzzMutation(FuzzScenario.REPLACED_WITH_EMPTY_STRING, FuzzMutationKind.REPLACE, ""),
                objectMapper.createObjectNode().put("name", "")
        ));

        HttpContractValidator contract = new HttpContractValidator(
                objectMapper,
                payloadFuzzEngine,
                source -> List.of(),
                createDecomposer(),
                completePolicy()
        );

        var tests = contract.apiCall(FailingOper::new)
                .payload(new Payload("valid"))
                .scenario(
                        FuzzScenario.REPLACED_WITH_EMPTY_STRING,
                        response -> response.then().statusCode(200)
                )
                .tests()
                .toList();

        AssertionError error = assertThrows(
                AssertionError.class,
                () -> tests.get(0).getExecutable().execute()
        );

        assertTrue(error.getMessage().contains("scenario: REPLACED_WITH_EMPTY_STRING"));
        assertTrue(error.getMessage().contains("targetPath: /name"));
        assertTrue(error.getMessage().contains("responseStatus: 400"));
        assertTrue(error.getMessage().contains("payload: {\"name\":\"\"}"));
    }

    @Test
    void skippedScenarioDoesNotGenerateDynamicTest() {
        FuzzScenario skipped = FuzzScenario.REPLACED_WITH_LONG_STRING;
        FuzzEngine payloadFuzzEngine = source -> List.of(
                new FuzzCase(
                        path("/name"),
                        new FuzzMutation(skipped, FuzzMutationKind.REPLACE, "long"),
                        objectMapper.createObjectNode().put("name", "long")
                ),
                new FuzzCase(
                        path("/name"),
                        new FuzzMutation(FuzzScenario.REPLACED_WITH_EMPTY_STRING, FuzzMutationKind.REPLACE, ""),
                        objectMapper.createObjectNode().put("name", "")
                )
        );
        HttpContractPolicy.Builder builder = HttpContractPolicy.builder().success(response -> {
        });
        for (FuzzScenario scenario : FuzzScenario.values()) {
            builder.scenario(scenario, response -> {
            });
        }
        HttpContractValidator contract = new HttpContractValidator(
                objectMapper,
                payloadFuzzEngine,
                source -> List.of(),
                createDecomposer(),
                builder.skipScenario(skipped).build()
        );

        var tests = contract.apiCall(() -> new RecordingOper("op"))
                .payload(new Payload("valid"))
                .tests()
                .toList();

        assertEquals(1, tests.size());
        assertTrue(tests.get(0).getDisplayName().contains("REPLACED_WITH_EMPTY_STRING"));
        assertFalse(tests.get(0).getDisplayName().contains(skipped.name()));
    }

    @Test
    void targetOverrideResolvesMapKeyAndNestedListElement() throws Throwable {
        FuzzEngine payloadFuzzEngine = source -> List.of(new FuzzCase(
                path("/answers/purpose/0"),
                new FuzzMutation(FuzzScenario.REMOVED, FuzzMutationKind.REMOVE, null),
                objectMapper.valueToTree(Map.of("answers", Map.of("purpose", List.of("mutated"))))
        ));
        HttpContractValidator contract = new HttpContractValidator(
                objectMapper,
                payloadFuzzEngine,
                source -> List.of(),
                createDecomposer(),
                completePolicy()
        );
        AtomicInteger scenarioExpectationCalls = new AtomicInteger();
        AtomicInteger targetExpectationCalls = new AtomicInteger();

        var tests = contract.apiCall(() -> new RecordingOper("map-target"))
                .payload(new AnswersPayload(Map.of("purpose", List.of("original"))))
                .scenario(FuzzScenario.REMOVED, response -> scenarioExpectationCalls.incrementAndGet())
                .targets(
                        FuzzScenario.REMOVED,
                        response -> targetExpectationCalls.incrementAndGet(),
                        List.of(payload -> payload.getAnswers().get("purpose").get(0))
                )
                .tests()
                .toList();

        assertEquals(1, tests.size());
        assertTrue(tests.get(0).getDisplayName().contains("@ /answers/purpose/0"));
        tests.get(0).getExecutable().execute();
        assertEquals(1, targetExpectationCalls.get());
        assertEquals(0, scenarioExpectationCalls.get());
    }

    @Test
    void payload_keeps_null_and_removed_while_path_params_uuid_only_keep_scalar_mutations() {
        UUID agreementId = UUID.fromString("c0d9f3c0-9a43-4d8f-9a36-c97c870b13b9");
        var payloadEngine = new it.pagopa.infrastructure.fuzzing.DefaultFuzzEngine(
                createDecomposer(),
                objectMapper,
                new it.pagopa.infrastructure.fuzzing.JacksonFuzzMutationApplier(objectMapper),
                List.of(new it.pagopa.infrastructure.fuzzing.NullAndMissingRule(), new it.pagopa.infrastructure.fuzzing.ScalarRule())
        );
        var pathParamsEngine = new it.pagopa.infrastructure.fuzzing.DefaultFuzzEngine(
                createDecomposer(),
                objectMapper,
                new it.pagopa.infrastructure.fuzzing.JacksonFuzzMutationApplier(objectMapper),
                List.of(new it.pagopa.infrastructure.fuzzing.ScalarRule())
        );

        HttpContractValidator contract = new HttpContractValidator(
                objectMapper,
                payloadEngine,
                pathParamsEngine,
                createDecomposer(),
                completePolicy()
        );

        var tests = contract.apiCall(() -> new RecordingOper("op"))
                .payload(new Payload("valid"))
                .pathParams(Map.of("agreementId", agreementId))
                .tests()
                .toList();

        Map<String, List<String>> scenariosByScope = tests.stream().collect(Collectors.groupingBy(
                test -> test.getDisplayName().startsWith("[payload]") ? "payload" : "pathParams",
                Collectors.mapping(org.junit.jupiter.api.DynamicTest::getDisplayName, Collectors.toList())
        ));

        assertTrue(scenariosByScope.get("payload").stream().anyMatch(name -> name.contains("REMOVED")));
        assertTrue(scenariosByScope.get("payload").stream().anyMatch(name -> name.contains("REPLACED_WITH_NULL")));
        assertTrue(scenariosByScope.get("pathParams").stream().noneMatch(name -> name.contains("REMOVED")));
        assertTrue(scenariosByScope.get("pathParams").stream().noneMatch(name -> name.contains("REPLACED_WITH_NULL")));
        assertTrue(scenariosByScope.get("pathParams").stream().anyMatch(name -> name.contains("REPLACED_WITH_NIL_UUID")));
        assertTrue(scenariosByScope.get("pathParams").stream().anyMatch(name -> name.contains("REPLACED_WITH_MALFORMED_UUID")));
        assertTrue(tests.stream().noneMatch(test -> test.getDisplayName().equals("[pathParams] REMOVED @ <root>")));
        assertTrue(tests.stream().noneMatch(test -> test.getDisplayName().equals("[pathParams] REPLACED_WITH_NULL @ <root>")));
    }

    private HttpContractPolicy completePolicy() {
        HttpContractPolicy.Builder builder = HttpContractPolicy.builder().success(response -> {});
        for (FuzzScenario scenario : FuzzScenario.values()) {
            builder.scenario(scenario, response -> {});
        }
        return builder.build();
    }

    private NodePath path(String pointer) {
        try {
            Constructor<NodePath> constructor = NodePath.class.getDeclaredConstructor(String.class);
            constructor.setAccessible(true);
            return constructor.newInstance(pointer);
        } catch (Exception exception) {
            throw new AssertionError(exception);
        }
    }

    private ObjectGraphDecomposer createDecomposer() {
        try {
            Class<?> jackson = Class.forName(
                    "it.pagopa.infrastructure.objectgraph.JacksonObjectDecomposer"
            );
            Constructor<?> jacksonCtor = jackson.getDeclaredConstructor(ObjectMapper.class);
            jacksonCtor.setAccessible(true);
            Object objectDecomposer = jacksonCtor.newInstance(objectMapper);

            Class<?> objectDecomposerType = Class.forName(
                    "it.pagopa.infrastructure.objectgraph.ObjectDecomposer"
            );
            Class<?> defaultType = Class.forName(
                    "it.pagopa.infrastructure.objectgraph.DefaultObjectGraphDecomposer"
            );
            Constructor<?> defaultCtor = defaultType.getDeclaredConstructor(objectDecomposerType);
            defaultCtor.setAccessible(true);

            return (ObjectGraphDecomposer) defaultCtor.newInstance(objectDecomposer);
        } catch (Exception exception) {
            throw new AssertionError(exception);
        }
    }

    record Payload(String name) {}

    record PathParams(String agreementId) {}

    static class AnswersPayload {
        private final Map<String, List<String>> answers;

        AnswersPayload(Map<String, List<String>> answers) {
            this.answers = answers;
        }

        public Map<String, List<String>> getAnswers() {
            return answers;
        }
    }

    public static class RecordingOper {
        final String id;
        String capturedBody;
        Object pathAgreementId;

        RecordingOper(String id) {
            this.id = id;
        }

        public RecordingOper reqSpec(Consumer<RequestSpecBuilder> customizer) {
            customizer.accept(new CapturingBuilder(this));
            return this;
        }

        public RecordingOper agreementIdPath(Object agreementId) {
            this.pathAgreementId = agreementId;
            return this;
        }

        public <T> T execute(Function<Response, T> handler) {
            return handler.apply(Mockito.mock(Response.class));
        }
    }

    public static class FailingOper {
        public FailingOper reqSpec(Consumer<RequestSpecBuilder> customizer) {
            customizer.accept(new RequestSpecBuilder());
            return this;
        }

        public <T> T execute(Function<Response, T> handler) {
            Response response = Mockito.mock(Response.class);
            ValidatableResponse validatable = Mockito.mock(ValidatableResponse.class);

            Mockito.when(response.then()).thenReturn(validatable);
            Mockito.when(validatable.statusCode(ArgumentMatchers.anyInt()))
                    .thenThrow(new AssertionError("unexpected status"));
            Mockito.when(response.getStatusCode()).thenReturn(400);
            Mockito.when(response.asString()).thenReturn("{\"detail\":\"bad request\"}");

            return handler.apply(response);
        }
    }

    static class CapturingBuilder extends RequestSpecBuilder {
        private final RecordingOper owner;

        CapturingBuilder(RecordingOper owner) {
            this.owner = owner;
        }

        @Override
        public RequestSpecBuilder setBody(Object body) {
            owner.capturedBody = String.valueOf(body);
            return this;
        }

        @Override
        public RequestSpecBuilder setBody(String body) {
            owner.capturedBody = body;
            return this;
        }
    }
}