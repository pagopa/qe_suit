package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.base.Label;

/** P2/D7: pending agreements. */
public interface PendingAgreementsCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath(".//p[following-sibling::p][1]")
    Label pendingAgreements();

    @XPath(".//p[following-sibling::p][1]/following-sibling::p[1]")
    Label requestUnit();

    @XPath(".//button")
    Button viewPendingAgreementsButton();

    @XPath(".//*[normalize-space(text())='Non hai richieste di fruizione da approvare']")
    Label emptyState();
}
