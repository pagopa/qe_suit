package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.*;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;


@Url("${interop.web.base-url}/fruizione/richieste${queryParams}")
public interface ConsumerAgreementsListPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Readable<String> pageTitle();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label pageDescription();

    @XPath(".//label[.='Cerca per e-service']/parent::div//input")
    Dropdown eServiceFilterInput();

    @XPath(".//label[.='Cerca per erogatore']/parent::div//input")
    Dropdown providerFilterInput();

    @XPath(".//label[.='Stato della richiesta']/parent::div//input")
    Dropdown statusFilterInput();

    @XPath(".//button[.='Cerca']")
    Button searchButton();

    @XPath("//table")
    Table agreementsTable();

    PageSize rowsPerPageSelector();

    @XPath("//nav[contains(@aria-label,'pagination')]")
    Pagination pagination();

    @XPath("//*[contains(@class,'MuiAlert-message') and .='La ricerca corrente non ha prodotto risultati']")
    Alert noResultMessage();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Consumer Agreements List page did not load within the expected time"
        );
    }
}
