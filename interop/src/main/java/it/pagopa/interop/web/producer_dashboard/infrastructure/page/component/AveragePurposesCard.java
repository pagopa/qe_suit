package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/** P6: average active purposes per e-service. */
public interface AveragePurposesCard extends Card {

    @XPath(".//*[contains(normalize-space(text()), 'Media') and contains(normalize-space(text()),"
            + " 'finalità') and contains(normalize-space(text()), 'e-service')]")
    Label heading();

    @XPath(".//*[normalize-space(text())='finalità per e-service']/preceding-sibling::*[1]")
    Label averageActivePurposes();

    @XPath(".//button[normalize-space(.)='Vai alle finalità ricevute']")
    Button viewReceivedPurposesButton();
}
