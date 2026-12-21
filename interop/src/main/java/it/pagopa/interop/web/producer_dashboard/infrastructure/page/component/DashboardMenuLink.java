package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.base.Link;

/** Entry in the provider side navigation, not a breadcrumb. */
@XPath(".//nav[not(contains(@class, 'MuiBreadcrumbs-root'))]//a[contains(@href, '/erogazione/panoramica') and normalize-space(.)='Panoramica']")
public interface DashboardMenuLink extends Link {
}
