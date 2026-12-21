package it.pagopa.ndc.web.catalog.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.bootstrap.Button;
import it.pagopa.infrastructure.suit.component.bootstrap.Switch;
import it.pagopa.infrastructure.suit.component.bootstrap.TextField;

import java.util.List;

/**
 * "Cerca nel catalogo": search form and filters, "Filtri applicati", the results bar and the result cards (WI-2).
 * Its root is the smallest block that holds the section heading and the number of results.
 *
 * <p>Ticking a filter option only changes the dropdown text; "Applica" or Enter in the keyword field applies
 * everything. Removing a chip, or all of them, searches again at once and keeps sort and view.</p>
 */
@XPath(".//*[self::h2 or self::h3][normalize-space()='Cerca nel catalogo']/ancestor::*[.//*[@role='status']][1]")
public interface SearchResultsSection extends Component {

    String TYPE_FILTER_LABEL = "Filtra per strumento semantico";
    String RIGHTS_HOLDER_FILTER_LABEL = "Filtra per titolare";
    String CATEGORY_FILTER_LABEL = "Filtra per categoria";

    // ---- Search form ----

    @XPath(".//*[self::h2 or self::h3][normalize-space()='Cerca nel catalogo']")
    Label title();

    /** Desktop keyword field (the mobile "Affina la ricerca" dialog has its own copy). */
    @XPath(".//input[@placeholder='Inserisci una o più parole chiave']"
            + "[not(ancestor::*[@role='dialog' or @aria-modal='true' or contains(concat(' ',@class,' '),' modal ')])]")
    TextField keywordInput();

    @XPath(".//*[normalize-space()='" + TYPE_FILTER_LABEL + "']/ancestor::*[.//*[@aria-expanded]][1]")
    FilterDropdown typeFilter();

    @XPath(".//*[normalize-space()='" + RIGHTS_HOLDER_FILTER_LABEL + "']/ancestor::*[.//*[@aria-expanded]][1]")
    FilterDropdown rightsHolderFilter();

    @XPath(".//*[normalize-space()='" + CATEGORY_FILTER_LABEL + "']/ancestor::*[.//*[@aria-expanded]][1]")
    FilterDropdown categoryFilter();

    @XPath(".//button[normalize-space()='Applica']")
    Button applyButton();

    // ---- Applied filters ----

    /** Heading for screen readers only (Confluence part 1, section 6). */
    @XPath(".//*[self::h2 or self::h3 or self::h4][normalize-space()='Filtri applicati']")
    Label appliedFiltersHeading();

    @XPath(".//*[normalize-space()='Nessuna selezione effettuata.'][not(*[normalize-space()='Nessuna selezione effettuata.'])]")
    Label noFiltersMessage();

    /**
     * Chips in a list right after the heading. The list must come before the results count, otherwise with no
     * filters the list of the sort menu would match.
     */
    @XPath(".//*[normalize-space()='Filtri applicati']/following::ul[1][following::*[@role='status'][contains(normalize-space(),'Risultati')]]/li")
    List<ActiveFilterChip> appliedFilterChips();

    @XPath(".//*[self::button or self::a][normalize-space()='Rimuovi tutti i filtri']")
    Button removeAllFiltersButton();

    // ---- Results bar ----

    @XPath(".//*[@role='status'][contains(normalize-space(),'Risultati')]")
    Label resultsCount();

    @XPath(".//button[@aria-label='Visualizza risultati su 3 colonne']")
    Switch threeColumnsSwitch();

    @XPath(".//button[@aria-label='Visualizza risultati su 2 colonne']")
    Switch twoColumnsSwitch();

    @XPath(".//*[@aria-label='Ordina risultati per']/ancestor::*[.//ul//a][1]")
    SortDropdown sortDropdown();

    // ---- Results ----

    List<SemanticAssetCard> cards();

    /** A link ?offset=N that also works without JavaScript (WI-2). */
    @XPath(".//*[self::button or self::a][normalize-space()='Mostra più risultati']")
    Link showMoreLink();

    @XPath(".//*[normalize-space()='Nessun risultato trovato'][not(*[normalize-space()='Nessun risultato trovato'])]")
    Label noResultsTitle();

    /** "Nessun risultato trovato per il termine …". */
    @XPath(".//*[starts-with(normalize-space(),'Nessun risultato trovato per il termine')]"
            + "[not(*[starts-with(normalize-space(),'Nessun risultato trovato per il termine')])]")
    Label noResultsMessage();

    // ---- Helpers ----

    default void search(String keyword) {
        keywordInput().cleanAndWrite(keyword);
        applyButton().click();
    }

    default List<String> appliedFilterTexts() {
        return appliedFilterChips().stream().map(ActiveFilterChip::read).toList();
    }

    /** Number in "424 Risultati". */
    default int resultsCountValue() {
        return Integer.parseInt(resultsCount().read().replaceAll("\\D", ""));
    }

    default List<String> cardTitles() {
        return cards().stream().map(card -> card.title().read().trim()).toList();
    }
}
