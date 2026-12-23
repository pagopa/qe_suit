package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.base.Label;

/** P4: consumers of the producer e-services. */
public interface ConsumersCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath(".//p[following-sibling::p][1]")
    Label totalConsumers();

    @XPath(".//p[preceding-sibling::p][1]")
    Label consumersUnit();

    @XPath(".//button")
    Button viewConsumersButton();

    @XPath(".//*[normalize-space(text())='I tuoi e-service non hanno fruitori']")
    Label emptyState();
}
