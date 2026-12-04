package it.pagopa.infrastructure.suit.mocking;

import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import it.frontend.e2e.framework.web.mocking.MockingEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static it.pagopa.infrastructure.suit.mocking.OperationMetadata.*;
import static org.junit.jupiter.api.Assertions.*;

class ApiMockBuilderTest {
    private static final String BASE = "https://mock.example.invalid:8443/bff";
    private static final String URL = BASE + "/items/a%20b?tags=x%2Cy&limit=2&repeat=v&repeat=u";

    public static class Item {
        private final String name;
        public Item(String name) { this.name = name; }
        public String getName() { return name; }
    }
    public static class ValidItem extends Item { public ValidItem() { super("valid"); } }
    public static class InvalidItem extends Item {
        public InvalidItem() { super("invalid"); }
        public String getNotInContract() { return "extra"; }
    }
    public record Problem(String detail) {}

    private static final ApiOperation GET = () -> new OperationMetadata("getItem", "GET", "/items/{id}",
            List.of(new Parameter("id", "path", true, "simple", false, false, false, "{}"),
                    new Parameter("limit", "query", true, "form", true, false, false, "{}"),
                    new Parameter("tags", "query", false, "form", false, false, true, "{}"),
                    new Parameter("repeat", "query", false, "form", true, false, true, "{}")),
            List.of(new Response("200", "application/json", PayloadType.json(Item.class), "{}"),
                    new Response("404", "application/problem+json", PayloadType.json(Problem.class), "{}"),
                    new Response("default", "application/problem+json", PayloadType.json(Problem.class), "{}")));
    private static final ApiOperation DELETE = () -> new OperationMetadata("deleteItem", "DELETE", "/items/{id}",
            List.of(), List.of(new Response("204", "", PayloadType.empty(), "{}")));
    private static final ApiOperation DESCRIPTOR = () -> new OperationMetadata("getDescriptor", "GET", "/services/{serviceId}/descriptors/{descriptorId}",
            List.of(new Parameter("serviceId", "path", true, "simple", false, false, false, "{}"),
                    new Parameter("descriptorId", "path", true, "simple", false, false, false, "{}")),
            List.of(new Response("200", "application/json", PayloadType.json(Item.class), "{}")));
    private static final ApiOperation DOWNLOAD = () -> new OperationMetadata("download", "GET", "/items/download", List.of(),
            List.of(new Response("200", "application/octet-stream", PayloadType.binary(), "{}")));
    private static final ApiOperation LIST = () -> new OperationMetadata("list", "GET", "/items", List.of(),
            List.of(new Response("200", "application/json", PayloadType.array(PayloadType.json(Item.class)), "{}")));

    private ApiMockBuilder builder() {
        return new ApiMockBuilder(s -> s.replace("${bff}", BASE + "/"))
                .baseUrl("${bff}");
    }
    private ApiMockBuilder.RuleBuilder get(ApiMockBuilder builder) {
        return builder.on(GET).pathParam("id", "a b").query("limit", 2)
                .query("tags", "x", "y").query("repeat", "u", "v");
    }

    @Test void buildsExactRequestsAndRefreshResponsesForTheExistingEngine() {
        var builder = builder();
        get(builder).id("item").mustBeCalled().respondWith(new Item("before"))
                .onRefresh(r -> r.respondWith(new Item("after")).delay(Duration.ofMillis(100)));
        builder.on(DELETE).pathParam("id", "allowed").passThrough();
        var engine = new MockingEngine(builder.build());
        var before = engine.decide("GET", URL);
        assertEquals(MockingEngine.Action.MOCK, before.action());
        assertEquals("{\"name\":\"before\"}", new String(before.response().body(), StandardCharsets.UTF_8));
        assertEquals("application/json", before.response().headers().get("Content-Type"));
        assertEquals(MockingEngine.Action.ALLOW, engine.decide("DELETE", BASE + "/items/allowed").action());
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("GET", BASE + "/items-other").action());
        engine.completed("GET", before);
        engine.onRefresh();
        var after = engine.decide("GET", URL);
        assertEquals("{\"name\":\"after\"}", new String(after.response().body(), StandardCharsets.UTF_8));
        assertEquals(100L, after.response().delayMs());
        assertEquals(0L, before.response().delayMs());
        engine.verify();
        assertEquals(MockingEngine.Action.BLOCK, engine.decide("GET", URL + "&unexpected=1").action());
        assertThrows(AssertionError.class, engine::verify);
    }

    @Test void checksStatusAndPayloadTypeIncludingSubclassesAndArrays() {
        var valid = builder();
        get(valid).respondWith(new ValidItem());
        valid.on(LIST).respondWith(List.of(new Item("first"), new Item("second")));
        assertEquals(2, valid.build().mocks().size());
        var invalid = builder();
        get(invalid).respondWith(new Problem("wrong DTO"));
        assertThrows(IllegalArgumentException.class, invalid::build);
        var extra = builder();
        get(extra).respondWith(new InvalidItem());
        assertThrows(IllegalArgumentException.class, extra::build);
        var array = builder();
        array.on(LIST).respondWith(List.of(new Problem("wrong item")));
        assertThrows(IllegalArgumentException.class, array::build);
        var exactStatus = builder();
        get(exactStatus).status(200).respondWith(new Problem("must not match default"));
        assertThrows(IllegalArgumentException.class, exactStatus::build);
        var error = builder();
        get(error).status(404).respondWith(new Problem("not found"));
        var response = error.build().mocks().get(0).response();
        assertEquals(404, response.status());
        assertEquals("application/problem+json", response.headers().get("Content-Type"));
    }

    @Test void supportsEmptyBinaryNetworkAndDeliberateRawResponses() {
        var b = builder();
        b.on(DELETE).pathParam("id", "empty").respondWithoutBody();
        b.on(DOWNLOAD).respondWithBytes(new byte[]{1, 2, 3});
        get(b).simulateNetworkError().delay(Duration.ofMillis(50));
        b.on(LIST).rawResponse(503, "text/plain", "broken".getBytes(StandardCharsets.UTF_8));
        var rules = b.build().mocks();
        assertEquals(204, rules.get(0).response().status());
        assertEquals(0, rules.get(0).response().body().length);
        assertArrayEquals(new byte[]{1, 2, 3}, rules.get(1).response().body());
        assertTrue(rules.get(2).response().networkError());
        assertEquals(503, rules.get(3).response().status());
    }

    @Test void fileResponsePreservesBytesAndRejectsUnreadableFile(@TempDir Path temp) throws Exception {
        byte[] expected = {0, 1, (byte) 255, 13, 10};
        Path file = temp.resolve("export.bin");
        Files.write(file, expected);
        var b = builder();
        b.on(DOWNLOAD).respondWithFile(file)
                .header("Content-Disposition", "attachment; filename=export.bin");
        var response = b.build().mocks().get(0).response();
        assertArrayEquals(expected, response.body());
        assertEquals("application/octet-stream", response.headers().get("Content-Type"));
        assertEquals("attachment; filename=export.bin", response.headers().get("Content-Disposition"));
        assertThrows(IllegalArgumentException.class,
                () -> builder().on(DOWNLOAD).respondWithFile(temp.resolve("missing.bin")));
    }

    @Test void refreshReplacesEntireResponseIncludingStatusAndHeaders() {
        var b = builder();
        get(b).mustBeCalled().header("X-Fixture", "initial").respondWith(new Item("before"))
                .onRefresh(r -> r.status(404).respondWith(new Problem("after")));
        var engine = new MockingEngine(b.build());
        var before = engine.decide("GET", URL);
        assertEquals(200, before.response().status());
        assertEquals("initial", before.response().headers().get("X-Fixture"));
        assertEquals("application/json", before.response().headers().get("Content-Type"));
        engine.completed("GET", before);
        engine.onRefresh();
        var after = engine.decide("GET", URL).response();
        assertEquals(404, after.status());
        assertEquals("application/problem+json", after.headers().get("Content-Type"));
        assertFalse(after.headers().containsKey("X-Fixture"));
        assertEquals("{\"detail\":\"after\"}", new String(after.body(), StandardCharsets.UTF_8));
        engine.verify();
    }

    @Test void resolvesBaseUrlsAndKeepsRulesBoundToTheirOwnOrigins() {
        String otherBase = "https://other.example.invalid/bff";
        var b = new ApiMockBuilder(s -> s.replace("${first}", BASE).replace("${second}", otherBase));
        b.baseUrl("${first}");
        b.on(LIST).respondWith(List.of(new Item("first")));
        b.baseUrl("${second}");
        b.on(LIST).respondWith(List.of(new Item("second")));
        var engine = new MockingEngine(b.build());
        var first = engine.decide("GET", BASE + "/items");
        var second = engine.decide("GET", otherBase + "/items");
        assertEquals(MockingEngine.Action.MOCK, first.action());
        assertEquals(MockingEngine.Action.MOCK, second.action());
        assertEquals("[{\"name\":\"first\"}]", new String(first.response().body(), StandardCharsets.UTF_8));
        assertEquals("[{\"name\":\"second\"}]", new String(second.response().body(), StandardCharsets.UTF_8));
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE,
                engine.decide("GET", "https://unrelated.example.invalid/bff/items").action());
        assertThrows(IllegalArgumentException.class,
                () -> new ApiMockBuilder(s -> s).baseUrl("${missing}"));
    }

    @Test void rejectsInvalidMatchingAndAmbiguousConfiguration() {
        var missing = builder(); missing.on(GET).respondWith(new Item("x")); // required query, not path, is missing
        assertThrows(IllegalArgumentException.class, missing::build);
        assertThrows(IllegalArgumentException.class, () -> builder().on(GET).query("unknown", 1));
        assertThrows(IllegalArgumentException.class, () -> builder().on(GET).query("limit", 1, 2));
        var duplicate = builder(); get(duplicate).respondWith(new Item("x")); get(duplicate).respondWith(new Item("y"));
        assertThrows(IllegalArgumentException.class, duplicate::build);
        var allowed = builder(); get(allowed).respondWith(new Item("x")).passThrough();
        assertThrows(IllegalArgumentException.class, allowed::build);
        assertThrows(IllegalArgumentException.class, () -> new ApiMockBuilder(s -> s).baseUrl(BASE + "?secret=x"));
    }

    @Test void implicitScopeMatchesTheOperationButNotOtherMethodsOrSubpaths() {
        var b = builder();
        b.on(GET).pathParam("id", "a b").query("limit", 2).respondWith(new Item("one")).mustBeCalled();
        var config = b.build();
        assertEquals(1, config.scope().size());
        var engine = new MockingEngine(config);
        var matched = engine.decide("GET", BASE + "/items/a%20b?limit=2");
        assertEquals(MockingEngine.Action.MOCK, matched.action());
        assertThrows(AssertionError.class, engine::verify);
        engine.completed("GET", matched);
        assertDoesNotThrow(engine::verify);
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("DELETE", BASE + "/items/a%20b").action());
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("GET", BASE + "/items/a%20b/details").action());
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("GET", BASE + "/items").action());
        assertEquals(MockingEngine.Action.BLOCK, engine.decide("GET", BASE + "/items/other?limit=2").action());
        assertEquals(MockingEngine.Action.BLOCK, engine.decide("GET", BASE + "/items/a%20b?limit=3").action());
        assertThrows(AssertionError.class, engine::verify);
    }

    @Test void wildcardAndFinitePathSelectionsCanBeCombinedWithoutChangingPayloads() {
        var b = builder();
        b.on(GET).query("limit", 2).respondWith(new Item("any-id"));
        var ids = new java.util.ArrayList<>(List.of("v1", "v2"));
        b.on(DESCRIPTOR).pathParam("serviceId", List.of("a", "b"))
                .pathParam("descriptorId", ids).respondWith(new Item("selected"));
        b.on(DESCRIPTOR).pathParam("serviceId", "c").respondWith(new Item("any-descriptor"));
        ids.add("unexpected"); // caller-owned collection cannot expand the matcher
        var engine = new MockingEngine(b.build());
        for (String id : List.of("one", "two", "a%2Fb", "%C3%A8")) {
            var decision = engine.decide("GET", BASE + "/items/" + id + "?limit=2");
            assertEquals(MockingEngine.Action.MOCK, decision.action());
            assertEquals("{\"name\":\"any-id\"}", new String(decision.response().body(), StandardCharsets.UTF_8));
        }
        for (String service : List.of("a", "b")) {
            for (String version : List.of("v1", "v2")) {
                assertEquals(MockingEngine.Action.MOCK,
                        engine.decide("GET", BASE + "/services/" + service + "/descriptors/" + version).action());
            }
        }
        assertEquals(MockingEngine.Action.MOCK, engine.decide("GET", BASE + "/services/c/descriptors/new").action());
        assertEquals(MockingEngine.Action.BLOCK, engine.decide("GET", BASE + "/services/a/descriptors/unexpected").action());
        assertEquals(MockingEngine.Action.BLOCK, engine.decide("GET", BASE + "/services/other/descriptors/v1").action());
    }

    @Test void forbidsSelectedIdsAndAllowsDisjointPassThroughWithoutAResponse() {
        var b = builder();
        b.on(DELETE).id("no-delete").pathParam("id", List.of("a", "b")).mustNotBeCalled();
        b.on(DELETE).pathParam("id", "real").passThrough();
        var configuration = b.build();
        assertTrue(configuration.mocks().isEmpty());
        assertTrue(configuration.scope().isEmpty());
        var engine = new MockingEngine(configuration);
        assertDoesNotThrow(engine::verify);
        assertEquals(MockingEngine.Action.ALLOW, engine.decide("DELETE", BASE + "/items/real").action());
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("DELETE", BASE + "/items/c").action());
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("GET", BASE + "/items/b").action());
        assertDoesNotThrow(engine::verify);
        var forbidden = engine.decide("DELETE", BASE + "/items/b?unexpected=1");
        assertEquals(MockingEngine.Action.BLOCK, forbidden.action());
        assertEquals("no-delete", forbidden.ruleId());
        assertTrue(assertThrows(AssertionError.class, engine::verify).getMessage().contains("FORBIDDEN"));
    }

    @Test void prohibitionWithoutQueryCoversEvenInvalidOrUnexpectedQueries() {
        var b = builder();
        // GET declares a required limit parameter. Omitting it is valid for a prohibition.
        b.on(GET).mustNotBeCalled();
        var engine = new MockingEngine(b.build());
        assertDoesNotThrow(engine::verify);
        assertEquals(MockingEngine.Action.BLOCK, engine.decide("GET", BASE + "/items/a").action());
        assertEquals(MockingEngine.Action.BLOCK, engine.decide("GET", BASE + "/items/b?limit=2&extra=1").action());
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("DELETE", BASE + "/items/a").action());
        assertThrows(AssertionError.class, engine::verify);
    }

    @Test void prohibitionWithQueryIsExactAndDoesNotBroadenOtherTraffic() {
        var b = builder();
        b.on(GET).pathParam("id", "a b").query("limit", 2).query("repeat", "x", "y").mustNotBeCalled();
        var engine = new MockingEngine(b.build());
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("GET", BASE + "/items/a%20b?limit=3").action());
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("GET", BASE + "/items/a%20b?limit=2&repeat=x&repeat=y&extra=1").action());
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("GET", BASE + "/items/other?limit=2&repeat=x&repeat=y").action());
        assertDoesNotThrow(engine::verify);
        assertEquals(MockingEngine.Action.BLOCK,
                engine.decide("GET", BASE + "/items/a%20b?repeat=y&limit=2&repeat=x").action());
        assertThrows(AssertionError.class, engine::verify);
    }

    @Test void passThroughCanStandAloneAndDoesNotGuardUnrelatedRequests() {
        var b = builder();
        b.on(DELETE).pathParam("id", "a").passThrough();
        var engine = new MockingEngine(b.build());
        assertEquals(MockingEngine.Action.ALLOW, engine.decide("DELETE", BASE + "/items/a").action());
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("DELETE", BASE + "/items/b").action());
        assertEquals(MockingEngine.Action.OUT_OF_SCOPE, engine.decide("DELETE", BASE + "/items/a?extra=1").action());
        assertDoesNotThrow(engine::verify);
    }

    @Test void rejectsConflictingProhibitionModesInEitherDeclarationOrder() {
        List<java.util.function.Consumer<ApiMockBuilder.RuleBuilder>> conflicting = List.of(
                r -> r.respondWith(new Item("x")), r -> r.mustBeCalled(), r -> r.passThrough(),
                r -> r.respondWithoutBody(), r -> r.simulateNetworkError(), r -> r.status(204),
                r -> r.mediaType("application/json"), r -> r.header("X-Test", "x"),
                r -> r.delay(Duration.ZERO), r -> r.onRefresh(refresh -> refresh.respondWithoutBody()),
                r -> r.respondWithBytes(new byte[]{1}), r -> r.rawResponse(500, "text/plain", new byte[0]));
        for (var conflict : conflicting) {
            var first = builder();
            conflict.accept(first.on(DELETE).mustNotBeCalled());
            assertThrows(IllegalArgumentException.class, first::build);
            var second = builder();
            var rule = second.on(DELETE);
            conflict.accept(rule);
            rule.mustNotBeCalled();
            assertThrows(IllegalArgumentException.class, second::build);
        }
        assertThrows(IllegalArgumentException.class, () -> builder().build());
    }

    @Test void rejectsProhibitionsOverlappingMocksPassThroughOrOtherProhibitions() {
        var mock = builder();
        mock.on(GET).query("limit", 2).rawResponse(200, "application/json", new byte[0]);
        mock.on(GET).pathParam("id", "a").mustNotBeCalled();
        assertThrows(IllegalArgumentException.class, mock::build);
        var pass = builder();
        pass.on(GET).pathParam("id", "a").query("limit", 2).passThrough();
        pass.on(GET).pathParam("id", List.of("a", "b")).mustNotBeCalled();
        assertThrows(IllegalArgumentException.class, pass::build);
        var duplicate = builder();
        duplicate.on(GET).mustNotBeCalled();
        duplicate.on(GET).pathParam("id", "a").query("limit", 2).mustNotBeCalled();
        assertThrows(IllegalArgumentException.class, duplicate::build);
        var disjoint = builder();
        disjoint.on(GET).pathParam("id", "a").query("limit", 1).mustNotBeCalled();
        disjoint.on(GET).pathParam("id", "a").query("limit", 2).passThrough();
        assertDoesNotThrow(disjoint::build);
    }

    @Test void rejectsWildcardFiniteAndPassThroughOverlapsEvenAcrossOperations() {
        var wildcard = builder();
        wildcard.on(GET).query("limit", 2).respondWith(new Item("all"));
        wildcard.on(GET).pathParam("id", "a").query("limit", 2).respondWith(new Item("specific"));
        assertThrows(IllegalArgumentException.class, wildcard::build);
        var lists = builder();
        lists.on(GET).pathParam("id", List.of("a", "b")).query("limit", 2).respondWith(new Item("left"));
        lists.on(GET).pathParam("id", List.of("b", "c")).query("limit", 2).passThrough();
        assertThrows(IllegalArgumentException.class, lists::build);
        var literal = builder();
        literal.on(GET).query("limit", 2).respondWith(new Item("all"));
        ApiOperation fixed = () -> new OperationMetadata("getFixed", "GET", "/items/fixed", List.of(), GET.metadata().responses());
        // Same raw HTTP request, even though the operation IDs differ.
        ApiOperation fixedWithQuery = () -> new OperationMetadata("getFixed", "GET", "/items/fixed",
                GET.metadata().parameters().stream().filter(p -> p.in().equals("query")).toList(), fixed.metadata().responses());
        literal.on(fixedWithQuery).query("limit", 2).respondWith(new Item("fixed"));
        assertThrows(IllegalArgumentException.class, literal::build);
        var disjoint = builder();
        disjoint.on(GET).query("limit", 2).respondWith(new Item("first"));
        disjoint.on(GET).pathParam("id", List.of("a", "b")).query("limit", 3).respondWith(new Item("second"));
        assertEquals(2, disjoint.build().mocks().size());
    }

    @Test void validatesPathSelectionsForEveryRule() {
        assertThrows(IllegalArgumentException.class, () -> builder().on(GET).pathParam("unknown", "x"));
        assertThrows(IllegalArgumentException.class, () -> builder().on(GET).pathParam("id", List.of()));
        assertThrows(IllegalArgumentException.class, () -> builder().on(GET).pathParam("id", (Object) null));
        assertThrows(IllegalArgumentException.class, () -> builder().on(GET).pathParam("id", ""));
        assertThrows(IllegalArgumentException.class, () -> builder().on(GET).pathParam("id", ".."));
        assertThrows(IllegalArgumentException.class, () -> builder().on(GET).mustNotBeCalled().pathParam("id", "a").pathParam("id", "b"));
    }

    @Test void configurationsSnapshotDtoValuesAndCanReuseSharedGroups() {
        var b = builder().include(mock -> mock.on(DELETE).pathParam("id", "delete").respondWithoutBody());
        get(b).respondWith(new Item("first"));
        MockConfiguration one = b.build();
        assertEquals(2, one.mocks().size());
        byte[] response = one.mocks().get(1).response().body(); response[0] = 0;
        assertNotEquals(0, one.mocks().get(1).response().body()[0]);
    }
}
