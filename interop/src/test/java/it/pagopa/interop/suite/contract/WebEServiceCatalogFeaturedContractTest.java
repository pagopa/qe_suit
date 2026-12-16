package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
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

/**
 * Tab "In evidenza" del catalogo e-service: e-service suggeriti e drawer dei casi d'uso.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("private-catalog")
@Tag("private-catalog-2")
@DisplayName("Web Contract Test - Catalogo E-Service, tab In evidenza")
public class WebEServiceCatalogFeaturedContractTest {

    private static final String EXPECTED_CARD_BUTTON_LABEL = "Vai all'e-service";
    private static final int FEATURED_PAGE_SIZE = 6;

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @DisplayName("Verifica contratto tab 'In evidenza' del catalogo")
    Stream<DynamicTest> featuredTabContractTests() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(EServiceCatalogPage.class)
                .tests(Stream.of(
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
                        // Al massimo 12 e-service in evidenza, paginati lato client in pagine da 6
                        new WebScenario<>("Verifica contratto e-service in evidenza",
                                EServiceCatalogPage::openFeaturedTab,
                                page -> Assertions.assertThat(page.featuredPanel().eServicesSection().cards())
                                        .as("Al massimo 6 e-service in evidenza per pagina")
                                        .hasSizeLessThanOrEqualTo(FEATURED_PAGE_SIZE))
                ));
    }
}
