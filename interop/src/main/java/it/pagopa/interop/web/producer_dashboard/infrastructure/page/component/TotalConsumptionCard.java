package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/** D1: estimated calls over total quota and percentage. */
public interface TotalConsumptionCard extends Card {

    @XPath(".//*[normalize-space(text())='Consumo previsto della soglia totale']")
    Label heading();

    @XPath(".//*[contains(normalize-space(text()), '%')]")
    Label consumptionPercentage();

    @XPath(".//*[normalize-space(text())='chiamate API/giorno']/preceding-sibling::*[1]")
    Label approvedCallsOverTotal();

    @XPath(".//*[@role='img' and @aria-label]")
    Component consumptionChart();
}
