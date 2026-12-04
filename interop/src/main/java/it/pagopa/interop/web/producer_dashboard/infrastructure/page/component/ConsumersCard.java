package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/** P4: consumer/active-agreement total; PA-1 open. */
public interface ConsumersCard extends Card {

    @XPath(".//*[normalize-space(text())='Fruitori dei tuoi e-service']")
    Label heading();

    @XPath(".//*[normalize-space(text())='richieste attive']/preceding-sibling::*[1]")
    Label totalConsumers();

    @XPath(".//button[normalize-space(.)='Vai alla lista fruitori']")
    Button viewConsumersButton();

    @XPath(".//*[normalize-space(text())='I tuoi e-service non hanno fruitori']")
    Label emptyState();
}
