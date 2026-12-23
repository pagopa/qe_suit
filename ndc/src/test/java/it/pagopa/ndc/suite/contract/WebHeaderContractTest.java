package it.pagopa.ndc.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.pagopa.infrastructure.contract.browser.WebContractValidator;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.ndc.TestBootApp;
import it.pagopa.ndc.web.catalog.CatalogPage;
import it.pagopa.ndc.web.infrastructure.suit.component.Header;
import it.pagopa.ndc.web.infrastructure.suit.component.utilitybar.UtilityBar;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.Map;
import java.util.List;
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
    private static final Map<String, String> LANGUAGE_LINKS = Map.of(
            "EN", "/en/catalogo/",
            "DE", "/de/catalogo/",
            "ES", "/es/catalogo/",
            "PT", "/pt/catalogo/",
            "FR", "/fr/catalogo/"
    );
    private static final Set<String> LANGUAGES = Set.of("IT", "EN", "DE", "ES", "PT", "FR");
    private static final Set<String> LEFT_NAV_ITEMS = Set.of("Catalogo", "Strumenti", "Formazione");
    private static final Set<String> RIGHT_NAV_ITEMS = Set.of("Il progetto", "Come contribuire");
    private static final Set<String> TOOL_ITEMS = Set.of(
            "Validatore Metadati",
            "Validatore dei file turtle (.ttl)",
            "Validatore Repository",
            "Editor degli schema dati",
            "SPARQL Endpoint",
            "Repository per risorse semantiche",
            "Vai agli strumenti"
    );
    private static final Set<String> TRAINING_ITEMS = Set.of(
            "Eventi",
            "Novità",
            "Vai a formazione"
    );
    private static final Set<String> PROJECT_ITEMS = Set.of(
            "I numeri del catalogo",
            "Domande frequenti",
            "Esplora il progetto"
    );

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

        Assertions.assertThat(page.header().topBar().get())
                .as("top bar should be present")
                .isPresent();

        Assertions.assertThat(header.title().read())
                .as("titolo should be equal to the expected title")
                .isEqualTo(TITLE);
        Assertions.assertThat(header.subtitle().read())
                .as("sottotitolo should be equal to the expected subtitle")
                .isEqualTo(SUBTITLE);

        Assertions.assertThat(header.headerNavSection().leftNavBarMenu().get())
                .as("navigazione principale should be present")
                .isPresent();
        Assertions.assertThat(header.headerNavSection().rightNavBarMenu().get())
                .as("navigazione secondaria should be present")
                .isPresent();
        assertLeftNav(header.headerNavSection());
        assertRightNav(header.headerNavSection());
    }

    private static void assertRightNav(Header.HeaderNavSection headerNavSection) {
        var rightNav = headerNavSection.rightNavBarMenu();

        Assertions.assertThat(rightNav.items())
                .as("Main right navigation item texts")
                .extracting(item -> item.title().read())
                .containsExactlyInAnyOrderElementsOf(RIGHT_NAV_ITEMS);

        var project = rightNav.item("Il progetto");
        Assertions.assertThat(project.isDropdown())
                .as("Il progetto should be a dropdown")
                .isTrue();
        project.dropdown().open();
        Assertions.assertThat(project.dropdown().menu().items())
                .as("Il progetto dropdown items")
                .extracting(Link::read)
                .containsExactlyInAnyOrderElementsOf(PROJECT_ITEMS);

        var contribute = rightNav.item("Come contribuire");
        Assertions.assertThat(contribute.link().get())
                .as("Come contribuire should be a direct link")
                .isPresent();
        Assertions.assertThat(contribute.isDropdown())
                .as("Come contribuire should not be a dropdown")
                .isFalse();
    }

    private static void assertLeftNav(Header.HeaderNavSection header) {
        var leftNav = header.leftNavBarMenu();
        var items = leftNav.items();

        Assertions.assertThat(items)
                .as("Main left navigation item texts")
                .extracting(item -> item.title().read())
                .containsExactlyInAnyOrderElementsOf(LEFT_NAV_ITEMS);

        var catalog = leftNav.item("Catalogo");
        Assertions.assertThat(catalog.link().get())
                .as("Catalogo should be a direct link")
                .isPresent();
        Assertions.assertThat(catalog.isDropdown())
                .as("Catalogo should not be a dropdown")
                .isFalse();

        var tools = leftNav.item("Strumenti");
        Assertions.assertThat(tools.isDropdown())
                .as("Strumenti should be a dropdown")
                .isTrue();
        tools.dropdown().open();
        Assertions.assertThat(tools.dropdown().menu().items())
                .as("Strumenti dropdown items")
                .extracting(Link::read)
                .containsExactlyInAnyOrderElementsOf(TOOL_ITEMS);

        var training = leftNav.item("Formazione");
        Assertions.assertThat(training.isDropdown())
                .as("Formazione should be a dropdown")
                .isTrue();
        training.dropdown().open();
        Assertions.assertThat(training.dropdown().menu().items())
                .as("Formazione dropdown items")
                .extracting(Link::read)
                .containsExactlyInAnyOrderElementsOf(TRAINING_ITEMS);
    }

    private static void assertTopBar(CatalogPage page) {
        UtilityBar topBar = page.header().topBar();
        assertInstitutionalLinks(topBar);
        assertResourceLinks(topBar);
        assertLanguages(topBar);
    }

    private static void assertInstitutionalLinks(UtilityBar topBar) {
        Assertions.assertThat(topBar.text().read())
                .as("Text between institutional links")
                .isEqualTo("e");
        Assertions.assertThat(topBar.links())
                .as("Text and links of institutional section")
                .extracting(link -> Map.entry(link.read(), link.getHref()))
                .containsExactlyInAnyOrderElementsOf(INSTITUTIONAL_LINKS.entrySet());
    }

    private static void assertResourceLinks(UtilityBar topBar) {
        var items = topBar.navBar().items();

        Assertions.assertThat(items)
                .as("Menu for external resources")
                .hasSize(RESOURCE_LINKS.size());
        Assertions.assertThat(items)
                .as("Texts and destinations of the external resources menu")
                .extracting(item -> Map.entry(item.title().read(), item.link().getHref()))
                .containsExactlyInAnyOrderElementsOf(RESOURCE_LINKS.entrySet());
    }

    private static void assertLanguages(UtilityBar topBar) {
        var languageSelector = topBar.languageSelector();
        var selectedLanguage = languageSelector.selectedLanguage();

        Assertions.assertThat(selectedLanguage.read())
                .as("First value should be the selected language")
                .isEqualTo("IT");
        languageSelector.open();
        Assertions.assertThat(languageSelector.isOpen())
                .as("Language selector should be open")
                .isTrue();

        var languageOptions = languageSelector.languageOptions();
        Set<String> availableLanguages = languageOptions.stream()
                .map(Label::read)
                .collect(Collectors.toSet());
        Assertions.assertThat(availableLanguages)
                .as("Available languages")
                .isEqualTo(LANGUAGES);

        var selectedLanguageOption = languageOptions.stream()
                .filter(option -> option.read().equals("IT"))
                .findFirst()
                .orElseThrow();
        var selectedLanguageElement = selectedLanguageOption.get(Gettable.FindPolicy.PRESENT)
                .orElseThrow();
        Assertions.assertThat(selectedLanguageElement.getTag())
                .as("The selected language element tag")
                .isEqualToIgnoringCase("a");
        Assertions.assertThat(selectedLanguageElement.getAttributes())
                .as("The selected language should be disabled")
                .containsEntry("href", "#")
                .containsEntry("role", "button")
                .satisfies(attributes -> Assertions.assertThat(attributes.get("class"))
                        .contains("etm-ls-disabled-language"));

        var languages = languageSelector.languages();
        Set<String> availableLanguageLinks = languages.stream()
                .map(link -> link.read())
                .collect(Collectors.toSet());
        Assertions.assertThat(availableLanguageLinks)
                .as("Available alternative language links")
                .isEqualTo(LANGUAGE_LINKS.keySet());
        assertLanguageDestinations(languages);
    }

    private static void assertLanguageDestinations(List<Link> languages) {
        Assertions.assertThat(languages)
                .as("Texts and destinations of the language menu")
                .extracting(link -> Map.entry(link.read(), link.getHref()))
                .containsExactlyInAnyOrderElementsOf(LANGUAGE_LINKS.entrySet());
    }
}
