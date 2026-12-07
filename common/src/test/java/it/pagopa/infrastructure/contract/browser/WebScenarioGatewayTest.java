package it.pagopa.infrastructure.contract.browser;

import it.frontend.e2e.framework.web.WebPresentationGateway;
import it.frontend.e2e.framework.web.domain.Page;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class WebScenarioGatewayTest {

    @Test
    void actionAndAssertionShareTheGatewayOfTheCurrentScenario() {
        var browser = mock(WebPresentationGateway.class);
        var source = mock(SourcePage.class);
        var destination = mock(DestinationPage.class);
        var context = mock(WebSessionProvider.class);
        when(browser.bind(SourcePage.class)).thenReturn(source);
        when(browser.bind(DestinationPage.class)).thenReturn(destination);
        List<Object> observed = new ArrayList<>();
        var scenario = new WebScenario<SourcePage>("navigate", (page, gateway) -> {
            observed.add(page);
            observed.add(gateway);
        }, (page, gateway) -> {
            observed.add(page);
            observed.add(gateway);
            gateway.bind(DestinationPage.class).assertLoaded();
        });

        new WebContractRuntimeCaseExecutor(() -> browser, context)
                .execute(SourcePage.class, new String[0], scenario);

        assertThat(observed).containsExactly(source, browser, source, browser);
        verify(destination).assertLoaded();
        verify(browser).close();
    }

    @Test
    void originalPageOnlyConstructorStillExecutesBothCallbacks() {
        var page = mock(SourcePage.class);
        var gateway = mock(WebPresentationGateway.class);
        List<SourcePage> observed = new ArrayList<>();
        var scenario = new WebScenario<SourcePage>("existing scenario", pageToObserve -> observed.add(pageToObserve), pageToObserve -> observed.add(pageToObserve));
        scenario.action().accept(page, gateway);
        scenario.assertion().accept(page, gateway);
        assertThat(observed).containsExactly(page, page);
    }

    private interface SourcePage extends Page {
    }

    private interface DestinationPage extends Page {
    }
}
