package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.base.Label;

/** P6: average active purposes per e-service. */
public interface AveragePurposesCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath(".//p[following-sibling::p][1]")
    Label averageActivePurposes();

    @XPath(".//button")
    Button viewReceivedPurposesButton();
}
