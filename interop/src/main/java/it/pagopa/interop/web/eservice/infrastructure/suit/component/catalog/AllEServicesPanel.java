package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Pagination;
import it.pagopa.infrastructure.suit.component.TextField;

import java.util.List;

/**
 * Pannello della tab "Tutti gli e-service" del catalogo e-service.
 * Contiene ricerca, filtri avanzati, ordinamento, contatore risultati, griglia e paginazione.
 */
public interface AllEServicesPanel extends Component {

    String SEARCH_BY_KEY_PLACEHOLDER = "Cerca per parola chiave";
    String SEARCH_BY_PROVIDER_PLACEHOLDER = "Cerca per erogatore";
    String BTN_SEARCH = "Cerca";
    String BTN_ADVANCED_FILTERS = "Filtri avanzati";
    String SORT_MOST_RECENT = "Dal più recente";
    String SORT_LEAST_RECENT = "Dal meno recente";
    String SORT_NAME_ASC = "Nome e-service (A-Z)";
    String SORT_NAME_DESC = "Nome e-service (Z-A)";
    // Da SRS/Figma: dopo una ricerca per parola chiave l'ordinamento passa automaticamente a "Per rilevanza"
    String SORT_RELEVANCE = "Per rilevanza";
    String BTN_CLEAR_ALL = "Cancella tutto";
    // Il numero di risultati è variabile: si verifica solo il formato (es. "1604 risultati")
    String RESULTS_COUNTER_PATTERN = "^\\d+ risultati$";
    List<String> SORT_OPTIONS = List.of(SORT_MOST_RECENT, SORT_LEAST_RECENT, SORT_NAME_ASC, SORT_NAME_DESC, SORT_RELEVANCE);
    // Ricerca senza risultati (testi della UI: nel Figma non c'è una schermata dedicata)
    String NO_RESULTS_TITLE = "Non ci sono risultati per questa ricerca";
    // "Cerca con un’altra parola o usa altri filtri.": frammento senza l'apostrofo tipografico
    String NO_RESULTS_DESCRIPTION_FRAGMENT = "Cerca con un";

    //----------RICERCA---------
    // Selettori sull'input (non sulla label): scrittura e pulizia agiscono sul valore del campo.
    // Il testo della label ("placeholder" MUI) si legge con getLabelText().
    @XPath(".//input[@id='keyword' or @name='keyword']")
    TextField searchByName();

    @XPath(".//label[normalize-space()='" + SEARCH_BY_PROVIDER_PLACEHOLDER + "']/following::input[@role='combobox'][1]")
    TextField searchByProvider();

    // Apre la tendina dell'autocomplete "Cerca per erogatore"
    @XPath(".//button[@aria-label='Open the dropdown menu']")
    Button providerDropdownButton();

    @XPath(".//form//button[@type='submit'][normalize-space()='" + BTN_SEARCH + "']")
    Button searchButton();

    //----------FILTRI E ORDINAMENTO---------
    // Apre il drawer laterale dei filtri
    @XPath(".//button[normalize-space()='" + BTN_ADVANCED_FILTERS + "']")
    Button filtersButton();

    // Bottone di ordinamento (il testo riporta l'ordinamento corrente, es. "Dal più recente")
    @XPath(".//button[@aria-haspopup='true'][.//*[@data-testid='SortSharpIcon']]")
    Button sortButton();

    // Azzera ricerca e filtri (da Figma; probabilmente visibile solo con ricerca/filtri attivi)
    @XPath(".//button[normalize-space()='" + BTN_CLEAR_ALL + "']")
    Button clearAllButton();

    // Voci del menu di ordinamento (Figma p16-17). Popover renderizzato fuori dal pannello: selettore assoluto.
    // Da confermare al primo run (mappato da Figma, senza HTML).
    @XPath("//ul[@role='menu']//li[@role='menuitem']")
    List<Button> sortMenuItems();

    // Opzioni della tendina "Cerca per erogatore" (Figma p11-12). Listbox MUI fuori dal pannello.
    // Da confermare al primo run (mappato da Figma, senza HTML).
    @XPath("//*[@role='listbox']//*[@role='option']")
    List<Label> providerOptions();

    // Prima opzione della tendina: elemento singolo, letto con i retry del framework per attendere il caricamento
    @XPath("(//*[@role='listbox']//*[@role='option'])[1]")
    Label firstProviderOption();

    // Input "Cerca per erogatore" con la tendina aperta (autocomplete MUI: aria-expanded="true")
    @XPath(".//label[normalize-space()='" + SEARCH_BY_PROVIDER_PLACEHOLDER + "']/following::input[@role='combobox'][1][@aria-expanded='true']")
    Label providerListExpanded();

    //----------STATO VUOTO---------
    // Ricerca senza risultati (HTML): contenitore role="status" con <p> titolo e <span> descrizione.
    // Selettore assoluto: lo stato vuoto è renderizzato fuori dal tabpanel.
    @XPath("//*[@role='status']//p[normalize-space()='" + NO_RESULTS_TITLE + "']")
    Label noResultsTitle();

    @XPath("//*[@role='status']//span[contains(normalize-space(), '" + NO_RESULTS_DESCRIPTION_FRAGMENT + "')]")
    Label noResultsDescription();

    //----------CONTATORE---------
    // Label "<N> risultati": ancorata alla parola fissa, mai al valore
    @XPath(".//p[contains(normalize-space(), 'risultati')]")
    Label resultsCounterLabel();

    @XPath(".//p[contains(normalize-space(), 'risultati')]/strong")
    Label resultsCount();

    //----------GRIGLIA---------
    List<EServiceCatalogCard> cards();

    //----------FOOTER---------
    // Select "elementi per pagina" (il componente comune PageSize usa un id diverso)
    @XPath(".//*[@id='items-per-page-select']")
    Button itemsPerPageSelect();

    Pagination pagination();

    default int totalResults() {
        return Integer.parseInt(resultsCount().read().trim());
    }

    /**
     * Card raccolta del template indicato (card con nome = nome template e link "Vai alla raccolta").
     */
    default EServiceCatalogCard collectionCard(String templateName) {
        return cards().stream()
                .filter(card -> card.isCollection() && templateName.equals(card.eServiceName().read().trim()))
                .findFirst()
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Raccolta '" + templateName + "' non presente tra i risultati."));
    }

    default void openSortMenu() {
        sortButton().click();
    }

    /**
     * Apre il menu di ordinamento e seleziona la voce indicata (es. {@link #SORT_NAME_ASC}).
     */
    default void sortBy(String option) {
        openSortMenu();
        sortMenuItems().stream()
                .filter(item -> option.equals(item.read().trim()))
                .findFirst()
                .orElseThrow(() -> new java.util.NoSuchElementException("Voce di ordinamento '" + option + "' non presente."))
                .click();
    }

    /**
     * Digita nel campo "Cerca per erogatore" per aprire la tendina dei suggerimenti.
     */
    default void typeProvider(String text) {
        searchByProvider().cleanAndWrite(text);
        // La scrittura può chiudere il popup dell'autocomplete: se è chiuso lo si riapre con la freccia
        if (!providerListExpanded().exists()) {
            providerDropdownButton().click();
        }
        // Le opzioni arrivano in modo asincrono: si attende la prima prima di leggere la lista
        firstProviderOption().read();
    }

    default void search(String keyword) {
        searchByName().cleanAndWriteAndAssert(keyword);
        searchButton().click();
    }
}
