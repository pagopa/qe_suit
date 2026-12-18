package it.pagopa.interop.web.organization_profile.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Dropdown;
import it.pagopa.infrastructure.suit.component.Pagination;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.infrastructure.suit.component.Tabs;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;


@Url("${interop.web.base-url}/aderente/deleghe")
public interface OrganizationDelegationsPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label title();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label subtitle();

    @XPath(".//div[@role='tablist']")
    Tabs delegationTabs();

    @XPath(".//table[@aria-label='Deleghe conferite']")
    Table grantedDelegationsTable();

    @XPath(".//table[@aria-label='Deleghe ricevute']")
    Table receivedDelegationsTable();

    @XPath(".//div[@data-testid='items-per-page-select']//div[contains(@class,'MuiInputBase-root')]")
    Dropdown resultsPerPageSelector();

    @XPath(".//nav[contains(@class,'MuiPagination-root')]")
    Pagination pagination();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = title().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Organization delegations page did not load within the expected time"
        );
    }
}
