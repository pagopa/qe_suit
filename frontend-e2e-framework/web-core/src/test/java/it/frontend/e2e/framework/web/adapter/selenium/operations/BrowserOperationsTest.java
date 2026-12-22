package it.frontend.e2e.framework.web.adapter.selenium.operations;

import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.bidi.browsingcontext.BrowsingContext;
import org.openqa.selenium.bidi.browsingcontext.ReadinessState;
import org.openqa.selenium.bidi.module.Input;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.bidi.browsingcontext.BrowsingContextInfo;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BrowserOperationsTest {
    @Test
    void classicStrategyDelegatesToOriginalCommands() {
        var driver = mock(WebDriver.class);
        var navigation = mock(WebDriver.Navigation.class);
        var element = mock(WebElement.class);
        var actions = mock(Actions.class);
        when(driver.navigate()).thenReturn(navigation);
        var operations = BrowserOperationsFactory.create(driver, null);
        assertInstanceOf(WebDriverOperations.class, operations);
        operations.navigateTo("https://example.test/");
        operations.refresh();
        operations.click(element);
        operations.perform(actions);
        operations.close();
        verify(driver).get("https://example.test/");
        verify(navigation).refresh();
        verify(element).click();
        verify(actions).perform();
        verify(driver).quit();
    }

    @Test
    void settingsEnableBiDiOnlyWhenRequested() {
        var settings = BrowserSettings.of("chrome", true, List.of());
        assertSame(settings, BrowserOperationsFactory.configure(settings, null));
        var configured = BrowserOperationsFactory.configure(settings, mock(MockConfiguration.class));
        assertTrue(configured.bidiEnabled());
        assertEquals(settings.browser(), configured.browser());
        assertEquals(settings.headless(), configured.headless());
        assertEquals(settings.arguments(), configured.arguments());
        assertEquals(settings.waits(), configured.waits());
    }

    @Test
    void bidiReusesInitialContextAndAppliesRefreshHookBeforeReload() {
        var driver = mock(WebDriver.class);
        var first = mock(BrowsingContext.class);
        var second = mock(BrowsingContext.class);
        var mocking = mock(BiDiNetworkMocking.class);

        when(driver.getWindowHandle())
                .thenReturn("first", "second");

        var operations = new BiDiBrowserOperations(
                driver,
                mocking,
                id -> "first".equals(id) ? first : second,
                mock(Input.class));

        operations.navigateTo("https://example.test/");
        operations.refresh();

        var order = inOrder(first, mocking);

        order.verify(first).navigate(
                "https://example.test/",
                ReadinessState.COMPLETE);

        order.verify(mocking).onRefresh();
        order.verify(first).reload(ReadinessState.COMPLETE);

        verify(driver, times(1)).getWindowHandle();
        verifyNoInteractions(second);

        verify(driver, never()).get(anyString());
        verify(driver, never()).navigate();
    }

    @Test
    void bidiInputUsesNativeActionsWithoutClassicClickOrPerform() {
        var driver = mock(
                WebDriver.class,
                withSettings().extraInterfaces(JavascriptExecutor.class)
        );

        when(driver.getWindowHandle()).thenReturn("context");

        var input = mock(Input.class);
        var element = new RemoteWebElement();
        element.setId("test-element");

        var operations = new BiDiBrowserOperations(
                driver,
                mock(BiDiNetworkMocking.class),
                id -> mock(BrowsingContext.class),
                input
        );

        operations.click(element);

        verify(input).perform(eq("context"), anyCollection());

        var actions = mock(Actions.class);
        when(actions.getSequences()).thenReturn(List.of());

        operations.perform(actions);

        verify(input).perform("context", List.of());
        verify(actions, never()).perform();
    }

    @Test
    void bidiCloseDelegatesOnceAndRepeatedCloseRechecksGate() {
        var driver = mock(WebDriver.class);
        when(driver.getWindowHandle()).thenReturn("context");
        var mocking = mock(BiDiNetworkMocking.class);
        when(mocking.isClosing()).thenReturn(false, true);
        doAnswer(call -> {
            call.<Runnable>getArgument(0).run();
            return null;
        })
                .when(mocking).closeSession(any(Runnable.class));
        var operations = new BiDiBrowserOperations(driver, mocking,
                id -> mock(BrowsingContext.class), mock(Input.class));
        operations.close();
        doThrow(new AssertionError("violations=1")).when(mocking).verifyClosed();
        assertThrows(AssertionError.class, operations::close);
        verify(mocking).closeSession(any(Runnable.class));
        verify(mocking).verifyClosed();
        verify(driver).quit();
    }

    @Test
    void classicStrategyRetrievesCurrentUrlThroughWebDriver() {
        var driver = mock(WebDriver.class);

        when(driver.getCurrentUrl())
                .thenReturn("https://example.test/");

        var operations = BrowserOperationsFactory.create(
                driver, null);

        assertEquals(
                "https://example.test/",
                operations.getCurrentUrl());

        verify(driver).getCurrentUrl();
    }

    @Test
    void bidiRetrievesCurrentUrlWithoutClassicWebDriver() {
        var driver = mock(WebDriver.class);
        var context = mock(BrowsingContext.class);
        var info = mock(BrowsingContextInfo.class);

        when(driver.getWindowHandle()).thenReturn("context");
        when(info.getId()).thenReturn("context");
        when(info.getUrl()).thenReturn("https://example.test/");
        when(context.getTree(0)).thenReturn(List.of(info));

        var operations = new BiDiBrowserOperations(
                driver,
                mock(BiDiNetworkMocking.class),
                id -> context,
                mock(Input.class));

        assertEquals(
                "https://example.test/",
                operations.getCurrentUrl());

        verify(context).getTree(0);
        verify(driver, times(1)).getWindowHandle();
        verify(driver, never()).getCurrentUrl();
    }
}
