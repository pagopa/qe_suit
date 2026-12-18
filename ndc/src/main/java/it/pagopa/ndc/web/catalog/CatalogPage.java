package it.pagopa.ndc.web.catalog;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.infrastructure.suit.component.TextField;
import it.pagopa.ndc.web.catalog.component.ActiveFilterChip;
import it.pagopa.ndc.web.catalog.component.CheckboxDropdownFilter;
import it.pagopa.ndc.web.catalog.component.DropdownTrigger;
import it.pagopa.ndc.web.catalog.component.SemanticAssetCard;
import it.pagopa.ndc.web.catalog.component.StatCard;
import it.pagopa.ndc.web.catalog.component.ToggleButton;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Catalogue page (/catalogo/, WI-2 / NDC-105).
 *
 * <p>Reference: the NDC AS-IS copy of 10 November 2026 plus the intended differences (WI-2 and part 2 of
 * "Figma e produzione: difformità e migliorie"). The new portal uses Bootstrap Italia, so the selectors rely on
 * roles, ARIA attributes and visible texts, not on CSS classes. They were checked on the AS-IS copy; the parts
 * that need the portal server (chips, empty and error states) are still to be checked on collaudo.</p>
 */
@Url("${ndc.web.base-url}/catalogo/")
public interface CatalogPage extends Page {

    String EXPECTED_TITLE = "Catalogo delle risorse semantiche";

    String TYPE_FILTER_LABEL = "Filtra per strumento semantico";
    String RIGHTS_HOLDER_FILTER_LABEL = "Filtra per titolare";
    String CATEGORY_FILTER_LABEL = "Filtra per categoria";

    // ---- Intro ----

    @XPath(".//nav[@aria-label='breadcrumb']//li")
    List<Label> breadcrumbItems();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//h1/following::*[normalize-space()][not(*)][1]")
    Label pageDescription();

    @XPath(".//*[normalize-space()='Totale risorse semantiche']/ancestor::*[contains(normalize-space(),'rispetto all')][1]")
    StatCard totalStatCard();

    // ---- Search and filters ----

    @XPath(".//*[self::h2 or self::h3][normalize-space()='Cerca nel catalogo']")
    Label searchSectionTitle();

    /** Desktop keyword field (the mobile "Affina la ricerca" dialog has its own copy). */
    @XPath(".//input[@placeholder='Inserisci una o più parole chiave']"
            + "[not(ancestor::*[@role='dialog' or @aria-modal='true' or contains(concat(' ',@class,' '),' modal ')])]")
    TextField keywordInput();

    @XPath(".//*[normalize-space()='" + TYPE_FILTER_LABEL + "']/ancestor::*[.//*[@aria-expanded]][1]")
    CheckboxDropdownFilter typeFilter();

    @XPath(".//*[normalize-space()='" + RIGHTS_HOLDER_FILTER_LABEL + "']/ancestor::*[.//*[@aria-expanded]][1]")
    CheckboxDropdownFilter rightsHolderFilter();

    @XPath(".//*[normalize-space()='" + CATEGORY_FILTER_LABEL + "']/ancestor::*[.//*[@aria-expanded]][1]")
    CheckboxDropdownFilter categoryFilter();

    @XPath(".//button[normalize-space()='Applica']")
    Button applyButton();

    // ---- Applied filters ----

    /** Heading for screen readers only (Confluence part 1, section 6). */
    @XPath(".//*[self::h2 or self::h3 or self::h4][normalize-space()='Filtri applicati']")
    Label appliedFiltersHeading();

    @XPath(".//*[normalize-space()='Nessuna selezione effettuata.'][not(*[normalize-space()='Nessuna selezione effettuata.'])]")
    Label noFiltersMessage();

    /**
     * Chips in a list, "Rimuovi tutti i filtri" right after it (Confluence row 52). To check on collaudo.
     * The list must come before the results count, otherwise with no filters the sort menu list would match.
     */
    @XPath(".//*[normalize-space()='Filtri applicati']/following::ul[1][following::*[@role='status'][contains(normalize-space(),'Risultati')]]/li")
    List<ActiveFilterChip> appliedFilterChips();

    @XPath(".//*[self::button or self::a][normalize-space()='Rimuovi tutti i filtri']")
    Button removeAllFiltersButton();

    // ---- Results toolbar ----

    @XPath(".//*[@role='status'][contains(normalize-space(),'Risultati')]")
    Label resultsCount();

    @XPath(".//button[@aria-label='Visualizza risultati su 3 colonne']")
    ToggleButton threeColumnsButton();

    @XPath(".//button[@aria-label='Visualizza risultati su 2 colonne']")
    ToggleButton twoColumnsButton();

    @XPath(".//*[@aria-label='Ordina risultati per']")
    DropdownTrigger sortMenuButton();

    /** Rilevanza, Ultima modifica, Data creazione, Nome (A-z), Nome (Z-a). */
    @XPath(".//*[@aria-label='Ordina risultati per']/following::ul[1]//a")
    List<Link> sortOptions();

    // ---- Results ----

    List<SemanticAssetCard> resultCards();

    @XPath(".//*[self::button or self::a][normalize-space()='Mostra più risultati']")
    Link showMoreButton();

    /** Tooltip opened by a card's "+N" button, with the other categories (WI-2). Bootstrap renders it at body level. */
    @XPath(".//*[@role='tooltip'][normalize-space()]")
    Label categoriesTooltip();

    @XPath(".//*[normalize-space()='Nessun risultato trovato'][not(*[normalize-space()='Nessun risultato trovato'])]")
    Label noResultsTitle();

    /** "Nessun risultato trovato per il termine …". */
    @XPath(".//*[starts-with(normalize-space(),'Nessun risultato trovato per il termine')][not(*[starts-with(normalize-space(),'Nessun risultato trovato per il termine')])]")
    Label noResultsMessage();

    // ---- Statistics by type ----

    @XPath(".//*[self::h2 or self::h3][normalize-space()='Gli asset semantici di Schema']")
    Label assetStatsTitle();

    @XPath(".//*[normalize-space()='Vocabolari controllati']/ancestor::*[contains(normalize-space(),'rispetto all')][1]")
    StatCard controlledVocabulariesStatCard();

    @XPath(".//*[normalize-space()='Ontologie']/ancestor::*[contains(normalize-space(),'rispetto all')][1]")
    StatCard ontologiesStatCard();

    @XPath(".//*[normalize-space()='Schemi dati']/ancestor::*[contains(normalize-space(),'rispetto all')][1]")
    StatCard dataSchemasStatCard();

    // ---- Helpers ----

    /** Number in "424 Risultati". */
    default int resultsCountValue() {
        return Integer.parseInt(resultsCount().read().replaceAll("\\D", ""));
    }

    default void search(String keyword) {
        keywordInput().cleanAndWrite(keyword);
        applyButton().click();
    }

    default void sortBy(String optionName) {
        sortMenuButton().open();
        sortOptions().stream()
                .filter(option -> optionName.equals(option.read()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Ordinamento '" + optionName + "' non presente nel menu"))
                .click();
    }

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().read(),
                EXPECTED_TITLE::equals,
                "NDC catalogue page is not loaded yet"
        );
    }
}
