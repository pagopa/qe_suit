package it.pagopa.infrastructure.contract.browser;

import it.frontend.e2e.framework.web.WebPresentationGateway;
import it.frontend.e2e.framework.web.domain.Page;
import org.opentest4j.TestAbortedException;

import java.util.Objects;
import java.util.function.Supplier;

final class WebContractRuntimeCaseExecutor {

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
}