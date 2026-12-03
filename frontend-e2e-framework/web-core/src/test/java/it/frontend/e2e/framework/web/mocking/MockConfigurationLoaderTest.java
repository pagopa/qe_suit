package it.frontend.e2e.framework.web.mocking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Function;

import static it.frontend.e2e.framework.web.mocking.MockingEngine.Action.*;
import static org.junit.jupiter.api.Assertions.*;

class MockConfigurationLoaderTest {
    @TempDir Path temp;

    private void file(String path, String content) throws Exception {
        Path target = temp.resolve("mocks").resolve(path);
        Files.createDirectories(target.getParent());
        Files.writeString(target, content);
    }

    private MockConfiguration load(String name, Function<String, String> resolver) throws Exception {
        try (URLClassLoader resources = new URLClassLoader(new java.net.URL[]{temp.toUri().toURL()}, null)) {
            return new MockConfigurationLoader(resources, resolver).load(name);
        }
    }

    private static String body(MockingEngine.Decision decision) {
        return new String(decision.response().body(), StandardCharsets.UTF_8);
    }

    @Test void composesIncludesResolvesProfilesAndAppliesInlineExternalAndRefreshResponses() throws Exception {
        file("common/base.yaml", """
                scope:
                  - origin: "${bff.origin}"
                    pathPrefix: /api/
                allow:
                  - method: GET
                    path: /api/session
                mocks:
                  - id: metrics
                    required: true
                    request: {method: GET, path: /api/metrics}
                    response:
                      body: {count: 1}
                  - id: page
                    request:
                      method: GET
                      path: /api/items
                      query: {offset: 0, limit: 10}
                    response:
                      bodyFile: page.json
                """);
        file("common/page.json", "[{\"id\":1}]\n");
        file("cases/refresh.yaml", """
                includes: [../common/base.yaml]
                mocks:
                  - id: metrics
                    response:
                      status: 201
                      headers: {X-Environment: "${environment}"}
                      body: {count: 15, env: "${environment}"}
                hooks:
                  onRefresh:
                    mocks:
                      - id: metrics
                        response:
                          bodyFile: updated.json
                """);
        file("cases/updated.json", "{\"count\":23}\n");
        var config = load("cases/refresh", s -> s.replace("${bff.origin}", "https://test.example.test")
                .replace("${environment}", "test"));
        var engine = new MockingEngine(config);
        var metrics = engine.decide("GET", "https://test.example.test/api/metrics");
        assertEquals(201, metrics.response().status());
        assertEquals("test", metrics.response().headers().get("X-Environment"));
        assertEquals("{\"count\":15,\"env\":\"test\"}", body(metrics));
        assertEquals("[{\"id\":1}]\n", body(engine.decide("GET", "https://test.example.test/api/items?limit=10&offset=0")));
        assertEquals(ALLOW, engine.decide("GET", "https://test.example.test/api/session").action());
        assertTrue(config.mocks().stream().filter(r -> r.id().equals("metrics")).findFirst().orElseThrow().required());
        engine.onRefresh();
        var updated = engine.decide("GET", "https://test.example.test/api/metrics");
        assertEquals(200, updated.response().status());
        assertFalse(updated.response().headers().containsKey("X-Environment"));
        assertEquals("{\"count\":23}\n", body(updated));
        var uat = new MockingEngine(load("cases/refresh", s -> s.replace("${bff.origin}", "https://uat.example.test")
                .replace("${environment}", "uat")));
        assertEquals(OUT_OF_SCOPE, uat.decide("GET", "https://test.example.test/api/metrics").action());
        assertEquals(MOCK, uat.decide("GET", "https://uat.example.test/api/metrics").action());
    }

    @Test void preservesBinaryFileBytesAndSupportsNetworkError() throws Exception {
        file("binary.yaml", """
                scope: [{origin: 'http://localhost:8000', pathPrefix: /api/}]
                mocks:
                  - id: binary
                    request: {method: GET, path: /api/export}
                    response:
                      bodyFile: export.zip
                      headers: {Content-Disposition: 'attachment; filename=export.zip'}
                  - id: error
                    request: {method: GET, path: /api/error}
                    response: {networkError: true, delayMs: 200}
                """);
        byte[] bytes = {0, 1, (byte) 255, 13, 10};
        Files.write(temp.resolve("mocks/export.zip"), bytes);
        var engine = new MockingEngine(load("binary", Function.identity()));
        var binary = engine.decide("GET", "http://localhost:8000/api/export").response();
        assertArrayEquals(bytes, binary.body());
        assertEquals("application/zip", binary.headers().get("Content-Type"));
        var error = engine.decide("GET", "http://localhost:8000/api/error").response();
        assertTrue(error.networkError());
        assertEquals(200L, error.delayMs());
    }

    @Test void rejectsMissingPropertiesAndCircularIncludes() throws Exception {
        file("missing.yaml", "scope: [{origin: '${missing}', pathPrefix: /api/}]\n");
        assertThrows(IllegalArgumentException.class, () -> load("missing", Function.identity()));
        file("a.yaml", "includes: [b.yaml]\n");
        file("b.yaml", "includes: [a.yaml]\n");
        assertTrue(assertThrows(IllegalArgumentException.class, () -> load("a", Function.identity())).getMessage().contains("Circular"));
    }

    @Test void rejectsBadSchemaAmbiguityMissingFilesAndTraversal() throws Exception {
        String prefix = """
                scope: [{origin: 'https://bff.example.test', pathPrefix: /api/}]
                mocks:
                  - id: a
                    request: {method: GET, path: /api/items}
                """;
        for (String invalid : new String[]{
                "    response: {body: {}, bodyFile: x.json}\n",
                "    response: {bodyFile: missing.json}\n",
                "    response: {bodyFile: ../../secret.json}\n",
                "    response: {status: 700}\n",
                "    response: {status: 204, body: {x: 1}}\n",
                "    response: {networkError: true, status: 500}\n",
                "    response: {body: {}, unknown: true}\n",
                "    response: {body: {}, body: {x: 1}}\n",
                "    response: {body: {}}\n  - id: b\n    request: {method: GET, path: /api/items}\n    response: {body: {}}\n"
        }) {
            file("invalid.yaml", prefix + invalid);
            assertThrows(IllegalArgumentException.class, () -> load("invalid", Function.identity()), invalid);
        }
    }

    @Test void requiresExplicitOriginWhenMultipleOriginsCoverTheSamePath() throws Exception {
        file("origins.yaml", """
                scope:
                  - {origin: 'https://one.example.test', pathPrefix: /api/}
                  - {origin: 'https://two.example.test', pathPrefix: /api/}
                mocks:
                  - id: a
                    request: {method: GET, path: /api/items}
                    response: {body: {}}
                """);
        assertThrows(IllegalArgumentException.class, () -> load("origins", Function.identity()));
    }
}
