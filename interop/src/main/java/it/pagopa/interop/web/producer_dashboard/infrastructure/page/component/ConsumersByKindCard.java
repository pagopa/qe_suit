package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/** D6: total and three tenant categories. */
public interface ConsumersByKindCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath(".//*[contains(normalize-space(text()), 'Totale fruitori')]")
    Label totalConsumers();

    @XPath("(.//p[following-sibling::p])[1]")
    Label publicAdministrations();

    @XPath("(.//p[following-sibling::p])[2]")
    Label publicServiceProviders();

    @XPath("(.//p[following-sibling::p])[3]")
    Label privateCompanies();

    @XPath(".//p[preceding-sibling::p]")
    java.util.List<Label> categoryLabels();
}
