package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;

/** Retry action for an unavailable dashboard query. */
@XPath(".//button[normalize-space(.)='Riprova']")
public interface DashboardRetryButton extends Button {
}
