package it.frontend.e2e.framework.web.adapter.selenium.operations;

import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.bidi.browsingcontext.BrowsingContext;
import org.openqa.selenium.bidi.browsingcontext.ReadinessState;
import org.openqa.selenium.bidi.module.Input;
import org.openqa.selenium.interactions.Actions;

import java.util.Objects;
import java.util.function.Function;

/**
 * Route navigation and input actions through BiDi
 * while network interception is active.
 */
final class BiDiBrowserOperations implements BrowserOperations {

    private final WebDriver driver;
    private final BiDiNetworkMocking mocking;
    private final Function<String, BrowsingContext> contexts;
    private final Input input;
    private final String contextId;

    BiDiBrowserOperations(
            WebDriver driver,
            MockConfiguration configuration) {

        this(driver,
                new BiDiNetworkMocking(driver, configuration),
                id -> new BrowsingContext(driver, id),
                new Input(driver));
    }

    // Explicit collaborators allow unit tests without a live browser.
    BiDiBrowserOperations(
            WebDriver driver,
            BiDiNetworkMocking mocking,
            Function<String, BrowsingContext> contexts,
            Input input) {

        this.driver = Objects.requireNonNull(driver, "driver");
        this.mocking = Objects.requireNonNull(mocking, "mocking");
        this.contexts = Objects.requireNonNull(contexts, "contexts");
        this.input = Objects.requireNonNull(input, "input");
        this.contextId = Objects.requireNonNull(
                driver.getWindowHandle(), "contextId");
    }

    @Override
    public void navigateTo(String url) {
        context().navigate(url, ReadinessState.COMPLETE);
    }

    @Override
    public String getCurrentUrl() {
        return context().getTree(0).stream()
                .filter(info -> contextId.equals(info.getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Unable to resolve current browsing context"))
                .getUrl();
    }

    @Override
    public void refresh() {
        mocking.onRefresh();
        context().reload(ReadinessState.COMPLETE);
    }

    @Override
    public void click(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("""
            arguments[0].scrollIntoView({
                block: 'center',
                inline: 'nearest',
                behavior: 'instant'
            });
            """, element);

        perform(new Actions(driver).click(element));
    }

    @Override
    public void perform(Actions actions) {
        input.perform(contextId, actions.getSequences());
    }

    @Override
    public long mockRequestCount(String ruleId) {
        return mocking.requestCount(ruleId);
    }

    @Override
    public void close() {
        if (mocking.isClosing()) {
            mocking.verifyClosed();
            return;
        }

        mocking.closeSession(driver::quit);
    }

    private BrowsingContext context() {
        return contexts.apply(contextId);
    }
}