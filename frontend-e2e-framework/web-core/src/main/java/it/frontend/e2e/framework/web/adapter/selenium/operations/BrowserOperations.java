package it.frontend.e2e.framework.web.adapter.selenium.operations;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/** Protocol-sensitive browser primitives; shared waits, retries and assertions stay in the adapter. */
public interface BrowserOperations {
    void navigateTo(String url);
    String getCurrentUrl();
    void refresh();
    void click(WebElement element);
    void perform(Actions actions);
    void close();

    default long mockRequestCount(String ruleId) {
        throw new UnsupportedOperationException("No API mocking is configured for this browser");
    }
}
