package it.pagopa.interop.web.eservice.infrastructure.suit.component.detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;

import java.util.List;

/**
 * Pannello della tab "Informazioni generali" del dettaglio e-service (catalogo, lato fruitore).
 * Ogni campo è una coppia label ({@code p}) / valore ({@code span} nel div fratello):
 * {@code .//p[normalize-space()='LABEL']/parent::div/following-sibling::div//span}.
 */
public interface EServiceGeneralInfoPanel extends Component {

    String SECTION_ESERVICE_INFO = "Informazioni e-service";
    String SECTION_VERSION_INFO = "Informazioni versione";
    String SECTION_USEFUL_LINKS = "Link utili";

    String SUBSECTION_DETAILS = "Dettagli";
    String SUBSECTION_CONFIGURATION = "Configurazione";
    String SUBSECTION_CONSUMPTION_MODE = "Modalità di fruizione";
    String SUBSECTION_PROVIDER_CONTACTS = "Contatti dell'erogatore";
    String SUBSECTION_AGREEMENT_REQUESTS = "Richieste di fruizione";
    String SUBSECTION_LIFECYCLE = "Ciclo di vita";

    String LABEL_NAME = "Nome dell'e-service";
    String LABEL_DESCRIPTION = "Descrizione dell'e-service";
    String LABEL_PROVIDER = "Erogatore";
    String LABEL_DATA_EXCHANGE_TYPE = "Tipologia scambio dati";
    String LABEL_ESERVICE_TYPE = "Tipologia e-service";
    String LABEL_PRACTICES_DELEGATION = "Gestione pratiche ad altra PA";
    String LABEL_DELEGATED_DATA_ACCESS = "Accesso dati a enti delegati";
    String LABEL_CONTACT_EMAIL = "Email di contatto";
    String LABEL_NOTES = "Note";
    String LABEL_VERSION_DESCRIPTION = "Descrizione della versione";
    String LABEL_AGREEMENT_APPROVAL = "Approvazione richieste";
    String LABEL_PUBLICATION_DATE = "Data pubblicazione";

    //----------TITOLI SEZIONE---------
    @XPath(".//h2[normalize-space()='" + SECTION_ESERVICE_INFO + "']")
    Label eServiceInfoTitle();

    @XPath(".//h2[normalize-space()='" + SECTION_VERSION_INFO + "']")
    Label versionInfoTitle();

    @XPath(".//h2[normalize-space()='" + SECTION_USEFUL_LINKS + "']")
    Label usefulLinksTitle();

    //----------INFORMAZIONI E-SERVICE---------
    @XPath(".//p[normalize-space()=\"" + LABEL_NAME + "\"]/parent::div/following-sibling::div//span")
    Label eServiceName();

    @XPath(".//p[normalize-space()=\"" + LABEL_DESCRIPTION + "\"]/parent::div/following-sibling::div//span")
    Label eServiceDescription();

    @XPath(".//p[normalize-space()='" + LABEL_PROVIDER + "']/parent::div/following-sibling::div//span")
    Label provider();

    @XPath(".//p[normalize-space()='" + LABEL_DATA_EXCHANGE_TYPE + "']/parent::div/following-sibling::div//span")
    Label dataExchangeType();

    @XPath(".//p[normalize-space()='" + LABEL_ESERVICE_TYPE + "']/parent::div/following-sibling::div//span")
    Label eServiceType();

    // "Riceve dati personali" / "Eroga dati personali" in base alla modalità dell'e-service
    @XPath(".//p[contains(normalize-space(), 'dati personali')]/parent::div/following-sibling::div//span")
    Label personalData();

    @XPath(".//p[normalize-space()='" + LABEL_PRACTICES_DELEGATION + "']/parent::div/following-sibling::div//span")
    Label practicesDelegation();

    @XPath(".//p[normalize-space()='" + LABEL_DELEGATED_DATA_ACCESS + "']/parent::div/following-sibling::div//span")
    Label delegatedDataAccess();

    @XPath(".//p[normalize-space()='" + LABEL_CONTACT_EMAIL + "']/parent::div/following-sibling::div//span")
    Label contactEmail();

    @XPath(".//p[normalize-space()='" + LABEL_NOTES + "']/parent::div/following-sibling::div//span")
    Label notes();

    //----------INFORMAZIONI VERSIONE---------
    @XPath(".//p[normalize-space()='" + LABEL_VERSION_DESCRIPTION + "']/parent::div/following-sibling::div//span")
    Label versionDescription();

    @XPath(".//p[normalize-space()='" + LABEL_AGREEMENT_APPROVAL + "']/parent::div/following-sibling::div//span")
    Label agreementApproval();

    @XPath(".//p[normalize-space()='" + LABEL_PUBLICATION_DATE + "']/parent::div/following-sibling::div//span")
    Label publicationDate();

    //----------LINK UTILI---------
    @XPath(".//section[.//h2[normalize-space()='" + SECTION_USEFUL_LINKS + "']]//a")
    List<Button> usefulLinks();
}
