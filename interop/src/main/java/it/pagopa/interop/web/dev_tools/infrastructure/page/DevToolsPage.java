package it.pagopa.interop.web.dev_tools.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.dev_tools.infrastructure.page.component.DebugClientAssertionSection;
import it.pagopa.interop.web.dev_tools.infrastructure.page.component.SimulatoreOttenimentoTokenSection;
import it.pagopa.utils.async.PollingUtils;
import org.assertj.core.api.Assertions;

@Url("${interop.web.base-url}/tool-sviluppo")
public interface DevToolsPage extends Page {

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label pageSubtitle();

    @XPath("//*[@id=\"interop-sidenav-main\"]/div/main/div/div[3]/div/div[3]/section")
    DebugClientAssertionSection debugClientAssertionSection();

    @XPath("//*[@id=\"interop-sidenav-main\"]/div/main/div/div[3]/div/div[2]/section")
    SimulatoreOttenimentoTokenSection simulatoreOttenimentoTokenSection();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Organization certifier attribute page did not load within the expected time"
        );
        debugClientAssertionSection().assertLoaded();
        simulatoreOttenimentoTokenSection().assertLoaded();
    }
}
