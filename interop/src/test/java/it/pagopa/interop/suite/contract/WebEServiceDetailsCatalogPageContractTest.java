package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.attribute.domain.Attribute;
import it.pagopa.interop.common.attribute.domain.Attributes;
import it.pagopa.interop.common.delegation.domain.Delegation;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.application.command.EServiceCreationCommand;
import it.pagopa.interop.common.eservice.application.command.UpdateEServiceDescriptorCommand;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplate;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplateState;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServicePurposeTemplatesFiltersDrawer;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceEntryRequirementsPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceGeneralInfoPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServicePurposeTemplatesPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceTechnicalSpecsPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceDetailPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebEServiceDetailsCatalogPageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private final EntityStore entityStore;

    @Getter
    @Setter
    @AllArgsConstructor
    public class CustomThresholdTestParams {
        private boolean eServiceAsyncExchange;
        private boolean certifiedAttributeToConsumer;
        private boolean certifiedAttributeToDelegator;
        private boolean customThresholdToCertifiedAttributeForConsumer;
        private boolean customThresholdToCertifiedAttributeForDelegator;
        private boolean shouldSeeCustomThresholds;
        private boolean isProducerThePortalUser;
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog1() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                true,
                false,
                true,
                false,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog2() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                true,
                false,
                true,
                false,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog3() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                false,
                false,
                false,
                false,
                false,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog4() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                false,
                false,
                false,
                false,
                false,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog5() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                true,
                false,
                false,
                false,
                false,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog6() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                true,
                false,
                false,
                false,
                false,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog7() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                true,
                true,
                true,
                true,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForOtherTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog8() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                true,
                true,
                true,
                true,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForOtherTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog9() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                true,
                false,
                true,
                false,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForOtherTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog10() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                true,
                false,
                true,
                false,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForOtherTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog11() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                true,
                false,
                true,
                false,
                false,
                true
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog12() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                true,
                false,
                true,
                false,
                false,
                true
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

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

    //----------SEZIONI MAPPATE DA FIGMA (senza HTML): stato prodotto dal test, uno scenario per casistica----------

    @TestFactory
    Stream<DynamicTest> checkEntryRequirementsTabWithCertifiedAttributesOnCatalog() {
        Attribute first = interopJourney.withProducer(DETAIL_PRODUCER, UserRole.ADMIN)
                .createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
        Attribute second = interopJourney.withProducer(DETAIL_PRODUCER, UserRole.ADMIN)
                .createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");

        UpdateEServiceDescriptorCommand updateCommand =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(DETAIL_CONSUMER_THRESHOLD, DETAIL_TOTAL_THRESHOLD);
        // Un solo gruppo con due attributi certificati: basta possederne uno (OR)
        updateCommand.attributes(Attributes.builder().certified(List.of(first, second)).build());
        interopJourney
                .withProducer(DETAIL_PRODUCER, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(updateCommand, EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should see the certified attributes section",
                        EServiceDetailPage::openEntryRequirementsTab,
                        page -> {
                            EServiceEntryRequirementsPanel panel = page.entryRequirementsPanel();
                            Assertions.assertThat(panel.certifiedAttributesTitle().read().trim()).as("Certified attributes title")
                                    .isEqualToIgnoringCase(EServiceEntryRequirementsPanel.SUBSECTION_CERTIFIED_ATTRIBUTES);
                            Assertions.assertThat(panel.certifiedAttributesDescription().read()).as("Certified attributes description")
                                    .isEqualTo(EServiceEntryRequirementsPanel.CERTIFIED_ATTRIBUTES_DESCRIPTION);
                        }),
                new WebScenario<>("Should see one certified requirement with both attributes in OR",
                        EServiceDetailPage::openEntryRequirementsTab,
                        page -> {
                            List<Label> requirements = page.entryRequirementsPanel().certifiedRequirementCards();
                            Assertions.assertThat(requirements).as("Certified requirements").hasSize(1);
                            Assertions.assertThat(requirements.get(0).read())
                                    .as("Requirement content")
                                    .contains(EServiceEntryRequirementsPanel.REQUIREMENT_PREFIX + " 1")
                                    .contains(EServiceEntryRequirementsPanel.REQUIREMENT_HINT_FRAGMENT)
                                    .contains(first.getName(), second.getName())
                                    .containsIgnoringCase(EServiceEntryRequirementsPanel.OR_SEPARATOR);
                        }),
                new WebScenario<>("Should see no required verified attributes",
                        EServiceDetailPage::openEntryRequirementsTab,
                        page -> Assertions.assertThat(page.entryRequirementsPanel().noVerifiedAttributesMessage().read())
                                .as("No verified attributes")
                                .isEqualTo(EServiceEntryRequirementsPanel.NO_VERIFIED_ATTRIBUTES_MESSAGE)),
                new WebScenario<>("Should see no required declared attributes",
                        EServiceDetailPage::openEntryRequirementsTab,
                        page -> Assertions.assertThat(page.entryRequirementsPanel().noDeclaredAttributesMessage().read())
                                .as("No declared attributes")
                                .isEqualTo(EServiceEntryRequirementsPanel.NO_DECLARED_ATTRIBUTES_MESSAGE))
        ));
    }

    /**
     * Richiesta di fruizione per un fruitore che soddisfa i requisiti (nessun attributo richiesto).
     */
    @TestFactory
    Stream<DynamicTest> checkAgreementRequestAvailableOnCatalog() {
        EService eService = publishDetailEService();

        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should be able to request the agreement when requirements are met",
                        page -> {},
                        page -> Assertions.assertThat(page.agreementButton().isDisabled())
                                .as("'Richiedi fruizione' abilitato").isFalse()),
                new WebScenario<>("Should not see the missing attributes alert when requirements are met",
                        page -> {},
                        page -> Assertions.assertThat(page.missingAttributesAlert().exists())
                                .as("Alert attributi mancanti").isFalse())
        ));
    }

    /**
     * Richiesta di fruizione per un fruitore privo dell'attributo certificato richiesto (error path prodotto dal test):
     * l'attributo è creato e richiesto dall'e-service ma non assegnato a DETAIL_PORTAL_USER.
     */
    @TestFactory
    Stream<DynamicTest> checkAgreementRequestWithMissingAttributesOnCatalog() {
        Attribute required = interopJourney.withProducer(DETAIL_PRODUCER, UserRole.ADMIN)
                .createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
        UpdateEServiceDescriptorCommand updateCommand =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(DETAIL_CONSUMER_THRESHOLD, DETAIL_TOTAL_THRESHOLD);
        updateCommand.attributes(Attributes.builder().certified(List.of(required)).build());
        interopJourney
                .withProducer(DETAIL_PRODUCER, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(updateCommand, EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should see the missing attributes alert",
                        page -> {},
                        page -> Assertions.assertThat(page.missingAttributesAlert().read())
                                .as("Alert attributi mancanti")
                                .contains(EServiceDetailPage.MISSING_ATTRIBUTES_FRAGMENT)),
                new WebScenario<>("Should not be able to request the agreement without the required attributes",
                        page -> {},
                        page -> Assertions.assertThat(page.agreementButton().isDisabled())
                                .as("'Richiedi fruizione' disabilitato").isTrue()),
                new WebScenario<>("Should open the entry requirements tab from the missing attributes alert",
                        page -> page.missingAttributesLink().click(),
                        page -> Assertions.assertThat(page.entryRequirementsTab().isActive())
                                .as("Tab 'Requisiti di accesso' attiva").isTrue())
        ));
    }

    /**
     * Versione 1 superata dalla versione 2: un accordo attivo di un altro fruitore sulla v1
     * fa sì che alla pubblicazione della v2 la v1 resti consultabile come "obsoleta" invece di essere archiviata.
     */
    @TestFactory
    Stream<DynamicTest> checkDeprecatedVersionOnCatalog() {
        EService published = publishDetailEService();
        interopJourney.withConsumer(Tenant.PAGO_PA, UserRole.ADMIN).linkAgreement(published, AgreementState.ACTIVE);
        interopJourney.withProducer(DETAIL_PRODUCER, UserRole.ADMIN).addDescriptor(published, EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);
        String firstVersionId = eService.getDescriptorOrThrow(1).getId().toString();

        return webContractValidator
                .as(User.getTenantAdmin(DETAIL_PORTAL_USER), DETAIL_PORTAL_USER)
                .on(EServiceDetailPage.class, eService.getId().toString(), firstVersionId)
                .tests(Stream.of(
                        new WebScenario<>("Should see the deprecated state on a superseded version",
                                page -> {},
                                page -> {
                                    Assertions.assertThat(page.versionButton().read().trim()).as("Version number").isEqualTo("1");
                                    Assertions.assertThat(page.versionStateChip().text().read()).as("Version state")
                                            .contains(EServiceDetailPage.VERSION_STATE_DEPRECATED);
                                }),
                        new WebScenario<>("Should see the link to the latest version on a superseded version",
                                page -> {},
                                page -> page.seeLatestVersionLink().readAndAssert(EServiceDetailPage.SEE_LATEST_VERSION)),
                        new WebScenario<>("Should open the latest version from the link",
                                page -> page.seeLatestVersionLink().click(),
                                page -> Assertions.assertThat(page.versionButton().read().trim()).as("Version number").isEqualTo("2"))
                ));
    }

    @TestFactory
    Stream<DynamicTest> checkSuspendedVersionOnCatalog() {
        EService published = publishDetailEService();
        interopJourney.withProducer(DETAIL_PRODUCER, UserRole.ADMIN)
                .bringEServiceDescriptorToState(published, 1, EServiceDescriptorState.SUSPENDED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return onCatalogDetail(eService, Stream.of(
                new WebScenario<>("Should see the suspended state of the version",
                        page -> {},
                        page -> Assertions.assertThat(page.versionStateChip().text().read()).as("Version state")
                                .isEqualTo(EServiceDetailPage.VERSION_STATE_SUSPENDED))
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
                new WebScenario<>("Should list the purpose template linked to the e-service",
                        EServiceDetailPage::openPurposeTemplatesTab,
                        page -> {
                            EServicePurposeTemplatesPanel panel = page.purposeTemplatesPanel();
                            Assertions.assertThat(panel.totalResults()).as("Total results").isEqualTo(1);
                            Assertions.assertThat(panel.templateCards())
                                    .extracting(Label::read)
                                    .as("Linked purpose template")
                                    .hasSize(1)
                                    .allMatch(text -> text.contains(purposeTemplate.getTitle()));
                        }),
                new WebScenario<>("Should open the purpose templates advanced filters drawer",
                        page -> {
                            page.openPurposeTemplatesTab();
                            page.purposeTemplatesPanel().filtersButton().click();
                        },
                        page -> {
                            EServicePurposeTemplatesFiltersDrawer drawer = page.purposeTemplatesFiltersDrawer();
                            drawer.title().readAndAssert(EServicePurposeTemplatesFiltersDrawer.TITLE);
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
                        page -> Assertions.assertThat(page.purposeTemplatesPanel().filtersButton().read().trim())
                                .as("Advanced filters badge")
                                .matches(EServicePurposeTemplatesPanel.BTN_ADVANCED_FILTERS + "\\s*1")),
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

    private PreparedScenario prepareCustomThresholdsForYourTenant(CustomThresholdTestParams params) {
        int consumerThreshold = 20;
        int totalThreshold = 40;
        int customThresholdForYourTenant = 30;
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant consumer = Tenant.COMUNE_DI_POZZALLO;
        Tenant portalUser = (params.isProducerThePortalUser) ? producer : consumer;

        TenantRef consumerTenantRef = TenantRef.of(consumer.getOrganizationId());
        Attribute consumerAttribute = null;
        if (params.certifiedAttributeToConsumer) {
            consumerAttribute = interopJourney.withProducer(producer, UserRole.ADMIN)
                    .createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
        }

        EServiceCreationCommand eServiceCommand =
                eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(params.eServiceAsyncExchange);
        UpdateEServiceDescriptorCommand updateCommand =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(consumerThreshold, totalThreshold);

        List<Attribute> requirement = new ArrayList<>();
        if (params.customThresholdToCertifiedAttributeForConsumer) // Fruitore
            addAttributeWithCustomThresholdToAttributeRequirement(
                    Objects.requireNonNull(consumerAttribute, "Consumer attribute was not created"),
                    customThresholdForYourTenant, requirement);
        Attributes attributes = Attributes.builder().certified(requirement).build();
        updateCommand.attributes(attributes);

        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(eServiceCommand, EServiceDescriptorState.DRAFT)
                .updateDescriptor(updateCommand, EServiceDescriptorState.PUBLISHED);

        if (params.certifiedAttributeToConsumer)
            interopJourney.assignCertifiedAttribute(consumerTenantRef, consumerAttribute.getRef());

        EService eService = entityStore.getLastOrThrow(EService.class);
        return new PreparedScenario(
                portalUser,
                eService,
                new WebScenario<>(
                        "Should see correct values for thresholds and custom thresholds",
                        EServiceDetailPage::openEntryRequirementsTab,
                        page -> {
                            EServiceEntryRequirementsPanel panel = page.entryRequirementsPanel();
                            Assertions.assertThat(panel.thresholdsAndAttributesTitle().read()).as("Section title").isNotBlank();
                            Assertions.assertThat(panel.apiCallsThresholdTitle().read()).as("Subsection title").isNotBlank();
                            assertLabelEqualsTo(panel.consumerDailyThreshold(), String.valueOf(consumerThreshold));
                            assertLabelEqualsTo(panel.totalDailyThreshold(), String.valueOf(totalThreshold));
                            if (params.shouldSeeCustomThresholds) {
                                Assertions.assertThat(panel.customApiCallsThresholdTitle().read()).as("Subsection title").isNotBlank();
                                assertLabelEqualsTo(panel.yourTenantDailyThreshold(), String.valueOf(customThresholdForYourTenant));
                            } else {
                                Assertions.assertThat(panel.customApiCallsThresholdTitle().exists()).isFalse();
                                Assertions.assertThat(panel.yourTenantDailyThreshold().exists()).isFalse();
                                Assertions.assertThat(panel.otherTenantDailyThreshold().exists()).isFalse();
                            }
                        }
                ));
    }

    private PreparedScenario prepareCustomThresholdsForOtherTenant(CustomThresholdTestParams params) {
        int consumerThreshold = 20;
        int totalThreshold = 40;
        int customThresholdForDelegator = 35;
        int customThresholdForDelegatee = 30;
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant delegator = Tenant.COMUNE_DI_COMUN_NUOVO; // Fruitore delegante
        Tenant delegatee = Tenant.COMUNE_DI_POZZALLO;    // Fruitore delegato
        Tenant portalUser = (params.isProducerThePortalUser) ? producer : delegatee;

        TenantRef delegatorTenantRef = TenantRef.of(delegator.getOrganizationId());
        TenantRef delegateeTenantRef = TenantRef.of(delegatee.getOrganizationId());

        interopJourney.withProducer(producer, UserRole.ADMIN);
        Attribute delegatorAttribute =
                interopJourney.createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
        Attribute delegateeAttribute =
                interopJourney.createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");

        EServiceCreationCommand eServiceCommand =
                eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(params.eServiceAsyncExchange);
        UpdateEServiceDescriptorCommand updateCommand =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(consumerThreshold, totalThreshold);

        List<Attribute> requirement = new ArrayList<>();
        if (params.customThresholdToCertifiedAttributeForDelegator) // Fruitore delegante
            addAttributeWithCustomThresholdToAttributeRequirement(delegatorAttribute, customThresholdForDelegator, requirement);
        if (params.customThresholdToCertifiedAttributeForConsumer)  // Fruitore delegato
            addAttributeWithCustomThresholdToAttributeRequirement(delegateeAttribute, customThresholdForDelegatee, requirement);
        Attributes attributes = Attributes.builder().certified(requirement).build();
        updateCommand.attributes(attributes);

        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(eServiceCommand, EServiceDescriptorState.DRAFT)
                .updateDescriptor(updateCommand, EServiceDescriptorState.PUBLISHED);

        if (params.certifiedAttributeToDelegator)
            interopJourney.assignCertifiedAttribute(delegatorTenantRef, delegatorAttribute.getRef());
        if (params.certifiedAttributeToConsumer)
            interopJourney.assignCertifiedAttribute(delegateeTenantRef, delegateeAttribute.getRef());

        EService eService = entityStore.getLastOrThrow(EService.class);
        interopJourney
                .withConsumer(delegator, UserRole.ADMIN)
                .createConsumerDelegation(delegateeTenantRef, eService.getRef())
                .withConsumer(delegatee, UserRole.ADMIN)
                .approveConsumerDelegation(entityStore.getLastOrThrow(Delegation.class).getRef());

        return new PreparedScenario(
                portalUser,
                eService,
                new WebScenario<>(
                        "Should see correct values for thresholds and custom thresholds",
                        EServiceDetailPage::openEntryRequirementsTab,
                        page -> {
                            EServiceEntryRequirementsPanel panel = page.entryRequirementsPanel();
                            Assertions.assertThat(panel.thresholdsAndAttributesTitle().read()).as("Section title").isNotBlank();
                            Assertions.assertThat(panel.apiCallsThresholdTitle().read()).as("Subsection title").isNotBlank();
                            assertLabelEqualsTo(panel.consumerDailyThreshold(), String.valueOf(consumerThreshold));
                            assertLabelEqualsTo(panel.totalDailyThreshold(), String.valueOf(totalThreshold));
                            if (params.shouldSeeCustomThresholds) {
                                Assertions.assertThat(panel.customApiCallsThresholdTitle().read()).as("Subsection title").isNotBlank();
                                assertLabelEqualsTo(panel.yourTenantDailyThreshold(), String.valueOf(customThresholdForDelegatee));
                                if (params.certifiedAttributeToDelegator)
                                    assertLabelEqualsTo(panel.otherTenantDailyThreshold(), String.valueOf(customThresholdForDelegator));
                            } else {
                                Assertions.assertThat(panel.customApiCallsThresholdTitle().exists()).isFalse();
                                Assertions.assertThat(panel.yourTenantDailyThreshold().exists()).isFalse();
                                Assertions.assertThat(panel.otherTenantDailyThreshold().exists()).isFalse();
                            }
                        }
                ));
    }

    private record PreparedScenario(
            Tenant portalUser,
            EService eService,
            WebScenario<EServiceDetailPage> scenario
    ) {
    }

    private void addAttributeWithCustomThresholdToAttributeRequirement(
            Attribute attribute, int customThreshold, List<Attribute> requirement) {
        requirement.add(attribute.toBuilder().dailyCallsPerConsumer(customThreshold).build());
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
