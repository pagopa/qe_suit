package it.frontend.e2e.framework.web.mocking;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MockingEngineResponseSequenceTest {

    private static final String URL = "https://bff.example.invalid/dashboard";
    private static final String ID = "dashboard";
    private static final MockConfiguration.Origin ORIGIN = MockConfiguration.Origin.parse("https://bff.example.invalid");
    private static final MockConfiguration.Scope SCOPE = new MockConfiguration.Scope(ORIGIN, "GET", "/dashboard");
    private static final MockConfiguration.Request REQUEST =
            new MockConfiguration.Request("GET", ORIGIN, "/dashboard", Map.of());

    @Test
    void advancesOnlyAfterSuccessfulDeliveryAndRepeatsLastResponse() {
        var engine = new MockingEngine(configuration());
        var first = engine.decide("GET", URL);
        var concurrent = engine.decide("GET", URL);
        assertEquals("7", body(first));
        assertEquals("7", body(concurrent));
        assertEquals(2L, engine.requestCount(ID));
        assertThrows(AssertionError.class, engine::verify);

        engine.completed("GET", first);
        assertThrows(AssertionError.class, engine::verify);
        var second = engine.decide("GET", URL);
        assertEquals("9", body(second));
        engine.completed("GET", concurrent);
        assertThrows(AssertionError.class, engine::verify);
        engine.completed("GET", second);
        assertDoesNotThrow(engine::verify);
        assertEquals("9", body(engine.decide("GET", URL)));
        assertEquals(4L, engine.requestCount(ID));
    }

    @Test
    void sequenceStateIsIndependentForEveryEngine() {
        var configuration = configuration();
        var first = new MockingEngine(configuration);
        first.completed("GET", first.decide("GET", URL));
        first.completed("GET", first.decide("GET", URL));
        first.verify();

        var second = new MockingEngine(configuration);
        assertEquals(0L, second.requestCount(ID));
        assertEquals("7", body(second.decide("GET", URL)));
        assertThrows(AssertionError.class, second::verify);
        assertThrows(IllegalArgumentException.class, () -> second.requestCount("unknown"));
    }

    @Test
    void responseSequenceCannotBeCombinedWithRefreshReplacement() {
        var rule = configuration().mocks().get(0);
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(
                List.of(SCOPE), List.of(), List.of(rule), Map.of(ID, response("11"))));
    }

    @Test
    void anUnmatchedQueryStillViolatesTheQualityGate() {
        var engine = new MockingEngine(configuration());
        assertEquals(MockingEngine.Action.BLOCK, engine.decide("GET", URL + "?q=unexpected").action());
        assertEquals(0L, engine.requestCount(ID));
        engine.completed("GET", engine.decide("GET", URL));
        engine.completed("GET", engine.decide("GET", URL));
        assertThrows(AssertionError.class, engine::verify);
    }

    private MockConfiguration configuration() {
        var rule = new MockConfiguration.Rule(ID, REQUEST, response("7"), true, List.of(response("9")));
        return new MockConfiguration(List.of(SCOPE), List.of(), List.of(rule), Map.of());
    }

    private MockConfiguration.Response response(String value) {
        return new MockConfiguration.Response(200, Map.of("Content-Type", "application/json"),
                value.getBytes(StandardCharsets.UTF_8), 0, false);
    }

    private String body(MockingEngine.Decision decision) {
        assertEquals(MockingEngine.Action.MOCK, decision.action());
        return new String(decision.response().body(), StandardCharsets.UTF_8);
    }
}
