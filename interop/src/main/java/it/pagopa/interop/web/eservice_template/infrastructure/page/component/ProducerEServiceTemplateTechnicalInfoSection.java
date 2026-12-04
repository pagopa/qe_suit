package it.pagopa.interop.web.eservice_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;

public interface ProducerEServiceTemplateTechnicalInfoSection extends EServiceTemplateTechnicalInfoSection {

    @XPath(".//button[normalize-space()='Specifica API'] | .//a[normalize-space()='Specifica API']")
    Button apiSpecLink();
}

