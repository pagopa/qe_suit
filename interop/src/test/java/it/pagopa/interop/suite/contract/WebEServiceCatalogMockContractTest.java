package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.mocking.ApiMock;
import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;
import it.pagopa.infrastructure.suit.mocking.ApiMockScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog.FeaturedEServicesPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCatalogPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.parallel.Isolated;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.stream.Stream;

import static it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy.PRESENT;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_CATALOG_USE_CASES;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_FEATURED_ESERVICES_CATALOG;

/**
 * Stati del catalogo e-service non riproducibili con dati reali, ottenuti con risposte BFF sintetiche (mock).
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = "channel.web.browser=chrome"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Isolated
@Tag("private-catalog")
@Tag("private-catalog-2")
@DisplayName("Web Contract Test - Catalogo E-Service con mock BFF")
public class WebEServiceCatalogMockContractTest {

    private static final Tenant PORTAL_USER = Tenant.COMUNE_DI_MILANO;

    private final WebBrowserContractValidator webContractValidator;

    /**
     * Tab "In evidenza" senza e-service suggeriti per l'ente.
     */
    @ApiMock(NoFeaturedEServicesMock.class)
    @TestFactory
    @DisplayName("Verifica contratto tab 'In evidenza' senza suggerimenti (mock)")
    Stream<DynamicTest> featuredTabWithoutSuggestions() {
        return webContractValidator
                .as(User.getTenantAdmin(PORTAL_USER), PORTAL_USER)
                .on(EServiceCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica titolo della card senza suggerimenti",
                                EServiceCatalogPage::openFeaturedTab,
                                page -> page.featuredPanel().noSuggestionsTitle()
                                        .readAndAssert(FeaturedEServicesPanel.NO_SUGGESTIONS_TITLE)),
                        new WebScenario<>("Verifica messaggio senza suggerimenti",
                                EServiceCatalogPage::openFeaturedTab,
                                page ->
                            Assertions.assertThat(page.featuredPanel().noSuggestionsMessage().read())
                                        .as("Messaggio senza suggerimenti")
                                        .isNotNull()
                                        .startsWith(FeaturedEServicesPanel.NO_SUGGESTIONS_FRAGMENT)),
                        new WebScenario<>("Verifica assenza di card di e-service in evidenza",
                                EServiceCatalogPage::openFeaturedTab,
                                page -> {
                                    var panel = page.featuredPanel();
                                    // Prima attendiamo lo stato vuoto, poi verifichiamo il DOM senza attesa di presenza.
                                    panel.noSuggestionsTitle().readAndAssert(FeaturedEServicesPanel.NO_SUGGESTIONS_TITLE);
                                    Assertions.assertThat(panel.goToEServiceLink().exists(PRESENT))
                                            .as("Presenza di card degli e-service in evidenza")
                                            .isFalse();
                                }),
                        new WebScenario<>("Verifica presenza della sezione casi d’uso",
                                EServiceCatalogPage::openFeaturedTab,
                                page -> page.featuredPanel().useCasesSection().title()
                                        .readAndAssert(FeaturedEServicesPanel.USE_CASES_TITLE))
                ));
    }

    /**
     * Tab "In evidenza" quando i casi d'uso non si possono caricare.
     */
    @ApiMock(UseCasesUnavailableMock.class)
    @TestFactory
    @DisplayName("Verifica contratto tab 'In evidenza' con casi d'uso non disponibili (mock)")
    Stream<DynamicTest> featuredTabWithUseCasesUnavailable() {
        return webContractValidator
                .as(User.getTenantAdmin(PORTAL_USER), PORTAL_USER)
                .on(EServiceCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica titolo di errore dei casi d’uso",
                                EServiceCatalogPage::openFeaturedTab,
                                page -> page.featuredPanel().useCasesErrorTitle()
                                        .readAndAssert(FeaturedEServicesPanel.USE_CASES_ERROR_TITLE)),
                        new WebScenario<>("Verifica messaggio di errore temporaneo di caricamento",
                                EServiceCatalogPage::openFeaturedTab,
                                page -> Assertions.assertThat(page.featuredPanel().useCasesErrorMessage().read())
                                        .as("Messaggio di errore dei casi d’uso")
                                        .isNotNull()
                                        .contains(FeaturedEServicesPanel.USE_CASES_ERROR_FRAGMENT)),
                        new WebScenario<>("Verifica invito a esplorare gli e-service suggeriti",
                                EServiceCatalogPage::openFeaturedTab,
                                page -> Assertions.assertThat(page.featuredPanel().suggestionsHint().read())
                                        .as("Invito ai suggerimenti")
                                        .isNotNull()
                                        .contains(FeaturedEServicesPanel.SUGGESTIONS_HINT_FRAGMENT))
                ));
    }

    /**
     * Casi d'uso non raggiungibili (errore di rete). Gli e-service in evidenza non sono mockati e arrivano dal BFF reale.
     */
    public static final class UseCasesUnavailableMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            mock.baseUrl("${interop.web.mock.bff-base-url:${interop.api.base-url.bff}}");
            mock.on(GET_CATALOG_USE_CASES)
                    .id("use-cases-unavailable")
                    .simulateNetworkError()
                    .mustBeCalled();
        }
    }

    /**
     * Nessun e-service in evidenza. I casi d'uso non sono mockati e arrivano dal BFF reale.
     */
    public static final class NoFeaturedEServicesMock implements ApiMockScenario {
        @Override
        public void configure(ApiMockBuilder mock) {
            mock.baseUrl("${interop.web.mock.bff-base-url:${interop.api.base-url.bff}}");
            mock.on(GET_FEATURED_ESERVICES_CATALOG)
                    .id("featured-eservices-empty")
                    .respondWith(List.of())
                    .mustBeCalled();
        }
    }
}
