package it.pagopa.interop.web.purpose.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

public interface PurposeTemplateCatalogDetailsTab extends Component {

    // Sezione Informazioni generali

    @XPath(".//section[.//h2[normalize-space()='Informazioni generali']]//h2")
    Label generalInfoSectionTitle();

    @XPath(".//section[.//h2[normalize-space()='Informazioni generali']]//*[normalize-space()='Nome, descrizione e destinatari']")
    Label nameDescriptionTargetsSubsectionTitle();

    @XPath(".//p[normalize-space()='Nome della finalità']")
    Label purposeTitleLabel();

    @XPath(".//p[normalize-space()='Nome della finalità']/ancestor::div[1]/following-sibling::div[1]")
    Label purposeTitleValue();

    @XPath(".//p[normalize-space()='Descrizione della finalità']")
    Label purposeDescriptionLabel();

    @XPath(".//p[normalize-space()='Descrizione della finalità']/ancestor::div[1]/following-sibling::div[1]")
    Label purposeDescriptionValue();

    @XPath(".//p[normalize-space()='A chi è rivolto il template']")
    Label targetDescriptionLabel();

    @XPath(".//p[normalize-space()='A chi è rivolto il template']/ancestor::div[1]/following-sibling::div[1]")
    Label targetDescriptionValue();

    @XPath(".//section[.//h2[normalize-space()='Informazioni generali']]//*[normalize-space()='Specifiche']")
    Label specificationsSubsectionTitle();

    @XPath(".//p[normalize-space()='Realizzato da']")
    Label createdByLabel();

    @XPath(".//p[normalize-space()='Realizzato da']/ancestor::div[1]/following-sibling::div[1]")
    Label createdByValue();

    @XPath(".//p[normalize-space()='Destinato a']")
    Label intendedForLabel();

    @XPath(".//p[normalize-space()='Destinato a']/ancestor::div[1]/following-sibling::div[1]")
    Label intendedForValue();

    @XPath(".//p[normalize-space()='Tratta dati personali']")
    Label handlesPersonalDataLabel();

    @XPath(".//p[normalize-space()='Tratta dati personali']/ancestor::div[1]/following-sibling::div[1]")
    Label handlesPersonalDataValue();

    @XPath(".//button[contains(.,'Scarica analisi del rischio')]")
    Button downloadRiskAnalysisButton();

    @XPath(".//section[.//h2[normalize-space()='Informazioni generali']]//button[normalize-space()='Modifica']")
    Button editMetadataButton();

    // Sezione Risorse collegate

    @XPath(".//section[.//h2[normalize-space()='E-service e template e-service suggeriti']]//h2")
    Label linkedResourcesSectionTitle();

    @XPath(".//section[.//h2[normalize-space()='E-service e template e-service suggeriti']]//p[1]")
    Label linkedResourcesSectionDescription();

    @XPath(".//button[contains(.,'Visualizza gli e-service e i template collegati')]")
    Button viewLinkedResourcesButton();

    // Sezione Documentazione

    @XPath(".//section[.//h2[normalize-space()='Documentazione']]//h2")
    Label documentationSectionTitle();

    @XPath(".//section[.//h2[normalize-space()='Documentazione']]//p[1]")
    Label documentationSectionDescription();

    @XPath(".//p[normalize-space()='Documenti a supporto']")
    Label supportDocumentsLabel();

    @XPath(".//p[normalize-space()='Documenti a supporto']/ancestor::div[1]/following-sibling::div[1]")
    Label supportDocumentsValue();

    // Sezione Stima di carico suggerita

    @XPath(".//section[.//h2[normalize-space()='Stima di carico suggerita']]//h2")
    Label loadEstimateSectionTitle();

    @XPath(".//section[.//h2[normalize-space()='Stima di carico suggerita']]//p[1]")
    Label loadEstimateSectionDescription();

    @XPath(".//section[.//h2[normalize-space()='Stima di carico suggerita']]//*[normalize-space()='Il piano suggerito']")
    Label suggestedPlanTitle();

    @XPath(".//section[.//h2[normalize-space()='Stima di carico suggerita']]//*[normalize-space()='Chiamate API/giorno']")
    Label suggestedPlanUnitLabel();

    @XPath(".//section[.//h2[normalize-space()='Stima di carico suggerita']]//h4")
    Label suggestedPlanDailyCallsValue();
}

