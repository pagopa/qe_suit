package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.eservice_template.application.EServiceTemplateRequestFactory;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplate;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplateVersionState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog.AllEServicesPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog.EServiceCatalogCard;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog.EServiceCollectionView;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCatalogPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.Duration;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Contract test della card raccolta e della pagina "Visualizza raccolta".
 * Lo stato è prodotto dal test: template pubblicato con nome univoco e due istanze pubblicate,
 * così la raccolta esiste sicuramente tra i risultati della ricerca.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("private-catalog")
@Tag("private-catalog-2")
@DisplayName("Web Contract Test - Raccolta e-service (Visualizza raccolta)")
public class WebEServiceCollectionContractTest {

    private static final Tenant PRODUCER = Tenant.COMUNE_DI_MILANO;
    private static final Tenant PORTAL_USER = Tenant.COMUNE_DI_POZZALLO;
    private static final String INSTANCE_LABEL_A = "A";
    private static final String INSTANCE_LABEL_B = "B";

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceTemplateRequestFactory templateRequestFactory;
    private final EntityStore entityStore;

    @TestFactory
    @DisplayName("Verifica contratto card raccolta e pagina Visualizza raccolta")
    Stream<DynamicTest> collectionContractTests() {
        String templateName = "Raccolta QA " + UUID.randomUUID().toString().substring(0, 8);
        EServiceTemplate template = publishTemplateWithTwoInstances(templateName);
        // Nome istanza: "<nome template> - <etichetta istanza>"
        String instanceA = template.getName() + " - " + INSTANCE_LABEL_A;
        String instanceB = template.getName() + " - " + INSTANCE_LABEL_B;

        return webContractValidator
                .as(User.getTenantAdmin(PORTAL_USER), PORTAL_USER)
                .on(EServiceCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica card raccolta nella tab Tutti gli e-service",
                                page -> page.search(templateName),
                                page -> {
                                    EServiceCatalogCard card = page.allEServicesPanel().collectionCard(templateName);
                                    Assertions.assertThat(card.collectionSize())
                                            .as("Chip della raccolta: numero di istanze").isEqualTo(2);
                                    card.goToCollectionButton().readAndAssert(EServiceCatalogCard.BTN_GO_TO_COLLECTION);
                                }),
                        new WebScenario<>("Verifica header della pagina Visualizza raccolta",
                                page -> page.openCollection(templateName),
                                page -> {
                                    EServiceCollectionView collection = page.collectionView();
                                    Assertions.assertThat(collection.breadcrumbs().getLastItemText())
                                            .as("Ultimo breadcrumb").isEqualTo(EServiceCollectionView.BREADCRUMB_LAST);
                                    collection.title().readAndAssert(templateName);
                                }),
                        new WebScenario<>("Verifica alert informativo della raccolta",
                                page -> page.openCollection(templateName),
                                page -> {
                                    EServiceCollectionView collection = page.collectionView();
                                    collection.alertTitle().readAndAssert(EServiceCollectionView.ALERT_TITLE);
                                    Assertions.assertThat(collection.alertDescription().read().trim())
                                            .as("Descrizione alert raccolta")
                                            .matches(EServiceCollectionView.ALERT_DESCRIPTION_PATTERN)
                                            .contains(templateName);
                                    collection.viewTemplateLink().readAndAssert(EServiceCollectionView.BTN_VIEW_TEMPLATE);
                                }),
                        new WebScenario<>("Verifica elenco delle istanze nella raccolta",
                                page -> page.openCollection(templateName),
                                page -> {
                                    AllEServicesPanel instances = page.collectionView().instancesPanel();
                                    Assertions.assertThat(instances.resultsCounterLabel().read().trim())
                                            .matches(AllEServicesPanel.RESULTS_COUNTER_PATTERN);
                                    // Il contatore mostra 0 finché la ricerca delle istanze non è completata
                                    Awaitility.await()
                                            .atMost(Duration.ofSeconds(15))
                                            .pollInterval(Duration.ofMillis(500))
                                            .ignoreExceptions()
                                            .untilAsserted(() -> Assertions.assertThat(instances.totalResults())
                                                    .as("Istanze nella raccolta").isEqualTo(2));
                                    Assertions.assertThat(instances.cards())
                                            .extracting(card -> card.eServiceName().read().trim())
                                            .containsExactlyInAnyOrder(instanceA, instanceB);
                                }),
                        new WebScenario<>("Verifica ordinamento di default nella raccolta",
                                page -> page.openCollection(templateName),
                                page -> Assertions.assertThat(page.collectionView().instancesPanel().sortButton().read())
                                        .as("Ordinamento di default").contains(AllEServicesPanel.SORT_MOST_RECENT)),
                        // Nella raccolta non sono previsti i filtri avanzati
                        new WebScenario<>("Verifica assenza dei filtri avanzati nella raccolta",
                                page -> page.openCollection(templateName),
                                page -> Assertions.assertThat(page.collectionView().instancesPanel().filtersButton().exists())
                                        .as("'Filtri avanzati' assente nella raccolta").isFalse()),
//                        new WebScenario<>("Verifica ricerca per parola chiave nella raccolta",
//                                page -> searchInCollection(page, templateName, instanceA),
//                                page -> Assertions.assertThat(page.collectionView().instancesPanel().cards())
//                                        .extracting(card -> card.eServiceName().read().trim())
//                                        .containsExactly(instanceA))
//                        ,
                        new WebScenario<>("Verifica 'Cancella tutto' dopo una ricerca nella raccolta",
                                page -> searchInCollection(page, templateName, instanceA),
                                page -> page.collectionView().instancesPanel().clearAllButton()
                                        .readAndAssert(AllEServicesPanel.BTN_CLEAR_ALL))
                ));
    }

    private static void searchInCollection(EServiceCatalogPage page, String templateName, String keyword) {
        page.openCollection(templateName);
        page.collectionView().instancesPanel().search(keyword);
    }

    private EServiceTemplate publishTemplateWithTwoInstances(String templateName) {
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .createEServiceTemplate(command -> command.name(templateName), EServiceTemplateVersionState.PUBLISHED);
        EServiceTemplate template = entityStore.getLastOrThrow(EServiceTemplate.class);

        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .createPublishedEServiceTemplateInstance(template,
                        templateRequestFactory.defaultCreationEServiceTemplateInstanceCommand().instanceLabel(INSTANCE_LABEL_A),
                        "collection-instance-a")
                .createPublishedEServiceTemplateInstance(template,
                        templateRequestFactory.defaultCreationEServiceTemplateInstanceCommand().instanceLabel(INSTANCE_LABEL_B),
                        "collection-instance-b");
        return template;
    }
}
