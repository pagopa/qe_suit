package it.pagopa.ndc.web.catalog;

import it.frontend.e2e.framework.web.WebPresentationGateway;
import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.adapter.model.WebWaitSettings;
import it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteBuilder;
import it.frontend.e2e.framework.web.model.location.Url;
import it.pagopa.utils.async.PollingUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;

import java.time.Duration;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Starts one browser per test class on the NDC portal given by {@code -Dndc.web.base-url} and binds the catalogue page.
 * Without the property the tests are skipped, so a normal build does not need a portal.
 *
 * <p>The framework is built without Spring: the NDC portal needs no authentication, so the adapter and the
 * gateway are enough.</p>
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class CatalogWebTestSupport {

    static final String BASE_URL_PROPERTY = "ndc.web.base-url";
    private static final Duration PAGE_UPDATE_TIMEOUT = Duration.ofSeconds(15);
    private static final Duration POLL_INTERVAL = Duration.ofMillis(300);

    protected String baseUrl;
    protected SeleniumApiAdapter adapter;
    protected CatalogPage catalogPage;

    @BeforeAll
    void startBrowser() {
        baseUrl = System.getProperty(BASE_URL_PROPERTY);
        assumeTrue(baseUrl != null && !baseUrl.isBlank(), "-D" + BASE_URL_PROPERTY + " non impostata");
        baseUrl = baseUrl.replaceAll("/+$", "");

        adapter = new SeleniumApiAdapter(BrowserSettings.of(
                "chrome",
                Boolean.parseBoolean(System.getProperty("headless", "true")),
                null,
                // Tall window: the floating chatbot button (out of scope) covers controls near the bottom edge.
                List.of("--window-size=1440,2400"),
                new WebWaitSettings(3, 5, 0)
        ));
        WebPresentationGateway gateway = WebSuiteBuilder.builder()
                .withAdapter(() -> adapter)
                .withLocationResolver(location -> Url.of(location.replace("${" + BASE_URL_PROPERTY + "}", baseUrl)))
                .build();
        catalogPage = gateway.bind(CatalogPage.class);
    }

    @AfterAll
    void stopBrowser() {
        if (adapter != null) {
            adapter.close();
        }
    }

    /** Opens the catalogue, optionally with a query string such as {@code "q=persona&columns=2"}. */
    protected void openCatalogue(String query) {
        String url = baseUrl + "/catalogo/" + (query == null || query.isBlank() ? "" : "?" + query);
        adapter.navigateTo(Url.of(url));
        catalogPage.assertLoaded();
    }

    protected void openCatalogue() {
        openCatalogue(null);
    }

    protected String currentUrl() {
        return adapter.getLocation().getUrl();
    }

    /** Waits for the address to satisfy the condition: searches and filters update it, with or without a reload. */
    protected String waitForUrl(Predicate<String> condition, String description) {
        return PollingUtils.pollUntil(this::currentUrl, condition, PAGE_UPDATE_TIMEOUT, POLL_INTERVAL,
                "L'indirizzo non è cambiato come atteso: " + description);
    }

    /** Waits for a page value to satisfy the condition after an update without reload. */
    protected <T> T waitFor(java.util.function.Supplier<T> value, Predicate<T> condition, String description) {
        return PollingUtils.pollUntil(value, condition, PAGE_UPDATE_TIMEOUT, POLL_INTERVAL, description);
    }

    /** Query parameter as written in the address, brackets decoded ({@code type%5B%5D} = {@code type[]}). */
    protected static String decoded(String url) {
        return java.net.URLDecoder.decode(url, java.nio.charset.StandardCharsets.UTF_8);
    }
}
