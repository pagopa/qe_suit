package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Chip;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.interop.web.eservice.infrastructure.page.component.AgreementDetailsAttributesSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.AgreementDetailsGeneralInfoSection;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/erogazione/richieste/${agreementId}")
public interface ProducerAgreementDetailsPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//div[contains(@class,'MuiChip-root')]")
    Chip statusChip();

    @XPath(".//section[.//h2[normalize-space()='Informazioni generali']]")
    AgreementDetailsGeneralInfoSection generalInfoSection();

    @XPath(".//section[.//h2[normalize-space()='Attributi Certificati']]")
    AgreementDetailsAttributesSection certifiedAttributesSection();

    @XPath(".//section[.//h2[normalize-space()='Attributi Verificati']]")
    AgreementDetailsAttributesSection verifiedAttributesSection();

    @XPath(".//section[.//h2[normalize-space()='Attributi Dichiarati']]")
    AgreementDetailsAttributesSection declaredAttributesSection();

    @XPath(".//button[normalize-space()='Sospendi']")
    Button suspendButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> "Erogazione/Richieste ricevute/Gestisci richiesta".equals(breadcrumbs().getPath())
                        && "Gestisci richiesta di fruizione".equals(pageTitle().read()),
                isLoaded -> isLoaded,
                "ProducerAgreementDetailsPage not loaded"
        );
    }
}