package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Label;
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

        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should see the version header with number and state",
                        page -> {},
                        page -> {
                            Assertions.assertThat(page.pageTitle().read()).as("Page title").contains(eService.getName());
                            Assertions.assertThat(page.versionTitle().read()).as("Version title").isEqualTo(EServiceDetailPage.VERSION_TITLE);
                            Assertions.assertThat(page.versionButton().read()).as("Version number").isEqualTo("1");
                            Assertions.assertThat(page.versionStateChip().text().read()).as("Version state").isEqualTo("attiva");
                        }),
                new WebScenario<>("Should see the four tabs with general info selected by default",
                        page -> {},
                        page -> {
                            Assertions.assertThat(page.generalInfoTab().read()).as("General info tab").isEqualTo(EServiceDetailPage.TAB_GENERAL_INFO);
                            Assertions.assertThat(page.entryRequirementsTab().read()).as("Entry requirements tab").isEqualTo(EServiceDetailPage.TAB_ENTRY_REQUIREMENTS);
                            Assertions.assertThat(page.technicalSpecsTab().read()).as("Technical specs tab").isEqualTo(EServiceDetailPage.TAB_TECHNICAL_SPECS);
                            Assertions.assertThat(page.purposeTemplatesTab().read()).as("Purpose templates tab").isEqualTo(EServiceDetailPage.TAB_PURPOSE_TEMPLATES);
                            Assertions.assertThat(page.generalInfoTab().isActive()).as("General info tab selected by default").isTrue();
                        }),
                new WebScenario<>("Should see the e-service info section",
                        page -> {},
                        page -> {
                            EServiceGeneralInfoPanel panel = page.generalInfoPanel();
                            Assertions.assertThat(panel.eServiceInfoTitle().read()).as("E-service info title").isEqualTo(EServiceGeneralInfoPanel.SECTION_ESERVICE_INFO);
                            assertLabelEqualsTo(panel.eServiceName(), eService.getName());
                            assertLabelEqualsTo(panel.provider(), DETAIL_PRODUCER.getName());
                            Assertions.assertThat(panel.eServiceDescription().read()).as("E-service description").isNotBlank();
                            Assertions.assertThat(panel.dataExchangeType().read()).as("Data exchange type").isNotBlank();
                            Assertions.assertThat(panel.eServiceType().read()).as("E-service type").isNotBlank();
                            Assertions.assertThat(panel.personalData().read()).as("Personal data").isNotBlank();
                        }),
                new WebScenario<>("Should see the delegation settings",
                        page -> {},
                        page -> {
                            EServiceGeneralInfoPanel panel = page.generalInfoPanel();
                            Assertions.assertThat(panel.consumerDelegation().read()).as(EServiceGeneralInfoPanel.LABEL_CONSUMER_DELEGATION).isNotBlank();
                            Assertions.assertThat(panel.delegatedDataAccess().read()).as(EServiceGeneralInfoPanel.LABEL_DELEGATED_DATA_ACCESS).isNotBlank();
                        }),
                new WebScenario<>("Should see the version info section",
                        page -> {},
                        page -> {
                            EServiceGeneralInfoPanel panel = page.generalInfoPanel();
                            Assertions.assertThat(panel.versionInfoTitle().read()).as("Version info title").isEqualTo(EServiceGeneralInfoPanel.SECTION_VERSION_INFO);
                            Assertions.assertThat(panel.agreementApproval().read()).as("Agreement approval").isNotBlank();
                            Assertions.assertThat(panel.publicationDate().read()).as("Publication date").matches("\\d{2}/\\d{2}/\\d{4}");
                        }),
                new WebScenario<>("Should see the useful links section",
                        page -> {},
                        page -> {
                            EServiceGeneralInfoPanel panel = page.generalInfoPanel();
                            Assertions.assertThat(panel.usefulLinksTitle().read()).as("Useful links title").isEqualTo(EServiceGeneralInfoPanel.SECTION_USEFUL_LINKS);
                            Assertions.assertThat(panel.usefulLinks()).as("Useful links").hasSize(2);
                        })
        ));
    }

    @TestFactory
    Stream<DynamicTest> checkEntryRequirementsTabWithoutAttributesOnCatalog() {
        EService eService = publishDetailEService();

        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should see the API calls thresholds in the entry requirements tab",
                        EServiceDetailPage::openEntryRequirementsTab,
                        page -> {
                            EServiceEntryRequirementsPanel panel = page.entryRequirementsPanel();
                            Assertions.assertThat(panel.thresholdsAndAttributesTitle().read()).as("Section title")
                                    .isEqualToIgnoringCase(EServiceEntryRequirementsPanel.SECTION_THRESHOLDS_AND_ATTRIBUTES);
                            Assertions.assertThat(panel.description().read()).as("Section description")
                                    .isEqualTo(EServiceEntryRequirementsPanel.SECTION_DESCRIPTION);
                            Assertions.assertThat(panel.apiCallsThresholdTitle().read()).as("API thresholds title")
                                    .isEqualTo(EServiceEntryRequirementsPanel.SUBSECTION_API_THRESHOLDS);
                            assertLabelEqualsTo(panel.consumerDailyThreshold(), String.valueOf(DETAIL_CONSUMER_THRESHOLD));
                            assertLabelEqualsTo(panel.totalDailyThreshold(), String.valueOf(DETAIL_TOTAL_THRESHOLD));
                            Assertions.assertThat(panel.customApiCallsThresholdTitle().exists()).as("Custom thresholds section").isFalse();
                        }),
                new WebScenario<>("Should see no required attributes in the entry requirements tab",
                        EServiceDetailPage::openEntryRequirementsTab,
                        page -> {
                            EServiceEntryRequirementsPanel panel = page.entryRequirementsPanel();
                            Assertions.assertThat(panel.attributesTitle().read()).as("Attributes title")
                                    .isEqualTo(EServiceEntryRequirementsPanel.SUBSECTION_ATTRIBUTES);
                            Assertions.assertThat(panel.noAttributesMessage().read()).as("No attributes message")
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

        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should see the interface file and its checksum",
                        EServiceDetailPage::openTechnicalSpecsTab,
                        page -> {
                            EServiceTechnicalSpecsPanel panel = page.technicalSpecsPanel();
                            Assertions.assertThat(panel.technicalSpecsTitle().read()).as("Technical specs title").isEqualTo(EServiceTechnicalSpecsPanel.SECTION_TECHNICAL_SPECS);
                            Assertions.assertThat(panel.interfaceTitle().read()).as("Interface title").isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_INTERFACE);
                            Assertions.assertThat(panel.interfaceFileButton().read()).as("Interface file").contains(expectedInterfaceName);
                            Assertions.assertThat(panel.interfaceChecksum().read().trim()).as("Interface checksum").matches(EServiceTechnicalSpecsPanel.CHECKSUM_PATTERN);
                        }),
                new WebScenario<>("Should see the voucher settings",
                        EServiceDetailPage::openTechnicalSpecsTab,
                        page -> {
                            EServiceTechnicalSpecsPanel panel = page.technicalSpecsPanel();
                            Assertions.assertThat(panel.voucherTitle().read()).as("Voucher title").isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_VOUCHER);
                            Assertions.assertThat(panel.voucherLifespan().read()).as("Voucher lifespan").isNotBlank();
                            Assertions.assertThat(panel.audience().read()).as("Audience").isNotBlank();
                        }),
                new WebScenario<>("Should see the other technical specs",
                        EServiceDetailPage::openTechnicalSpecsTab,
                        page -> {
                            EServiceTechnicalSpecsPanel panel = page.technicalSpecsPanel();
                            Assertions.assertThat(panel.otherSpecsTitle().read()).as("Other specs title").isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_OTHER_SPECS);
                            Assertions.assertThat(panel.agreementApproval().read()).as("Agreement approval").isNotBlank();
                            Assertions.assertThat(panel.dataExchangeType().read()).as("Data exchange type").isNotBlank();
                            Assertions.assertThat(panel.eServiceType().read()).as("E-service type").isNotBlank();
                            assertLabelEqualsTo(panel.technology(), eService.getTechnology().getValue());
                        }),
                new WebScenario<>("Should see the technical documentation section",
                        EServiceDetailPage::openTechnicalSpecsTab,
                        page -> Assertions.assertThat(page.technicalSpecsPanel().technicalDocsTitle().read())
                                .as("Technical docs title").isEqualTo(EServiceTechnicalSpecsPanel.SECTION_TECHNICAL_DOCS)),
                new WebScenario<>("Should see the Signal Hub section",
                        EServiceDetailPage::openTechnicalSpecsTab,
                        page -> {
                            EServiceTechnicalSpecsPanel panel = page.technicalSpecsPanel();
                            Assertions.assertThat(panel.signalHubTitle().read()).as("Signal Hub title").isEqualTo(EServiceTechnicalSpecsPanel.SECTION_SIGNAL_HUB);
                            Assertions.assertThat(panel.signalHubLink().exists()).as("Signal Hub link").isTrue();
                            Assertions.assertThat(panel.signalHubAvailability().read()).as("Signal Hub availability").isNotBlank();
                        })
        ));
    }

    @TestFactory
    Stream<DynamicTest> checkPurposeTemplatesTabWithoutTemplatesOnCatalog() {
        EService eService = publishDetailEService();

        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should see search and filters in the purpose templates tab",
                        EServiceDetailPage::openPurposeTemplatesTab,
                        page -> {
                            EServicePurposeTemplatesPanel panel = page.purposeTemplatesPanel();
                            Assertions.assertThat(panel.title().read()).as("Title").isEqualTo(EServicePurposeTemplatesPanel.TITLE);
                            Assertions.assertThat(panel.description().read()).as("Description").isEqualTo(EServicePurposeTemplatesPanel.DESCRIPTION);
                            Assertions.assertThat(panel.searchByName().getLabelText()).as("Search by name label").isEqualTo(EServicePurposeTemplatesPanel.SEARCH_BY_NAME_LABEL);
                            Assertions.assertThat(panel.searchByCreator().getLabelText()).as("Search by creator label").isEqualTo(EServicePurposeTemplatesPanel.SEARCH_BY_CREATOR_LABEL);
                            Assertions.assertThat(panel.searchButton().read()).as("Search button").isEqualTo(EServicePurposeTemplatesPanel.BTN_SEARCH);
                            Assertions.assertThat(panel.filtersButton().read()).as("Advanced filters button").isEqualTo(EServicePurposeTemplatesPanel.BTN_ADVANCED_FILTERS);
                        }),
                new WebScenario<>("Should see the empty state when the e-service has no purpose templates",
                        EServiceDetailPage::openPurposeTemplatesTab,
                        page -> {
                            EServicePurposeTemplatesPanel panel = page.purposeTemplatesPanel();
                            Assertions.assertThat(panel.resultsCounterLabel().read()).as("Results counter").matches(EServicePurposeTemplatesPanel.RESULTS_COUNTER_PATTERN);
                            Assertions.assertThat(panel.totalResults()).as("Total results").isZero();
                            Assertions.assertThat(panel.emptyStateTitle().read()).as("Empty state title").isEqualTo(EServicePurposeTemplatesPanel.EMPTY_STATE_TITLE);
                            Assertions.assertThat(panel.emptyStateDescription().read()).as("Empty state description").isEqualTo(EServicePurposeTemplatesPanel.EMPTY_STATE_DESCRIPTION);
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

        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should show the purpose templates table headers",
                        EServiceDetailPage::openPurposeTemplatesTab,
                        page -> {
                            EServicePurposeTemplatesPanel panel = page.purposeTemplatesPanel();
                            // La tabella compare a caricamento finito: si attende la prima riga
                            panel.firstTemplateRow().name().read();
                            Assertions.assertThat(panel.tableHeaders())
                                    .extracting(header -> header.read().trim())
                                    .as("Table headers")
                                    .containsSubsequence(EServicePurposeTemplatesPanel.COLUMN_TEMPLATE_NAME,
                                            EServicePurposeTemplatesPanel.COLUMN_CREATOR,
                                            EServicePurposeTemplatesPanel.COLUMN_TARGET);
                        }),
                new WebScenario<>("Should list the purpose template linked to the e-service",
                        EServiceDetailPage::openPurposeTemplatesTab,
                        page -> {
                            EServicePurposeTemplatesPanel panel = page.purposeTemplatesPanel();
                            // Il contatore esiste subito con "0" durante il caricamento: si attende la prima riga
                            panel.firstTemplateRow().name().read();
                            Assertions.assertThat(panel.totalResults()).as("Total results").isEqualTo(1);
                            List<EServicePurposeTemplatesPanel.TemplateRow> rows = panel.templateRows();
                            Assertions.assertThat(rows).as("Linked purpose templates").hasSize(1);
                            Assertions.assertThat(rows.get(0).name().read().trim()).as("Template name")
                                    .isEqualTo(purposeTemplate.getTitle());
                            Assertions.assertThat(rows.get(0).creator().read()).as("Template creator")
                                    .contains(Tenant.PAGO_PA.getName());
                            Assertions.assertThat(rows.get(0).goToTemplateButton().exists())
                                    .as("'Vai al template' button").isTrue();
                        }),
                new WebScenario<>("Should open the purpose templates advanced filters drawer",
                        page -> {
                            page.openPurposeTemplatesTab();
                            page.purposeTemplatesPanel().filtersButton().click();
                        },
                        page -> {
                            EServicePurposeTemplatesFiltersDrawer drawer = page.purposeTemplatesFiltersDrawer();
                            drawer.title().readAndAssert(EServicePurposeTemplatesFiltersDrawer.TITLE);
                            drawer.description().readAndAssert(EServicePurposeTemplatesFiltersDrawer.DESCRIPTION);
                            // Testo del Figma ("Ente destinatario"): oggi la UI mostra "Destinatario" → difetto da segnalare
                            drawer.targetTenantTitle().readAndAssert(EServicePurposeTemplatesFiltersDrawer.SECTION_TARGET_TENANT);
                            drawer.removeFiltersButton().readAndAssert(EServicePurposeTemplatesFiltersDrawer.BTN_REMOVE_FILTERS);
                            drawer.applyFiltersButton().readAndAssert(EServicePurposeTemplatesFiltersDrawer.BTN_APPLY_FILTERS);
                        }),
                new WebScenario<>("Should show the active filters count on the advanced filters button",
                        page -> {
                            page.openPurposeTemplatesTab();
                            page.purposeTemplatesPanel().filtersButton().click();
                            page.purposeTemplatesFiltersDrawer().applyFirstTargetTenantFilter();
                        },
                        page -> Assertions.assertThat(page.purposeTemplatesPanel().filtersBadge().read().trim())
                                .as("Advanced filters badge")
                                .isEqualTo("1")),
                // Figma p35: filtro attivo senza risultati. Il template ha come destinatari i privati
                // (creato per PagoPA, GSP), quindi il filtro "Pubbliche amministrazioni" lo esclude.
                new WebScenario<>("Should show the empty state when the target tenant filter excludes every template",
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
                                    .as("Empty state description")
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

    private Stream<DynamicTest> onCatalogDetail(EService eService, Stream<WebScenario<EServiceDetailPage>> scenarios) {
        return webContractValidator
                .as(User.getTenantAdmin(DETAIL_PORTAL_USER), DETAIL_PORTAL_USER)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(scenarios);
    }

    private void assertLabelEqualsTo(
            Label label,
            String expectedValue
    ) {
        Assertions.assertThat(label.read())
                .as("Label value")
                .contains(expectedValue);
    }
}
