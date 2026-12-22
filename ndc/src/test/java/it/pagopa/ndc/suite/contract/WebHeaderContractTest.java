package it.pagopa.ndc.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebContractValidator;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.ndc.TestBootApp;
import it.pagopa.ndc.web.catalog.CatalogPage;
import it.pagopa.ndc.web.infrastructure.suit.component.utilitybar.UtilityBar;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@SpringBootTest(classes = {TestBootApp.class, WebContractTestConfig.class})
@ActiveProfiles("local")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebHeaderContractTest {

    private static final String TITLE = "Schema";
    private static final String SUBTITLE = "Il catalogo nazionale della semantica dei dati";
    private static final Map<String, String> INSTITUTIONAL_LINKS = Map.of(
            "Dipartimento per la trasformazione digitale", "https://innovazione.gov.it/",
            "ISTAT", "https://www.istat.it/"
    );
    private static final Map<String, String> RESOURCE_LINKS = Map.of(
            "Catalogo API", "https://api.gov.it/it/",
            "Developers Italia", "https://developers.italia.it/",
            "Github", "https://github.com/teamdigitale/dati-semantic-wordpress/"
    );
    private static final Set<String> LANGUAGES = Set.of("IT", "EN", "DE", "ES", "PT", "FR");

    private final WebContractValidator webContractValidator;

    @TestFactory
    Stream<DynamicTest> shouldDisplayHeaderCorrectly() {
        return webContractValidator.withContext(() -> {})
                .on(CatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Header e top bar: contenuti, link e lingue",
                        page -> {},
                        page -> {
                            assertCatalogHeader(page);
                            assertTopBar(page);
                        }
                )));
    }

    private static void assertCatalogHeader(CatalogPage page) {
        var header = page.header();

        Assertions.assertThat(header.title().read())
                .as("titolo")
                .isEqualTo(TITLE);
        Assertions.assertThat(header.subtitle().read())
                .as("sottotitolo")
                .isEqualTo(SUBTITLE);
        Assertions.assertThat(header.headerNavSection().leftNavBarMenu().get())
                .as("navigazione principale")
                .isPresent();
        Assertions.assertThat(header.headerNavSection().rightNavBarMenu().get())
                .as("navigazione secondaria")
                .isPresent();
    }

    private static void assertTopBar(CatalogPage page) {
        UtilityBar topBar = page.header().topBar();

        Assertions.assertThat(topBar.get())
                .as("top bar")
                .isPresent();
        assertInstitutionalLinks(topBar);
        assertResourceLinks(topBar);
        assertLanguages(topBar);
    }

    private static void assertInstitutionalLinks(UtilityBar topBar) {
        Assertions.assertThat(topBar.text().read())
                .as("congiunzione tra gli enti")
                .isEqualTo("e");
        Assertions.assertThat(topBar.links())
                .as("testi e destinazioni dei link istituzionali")
                .extracting(link -> Map.entry(link.read(), link.getHref()))
                .containsExactlyInAnyOrderElementsOf(INSTITUTIONAL_LINKS.entrySet());
    }

    private static void assertResourceLinks(UtilityBar topBar) {
        var items = topBar.navBar().items();

        Assertions.assertThat(items)
                .as("voci del menu risorse esterne")
                .hasSize(RESOURCE_LINKS.size());
        Assertions.assertThat(items)
                .as("testi e destinazioni del menu risorse esterne")
                .extracting(item -> Map.entry(item.title().read(), item.link().getHref()))
                .containsExactlyInAnyOrderElementsOf(RESOURCE_LINKS.entrySet());
    }

    private static void assertLanguages(UtilityBar topBar) {
        var languageSelector = topBar.languageSelector();
        var languages = languageSelector.languages();

        Assertions.assertThat(languageSelector.selectedLanguage().read())
                .as("lingua selezionata")
                .isEqualTo("IT");
        languageSelector.toggle().click();

        Set<String> availableLanguages = languages.stream()
                .map(link -> link.read())
                .collect(Collectors.toSet());
        Assertions.assertThat(availableLanguages)
                .as("insieme delle lingue disponibili")
                .isEqualTo(LANGUAGES);
        Assertions.assertThat(languages.stream()
                        .filter(link -> link.read().equals("EN"))
                        .findFirst()
                        .orElseThrow()
                        .getHref())
                .as("destinazione della lingua inglese")
                .isEqualTo("/en/catalogo/");
    }
}
