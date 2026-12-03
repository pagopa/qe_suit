package it.pagopa.interop.web.eservice_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;

public interface ProducerEServiceTemplateGeneralInfoSection extends EServiceTemplateGeneralInfoSection {

    @XPath(".//*[self::h3 or self::h4 or self::p][normalize-space()='Nome del template di e-service']")
    Label nameHeading();

    @XPath(".//*[(self::section or self::div) and contains(@class, 'MuiPaper-root') and .//*[normalize-space()='Nome del template di e-service']]//p")
    Label nameValue();

    @XPath(".//*[self::h3 or self::h4 or self::p][normalize-space()='Nome del template di e-service']/ancestor::div[2]//button[normalize-space()='Modifica']")
    Button editNameButton();

    @XPath(".//*[(self::section or self::div) and contains(@class, 'MuiPaper-root') and .//*[normalize-space()='A chi è rivolto il template']]//p")
    Label intendedTargetValue();

    @XPath(".//*[self::h3 or self::h4 or self::p][normalize-space()='Descrizione dell’e-service']")
    Label descriptionHeading();

    @XPath(".//*[(self::section or self::div) and contains(@class, 'MuiPaper-root') and .//*[normalize-space()='Descrizione dell’e-service']]//p")
    Label descriptionValue();

    @XPath(".//*[self::h3 or self::h4 or self::p][normalize-space()='Descrizione dell’e-service']/ancestor::div[2]//button[normalize-space()='Modifica']")
    Button editDescriptionButton();
}

