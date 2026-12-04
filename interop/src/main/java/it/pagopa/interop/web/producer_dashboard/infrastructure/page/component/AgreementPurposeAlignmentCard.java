package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;

/**
 * P5: three distinct agreement/purpose alignment counts.
 */
public interface AgreementPurposeAlignmentCard extends Card {

    @XPath(".//*[normalize-space(.)='Dettaglio fruitori per stato fruizione e finalità']")
    Label heading();

    @XPath(".//*[normalize-space(.)='enti con richiesta di fruizione attiva e almeno una finalità attiva']"
            + "/preceding-sibling::*[1]")
    Label activeAgreementWithActivePurpose();

    @XPath(".//*[normalize-space(.)='enti con richiesta di fruizione attiva ma nessuna finalità o finalità sospesa']"
            + "/preceding-sibling::*[1]")
    Label activeAgreementWithoutActivePurpose();

    @XPath(".//*[normalize-space(.)='enti con almeno una finalità attiva ma richiesta di fruizione sospesa']"
            + "/preceding-sibling::*[1]")
    Label suspendedAgreementWithActivePurpose();
}
