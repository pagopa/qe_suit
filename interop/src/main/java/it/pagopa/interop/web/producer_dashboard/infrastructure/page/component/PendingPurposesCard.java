package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.base.Label;

/** P3: purposes awaiting approval. */
public interface PendingPurposesCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath(".//p[following-sibling::p][1]")
    Label pendingPurposes();

    @XPath(".//button")
    Button viewPendingPurposesButton();

    @XPath(".//*[normalize-space(text())='Non hai finalità da approvare']")
    Label emptyState();
}
