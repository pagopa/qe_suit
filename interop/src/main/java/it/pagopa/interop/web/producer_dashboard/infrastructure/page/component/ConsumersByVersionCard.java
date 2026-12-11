package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

import java.util.List;

/** D5: total, version breakdown and median upgrade time. */
public interface ConsumersByVersionCard extends Card {

    @XPath(".//*[normalize-space(text())='Fruitori dell’e-service']")
    Label heading();

    @XPath(".//*[normalize-space(text())='fruitori']/preceding-sibling::*[1]")
    Label totalConsumers();

    @XPath(".//*[starts-with(normalize-space(text()), 'Versione ')]")
    List<Label> versionLabels();

    @XPath(".//*[starts-with(normalize-space(text()), 'Versione ')]/following-sibling::*[1]")
    List<Label> consumersPerVersion();

    @XPath(".//*[normalize-space(text())='Versioni precedenti']/following-sibling::*[1]")
    Label olderVersionsConsumers();

    @XPath(".//*[contains(normalize-space(text()), 'aggiornamento')]")
    Label medianUpgradeTime();

    @XPath(".//*[@role='img' and @aria-label]")
    Component versionsChart();
}
