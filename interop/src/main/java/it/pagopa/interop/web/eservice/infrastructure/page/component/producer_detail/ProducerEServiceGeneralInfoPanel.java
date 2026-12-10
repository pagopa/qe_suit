package it.pagopa.interop.web.eservice.infrastructure.page.component.producer_detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;

import java.util.List;

/**
 * Tab "Informazioni generali" del dettaglio e-service lato erogatore (redesign, Figma p38).
 * Mappato da Figma senza HTML: selettori ancorati ai testi, da confermare al primo run.
 * I valori dei campi seguono il pattern del dettaglio fruitore (label in un div, valore nel div successivo).
 */
public interface ProducerEServiceGeneralInfoPanel extends Component {

    String SECTION_ESERVICE_INFO = "Informazioni e-service";
    String SECTION_VERSION_INFO = "Informazioni versione";
    String SECTION_DOWNLOAD = "Download";
    String SECTION_USEFUL_LINKS = "Link utili";
    String LABEL_NAME = "Nome dell'e-service";
    String LABEL_DESCRIPTION = "Descrizione dell'e-service";
    String LABEL_DATA_EXCHANGE_TYPE = "Tipologia scambio dati";
    String LABEL_ESERVICE_TYPE = "Tipologia e-service";
    String LABEL_PERSONAL_DATA = "Eroga dati personali";
    String LABEL_VERSION_DESCRIPTION = "Descrizione della versione";
    String LABEL_AGREEMENT_APPROVAL = "Approvazione richieste";
    String LABEL_PUBLICATION_DATE = "Data pubblicazione";
    // Da Figma, ricostruiti dal text layer ("Scarica questa versione", "Scarica elenco dei fruitori")
    String DOWNLOAD_VERSION_FRAGMENT = "questa versione";
    String DOWNLOAD_CONSUMERS_FRAGMENT = "elenco dei fruitori";
    String BTN_EDIT = "Modifica";

    @XPath(".//*[self::h2 or self::h3][normalize-space()='" + SECTION_ESERVICE_INFO + "']")
    Label eServiceInfoTitle();

    @XPath(".//*[self::h2 or self::h3][normalize-space()='" + SECTION_VERSION_INFO + "']")
    Label versionInfoTitle();

    @XPath(".//*[self::h2 or self::h3][normalize-space()='" + SECTION_DOWNLOAD + "']")
    Label downloadTitle();

    @XPath(".//*[self::h2 or self::h3][normalize-space()='" + SECTION_USEFUL_LINKS + "']")
    Label usefulLinksTitle();

    //----------INFORMAZIONI E-SERVICE---------
    @XPath(".//p[normalize-space()=\"" + LABEL_NAME + "\"]/parent::div/following-sibling::div")
    Label eServiceName();

    @XPath(".//p[normalize-space()=\"" + LABEL_DESCRIPTION + "\"]/parent::div/following-sibling::div")
    Label eServiceDescription();

    @XPath(".//p[normalize-space()='" + LABEL_DATA_EXCHANGE_TYPE + "']/parent::div/following-sibling::div")
    Label dataExchangeType();

    @XPath(".//p[normalize-space()='" + LABEL_ESERVICE_TYPE + "']/parent::div/following-sibling::div")
    Label eServiceType();

    @XPath(".//p[normalize-space()='" + LABEL_PERSONAL_DATA + "']/parent::div/following-sibling::div")
    Label personalData();

    //----------INFORMAZIONI VERSIONE---------
    @XPath(".//p[normalize-space()='" + LABEL_VERSION_DESCRIPTION + "']/parent::div/following-sibling::div")
    Label versionDescription();

    @XPath(".//p[normalize-space()='" + LABEL_AGREEMENT_APPROVAL + "']/parent::div/following-sibling::div")
    Label agreementApproval();

    @XPath(".//p[normalize-space()='" + LABEL_PUBLICATION_DATE + "']/parent::div/following-sibling::div")
    Label publicationDate();

    // Bottoni "Modifica" delle sezioni (erogatore)
    @XPath(".//button[normalize-space()='" + BTN_EDIT + "']")
    List<Button> editButtons();

    //----------DOWNLOAD---------
    @XPath(".//*[self::a or self::button][contains(normalize-space(), '" + DOWNLOAD_VERSION_FRAGMENT + "')]")
    Button downloadVersionButton();

    @XPath(".//*[self::a or self::button][contains(normalize-space(), '" + DOWNLOAD_CONSUMERS_FRAGMENT + "')]")
    Button downloadConsumersButton();
}
