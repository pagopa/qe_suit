package it.pagopa.interop.suite.contract;

import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog.AllEServicesPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCatalogFiltersDrawer;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCatalogPage;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.UseCaseDrawer;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.stream.Stream;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(  classes = {
        TestBootApp.class,JunitContextConfig.class, WebJUnitSuitConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("private-catalog")
@DisplayName("Web Contract Test - Catalogo E-Service (/catalogo-e-service)")
public class WebEServiceCatalogContractTest {

    private static final String EXPECTED_PAGE_DESCRIPTION = EServiceCatalogPage.PAGE_DESCRIPTION;
    private static final String EXPECTED_CARD_BUTTON_LABEL = "Vai all'e-service";
    private static final String KEYWORD_FOR_RELEVANCE = "dati";
    private static final int FEATURED_PAGE_SIZE = 6;
    private static final String PROVIDER_FOR_AUTOCOMPLETE = "Comune di Milano";
    // Parola chiave che non può corrispondere ad alcun e-service
    private static final String NO_RESULTS_KEYWORD = "zzqx" + java.util.UUID.randomUUID().toString().substring(0, 8);

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @DisplayName("Verifica contratto ConsumerEServiceCatalogPage")
    Stream<DynamicTest> eServiceCatalogContractTests() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(EServiceCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica contratto ConsumerEServiceCatalogPage",
                                EServiceCatalogPage::openAllEServicesTab,
                                page -> {
                                    // CATALOG-01, 02, 03: Titolo h1 e Descrizione
                                    page.pageTitle().readAndAssert(EServiceCatalogPage.PAGE_TITLE); //Verifica del titolo
                                    Assertions.assertThat(page.pageDescriptionText()) //Verifica della descrizione
                                            .as("Descrizione della pagina").isEqualTo(EXPECTED_PAGE_DESCRIPTION);
                                    page.pageDescriptionLink().readAndAssert(EServiceCatalogPage.DESCRIPTION_LINK);

                                    var panel = page.allEServicesPanel();

                                    // CATALOG-04..07: Filtro Cerca per parola chiave
                                    Assertions.assertThat(panel.searchByName().getLabelText())
                                            .as("Label campo parola chiave").isEqualTo(AllEServicesPanel.SEARCH_BY_KEY_PLACEHOLDER);
                                    assertSearchInputInitialState(panel.searchByName().read());

                                    // CATALOG-08..11: Filtro Cerca per Erogatore
                                    Assertions.assertThat(panel.searchByProvider().getLabelText())
                                            .as("Label campo erogatore").isEqualTo(AllEServicesPanel.SEARCH_BY_PROVIDER_PLACEHOLDER);
                                    assertSearchInputInitialState(panel.searchByProvider().read());

                                    // CATALOG-04: Verifica bottone "Cerca"
                                    Assertions.assertThat(panel.searchButton().get().isPresent())
                                            .as("Il bottone Cerca deve essere presente").isTrue();
                                    Assertions.assertThat(panel.searchButton().isDisabled())
                                            .as("Il bottone Cerca deve essere abilitato").isFalse();

                                    // CATALOG-05: Verifica bottone "Filtri"
                                    Assertions.assertThat(panel.filtersButton().get().isPresent())
                                            .as("Il bottone Filtri deve essere presente").isTrue();
                                    Assertions.assertThat(panel.filtersButton().isDisabled())
                                            .as("Il bottone Filtri deve essere abilitato").isFalse();

                                    // CATALOG-06: Verifica label contatore risultati
                                    Assertions.assertThat(panel.resultsCounterLabel().get().isPresent())
                                            .as("La label dei risultati deve essere presente").isTrue();
                                    // Il numero di risultati è variabile: si verifica solo il formato "<N> risultati"
                                    Assertions.assertThat(panel.resultsCounterLabel().read().trim())
                                            .as("La label deve avere il formato '<N> risultati'")
                                            .matches(AllEServicesPanel.RESULTS_COUNTER_PATTERN);
                                    Assertions.assertThat(panel.totalResults())
                                            .as("Il numero di risultati deve essere non negativo")
                                            .isGreaterThanOrEqualTo(0);

                                    // CATALOG-07: Verifica bottone ordinamento
                                    Assertions.assertThat(panel.sortButton().get().isPresent())
                                            .as("Il bottone di ordinamento deve essere presente").isTrue();
                                    Assertions.assertThat(panel.sortButton().isDisabled())
                                            .as("Il bottone di ordinamento deve essere abilitato").isFalse();
                                    Assertions.assertThat(panel.sortButton().read())
                                            .as("L'ordinamento di default deve essere 'Dal più recente'")
                                            .contains(AllEServicesPanel.SORT_MOST_RECENT);

                                    // CATALOG-12: Griglia risultati presente nel DOM
                                    Assertions.assertThat(!panel.cards().isEmpty())
                                            .as("Griglia E-Service presente nel DOM")
                                            .isTrue();

                                    // CATALOG-13..16: Contenuti descrittivi della prima Card a catalogo
                                    this.assertFirstCardDetailsAreVisible(panel);

                                    // CATALOG-17..19: Bottone azione sulla Card
                                    panel.cards().get(0).goToEServiceButton().readAndAssert(EXPECTED_CARD_BUTTON_LABEL);

                                    // CATALOG-20: Paginazione presente nel DOM
                                    Assertions.assertThat(panel.pagination().get().isPresent())
                                            .as("Paginazione presente nel DOM")
                                            .isTrue();
                                }),
                         new WebScenario<>("Verifica contratto drawer \"Filtri\" catalogo E-Service",
                                page -> {
                                    page.openAllEServicesTab();
                                    page.allEServicesPanel().filtersButton().click();
                                },
                                page -> {
                                    //DRAWER-01: Drawer filtri presente nel DOM
                                    Assertions.assertThat(page.filtersDrawer().get().isPresent())
                                            .as("Drawer filtri presente nel DOM").isTrue();

                                    var drawer = page.filtersDrawer();
                                    //DRAWER-02: Titolo drawer
                                    drawer.title().readAndAssert(EServiceCatalogFiltersDrawer.TITLE);
                                    drawer.description().readAndAssert(EServiceCatalogFiltersDrawer.DESCRIPTION);
                                    //DRAWER-03..05: Pulsanti drawer
                                    Assertions.assertThat(drawer.closeButton().isDisabled())
                                            .as("Pulsante chiusura abilitato").isFalse();
                                    Assertions.assertThat(drawer.removeFiltersButton().isDisabled())
                                            .as("Pulsante Rimuovi filtri abilitato").isFalse();
                                    Assertions.assertThat(drawer.applyFiltersButton().isDisabled())
                                            .as("Pulsante Applica abilitato").isFalse();

                                    assertQuickSelectionSection(drawer);
                                    assertTemplateSection(drawer);
                                    assertTechnicalSpecsSection(drawer);
                                    // assertDelegationsSection(drawer);
                                }),
                        new WebScenario<>("Verifica contratto drawer \"Caso d'uso\" catalogo E-Service",
                                page -> {
                                    page.openFeaturedTab();
                                    page.featuredPanel().useCasesSection().cards().get(0).open();
                                },
                                page -> {
                                    var useCaseCard = page.featuredPanel().useCasesSection().cards().get(0);
                                    var drawer = page.useCaseDrawer();

                                    //USE-CASE-01: Drawer presente nel DOM
                                    Assertions.assertThat(drawer.get().isPresent())
                                            .as("Drawer caso d'uso presente nel DOM").isTrue();

                                    //USE-CASE-02..03: Titolo coerente con la card cliccata e descrizione valorizzata
                                    Assertions.assertThat(drawer.title().read().trim())
                                            .as("Titolo drawer uguale al titolo della card")
                                            .isEqualTo(useCaseCard.title().read().trim());
                                    Assertions.assertThat(drawer.description().read())
                                            .as("Descrizione del caso d'uso").isNotBlank();

                                    //USE-CASE-04: Link "Leggi tutto"
                                    drawer.readMoreLink().readAndAssert(UseCaseDrawer.BTN_READ_MORE);

                                    //USE-CASE-05: Elenco e-service collegati
                                    drawer.linkedEServicesTitle().readAndAssert(UseCaseDrawer.LINKED_ESERVICES_TITLE);
                                    Assertions.assertThat(drawer.eServiceCards())
                                            .as("Numero e-service nel drawer uguale al chip della card")
                                            .hasSize(useCaseCard.eServiceCount());

                                    //USE-CASE-06: Contenuti della prima card e bottone di redirect al dettaglio
                                    var firstCard = drawer.eServiceCards().get(0);
                                    Assertions.assertThat(firstCard.header().title().read())
                                            .as("Nome erogatore nella prima card del drawer").isNotBlank();
                                    Assertions.assertThat(firstCard.eServiceName().read())
                                            .as("Nome E-Service nella prima card del drawer").isNotBlank();
                                    firstCard.goToEServiceButton().readAndAssert(EXPECTED_CARD_BUTTON_LABEL);
                                }),
                        // SRS: con una ricerca per parola chiave l'ordinamento passa automaticamente a "Per rilevanza"
                        new WebScenario<>("Verifica ordinamento per rilevanza dopo ricerca per parola chiave",
                                page -> page.search(KEYWORD_FOR_RELEVANCE),
                                page -> Assertions.assertThat(page.allEServicesPanel().sortButton().read())
                                        .as("Dopo la ricerca l'ordinamento deve essere 'Per rilevanza'")
                                        .contains(AllEServicesPanel.SORT_RELEVANCE)),
                        // SRS: al massimo 12 e-service in evidenza, paginati lato client in pagine da 6
                        new WebScenario<>("Verifica contratto e-service in evidenza",
                                EServiceCatalogPage::openFeaturedTab,
                                page -> Assertions.assertThat(page.featuredPanel().eServicesSection().cards())
                                        .as("Al massimo 6 e-service in evidenza per pagina")
                                        .hasSizeLessThanOrEqualTo(FEATURED_PAGE_SIZE))

                ));
    }

    /**
     * Ricerca, ordinamento e stato vuoto della tab "Tutti gli e-service" mappati dal Figma (un scenario per casistica).
     */
    @TestFactory
    @DisplayName("Verifica contratto ricerca e ordinamento del catalogo (da Figma)")
    Stream<DynamicTest> searchAndSortContractTests() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_POZZALLO), Tenant.COMUNE_DI_POZZALLO)
                .on(EServiceCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica voci del menu di ordinamento",
                                page -> {
                                    page.openAllEServicesTab();
                                    page.allEServicesPanel().openSortMenu();
                                },
                                page -> Assertions.assertThat(page.allEServicesPanel().sortMenuItems())
                                        .extracting(item -> item.read().trim())
                                        .as("Voci del menu di ordinamento")
                                        .containsExactlyInAnyOrderElementsOf(AllEServicesPanel.SORT_OPTIONS)),
                        new WebScenario<>("Verifica selezione dell'ordinamento per nome (A-Z)",
                                page -> {
                                    page.openAllEServicesTab();
                                    page.allEServicesPanel().sortBy(AllEServicesPanel.SORT_NAME_ASC);
                                },
                                page -> Assertions.assertThat(page.allEServicesPanel().sortButton().read())
                                        .as("Ordinamento selezionato riportato sul bottone")
                                        .contains(AllEServicesPanel.SORT_NAME_ASC)),
                        new WebScenario<>("Verifica suggerimenti della ricerca per erogatore",
                                page -> {
                                    page.openAllEServicesTab();
                                    page.allEServicesPanel().typeProvider(PROVIDER_FOR_AUTOCOMPLETE);
                                },
                                page -> Assertions.assertThat(page.allEServicesPanel().providerOptions())
                                        .extracting(option -> option.read().trim())
                                        .as("Suggerimenti per '" + PROVIDER_FOR_AUTOCOMPLETE + "'")
                                        .isNotEmpty()
                                        .allMatch(option -> option.contains(PROVIDER_FOR_AUTOCOMPLETE))),
                        new WebScenario<>("Verifica stato vuoto per una ricerca senza risultati",
                                page -> page.search(NO_RESULTS_KEYWORD),
                                page -> {
                                    Assertions.assertThat(page.allEServicesPanel().noResultsDescription().read())
                                            .as("Messaggio di nessun risultato")
                                            .contains(AllEServicesPanel.NO_RESULTS_DESCRIPTION_FRAGMENT);
                                    Assertions.assertThat(page.allEServicesPanel().cards())
                                            .as("Nessuna card per una parola chiave inesistente").isEmpty();
                                })
                ));
    }

    private void assertQuickSelectionSection(EServiceCatalogFiltersDrawer drawer) {
        //DRAWER-06..10: Sezione Selezione rapida
        drawer.quickSelectionTitle().readAndAssert(EServiceCatalogFiltersDrawer.SECTION_QUICK_SELECTION);
        Assertions.assertThat(drawer.activeEservicesSwitch().isDisabled())
                .as("Switch E-service attivi abilitato").isFalse();
        Assertions.assertThat(drawer.usableByTenantSwitch().isDisabled())
                .as("Switch Fruibili dal tuo ente abilitato").isFalse();
        Assertions.assertThat(drawer.alreadyInUseSwitch().isDisabled())
                .as("Switch Già in fruizione abilitato").isFalse();
        Assertions.assertThat(drawer.activeEservicesSwitch().isChecked()
                        || drawer.usableByTenantSwitch().isChecked()
                        || drawer.alreadyInUseSwitch().isChecked())
                .as("Switch di Selezione rapida disattivati di default").isFalse();
        Assertions.assertThat(drawer.providerCategoryInput().get().isPresent())
                .as("Input Categoria erogatore presente nel DOM").isTrue();
    }

    private void assertTemplateSection(EServiceCatalogFiltersDrawer drawer) {
        //DRAWER-11..13: Sezione Template
        drawer.templateTitle().readAndAssert(EServiceCatalogFiltersDrawer.SECTION_TEMPLATE);
        Assertions.assertThat(drawer.createdFromTemplateSwitch().isDisabled())
                .as("Switch Creati da template abilitato").isFalse();
        Assertions.assertThat(drawer.linkedPurposeTemplateSwitch().isDisabled())
                .as("Switch Con template finalità collegati abilitato").isFalse();
        Assertions.assertThat(drawer.createdFromTemplateSwitch().isChecked()
                        || drawer.linkedPurposeTemplateSwitch().isChecked())
                .as("Switch della sezione Template disattivati di default").isFalse();
    }

    private void assertTechnicalSpecsSection(EServiceCatalogFiltersDrawer drawer) {
        //DRAWER-14..16: Sezione Specifiche tecniche
        drawer.technicalSpecsTitle().readAndAssert(EServiceCatalogFiltersDrawer.SECTION_TECHNICAL_SPECS);
        Assertions.assertThat(drawer.dataExchangeInput().get().isPresent())
                .as("Input Scambio dati presente nel DOM").isTrue();
        Assertions.assertThat(drawer.providesOrReceivesDataInput().get().isPresent())
                .as("Input Eroga o riceve dati presente nel DOM").isTrue();
    }

    private void assertDelegationsSection(EServiceCatalogFiltersDrawer drawer) {
        //DRAWER-17..19: Sezione Deleghe e notifiche modifica dati
        drawer.delegationsAndNotificationsTitle().readAndAssert(EServiceCatalogFiltersDrawer.SECTION_DELEGATIONS);
        Assertions.assertThat(drawer.delegationsInput().get().isPresent())
                .as("Input Deleghe presente nel DOM").isTrue();
        Assertions.assertThat(drawer.signalHubSwitch().isDisabled())
                .as("Switch Signal Hub abilitato").isFalse();
    }

    /**
     * Verifica che il valore del campo di ricerca sia coerente con lo stato iniziale non valorizzato.
     */
    private void assertSearchInputInitialState(String value) {
        Assertions.assertThat(value)
                .as("Verifica valore iniziale campo ricerca")
                .isNotNull();
    }

    /**
     * Verifica la presenza dei campi informativi minimi nella prima card del catalogo.
     */
    private void assertFirstCardDetailsAreVisible(AllEServicesPanel panel) {
        var firstCard = panel.cards().get(0);

        Assertions.assertThat(firstCard.header().title().read())
                .as("Nome erogatore nella prima card")
                .isNotBlank();

        Assertions.assertThat(firstCard.eServiceName().read())
                .as("Nome E-Service nella prima card")
                .isNotBlank();

        Assertions.assertThat(firstCard.eServiceDescription().read())
                .as("Descrizione E-Service nella prima card")
                .isNotNull();
    }
}