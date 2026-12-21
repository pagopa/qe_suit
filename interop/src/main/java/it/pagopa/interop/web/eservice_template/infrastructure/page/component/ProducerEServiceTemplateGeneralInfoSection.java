package it.pagopa.interop.web.eservice_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

public interface ProducerEServiceTemplateGeneralInfoSection extends EServiceTemplateGeneralInfoSection {

    @XPath(".//h3[normalize-space()='Nome, descrizione e destinatari']")
    Label metadataSectionHeading();

    @XPath(".//h3[normalize-space()='Nome, descrizione e destinatari']/ancestor::section[1]//button[normalize-space()='Modifica']")
    Button editMetadataButton();

    @XPath(".//p[normalize-space()='Nome del template']")
    Label nameHeading();

    @XPath(".//p[normalize-space()='Nome del template']/ancestor::div[1]/following-sibling::div//*[normalize-space()][1]")
    Label nameValue();

    @XPath(".//p[normalize-space()='A chi è rivolto il template']/ancestor::div[1]/following-sibling::div//*[normalize-space()][1]")
    Label intendedTargetValue();

    @XPath(".//p[normalize-space()='Descrizione del template']")
    Label descriptionHeading();

    @XPath(".//p[normalize-space()='Descrizione del template']/ancestor::div[1]/following-sibling::div//*[normalize-space()][1]")
    Label descriptionValue();

    @XPath(".//h3[normalize-space()='Versione']")
    Label versionSectionHeading();
}

