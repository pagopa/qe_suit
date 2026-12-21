package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.base.Label;

/** D6: total and three tenant categories. */
public interface ConsumersByKindCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath(".//*[contains(normalize-space(text()), 'Totale fruitori')]")
    Label totalConsumers();

    @XPath("./div[1]/div[1]/div[1]/p[1]")
    Label publicAdministrations();

    @XPath("./div[1]/div[1]/div[2]/p[1]")
    Label publicServiceProviders();

    @XPath("./div[1]/div[1]/div[3]/p[1]")
    Label privateCompanies();

    @XPath(".//p[preceding-sibling::p]")
    java.util.List<Label> categoryLabels();
}
