package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog.AllEServicesPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCatalogPage;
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

import java.util.UUID;
import java.util.stream.Stream;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("private-catalog")
@DisplayName("Web Contract Test - Catalogo E-Service, ricerca e ordinamento")
public class WebEServiceCatalogSearchContractTest {

    private static final String KEYWORD_FOR_RELEVANCE = "dati";
    private static final String PROVIDER_FOR_AUTOCOMPLETE = "Comune di Milano";
    // Parola chiave che non può corrispondere ad alcun e-service
    private static final String NO_RESULTS_KEYWORD = "zzqx" + UUID.randomUUID().toString().substring(0, 8);

    private final WebBrowserContractValidator webContractValidator;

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
                        // SRS: con una ricerca per parola chiave l'ordinamento passa automaticamente a "Per rilevanza"
                        new WebScenario<>("Verifica ordinamento per rilevanza dopo ricerca per parola chiave",
                                page -> page.search(KEYWORD_FOR_RELEVANCE),
                                page -> Assertions.assertThat(page.allEServicesPanel().sortButton().read())
                                        .as("Dopo la ricerca l'ordinamento deve essere 'Per rilevanza'")
                                        .contains(AllEServicesPanel.SORT_RELEVANCE)),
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
                                    page.allEServicesPanel().noResultsTitle().readAndAssert(AllEServicesPanel.NO_RESULTS_TITLE);
                                    Assertions.assertThat(page.allEServicesPanel().noResultsDescription().read())
                                            .as("Messaggio di nessun risultato")
                                            .contains(AllEServicesPanel.NO_RESULTS_DESCRIPTION_FRAGMENT);
                                    Assertions.assertThat(page.allEServicesPanel().cards())
                                            .as("Nessuna card per una parola chiave inesistente").isEmpty();
                                })
                ));
    }
}
