package it.pagopa.interop.web.producer_dashboard.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCatalogPage;

/** Authenticated starting page for dashboard authorization scenarios. */
@Url("${interop.web.catalog}?tab=allEServices")
public interface DashboardReviewerCatalogPage extends EServiceCatalogPage {

    @XPath(".//nav[@role='navigation' and @aria-expanded='true']//button[@aria-label='open or close sidebar']")
    Button collapsedSidebarToggle();

    @XPath(".//nav[@role='navigation' and @aria-expanded='false']//button[@aria-label='open or close sidebar']")
    Button expandedSidebarToggle();

    @XPath(".//nav//*[@data-testid='sidebar-item-group-button' and @aria-expanded='false' and .//*[normalize-space(.)='Erogazione']]")
    Button collapsedProviderMenuGroup();

    @XPath(".//nav//*[@data-testid='sidebar-item-group-button' and @aria-expanded='true' and .//*[normalize-space(.)='Erogazione']]")
    Button expandedProviderMenuGroup();

    default void expandProviderMenuIfPresent() {
        if (collapsedSidebarToggle().exists()) {
            collapsedSidebarToggle().click();
        }
        expandedSidebarToggle().assertLoaded();
        if (collapsedProviderMenuGroup().exists()) {
            collapsedProviderMenuGroup().click();
            expandedProviderMenuGroup().assertLoaded();
        }
    }
}
