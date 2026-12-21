package it.pagopa.ndc.suite.contract;

import it.frontend.e2e.framework.web.WebPresentationGateway;
import it.frontend.e2e.framework.web.model.location.Url;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.ndc.TestBootApp;
import it.pagopa.ndc.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.ndc.common.infrastructure.config.JunitContextConfig;
import it.pagopa.ndc.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.ndc.web.catalog.infrastructure.page.CatalogPage;
import it.pagopa.ndc.web.catalog.infrastructure.page.component.SemanticAssetCard;
import it.pagopa.ndc.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.text.Collator;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy.PRESENT;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contract tests of the catalogue page /catalogo/ (QA-20125), as described by WI-2 of the WP_NDCCatalog implementation
 * plan: full-text search, filters by type, Contributore NDC and category, active-filter summary, sort, 2 or 3 columns,
 * «Mostra più risultati» and statistics.
 *
 * <p>Data come from the API mock with the real catalogue, so the scenarios read the values they need from the page,
 * except "persona", a keyword used by the AS-IS links. Without {@code ndc.web.base-url} the scenarios are skipped.</p>
 *
 * <p>To check by hand, because the framework cannot read the focused element, resize the window during a scenario or
 * make the gateway fail: focus after removing a chip, after «Riprova» and on the "+N" tooltip; 2 columns between 768
 * and 991 px; the page without JavaScript; the API error state with «Riprova» and the 503 answer.</p>
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                WebJUnitSuitConfig.class
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebCatalogPageContractTest {

    private static final String KEYWORD = "persona";
    private static final String NO_RESULT_KEYWORD = "zzqxjwvnessunrisultato";
    private static final int PAGE_SIZE = 12;
    private static final List<String> SORT_OPTIONS =
            List.of("Rilevanza", "Ultima modifica", "Data creazione", "Nome (A-z)", "Nome (Z-a)");
    private static final Duration PAGE_UPDATE_TIMEOUT = Duration.ofSeconds(15);
    private static final Duration POLL_INTERVAL = Duration.ofMillis(300);

    private final WebBrowserContractValidator webContractValidator;

    /**
     * Verifies the top of the page and the statistics: breadcrumb, title, description, total of semantic resources and
     * the numbers by type, whose sum is the total.
     */
    @Tag("work-item:QA-20125")
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        return webContractValidator
                .asVisitor()
                .on(CatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Intestazione: briciole di pane, titolo, descrizione e sezione di ricerca",
                                page -> {
                                },
                                page -> {
                                    var header = page.semanticResourceHeader();
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(header.breadcrumbItems()).extracting(item -> item.read().trim())
                                            .containsExactly("Home", CatalogPage.EXPECTED_TITLE);
                                    softly.assertThat(header.pageTitle().read()).isEqualTo(CatalogPage.EXPECTED_TITLE);
                                    softly.assertThat(header.pageDescription().read()).isNotBlank();
                                    softly.assertThat(page.searchResultsSection().title().read()).isEqualTo("Cerca nel catalogo");
                                    softly.assertAll();
                                }
                        ),
                        new WebScenario<>(
                                "Le statistiche danno il totale, i numeri per tipo e l'incremento sull'anno precedente",
                                page -> {
                                },
                                page -> {
                                    var total = page.semanticResourceHeader().totalStatCard();
                                    var statistics = page.assetStatistics();
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(statistics.title().read()).isEqualTo("Gli asset semantici di Schema");
                                    softly.assertThat(statistics.sumByType()).as("vocabolari + ontologie + schemi")
                                            .isEqualTo(total.numericValue());
                                    softly.assertThat(total.growth().read()).as("incremento del totale").contains("%");
                                    softly.assertThat(total.growthCaption().read()).isEqualTo("rispetto all'anno precedente");
                                    softly.assertAll();
                                }
                        )
                ));
    }

    /**
     * Verifies the search form: ticking options only changes the dropdown text, «Applica» and Enter apply keyword and
     * filters together, a new search restarts from the first results and an unknown Contributore NDC is discarded.
     */
    @Tag("work-item:QA-20125")
    @TestFactory
    Stream<DynamicTest> searchAndFiltersMustWorkAsExpected() {
        return webContractValidator
                .asVisitor()
                .on(CatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Ogni filtro ha la sua spiegazione (i) e le sue opzioni",
                                page -> {
                                },
                                page -> {
                                    var form = page.searchResultsSection();
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(form.typeFilter().infoTooltip().exists(PRESENT)).as("(i) del tipo").isTrue();
                                    softly.assertThat(form.rightsHolderFilter().infoTooltip().exists(PRESENT)).as("(i) del Contributore NDC").isTrue();
                                    softly.assertThat(form.categoryFilter().infoTooltip().exists(PRESENT)).as("(i) della categoria").isTrue();
                                    softly.assertThat(form.typeFilter().optionNames())
                                            .containsExactlyInAnyOrder("Ontologia", "Schema", "Vocabolario Controllato");
                                    softly.assertThat(form.rightsHolderFilter().optionNames()).isNotEmpty();
                                    softly.assertThat(form.categoryFilter().optionNames()).isNotEmpty();
                                    softly.assertAll();
                                }
                        ),
                        new WebScenario<>(
                                "Spuntare una casella cambia solo il testo della tendina",
                                (page, gateway) -> {
                                    page.searchResultsSection().typeFilter().toggleOptions("Ontologia", "Vocabolario Controllato");
                                    page.searchResultsSection().categoryFilter().toggleOptions(page.searchResultsSection().categoryFilter().optionNames().get(0));
                                },
                                (page, gateway) -> {
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(page.searchResultsSection().typeFilter().getToggleText()).isEqualTo("2 Strumenti selezionati");
                                    softly.assertThat(page.searchResultsSection().categoryFilter().getToggleText()).isEqualTo("1 Categoria selezionata");
                                    softly.assertThat(decodedUrl(gateway)).as("indirizzo prima di «Applica»")
                                            .doesNotContain("type[]", "theme[]");
                                    softly.assertThat(page.searchResultsSection().appliedFilterChips()).as("chip prima di «Applica»").isEmpty();
                                    softly.assertAll();
                                }
                        ),
                        new WebScenario<>(
                                "«Applica» applica insieme parola chiave e filtri",
                                (page, gateway) -> {
                                    page.searchResultsSection().typeFilter().toggleOptions("Ontologia");
                                    page.searchResultsSection().search(KEYWORD);
                                },
                                (page, gateway) -> {
                                    String url = waitForUrl(gateway, u -> u.contains("q=" + KEYWORD), "ricerca con parola chiave");
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(url).contains("type[]=ONTOLOGY");
                                    softly.assertThat(page.searchResultsSection().appliedFilterTexts()).as("un chip per valore")
                                            .hasSize(2)
                                            .anySatisfy(chip -> assertThat(chip).contains(KEYWORD))
                                            .anySatisfy(chip -> assertThat(chip).contains("Ontologia"));
                                    softly.assertThat(page.searchResultsSection().cards()).allSatisfy(card ->
                                            assertThat(card.typeBadge().read()).isEqualTo("Ontologia"));
                                    softly.assertAll();
                                }
                        ),
                        new WebScenario<>(
                                "Invio nel campo della parola chiave avvia la ricerca",
                                (page, gateway) -> page.searchResultsSection().keywordInput().cleanAndWrite(KEYWORD + "\n"),
                                (page, gateway) -> {
                                    waitForUrl(gateway, u -> u.contains("q=" + KEYWORD), "ricerca con Invio");
                                    assertThat(page.searchResultsSection().appliedFilterTexts()).singleElement().asString().contains(KEYWORD);
                                }
                        ),
                        new WebScenario<>(
                                "Una nuova ricerca riparte dai primi risultati",
                                (page, gateway) -> {
                                    openWithQuery(page, gateway, "offset=" + PAGE_SIZE);
                                    assertThat(page.searchResultsSection().cards()).as("risultati con offset=12").hasSize(2 * PAGE_SIZE);
                                    page.searchResultsSection().typeFilter().toggleOptions("Schema");
                                    page.searchResultsSection().applyButton().click();
                                },
                                (page, gateway) -> {
                                    String url = waitForUrl(gateway, u -> u.contains("type[]=SCHEMA"), "filtro per tipo applicato");
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(url).doesNotContain("offset=" + PAGE_SIZE);
                                    softly.assertThat(page.searchResultsSection().cards()).hasSizeLessThanOrEqualTo(PAGE_SIZE);
                                    softly.assertAll();
                                }
                        ),
                        new WebScenario<>(
                                "Un Contributore NDC che non è nell'elenco si scarta",
                                (page, gateway) -> openWithQuery(page, gateway, "rightsHolder[]=contributore-inesistente"),
                                (page, gateway) -> {
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(page.searchResultsSection().appliedFilterChips()).isEmpty();
                                    softly.assertThat(page.searchResultsSection().rightsHolderFilter().getToggleText()).isEqualTo("Scegli un'opzione");
                                    softly.assertThat(page.searchResultsSection().cards()).isNotEmpty();
                                    softly.assertAll();
                                }
                        )
                ));
    }

    /**
     * Verifies the active-filter summary: without filters it says so; removing a chip, or all of them, searches again
     * without «Applica» and keeps sort and view.
     */
    @Tag("work-item:QA-20125")
    @TestFactory
    Stream<DynamicTest> activeFiltersMustWorkAsExpected() {
        return webContractValidator
                .asVisitor()
                .on(CatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Senza filtri il riepilogo dice che non c'è selezione",
                                page -> {
                                },
                                page -> {
                                    var summary = page.searchResultsSection();
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(summary.appliedFiltersHeading().exists(PRESENT)).isTrue();
                                    softly.assertThat(summary.noFiltersMessage().read()).isEqualTo("Nessuna selezione effettuata.");
                                    softly.assertThat(summary.appliedFilterChips()).isEmpty();
                                    softly.assertAll();
                                }
                        ),
                        new WebScenario<>(
                                "Togliere un chip rifà la ricerca senza «Applica» e tiene ordinamento e vista",
                                (page, gateway) -> {
                                    openWithQuery(page, gateway, "q=" + KEYWORD + "&type[]=ONTOLOGY&sortBy=TITLE&direction=ASC&columns=2");
                                    assertThat(page.searchResultsSection().appliedFilterChips()).hasSize(2);
                                    page.searchResultsSection().appliedFilterChips().stream()
                                            .filter(chip -> chip.read().contains("Ontologia"))
                                            .findFirst()
                                            .orElseThrow(() -> new AssertionError("Nessun chip «Ontologia». Chip presenti: "
                                                    + page.searchResultsSection().appliedFilterTexts()))
                                            .removeButton().click();
                                },
                                (page, gateway) -> {
                                    String url = waitForUrl(gateway, u -> !u.contains("type[]=ONTOLOGY"), "chip tolto");
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(page.searchResultsSection().appliedFilterTexts()).singleElement().asString().contains(KEYWORD);
                                    softly.assertThat(url).contains("q=" + KEYWORD, "sortBy=TITLE", "direction=ASC", "columns=2");
                                    softly.assertThat(page.searchResultsSection().twoColumnsSwitch().isChecked()).as("vista a 2 colonne").isTrue();
                                    softly.assertAll();
                                }
                        ),
                        new WebScenario<>(
                                "«Rimuovi tutti i filtri» toglie tutti i chip e tiene ordinamento e vista",
                                (page, gateway) -> {
                                    openWithQuery(page, gateway, "q=" + KEYWORD + "&type[]=ONTOLOGY&type[]=SCHEMA&sortBy=TITLE&direction=DESC&columns=2");
                                    assertThat(page.searchResultsSection().appliedFilterChips()).hasSize(3);
                                    page.searchResultsSection().removeAllFiltersButton().click();
                                },
                                (page, gateway) -> {
                                    String url = waitForUrl(gateway, u -> !u.contains("q=" + KEYWORD), "tutti i filtri tolti");
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(page.searchResultsSection().appliedFilterChips()).isEmpty();
                                    softly.assertThat(page.searchResultsSection().noFiltersMessage().read()).isEqualTo("Nessuna selezione effettuata.");
                                    softly.assertThat(url).doesNotContain("type[]").contains("sortBy=TITLE", "direction=DESC", "columns=2");
                                    softly.assertThat(page.searchResultsSection().typeFilter().getToggleText()).isEqualTo("Scegli un'opzione");
                                    softly.assertAll();
                                }
                        )
                ));
    }

    /**
     * Verifies sort and view: the five sort options, sort by title in both directions, and the 3 / 2 columns view
     * kept after a reload.
     */
    @Tag("work-item:QA-20125")
    @TestFactory
    Stream<DynamicTest> sortAndViewMustWorkAsExpected() {
        return webContractValidator
                .asVisitor()
                .on(CatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Il menu propone i cinque ordinamenti",
                                page -> {
                                },
                                page -> assertThat(page.searchResultsSection().sortDropdown().optionNames())
                                        .containsExactlyElementsOf(SORT_OPTIONS)
                        ),
                        new WebScenario<>(
                                "«Nome (A-z)» ordina per titolo",
                                (page, gateway) -> page.searchResultsSection().sortDropdown().select("Nome (A-z)"),
                                (page, gateway) -> {
                                    String url = waitForUrl(gateway, u -> u.contains("sortBy=TITLE"), "ordinamento per nome");
                                    assertThat(url).contains("direction=ASC");
                                    assertThat(page.searchResultsSection().cardTitles()).isSortedAccordingTo(italianCollator());
                                }
                        ),
                        new WebScenario<>(
                                "«Nome (Z-a)» ordina per titolo al contrario",
                                (page, gateway) -> page.searchResultsSection().sortDropdown().select("Nome (Z-a)"),
                                (page, gateway) -> {
                                    waitForUrl(gateway, u -> u.contains("sortBy=TITLE") && u.contains("direction=DESC"),
                                            "ordinamento per nome al contrario");
                                    assertThat(page.searchResultsSection().cardTitles()).isSortedAccordingTo(italianCollator().reversed());
                                }
                        ),
                        new WebScenario<>(
                                "La vista parte a 3 colonne e passa a 2, anche dopo una ricarica",
                                (page, gateway) -> {
                                    assertThat(page.searchResultsSection().threeColumnsSwitch().isChecked()).as("3 colonne all'apertura").isTrue();
                                    page.searchResultsSection().twoColumnsSwitch().click();
                                    waitForUrl(gateway, u -> u.contains("columns=2"), "vista a 2 colonne nell'indirizzo");
                                    gateway.refresh();
                                    page.assertLoaded();
                                },
                                (page, gateway) -> {
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(page.searchResultsSection().twoColumnsSwitch().isChecked()).isTrue();
                                    softly.assertThat(page.searchResultsSection().threeColumnsSwitch().isChecked()).isFalse();
                                    softly.assertAll();
                                }
                        )
                ));
    }

    /**
     * Verifies the results: 12 results at a time with a ?offset=N link, the same results after a reload, the 600
     * results limit, the empty state and the links of the AS-IS portal.
     */
    @Tag("work-item:QA-20125")
    @TestFactory
    Stream<DynamicTest> resultsMustWorkAsExpected() {
        return webContractValidator
                .asVisitor()
                .on(CatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Si caricano 12 risultati alla volta con un link ?offset=N",
                                (page, gateway) -> {
                                    assertThat(page.searchResultsSection().cards()).hasSize(PAGE_SIZE);
                                    assertThat(page.searchResultsSection().showMoreLink().getHref()).as("link di «Mostra più risultati»")
                                            .contains("offset=" + PAGE_SIZE);
                                    page.searchResultsSection().showMoreLink().click();
                                },
                                (page, gateway) -> {
                                    waitFor(() -> page.searchResultsSection().cards().size(), size -> size == 2 * PAGE_SIZE,
                                            "24 risultati dopo «Mostra più risultati»");
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(decodedUrl(gateway)).contains("offset=" + PAGE_SIZE);
                                    softly.assertThat(page.searchResultsSection().showMoreLink().getHref()).contains("offset=" + 2 * PAGE_SIZE);
                                    softly.assertAll();
                                }
                        ),
                        new WebScenario<>(
                                "Ricaricando dopo «Mostra più risultati» si rivedono gli stessi risultati",
                                (page, gateway) -> openWithQuery(page, gateway, "offset=" + PAGE_SIZE),
                                (page, gateway) -> {
                                    List<String> loaded = page.searchResultsSection().cardTitles();
                                    assertThat(loaded).hasSize(2 * PAGE_SIZE);
                                    gateway.refresh();
                                    page.assertLoaded();
                                    assertThat(page.searchResultsSection().cardTitles()).containsExactlyElementsOf(loaded);
                                }
                        ),
                        new WebScenario<>(
                                "Un offset oltre i 600 risultati mostra la prima pagina",
                                (page, gateway) -> openWithQuery(page, gateway, "offset=600"),
                                (page, gateway) -> assertThat(page.searchResultsSection().cards()).hasSize(PAGE_SIZE)
                        ),
                        new WebScenario<>(
                                "Nessun risultato",
                                (page, gateway) -> openWithQuery(page, gateway, "q=" + NO_RESULT_KEYWORD),
                                (page, gateway) -> {
                                    var results = page.searchResultsSection();
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(results.noResultsTitle().read()).isEqualTo("Nessun risultato trovato");
                                    softly.assertThat(results.noResultsMessage().read()).contains(NO_RESULT_KEYWORD);
                                    softly.assertThat(results.cards()).isEmpty();
                                    softly.assertThat(results.showMoreLink().exists(PRESENT)).as("«Mostra più risultati»").isFalse();
                                    softly.assertAll();
                                }
                        ),
                        new WebScenario<>(
                                "I link del Portale NDC As-Is restano validi",
                                (page, gateway) -> openWithQuery(page, gateway, "q=" + KEYWORD
                                        + "&type[]=ONTOLOGY&type[]=CONTROLLED_VOCABULARY&theme[]=ENVI"
                                        + "&columns=2&offset=0&limit=12&sortBy=MODIFIED_ON&direction=DESC"),
                                (page, gateway) -> {
                                    SoftAssertions softly = new SoftAssertions();
                                    softly.assertThat(page.searchResultsSection().keywordInput().read()).isEqualTo(KEYWORD);
                                    softly.assertThat(page.searchResultsSection().typeFilter().getToggleText()).isEqualTo("2 Strumenti selezionati");
                                    softly.assertThat(page.searchResultsSection().categoryFilter().getToggleText()).isEqualTo("1 Categoria selezionata");
                                    softly.assertThat(page.searchResultsSection().appliedFilterChips()).hasSize(4);
                                    softly.assertThat(page.searchResultsSection().twoColumnsSwitch().isChecked()).isTrue();
                                    softly.assertAll();
                                }
                        )
                ));
    }

    /**
     * Verifies the result cards: content, «Data di pubblicazione» with a four-digit year and the "+N" button that opens
     * the other categories in a tooltip.
     */
    @Tag("work-item:QA-20125")
    @TestFactory
    Stream<DynamicTest> resultCardsMustBeCorrectlyLoaded() {
        return webContractValidator
                .asVisitor()
                .on(CatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Ogni card mostra tipo, titolo, descrizione, Contributore NDC, categoria e «Esplora»",
                                page -> {
                                },
                                page -> {
                                    SoftAssertions softly = new SoftAssertions();
                                    for (SemanticAssetCard card : page.searchResultsSection().cards()) {
                                        String title = card.title().read();
                                        softly.assertThat(title).as("titolo").isNotBlank();
                                        // The badge reads "Vocabolario controllato", the filter option "Vocabolario Controllato".
                                        softly.assertThat(card.typeBadge().read().toLowerCase(Locale.ITALIAN)).as("tipo di '%s'", title)
                                                .isIn("ontologia", "schema", "vocabolario controllato");
                                        softly.assertThat(card.description().read()).as("descrizione di '%s'", title).isNotBlank();
                                        softly.assertThat(card.rightsHolder().read()).as("Contributore NDC di '%s'", title).isNotBlank();
                                        softly.assertThat(card.firstCategory().read()).as("categoria di '%s'", title).isNotBlank();
                                        softly.assertThat(card.exploreLink().getHref()).as("link «Esplora» di '%s'", title)
                                                .contains("/semantic-assets/details/");
                                    }
                                    softly.assertAll();
                                }
                        ),
                        new WebScenario<>(
                                "La data si chiama «Data di pubblicazione» ed è nel formato italiano con l'anno a quattro cifre",
                                page -> {
                                },
                                page -> {
                                    SoftAssertions softly = new SoftAssertions();
                                    for (SemanticAssetCard card : page.searchResultsSection().cards()) {
                                        String title = card.title().read();
                                        softly.assertThat(card.dateLabel().read()).as("nome della data di '%s'", title).isEqualTo("Data di pubblicazione");
                                        softly.assertThat(card.date().read()).as("data di '%s'", title).matches("\\d{2}/\\d{2}/\\d{4}");
                                    }
                                    softly.assertAll();
                                }
                        ),
                        new WebScenario<>(
                                "«+N» è un pulsante che apre le altre categorie in un tooltip",
                                page -> page.searchResultsSection().cards().stream()
                                        .filter(card -> card.moreCategoriesButton().exists(PRESENT))
                                        .findFirst()
                                        .orElseThrow(() -> new AssertionError(
                                                "Nessuna card con più categorie nei primi risultati: serve un altro dato di prova"))
                                        .moreCategoriesButton().click(),
                                page -> {
                                    String tooltip = waitFor(() -> page.categoriesTooltip().read(), text -> text != null && !text.isBlank(),
                                            "Il tooltip delle categorie non si apre");
                                    assertThat(tooltip).isNotBlank();
                                }
                        )
                ));
    }

    // ---------------------------------------------------------------- helpers

    /** Opens the catalogue with a query string, e.g. {@code "q=persona&columns=2"}: the page state lives in the address (WI-2). */
    private static void openWithQuery(CatalogPage page, WebPresentationGateway gateway, String query) {
        String catalogueUrl = gateway.getLocation().getUrl().replaceAll("[?#].*$", "");
        gateway.navigateTo(Url.of(catalogueUrl + "?" + query));
        page.assertLoaded();
    }

    /** Current address with the brackets decoded ({@code type%5B%5D} becomes {@code type[]}). */
    private static String decodedUrl(WebPresentationGateway gateway) {
        return URLDecoder.decode(gateway.getLocation().getUrl(), StandardCharsets.UTF_8);
    }

    /** Waits for the address to satisfy the condition: searches and filters update it, with or without a reload. */
    private static String waitForUrl(WebPresentationGateway gateway, Predicate<String> condition, String description) {
        return waitFor(() -> decodedUrl(gateway), condition, "L'indirizzo non è cambiato come atteso: " + description);
    }

    private static <T> T waitFor(java.util.function.Supplier<T> value, Predicate<T> condition, String description) {
        return PollingUtils.pollUntil(value, condition, PAGE_UPDATE_TIMEOUT, POLL_INTERVAL, description);
    }

    private static Collator italianCollator() {
        Collator collator = Collator.getInstance(Locale.ITALIAN);
        collator.setStrength(Collator.PRIMARY);
        return collator;
    }
}
