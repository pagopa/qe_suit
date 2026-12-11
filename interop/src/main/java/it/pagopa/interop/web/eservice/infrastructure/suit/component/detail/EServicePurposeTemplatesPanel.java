package it.pagopa.interop.web.eservice.infrastructure.suit.component.detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.TextField;

import java.util.List;

/**
 * Pannello della tab "Template finalità" del dettaglio e-service (catalogo, lato fruitore).
 * Lista vuota mappata da HTML; risultati e badge filtri mappati da Figma (p33-35), da confermare al primo run.
 */
public interface EServicePurposeTemplatesPanel extends Component {

    String TITLE = "Template per la compilazione agevolata delle finalità";
    String DESCRIPTION = "Questa funzionalità ti guida durante l'analisi del rischio con annotazioni, documenti di supporto e alcune risposte precompilate. Il modello agevolato è reso disponibile per il riuso da altri enti e può essere usato senza vincoli.";
    String SEARCH_BY_NAME_LABEL = "Nome template";
    String SEARCH_BY_CREATOR_LABEL = "Nome creatore";
    String BTN_SEARCH = "Cerca";
    String BTN_ADVANCED_FILTERS = "Filtri avanzati";
    // Il numero di risultati è variabile: si verifica solo il formato (es. "0 risultati")
    String RESULTS_COUNTER_PATTERN = "^\\d+ risultati$";
    String EMPTY_STATE_TITLE = "Non ci sono elementi da mostrare";
    String EMPTY_STATE_DESCRIPTION = "Al momento non è disponibile nessun template finalità";
    // Intestazioni della tabella dei risultati (la quarta colonna, del bottone, è vuota)
    String COLUMN_TEMPLATE_NAME = "Nome template finalità";
    String COLUMN_CREATOR = "Nome creatore";
    String COLUMN_TARGET = "Destinatario";
    String BTN_GO_TO_TEMPLATE_PREFIX = "Vai al template";

    //----------HEADER---------
    @XPath(".//h2")
    Label title();

    @XPath(".//p[contains(normalize-space(), 'analisi del rischio')]")
    Label description();

    //----------RICERCA---------
    // Selettori sull'input (non sulla label); il testo della label si legge con getLabelText()
    @XPath(".//input[@id='q' or @name='q']")
    TextField searchByName();

    // Autocomplete con id dinamico: input ancorato alla label
    @XPath(".//label[normalize-space()='" + SEARCH_BY_CREATOR_LABEL + "']/following::input[@role='combobox'][1]")
    TextField searchByCreator();

    @XPath(".//button[@aria-label='Open the dropdown menu']")
    Button creatorDropdownButton();

    @XPath(".//form//button[@type='submit'][normalize-space()='" + BTN_SEARCH + "']")
    Button searchButton();

    // contains: con filtri applicati compare il badge numerico accanto alla scritta (es. "1 Filtri avanzati")
    @XPath(".//button[contains(normalize-space(), '" + BTN_ADVANCED_FILTERS + "')]")
    Button filtersButton();

    // Badge con il numero dei filtri attivi (HTML: span.MuiBadge-badge accanto a "Filtri avanzati")
    @XPath(".//span[contains(@class, 'MuiBadge-badge')]")
    Label filtersBadge();

    //----------RISULTATI (HTML: tabella con nome, creatore, destinatario e bottone "Vai al template")---------
    @XPath(".//table//thead//th")
    List<Label> tableHeaders();

    @XPath(".//table//tbody/tr")
    List<TemplateRow> templateRows();

    // Prima riga: elemento singolo, letto con i retry del framework per attendere il caricamento della tabella
    @XPath("(.//table//tbody/tr)[1]")
    TemplateRow firstTemplateRow();

    interface TemplateRow extends Component {
        @XPath("./td[1]")
        Label name();

        @XPath("./td[2]")
        Label creator();

        @XPath("./td[3]")
        Label target();

        @XPath(".//button[starts-with(@aria-label, '" + BTN_GO_TO_TEMPLATE_PREFIX + "')]")
        Button goToTemplateButton();
    }

    //----------CONTATORE---------
    // Label "<N> risultati": ancorata alla parola fissa, mai al valore
    @XPath(".//p[contains(normalize-space(), 'risultati')]")
    Label resultsCounterLabel();

    @XPath(".//p[contains(normalize-space(), 'risultati')]/strong")
    Label resultsCount();

    //----------STATO VUOTO---------
    @XPath(".//*[@role='status']//p")
    Label emptyStateTitle();

    @XPath(".//*[@role='status']//span")
    Label emptyStateDescription();

    default int totalResults() {
        return Integer.parseInt(resultsCount().read().trim());
    }

    default void search(String templateName) {
        searchByName().cleanAndWriteAndAssert(templateName);
        searchButton().click();
    }
}
