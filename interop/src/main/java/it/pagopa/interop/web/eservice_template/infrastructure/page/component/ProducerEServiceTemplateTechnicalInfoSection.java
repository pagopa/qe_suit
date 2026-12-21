package it.pagopa.interop.web.eservice_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;

public interface ProducerEServiceTemplateTechnicalInfoSection extends EServiceTemplateTechnicalInfoSection {

    @XPath(".//p[normalize-space()='Elenco documenti']/ancestor::div[1]/following-sibling::div//button")
    Button apiSpecLink();
}

