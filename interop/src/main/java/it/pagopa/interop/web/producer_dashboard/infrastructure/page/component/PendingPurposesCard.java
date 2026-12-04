package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/** P3: purposes awaiting approval. */
public interface PendingPurposesCard extends Card {

    @XPath(".//*[contains(normalize-space(text()), 'Finalità') and contains(normalize-space(text()), 'in"
            + " attesa di approvazione')]")
    Label heading();

    
    @XPath(".//*[normalize-space(text())='finalità']/preceding-sibling::*[1]")
    Label pendingPurposes();

    // Identify the action by visible functional wording.
    @XPath(".//button[normalize-space(.)='Vai alle finalità da approvare']")
    Button viewPendingPurposesButton();

    @XPath(".//*[normalize-space(text())='Non hai finalità da approvare']")
    Label emptyState();
}
