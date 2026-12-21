package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.base.Label;

/** D1: estimated calls over total quota and percentage. */
public interface TotalConsumptionCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath(".//*[@role='img']/following-sibling::p[1]")
    Label consumptionPercentage();

    @XPath(".//p[following-sibling::p][1]")
    Label approvedCallsOverTotal();

    @XPath(".//*[@role='img' and @aria-label]")
    Component consumptionChart();
}
