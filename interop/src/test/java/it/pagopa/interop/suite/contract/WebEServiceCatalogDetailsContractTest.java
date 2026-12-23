package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.agreement.domain.AgreementApprovalPolicy;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptor;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.EServiceMode;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceEntryRequirementsPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceGeneralInfoPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServicePurposeTemplatesFiltersDrawer;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServicePurposeTemplatesPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceTechnicalSpecsPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceDetailPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.text.NumberFormat;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {
                "channel.web.browser=chrome",
                "channel.web.headless=true"
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebEServiceCatalogDetailsContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    @TestFactory
    Stream<DynamicTest> eServiceCatalogDetailsPageContract() {
        EService eService = interopJourney
                .withProducer(Tenant.PAGO_PA, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .get(EService.class);
        EServiceDescriptor descriptor = eService.getActiveDescriptor();

        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(
                        EServiceDetailPage.class,
                        eService.getId().toString(),
                        descriptor.getId().toString()
                )
                .tests(contractScenario(eService, descriptor));
    }

    private Stream<WebScenario<EServiceDetailPage>> contractScenario(
            EService eService,
            EServiceDescriptor descriptor
    ) {
        return Stream.of(
                new WebScenario<>(
                        "E-service catalog details page shows expected header, alerts, tabs and content across all 4 tabs",
                        page -> {
                        },
                        page -> assertSoftly(softly -> {
                            verifyHeaderAlertsAndTabs(softly, page, eService, descriptor);
                            verifyGeneralInfoTab(softly, page, eService, descriptor);
                            verifyEntryRequirementsTab(softly, page, descriptor);
                            verifyTechnicalSpecsTab(softly, page, eService, descriptor);
                            verifyPurposeTemplatesTab(softly, page);
                        })
                )
        );
    }

    private void verifyHeaderAlertsAndTabs(
            SoftAssertions softly,
            EServiceDetailPage page,
            EService eService,
            EServiceDescriptor descriptor
    ) {
        // HDR-01, HDR-02
        List<Link> breadcrumbLinks = page.breadcrumbs().links();
        softly.assertThat(breadcrumbLinks)
                .as("HDR-01: Breadcrumb catalog link present")
                .isNotEmpty();
        if (!breadcrumbLinks.isEmpty()) {
            softly.assertThat(breadcrumbLinks.get(0).read())
                    .as("HDR-01: Breadcrumb catalog text")
                    .isEqualTo("Catalogo e-service");
            softly.assertThat(breadcrumbLinks.get(0).getHref())
                    .as("HDR-01: Breadcrumb catalog href")
                    .contains("/catalogo-e-service");
        }
        softly.assertThat(page.breadcrumbs().getLastItemText())
                .as("HDR-02: Breadcrumb current page")
                .isEqualTo("Visualizza e-service");

        // HDR-03, HDR-04
        softly.assertThat(page.pageTitle().read())
                .as("HDR-03: Page title (h1)")
                .isEqualTo(eService.getName());
        softly.assertThat(page.agreementButton().read())
                .as("HDR-04: Primary action button text")
                .isEqualTo(EServiceDetailPage.BTN_REQUEST_AGREEMENT);
        softly.assertThat(page.agreementButton().isDisabled())
                .as("HDR-04: Primary action button enabled")
                .isFalse();

        // HDR-05 .. HDR-09
        softly.assertThat(page.versionTitle().read())
                .as("HDR-05: Header version label")
                .isEqualToIgnoringCase(EServiceDetailPage.VERSION_TITLE);
        softly.assertThat(page.versionButton().read())
                .as("HDR-06: Header version button text")
                .isEqualTo(descriptor.getVersion());
        softly.assertThat(page.versionButton().isDisabled())
                .as("HDR-06: Header version button enabled")
                .isFalse();
        softly.assertThat(page.versionStateChip().text().read())
                .as("HDR-07: Descriptor status chip text")
                .isEqualTo("attiva");
        softly.assertThat(page.versionStateChip().isSuccess())
                .as("HDR-07: Descriptor status chip success style")
                .isTrue();
        softly.assertThat(page.versionStateChipTexts())
                .as("HDR-09: Only 'attiva' status chip present (no archiving/deprecated/suspended badge)")
                .containsExactly("attiva");
        softly.assertThat(page.seeLatestVersionLink().exists())
                .as("HDR-08: 'Vedi ultima versione' link absent on single v1")
                .isFalse();

        // ALT-01
        softly.assertThat(page.alerts())
                .as("ALT-01: No alert banner visible on base PUBLISHED synchronous e-service")
                .isEmpty();

        // TAB-01 .. TAB-05
        softly.assertThat(page.generalInfoTab().read())
                .as("TAB-02: Tab 1 label")
                .isEqualTo(EServiceDetailPage.TAB_GENERAL_INFO);
        softly.assertThat(page.generalInfoTab().isSelected())
                .as("TAB-02: Tab 1 selected by default")
                .isTrue();
        softly.assertThat(page.entryRequirementsTab().read())
                .as("TAB-03: Tab 2 label")
                .isEqualTo(EServiceDetailPage.TAB_ENTRY_REQUIREMENTS);
        softly.assertThat(page.entryRequirementsTab().isDisabled())
                .as("TAB-03: Tab 2 enabled")
                .isFalse();
        softly.assertThat(page.technicalSpecsTab().read())
                .as("TAB-04: Tab 3 label")
                .isEqualTo(EServiceDetailPage.TAB_TECHNICAL_SPECS);
        softly.assertThat(page.technicalSpecsTab().isDisabled())
                .as("TAB-04: Tab 3 enabled")
                .isFalse();
        softly.assertThat(page.purposeTemplatesTab().read())
                .as("TAB-05: Tab 4 label")
                .isEqualTo(EServiceDetailPage.TAB_PURPOSE_TEMPLATES);
        softly.assertThat(page.purposeTemplatesTab().isDisabled())
                .as("TAB-05: Tab 4 enabled")
                .isFalse();
    }

    private void verifyGeneralInfoTab(
            SoftAssertions softly,
            EServiceDetailPage page,
            EService eService,
            EServiceDescriptor descriptor
    ) {
        EServiceGeneralInfoPanel tab = page.generalInfoPanel();

        // Sezione: Informazioni e-service
        softly.assertThat(tab.eServiceInfoTitle().read())
                .as("GEN-01: Section title")
                .isEqualTo(EServiceGeneralInfoPanel.SECTION_ESERVICE_INFO);
        softly.assertThat(tab.eServiceName().read())
                .as("GEN-03: E-service name value")
                .isEqualTo(eService.getName());
        softly.assertThat(tab.eServiceDescription().read())
                .as("GEN-04: E-service description value")
                .isEqualTo(eService.getDescription());
        softly.assertThat(tab.provider().read())
                .as("GEN-06: Producer value")
                .isEqualTo("PagoPA S.p.A.");
        softly.assertThat(tab.dataExchangeType().read())
                .as("GEN-08: Data exchange type value")
                .isEqualTo(formatDataExchangeType(eService.getAsyncExchange()));
        softly.assertThat(tab.eServiceType().read())
                .as("GEN-09: E-service type value")
                .isEqualTo(formatEServiceMode(eService.getMode()));
        softly.assertThat(tab.personalData().read())
                .as("GEN-10: Personal data value")
                .isEqualTo(formatYesNo(eService.getPersonalData()));
        softly.assertThat(tab.contactEmail().exists())
                .as("GEN-15: Contact email value container present")
                .isTrue();
        softly.assertThat(tab.notes().exists())
                .as("GEN-16: Contact notes value container present")
                .isTrue();

        // Sezione: Informazioni versione
        softly.assertThat(tab.versionInfoTitle().read())
                .as("GEN-17: Version info section title")
                .isEqualTo(EServiceGeneralInfoPanel.SECTION_VERSION_INFO);
        if (descriptor.getDescription() != null) {
            softly.assertThat(tab.versionDescription().read())
                    .as("GEN-19: Version description value")
                    .isEqualTo(descriptor.getDescription());
        } else {
            softly.assertThat(tab.versionDescription().exists())
                    .as("GEN-19: Version description value container present")
                    .isTrue();
        }
        softly.assertThat(tab.agreementApproval().read())
                .as("GEN-21: Agreement approval value")
                .isEqualTo(formatApprovalPolicy(descriptor.getAgreementApprovalPolicy()));
        softly.assertThat(tab.publicationDate().read())
                .as("GEN-23: Published at value non blank")
                .isNotBlank();

        // Sezione: Link utili
        softly.assertThat(tab.usefulLinksTitle().read())
                .as("GEN-25: Useful links section title")
                .isEqualTo(EServiceGeneralInfoPanel.SECTION_USEFUL_LINKS);
        List<Button> usefulLinks = tab.usefulLinks();
        softly.assertThat(usefulLinks)
                .as("GEN-26/27: Useful links count")
                .hasSize(2);
        if (usefulLinks.size() >= 2) {
            softly.assertThat(usefulLinks.get(0).read())
                    .as("GEN-26: Integration guide link text")
                    .isEqualTo("Come faccio a integrare un e-service?");
            softly.assertThat(getHref(usefulLinks.get(0)))
                    .as("GEN-26: Integration guide link href")
                    .isNotBlank();
            softly.assertThat(usefulLinks.get(1).read())
                    .as("GEN-27: Checksum guide link text")
                    .isEqualTo("Come calcolo autonomamente il checksum del file di interfaccia?");
            softly.assertThat(getHref(usefulLinks.get(1)))
                    .as("GEN-27: Checksum guide link href")
                    .isNotBlank();
        }
    }

    private void verifyEntryRequirementsTab(
            SoftAssertions softly,
            EServiceDetailPage page,
            EServiceDescriptor descriptor
    ) {
        page.openEntryRequirementsTab();
        PollingUtils.pollUntil(
                () -> page.entryRequirementsTab().isSelected(),
                Boolean::booleanValue,
                "Tab 'Requisiti di accesso' did not become active"
        );

        EServiceEntryRequirementsPanel tab = page.entryRequirementsPanel();

        softly.assertThat(tab.thresholdsAndAttributesTitle().read())
                .as("REQ-01: Thresholds and attributes section title")
                .isEqualToIgnoringCase(EServiceEntryRequirementsPanel.SECTION_THRESHOLDS_AND_ATTRIBUTES);
        softly.assertThat(tab.description().read())
                .as("REQ-02: Thresholds and attributes section description")
                .isEqualTo(EServiceEntryRequirementsPanel.SECTION_DESCRIPTION);
        softly.assertThat(tab.apiCallsThresholdTitle().read())
                .as("REQ-03: API calls thresholds subsection title")
                .isEqualTo(EServiceEntryRequirementsPanel.SUBSECTION_API_THRESHOLDS);
        softly.assertThat(tab.consumerDailyThreshold().read())
                .as("REQ-04: Consumer daily threshold value")
                .isEqualTo(formatItalianNumber(descriptor.getDailyCallsPerConsumer()));
        softly.assertThat(tab.totalDailyThreshold().read())
                .as("REQ-05: Total daily threshold value")
                .isEqualTo(formatItalianNumber(descriptor.getDailyCallsTotal()));
        softly.assertThat(tab.attributesTitle().read())
                .as("REQ-06: Attributes subsection title")
                .isEqualTo(EServiceEntryRequirementsPanel.SUBSECTION_ATTRIBUTES);
        softly.assertThat(tab.noAttributesMessage().read())
                .as("REQ-07: No attributes required message")
                .isEqualTo(EServiceEntryRequirementsPanel.NO_ATTRIBUTES_MESSAGE);
    }

    private void verifyTechnicalSpecsTab(
            SoftAssertions softly,
            EServiceDetailPage page,
            EService eService,
            EServiceDescriptor descriptor
    ) {
        page.openTechnicalSpecsTab();
        PollingUtils.pollUntil(
                () -> page.technicalSpecsTab().isSelected(),
                Boolean::booleanValue,
                "Tab 'Specifiche tecniche' did not become active"
        );

        EServiceTechnicalSpecsPanel tab = page.technicalSpecsPanel();

        // Sezione: Specifiche tecniche
        softly.assertThat(tab.technicalSpecsTitle().read())
                .as("TEC-01: Technical specs section title")
                .isEqualTo(EServiceTechnicalSpecsPanel.SECTION_TECHNICAL_SPECS);
        softly.assertThat(tab.interfaceTitle().read())
                .as("TEC-02: Interface subsection title")
                .isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_INTERFACE);
        softly.assertThat(tab.interfaceFileButton().isDisabled())
                .as("TEC-03: Interface file download button enabled")
                .isFalse();
        softly.assertThat(tab.interfaceFileButton().read())
                .as("TEC-03: Interface file download button text non blank")
                .isNotBlank();
        if (descriptor.getInterfaceDocument() != null && descriptor.getInterfaceDocument().getPrettyName() != null) {
            softly.assertThat(tab.interfaceFileButton().read())
                    .as("TEC-03: Interface file prettyName")
                    .isEqualTo(descriptor.getInterfaceDocument().getPrettyName());
        }
        String checksum = tab.interfaceChecksum().read();
        softly.assertThat(checksum)
                .as("TEC-04: Interface checksum value non blank")
                .isNotBlank()
                .matches(EServiceTechnicalSpecsPanel.CHECKSUM_PATTERN);
        if (descriptor.getInterfaceDocument() != null && descriptor.getInterfaceDocument().getChecksum() != null) {
            softly.assertThat(checksum)
                    .as("TEC-04: Interface checksum value matches descriptor")
                    .isEqualTo(descriptor.getInterfaceDocument().getChecksum());
        }

        softly.assertThat(tab.voucherTitle().read())
                .as("TEC-05: Voucher subsection title")
                .isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_VOUCHER);
        softly.assertThat(tab.voucherLifespan().read())
                .as("TEC-06: Voucher lifespan value")
                .isEqualTo(formatVoucherLifespan(descriptor.getVoucherLifespan()));
        softly.assertThat(tab.audience().read())
                .as("TEC-07: Audience value")
                .isNotBlank();
        if (descriptor.getAudience() != null && !descriptor.getAudience().isEmpty()) {
            softly.assertThat(tab.audience().read())
                    .as("TEC-07: Audience matches descriptor")
                    .isEqualTo(descriptor.getAudience().get(0));
        }

        softly.assertThat(tab.otherSpecsTitle().read())
                .as("TEC-08: Other specs subsection title")
                .isEqualTo(EServiceTechnicalSpecsPanel.SUBSECTION_OTHER_SPECS);
        softly.assertThat(tab.agreementApproval().read())
                .as("TEC-09: Agreement approval value")
                .isEqualTo(formatApprovalPolicy(descriptor.getAgreementApprovalPolicy()));
        softly.assertThat(tab.dataExchangeType().read())
                .as("TEC-10: Data exchange type value")
                .isEqualTo(formatDataExchangeType(eService.getAsyncExchange()));
        softly.assertThat(tab.eServiceType().read())
                .as("TEC-11: E-service type value")
                .isEqualTo(formatEServiceMode(eService.getMode()));
        softly.assertThat(tab.technology().read())
                .as("TEC-12: Technology value")
                .isEqualTo(eService.getTechnology().getValue());

        // Sezione: Documentazione tecnica
        softly.assertThat(tab.technicalDocsTitle().read())
                .as("TEC-14: Documentation section title")
                .isEqualTo(EServiceTechnicalSpecsPanel.SECTION_TECHNICAL_DOCS);
        softly.assertThat(tab.documents())
                .as("TEC-16: No documents attached on base e-service")
                .isEmpty();

        // Sezione: Signal Hub
        softly.assertThat(tab.signalHubTitle().read())
                .as("TEC-18: Signal Hub section title")
                .isEqualTo(EServiceTechnicalSpecsPanel.SECTION_SIGNAL_HUB);
        softly.assertThat(normalizeApostrophes(tab.signalHubDescription().read()))
                .as("TEC-19: Signal Hub section description")
                .isEqualToNormalizingWhitespace(
                        "Signal Hub è un servizio integrato che informa i fruitori quando i dati dell'e-service cambiano."
                );
        softly.assertThat(tab.signalHubLink().read())
                .as("TEC-20: Signal Hub guide link text")
                .isEqualTo("un servizio integrato");
        softly.assertThat(getHref(tab.signalHubLink()))
                .as("TEC-20: Signal Hub guide link href")
                .isNotBlank();
        softly.assertThat(tab.signalHubAvailability().read())
                .as("TEC-21: Signal Hub availability value")
                .isEqualTo(formatSignalHubAvailability(eService.getIsSignalHubEnabled()));
    }

    private void verifyPurposeTemplatesTab(
            SoftAssertions softly,
            EServiceDetailPage page
    ) {
        page.openPurposeTemplatesTab();
        PollingUtils.pollUntil(
                () -> page.purposeTemplatesTab().isSelected(),
                Boolean::booleanValue,
                "Tab 'Template finalità' did not become active"
        );

        EServicePurposeTemplatesPanel tab = page.purposeTemplatesPanel();
        PollingUtils.pollUntil(
                () -> isPurposeTemplatesPanelReady(tab),
                Boolean::booleanValue,
                Duration.ofSeconds(30),
                Duration.ofSeconds(5),
                "Purpose templates panel did not finish rendering"
        );

        // Pannello principale
        softly.assertThat(tab.title().read())
                .as("TPL-01: Purpose templates section title")
                .isEqualTo(EServicePurposeTemplatesPanel.TITLE);
        softly.assertThat(normalizeApostrophes(tab.description().read()))
                .as("TPL-02: Purpose templates section description")
                .isEqualTo(EServicePurposeTemplatesPanel.DESCRIPTION);

        softly.assertThat(tab.searchByName().exists())
                .as("TPL-03: Template name TextField present")
                .isTrue();
        softly.assertThat(tab.searchByName().getLabelText())
                .as("TPL-03: Template name TextField label")
                .isEqualTo(EServicePurposeTemplatesPanel.SEARCH_BY_NAME_LABEL);

        softly.assertThat(tab.searchByCreator().exists())
                .as("TPL-04: Creator name TextField present")
                .isTrue();
        softly.assertThat(tab.searchByCreator().getLabelText())
                .as("TPL-04: Creator name TextField label")
                .isEqualTo(EServicePurposeTemplatesPanel.SEARCH_BY_CREATOR_LABEL);

        softly.assertThat(tab.searchButton().read())
                .as("TPL-05: Search button text")
                .isEqualTo(EServicePurposeTemplatesPanel.BTN_SEARCH);
        softly.assertThat(tab.searchButton().isDisabled())
                .as("TPL-05: Search button enabled")
                .isFalse();

        softly.assertThat(tab.resultsCounterLabel().read())
                .as("TPL-06: Results counter shows 0 risultati")
                .contains("0 risultati");

        softly.assertThat(tab.filtersButton().read())
                .as("TPL-07: Advanced filters button text")
                .isEqualTo(EServicePurposeTemplatesPanel.BTN_ADVANCED_FILTERS);
        softly.assertThat(tab.filtersButton().isDisabled())
                .as("TPL-07: Advanced filters button enabled")
                .isFalse();

        softly.assertThat(tab.emptyStateTitle().read())
                .as("TPL-09: Empty state title")
                .isEqualTo(EServicePurposeTemplatesPanel.EMPTY_STATE_TITLE);
        softly.assertThat(tab.emptyStateDescription().read())
                .as("TPL-10: Empty state description")
                .isEqualTo(EServicePurposeTemplatesPanel.EMPTY_STATE_DESCRIPTION);

        // Drawer Filtri avanzati
        tab.filtersButton().click();
        EServicePurposeTemplatesFiltersDrawer drawer = page.purposeTemplatesFiltersDrawer();
        PollingUtils.pollUntil(
                () -> isFiltersDrawerReady(drawer),
                Boolean::booleanValue,
                Duration.ofSeconds(20),
                Duration.ofMillis(500),
                "Advanced filters drawer did not finish rendering"
        );
        softly.assertThat(drawer.title().read())
                .as("TPL-08: Drawer title")
                .isEqualTo(EServicePurposeTemplatesFiltersDrawer.TITLE);
        softly.assertThat(drawer.description().read())
                .as("TPL-08: Drawer description")
                .isEqualTo(EServicePurposeTemplatesFiltersDrawer.DESCRIPTION);
        softly.assertThat(drawer.targetTenantTitle().read())
                .as("TPL-08: Drawer target tenant label")
                .isEqualTo("Ente destinatario");
        softly.assertThat(drawer.removeFiltersButton().read())
                .as("TPL-08: Drawer remove filters button")
                .isEqualTo(EServicePurposeTemplatesFiltersDrawer.BTN_REMOVE_FILTERS);
        softly.assertThat(drawer.applyFiltersButton().read())
                .as("TPL-08: Drawer apply filters button")
                .isEqualTo(EServicePurposeTemplatesFiltersDrawer.BTN_APPLY_FILTERS);
    }

    private static boolean isPurposeTemplatesPanelReady(EServicePurposeTemplatesPanel tab) {
        try {
            return tab.title().exists()
                    && tab.searchByName().exists()
                    && tab.searchByName().label().exists()
                    && tab.searchByCreator().exists()
                    && tab.searchByCreator().label().exists()
                    && tab.searchButton().exists()
                    && tab.filtersButton().exists()
                    && tab.emptyStateTitle().exists();
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static boolean isFiltersDrawerReady(EServicePurposeTemplatesFiltersDrawer drawer) {
        try {
            return drawer.exists()
                    && drawer.title().exists()
                    && drawer.description().exists()
                    && drawer.targetTenantTitle().exists()
                    && drawer.removeFiltersButton().exists()
                    && drawer.applyFiltersButton().exists();
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static String getHref(Button button) {
        return button.get()
                .map(el -> el.getAttributes().get("href"))
                .orElse(null);
    }

    private static String normalizeApostrophes(String text) {
        return text == null ? null : text.replace('’', '\'');
    }

    private static String formatYesNo(Boolean value) {
        return Boolean.TRUE.equals(value) ? "Sì" : "No";
    }

    private static String formatDataExchangeType(Boolean asyncExchange) {
        return Boolean.TRUE.equals(asyncExchange) ? "Asincrono / massivo" : "Sincrono";
    }

    private static String formatEServiceMode(EServiceMode mode) {
        return mode == EServiceMode.RECEIVE ? "Riceve" : "Eroga";
    }


    private static String formatApprovalPolicy(AgreementApprovalPolicy policy) {
        return policy == AgreementApprovalPolicy.MANUAL ? "Manuale" : "Automatica";
    }

    private static String formatItalianNumber(Integer value) {
        if (value == null) {
            return "";
        }
        return NumberFormat.getIntegerInstance(Locale.ITALY).format(value);
    }

    private static String formatVoucherLifespan(Integer seconds) {
        if (seconds == null) {
            return "";
        }
        int minutes = seconds / 60;
        return minutes == 1 ? "1 minuto" : minutes + " minuti";
    }

    private static String formatSignalHubAvailability(Boolean enabled) {
        return Boolean.TRUE.equals(enabled) ? "Sì, è disponibile" : "No, non è disponibile";
    }
}

