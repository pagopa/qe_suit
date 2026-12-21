package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

public interface PurposeTemplateGeneralInfoSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//*[self::h3 or self::h4 or self::h5 or self::h6 or self::p][normalize-space()='Nome, descrizione e destinatari']")
    Label nameAndDescriptionTitle();

    @XPath(".//button[normalize-space()='Modifica']")
    Button editMetadataButton();

    @XPath(".//p[normalize-space()='Nome della finalità']")
    Label purposeNameLabel();

    @XPath(".//p[normalize-space()='Nome della finalità']/ancestor::div[1]/following-sibling::div[1]")
    Label purposeNameValue();

    @XPath(".//p[normalize-space()='Descrizione della finalità']")
    Label purposeDescriptionLabel();

    @XPath(".//p[normalize-space()='Descrizione della finalità']/ancestor::div[1]/following-sibling::div[1]")
    Label purposeDescriptionValue();

    @XPath(".//p[normalize-space()='A chi è rivolto il template']")
    Label targetDescriptionLabel();

    @XPath(".//p[normalize-space()='A chi è rivolto il template']/ancestor::div[1]/following-sibling::div[1]")
    Label targetDescriptionValue();

    @XPath(".//*[self::h3 or self::h4 or self::h5 or self::h6 or self::p][normalize-space()='Specifiche']")
    Label specificationsTitle();

    @XPath(".//p[normalize-space()='Realizzato da']")
    Label creatorLabel();

    @XPath(".//p[normalize-space()='Realizzato da']/ancestor::div[1]/following-sibling::div[1]")
    Label creatorValue();

    @XPath(".//p[normalize-space()='Destinato a']")
    Label targetTenantKindLabel();

    @XPath(".//p[normalize-space()='Destinato a']/ancestor::div[1]/following-sibling::div[1]")
    Label targetTenantKindValue();

    @XPath(".//p[normalize-space()='Tratta dati personali']")
    Label handlesPersonalDataLabel();

    @XPath(".//p[normalize-space()='Tratta dati personali']/ancestor::div[1]/following-sibling::div[1]")
    Label handlesPersonalDataValue();

    @XPath(".//button[contains(normalize-space(), 'Scarica analisi del rischio')]")
    Button downloadRiskAnalysisButton();
}

