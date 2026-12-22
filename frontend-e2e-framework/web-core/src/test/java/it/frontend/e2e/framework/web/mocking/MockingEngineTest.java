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
    private static final Scope ITEMS = new Scope(ORIGIN, "GET", "/api/items");
    private static final Scope SESSION = new Scope(ORIGIN, "GET", "/api/session");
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
        return new MockConfiguration(List.of(ITEMS, SESSION), List.of(ALLOW_REQUEST), List.of(
                new Rule("first", FIRST, response("first"), true),
                new Rule("second", SECOND, response("second"), false)), Map.of("first", response("updated")));
    }

    @Test void unrelatedGoneRequestIsAuditedWithoutHidingOtherQualityViolations() {
        var engine = new MockingEngine(config());
        var required = engine.decide("GET", "https://bff.example.test/api/items?offset=0&limit=10");
        engine.completed("GET", required);
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/ui/app.js").action());
        engine.outOfScopeGone("GET");
        assertTrue(engine.report().contains("OUT_OF_SCOPE_GONE=1"));
        assertTrue(engine.report().contains("violations=0"));
        assertDoesNotThrow(engine::verify);

        engine.transportFailure("GET", "first");
        assertThrows(AssertionError.class, engine::verify);

        var missing = new MockingEngine(config());
        missing.outOfScopeGone("GET");
        assertTrue(assertThrows(AssertionError.class, missing::verify).getMessage()
                .contains("missing required mocks=[first]"));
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

    @Test void blocksMissingExtraAndWrongQueryWithoutLeakingValues() {
        var engine = new MockingEngine(config());
        assertEquals(OUT_OF_SCOPE, engine.decide("POST", "https://bff.example.test/api/items?offset=0&limit=10").action());
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/items?offset=0").action());
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/items?offset=0&limit=10&token=secret-value").action());
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/items?offset=99&limit=10").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/api/unknown").action());
        var error = assertThrows(AssertionError.class, engine::verify);
        assertTrue(error.getMessage().contains("violations=3"));
        assertFalse(error.getMessage().contains("secret-value"));
        assertFalse(engine.journal().toString().contains("secret-value"));
    }

    @Test void onlyExactAllowRulesPermitTrafficInsideScope() {
        var engine = new MockingEngine(config());
        var allow = engine.decide("GET", "https://bff.example.test/api/session");
        assertEquals(ALLOW, allow.action());
        engine.completed("GET", allow);
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/session?extra=1").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("POST", "https://bff.example.test/api/session").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/assets/main.js").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://another.example.test/api/items?offset=0&limit=10").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test:8443/api/items?offset=0&limit=10").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/api-other/items").action());
    }

    @Test void exactQueryMultimapHandlesEncodingAndRepeatedValues() {
        var request = new Request("GET", ORIGIN, "/api/search", Map.of("q", List.of("a b"), "tag", List.of("x", "y", "x")));
        var engine = new MockingEngine(new MockConfiguration(List.of(new Scope(ORIGIN, "GET", "/api/search")), List.of(),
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
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(ITEMS), List.of(FIRST), List.of(rule), Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(ITEMS), List.of(),
                List.of(rule, new Rule("different-id", FIRST, response("x"), false)), Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(ITEMS), List.of(),
                List.of(rule), Map.of("missing-id", response("x"))));
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(new Scope(ORIGIN, "GET", "/else/")),
                List.of(), List.of(rule), Map.of()));
    }

    @Test void matchesWildcardAndFinitePathConstraintsWithoutCapturingOtherOperations() {
        var all = PathPattern.template("/api/services/{serviceId}/descriptors/{descriptorId}", Map.of());
        var selected = PathPattern.template(all.template(), Map.of("serviceId", List.of("a", "b")));
        var allowed = PathPattern.template(all.template(), Map.of("serviceId", List.of("c"), "descriptorId", List.of("x")));
        var rule = new Request("GET", ORIGIN, selected, Map.of("q", List.of("1")));
        var pass = new Request("GET", ORIGIN, allowed, Map.of());
        var engine = new MockingEngine(new MockConfiguration(List.of(new Scope(ORIGIN, "GET", all)),
                List.of(pass), List.of(new Rule("descriptors", rule, response("same"), true)), Map.of()));
        var matched = engine.decide("GET", "https://bff.example.test/api/services/a/descriptors/v1?q=1");
        assertEquals(MOCK, matched.action());
        assertThrows(AssertionError.class, engine::verify);
        engine.completed("GET", matched);
        assertDoesNotThrow(engine::verify); // once per rule, not once per accepted value
        assertEquals("same", body(engine.decide("GET", "https://bff.example.test/api/services/b/descriptors/v2?q=1")));
        assertEquals(ALLOW, engine.decide("GET", "https://bff.example.test/api/services/c/descriptors/x").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("POST", "https://bff.example.test/api/services/a/descriptors/v1?q=1").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/api/services/a/descriptors/v1/extra?q=1").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/api/services/a/descriptors/").action());
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/services/a/descriptors/v1?q=2").action());
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/services/c/descriptors/y").action());
        assertThrows(AssertionError.class, engine::verify);
    }

    @Test void rejectsIntersectingMatchersButAllowsIndependentPassThrough() {
        var all = PathPattern.template("/api/items/{id}", Map.of());
        var left = PathPattern.template(all.template(), Map.of("id", List.of("a", "b")));
        var right = PathPattern.template(all.template(), Map.of("id", List.of("b", "c")));
        var disjoint = PathPattern.template(all.template(), Map.of("id", List.of("c")));
        var scope = new Scope(ORIGIN, "GET", all);
        var rule = new Rule("left", new Request("GET", ORIGIN, left, Map.of()), response("left"), false);
        var overlap = new Rule("right", new Request("GET", ORIGIN, right, Map.of()), response("right"), false);
        var exact = new Request("GET", ORIGIN, "/api/items/b", Map.of());
        assertThrows(IllegalArgumentException.class,
                () -> new MockConfiguration(List.of(scope), List.of(), List.of(rule, overlap), Map.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new MockConfiguration(List.of(scope), List.of(exact), List.of(rule), Map.of()));
        assertDoesNotThrow(() -> new MockConfiguration(
                List.of(new Scope(ORIGIN, "GET", left)), List.of(new Request("GET", ORIGIN, disjoint, Map.of())), List.of(rule), Map.of()));
        assertDoesNotThrow(() -> new MockConfiguration(List.of(scope),
                List.of(new Request("GET", ORIGIN, disjoint, Map.of())), List.of(rule), Map.of()));
        assertDoesNotThrow(() -> new MockConfiguration(List.of(scope), List.of(), List.of(rule,
                new Rule("same-path-other-query", new Request("GET", ORIGIN, right, Map.of("limit", List.of("1"))), response("right"), false)), Map.of()));
    }

    @Test void pathPatternRejectsUnsupportedTemplatesAndMatchesEncodedValuesLiterally() {
        assertThrows(IllegalArgumentException.class, () -> PathPattern.template("/api/{id}.json", Map.of()));
        assertThrows(IllegalArgumentException.class, () -> PathPattern.template("/api/{id}/{id}", Map.of()));
        assertThrows(IllegalArgumentException.class, () -> PathPattern.template("/api/{id}", Map.of("other", List.of("a"))));
        assertThrows(IllegalArgumentException.class, () -> PathPattern.template("/api/{id}", Map.of("id", List.of())));
        assertThrows(IllegalArgumentException.class, () -> PathPattern.template("/api/{id}", Map.of("id", List.of("a/b"))));
        assertThrows(IllegalArgumentException.class, () -> PathPattern.template("/api/{id}", Map.of("id", List.of("%2E%2e"))));
        var encoded = PathPattern.template("/api/{id}", Map.of("id", List.of("a%2Fb", "a%20b", "a%2Bb")));
        assertTrue(encoded.matches("/api/a%2Fb"));
        assertTrue(encoded.matches("/api/a%20b"));
        assertTrue(encoded.matches("/api/a%2Bb"));
        assertFalse(encoded.matches("/api/a/b"));
        assertFalse(encoded.matches("/api/a+b"));
        assertFalse(encoded.matches("/api/"));
    }

    @Test void forbiddenOnlyConfigurationBlocksAttemptsAndReportsTheRuleWithoutLeakingQuery() {
        var path = PathPattern.template("/api/items/{id}", Map.of("id", List.of("a", "b")));
        var forbidden = new ForbiddenRule("no-delete", new Request("DELETE", ORIGIN, path, Map.of()));
        var cfg = new MockConfiguration(List.of(), List.of(), List.of(), Map.of(), List.of(forbidden));
        var engine = new MockingEngine(cfg);
        assertDoesNotThrow(engine::verify);
        assertEquals(OUT_OF_SCOPE, engine.decide("DELETE", "https://bff.example.test/api/items/c").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/api/items/a").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("DELETE", "https://another.example.test/api/items/a").action());
        assertDoesNotThrow(engine::verify);
        var denied = engine.decide("DELETE", "https://bff.example.test/api/items/a?token=secret-value");
        assertEquals(BLOCK, denied.action());
        assertEquals("no-delete", denied.ruleId());
        // The attempt itself is a violation, even before a successful browser abort.
        var error = assertThrows(AssertionError.class, engine::verify);
        assertTrue(error.getMessage().contains("FORBIDDEN"));
        assertTrue(error.getMessage().contains("no-delete"));
        assertFalse(error.getMessage().contains("secret-value"));
        assertEquals("FORBIDDEN", engine.journal().get(0).outcome());
        assertFalse(engine.journal().toString().contains("secret-value"));
        assertDoesNotThrow(new MockingEngine(cfg)::verify); // independent session
        engine.onRefresh();
        assertEquals(BLOCK, engine.decide("DELETE", "https://bff.example.test/api/items/b").action());
        assertThrows(AssertionError.class, engine::verify);
    }

    @Test void forbiddenQuerySelectorDoesNotExpandAStandaloneRule() {
        var forbidden = new ForbiddenRule("no-search", new Request("GET", ORIGIN, "/api/search", Map.of("q", List.of("a b"), "tag", List.of("x", "y"))));
        var engine = new MockingEngine(new MockConfiguration(List.of(), List.of(), List.of(), Map.of(), List.of(forbidden)));
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/api/search?q=a+b").action());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/api/search?q=a+b&tag=x&tag=y&extra=1").action());
        assertDoesNotThrow(engine::verify);
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/search?tag=y&q=a%20b&tag=x").action());
        assertThrows(AssertionError.class, engine::verify);
    }

    @Test void forbiddenRulesCanCoexistWithDisjointMocksAndPassThrough() {
        var all = PathPattern.template("/api/items/{id}", Map.of());
        var response = new Rule("mock", new Request("GET", ORIGIN, "/api/items/a", Map.of()), response("mocked"), true);
        var forbidden = new ForbiddenRule("no-b", new Request("GET", ORIGIN, "/api/items/b", Map.of()));
        var pass = new Request("GET", ORIGIN, "/api/items/c", Map.of());
        var engine = new MockingEngine(new MockConfiguration(List.of(new Scope(ORIGIN, "GET", all)),
                List.of(pass), List.of(response), Map.of(), List.of(forbidden)));
        var mock = engine.decide("GET", "https://bff.example.test/api/items/a");
        assertEquals(MOCK, mock.action());
        engine.completed("GET", mock);
        assertEquals(ALLOW, engine.decide("GET", "https://bff.example.test/api/items/c").action());
        assertDoesNotThrow(engine::verify);
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/items/b?extra=1").action());
        assertEquals(BLOCK, engine.decide("GET", "https://bff.example.test/api/items/unknown").action());
        assertEquals("FORBIDDEN", engine.journal().get(1).outcome());
        assertEquals("UNEXPECTED", engine.journal().get(2).outcome());
        assertThrows(AssertionError.class, engine::verify);
    }

    @Test void rejectsForbiddenOverlapsAndDuplicateIdsEvenAcrossOperationTemplates() {
        var path = PathPattern.template("/api/items/{id}", Map.of());
        var forbidden = new ForbiddenRule("no-item", new Request("GET", ORIGIN, path, Map.of()));
        var request = new Request("GET", ORIGIN, "/api/items/a", Map.of("limit", List.of("2")));
        var scope = new Scope(ORIGIN, "GET", path);
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(scope), List.of(),
                List.of(new Rule("mock", request, response("x"), false)), Map.of(), List.of(forbidden)));
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(), List.of(request),
                List.of(), Map.of(), List.of(forbidden)));
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(), List.of(),
                List.of(), Map.of(), List.of(forbidden, new ForbiddenRule("other", request))));
        var disjoint = new ForbiddenRule("no-item", new Request("DELETE", ORIGIN, path, Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new MockConfiguration(List.of(), List.of(),
                List.of(), Map.of(), List.of(forbidden, disjoint)));
    }

    @Test void passThroughOnlyCanBeObservedWithoutAResponseOrGuard() {
        var engine = new MockingEngine(new MockConfiguration(List.of(), List.of(ALLOW_REQUEST), List.of(), Map.of()));
        var allowed = engine.decide("GET", "https://bff.example.test/api/session");
        assertEquals(ALLOW, allowed.action());
        engine.completed("GET", allowed);
        assertEquals("ALLOWED", engine.journal().get(0).outcome());
        assertEquals(OUT_OF_SCOPE, engine.decide("GET", "https://bff.example.test/api/session?extra=1").action());
        assertDoesNotThrow(engine::verify);
    }

    @Test void responseBodyIsDefensivelyCopied() {
        byte[] source = {1, 2, 3};
        var response = new Response(200, Map.of(), source, 0, false);
        source[0] = 9;
        response.body()[1] = 9;
        assertArrayEquals(new byte[]{1, 2, 3}, response.body());
    }
}
