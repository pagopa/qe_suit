package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;

public interface CatalogEServiceTechnicalSpecsTab extends Component {

    String SPECS_SECTION = ".//section[.//h2[normalize-space(.)='Specifiche tecniche']]";
    String DOCS_SECTION = ".//section[.//h2[normalize-space(.)='Documentazione tecnica']]";
    String SIGNAL_HUB_SECTION = ".//section[.//h2[normalize-space(.)='Signal Hub']]";

    // --- Sezione: Specifiche tecniche ---

    @XPath(SPECS_SECTION + "//h2[normalize-space(.)='Specifiche tecniche']")
    Label technicalSpecsSectionTitle();

    @XPath(SPECS_SECTION + "//h3[normalize-space(.)='Interfaccia']")
    Label interfaceTitle();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='File']")
    Label interfaceFileLabel();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='File']/parent::div/following-sibling::div//button")
    Button interfaceFileDownloadButton();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Checksum file di interfaccia']")
    Label interfaceChecksumLabel();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Checksum file di interfaccia']/parent::div/following-sibling::div")
    Label interfaceChecksumValue();

    @XPath(SPECS_SECTION + "//h3[normalize-space(.)='Voucher']")
    Label voucherTitle();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Durata del voucher']")
    Label voucherLifespanLabel();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Durata del voucher']/parent::div/following-sibling::div")
    Label voucherLifespanValue();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Audience']")
    Label audienceLabel();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Audience']/parent::div/following-sibling::div")
    Label audienceValue();

    @XPath(SPECS_SECTION + "//h3[normalize-space(.)='Altre specifiche']")
    Label otherSpecsTitle();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Approvazione richieste']")
    Label agreementApprovalLabel();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Approvazione richieste']/parent::div/following-sibling::div")
    Label agreementApprovalValue();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Tipologia scambio dati']")
    Label dataExchangeTypeLabel();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Tipologia scambio dati']/parent::div/following-sibling::div")
    Label dataExchangeTypeValue();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Tipologia e-service']")
    Label eServiceTypeLabel();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Tipologia e-service']/parent::div/following-sibling::div")
    Label eServiceTypeValue();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Tecnologia']")
    Label technologyLabel();

    @XPath(SPECS_SECTION + "//p[normalize-space(.)='Tecnologia']/parent::div/following-sibling::div")
    Label technologyValue();

    // --- Sezione: Documentazione tecnica ---

    @XPath(DOCS_SECTION + "//h2[normalize-space(.)='Documentazione tecnica']")
    Label documentationSectionTitle();

    @XPath(DOCS_SECTION + "//p[normalize-space(.)='Elenco documenti']")
    Label documentsListLabel();

    @XPath(DOCS_SECTION + "//*[normalize-space(.)='Non sono stati forniti documenti']")
    Label noDocumentsMessage();

    // --- Sezione: Signal Hub ---

    @XPath(SIGNAL_HUB_SECTION + "//h2[normalize-space(.)='Signal Hub']")
    Label signalHubSectionTitle();

    @XPath(SIGNAL_HUB_SECTION + "//h2/following::p[1]")
    Label signalHubDescription();

    @XPath(SIGNAL_HUB_SECTION + "//a[normalize-space(.)='un servizio integrato']")
    Link signalHubGuideLink();

    @XPath(SIGNAL_HUB_SECTION + "//p[normalize-space(.)='Disponibilità del servizio']")
    Label signalHubAvailabilityLabel();

    @XPath(SIGNAL_HUB_SECTION + "//p[normalize-space(.)='Disponibilità del servizio']/parent::div/following-sibling::div")
    Label signalHubAvailabilityValue();
}

