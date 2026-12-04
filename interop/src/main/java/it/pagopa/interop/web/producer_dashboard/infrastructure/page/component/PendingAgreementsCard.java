package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/** P2/D7: pending agreements. */
public interface PendingAgreementsCard extends Card {

    @XPath(".//*[normalize-space(text())='Richieste di fruizione in attesa di approvazione']")
    Label heading();

    
    @XPath(".//*[normalize-space(text())='richieste']/preceding-sibling::*[1]")
    Label pendingAgreements();

    // Identify the action by visible functional wording.
    @XPath(".//button[normalize-space(.)='Vai alle richieste da approvare' or normalize-space(.)='Vedi richieste di fruizione']")
    Button viewPendingAgreementsButton();

    @XPath(".//*[normalize-space(text())='Non hai richieste di fruizione da approvare']")
    Label emptyState();
}
