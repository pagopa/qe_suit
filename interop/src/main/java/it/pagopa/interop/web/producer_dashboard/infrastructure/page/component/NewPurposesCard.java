package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.base.Label;

/** D2: new purposes awaiting approval for the selected version. */
public interface NewPurposesCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath(".//p[following-sibling::p][1]")
    Label newPurposesAwaitingApproval();

    @XPath(".//button")
    Button viewPendingPurposesButton();

    @XPath(".//*[normalize-space(text())='Non hai finalità da approvare']")
    Label emptyState();

    @XPath(".//*[normalize-space(text())='Soglia definita per fruitore']/following-sibling::*[1]/*[1]")
    Label perConsumerThreshold();

    @XPath(".//*[normalize-space(text())='Soglia definita per fruitore']/following-sibling::*[1]/*[2]")
    Label perConsumerThresholdUnit();
}
