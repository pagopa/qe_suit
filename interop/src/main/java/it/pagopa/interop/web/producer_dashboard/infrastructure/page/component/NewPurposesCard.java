package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/** D2: new purposes awaiting approval for the selected version. */
public interface NewPurposesCard extends Card {

    @XPath(".//*[normalize-space(text())='Finalità in attesa di approvazione']")
    Label heading();

    
    @XPath(".//*[normalize-space(text())='finalità']/preceding-sibling::*[1]")
    Label newPurposesAwaitingApproval();

    // Identify the action by visible functional wording.
    @XPath(".//button[normalize-space(.)='Vai alle finalità da approvare' or normalize-space(.)='Vedi finalità']")
    Button viewPendingPurposesButton();

    @XPath(".//*[normalize-space(text())='Non hai finalità da approvare']")
    Label emptyState();

    
    @XPath(".//*[normalize-space(text())='Soglia definita per fruitore']/following-sibling::*[1]/*[1]")
    Label perConsumerThreshold();
}
