package it.pagopa.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteBuilder;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.frontend.e2e.framework.web.domain.Page;
import it.frontend.e2e.framework.web.model.WebPresentationElement;
import it.pagopa.infrastructure.suit.component.mui.DownloadButton;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class DownloadButtonTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final Duration INTERVAL = Duration.ofMillis(10);

    @Test
    void clicksImmediatelyWhenAlreadyEnabled() {
        DownloadButton button = mock(DownloadButton.class, CALLS_REAL_METHODS);
        Page page = mock(Page.class);
        when(button.exists(FindPolicy.CLICKABLE)).thenReturn(true);
        doReturn(false).when(button).isDisabled();

        button.clickWhenDownloadable(page::reloadAndAssertLoaded, TIMEOUT, INTERVAL);

        verify(page, never()).reloadAndAssertLoaded();
        verify(button).click();
    }

    @Test
    void refreshesTheBoundPageUntilTheDocumentIsAvailable() {
        IWebPresentationApiAdapter adapter = mock(IWebPresentationApiAdapter.class);
        AtomicInteger refreshes = new AtomicInteger();

        // Simulate a backend document that is generated asynchronously and becomes
        // visible in the DOM only after two browser refreshes.
        when(adapter.exists(any(XPathSelector.class), eq(FindPolicy.CLICKABLE)))
                .thenAnswer(invocation -> refreshes.get() >= 1);
        WebPresentationElement enabledButton = new WebPresentationElement(
                XPathSelector.of(".//button"),
                it.frontend.e2e.framework.web.model.location.Url.of("https://portal.example/details"));
        enabledButton.setAttributes(Map.of("class", "MuiButton-root"));
        WebPresentationElement disabledButton = new WebPresentationElement(
                XPathSelector.of(".//button"),
                it.frontend.e2e.framework.web.model.location.Url.of("https://portal.example/details"));
        disabledButton.setAttributes(Map.of("class", "MuiButton-root Mui-disabled"));
        when(adapter.findElement(any(XPathSelector.class), eq(FindPolicy.PRESENT)))
                .thenAnswer(invocation -> Optional.of(refreshes.get() >= 2 ? enabledButton : disabledButton));
        doAnswer(invocation -> {
            refreshes.incrementAndGet();
            return null;
        }).when(adapter).refresh();
        doAnswer(invocation -> {
            assertThat(refreshes.get()).isEqualTo(2);
            return null;
        }).when(adapter).click(any(XPathSelector.class));

        try {
            var gateway = WebSuiteBuilder.builder().withAdapter(() -> adapter).build();
            DownloadPage page = gateway.bind(DownloadPage.class);

            page.downloadButton().clickWhenDownloadable(page::reloadAndAssertLoaded, TIMEOUT, INTERVAL);

            verify(adapter, times(2)).refresh();
            verify(adapter).click(any(XPathSelector.class));
        } finally {
            WebSuiteContext.reset();
        }
    }

    @Url("https://portal.example/details")
    public interface DownloadPage extends Page {
        @XPath(".//button")
        DownloadButton downloadButton();

        @Override
        default void assertLoaded() {
            // Page is already loaded in the simulated adapter.
        }
    }

    @Test
    void retriesWhenTheButtonDisappearsDuringAStateCheck() {
        DownloadButton button = mock(DownloadButton.class, CALLS_REAL_METHODS);
        Page page = mock(Page.class);
        when(button.exists(FindPolicy.CLICKABLE)).thenReturn(true);
        doThrow(new NoSuchElementException()).doReturn(false).when(button).isDisabled();

        button.clickWhenDownloadable(page::reloadAndAssertLoaded, TIMEOUT, INTERVAL);

        verify(page, never()).reloadAndAssertLoaded();
        verify(button).click();
    }

    @Test
    void neverClicksIfTheButtonRemainsDisabled() {
        DownloadButton button = mock(DownloadButton.class, CALLS_REAL_METHODS);
        Page page = mock(Page.class);
        when(button.exists(FindPolicy.CLICKABLE)).thenReturn(true);
        doReturn(true).when(button).isDisabled();

        assertThatThrownBy(() -> button.clickWhenDownloadable(
                page::reloadAndAssertLoaded, Duration.ofMillis(250), INTERVAL))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Download button is not clickable");

        verify(button, never()).click();
    }
}
