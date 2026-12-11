package it.pagopa.interop.web.eservice.infrastructure.suit.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Gettable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Chip;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Tabs;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.AgreementRequestDialog;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.AgreementUpgradeDialog;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceEntryRequirementsPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServicePurposeTemplatesFiltersDrawer;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceGeneralInfoPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServicePurposeTemplatesPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceTechnicalSpecsPanel;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import org.assertj.core.api.SoftAssertions;

import java.util.List;

@Url("${interop.web.catalog}/${eserviceId}/${descriptorId}")
public interface EServiceDetailPage extends Page {

    String TAB_GENERAL_INFO = "Informazioni generali";
    String TAB_ENTRY_REQUIREMENTS = "Requisiti di accesso";
    String TAB_TECHNICAL_SPECS = "Specifiche tecniche";
    String TAB_PURPOSE_TEMPLATES = "Template finalità";
    String VERSION_TITLE = "Versione";
    String SEE_LATEST_VERSION = "Vedi ultima versione";
    // Alert (Figma): "Il tuo ente non possiede gli attributi necessari per richiedere la fruizione. Verifica i requisiti di accesso"
    String MISSING_ATTRIBUTES_FRAGMENT = "non possiede gli attributi necessari";
    // Stati versione da Figma (p66-73): versione superata da una più recente e versione sospesa
    String VERSION_STATE_DEPRECATED = "obsoleta";
    String VERSION_STATE_SUSPENDED = "sospesa";
    String BTN_REQUEST_AGREEMENT = "Richiedi fruizione";
    String BTN_VIEW_AGREEMENT = "Visualizza richiesta";
    String BTN_COMPLETE_AGREEMENT = "Completa richiesta";
    String BTN_UPGRADE_AGREEMENT = "Aggiorna a nuova versione";
    // Frammenti degli avvisi (Figma p64, p66, p67)
    String ALERT_NEW_VERSION_AVAILABLE_FRAGMENT = "disponibile una nuova versione";
    String ALERT_ARCHIVING_NO_NEW_REQUESTS_FRAGMENT = "non può accettare nuove richieste di fruizione";
    String ALERT_ARCHIVING_ONLY_NEW_VERSION_FRAGMENT = "potrai utilizzare solo la nuova versione";
    // Frammenti degli avvisi di sospensione e archiviazione dell'e-service (Figma p68-p73)
    String ALERT_SUSPENDED_NO_NEW_REQUESTS_FRAGMENT = "Fino alla sua riattivazione non può accettare nuove richieste";
    String ALERT_SUSPENDED_NO_DATA_EXCHANGE_FRAGMENT = "Fino alla sua riattivazione non potrai scambiare dati";
    String ALERT_ESERVICE_ARCHIVING_FRAGMENT = "Questo e-service è in fase di archiviazione";
    // Versione obsoleta in archiviazione (Figma "Versione obsoleta in archiviazione"): etichetta e avvisi con data variabile
    String VERSION_STATE_ARCHIVING = "in archiviazione";
    // Versione attiva di e-service in archiviazione (Figma "Versione attiva di e-service in archiviazione"): data variabile
    String ALERT_ARCHIVING_ESERVICE_NOT_CONSUMER_PATTERN = "Questo e-service è in fase di archiviazione\\. "
            + "Sarà archiviato il giorno \\d{2}/\\d{2}/\\d{4} e non può accettare nuove richieste di fruizione\\.";
    String ALERT_ARCHIVING_ESERVICE_CONSUMER_PATTERN = "Questo e-service è in fase di archiviazione "
            + "e sarà archiviato il giorno \\d{2}/\\d{2}/\\d{4}\\.";
    // Versione obsoleta di e-service in archiviazione, fruitore (Figma "Versione obsoleta di e-service in archiviazione").
    // Il non fruitore ha lo stesso testo della versione attiva (ALERT_ARCHIVING_ESERVICE_NOT_CONSUMER_PATTERN).
    String ALERT_ARCHIVING_ESERVICE_DEPRECATED_VERSION_CONSUMER_PATTERN = "Questo e-service è in fase di archiviazione\\. "
            + "Sarà archiviato il giorno \\d{2}/\\d{2}/\\d{4}\\.";
    String ALERT_ARCHIVING_VERSION_NOT_CONSUMER_PATTERN = "Questa versione è in fase di archiviazione\\. "
            + "Sarà archiviata il giorno \\d{2}/\\d{2}/\\d{4} e non può accettare nuove richieste di fruizione\\.";
    String ALERT_ARCHIVING_VERSION_CONSUMER_PATTERN = "Questa versione dell’e-service sarà archiviata il giorno "
            + "\\d{2}/\\d{2}/\\d{4}\\. Dopo questa data potrai utilizzare solo la nuova versione per scambiare dati con l’e-service\\.";
    // Avviso della versione obsoleta (Figma "Versione obsoleta", fruitore)
    String ALERT_DEPRECATED_VERSION = "Questa versione dell’e-service è obsoleta, ma è ancora attiva. "
            + "È disponibile una nuova versione.";

    @XPath(".//h1")
    Readable<String> pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath(".//button[normalize-space()='" + BTN_REQUEST_AGREEMENT + "']")
    Button agreementButton();

    //----------AZIONI SULLA RICHIESTA DI FRUIZIONE (Figma p59-p67; mappate senza HTML, da confermare al primo run)---------
    @XPath(".//*[self::a or self::button][normalize-space()='" + BTN_VIEW_AGREEMENT + "']")
    Button viewAgreementButton();

    @XPath(".//*[self::a or self::button][normalize-space()='" + BTN_COMPLETE_AGREEMENT + "']")
    Button completeAgreementButton();

    @XPath(".//*[self::a or self::button][normalize-space()='" + BTN_UPGRADE_AGREEMENT + "']")
    Button upgradeAgreementButton();

    // Con 3 o più azioni: pulsante principale "Visualizza richiesta" + pulsante menu con le altre azioni
    // (Figma "Visualizza richiesta fruizione + Richiedi fruizione + Completa richiesta"; mappato senza HTML, da confermare)
    @XPath(".//*[self::a or self::button][normalize-space()='" + BTN_VIEW_AGREEMENT + "']/following::button[1]")
    Button actionsMenuButton();

    // Voci del menu MUI, renderizzato fuori da <main>: selettore assoluto
    String ACTIONS_MENU_ITEMS_XPATH = "//*[@role='menu']//*[@role='menuitem']";

    @XPath(ACTIONS_MENU_ITEMS_XPATH)
    List<Button> actionsMenuItems();

    // Prima voce: elemento singolo, letto con i retry del framework per attendere l'apertura del menu
    @XPath("(" + ACTIONS_MENU_ITEMS_XPATH + ")[1]")
    Label firstActionsMenuItem();

    // Avvisi di pagina (versione obsoleta, archiviazione, attributi mancanti)
    @XPath(".//*[contains(@class, 'MuiAlert-root')]")
    List<Label> alerts();

    // Error path (Figma): mostrato solo se l'ente non possiede gli attributi richiesti per la fruizione
    @XPath(".//*[contains(@class, 'MuiAlert-root')][contains(normalize-space(), '" + MISSING_ATTRIBUTES_FRAGMENT + "')]")
    Label missingAttributesAlert();

    // Link "Verifica i requisiti di accesso" nell'alert (Figma p36/p62). Da confermare al primo run (mappato senza HTML).
    @XPath(".//*[contains(@class, 'MuiAlert-root')][contains(normalize-space(), '" + MISSING_ATTRIBUTES_FRAGMENT + "')]"
            + "//*[self::a or self::button][contains(normalize-space(), 'requisiti di accesso')]")
    Button missingAttributesLink();

    //----------HEADER VERSIONE---------
    @XPath(".//h2[normalize-space()='" + VERSION_TITLE + "']")
    Label versionTitle();

    // Numero della versione visualizzata (es. "1")
    @XPath(".//h2[normalize-space()='" + VERSION_TITLE + "']/following-sibling::button")
    Button versionButton();

    // Stato della versione (es. "attiva")
    @XPath(".//h2[normalize-space()='" + VERSION_TITLE + "']/following-sibling::div//*[contains(@class, 'MuiChip-root')]")
    Chip versionStateChip();

    // Tutte le etichette della versione (es. "obsoleta" e "in archiviazione")
    @XPath(".//h2[normalize-space()='" + VERSION_TITLE + "']/following-sibling::div//*[contains(@class, 'MuiChip-root')]")
    List<Label> versionStateChips();

    default List<String> versionStateChipTexts() {
        return versionStateChips().stream().map(Label::read).filter(java.util.Objects::nonNull)
                .map(text -> text.replaceAll("\\s+", " ").trim()).toList();
    }

    // Link alla versione più recente, presente quando si visualizza una versione non ultima (Figma p66-67, p72-73).
    // Da confermare al primo run (mappato da Figma, senza HTML).
    @XPath(".//*[self::a or self::button][normalize-space()='" + SEE_LATEST_VERSION + "']")
    Button seeLatestVersionLink();

    //----------DIALOG E DRAWER (renderizzati fuori da <main>: selettori assoluti)---------
    @XPath("//div[@role='dialog'][.//*[normalize-space()='" + AgreementUpgradeDialog.TITLE + "']]")
    AgreementUpgradeDialog agreementUpgradeDialog();

    // Dialog aperto da "Richiedi fruizione" (individuato per prefisso del titolo, indipendente dal tipo di apostrofo)
    @XPath("//div[@role='dialog'][.//h2[starts-with(normalize-space(), '" + AgreementRequestDialog.TITLE_PREFIX + "')]]")
    AgreementRequestDialog agreementRequestDialog();

    // Dialog aperto da "Completa richiesta" quando ci sono più richieste in bozza (stessa struttura del precedente)
    @XPath("//div[@role='dialog'][.//h2[starts-with(normalize-space(), '" + AgreementRequestDialog.COMPLETE_TITLE_PREFIX + "')]]")
    AgreementRequestDialog agreementCompletionDialog();

    // Dialog aperto da "Visualizza richiesta" quando ci sono più richieste (stessa struttura del precedente)
    @XPath("//div[@role='dialog'][.//h2[starts-with(normalize-space(), '" + AgreementRequestDialog.VIEW_TITLE_PREFIX + "')]]")
    AgreementRequestDialog agreementViewDialog();

    // Dialog aperto da "Aggiorna a nuova versione" su una versione obsoleta con più richieste
    // (prefisso diverso da "Aggiornamento richiesta di fruizione", il dialog di conferma dell'aggiornamento)
    @XPath("//div[@role='dialog'][.//h2[starts-with(normalize-space(), '" + AgreementRequestDialog.UPGRADE_TITLE_PREFIX + "')]]")
    AgreementRequestDialog agreementUpgradeRequestDialog();

    // Individuato da titolo e bottone (non dall'etichetta del campo, che differisce dal Figma)
    @XPath("//div[contains(@class, 'MuiDrawer-root')][.//h5[normalize-space()='" + EServicePurposeTemplatesFiltersDrawer.TITLE + "']]"
            + "[.//button[normalize-space()='" + EServicePurposeTemplatesFiltersDrawer.BTN_APPLY_FILTERS + "']]")
    EServicePurposeTemplatesFiltersDrawer purposeTemplatesFiltersDrawer();

    //----------TAB (id stabili per suffisso: -T-<key> / -P-<key>)---------
    @XPath(".//button[@role='tab'][contains(@id, '-T-generalInfo')]")
    Tabs.Tab generalInfoTab();

    @XPath(".//button[@role='tab'][contains(@id, '-T-entryRequirements')]")
    Tabs.Tab entryRequirementsTab();

    @XPath(".//button[@role='tab'][contains(@id, '-T-technicalSpecs')]")
    Tabs.Tab technicalSpecsTab();

    @XPath(".//button[@role='tab'][contains(@id, '-T-purposeTemplates')]")
    Tabs.Tab purposeTemplatesTab();

    @XPath(".//div[@role='tabpanel'][contains(@id, '-P-generalInfo')]")
    EServiceGeneralInfoPanel generalInfoPanel();

    default void openGeneralInfoTab() {
        generalInfoTab().click();
    }

    default void openEntryRequirementsTab() {
        entryRequirementsTab().click();
    }

    default void openTechnicalSpecsTab() {
        technicalSpecsTab().click();
    }

    default void openPurposeTemplatesTab() {
        purposeTemplatesTab().click();
    }

    default AgreementRequestDialog openAgreementRequestDialog() {
        agreementButton().click();
        agreementRequestDialog().title().read();
        return agreementRequestDialog();
    }

    default AgreementRequestDialog openAgreementCompletionDialog() {
        completeAgreementButton().click();
        agreementCompletionDialog().title().read();
        return agreementCompletionDialog();
    }

    default List<String> openActionsMenuAndReadItems() {
        actionsMenuButton().click();
        firstActionsMenuItem().read();
        return actionsMenuItems().stream().map(Button::read).filter(java.util.Objects::nonNull)
                .map(text -> text.replaceAll("\\s+", " ").trim()).toList();
    }

    default void clickActionsMenuItem(String text) {
        actionsMenuButton().click();
        firstActionsMenuItem().read();
        actionsMenuItems().stream()
                .filter(item -> item.read() != null && item.read().contains(text))
                .findFirst()
                .orElseThrow(() -> new java.util.NoSuchElementException("Voce del menu delle azioni non trovata: " + text))
                .click();
    }

    default AgreementRequestDialog openAgreementUpgradeRequestDialog() {
        upgradeAgreementButton().click();
        agreementUpgradeRequestDialog().title().read();
        return agreementUpgradeRequestDialog();
    }

    default AgreementRequestDialog openAgreementViewDialog() {
        viewAgreementButton().click();
        agreementViewDialog().title().read();
        return agreementViewDialog();
    }
    @XPath(".//div[@role='tabpanel'][contains(@id, '-P-entryRequirements')]")
    EServiceEntryRequirementsPanel entryRequirementsPanel();

    @XPath(".//div[@role='tabpanel'][contains(@id, '-P-technicalSpecs')]")
    EServiceTechnicalSpecsPanel technicalSpecsPanel();

    @XPath(".//div[@role='tabpanel'][contains(@id, '-P-purposeTemplates')]")
    EServicePurposeTemplatesPanel purposeTemplatesPanel();

    /**
     * Criterio di pagina caricata valido in ogni stato della richiesta di fruizione: "Richiedi fruizione"
     * non è presente con richiesta attiva o con versione in archiviazione (Figma p61, p66, p67).
     */
    @Override
    default void assertLoaded() {
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(breadcrumbs().getLastItemText()).as("Breadcrumbs last item text").isEqualTo("Visualizza e-service");
            softly.assertThat(versionTitle().get(Gettable.FindPolicy.PRESENT)).as("Version title").isPresent();
        });
    }

    default List<String> alertMessages() {
        return alerts().stream().map(Label::read).filter(java.util.Objects::nonNull)
                .map(text -> text.replaceAll("\\s+", " ").trim()).toList();
    }
}
