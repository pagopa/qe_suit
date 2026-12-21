package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Dropdown;
import it.pagopa.infrastructure.suit.component.mui.PageSize;
import it.pagopa.infrastructure.suit.component.mui.Pagination;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;


@Url("${interop.web.base-url}/fruizione/richieste${queryParams}")
public interface ConsumerAgreementsListPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Readable<String> pageTitle();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label pageDescription();

    @XPath(".//div[contains(@class, 'MuiFormControl-root') and .//*[(self::label or self::span) and normalize-space()='Cerca per e-service']]")
    Dropdown eServiceFilterInput();

    @XPath(".//div[contains(@class, 'MuiFormControl-root') and .//*[(self::label or self::span) and normalize-space()='Cerca per erogatore']]")
    Dropdown providerFilterInput();

    @XPath(".//div[contains(@class, 'MuiFormControl-root') and .//*[(self::label or self::span) and normalize-space()='Stato della richiesta']]")
    Dropdown statusFilterInput();

    @XPath("//table")
    Table agreementsTable();

    PageSize rowsPerPageSelector();

    @XPath("//nav[contains(@aria-label,'pagination')]")
    Pagination pagination();

    @XPath("//*[contains(@class,'MuiPaper-root') ]")
    Label noResultMessage();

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
