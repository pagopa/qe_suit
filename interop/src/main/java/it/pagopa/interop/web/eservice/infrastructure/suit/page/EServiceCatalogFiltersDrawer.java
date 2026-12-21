package it.pagopa.interop.web.eservice.infrastructure.suit.page;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Switch;
import it.pagopa.infrastructure.suit.component.mui.TextField;

/**
 * Drawer "Filtri avanzati" del catalogo e-service, aperto dal pannello "Tutti gli e-service".
 * Gli switch sono ancorati al {@code name} dell'input (stabile); le combobox alla label del TextField.
 */
public interface EServiceCatalogFiltersDrawer extends Component {

    String TITLE = "Filtri avanzati";
    String DESCRIPTION = "Usa i filtri per una ricerca più specifica.";
    String SECTION_QUICK_SELECTION = "Selezione rapida";
    String SECTION_TEMPLATE = "Template";
    String SECTION_TECHNICAL_SPECS = "Specifiche tecniche";
    String SECTION_DELEGATIONS = "Deleghe e notifiche modifica dati";
    String BTN_REMOVE_FILTERS = "Rimuovi filtri";
    String BTN_APPLY = "Applica filtri";

    String LABEL_PROVIDER_CATEGORY = "Categoria erogatore";
    String LABEL_DATA_EXCHANGE = "Scambio dati";
    String LABEL_PROVIDES_OR_RECEIVES_DATA = "Eroga o riceve dati";
    String LABEL_CONSUMER_DELEGATIONS = "Deleghe in fruizione";

    //----------HEADER---------
    @XPath(".//h5")
    Label title();

    @XPath(".//h5/parent::div/following-sibling::p")
    Label description();

    @XPath(".//button[@aria-label='Chiudi il drawer']")
    Button closeButton();

    //----------SELEZIONE RAPIDA---------
    @XPath(".//p[normalize-space()='" + SECTION_QUICK_SELECTION + "']")
    Label quickSelectionTitle();

    // "E-service attivi" - Escludi gli e-service sospesi
    @XPath(".//span[contains(@class, 'MuiSwitch-root')][.//input[@name='onlyActiveEservices']]")
    Switch activeEservicesSwitch();

    // "Fruibili dal tuo ente" - In base agli attributi
    @XPath(".//span[contains(@class, 'MuiSwitch-root')][.//input[@name='availableForRequester']]")
    Switch usableByTenantSwitch();

    // "Già in fruizione" - Con richiesta attiva
    @XPath(".//span[contains(@class, 'MuiSwitch-root')][.//input[@name='subscribedByRequester']]")
    Switch alreadyInUseSwitch();

    @XPath(".//div[contains(@class, 'MuiTextField-root')][./label[normalize-space()='" + LABEL_PROVIDER_CATEGORY + "']]//input")
    TextField providerCategoryInput();

    //----------TEMPLATE---------
    @XPath(".//*[not(*) and normalize-space()='" + SECTION_TEMPLATE + "']")
    Label templateTitle();

    // "Creati da template"
    @XPath(".//span[contains(@class, 'MuiSwitch-root')][.//input[@name='onlyTemplateInstances']]")
    Switch createdFromTemplateSwitch();

    // "Con template finalità collegati"
    @XPath(".//span[contains(@class, 'MuiSwitch-root')][.//input[@name='hasLinkedPurposeTemplates']]")
    Switch linkedPurposeTemplateSwitch();

    //----------SPECIFICHE TECNICHE---------
    @XPath(".//p[normalize-space()='" + SECTION_TECHNICAL_SPECS + "']")
    Label technicalSpecsTitle();

    @XPath(".//div[contains(@class, 'MuiTextField-root')][./label[normalize-space()='" + LABEL_DATA_EXCHANGE + "']]//input")
    TextField dataExchangeInput();

    @XPath(".//div[contains(@class, 'MuiTextField-root')][./label[normalize-space()='" + LABEL_PROVIDES_OR_RECEIVES_DATA + "']]//input")
    TextField providesOrReceivesDataInput();

    //----------DELEGHE E NOTIFICHE---------
    @XPath(".//p[normalize-space()='" + SECTION_DELEGATIONS + "']")
    Label delegationsAndNotificationsTitle();

    @XPath(".//div[contains(@class, 'MuiTextField-root')][./label[normalize-space()='" + LABEL_CONSUMER_DELEGATIONS + "']]//input")
    TextField delegationsInput();

    // "Signal Hub" - Con servizio di notifica in caso di variazione dati
    @XPath(".//span[contains(@class, 'MuiSwitch-root')][.//input[@name='onlySignalHubEnabled']]")
    Switch signalHubSwitch();

    //----------FOOTER---------
    @XPath(".//button[normalize-space()='" + BTN_REMOVE_FILTERS + "']")
    Button removeFiltersButton();

    @XPath(".//button[@type='submit'][normalize-space()='" + BTN_APPLY + "']")
    Button applyFiltersButton();

    default void apply() {
        applyFiltersButton().click();
    }

    default void reset() {
        removeFiltersButton().click();
    }
}
