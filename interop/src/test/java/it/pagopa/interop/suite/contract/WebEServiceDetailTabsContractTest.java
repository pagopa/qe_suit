package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebContractStages;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.base.Label;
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
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplate;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplateState;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceEntryRequirementsPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceGeneralInfoPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServicePurposeTemplatesFiltersDrawer;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServicePurposeTemplatesPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceTechnicalSpecsPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceDetailPage;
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

import java.util.List;
import java.util.stream.Stream;

/**
 * Tab del dettaglio e-service nel catalogo (Informazioni generali, Requisiti di accesso, Specifiche tecniche,
 * Template finalità), con dati reali. Uno scenario per casistica.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("private-catalog")
@Tag("private-catalog-2")
@DisplayName("Web Contract Test - Dettaglio e-service, tab del catalogo")
public class WebEServiceDetailTabsContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private final EntityStore entityStore;

    // Fixture comune ai test delle tab: e-service pubblicato da DETAIL_PRODUCER con soglie 20/40, senza attributi
    private static final Tenant DETAIL_PRODUCER = Tenant.COMUNE_DI_MILANO;
    private static final Tenant DETAIL_PORTAL_USER = Tenant.COMUNE_DI_POZZALLO;
    private static final int DETAIL_CONSUMER_THRESHOLD = 20;
    private static final int DETAIL_TOTAL_THRESHOLD = 40;

    @TestFactory
    Stream<DynamicTest> checkGeneralInfoTabOnCatalog() {
        EService eService = publishDetailEService();

        return asPortalUser()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica intestazione della versione con numero e stato",
                                page -> {},
                                page -> {
                                    Assertions.assertThat(page.pageTitle().read()).as("Titolo della pagina").contains(eService.getName());
                                    Assertions.assertThat(page.versionTitle().read()).as("Titolo della versione").isEqualTo(EServiceDetailPage.VERSION_TITLE);
                                    Assertions.assertThat(page.versionButton().read()).as("Numero di versione").isEqualTo("1");
                                    Assertions.assertThat(page.versionStateChip().text().read()).as("Stato della versione").isEqualTo("attiva");
                                }),
                        new WebScenario<>("Verifica quattro tab con Informazioni generali selezionata di default",
                                page -> {},
                                page -> {
                                    Assertions.assertThat(page.generalInfoTab().read()).as("Tab Informazioni generali").isEqualTo(EServiceDetailPage.TAB_GENERAL_INFO);
                                    Assertions.assertThat(page.entryRequirementsTab().read()).as("Tab Requisiti di accesso").isEqualTo(EServiceDetailPage.TAB_ENTRY_REQUIREMENTS);
                                    Assertions.assertThat(page.technicalSpecsTab().read()).as("Tab Specifiche tecniche").isEqualTo(EServiceDetailPage.TAB_TECHNICAL_SPECS);
                                    Assertions.assertThat(page.purposeTemplatesTab().read()).as("Tab Template finalità").isEqualTo(EServiceDetailPage.TAB_PURPOSE_TEMPLATES);
                                    Assertions.assertThat(page.generalInfoTab().isActive()).as("Tab Informazioni generali selezionata di default").isTrue();
                                }),
                        new WebScenario<>("Verifica sezione Informazioni e-service",
                                page -> {},
                                page -> {
                                    EServiceGeneralInfoPanel panel = page.generalInfoPanel();
                                    Assertions.assertThat(panel.eServiceInfoTitle().read()).as("Titolo Informazioni e-service").isEqualTo(EServiceGeneralInfoPanel.SECTION_ESERVICE_INFO);
                                    assertLabelEqualsTo(panel.eServiceName(), eService.getName());
                                    assertLabelEqualsTo(panel.provider(), DETAIL_PRODUCER.getName());
                                    Assertions.assertThat(panel.eServiceDescription().read()).as("Descrizione dell’e-service").isNotBlank();
                                    Assertions.assertThat(panel.dataExchangeType().read()).as("Tipologia scambio dati").isNotBlank();
                                    Assertions.assertThat(panel.eServiceType().read()).as("Tipologia e-service").isNotBlank();
                                    Assertions.assertThat(panel.personalData().read()).as("Dati personali").isNotBlank();
                                }),
                        new WebScenario<>("Verifica impostazioni di delega",
                                page -> {},
                                page -> {
                                    EServiceGeneralInfoPanel panel = page.generalInfoPanel();
                                    Assertions.assertThat(panel.consumerDelegation().read()).as(EServiceGeneralInfoPanel.LABEL_CONSUMER_DELEGATION).isNotBlank();
                                    Assertions.assertThat(panel.delegatedDataAccess().read()).as(EServiceGeneralInfoPanel.LABEL_DELEGATED_DATA_ACCESS).isNotBlank();
                                }),
                        new WebScenario<>("Verifica sezione Informazioni versione",
                                page -> {},
                                page -> {
                                    EServiceGeneralInfoPanel panel = page.generalInfoPanel();
                                    Assertions.assertThat(panel.versionInfoTitle().read()).as("Titolo Informazioni versione").isEqualTo(EServiceGeneralInfoPanel.SECTION_VERSION_INFO);
                                    Assertions.assertThat(panel.agreementApproval().read()).as("Approvazione delle richieste").isNotBlank();
                                    Assertions.assertThat(panel.publicationDate().read()).as("Data di pubblicazione").matches("\\d{2}/\\d{2}/\\d{4}");
                                }),
                        new WebScenario<>("Verifica sezione Link utili",
                                page -> {},
                                page -> {
                                    EServiceGeneralInfoPanel panel = page.generalInfoPanel();
                                    Assertions.assertThat(panel.usefulLinksTitle().read()).as("Titolo Link utili").isEqualTo(EServiceGeneralInfoPanel.SECTION_USEFUL_LINKS);
                                    Assertions.assertThat(panel.usefulLinks()).as("Link utili").hasSize(2);
                                })
                ));
    }

    @TestFactory
    Stream<DynamicTest> checkEntryRequirementsTabWithoutAttributesOnCatalog() {
        EService eService = publishDetailEService();

        return asPortalUser()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica soglie di chiamate API nella tab Requisiti di accesso",
                                EServiceDetailPage::openEntryRequirementsTab,
                                page -> {
                                    EServiceEntryRequirementsPanel panel = page.entryRequirementsPanel();
                                    Assertions.assertThat(panel.thresholdsAndAttributesTitle().read()).as("Titolo della sezione")
                                            .isEqualToIgnoringCase(EServiceEntryRequirementsPanel.SECTION_THRESHOLDS_AND_ATTRIBUTES);
                                    Assertions.assertThat(panel.description().read()).as("Descrizione della sezione")
                                            .isEqualTo(EServiceEntryRequirementsPanel.SECTION_DESCRIPTION);
                                    Assertions.assertThat(panel.apiCallsThresholdTitle().read()).as("Titolo soglie API")
                                            .isEqualTo(EServiceEntryRequirementsPanel.SUBSECTION_API_THRESHOLDS);
                                    assertLabelEqualsTo(panel.consumerDailyThreshold(), String.valueOf(DETAIL_CONSUMER_THRESHOLD));
                                    assertLabelEqualsTo(panel.totalDailyThreshold(), String.valueOf(DETAIL_TOTAL_THRESHOLD));
                                    Assertions.assertThat(panel.customApiCallsThresholdTitle().exists()).as("Sezione soglie personalizzate").isFalse();
                                }),
                        new WebScenario<>("Verifica assenza di attributi richiesti nella tab Requisiti di accesso",
                                EServiceDetailPage::openEntryRequirementsTab,
                                page -> {
                                    EServiceEntryRequirementsPanel panel = page.entryRequirementsPanel();
                                    Assertions.assertThat(panel.attributesTitle().read()).as("Titolo attributi")
                                            .isEqualTo(EServiceEntryRequirementsPanel.SUBSECTION_ATTRIBUTES);
                                    Assertions.assertThat(panel.noAttributesMessage().read()).as("Messaggio nessun attributo")
                                            .isEqualTo(EServiceEntryRequirementsPanel.NO_ATTRIBUTES_MESSAGE);
                                })
                ));
    }

    @TestFactory
    Stream<DynamicTest> checkTechnicalSpecsTabOnCatalog() {
        EService eService = publishDetailEService();
        // Il bottone riporta il nome del file di interfaccia caricato (prettyName, mostrato senza estensione)
        String expectedInterfaceName = eService.getActiveDescriptor().getInterfaceDocument()
                .getPrettyName().replaceFirst("\\.[^.]+$", "");

        return asPortalUser()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica file di interfaccia e relativo checksum",
                                EServiceDetailPage::openTechnicalSpecsTab,
                                page -> {
                                    EServiceTechnicalSpecsPanel panel = page.technicalSpecsPanel();
                                    Assertions.assertThat(panel.technicalSpecsTitle().read()).as("Titolo Specifiche tecniche").isEqualTo(EServiceTechnicalSpecsPanel.SECTION_TECHNICAL_SPECS);
                                    Assertions.assertThat(panel.interfaceTitle().read()).as("Titolo Interfaccia").isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_INTERFACE);
                                    Assertions.assertThat(panel.interfaceFileButton().read()).as("File di interfaccia").contains(expectedInterfaceName);
                                    Assertions.assertThat(panel.interfaceChecksum().read().trim()).as("Checksum dell’interfaccia").matches(EServiceTechnicalSpecsPanel.CHECKSUM_PATTERN);
                                }),
                        new WebScenario<>("Verifica impostazioni del voucher",
                                EServiceDetailPage::openTechnicalSpecsTab,
                                page -> {
                                    EServiceTechnicalSpecsPanel panel = page.technicalSpecsPanel();
                                    Assertions.assertThat(panel.voucherTitle().read()).as("Titolo voucher").isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_VOUCHER);
                                    Assertions.assertThat(panel.voucherLifespan().read()).as("Durata del voucher").isNotBlank();
                                    Assertions.assertThat(panel.audience().read()).as("Audience").isNotBlank();
                                }),
                        new WebScenario<>("Verifica altre specifiche tecniche",
                                EServiceDetailPage::openTechnicalSpecsTab,
                                page -> {
                                    EServiceTechnicalSpecsPanel panel = page.technicalSpecsPanel();
                                    Assertions.assertThat(panel.otherSpecsTitle().read()).as("Titolo altre specifiche").isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_OTHER_SPECS);
                                    Assertions.assertThat(panel.agreementApproval().read()).as("Approvazione delle richieste").isNotBlank();
                                    Assertions.assertThat(panel.dataExchangeType().read()).as("Tipologia scambio dati").isNotBlank();
                                    Assertions.assertThat(panel.eServiceType().read()).as("Tipologia e-service").isNotBlank();
                                    assertLabelEqualsTo(panel.technology(), eService.getTechnology().getValue());
                                }),
                        new WebScenario<>("Verifica sezione Documentazione tecnica",
                                EServiceDetailPage::openTechnicalSpecsTab,
                                page -> Assertions.assertThat(page.technicalSpecsPanel().technicalDocsTitle().read())
                                        .as("Titolo documentazione tecnica").isEqualTo(EServiceTechnicalSpecsPanel.SECTION_TECHNICAL_DOCS)),
                        new WebScenario<>("Verifica sezione Signal Hub",
                                EServiceDetailPage::openTechnicalSpecsTab,
                                page -> {
                                    EServiceTechnicalSpecsPanel panel = page.technicalSpecsPanel();
                                    Assertions.assertThat(panel.signalHubTitle().read()).as("Titolo Signal Hub").isEqualTo(EServiceTechnicalSpecsPanel.SECTION_SIGNAL_HUB);
                                    Assertions.assertThat(panel.signalHubLink().exists()).as("Link Signal Hub").isTrue();
                                    Assertions.assertThat(panel.signalHubAvailability().read()).as("Disponibilità Signal Hub").isNotBlank();
                                })
                ));
    }

    @TestFactory
    Stream<DynamicTest> checkPurposeTemplatesTabWithoutTemplatesOnCatalog() {
        EService eService = publishDetailEService();

        return asPortalUser()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica ricerca e filtri nella tab Template finalità",
                                EServiceDetailPage::openPurposeTemplatesTab,
                                page -> {
                                    EServicePurposeTemplatesPanel panel = page.purposeTemplatesPanel();
                                    Assertions.assertThat(panel.title().read()).as("Titolo").isEqualTo(EServicePurposeTemplatesPanel.TITLE);
                                    Assertions.assertThat(panel.description().read()).as("Descrizione").isEqualTo(EServicePurposeTemplatesPanel.DESCRIPTION);
                                    Assertions.assertThat(panel.searchByName().getLabelText()).as("Etichetta ricerca per nome").isEqualTo(EServicePurposeTemplatesPanel.SEARCH_BY_NAME_LABEL);
                                    Assertions.assertThat(panel.searchByCreator().getLabelText()).as("Etichetta ricerca per creatore").isEqualTo(EServicePurposeTemplatesPanel.SEARCH_BY_CREATOR_LABEL);
                                    Assertions.assertThat(panel.searchButton().read()).as("Bottone Cerca").isEqualTo(EServicePurposeTemplatesPanel.BTN_SEARCH);
                                    Assertions.assertThat(panel.filtersButton().read()).as("Bottone Filtri avanzati").isEqualTo(EServicePurposeTemplatesPanel.BTN_ADVANCED_FILTERS);
                                }),
                        new WebScenario<>("Verifica stato vuoto senza template finalità",
                                EServiceDetailPage::openPurposeTemplatesTab,
                                page -> {
                                    EServicePurposeTemplatesPanel panel = page.purposeTemplatesPanel();
                                    Assertions.assertThat(panel.resultsCounterLabel().read()).as("Contatore dei risultati").matches(EServicePurposeTemplatesPanel.RESULTS_COUNTER_PATTERN);
                                    Assertions.assertThat(panel.totalResults()).as("Totale risultati").isZero();
                                    Assertions.assertThat(panel.emptyStateTitle().read()).as("Titolo dello stato vuoto").isEqualTo(EServicePurposeTemplatesPanel.EMPTY_STATE_TITLE);
                                    Assertions.assertThat(panel.emptyStateDescription().read()).as("Descrizione dello stato vuoto").isEqualTo(EServicePurposeTemplatesPanel.EMPTY_STATE_DESCRIPTION);
                                })
                ));
    }

    @TestFactory
    Stream<DynamicTest> checkPurposeTemplatesTabWithLinkedTemplateOnCatalog() {
        EService eService = publishDetailEService();
        interopJourney.withConsumer(Tenant.PAGO_PA)
                .createPurposeTemplate(Tenant.PAGO_PA, PurposeTemplateState.PUBLISHED)
                .linkEServiceToPurposeTemplate(eService);
        PurposeTemplate purposeTemplate = entityStore.getLastOrThrow(PurposeTemplate.class);

        return asPortalUser()
                .on(EServiceDetailPage.class, activeVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica intestazioni della tabella dei template finalità",
                                EServiceDetailPage::openPurposeTemplatesTab,
                                page -> {
                                    EServicePurposeTemplatesPanel panel = page.purposeTemplatesPanel();
                                    // La tabella compare a caricamento finito: si attende la prima riga
                                    panel.firstTemplateRow().name().read();
                                    Assertions.assertThat(panel.tableHeaders())
                                            .extracting(header -> header.read().trim())
                                            .as("Intestazioni della tabella")
                                            .containsSubsequence(EServicePurposeTemplatesPanel.COLUMN_TEMPLATE_NAME,
                                                    EServicePurposeTemplatesPanel.COLUMN_CREATOR,
                                                    EServicePurposeTemplatesPanel.COLUMN_TARGET);
                                }),
                        new WebScenario<>("Verifica template finalità collegato all’e-service",
                                EServiceDetailPage::openPurposeTemplatesTab,
                                page -> {
                                    EServicePurposeTemplatesPanel panel = page.purposeTemplatesPanel();
                                    // Il contatore esiste subito con "0" durante il caricamento: si attende la prima riga
                                    panel.firstTemplateRow().name().read();
                                    Assertions.assertThat(panel.totalResults()).as("Totale risultati").isEqualTo(1);
                                    List<EServicePurposeTemplatesPanel.TemplateRow> rows = panel.templateRows();
                                    Assertions.assertThat(rows).as("Template finalità collegati").hasSize(1);
                                    Assertions.assertThat(rows.get(0).name().read().trim()).as("Nome del template")
                                            .isEqualTo(purposeTemplate.getTitle());
                                    Assertions.assertThat(rows.get(0).creator().read()).as("Creatore del template")
                                            .contains(Tenant.PAGO_PA.getName());
                                    Assertions.assertThat(rows.get(0).goToTemplateButton().exists())
                                            .as("Bottone 'Vai al template'").isTrue();
                                }),
                        new WebScenario<>("Verifica apertura del drawer Filtri avanzati dei template finalità",
                                page -> {
                                    page.openPurposeTemplatesTab();
                                    page.purposeTemplatesPanel().filtersButton().click();
                                },
                                page -> {
                                    EServicePurposeTemplatesFiltersDrawer drawer = page.purposeTemplatesFiltersDrawer();
                                    drawer.title().readAndAssert(EServicePurposeTemplatesFiltersDrawer.TITLE);
                                    drawer.description().readAndAssert(EServicePurposeTemplatesFiltersDrawer.DESCRIPTION);
                                    drawer.targetTenantTitle().readAndAssert(EServicePurposeTemplatesFiltersDrawer.SECTION_TARGET_TENANT);
                                    drawer.removeFiltersButton().readAndAssert(EServicePurposeTemplatesFiltersDrawer.BTN_REMOVE_FILTERS);
                                    drawer.applyFiltersButton().readAndAssert(EServicePurposeTemplatesFiltersDrawer.BTN_APPLY_FILTERS);
                                }),
                        new WebScenario<>("Verifica numero di filtri attivi sul bottone Filtri avanzati",
                                page -> {
                                    page.openPurposeTemplatesTab();
                                    page.purposeTemplatesPanel().filtersButton().click();
                                    page.purposeTemplatesFiltersDrawer().applyFirstTargetTenantFilter();
                                },
                                page -> Assertions.assertThat(page.purposeTemplatesPanel().filtersBadge().read().trim())
                                        .as("Badge Filtri avanzati")
                                        .isEqualTo("1")),
                        // Filtro attivo senza risultati: il template ha come destinatari i privati
                        // (creato per PagoPA, GSP), quindi il filtro "Pubbliche amministrazioni" lo esclude.
                        new WebScenario<>("Verifica stato vuoto quando il filtro destinatario esclude tutti i template",
                                page -> {
                                    page.openPurposeTemplatesTab();
                                    page.purposeTemplatesPanel().filtersButton().click();
                                    page.purposeTemplatesFiltersDrawer()
                                            .applyTargetTenantFilter(EServicePurposeTemplatesFiltersDrawer.TARGET_TENANT_PA);
                                },
                                page -> {
                                    EServicePurposeTemplatesPanel panel = page.purposeTemplatesPanel();
                                    panel.emptyStateTitle().readAndAssert(EServicePurposeTemplatesPanel.EMPTY_STATE_TITLE);
                                    Assertions.assertThat(panel.emptyStateDescription().read())
                                            .as("Descrizione dello stato vuoto")
                                            .contains(EServicePurposeTemplatesPanel.EMPTY_STATE_DESCRIPTION);
                                })
                ));
    }

    private EService publishDetailEService() {
        interopJourney
                .withProducer(DETAIL_PRODUCER, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(DETAIL_CONSUMER_THRESHOLD, DETAIL_TOTAL_THRESHOLD),
                        EServiceDescriptorState.PUBLISHED);
        return entityStore.getLastOrThrow(EService.class);
    }

    private WebContractStages.UserStage asPortalUser() {
        return webContractValidator.as(User.getTenantAdmin(DETAIL_PORTAL_USER), DETAIL_PORTAL_USER);
    }

    /**
     * Parametri di path del dettaglio della versione attiva.
     */
    private static String[] activeVersionPath(EService eService) {
        return new String[]{eService.getId().toString(), eService.getActiveDescriptor().getId().toString()};
    }

    private void assertLabelEqualsTo(
            Label label,
            String expectedValue
    ) {
        Assertions.assertThat(label.read())
                .as("Valore dell’etichetta")
                .contains(expectedValue);
    }
}
