package it.frontend.e2e.framework.web.adapter.selenium.operations;

import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import org.openqa.selenium.WebDriver;

/** Select once per session, before the first navigation. No fallback to real traffic. */
public final class BrowserOperationsFactory {
    private BrowserOperationsFactory() {}

    public static BrowserSettings configure(BrowserSettings settings, MockConfiguration configuration) {
        return configuration == null ? settings : settings.withBiDiEnabled(true);
    }

    public static BrowserOperations create(WebDriver driver, MockConfiguration configuration) {
        return configuration == null ? new WebDriverOperations(driver)
                : new BiDiBrowserOperations(driver, configuration);
    }
}
