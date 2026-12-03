package it.frontend.e2e.framework.web.mocking;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static it.frontend.e2e.framework.web.mocking.MockConfiguration.*;
import static it.frontend.e2e.framework.web.mocking.MockingEngine.Action.*;
import static org.junit.jupiter.api.Assertions.*;

class MockingEngineTest {
    private static final Origin ORIGIN = Origin.parse("https://bff.example.test");
    private static final Scope SCOPE = new Scope(ORIGIN, "/api/");
    private static final Request FIRST = new Request("GET", ORIGIN, "/api/items", Map.of("offset", List.of("0"), "limit", List.of("10")));
    private static final Request SECOND = new Request("GET", ORIGIN, "/api/items", Map.of("offset", List.of("10"), "limit", List.of("10")));
    private static final Request ALLOW_REQUEST = new Request("GET", ORIGIN, "/api/session", Map.of());

    private static Response response(String text) {
        return new Response(200, Map.of("Content-Type", "application/json"), text.getBytes(StandardCharsets.UTF_8), 0, false);
    }

    private static String body(MockingEngine.Decision decision) {
        return new String(decision.response().body(), StandardCharsets.UTF_8);
    }

    private static MockConfiguration config() {
        return new MockConfiguration(List.of(SCOPE), List.of(ALLOW_REQUEST), List.of(
                new Rule("first", FIRST, response("first"), true),
                new Rule("second", SECOND, response("second"), false)), Map.of("first", response("updated")));
    }

    @Test void matchesActualRequestNotCallOrder() {
        var engine = new MockingEngine(config());
        var second = engine.decide("GET", "https://bff.example.test/api/items?limit=10&offset=10");
        assertEquals(MOCK, second.action());
        assertEquals("second", body(second));
        var first = engine.decide("GET", "https://BFF.EXAMPLE.TEST:443/api/items?limit=10&offset=0");
        assertEquals("first", body(first));
        engine.completed("GET", first);
        assertEquals("first", body(engine.decide("GET", "https://bff.example.test/api/items?offset=0&limit=10")));
        assertDoesNotThrow(engine::verify);
    }

    @Test void blocksWrongMethodPathMissingExtraAndWrongQueryWithoutLeakingValues() {
        var engine = new MockingEngine(config());
        assertEquals(BLOCK, engine.decide("POST", "https://bff.example.test/api/items?offset=0&limit=10").action());
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/items?offset=0").action());
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/items?offset=0&limit=10&token=secret-value").action());
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/items?offset=99&limit=10").action());
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/unknown").action());
        var error = assertThrows(AssertionError.class, engine::verify);
        assertTrue(error.getMessage().contains("violations=5"));
        assertFalse(error.getMessage().contains("secret-value"));
        assertFalse(engine.journal().toString().contains("secret-value"));
    }

    @Test void onlyExactAllowRulesPermitTrafficInsideScope() {
        var engine = new MockingEngine(config());
        var allow = engine.decide("GET", "https://bff.example.test/api/session");
        assertEquals(ALLOW, allow.action());
        engine.completed("GET", allow);
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/session?extra=1").action());
        assertEquals(BLOCK, engine.decide("POST", "https://bff.example.test/api/session").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/assets/main.js").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://another.example.test/api/items?offset=0&limit=10").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test:8443/api/items?offset=0&limit=10").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/api-other/items").action());
    }

    @Test void exactQueryMultimapHandlesEncodingAndRepeatedValues() {
        var request = new Request("GET", ORIGIN, "/api/search", Map.of("q", List.of("a b"), "tag", List.of("x", "y", "x")));
        var engine = new MockingEngine(new MockConfiguration(List.of(SCOPE), List.of(),
                List.of(new Rule("search", request, response("found"), false)), Map.of()));
        assertEquals(MOCK, engine.decide("GET", "https://bff.example.test/api/search?tag=y&q=a%20b&tag=x&tag=x").action());
        assertEquals(MOCK, engine.decide("GET", "https://bff.example.test/api/search?q=a+b&tag=x&tag=y&tag=x").action());
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/search?q=a+b&tag=x&tag=y").action());
    }

    @Test void refreshIsPersistentAndSessionLocalAndInFlightResponseIsStable() throws Exception {
        MockConfiguration cfg = config();
        var firstEngine = new MockingEngine(cfg);
        var otherEngine = new MockingEngine(cfg);
        String url = "https://bff.example.test/api/items?offset=0&limit=10";
        var inFlight = firstEngine.decide("GET", url);
        var executor = Executors.newFixedThreadPool(2);
        try {
            var a = executor.submit(() -> {
                firstEngine.onRefresh();
                for (int i = 0; i < 200; i++) assertEquals("updated", body(firstEngine.decide("GET", url)));
            });
            var b = executor.submit(() -> {
                for (int i = 0; i < 200; i++) assertEquals("first", body(otherEngine.decide("GET", url)));
            });
            a.get(5, TimeUnit.SECONDS);
            b.get(5, TimeUnit.SECONDS);
        } finally { executor.shutdownNow(); }
        assertEquals("first", body(inFlight));
        firstEngine.onRefresh();
        assertEquals("updated", body(firstEngine.decide("GET", url)));
        assertEquals("first", body(otherEngine.decide("GET", url)));
    }

    @Test void verifiesRequiredOnlyAfterSuccessfulDeliveryAndTransportFailureAlwaysFails() {
        var engine = new MockingEngine(config());
        var decision = engine.decide("GET", "https://bff.example.test/api/items?offset=0&limit=10");
        assertTrue(assertThrows(AssertionError.class, engine::verify).getMessage().contains("first"));
        engine.completed("GET", decision);
        assertDoesNotThrow(engine::verify);
        engine.transportFailure("GET", "second");
        assertThrows(AssertionError.class, engine::verify);
    }

    @Test void rejectsAmbiguityAndRulesOutsideScope() {
        Rule rule = new Rule("first", FIRST, response("first"), false);
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(SCOPE), List.of(FIRST), List.of(rule), Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(SCOPE), List.of(),
                List.of(rule, new Rule("different-id", FIRST, response("x"), false)), Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(SCOPE), List.of(),
                List.of(rule), Map.of("missing-id", response("x"))));
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(new Scope(ORIGIN, "/else/")),
                List.of(), List.of(rule), Map.of()));
    }

    @Test void responseBodyIsDefensivelyCopied() {
        byte[] source = {1, 2, 3};
        var response = new Response(200, Map.of(), source, 0, false);
        source[0] = 9;
        response.body()[1] = 9;
        assertArrayEquals(new byte[]{1, 2, 3}, response.body());
    }
}
