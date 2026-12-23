package it.frontend.e2e.framework.web.mocking;

import com.sun.net.httpserver.HttpServer;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter;
import it.frontend.e2e.framework.web.model.location.Url;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static it.frontend.e2e.framework.web.mocking.MockConfiguration.*;
import static org.junit.jupiter.api.Assertions.*;

/** Opt-in real-browser PoC. No real product or external backend is contacted. */
@EnabledIfSystemProperty(named = "apiMock.browserTests", matches = "true")
class BiDiApiMockBrowserTest {
    private static final String HTML = """
            <!doctype html><meta charset="utf-8">
            <div id="result">initial</div><div id="elapsed">0</div>
            <button id="second" onclick="load('/api/items?limit=10&offset=10')">Next</button>
            <a id="navigate" href="/destination">Navigate</a>
            <input id="editable" value="initial text">
            <button id="bad" onclick="load('/api/items?offset=99&limit=10')">Bad</button>
            <button id="allowed" onclick="load('/api/session')">Allowed</button>
            <button id="failure" onclick="load('/api/failure')">HTTP failure</button>
            <button id="network" onclick="load('/api/network')">Network failure</button>
            <button id="slow" onclick="load('/api/slow')">Slow</button>
            <button id="binary" onclick="loadBinary()">Binary</button>
            <button id="item-a" onclick="load('/api/items/a')">Item A</button>
            <button id="item-b" onclick="load('/api/items/b')">Item B</button>
            <button id="item-c" onclick="load('/api/items/c')">Item C</button>
            <button id="details" onclick="load('/api/items/a/details')">Details</button>
            <script>
              const result = document.getElementById('result');
              async function load(url) {
                const start = performance.now();
                result.textContent = 'loading';
                try {
                  const response = await fetch(url);
                  result.textContent = response.status + ':' + await response.text();
                } catch (e) { result.textContent = 'network-error'; }
                finally { document.getElementById('elapsed').textContent = Math.floor(performance.now()-start); }
              }
              async function loadBinary() {
                result.textContent = 'loading';
                try {
                  const response = await fetch('/api/binary');
                  const bytes = new Uint8Array(await response.arrayBuffer());
                  result.textContent = Array.from(bytes).join(',');
                } catch (e) { result.textContent = 'network-error'; }
              }
              load('/api/items?offset=0&limit=10');
            </script>
            """;
    private HttpServer server;
    private ExecutorService executor;
    private String baseUrl;
    private final Map<String, AtomicInteger> requests = new ConcurrentHashMap<>();
    private final CountDownLatch slowAssetRequested = new CountDownLatch(1);
    private final CountDownLatch releaseSlowAsset = new CountDownLatch(1);
    private final List<SeleniumApiAdapter> browsers = new ArrayList<>();
    private static final BrowserSettings SETTINGS = BrowserSettings.of("chrome", true, List.of());

    @BeforeEach void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        executor = Executors.newCachedThreadPool();
        server.setExecutor(executor);
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            requests.computeIfAbsent(path, ignored -> new AtomicInteger()).incrementAndGet();
            if (path.equals("/ui/slow-asset")) {
                slowAssetRequested.countDown();
                try {
                    if (!releaseSlowAsset.await(15, TimeUnit.SECONDS)) {
                        exchange.sendResponseHeaders(504, -1);
                        exchange.close();
                        return;
                    }
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    exchange.close();
                    return;
                }
            }
            boolean bootstrap = path.equals("/bootstrap");
            boolean page = path.equals("/") || path.equals("/destination");
            String payload = bootstrap
                    ? "<!doctype html><script>fetch('/ui/slow-asset').catch(() => {});</script>"
                    : page ? HTML : "real";
            byte[] body = payload.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", page || bootstrap ? "text/html; charset=utf-8" : "text/plain");
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.sendResponseHeaders(200, body.length);
            try (var output = exchange.getResponseBody()) { output.write(body); }
        });
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach void cleanup() {
        Throwable failure = null;
        try {
            for (SeleniumApiAdapter browser : browsers) {
                try { browser.close(); }
                catch (RuntimeException | Error e) {
                    if (failure == null) failure = e;
                    else if (failure != e) failure.addSuppressed(e);
                }
            }
        } finally {
            releaseSlowAsset.countDown();
            if (server != null) server.stop(0);
            if (executor != null) executor.shutdownNow();
        }
        if (failure instanceof RuntimeException runtime) throw runtime;
        if (failure instanceof Error error) throw error;
    }

    private SeleniumApiAdapter browser(MockConfiguration config) {
        var adapter = new SeleniumApiAdapter(SETTINGS, config);
        browsers.add(adapter);
        adapter.navigateTo(Url.of(baseUrl + "/"));
        return adapter;
    }

    private MockConfiguration configuration(String firstPage) {
        var origin = Origin.parse(baseUrl);
        var first = new Request("GET", origin, "/api/items", Map.of("offset", List.of("0"), "limit", List.of("10")));
        var second = new Request("GET", origin, "/api/items", Map.of("offset", List.of("10"), "limit", List.of("10")));
        return new MockConfiguration(List.of(
                        new Scope(origin, "GET", "/api/items"), new Scope(origin, "GET", "/api/session"),
                        new Scope(origin, "GET", "/api/failure"), new Scope(origin, "GET", "/api/network"),
                        new Scope(origin, "GET", "/api/slow"), new Scope(origin, "GET", "/api/binary")),
                List.of(new Request("GET", origin, "/api/session", Map.of())),
                List.of(new Rule("first", first, text(200, firstPage, 0), true),
                        new Rule("second", second, text(200, "page2", 0), false),
                        new Rule("failure", new Request("GET", origin, "/api/failure", Map.of()), text(500, "error", 0), false),
                        new Rule("network", new Request("GET", origin, "/api/network", Map.of()), new Response(200, Map.of(), new byte[0], 0, true), false),
                        new Rule("slow", new Request("GET", origin, "/api/slow", Map.of()), text(200, "delayed", 500), false),
                        new Rule("binary", new Request("GET", origin, "/api/binary", Map.of()),
                                new Response(200, Map.of("Content-Type", "application/zip"), new byte[]{0, 1, (byte) 255}, 0, false), false)),
                Map.of("first", text(200, "updated", 0)));
    }

    private static Response text(int status, String body, long delay) {
        return new Response(status, Map.of("Content-Type", "text/plain; charset=utf-8", "Cache-Control", "no-store"),
                body.getBytes(StandardCharsets.UTF_8), delay, false);
    }

    private int hits(String path) { return requests.getOrDefault(path, new AtomicInteger()).get(); }
    private static void click(SeleniumApiAdapter browser, String id) { browser.click(XPathSelector.of("//*[@id='" + id + "']")); }

    private static void awaitText(SeleniumApiAdapter browser, String expected) throws InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
        String actual = "";
        while (System.nanoTime() < deadline) {
            actual = browser.getText(XPathSelector.of("//*[@id='result']")).orElse("");
            if (expected.equals(actual)) return;
            Thread.sleep(50);
        }
        assertEquals(expected, actual);
    }

    @Test void mocksPageLoadPaginationRefreshAndAllowsOnlyAuthorizedTraffic() throws Exception {
        var browser = browser(configuration("page1"));
        awaitText(browser, "200:page1");
        click(browser, "second");
        awaitText(browser, "200:page2");
        click(browser, "allowed");
        awaitText(browser, "200:real");
        browser.refresh();
        awaitText(browser, "200:updated");
        browser.close();
        browser.close(); // idempotent on a successful mocked session
        browsers.remove(browser);
        assertEquals(0, hits("/api/items"));
        assertEquals(1, hits("/api/session"));
        assertTrue(hits("/") >= 2);
    }

    @Test void navigatesAwayFromPendingSameOriginAssetWithoutLeakingRequiredMock() throws Exception {
        var browser = new SeleniumApiAdapter(SETTINGS, configuration("page1"));
        browsers.add(browser);
        try {
            // The first document issues an unrelated, still-pending fetch. Navigating
            // away mirrors the authentication bootstrap -> catalogue transition.
            browser.navigateTo(Url.of(baseUrl + "/bootstrap"));
            assertTrue(slowAssetRequested.await(5, TimeUnit.SECONDS), "asset request did not reach local server");
            browser.navigateTo(Url.of(baseUrl + "/destination"));
            awaitText(browser, "200:page1");
            assertEquals(0, hits("/api/items"), "guarded request must not reach the backend");
            assertEquals(1, hits("/ui/slow-asset"));
        } finally {
            releaseSlowAsset.countDown();
        }
        browser.close();
        browsers.remove(browser);
    }

    @Test void deliversJsonPaginationAndRefreshFromJavaConfiguration() throws Exception {
        var origin = Origin.parse(baseUrl);
        var first = new Request("GET", origin, "/api/items", Map.of("offset", List.of("0"), "limit", List.of("10")));
        var second = new Request("GET", origin, "/api/items", Map.of("offset", List.of("10"), "limit", List.of("10")));
        var configuration = new MockConfiguration(
                List.of(new Scope(origin, "GET", "/api/items"), new Scope(origin, "GET", "/api/session")),
                List.of(new Request("GET", origin, "/api/session", Map.of())),
                List.of(new Rule("first", first, jsonCount(15), true),
                        new Rule("second", second, jsonCount(20), true)),
                Map.of("first", jsonCount(23)));
        var browser = browser(configuration);
        awaitText(browser, "200:{\"count\":15}");
        click(browser, "second");
        awaitText(browser, "200:{\"count\":20}");
        browser.refresh();
        awaitText(browser, "200:{\"count\":23}");
        click(browser, "second");
        awaitText(browser, "200:{\"count\":20}");
        assertEquals(0, hits("/api/items"));
    }

    private static Response jsonCount(int count) {
        return new Response(200, Map.of("Content-Type", "application/json", "Cache-Control", "no-store"),
                ("{\"count\":" + count + "}").getBytes(StandardCharsets.UTF_8), 0, false);
    }

    @Test void blocksUnexpectedQueryAndFailsQualityGateEvenWhenUiHandlesError() throws Exception {
        var browser = browser(configuration("page1"));
        awaitText(browser, "200:page1");
        click(browser, "bad");
        awaitText(browser, "network-error");
        var error = assertThrows(AssertionError.class, browser::close);
        assertTrue(error.getMessage().contains("violations=1"), error.getMessage());
        assertThrows(AssertionError.class, browser::close); // a swallowed failure cannot hide it from the runner
        browsers.remove(browser);
        assertEquals(0, hits("/api/items"));
    }

    @Test void matchesSelectedPathValuesAndDoesNotInterceptOtherPathShapes() throws Exception {
        var origin = Origin.parse(baseUrl);
        var all = PathPattern.template("/api/items/{id}", Map.of());
        var selected = PathPattern.template(all.template(), Map.of("id", List.of("a", "b")));
        var config = new MockConfiguration(List.of(new Scope(origin, "GET", all)), List.of(),
                List.of(new Rule("items", new Request("GET", origin, selected, Map.of()), text(200, "selected", 0), true)), Map.of());
        var browser = browser(config);
        awaitText(browser, "200:real"); // collection endpoint has a different path shape
        click(browser, "item-a");
        awaitText(browser, "200:selected");
        click(browser, "item-b");
        awaitText(browser, "200:selected");
        click(browser, "details");
        awaitText(browser, "200:real"); // nested operation is outside the scope
        click(browser, "item-c");
        awaitText(browser, "network-error");
        assertEquals(0, hits("/api/items/a") + hits("/api/items/b") + hits("/api/items/c"));
        assertEquals(1, hits("/api/items"));
        assertEquals(1, hits("/api/items/a/details"));
        var failure = assertThrows(AssertionError.class, browser::close);
        assertTrue(failure.getMessage().contains("violations=1"));
        browsers.remove(browser);
    }

    @Test void forbiddenOnlyScenarioBlocksTheRequestAndFailsAtCloseEvenWhenUiHandlesIt() throws Exception {
        var origin = Origin.parse(baseUrl);
        var selected = PathPattern.template("/api/items/{id}", Map.of("id", List.of("a")));
        var forbidden = new ForbiddenRule("no-item-a", new Request("GET", origin, selected, Map.of()));
        var configuration = new MockConfiguration(List.of(), List.of(), List.of(), Map.of(), List.of(forbidden));
        var browser = browser(configuration);
        awaitText(browser, "200:real");
        click(browser, "item-b");
        awaitText(browser, "200:real");
        assertEquals(1, hits("/api/items/b"));
        click(browser, "item-a");
        awaitText(browser, "network-error");
        assertEquals(0, hits("/api/items/a"));
        var failure = assertThrows(AssertionError.class, browser::close);
        browsers.remove(browser);
        assertTrue(failure.getMessage().contains("FORBIDDEN"));
        assertTrue(failure.getMessage().contains("no-item-a"));
        assertThrows(AssertionError.class, browser::close);
    }

    @Test void forbiddenOnlyScenarioPassesWhenNoProhibitedCallIsAttempted() throws Exception {
        var origin = Origin.parse(baseUrl);
        var configuration = new MockConfiguration(List.of(), List.of(), List.of(), Map.of(),
                List.of(new ForbiddenRule("no-item-a", new Request("GET", origin, "/api/items/a", Map.of()))));
        var browser = browser(configuration);
        awaitText(browser, "200:real");
        assertEquals(0, hits("/api/items/a"));
        browser.close();
        browsers.remove(browser);
    }

    @Test void forbidsOnlyTheSelectedQueryAndAllowsOtherRequestsOfThatOperation() throws Exception {
        var origin = Origin.parse(baseUrl);
        var forbidden = new ForbiddenRule("no-offset-99", new Request("GET", origin, "/api/items",
                Map.of("offset", List.of("99"), "limit", List.of("10"))));
        var configuration = new MockConfiguration(List.of(), List.of(), List.of(), Map.of(), List.of(forbidden));
        var browser = browser(configuration);
        awaitText(browser, "200:real"); // offset=0 is not forbidden
        assertEquals(1, hits("/api/items"));
        click(browser, "bad"); // offset=99 is forbidden
        awaitText(browser, "network-error");
        assertEquals(1, hits("/api/items")); // no additional real backend request
        var failure = assertThrows(AssertionError.class, browser::close);
        browsers.remove(browser);
        assertTrue(failure.getMessage().contains("no-offset-99"));
    }

    @Test void returnsStatusBinaryBytesDelayAndIntentionalNetworkFailure() throws Exception {
        var browser = browser(configuration("page1"));
        awaitText(browser, "200:page1");
        click(browser, "failure");
        awaitText(browser, "500:error");
        click(browser, "binary");
        awaitText(browser, "0,1,255");
        click(browser, "network");
        awaitText(browser, "network-error");
        click(browser, "slow");
        awaitText(browser, "200:delayed");
        assertTrue(Long.parseLong(browser.getText(XPathSelector.of("//*[@id='elapsed']")).orElseThrow()) >= 450);
        assertEquals(0, hits("/api/failure") + hits("/api/binary") + hits("/api/network") + hits("/api/slow"));
    }

    @Test void independentBrowserSessionsAndUnmockedBrowserAfterCleanup() throws Exception {
        var first = browser(configuration("tenantA"));
        var second = browser(configuration("tenantB"));
        awaitText(first, "200:tenantA");
        awaitText(second, "200:tenantB");
        first.refresh();
        awaitText(first, "200:updated");
        awaitText(second, "200:tenantB");
        first.close(); browsers.remove(first);
        second.close(); browsers.remove(second);
        assertEquals(0, hits("/api/items"));
        var normal = browser(null);
        awaitText(normal, "200:real");
        assertEquals(1, hits("/api/items"));
    }

    @Test void nativeClickCanNavigateAndMockApisInTheNewDocument() throws Exception {
        var browser = browser(configuration("page1"));
        awaitText(browser, "200:page1");
        click(browser, "navigate");
        long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
        while (System.nanoTime() < deadline && !browser.getLocation().getUrl().endsWith("/destination")) {
            Thread.sleep(50);
        }
        assertEquals(baseUrl + "/destination", browser.getLocation().getUrl());
        awaitText(browser, "200:page1");
        assertEquals(1, hits("/destination"));
        assertEquals(0, hits("/api/items"));
    }

    @Test void clearsTextWithNativeActionsInMockedSession() throws Exception {
        var browser = browser(configuration("page1"));
        awaitText(browser, "200:page1");
        var editable = XPathSelector.of("//*[@id='editable']");
        assertEquals("initial text", browser.getText(editable).orElseThrow());
        browser.clear(editable);
        assertEquals("", browser.getText(editable).orElseThrow());
    }

    @Test void twoConfiguredOriginsAreInterceptedButAnotherPortIsNot() throws Exception {
        var other = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var unrelated = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var otherHits = new AtomicInteger();
        var unrelatedHits = new AtomicInteger();
        try {
            other.createContext("/api/items", exchange -> {
                otherHits.incrementAndGet();
                byte[] bytes = "unexpected-real".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, bytes.length);
                try (var output = exchange.getResponseBody()) { output.write(bytes); }
            });
            unrelated.createContext("/api/items", exchange -> {
                unrelatedHits.incrementAndGet();
                byte[] bytes = "unrelated-real".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, bytes.length);
                try (var output = exchange.getResponseBody()) { output.write(bytes); }
            });
            other.start(); unrelated.start();
            String secondOrigin = "http://127.0.0.1:" + other.getAddress().getPort();
            String thirdOrigin = "http://127.0.0.1:" + unrelated.getAddress().getPort();
            var original = configuration("page1");
            var scopes = new ArrayList<>(original.scope());
            var rules = new ArrayList<>(original.mocks());
            var origin = Origin.parse(secondOrigin);
            scopes.add(new Scope(origin, "GET", "/api/items"));
            rules.add(new Rule("other", new Request("GET", origin, "/api/items", Map.of()),
                    text(200, "other-mocked", 0), true));
            var browser = browser(new MockConfiguration(scopes, original.allow(), rules, original.onRefresh()));
            awaitText(browser, "200:page1");
            browser.navigateTo(Url.of(secondOrigin + "/api/items"));
            assertEquals("other-mocked", browser.getText(XPathSelector.of("//body")).orElseThrow());
            browser.navigateTo(Url.of(thirdOrigin + "/api/items"));
            assertEquals("unrelated-real", browser.getText(XPathSelector.of("//body")).orElseThrow());
            assertEquals(0, otherHits.get());
            assertEquals(1, unrelatedHits.get());
        } finally {
            other.stop(0); unrelated.stop(0);
        }
    }

}
