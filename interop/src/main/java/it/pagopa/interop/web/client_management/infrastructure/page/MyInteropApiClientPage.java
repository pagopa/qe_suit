package it.pagopa.interop.web.client_management.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.mui.TextField;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/gestione-client/api-interop")
public interface MyInteropApiClientPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label title();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label description();

    @XPath(".//*[@data-testid='page-container-header-actions']//button")
    Button createNewButton();

    @XPath(".//input[@name='q']")
    TextField nameFilterInput();

    @XPath(".//table[contains(@class, 'MuiTable-root')]")
    Table clientsTable();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> "Gestione dei client/Client Interoperabilità".equals(breadcrumbs().getPath())
                        && "I miei client Interoperabilità".equals(title().read()),
                isLoaded -> isLoaded,
                "My Interop Api Client page did not load within the expected time"
        );
    }
}
