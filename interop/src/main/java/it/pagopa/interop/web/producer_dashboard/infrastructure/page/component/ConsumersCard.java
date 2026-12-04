package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/** P4: consumers of the producer e-services. */
public interface ConsumersCard extends Card {

    @XPath(".//*[normalize-space(text())='Fruitori dei tuoi e-service']")
    Label heading();

    @XPath(".//*[normalize-space(text())='fruitori']/preceding-sibling::*[1]")
    Label totalConsumers();

    @XPath(".//*[normalize-space(text())='fruitori']")
    Label consumersUnit();

    @XPath(".//button[normalize-space(.)='Vai alla lista fruitori']")
    Button viewConsumersButton();

    @XPath(".//*[normalize-space(text())='I tuoi e-service non hanno fruitori']")
    Label emptyState();
}
