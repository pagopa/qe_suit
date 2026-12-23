package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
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

import java.util.stream.Stream;

/**
 * Filtri del catalogo preservati quando si torna dal dettaglio e-service tramite breadcrumb.
 * Ogni scenario cerca un e-service per nome nella tab "Tutti gli e-service", ordina per nome (A-Z), apre il dettaglio
 * con "Vai all'e-service" e torna al catalogo cliccando "Catalogo" nel breadcrumb; poi verifica un aspetto dei filtri.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("QA-19847")
@DisplayName("Web Contract Test - Catalogo E-Service, filtri preservati tornando dal dettaglio")
public class WebEServiceCatalogFiltersBackNavigationContractTest {

    private static final Tenant PRODUCER = Tenant.COMUNE_DI_MILANO;
    private static final Tenant PORTAL_USER = Tenant.COMUNE_DI_POZZALLO;
    private static final int CONSUMER_THRESHOLD = 20;
    private static final int TOTAL_THRESHOLD = 40;

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private final EntityStore entityStore;

    @TestFactory
    @DisplayName("Verifica filtri del catalogo preservati tornando dal dettaglio tramite breadcrumb")
    Stream<DynamicTest> catalogFiltersPreservedAfterBreadcrumbNavigation() {
        String keyword = publishEService().getName();

        return webContractValidator
                .as(User.getTenantAdmin(PORTAL_USER), PORTAL_USER)
                .on(EServiceCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica tab Tutti gli e-service attiva dopo il ritorno dal dettaglio",
                                page -> searchOpenDetailAndGoBack(page, keyword),
                                page -> Assertions.assertThat(page.allEServicesTab().isActive())
                                        .as("Tab 'Tutti gli e-service' attiva").isTrue()),
                        new WebScenario<>("Verifica parola chiave preservata dopo il ritorno dal dettaglio",
                                page -> searchOpenDetailAndGoBack(page, keyword),
                                page -> Assertions.assertThat(page.allEServicesPanel().searchByName().read())
                                        .as("Parola chiave nel campo di ricerca").isEqualTo(keyword)),
                        new WebScenario<>("Verifica ordinamento preservato dopo il ritorno dal dettaglio",
                                page -> searchOpenDetailAndGoBack(page, keyword),
                                page -> Assertions.assertThat(page.allEServicesPanel().sortButton().read())
                                        .as("Ordinamento riportato sul bottone").contains(AllEServicesPanel.SORT_NAME_ASC)),
                        new WebScenario<>("Verifica risultati filtrati dopo il ritorno dal dettaglio",
                                page -> searchOpenDetailAndGoBack(page, keyword),
                                page -> {
                                    page.allEServicesPanel().firstCard().eServiceName().read();
                                    Assertions.assertThat(page.allEServicesPanel().cards())
                                            .extracting(card -> card.eServiceName().read().trim())
                                            .as("Nomi degli e-service nei risultati")
                                            .isNotEmpty()
                                            .allMatch(name -> name.contains(keyword));
                                })
                ));
    }

    /**
     * Ricerca per parola chiave, ordinamento per nome (A-Z), apertura del dettaglio del primo risultato
     * e ritorno al catalogo con il link "Catalogo" del breadcrumb.
     */
    private static void searchOpenDetailAndGoBack(EServiceCatalogPage page, String keyword) {
        page.search(keyword);
        AllEServicesPanel panel = page.allEServicesPanel();
        panel.sortBy(AllEServicesPanel.SORT_NAME_ASC);
        panel.firstCard().goToEServiceButton().click();
        page.breadcrumbCatalogLink().click();
        page.allEServicesPanel().firstCard().eServiceName().read();
    }

    /**
     * E-service pubblicato da Milano con nome univoco, usato come parola chiave della ricerca.
     */
    private EService publishEService() {
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(CONSUMER_THRESHOLD, TOTAL_THRESHOLD),
                        EServiceDescriptorState.PUBLISHED);
        return entityStore.getLastOrThrow(EService.class);
    }
}
