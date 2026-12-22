package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/** D3: quota-change requests awaiting approval. */
public interface PendingQuotaChangesCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath(".//p[following-sibling::p][1]")
    Label pendingQuotaChanges();

    @XPath(".//p[following-sibling::p][1]/following-sibling::p[1]")
    Label requestUnit();

    @XPath(".//button")
    Button viewPendingQuotaChangesButton();

    @XPath(".//*[normalize-space(text())='Non hai richieste di cambio stima da approvare']")
    Label emptyState();
}
