package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;

public interface CatalogEServiceGeneralInfoTab extends Component {

    String ESERVICE_SECTION = ".//section[.//h2[normalize-space(.)='Informazioni e-service']]";
    String VERSION_SECTION = ".//section[.//h2[normalize-space(.)='Informazioni versione']]";
    String USEFUL_LINKS_SECTION = ".//section[.//h2[normalize-space(.)='Link utili']]";

    // --- Sezione: Informazioni e-service ---

    @XPath(ESERVICE_SECTION + "//h2[normalize-space(.)='Informazioni e-service']")
    Label eServiceInfoSectionTitle();

    @XPath(ESERVICE_SECTION + "//h3[normalize-space(.)='Dettagli']")
    Label eServiceDetailsTitle();

    @XPath(ESERVICE_SECTION + "//p[translate(normalize-space(.), '’', \"'\")=\"Nome dell'e-service\"]")
    Label eServiceNameLabel();

    @XPath(ESERVICE_SECTION + "//p[translate(normalize-space(.), '’', \"'\")=\"Nome dell'e-service\"]/parent::div/following-sibling::div")
    Label eServiceNameValue();

    @XPath(ESERVICE_SECTION + "//p[translate(normalize-space(.), '’', \"'\")=\"Descrizione dell'e-service\"]")
    Label eServiceDescriptionLabel();

    @XPath(ESERVICE_SECTION + "//p[translate(normalize-space(.), '’', \"'\")=\"Descrizione dell'e-service\"]/parent::div/following-sibling::div")
    Label eServiceDescriptionValue();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Erogatore']")
    Label producerLabel();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Erogatore']/parent::div/following-sibling::div")
    Label producerValue();

    @XPath(ESERVICE_SECTION + "//h3[normalize-space(.)='Configurazione']")
    Label configurationTitle();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Tipologia scambio dati']")
    Label dataExchangeTypeLabel();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Tipologia scambio dati']/parent::div/following-sibling::div")
    Label dataExchangeTypeValue();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Tipologia e-service']")
    Label eServiceTypeLabel();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Tipologia e-service']/parent::div/following-sibling::div")
    Label eServiceTypeValue();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Eroga dati personali' or normalize-space(.)='Riceve dati personali']")
    Label personalDataLabel();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Eroga dati personali' or normalize-space(.)='Riceve dati personali']/parent::div/following-sibling::div")
    Label personalDataValue();

    @XPath(ESERVICE_SECTION + "//h3[normalize-space(.)='Modalità di fruizione']")
    Label consumptionModeTitle();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Gestione pratiche ad altra PA']")
    Label consumerDelegableLabel();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Gestione pratiche ad altra PA']/following-sibling::span")
    Label consumerDelegableDescription();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Gestione pratiche ad altra PA']/parent::div/following-sibling::div")
    Label consumerDelegableValue();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Accesso dati a enti delegati']")
    Label clientAccessDelegableLabel();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Accesso dati a enti delegati']/following-sibling::span")
    Label clientAccessDelegableDescription();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Accesso dati a enti delegati']/parent::div/following-sibling::div")
    Label clientAccessDelegableValue();

    @XPath(ESERVICE_SECTION + "//h3[translate(normalize-space(.), '’', \"'\")=\"Contatti dell'erogatore\"]")
    Label producerContactsTitle();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Email di contatto']")
    Label contactEmailLabel();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Email di contatto']/parent::div/following-sibling::div")
    Label contactEmailValue();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Note']")
    Label contactNotesLabel();

    @XPath(ESERVICE_SECTION + "//p[normalize-space(.)='Note']/parent::div/following-sibling::div")
    Label contactNotesValue();

    // --- Sezione: Informazioni versione ---

    @XPath(VERSION_SECTION + "//h2[normalize-space(.)='Informazioni versione']")
    Label versionInfoSectionTitle();

    @XPath(VERSION_SECTION + "//h3[normalize-space(.)='Dettagli']")
    Label versionDetailsTitle();

    @XPath(VERSION_SECTION + "//p[normalize-space(.)='Descrizione della versione']")
    Label versionDescriptionLabel();

    @XPath(VERSION_SECTION + "//p[normalize-space(.)='Descrizione della versione']/parent::div/following-sibling::div")
    Label versionDescriptionValue();

    @XPath(VERSION_SECTION + "//h3[normalize-space(.)='Richieste di fruizione']")
    Label agreementRequestsTitle();

    @XPath(VERSION_SECTION + "//p[normalize-space(.)='Approvazione richieste']")
    Label agreementApprovalLabel();

    @XPath(VERSION_SECTION + "//p[normalize-space(.)='Approvazione richieste']/parent::div/following-sibling::div")
    Label agreementApprovalValue();

    @XPath(VERSION_SECTION + "//h3[normalize-space(.)='Ciclo di vita']")
    Label lifecycleTitle();

    @XPath(VERSION_SECTION + "//p[normalize-space(.)='Data pubblicazione']")
    Label publishedAtLabel();

    @XPath(VERSION_SECTION + "//p[normalize-space(.)='Data pubblicazione']/parent::div/following-sibling::div")
    Label publishedAtValue();

    // --- Sezione: Link utili ---

    @XPath(USEFUL_LINKS_SECTION + "//h2[normalize-space(.)='Link utili']")
    Label usefulLinksSectionTitle();

    @XPath(USEFUL_LINKS_SECTION + "//a[normalize-space(.)='Come faccio a integrare un e-service?']")
    Link integrationGuideLink();

    @XPath(USEFUL_LINKS_SECTION + "//a[normalize-space(.)='Come calcolo autonomamente il checksum del file di interfaccia?']")
    Link checksumGuideLink();
}

