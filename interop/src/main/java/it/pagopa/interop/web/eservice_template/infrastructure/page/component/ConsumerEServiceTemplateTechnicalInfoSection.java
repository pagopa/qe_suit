package it.pagopa.interop.web.eservice_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;

public interface ConsumerEServiceTemplateTechnicalInfoSection extends EServiceTemplateTechnicalInfoSection {

    @XPath(".//div[normalize-space()='Elenco documenti']/parent::div/div[2]//button")
    Button apiSpecLink();
}

