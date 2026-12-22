package it.frontend.e2e.framework.web.adapter.selenium.operations;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import java.util.Objects;

/**
 * Original WebDriver behaviour for sessions without API mocking.
 */
final class WebDriverOperations implements BrowserOperations {
    private final WebDriver driver;

    WebDriverOperations(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "driver");
    }

    @Override
    public void navigateTo(String url) {
        driver.get(url);
    }

    @Override
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    @Override
    public void refresh() {
        driver.navigate().refresh();
    }

    @Override
    public void click(WebElement element) {
        element.click();
    }

    @Override
    public void perform(Actions actions) {
        actions.perform();
    }

    @Override
    public void close() {
        driver.quit();
    }
}
