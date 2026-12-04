package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/**
 * P1: total and mutually exclusive e-service states.
 */
public interface EServiceStatusCard extends Card {

    @XPath(".//*[normalize-space(text())='Stato dei tuoi e-service']")
    Label heading();


    @XPath(".//*[normalize-space(text())='e-service totali']/preceding-sibling::*[1]")
    Label totalEServices();


    @XPath(".//*[normalize-space(text())='Attivi']/following-sibling::*[1]")
    Label activeEServices();


    @XPath(".//*[normalize-space(text())='Sospesi']/following-sibling::*[1]")
    Label suspendedEServices();


    @XPath(".//*[normalize-space(text())='In archiviazione']/following-sibling::*[1]")
    Label archivingEServices();


    @XPath(".//*[normalize-space(text())='Sospesi in archiviazione']/following-sibling::*[1]")
    Label suspendedArchivingEServices();

    @XPath(".//button[normalize-space(.)='Vai ai miei e-service']")
    Button viewEServicesButton();

    @XPath(".//*[normalize-space(text())='Il tuo ente non ha e-service']")
    Label emptyState();

    @XPath(".//button[normalize-space(.)='Crea e-service']")
    Button createEServiceButton();

    @XPath(".//*[@role='img' and @aria-label]")
    Component statusChart();
}
