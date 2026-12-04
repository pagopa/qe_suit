package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/**
 * P5: three distinct agreement/purpose alignment counts.
 */
public interface AgreementPurposeAlignmentCard extends Card {

    @XPath(".//*[contains(normalize-space(text()), 'fruitori') and contains(normalize-space(text()),"
            + " 'fruizione') and contains(normalize-space(text()), 'finalità')]")
    Label heading();

    @XPath(".//*[contains(normalize-space(text()), 'fruizione attiva') and"
            + " contains(normalize-space(text()), 'almeno una finalità attiva')]/preceding-sibling::*[1]")
    Label activeAgreementWithActivePurpose();

    @XPath(".//*[contains(normalize-space(text()), 'fruizione attiva') and"
            + " contains(normalize-space(text()), 'nessuna finalità')]/preceding-sibling::*[1]")
    Label activeAgreementWithoutActivePurpose();

    @XPath(".//*[contains(normalize-space(text()), 'fruizione sospesa') and"
            + " contains(normalize-space(text()), 'finalità attiva')]/preceding-sibling::*[1]")
    Label suspendedAgreementWithActivePurpose();
}
