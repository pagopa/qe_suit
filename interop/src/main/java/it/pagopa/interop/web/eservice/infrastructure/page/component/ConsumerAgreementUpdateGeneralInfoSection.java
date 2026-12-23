package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

public interface ConsumerAgreementUpdateGeneralInfoSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//p[normalize-space()='Richiesta relativa a']")
    Label eServiceLabel();

    @XPath(".//a[contains(@href,'e-service/')]")
    Link eServiceLink();

    @XPath(".//p[normalize-space()='Erogatore']")
    Label providerLabel();

    @XPath(".//p[normalize-space()='Erogatore']/ancestor::div[1]/following-sibling::div//span")
    Label providerValue();

    @XPath(".//p[normalize-space()='Fruitore']")
    Label consumerLabel();

    @XPath(".//p[normalize-space()='Fruitore']/ancestor::div[1]/following-sibling::div//span")
    Label consumerValue();

    @XPath(".//button[.//span[normalize-space()='Visualizza attributi certificati']]")
    Button certifiedAttributesButton();
}

