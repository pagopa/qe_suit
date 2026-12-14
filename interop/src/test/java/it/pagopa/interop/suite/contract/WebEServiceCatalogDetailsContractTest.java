package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.infrastructure.suit.component.Tabs;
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
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail.CatalogEServiceEntryRequirementsTab;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail.CatalogEServiceGeneralInfoTab;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail.CatalogEServicePurposeTemplatesFiltersDrawer;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail.CatalogEServicePurposeTemplatesTab;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail.CatalogEServiceTechnicalSpecsTab;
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
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {
                "channel.web.browser=chrome",
                "channel.web.headless=false"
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
                .isEqualTo("Richiedi fruizione");
        softly.assertThat(page.agreementButton().isDisabled())
                .as("HDR-04: Primary action button enabled")
                .isFalse();

        // HDR-05 .. HDR-09
        softly.assertThat(page.versionLabel().read())
                .as("HDR-05: Header version label")
                .isEqualToIgnoringCase("Versione");
        softly.assertThat(page.versionButton().read())
                .as("HDR-06: Header version button text")
                .isEqualTo(descriptor.getVersion());
        softly.assertThat(page.versionButton().isDisabled())
                .as("HDR-06: Header version button enabled")
                .isFalse();
        softly.assertThat(page.statusChip().text().read())
                .as("HDR-07: Descriptor status chip text")
                .isEqualTo("attiva");
        softly.assertThat(page.statusChip().isSuccess())
                .as("HDR-07: Descriptor status chip success style")
                .isTrue();
        softly.assertThat(page.viewLatestVersionButton().exists())
                .as("HDR-08: 'Vedi ultima versione' button absent on single v1")
                .isFalse();
        softly.assertThat(page.archivingScheduleBadge().exists())
                .as("HDR-09: ArchivingScheduleBadge absent on PUBLISHED descriptor")
                .isFalse();

        // ALT-01
        softly.assertThat(page.alerts())
                .as("ALT-01: No alert banner visible on base PUBLISHED synchronous e-service")
                .isEmpty();

        // TAB-01 .. TAB-05
        List<Tabs.Tab> tabList = page.tabs().tabs();
        softly.assertThat(tabList)
                .as("TAB-01: TabList contains 4 tabs")
                .hasSize(4);
        softly.assertThat(page.generalInfoTab().read())
                .as("TAB-02: Tab 1 label")
                .isEqualTo("Informazioni generali");
        softly.assertThat(page.generalInfoTab().isSelected())
                .as("TAB-02: Tab 1 selected by default")
                .isTrue();
        softly.assertThat(page.entryRequirementsTab().read())
                .as("TAB-03: Tab 2 label")
                .isEqualTo("Requisiti di accesso");
        softly.assertThat(page.entryRequirementsTab().isDisabled())
                .as("TAB-03: Tab 2 enabled")
                .isFalse();
        softly.assertThat(page.technicalSpecsTab().read())
                .as("TAB-04: Tab 3 label")
                .isEqualTo("Specifiche tecniche");
        softly.assertThat(page.technicalSpecsTab().isDisabled())
                .as("TAB-04: Tab 3 enabled")
                .isFalse();
        softly.assertThat(page.purposeTemplatesTab().read())
                .as("TAB-05: Tab 4 label")
                .isEqualTo("Template finalità");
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
        CatalogEServiceGeneralInfoTab tab = page.generalInfoTabPanel();

        // Sezione: Informazioni e-service (GEN-01 .. GEN-16)
        softly.assertThat(tab.eServiceInfoSectionTitle().read())
                .as("GEN-01: Section title")
                .isEqualTo("Informazioni e-service");
        softly.assertThat(tab.eServiceDetailsTitle().read())
                .as("GEN-02: Subsection title")
                .isEqualTo("Dettagli");
        softly.assertThat(normalizeApostrophes(tab.eServiceNameLabel().read()))
                .as("GEN-03: E-service name label")
                .isEqualTo("Nome dell'e-service");
        softly.assertThat(tab.eServiceNameValue().read())
                .as("GEN-03: E-service name value")
                .isEqualTo(eService.getName());
        softly.assertThat(normalizeApostrophes(tab.eServiceDescriptionLabel().read()))
                .as("GEN-04: E-service description label")
                .isEqualTo("Descrizione dell'e-service");
        softly.assertThat(tab.eServiceDescriptionValue().read())
                .as("GEN-04: E-service description value")
                .isEqualTo(eService.getDescription());
        softly.assertThat(tab.producerLabel().read())
                .as("GEN-06: Producer label")
                .isEqualTo("Erogatore");
        softly.assertThat(tab.producerValue().read())
                .as("GEN-06: Producer value")
                .isEqualTo("PagoPA S.p.A.");

        softly.assertThat(tab.configurationTitle().read())
                .as("GEN-07: Configuration subsection title")
                .isEqualTo("Configurazione");
        softly.assertThat(tab.dataExchangeTypeLabel().read())
                .as("GEN-08: Data exchange type label")
                .isEqualTo("Tipologia scambio dati");
        softly.assertThat(tab.dataExchangeTypeValue().read())
                .as("GEN-08: Data exchange type value")
                .isEqualTo(formatDataExchangeType(eService.getAsyncExchange()));
        softly.assertThat(tab.eServiceTypeLabel().read())
                .as("GEN-09: E-service type label")
                .isEqualTo("Tipologia e-service");
        softly.assertThat(tab.eServiceTypeValue().read())
                .as("GEN-09: E-service type value")
                .isEqualTo(formatEServiceMode(eService.getMode()));
        softly.assertThat(tab.personalDataLabel().read())
                .as("GEN-10: Personal data label")
                .isEqualTo(formatPersonalDataLabel(eService.getMode()));
        softly.assertThat(tab.personalDataValue().read())
                .as("GEN-10: Personal data value")
                .isEqualTo(formatYesNo(eService.getPersonalData()));

        softly.assertThat(tab.consumptionModeTitle().read())
                .as("GEN-11: Consumption mode subsection title")
                .isEqualTo("Modalità di fruizione");
        softly.assertThat(tab.consumerDelegableLabel().read())
                .as("GEN-12: Consumer delegable label")
                .isEqualTo("Gestione pratiche ad altra PA");
        softly.assertThat(tab.consumerDelegableDescription().read())
                .as("GEN-12: Consumer delegable description")
                .isEqualTo("Consenti ai fruitori di affidare la gestione delle pratiche ad altra PA");
        softly.assertThat(tab.consumerDelegableValue().read())
                .as("GEN-12: Consumer delegable value")
                .isEqualTo(formatYesNo(eService.getIsConsumerDelegable()));
        softly.assertThat(tab.clientAccessDelegableLabel().read())
                .as("GEN-13: Client access delegable label")
                .isEqualTo("Accesso dati a enti delegati");
        softly.assertThat(tab.clientAccessDelegableDescription().read())
                .as("GEN-13: Client access delegable description")
                .isEqualTo("Consenti che gli enti delegati dai fruitori accedano ai dati");
        softly.assertThat(tab.clientAccessDelegableValue().read())
                .as("GEN-13: Client access delegable value")
                .isEqualTo(formatYesNo(eService.getIsClientAccessDelegable()));

        softly.assertThat(normalizeApostrophes(tab.producerContactsTitle().read()))
                .as("GEN-14: Producer contacts subsection title")
                .isEqualTo("Contatti dell'erogatore");
        softly.assertThat(tab.contactEmailLabel().read())
                .as("GEN-15: Contact email label")
                .isEqualTo("Email di contatto");
        softly.assertThat(tab.contactEmailValue().exists())
                .as("GEN-15: Contact email value container present")
                .isTrue();
        softly.assertThat(tab.contactNotesLabel().read())
                .as("GEN-16: Contact notes label")
                .isEqualTo("Note");
        softly.assertThat(tab.contactNotesValue().exists())
                .as("GEN-16: Contact notes value container present")
                .isTrue();

        // Sezione: Informazioni versione (GEN-17 .. GEN-23)
        softly.assertThat(tab.versionInfoSectionTitle().read())
                .as("GEN-17: Version info section title")
                .isEqualTo("Informazioni versione");
        softly.assertThat(tab.versionDetailsTitle().read())
                .as("GEN-18: Version details subsection title")
                .isEqualTo("Dettagli");
        softly.assertThat(tab.versionDescriptionLabel().read())
                .as("GEN-19: Version description label")
                .isEqualTo("Descrizione della versione");
        if (descriptor.getDescription() != null) {
            softly.assertThat(tab.versionDescriptionValue().read())
                    .as("GEN-19: Version description value")
                    .isEqualTo(descriptor.getDescription());
        } else {
            softly.assertThat(tab.versionDescriptionValue().exists())
                    .as("GEN-19: Version description value container present")
                    .isTrue();
        }
        softly.assertThat(tab.agreementRequestsTitle().read())
                .as("GEN-20: Agreement requests subsection title")
                .isEqualTo("Richieste di fruizione");
        softly.assertThat(tab.agreementApprovalLabel().read())
                .as("GEN-21: Agreement approval label")
                .isEqualTo("Approvazione richieste");
        softly.assertThat(tab.agreementApprovalValue().read())
                .as("GEN-21: Agreement approval value")
                .isEqualTo(formatApprovalPolicy(descriptor.getAgreementApprovalPolicy()));
        softly.assertThat(tab.lifecycleTitle().read())
                .as("GEN-22: Lifecycle subsection title")
                .isEqualTo("Ciclo di vita");
        softly.assertThat(tab.publishedAtLabel().read())
                .as("GEN-23: Published at label")
                .isEqualTo("Data pubblicazione");
        softly.assertThat(tab.publishedAtValue().read())
                .as("GEN-23: Published at value non blank")
                .isNotBlank();

        // Sezione: Link utili (GEN-25 .. GEN-27)
        softly.assertThat(tab.usefulLinksSectionTitle().read())
                .as("GEN-25: Useful links section title")
                .isEqualTo("Link utili");
        softly.assertThat(tab.integrationGuideLink().read())
                .as("GEN-26: Integration guide link text")
                .isEqualTo("Come faccio a integrare un e-service?");
        softly.assertThat(tab.integrationGuideLink().getHref())
                .as("GEN-26: Integration guide link href")
                .isNotBlank();
        softly.assertThat(tab.checksumGuideLink().read())
                .as("GEN-27: Checksum guide link text")
                .isEqualTo("Come calcolo autonomamente il checksum del file di interfaccia?");
        softly.assertThat(tab.checksumGuideLink().getHref())
                .as("GEN-27: Checksum guide link href")
                .isNotBlank();
    }

    private void verifyEntryRequirementsTab(
            SoftAssertions softly,
            EServiceDetailPage page,
            EServiceDescriptor descriptor
    ) {
        page.entryRequirementsTab().click();
        PollingUtils.pollUntil(
                () -> page.entryRequirementsTab().isSelected(),
                Boolean::booleanValue,
                "Tab 'Requisiti di accesso' did not become active"
        );

        CatalogEServiceEntryRequirementsTab tab = page.entryRequirementsTabPanel();

        softly.assertThat(tab.thresholdsAndAttributesTitle().read())
                .as("REQ-01: Thresholds and attributes section title")
                .isEqualTo("SOGLIE E ATTRIBUTI");
        softly.assertThat(tab.thresholdsAndAttributesDescription().read())
                .as("REQ-02: Thresholds and attributes section description")
                .isEqualTo("Qui trovi le soglie e gli attributi che sono richiesti per la fruizione di questo e-service.");
        softly.assertThat(tab.apiCallsThresholdTitle().read())
                .as("REQ-03: API calls thresholds subsection title")
                .isEqualTo("Soglie di chiamate API");
        softly.assertThat(tab.consumerDailyThresholdLabel().read())
                .as("REQ-04: Consumer daily threshold label")
                .isEqualTo("Soglia giornaliera per fruitore");
        softly.assertThat(tab.consumerDailyThresholdValue().read())
                .as("REQ-04: Consumer daily threshold value")
                .isEqualTo(formatItalianNumber(descriptor.getDailyCallsPerConsumer()));
        softly.assertThat(tab.totalDailyThresholdLabel().read())
                .as("REQ-05: Total daily threshold label")
                .isEqualTo("Soglia giornaliera totale");
        softly.assertThat(tab.totalDailyThresholdValue().read())
                .as("REQ-05: Total daily threshold value")
                .isEqualTo(formatItalianNumber(descriptor.getDailyCallsTotal()));
        softly.assertThat(tab.attributesTitle().read())
                .as("REQ-06: Attributes subsection title")
                .isEqualTo("Attributi");
        softly.assertThat(tab.noAttributesRequiredMessage().read())
                .as("REQ-07: No attributes required message")
                .isEqualTo("Questo e-service non richiede attributi");
    }

    private void verifyTechnicalSpecsTab(
            SoftAssertions softly,
            EServiceDetailPage page,
            EService eService,
            EServiceDescriptor descriptor
    ) {
        page.technicalSpecsTab().click();
        PollingUtils.pollUntil(
                () -> page.technicalSpecsTab().isSelected(),
                Boolean::booleanValue,
                "Tab 'Specifiche tecniche' did not become active"
        );

        CatalogEServiceTechnicalSpecsTab tab = page.technicalSpecsTabPanel();

        // Sezione: Specifiche tecniche (TEC-01 .. TEC-12)
        softly.assertThat(tab.technicalSpecsSectionTitle().read())
                .as("TEC-01: Technical specs section title")
                .isEqualTo("Specifiche tecniche");
        softly.assertThat(tab.interfaceTitle().read())
                .as("TEC-02: Interface subsection title")
                .isEqualTo("Interfaccia");
        softly.assertThat(tab.interfaceFileLabel().read())
                .as("TEC-03: Interface file label")
                .isEqualTo("File");
        softly.assertThat(tab.interfaceFileDownloadButton().isDisabled())
                .as("TEC-03: Interface file download button enabled")
                .isFalse();
        softly.assertThat(tab.interfaceFileDownloadButton().read())
                .as("TEC-03: Interface file download button text non blank")
                .isNotBlank();
        if (descriptor.getInterfaceDocument() != null && descriptor.getInterfaceDocument().getPrettyName() != null) {
            softly.assertThat(tab.interfaceFileDownloadButton().read())
                    .as("TEC-03: Interface file prettyName")
                    .isEqualTo(descriptor.getInterfaceDocument().getPrettyName());
        }
        softly.assertThat(tab.interfaceChecksumLabel().read())
                .as("TEC-04: Interface checksum label")
                .isEqualTo("Checksum file di interfaccia");
        softly.assertThat(tab.interfaceChecksumValue().read())
                .as("TEC-04: Interface checksum value non blank")
                .isNotBlank();
        if (descriptor.getInterfaceDocument() != null && descriptor.getInterfaceDocument().getChecksum() != null) {
            softly.assertThat(tab.interfaceChecksumValue().read())
                    .as("TEC-04: Interface checksum value matches descriptor")
                    .isEqualTo(descriptor.getInterfaceDocument().getChecksum());
        }

        softly.assertThat(tab.voucherTitle().read())
                .as("TEC-05: Voucher subsection title")
                .isEqualTo("Voucher");
        softly.assertThat(tab.voucherLifespanLabel().read())
                .as("TEC-06: Voucher lifespan label")
                .isEqualTo("Durata del voucher");
        softly.assertThat(tab.voucherLifespanValue().read())
                .as("TEC-06: Voucher lifespan value")
                .isEqualTo(formatVoucherLifespan(descriptor.getVoucherLifespan()));
        softly.assertThat(tab.audienceLabel().read())
                .as("TEC-07: Audience label")
                .isEqualTo("Audience");
        softly.assertThat(tab.audienceValue().read())
                .as("TEC-07: Audience value")
                .isNotBlank();
        if (descriptor.getAudience() != null && !descriptor.getAudience().isEmpty()) {
            softly.assertThat(tab.audienceValue().read())
                    .as("TEC-07: Audience matches descriptor")
                    .isEqualTo(descriptor.getAudience().get(0));
        }

        softly.assertThat(tab.otherSpecsTitle().read())
                .as("TEC-08: Other specs subsection title")
                .isEqualTo("Altre specifiche");
        softly.assertThat(tab.agreementApprovalLabel().read())
                .as("TEC-09: Agreement approval label")
                .isEqualTo("Approvazione richieste");
        softly.assertThat(tab.agreementApprovalValue().read())
                .as("TEC-09: Agreement approval value")
                .isEqualTo(formatApprovalPolicy(descriptor.getAgreementApprovalPolicy()));
        softly.assertThat(tab.dataExchangeTypeLabel().read())
                .as("TEC-10: Data exchange type label")
                .isEqualTo("Tipologia scambio dati");
        softly.assertThat(tab.dataExchangeTypeValue().read())
                .as("TEC-10: Data exchange type value")
                .isEqualTo(formatDataExchangeType(eService.getAsyncExchange()));
        softly.assertThat(tab.eServiceTypeLabel().read())
                .as("TEC-11: E-service type label")
                .isEqualTo("Tipologia e-service");
        softly.assertThat(tab.eServiceTypeValue().read())
                .as("TEC-11: E-service type value")
                .isEqualTo(formatEServiceMode(eService.getMode()));
        softly.assertThat(tab.technologyLabel().read())
                .as("TEC-12: Technology label")
                .isEqualTo("Tecnologia");
        softly.assertThat(tab.technologyValue().read())
                .as("TEC-12: Technology value")
                .isEqualTo(eService.getTechnology().getValue());

        // Sezione: Documentazione tecnica (TEC-14 .. TEC-16)
        softly.assertThat(tab.documentationSectionTitle().read())
                .as("TEC-14: Documentation section title")
                .isEqualTo("Documentazione tecnica");
        softly.assertThat(tab.documentsListLabel().read())
                .as("TEC-15: Documents list label")
                .isEqualTo("Elenco documenti");
        softly.assertThat(tab.noDocumentsMessage().read())
                .as("TEC-16: No documents provided message")
                .isEqualTo("Non sono stati forniti documenti");

        // Sezione: Signal Hub (TEC-18 .. TEC-21)
        softly.assertThat(tab.signalHubSectionTitle().read())
                .as("TEC-18: Signal Hub section title")
                .isEqualTo("Signal Hub");
        softly.assertThat(normalizeApostrophes(tab.signalHubDescription().read()))
                .as("TEC-19: Signal Hub section description")
                .isEqualToNormalizingWhitespace(
                        "Signal Hub è un servizio integrato che informa i fruitori quando i dati dell'e-service cambiano."
                );
        softly.assertThat(tab.signalHubGuideLink().read())
                .as("TEC-20: Signal Hub guide link text")
                .isEqualTo("un servizio integrato");
        softly.assertThat(tab.signalHubGuideLink().getHref())
                .as("TEC-20: Signal Hub guide link href")
                .isNotBlank();
        softly.assertThat(tab.signalHubAvailabilityLabel().read())
                .as("TEC-21: Signal Hub availability label")
                .isEqualTo("Disponibilità del servizio");
        softly.assertThat(tab.signalHubAvailabilityValue().read())
                .as("TEC-21: Signal Hub availability value")
                .isEqualTo(formatSignalHubAvailability(eService.getIsSignalHubEnabled()));
    }

    private void verifyPurposeTemplatesTab(
            SoftAssertions softly,
            EServiceDetailPage page
    ) {
        page.purposeTemplatesTab().click();
        PollingUtils.pollUntil(
                () -> page.purposeTemplatesTab().isSelected(),
                Boolean::booleanValue,
                "Tab 'Template finalità' did not become active"
        );

        CatalogEServicePurposeTemplatesTab tab = page.purposeTemplatesTabPanel();

        // TPL-01 .. TPL-07, TPL-09, TPL-10
        softly.assertThat(tab.sectionTitle().read())
                .as("TPL-01: Purpose templates section title")
                .isEqualTo("Template per la compilazione agevolata delle finalità");
        softly.assertThat(normalizeApostrophes(tab.sectionDescription().read()))
                .as("TPL-02: Purpose templates section description")
                .isEqualTo("Questa funzionalità ti guida durante l'analisi del rischio con annotazioni, documenti di supporto e alcune risposte precompilate. Il modello agevolato è reso disponibile per il riuso da altri enti e può essere usato senza vincoli.");

        softly.assertThat(tab.templateNameFilter().exists())
                .as("TPL-03: Template name TextField present")
                .isTrue();
        softly.assertThat(tab.templateNameFilter().getLabelText())
                .as("TPL-03: Template name TextField label")
                .isEqualTo("Nome template");

        softly.assertThat(tab.creatorNameFilter().exists())
                .as("TPL-04: Creator name TextField present")
                .isTrue();
        softly.assertThat(tab.creatorNameFilter().getLabelText())
                .as("TPL-04: Creator name TextField label")
                .isEqualTo("Nome creatore");

        softly.assertThat(tab.searchButton().read())
                .as("TPL-05: Search button text")
                .isEqualTo("Cerca");
        softly.assertThat(tab.searchButton().isDisabled())
                .as("TPL-05: Search button enabled")
                .isFalse();

        softly.assertThat(tab.resultsCounter().read())
                .as("TPL-06: Results counter shows 0 risultati")
                .contains("0 risultati");

        softly.assertThat(tab.advancedFiltersButton().read())
                .as("TPL-07: Advanced filters button text")
                .isEqualTo("Filtri avanzati");
        softly.assertThat(tab.advancedFiltersButton().isDisabled())
                .as("TPL-07: Advanced filters button enabled")
                .isFalse();

        softly.assertThat(tab.emptyStateTitle().read())
                .as("TPL-09: Empty state title")
                .isEqualTo("Non ci sono elementi da mostrare");
        softly.assertThat(tab.emptyStateDescription().read())
                .as("TPL-10: Empty state description")
                .isEqualTo("Al momento non è disponibile nessun template finalità");

        // TPL-08: Drawer Filtri avanzati
        tab.advancedFiltersButton().click();
        CatalogEServicePurposeTemplatesFiltersDrawer drawer = page.purposeTemplatesFiltersDrawer();
        PollingUtils.pollUntil(
                drawer::exists,
                Boolean::booleanValue,
                "Advanced filters drawer did not open"
        );
        softly.assertThat(drawer.title().read())
                .as("TPL-08: Drawer title")
                .isEqualTo("Filtri avanzati");
        softly.assertThat(drawer.subtitle().read())
                .as("TPL-08: Drawer subtitle")
                .isEqualTo("Usa i filtri per una ricerca più specifica.");
        softly.assertThat(drawer.recipientFilter().getLabelText())
                .as("TPL-08: Drawer recipient TextField label")
                .isEqualTo("Destinatario");
        softly.assertThat(drawer.resetFiltersButton().read())
                .as("TPL-08: Drawer reset filters button")
                .isEqualTo("Rimuovi filtri");
        softly.assertThat(drawer.applyFiltersButton().read())
                .as("TPL-08: Drawer apply filters button")
                .isEqualTo("Applica filtri");
        drawer.closeDrawerButton().click();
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

    private static String formatPersonalDataLabel(EServiceMode mode) {
        return mode == EServiceMode.RECEIVE ? "Riceve dati personali" : "Eroga dati personali";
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

