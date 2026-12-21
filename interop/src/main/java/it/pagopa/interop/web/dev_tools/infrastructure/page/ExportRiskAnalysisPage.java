package it.pagopa.interop.web.dev_tools.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.TextField;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ExitConfirmationDialog;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/tool-sviluppo/export-analisi-del-rischio")
public interface ExportRiskAnalysisPage extends Page {

    @XPath(".//a[contains(@class, 'MuiButton') and normalize-space()='Esci']")
    Link exitLink();

    @XPath("//div[@role='dialog']")
    ExitConfirmationDialog exitConfirmationDialog();

    @XPath(".//input[@id='answers.institutionalPurpose']")
    TextField institutionalPurposeInput();

    @XPath(".//h1")
    Label title();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label subtitle();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = title().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Export risk analysis page did not load within the expected time"
        );
    }
}
