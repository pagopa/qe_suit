package it.pagopa.send.web.infrastructure.cucumber;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.pagopa.application.context.BrowserContext;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;

/**
 * Allega al report Cucumber lo screenshot della pagina quando uno scenario fallisce, così si vede cosa mostrava il
 * browser. Solo se lo scenario ha aperto una pagina: altrimenti chiedere l'adapter avvierebbe un browser apposta.
 */
@RequiredArgsConstructor
public class WebScreenshotHook {

    private static final Logger LOG = LoggerFactory.getLogger(WebScreenshotHook.class);

    private final BrowserContext browserContext;
    private final ObjectProvider<IWebPresentationApiAdapter> webAdapter;

    @After
    public void attachScreenshotOnFailure(Scenario scenario) {
        if (!scenario.isFailed() || browserContext.getCurrentUrl() == null) {
            return;
        }
        try {
            scenario.attach(webAdapter.getObject().takeScreenshot(), "image/png", "Pagina al momento dell'errore");
        } catch (RuntimeException e) {
            // lo screenshot serve solo all'analisi: non deve nascondere l'errore dello scenario
            LOG.warn("Screenshot dello scenario '{}' non riuscito", scenario.getName(), e);
        }
    }
}
