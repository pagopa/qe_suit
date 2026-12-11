package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/** D6: total and three tenant categories. */
public interface ConsumersByKindCard extends Card {

    @XPath(".//*[normalize-space(text())='Dettaglio fruitori per tipologia']")
    Label heading();

    @XPath(".//*[contains(normalize-space(text()), 'Totale fruitori')]")
    Label totalConsumers();

    @XPath(".//*[normalize-space(text())='Pubbliche amministrazioni']/preceding-sibling::*[1]")
    Label publicAdministrations();

    @XPath(".//*[normalize-space(text())='GSP/SCP' or normalize-space(text())='GPS/SCP' or normalize-space(text())='Gestori di pubblico servizio e società a controllo pubblico']/preceding-sibling::*[1]")
    Label publicServiceProviders();

    @XPath(".//*[normalize-space(text())='Aziende private' or normalize-space(text())='Privati']/preceding-sibling::*[1]")
    Label privateCompanies();
}
