package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.base.Label;

import java.util.List;

/** D5: total, version breakdown and median upgrade time. */
public interface ConsumersByVersionCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath("./div[1]/div[1]/div[1]//p[following-sibling::p][1]")
    Label totalConsumers();

    @XPath(".//ul/li/p[1]")
    List<Label> versionLabels();

    @XPath(".//ul/li/p[last()]")
    List<Label> consumersPerVersion();

    @XPath(".//ul/li[3]/p[last()]")
    Label olderVersionsConsumers();

    @XPath(".//*[contains(normalize-space(text()), 'aggiornamento')]")
    Label medianUpgradeTime();

    @XPath(".//*[@role='img' and @aria-label]")
    Component versionsChart();
}
