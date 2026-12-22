package it.pagopa.infrastructure.contract.browser;

import it.frontend.e2e.framework.web.WebPresentationGateway;
import it.frontend.e2e.framework.web.domain.Page;
import org.opentest4j.TestAbortedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Supplier;

final class WebContractRuntimeCaseExecutor {

    private static final Logger LOG = LoggerFactory.getLogger(WebContractRuntimeCaseExecutor.class);
    // accanto al report dei contract (target/contract-test/report.html)
    private static final Path SCREENSHOT_DIR = Path.of("target/contract-test/screenshots");

    private final Supplier<WebPresentationGateway> webPresentationGatewayProvider;
    private final WebSessionProvider contextConfigurer;

    WebContractRuntimeCaseExecutor(
            Supplier<WebPresentationGateway> webPresentationGatewayProvider,
            WebSessionProvider contextConfigurer
    ) {
        this.webPresentationGatewayProvider = Objects.requireNonNull(
                webPresentationGatewayProvider,
                "webPresentationGatewayProvider must not be null"
        );
        this.contextConfigurer = Objects.requireNonNull(
                contextConfigurer,
                "contextConfigurer must not be null"
        );
    }

    <P extends Page> void execute(
            Class<P> pageType,
            String[] pathParams,
            WebScenario<P> scenario
    ) {
        Objects.requireNonNull(pageType, "pageType must not be null");
        Objects.requireNonNull(pathParams, "pathParams must not be null");
        Objects.requireNonNull(scenario, "scenario must not be null");

        contextConfigurer.provide();

        WebPresentationGateway gateway = webPresentationGatewayProvider.get();

        Throwable primary = null;
        try {
            P page = gateway.bind(pageType);

            page.navigateTo(pathParams);
            page.assertLoaded();

            scenario.action().accept(page, gateway);
            scenario.assertion().accept(page, gateway);
        } catch (RuntimeException | Error failure) {
            primary = failure;
            saveScreenshot(gateway, pageType, scenario);
            throw failure;
        } finally {
            try { gateway.close(); }
            catch (RuntimeException | Error cleanup) {
                if (primary == null) throw cleanup;
                // An assumption failure must not mask a teardown or mock quality-gate failure.
                if (primary instanceof TestAbortedException) {
                    if (primary != cleanup) cleanup.addSuppressed(primary);
                    throw cleanup;
                }
                if (primary != cleanup) primary.addSuppressed(cleanup);
            }
        }
    }

    // pagina al momento dell'errore, per l'analisi: se non riesce non deve nascondere l'errore del test
    private static void saveScreenshot(WebPresentationGateway gateway, Class<?> pageType, WebScenario<?> scenario) {
        Path file = SCREENSHOT_DIR.resolve((pageType.getSimpleName() + "-" + scenario.name())
                .replaceAll("[^A-Za-z0-9._-]+", "_") + ".png");
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            Files.write(file, gateway.takeScreenshot());
            LOG.info("Screenshot della pagina al momento dell'errore: {}", file.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            LOG.warn("Screenshot di {} non riuscito", pageType.getSimpleName(), e);
        }
    }
}