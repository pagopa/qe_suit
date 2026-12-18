package it.pagopa.ndc.web.catalog;

import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.ndc.web.catalog.component.ActiveFilterChip;
import it.pagopa.ndc.web.catalog.component.SemanticAssetCard;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.text.Collator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy.PRESENT;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contract tests of QA-20125: the catalogue page /catalogo/ as described by WI-2 of the WP_NDCCatalog implementation plan
 * (full-text search, filters by type, Contributore NDC and category, active-filter summary, sort, 2 or 3 columns,
 * «Mostra più risultati», statistics).
 *
 * <p>They target collaudo: run with {@code -Dndc.web.base-url=<collaudo>}. Data come from the API mock with the real
 * catalogue, so the tests read the values they need from the page instead of fixing them, except "persona", a keyword
 * used by the AS-IS links.</p>
 *
 * <p>Not covered here, to check by hand: keyboard focus after removing a chip, after "Riprova" and on the "+N"
 * tooltip (the framework cannot read the focused element); 2 columns between 768 and 991 px (it cannot resize the
 * window during a test); the page without JavaScript; the API error state, the 503 answer and the server log,
 * which need the gateway to fail.</p>
 */
@DisplayName("QA-20125 - [WI-2] Pagina del catalogo")
class CatalogPageContractTest extends CatalogWebTestSupport {

    private static final String KEYWORD = "persona";
    private static final String NO_RESULT_KEYWORD = "zzqxjwvnessunrisultato";
    private static final int PAGE_SIZE = 12;
    private static final List<String> SORT_OPTIONS =
            List.of("Rilevanza", "Ultima modifica", "Data creazione", "Nome (A-z)", "Nome (Z-a)");

    // ---------------------------------------------------------------- search and filters

    @Nested
    @DisplayName("Ricerca e filtri")
    class SearchAndFilters {

        @Test
        @DisplayName("Spuntare una casella cambia solo il testo della tendina")
        void tickingOptionsOnlyChangesTheDropdownText() {
            openCatalogue();
            String urlBefore = currentUrl();
            int resultsBefore = catalogPage.resultsCountValue();

            catalogPage.typeFilter().toggleOptions("Ontologia", "Vocabolario Controllato");
            catalogPage.categoryFilter().toggleOptions(catalogPage.categoryFilter().optionNames().get(0));

            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(catalogPage.typeFilter().selectionSummary()).isEqualTo("2 Strumenti selezionati");
            softly.assertThat(catalogPage.categoryFilter().selectionSummary()).isEqualTo("1 Categoria selezionata");
            softly.assertThat(currentUrl()).as("indirizzo prima di «Applica»").isEqualTo(urlBefore);
            softly.assertThat(catalogPage.resultsCountValue()).as("risultati prima di «Applica»").isEqualTo(resultsBefore);
            softly.assertThat(catalogPage.appliedFilterChips()).as("chip prima di «Applica»").isEmpty();
            softly.assertAll();
        }

        @Test
        @DisplayName("«Applica» applica insieme parola chiave e filtri")
        void applyUsesKeywordAndFiltersTogether() {
            openCatalogue();
            int allResults = catalogPage.resultsCountValue();

            catalogPage.typeFilter().toggleOptions("Ontologia");
            catalogPage.keywordInput().cleanAndWrite(KEYWORD);
            catalogPage.applyButton().click();

            String url = decoded(waitForUrl(u -> u.contains("q=" + KEYWORD), "ricerca con parola chiave"));
            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(url).contains("type[]=ONTOLOGY");
            softly.assertThat(chipTexts()).as("un chip per valore")
                    .hasSize(2)
                    .anySatisfy(chip -> assertThat(chip).contains(KEYWORD))
                    .anySatisfy(chip -> assertThat(chip).contains("Ontologia"));
            softly.assertThat(catalogPage.resultsCountValue()).isLessThan(allResults);
            softly.assertThat(catalogPage.resultCards()).allSatisfy(card ->
                    assertThat(card.typeBadge().read()).isEqualTo("Ontologia"));
            softly.assertAll();
        }

        @Test
        @DisplayName("Invio nel campo della parola chiave avvia la ricerca")
        void enterInKeywordFieldSearches() {
            openCatalogue();

            catalogPage.keywordInput().cleanAndWrite(KEYWORD + "\n");

            waitForUrl(u -> u.contains("q=" + KEYWORD), "ricerca con Invio");
            assertThat(chipTexts()).singleElement().asString().contains(KEYWORD);
        }

        @Test
        @DisplayName("Una nuova ricerca riparte dai primi risultati")
        void newSearchRestartsFromFirstResults() {
            openCatalogue("offset=" + PAGE_SIZE);
            assertThat(catalogPage.resultCards()).as("risultati con offset=12").hasSize(2 * PAGE_SIZE);

            catalogPage.typeFilter().toggleOptions("Schema");
            catalogPage.applyButton().click();

            String url = waitForUrl(u -> decoded(u).contains("type[]=SCHEMA"), "filtro per tipo applicato");
            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(url).doesNotContain("offset=" + PAGE_SIZE);
            softly.assertThat(catalogPage.resultCards()).hasSizeLessThanOrEqualTo(PAGE_SIZE);
            softly.assertAll();
        }

        @Test
        @DisplayName("Ogni filtro ha la sua spiegazione (i)")
        void everyFilterHasHelp() {
            openCatalogue();

            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(catalogPage.typeFilter().infoTooltip().exists(PRESENT)).as("tipo").isTrue();
            softly.assertThat(catalogPage.rightsHolderFilter().infoTooltip().exists(PRESENT)).as("Contributore NDC").isTrue();
            softly.assertThat(catalogPage.categoryFilter().infoTooltip().exists(PRESENT)).as("categoria").isTrue();
            softly.assertThat(catalogPage.typeFilter().optionNames())
                    .containsExactlyInAnyOrder("Ontologia", "Schema", "Vocabolario Controllato");
            softly.assertThat(catalogPage.rightsHolderFilter().optionNames()).isNotEmpty();
            softly.assertThat(catalogPage.categoryFilter().optionNames()).isNotEmpty();
            softly.assertAll();
        }

        @Test
        @DisplayName("Un Contributore NDC che non è nell'elenco si scarta")
        void unknownRightsHolderInAddressIsDiscarded() {
            openCatalogue("rightsHolder[]=contributore-inesistente");

            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(catalogPage.appliedFilterChips()).isEmpty();
            softly.assertThat(catalogPage.rightsHolderFilter().selectionSummary()).isEqualTo("Scegli un'opzione");
            softly.assertThat(catalogPage.resultCards()).isNotEmpty();
            softly.assertAll();
        }
    }

    // ---------------------------------------------------------------- active-filter summary

    @Nested
    @DisplayName("Riepilogo dei filtri attivi")
    class ActiveFilters {

        @Test
        @DisplayName("Senza filtri il riepilogo dice che non c'è selezione")
        void noFilters() {
            openCatalogue();

            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(catalogPage.appliedFiltersHeading().exists(PRESENT)).isTrue();
            softly.assertThat(catalogPage.noFiltersMessage().read()).isEqualTo("Nessuna selezione effettuata.");
            softly.assertThat(catalogPage.appliedFilterChips()).isEmpty();
            softly.assertAll();
        }

        @Test
        @DisplayName("Togliere un chip rifà la ricerca senza «Applica» e tiene ordinamento e vista")
        void removingAChipSearchesAgainAndKeepsSortAndView() {
            openCatalogue("q=" + KEYWORD + "&type[]=ONTOLOGY&sortBy=TITLE&direction=ASC&columns=2");
            assertThat(catalogPage.appliedFilterChips()).hasSize(2);
            int resultsBefore = catalogPage.resultsCountValue();

            catalogPage.appliedFilterChips().stream()
                    .filter(chip -> chip.read().contains("Ontologia"))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Nessun chip «Ontologia». Chip presenti: " + chipTexts()))
                    .removeButton().click();

            String url = decoded(waitForUrl(u -> !decoded(u).contains("type[]=ONTOLOGY"), "chip tolto"));
            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(chipTexts()).singleElement().asString().contains(KEYWORD);
            softly.assertThat(url).contains("q=" + KEYWORD, "sortBy=TITLE", "direction=ASC", "columns=2");
            softly.assertThat(catalogPage.twoColumnsButton().isPressed()).as("vista a 2 colonne").isTrue();
            softly.assertThat(catalogPage.resultsCountValue()).isGreaterThanOrEqualTo(resultsBefore);
            softly.assertAll();
        }

        @Test
        @DisplayName("«Rimuovi tutti i filtri» toglie tutti i chip e tiene ordinamento e vista")
        void removeAllFilters() {
            openCatalogue("q=" + KEYWORD + "&type[]=ONTOLOGY&type[]=SCHEMA&sortBy=TITLE&direction=DESC&columns=2");
            assertThat(catalogPage.appliedFilterChips()).hasSize(3);

            catalogPage.removeAllFiltersButton().click();

            String url = decoded(waitForUrl(u -> !decoded(u).contains("q=" + KEYWORD), "tutti i filtri tolti"));
            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(catalogPage.appliedFilterChips()).isEmpty();
            softly.assertThat(catalogPage.noFiltersMessage().read()).isEqualTo("Nessuna selezione effettuata.");
            softly.assertThat(url).doesNotContain("type[]").contains("sortBy=TITLE", "direction=DESC", "columns=2");
            softly.assertThat(catalogPage.typeFilter().selectionSummary()).isEqualTo("Scegli un'opzione");
            softly.assertAll();
        }
    }

    // ---------------------------------------------------------------- sort and view

    @Nested
    @DisplayName("Ordinamento e vista")
    class SortAndView {

        @Test
        @DisplayName("Il menu propone i cinque ordinamenti")
        void sortOptions() {
            openCatalogue();

            catalogPage.sortMenuButton().open();

            assertThat(catalogPage.sortOptions()).extracting(option -> option.read().trim())
                    .containsExactlyElementsOf(SORT_OPTIONS);
        }

        @Test
        @DisplayName("«Nome (A-z)» ordina per titolo")
        void sortByTitleAscending() {
            openCatalogue();

            catalogPage.sortBy("Nome (A-z)");

            String url = decoded(waitForUrl(u -> decoded(u).contains("sortBy=TITLE"), "ordinamento per nome"));
            assertThat(url).contains("direction=ASC");
            assertThat(cardTitles()).isSortedAccordingTo(italianCollator());
        }

        @Test
        @DisplayName("«Nome (Z-a)» ordina per titolo al contrario")
        void sortByTitleDescending() {
            openCatalogue();

            catalogPage.sortBy("Nome (Z-a)");

            String url = decoded(waitForUrl(u -> decoded(u).contains("direction=DESC") && decoded(u).contains("sortBy=TITLE"),
                    "ordinamento per nome al contrario"));
            assertThat(url).contains("sortBy=TITLE");
            assertThat(cardTitles()).isSortedAccordingTo(italianCollator().reversed());
        }

        @Test
        @DisplayName("La vista parte a 3 colonne e passa a 2, anche dopo una ricarica")
        void columnsView() {
            openCatalogue();
            assertThat(catalogPage.threeColumnsButton().isPressed()).as("3 colonne all'apertura").isTrue();

            catalogPage.twoColumnsButton().click();

            waitForUrl(u -> u.contains("columns=2"), "vista a 2 colonne nell'indirizzo");
            adapter.refresh();
            catalogPage.assertLoaded();
            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(catalogPage.twoColumnsButton().isPressed()).isTrue();
            softly.assertThat(catalogPage.threeColumnsButton().isPressed()).isFalse();
            softly.assertAll();
        }
    }

    // ---------------------------------------------------------------- results

    @Nested
    @DisplayName("Risultati e «Mostra più risultati»")
    class Results {

        @Test
        @DisplayName("Si caricano 12 risultati alla volta con un link ?offset=N")
        void showMoreLoadsTwelveMore() {
            openCatalogue();
            assertThat(catalogPage.resultCards()).hasSize(PAGE_SIZE);
            Link showMore = catalogPage.showMoreButton();
            assertThat(showMore.getHref()).as("link di «Mostra più risultati»").contains("offset=" + PAGE_SIZE);
            List<String> firstPage = cardTitles();

            showMore.click();

            waitFor(() -> catalogPage.resultCards().size(), size -> size == 2 * PAGE_SIZE, "24 risultati dopo «Mostra più risultati»");
            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(currentUrl()).contains("offset=" + PAGE_SIZE);
            softly.assertThat(cardTitles()).startsWith(firstPage.toArray(String[]::new));
            softly.assertThat(catalogPage.showMoreButton().getHref()).contains("offset=" + 2 * PAGE_SIZE);
            softly.assertAll();
        }

        @Test
        @DisplayName("Ricaricando dopo «Mostra più risultati» si rivedono gli stessi risultati")
        void reloadKeepsLoadedResults() {
            openCatalogue("offset=" + PAGE_SIZE);
            List<String> loaded = cardTitles();
            assertThat(loaded).hasSize(2 * PAGE_SIZE);

            adapter.refresh();
            catalogPage.assertLoaded();

            assertThat(cardTitles()).containsExactlyElementsOf(loaded);
        }

        @Test
        @DisplayName("Un offset oltre i 600 risultati mostra la prima pagina")
        void offsetBeyondLimitShowsFirstPage() {
            openCatalogue("offset=600");

            assertThat(catalogPage.resultCards()).hasSize(PAGE_SIZE);
        }

        @Test
        @DisplayName("Nessun risultato")
        void noResults() {
            openCatalogue("q=" + NO_RESULT_KEYWORD);

            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(catalogPage.noResultsTitle().read()).isEqualTo("Nessun risultato trovato");
            softly.assertThat(catalogPage.noResultsMessage().read()).contains(NO_RESULT_KEYWORD);
            softly.assertThat(catalogPage.resultCards()).isEmpty();
            softly.assertThat(catalogPage.showMoreButton().exists(PRESENT)).as("«Mostra più risultati»").isFalse();
            softly.assertAll();
        }

        @Test
        @DisplayName("I link del Portale NDC As-Is restano validi")
        void asIsLinksStillWork() {
            openCatalogue("q=" + KEYWORD + "&type[]=ONTOLOGY&type[]=CONTROLLED_VOCABULARY&theme[]=ENVI"
                    + "&columns=2&offset=0&limit=12&sortBy=MODIFIED_ON&direction=DESC");

            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(catalogPage.keywordInput().read()).isEqualTo(KEYWORD);
            softly.assertThat(catalogPage.typeFilter().selectionSummary()).isEqualTo("2 Strumenti selezionati");
            softly.assertThat(catalogPage.categoryFilter().selectionSummary()).isEqualTo("1 Categoria selezionata");
            softly.assertThat(catalogPage.appliedFilterChips()).hasSize(4);
            softly.assertThat(catalogPage.twoColumnsButton().isPressed()).isTrue();
            softly.assertAll();
        }
    }

    // ---------------------------------------------------------------- cards

    @Nested
    @DisplayName("Card dei risultati")
    class Cards {

        @Test
        @DisplayName("Ogni card mostra tipo, titolo, descrizione, Contributore NDC, categoria e «Esplora»")
        void cardContent() {
            openCatalogue();

            SoftAssertions softly = new SoftAssertions();
            for (SemanticAssetCard card : catalogPage.resultCards()) {
                String title = card.title().read();
                softly.assertThat(title).as("titolo").isNotBlank();
                softly.assertThat(card.typeBadge().read()).as("tipo di '%s'", title)
                        .isIn("Ontologia", "Schema", "Vocabolario Controllato");
                softly.assertThat(card.description().read()).as("descrizione di '%s'", title).isNotBlank();
                softly.assertThat(card.rightsHolder().read()).as("Contributore NDC di '%s'", title).isNotBlank();
                softly.assertThat(card.firstCategory().read()).as("categoria di '%s'", title).isNotBlank();
                softly.assertThat(card.exploreLink().getHref()).as("link «Esplora» di '%s'", title)
                        .contains("/semantic-assets/details/");
            }
            softly.assertAll();
        }

        @Test
        @DisplayName("La data si chiama «Data di pubblicazione» ed è nel formato italiano con l'anno a quattro cifre")
        void publicationDate() {
            openCatalogue();

            SoftAssertions softly = new SoftAssertions();
            for (SemanticAssetCard card : catalogPage.resultCards()) {
                String title = card.title().read();
                softly.assertThat(card.dateLabel().read()).as("nome della data di '%s'", title).isEqualTo("Data di pubblicazione");
                softly.assertThat(card.date().read()).as("data di '%s'", title).matches("\\d{2}/\\d{2}/\\d{4}");
            }
            softly.assertAll();
        }

        @Test
        @DisplayName("«+N» è un pulsante che apre le altre categorie in un tooltip")
        void moreCategoriesOpensTooltip() {
            openCatalogue();
            SemanticAssetCard card = cardWithMoreCategories()
                    .orElseThrow(() -> new AssertionError("Nessuna card con più categorie nei primi risultati: serve un altro dato di prova"));
            String label = card.moreCategoriesButton().read().trim();
            assertThat(label).as("testo del pulsante").matches("\\+\\d+");

            card.moreCategoriesButton().click();

            String tooltip = waitFor(() -> catalogPage.categoriesTooltip().read(), text -> text != null && !text.isBlank(),
                    "Il tooltip delle categorie non si apre con " + label);
            assertThat(tooltip).doesNotContain(card.firstCategory().read().trim());
        }
    }

    // ---------------------------------------------------------------- statistics

    @Test
    @DisplayName("Le statistiche danno il totale, i numeri per tipo e l'incremento sull'anno precedente")
    void statistics() {
        openCatalogue();

        int byType = catalogPage.controlledVocabulariesStatCard().numericValue()
                + catalogPage.ontologiesStatCard().numericValue()
                + catalogPage.dataSchemasStatCard().numericValue();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(catalogPage.assetStatsTitle().read()).isEqualTo("Gli asset semantici di Schema");
        softly.assertThat(byType).as("vocabolari + ontologie + schemi").isEqualTo(catalogPage.totalStatCard().numericValue());
        softly.assertThat(catalogPage.totalStatCard().growth().read()).as("incremento del totale").contains("%");
        softly.assertThat(catalogPage.totalStatCard().growthCaption().read()).isEqualTo("rispetto all'anno precedente");
        softly.assertAll();
    }

    // ---------------------------------------------------------------- header

    @Test
    @DisplayName("Intestazione: briciole di pane, titolo, descrizione e sezione di ricerca")
    void header() {
        openCatalogue();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(catalogPage.breadcrumbItems()).extracting(item -> item.read().trim())
                .containsExactly("Home", CatalogPage.EXPECTED_TITLE);
        softly.assertThat(catalogPage.pageTitle().read()).isEqualTo(CatalogPage.EXPECTED_TITLE);
        softly.assertThat(catalogPage.pageDescription().read()).isNotBlank();
        softly.assertThat(catalogPage.searchSectionTitle().read()).isEqualTo("Cerca nel catalogo");
        softly.assertAll();
    }

    // ---------------------------------------------------------------- helpers

    private List<String> chipTexts() {
        return catalogPage.appliedFilterChips().stream().map(ActiveFilterChip::read).toList();
    }

    private List<String> cardTitles() {
        return catalogPage.resultCards().stream().map(card -> card.title().read().trim()).toList();
    }

    private Optional<SemanticAssetCard> cardWithMoreCategories() {
        return catalogPage.resultCards().stream()
                .filter(card -> card.moreCategoriesButton().exists(PRESENT))
                .findFirst();
    }

    private static Collator italianCollator() {
        Collator collator = Collator.getInstance(Locale.ITALIAN);
        collator.setStrength(Collator.PRIMARY);
        return collator;
    }
}
