package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.base.Label;

/**
 * P5: three distinct agreement/purpose alignment counts.
 */
public interface AgreementPurposeAlignmentCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath("./div[1]/div[1]/div[1]/p[1]")
    Label activeAgreementWithActivePurpose();

    @XPath("./div[1]/div[1]/div[2]/p[1]")
    Label activeAgreementWithoutActivePurpose();

    @XPath("./div[1]/div[1]/div[3]/p[1]")
    Label suspendedAgreementWithActivePurpose();

    @XPath(".//p[preceding-sibling::p]")
    java.util.List<Label> metricDescriptions();
}
