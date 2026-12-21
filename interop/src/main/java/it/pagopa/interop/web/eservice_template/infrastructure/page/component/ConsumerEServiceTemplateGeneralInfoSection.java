package it.pagopa.interop.web.eservice_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

public interface ConsumerEServiceTemplateGeneralInfoSection extends EServiceTemplateGeneralInfoSection {

    @XPath(".//*[self::h3 or self::h4 or self::p][normalize-space()='Nome del template']")
    Label nameHeading();

    @XPath(".//div[normalize-space()='Nome del template']/parent::div/div[2]/p")
    Label nameValue();

    @XPath(".//*[self::h3 or self::h4 or self::p][normalize-space()='Nome del template']/ancestor::div[2]//button[normalize-space()='Modifica']")
    Button editNameButton();

    @XPath(".//div[normalize-space()='A chi è rivolto il template']/parent::div/div[2]/p")
    Label intendedTargetValue();

    @XPath(".//*[self::h3 or self::h4 or self::p][normalize-space()='Descrizione del template']")
    Label descriptionHeading();

    @XPath(".//div[normalize-space()='Descrizione del template']/parent::div/div[2]/p")
    Label descriptionValue();

    @XPath(".//*[self::h3 or self::h4 or self::p][normalize-space()='Descrizione del template']/ancestor::div[2]//button[normalize-space()='Modifica']")
    Button editDescriptionButton();
}

