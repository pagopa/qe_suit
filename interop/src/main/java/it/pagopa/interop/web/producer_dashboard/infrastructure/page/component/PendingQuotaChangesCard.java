package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/** D3: quota-change requests awaiting approval. */
public interface PendingQuotaChangesCard extends Card {

    @XPath(".//*[normalize-space(text())='Richieste di cambio stima in attesa di approvazione']")
    Label heading();

    
    @XPath(".//*[normalize-space(text())='richieste']/preceding-sibling::*[1]")
    Label pendingQuotaChanges();

    // Identify the action by visible functional wording.
    @XPath(".//button[normalize-space(.)='Vai alle richieste da approvare' or normalize-space(.)='Vedi richieste']")
    Button viewPendingQuotaChangesButton();

    @XPath(".//*[normalize-space(text())='Non hai richieste di cambio stima da approvare']")
    Label emptyState();
}
