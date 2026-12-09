package it.pagopa.interop.web.eservice.infrastructure.suit.component.detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;

import java.util.List;

/**
 * Pannello della tab "Specifiche tecniche" del dettaglio e-service (catalogo, lato fruitore):
 * interfaccia, voucher, altre specifiche, documentazione tecnica e Signal Hub.
 */
public interface EServiceTechnicalSpecsPanel extends Component {

    String SECTION_TECHNICAL_SPECS = "Specifiche tecniche";
    String SECTION_TECHNICAL_DOCS = "Documentazione tecnica";
    String SECTION_SIGNAL_HUB = "Signal Hub";

    String SUBSECTION_INTERFACE = "Interfaccia";
    String SUBSECTION_VOUCHER = "Voucher";
    String SUBSECTION_OTHER_SPECS = "Altre specifiche";
    // Da Figma: presente solo per e-service con scambio asincrono
    String SUBSECTION_ASYNC_EXCHANGE = "Scambio asincrono";
    String LABEL_CALLBACK_INTERFACE = "Interfaccia di callback";
    String LABEL_MAX_RESPONSE_TIME = "Tempo massimo di risposta";
    String LABEL_MAX_RESULTS_PER_RESPONSE = "Numero massimo di risultati per risposta";

    String LABEL_INTERFACE_FILE = "File";
    String LABEL_INTERFACE_CHECKSUM = "Checksum file di interfaccia";
    String LABEL_VOUCHER_LIFESPAN = "Durata del voucher";
    String LABEL_AUDIENCE = "Audience";
    String LABEL_AGREEMENT_APPROVAL = "Approvazione richieste";
    String LABEL_DATA_EXCHANGE_TYPE = "Tipologia scambio dati";
    String LABEL_ESERVICE_TYPE = "Tipologia e-service";
    String LABEL_TECHNOLOGY = "Tecnologia";
    String LABEL_DOCUMENTS = "Elenco documenti";
    String LABEL_SIGNAL_HUB_AVAILABILITY = "Disponibilità del servizio";

    String SIGNAL_HUB_NOT_AVAILABLE = "No, non è disponibile";
    String CHECKSUM_PATTERN = "^[0-9a-f]{64}$";

    //----------TITOLI---------
    @XPath(".//h2[normalize-space()='" + SECTION_TECHNICAL_SPECS + "']")
    Label technicalSpecsTitle();

    @XPath(".//h3[normalize-space()='" + SUBSECTION_INTERFACE + "']")
    Label interfaceTitle();

    @XPath(".//h3[normalize-space()='" + SUBSECTION_VOUCHER + "']")
    Label voucherTitle();

    @XPath(".//h3[normalize-space()='" + SUBSECTION_OTHER_SPECS + "']")
    Label otherSpecsTitle();

    @XPath(".//h2[normalize-space()='" + SECTION_TECHNICAL_DOCS + "']")
    Label technicalDocsTitle();

    @XPath(".//h2[normalize-space()='" + SECTION_SIGNAL_HUB + "']")
    Label signalHubTitle();

    //----------INTERFACCIA---------
    // Bottone di download: "Specifica API_<nome e-service>_<erogatore>_v<versione>"
    @XPath(".//p[normalize-space()='" + LABEL_INTERFACE_FILE + "']/parent::div/following-sibling::div//button")
    Button interfaceFileButton();

    @XPath(".//p[normalize-space()='" + LABEL_INTERFACE_CHECKSUM + "']/parent::div/following-sibling::div//span")
    Label interfaceChecksum();

    //----------VOUCHER---------
    @XPath(".//p[normalize-space()='" + LABEL_VOUCHER_LIFESPAN + "']/parent::div/following-sibling::div//span")
    Label voucherLifespan();

    @XPath(".//p[normalize-space()='" + LABEL_AUDIENCE + "']/parent::div/following-sibling::div//span")
    Label audience();

    //----------ALTRE SPECIFICHE---------
    @XPath(".//p[normalize-space()='" + LABEL_AGREEMENT_APPROVAL + "']/parent::div/following-sibling::div//span")
    Label agreementApproval();

    @XPath(".//p[normalize-space()='" + LABEL_DATA_EXCHANGE_TYPE + "']/parent::div/following-sibling::div//span")
    Label dataExchangeType();

    @XPath(".//p[normalize-space()='" + LABEL_ESERVICE_TYPE + "']/parent::div/following-sibling::div//span")
    Label eServiceType();

    @XPath(".//p[normalize-space()='" + LABEL_TECHNOLOGY + "']/parent::div/following-sibling::div//span")
    Label technology();

    //----------SCAMBIO ASINCRONO (solo e-service asincroni)---------
    @XPath(".//h3[normalize-space()='" + SUBSECTION_ASYNC_EXCHANGE + "']")
    Label asyncExchangeTitle();

    @XPath(".//p[normalize-space()='" + LABEL_CALLBACK_INTERFACE + "']/parent::div/following-sibling::div//button")
    Button callbackInterfaceButton();

    @XPath(".//p[normalize-space()='" + LABEL_MAX_RESPONSE_TIME + "']/parent::div/following-sibling::div//span")
    Label maxResponseTime();

    @XPath(".//p[normalize-space()='" + LABEL_MAX_RESULTS_PER_RESPONSE + "']/parent::div/following-sibling::div//span")
    Label maxResultsPerResponse();

    //----------DOCUMENTAZIONE TECNICA---------
    // Documenti scaricabili (lista vuota se l'e-service non ha documentazione)
    @XPath(".//p[normalize-space()='" + LABEL_DOCUMENTS + "']/parent::div/following-sibling::div//button")
    List<Button> documents();

    //----------SIGNAL HUB---------
    @XPath(".//section[.//h2[normalize-space()='" + SECTION_SIGNAL_HUB + "']]//p[.//a]")
    Label signalHubDescription();

    @XPath(".//section[.//h2[normalize-space()='" + SECTION_SIGNAL_HUB + "']]//p//a")
    Button signalHubLink();

    @XPath(".//p[normalize-space()='" + LABEL_SIGNAL_HUB_AVAILABILITY + "']/parent::div/following-sibling::div//span")
    Label signalHubAvailability();
}
