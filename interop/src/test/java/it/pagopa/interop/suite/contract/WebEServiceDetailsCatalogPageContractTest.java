package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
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

    @TestFactory
    Stream<DynamicTest> checkGeneralInfoTabOnCatalog() {
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant portalUser = Tenant.COMUNE_DI_POZZALLO;

        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(20, 40), EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        WebScenario<EServiceDetailPage> scenario = new WebScenario<>(
                "Should see the general info tab of the redesigned e-service detail",
                page -> {},
                page -> {
                    Assertions.assertThat(page.pageTitle().read()).as("Page title").contains(eService.getName());

                    // Header versione
                    Assertions.assertThat(page.versionTitle().read()).as("Version title").isEqualTo(EServiceDetailPage.VERSION_TITLE);
                    Assertions.assertThat(page.versionButton().read()).as("Version number").isEqualTo("1");
                    Assertions.assertThat(page.versionStateChip().text().read()).as("Version state").isEqualTo("attiva");

                    // Tab
                    Assertions.assertThat(page.generalInfoTab().read()).as("General info tab").isEqualTo(EServiceDetailPage.TAB_GENERAL_INFO);
                    Assertions.assertThat(page.entryRequirementsTab().read()).as("Entry requirements tab").isEqualTo(EServiceDetailPage.TAB_ENTRY_REQUIREMENTS);
                    Assertions.assertThat(page.technicalSpecsTab().read()).as("Technical specs tab").isEqualTo(EServiceDetailPage.TAB_TECHNICAL_SPECS);
                    Assertions.assertThat(page.purposeTemplatesTab().read()).as("Purpose templates tab").isEqualTo(EServiceDetailPage.TAB_PURPOSE_TEMPLATES);
                    Assertions.assertThat(page.generalInfoTab().isActive()).as("General info tab selected by default").isTrue();

                    // Pannello "Informazioni generali"
                    EServiceGeneralInfoPanel panel = page.generalInfoPanel();
                    Assertions.assertThat(panel.eServiceInfoTitle().read()).as("E-service info title").isEqualTo(EServiceGeneralInfoPanel.SECTION_ESERVICE_INFO);
                    Assertions.assertThat(panel.versionInfoTitle().read()).as("Version info title").isEqualTo(EServiceGeneralInfoPanel.SECTION_VERSION_INFO);
                    Assertions.assertThat(panel.usefulLinksTitle().read()).as("Useful links title").isEqualTo(EServiceGeneralInfoPanel.SECTION_USEFUL_LINKS);

                    assertLabelEqualsTo(panel.eServiceName(), eService.getName());
                    assertLabelEqualsTo(panel.provider(), producer.getName());
                    Assertions.assertThat(panel.eServiceDescription().read()).as("E-service description").isNotBlank();
                    Assertions.assertThat(panel.dataExchangeType().read()).as("Data exchange type").isNotBlank();
                    Assertions.assertThat(panel.eServiceType().read()).as("E-service type").isNotBlank();
                    Assertions.assertThat(panel.personalData().read()).as("Personal data").isNotBlank();
                    Assertions.assertThat(panel.consumerDelegation().read()).as(EServiceGeneralInfoPanel.LABEL_CONSUMER_DELEGATION).isNotBlank();
                    Assertions.assertThat(panel.delegatedDataAccess().read()).as(EServiceGeneralInfoPanel.LABEL_DELEGATED_DATA_ACCESS).isNotBlank();
                    Assertions.assertThat(panel.agreementApproval().read()).as("Agreement approval").isNotBlank();
                    Assertions.assertThat(panel.publicationDate().read()).as("Publication date").matches("\\d{2}/\\d{2}/\\d{4}");
                    Assertions.assertThat(panel.usefulLinks()).as("Useful links").hasSize(2);
                }
        );

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(scenario));
    }

    @TestFactory
    Stream<DynamicTest> checkEntryRequirementsTabWithoutAttributesOnCatalog() {
        int consumerThreshold = 20;
        int totalThreshold = 40;
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant portalUser = Tenant.COMUNE_DI_POZZALLO;

        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(consumerThreshold, totalThreshold),
                        EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        WebScenario<EServiceDetailPage> scenario = new WebScenario<>(
                "Should see thresholds and no required attributes in the entry requirements tab",
                EServiceDetailPage::openEntryRequirementsTab,
                page -> {
                    Assertions.assertThat(page.entryRequirementsTab().isActive()).as("Entry requirements tab selected").isTrue();

                    EServiceEntryRequirementsPanel panel = page.entryRequirementsPanel();
                    Assertions.assertThat(panel.thresholdsAndAttributesTitle().read()).as("Section title")
                            .isEqualToIgnoringCase(EServiceEntryRequirementsPanel.SECTION_THRESHOLDS_AND_ATTRIBUTES);
                    Assertions.assertThat(panel.description().read()).as("Section description")
                            .isEqualTo(EServiceEntryRequirementsPanel.SECTION_DESCRIPTION);
                    Assertions.assertThat(panel.apiCallsThresholdTitle().read()).as("API thresholds title")
                            .isEqualTo(EServiceEntryRequirementsPanel.SUBSECTION_API_THRESHOLDS);
                    assertLabelEqualsTo(panel.consumerDailyThreshold(), String.valueOf(consumerThreshold));
                    assertLabelEqualsTo(panel.totalDailyThreshold(), String.valueOf(totalThreshold));
                    Assertions.assertThat(panel.customApiCallsThresholdTitle().exists()).as("Custom thresholds section").isFalse();

                    Assertions.assertThat(panel.attributesTitle().read()).as("Attributes title")
                            .isEqualTo(EServiceEntryRequirementsPanel.SUBSECTION_ATTRIBUTES);
                    Assertions.assertThat(panel.noAttributesMessage().read()).as("No attributes message")
                            .isEqualTo(EServiceEntryRequirementsPanel.NO_ATTRIBUTES_MESSAGE);
                }
        );

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(scenario));
    }

    @TestFactory
    Stream<DynamicTest> checkTechnicalSpecsTabOnCatalog() {
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant portalUser = Tenant.COMUNE_DI_POZZALLO;

        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(20, 40), EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        WebScenario<EServiceDetailPage> scenario = new WebScenario<>(
                "Should see the technical specs tab of the redesigned e-service detail",
                EServiceDetailPage::openTechnicalSpecsTab,
                page -> {
                    Assertions.assertThat(page.technicalSpecsTab().isActive()).as("Technical specs tab selected").isTrue();

                    EServiceTechnicalSpecsPanel panel = page.technicalSpecsPanel();
                    Assertions.assertThat(panel.technicalSpecsTitle().read()).as("Technical specs title").isEqualTo(EServiceTechnicalSpecsPanel.SECTION_TECHNICAL_SPECS);
                    Assertions.assertThat(panel.interfaceTitle().read()).as("Interface title").isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_INTERFACE);
                    Assertions.assertThat(panel.voucherTitle().read()).as("Voucher title").isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_VOUCHER);
                    Assertions.assertThat(panel.otherSpecsTitle().read()).as("Other specs title").isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_OTHER_SPECS);
                    Assertions.assertThat(panel.technicalDocsTitle().read()).as("Technical docs title").isEqualTo(EServiceTechnicalSpecsPanel.SECTION_TECHNICAL_DOCS);
                    Assertions.assertThat(panel.signalHubTitle().read()).as("Signal Hub title").isEqualTo(EServiceTechnicalSpecsPanel.SECTION_SIGNAL_HUB);

                    // Interfaccia
                    Assertions.assertThat(panel.interfaceFileButton().read()).as("Interface file").contains(eService.getName());
                    Assertions.assertThat(panel.interfaceChecksum().read().trim()).as("Interface checksum").matches(EServiceTechnicalSpecsPanel.CHECKSUM_PATTERN);

                    // Voucher e altre specifiche
                    Assertions.assertThat(panel.voucherLifespan().read()).as("Voucher lifespan").isNotBlank();
                    Assertions.assertThat(panel.audience().read()).as("Audience").isNotBlank();
                    Assertions.assertThat(panel.agreementApproval().read()).as("Agreement approval").isNotBlank();
                    Assertions.assertThat(panel.dataExchangeType().read()).as("Data exchange type").isNotBlank();
                    Assertions.assertThat(panel.eServiceType().read()).as("E-service type").isNotBlank();
                    assertLabelEqualsTo(panel.technology(), eService.getTechnology().getValue());

                    // Signal Hub
                    Assertions.assertThat(panel.signalHubLink().exists()).as("Signal Hub link").isTrue();
                    Assertions.assertThat(panel.signalHubAvailability().read()).as("Signal Hub availability").isNotBlank();
                }
        );

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(scenario));
    }

    @TestFactory
    Stream<DynamicTest> checkPurposeTemplatesTabWithoutTemplatesOnCatalog() {
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant portalUser = Tenant.COMUNE_DI_POZZALLO;

        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(20, 40), EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        WebScenario<EServiceDetailPage> scenario = new WebScenario<>(
                "Should see the empty purpose templates tab of the redesigned e-service detail",
                EServiceDetailPage::openPurposeTemplatesTab,
                page -> {
                    Assertions.assertThat(page.purposeTemplatesTab().isActive()).as("Purpose templates tab selected").isTrue();

                    EServicePurposeTemplatesPanel panel = page.purposeTemplatesPanel();
                    Assertions.assertThat(panel.title().read()).as("Title").isEqualTo(EServicePurposeTemplatesPanel.TITLE);
                    Assertions.assertThat(panel.description().read()).as("Description").isEqualTo(EServicePurposeTemplatesPanel.DESCRIPTION);

                    // Ricerca e filtri
                    Assertions.assertThat(panel.searchByName().read()).as("Search by name label").isEqualTo(EServicePurposeTemplatesPanel.SEARCH_BY_NAME_LABEL);
                    Assertions.assertThat(panel.searchByCreator().read()).as("Search by creator label").isEqualTo(EServicePurposeTemplatesPanel.SEARCH_BY_CREATOR_LABEL);
                    Assertions.assertThat(panel.searchButton().read()).as("Search button").isEqualTo(EServicePurposeTemplatesPanel.BTN_SEARCH);
                    Assertions.assertThat(panel.filtersButton().read()).as("Advanced filters button").isEqualTo(EServicePurposeTemplatesPanel.BTN_ADVANCED_FILTERS);

                    // Contatore e stato vuoto
                    Assertions.assertThat(panel.resultsCounterLabel().read()).as("Results counter").matches(EServicePurposeTemplatesPanel.RESULTS_COUNTER_PATTERN);
                    Assertions.assertThat(panel.totalResults()).as("Total results").isZero();
                    Assertions.assertThat(panel.emptyStateTitle().read()).as("Empty state title").isEqualTo(EServicePurposeTemplatesPanel.EMPTY_STATE_TITLE);
                    Assertions.assertThat(panel.emptyStateDescription().read()).as("Empty state description").isEqualTo(EServicePurposeTemplatesPanel.EMPTY_STATE_DESCRIPTION);
                }
        );

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(scenario));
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
