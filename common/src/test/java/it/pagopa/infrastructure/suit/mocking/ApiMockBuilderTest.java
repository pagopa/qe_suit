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
    private static final ApiOperation DOWNLOAD = () -> new OperationMetadata("download", "GET", "/items/download", List.of(),
            List.of(new Response("200", "application/octet-stream", PayloadType.binary(), "{}")));
    private static final ApiOperation LIST = () -> new OperationMetadata("list", "GET", "/items", List.of(),
            List.of(new Response("200", "application/json", PayloadType.array(PayloadType.json(Item.class)), "{}")));

    private ApiMockBuilder builder() {
        return new ApiMockBuilder(s -> s.replace("${bff}", BASE + "/"))
                .baseUrl("${bff}").scope(GET, 1, Map.of("id", "ignored"));
    }
    private ApiMockBuilder.RuleBuilder get(ApiMockBuilder builder) {
        return builder.on(GET).pathParam("id", "a b").query("limit", 2)
                .query("tags", "x", "y").query("repeat", "u", "v");
    }

    @Test void buildsExactRequestsAndRefreshResponsesForTheExistingEngine() {
        var builder = builder();
        get(builder).id("item").required().respondWith(new Item("before"))
                .onRefresh(r -> r.respondWith(new Item("after")).delay(Duration.ofMillis(100)));
        builder.on(DELETE).pathParam("id", "allowed").allow();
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
        b.on(DELETE).pathParam("id", "empty").noBody();
        b.on(DOWNLOAD).respondWithBytes(new byte[]{1, 2, 3});
        get(b).failRequest().delay(Duration.ofMillis(50));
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
        get(b).required().header("X-Fixture", "initial").respondWith(new Item("before"))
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
        b.baseUrl("${first}").scope("/items");
        b.on(LIST).respondWith(List.of(new Item("first")));
        b.baseUrl("${second}").scope("/items");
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
        var missing = builder(); missing.on(GET).respondWith(new Item("x"));
        assertThrows(IllegalArgumentException.class, missing::build);
        assertThrows(IllegalArgumentException.class, () -> builder().on(GET).query("unknown", 1));
        assertThrows(IllegalArgumentException.class, () -> builder().on(GET).query("limit", 1, 2));
        var duplicate = builder(); get(duplicate).respondWith(new Item("x")); get(duplicate).respondWith(new Item("y"));
        assertThrows(IllegalArgumentException.class, duplicate::build);
        var allowed = builder(); get(allowed).respondWith(new Item("x")).allow();
        assertThrows(IllegalArgumentException.class, allowed::build);
        assertThrows(IllegalArgumentException.class, () -> new ApiMockBuilder(s -> s).baseUrl(BASE + "?secret=x"));
    }

    @Test void configurationsSnapshotDtoValuesAndCanReuseSharedGroups() {
        var b = builder().include(mock -> mock.on(DELETE).pathParam("id", "delete").noBody());
        get(b).respondWith(new Item("first"));
        MockConfiguration one = b.build();
        assertEquals(2, one.mocks().size());
        byte[] response = one.mocks().get(1).response().body(); response[0] = 0;
        assertNotEquals(0, one.mocks().get(1).response().body()[0]);
    }
}
