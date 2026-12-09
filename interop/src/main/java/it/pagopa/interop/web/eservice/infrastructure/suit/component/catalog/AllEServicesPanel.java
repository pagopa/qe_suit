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

    //----------RICERCA---------
    @XPath(".//label[@for='keyword']")
    TextField searchByName();

    @XPath(".//label[normalize-space()='" + SEARCH_BY_PROVIDER_PLACEHOLDER + "']")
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

    default void search(String keyword) {
        searchByName().cleanAndWriteAndAssert(keyword);
        searchButton().click();
    }
}
