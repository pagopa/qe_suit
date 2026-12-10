package it.pagopa.interop.web.eservice.infrastructure.page.component.producer_detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;

/**
 * Tab "Specifiche tecniche" del dettaglio e-service lato erogatore (redesign, Figma p39).
 * Rispetto al fruitore aggiunge Identificativi e Portachiavi associati.
 * Mappato da Figma senza HTML: selettori ancorati ai testi, da confermare al primo run.
 */
public interface ProducerEServiceTechnicalSpecsPanel extends Component {

    String SECTION_TECHNICAL_SPECS = "Specifiche tecniche";
    String SECTION_IDENTIFIERS = "Identificativi";
    String LABEL_ESERVICE_ID = "ID e-service";
    String LABEL_VERSION_ID = "ID versione";
    String LABEL_PRODUCER_ID = "ID erogatore";
    String LABEL_CHECKSUM = "Checksum file di interfaccia";
    String LABEL_TECHNOLOGY = "Tecnologia";
    String SECTION_KEYCHAINS = "Portachiavi associati";
    String BTN_ADD = "Aggiungi";
    // Da Figma, ricostruito dal text layer ("Attivazione del servizio")
    String LABEL_SIGNAL_HUB_ACTIVATION = "Attivazione del servizio";
    String CHECKSUM_PATTERN = "^[0-9a-f]{64}$";
    String UUID_PATTERN = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$";

    @XPath(".//*[self::h2 or self::h3][normalize-space()='" + SECTION_TECHNICAL_SPECS + "']")
    Label technicalSpecsTitle();

    @XPath(".//p[normalize-space()='" + LABEL_CHECKSUM + "']/parent::div/following-sibling::div")
    Label interfaceChecksum();

    @XPath(".//p[normalize-space()='" + LABEL_TECHNOLOGY + "']/parent::div/following-sibling::div")
    Label technology();

    //----------IDENTIFICATIVI---------
    @XPath(".//*[self::h2 or self::h3][normalize-space()='" + SECTION_IDENTIFIERS + "']")
    Label identifiersTitle();

    @XPath(".//p[normalize-space()='" + LABEL_ESERVICE_ID + "']/parent::div/following-sibling::div")
    Label eServiceId();

    @XPath(".//p[normalize-space()='" + LABEL_VERSION_ID + "']/parent::div/following-sibling::div")
    Label versionId();

    @XPath(".//p[normalize-space()='" + LABEL_PRODUCER_ID + "']/parent::div/following-sibling::div")
    Label producerId();

    //----------SIGNAL HUB---------
    @XPath(".//p[normalize-space()='" + LABEL_SIGNAL_HUB_ACTIVATION + "']")
    Label signalHubActivationLabel();

    //----------PORTACHIAVI ASSOCIATI---------
    @XPath(".//*[self::h2 or self::h3 or self::p][normalize-space()='" + SECTION_KEYCHAINS + "']")
    Label keychainsTitle();

    @XPath(".//*[self::h2 or self::h3 or self::p][normalize-space()='" + SECTION_KEYCHAINS + "']/following::button[normalize-space()='" + BTN_ADD + "'][1]")
    Button addKeychainButton();
}
