package it.pagopa.interop.web.producer_dashboard.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCatalogPage;

/** Authenticated starting page for dashboard reviewer scenarios. */
@Url("${interop.web.catalog}?tab=allEServices")
public interface DashboardReviewerCatalogPage extends EServiceCatalogPage {
}
