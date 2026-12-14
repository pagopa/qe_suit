package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/**
 * P5: three distinct agreement/purpose alignment counts.
 */
public interface AgreementPurposeAlignmentCard extends Card {

    @XPath("./h3")
    Label heading();

    @XPath("(.//p[following-sibling::p])[1]")
    Label activeAgreementWithActivePurpose();

    @XPath("(.//p[following-sibling::p])[2]")
    Label activeAgreementWithoutActivePurpose();

    @XPath("(.//p[following-sibling::p])[3]")
    Label suspendedAgreementWithActivePurpose();

    @XPath(".//p[preceding-sibling::p]")
    java.util.List<Label> metricDescriptions();
}
