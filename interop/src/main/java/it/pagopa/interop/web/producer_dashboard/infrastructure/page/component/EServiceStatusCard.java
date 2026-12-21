package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.base.Label;

/**
 * P1: total and mutually exclusive e-service states.
 */
public interface EServiceStatusCard extends Card {

    @XPath("./h3")
    Label heading();


    @XPath("./div[1]/div[1]/div[1]//p[following-sibling::p][1]")
    Label totalEServices();


    @XPath(".//ul/li[1]/p[last()]")
    Label activeEServices();


    @XPath(".//ul/li[2]/p[last()]")
    Label suspendedEServices();


    @XPath(".//ul/li[3]/p[last()]")
    Label archivingEServices();


    @XPath(".//ul/li[4]/p[last()]")
    Label suspendedArchivingEServices();

    @XPath(".//button[contains(@class, 'MuiButton-text')]")
    Button viewEServicesButton();

    @XPath(".//*[normalize-space(text())='Il tuo ente non ha e-service']")
    Label emptyState();

    @XPath(".//button[contains(@class, 'MuiButton-contained')]")
    Button createEServiceButton();

    @XPath(".//*[@role='img' and @aria-label]")
    Component statusChart();
}
