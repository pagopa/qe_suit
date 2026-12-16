package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebContractStages;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerEServiceDetailPage;
import it.pagopa.interop.web.eservice.infrastructure.page.component.producer_detail.ProducerEServiceEntryRequirementsPanel;
import it.pagopa.interop.web.eservice.infrastructure.page.component.producer_detail.ProducerEServiceGeneralInfoPanel;
import it.pagopa.interop.web.eservice.infrastructure.page.component.producer_detail.ProducerEServiceTechnicalSpecsPanel;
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
 * Contract test del redesign del dettaglio e-service lato erogatore.
 * Stato prodotto dal test; uno scenario per casistica.
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("private-catalog")
@Tag("private-catalog-2")
@DisplayName("Web Contract Test - Dettaglio e-service erogatore (redesign)")
public class WebProducerEServiceDetailRedesignContractTest {

    private static final Tenant PRODUCER = Tenant.COMUNE_DI_MILANO;
    private static final int CONSUMER_THRESHOLD = 20;
    private static final int TOTAL_THRESHOLD = 40;
    private static final String DATE_PATTERN = ".*\\d{4}.*";

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private final EntityStore entityStore;

    @TestFactory
    @DisplayName("Verifica contratto dettaglio erogatore con versione attiva")
    Stream<DynamicTest> activeVersionContractTests() {
        EService eService = publishEService();

        return asProducer()
                .on(ProducerEServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica tre tab con Informazioni generali selezionata",
                                page -> {},
                                page -> {
                                    Assertions.assertThat(page.tabs())
                                            .extracting(tab -> tab.read().trim())
                                            .as("Tab del dettaglio erogatore")
                                            .containsExactly(ProducerEServiceDetailPage.TAB_GENERAL_INFO,
                                                    ProducerEServiceDetailPage.TAB_TECHNICAL_SPECS,
                                                    ProducerEServiceDetailPage.TAB_ENTRY_REQUIREMENTS);
                                    Assertions.assertThat(page.generalInfoTab().isActive()).as("Tab di default").isTrue();
                                }),
                        new WebScenario<>("Verifica azioni della versione attiva",
                                page -> {},
                                page -> {
                                    page.suspendVersionButton().readAndAssert(ProducerEServiceDetailPage.BTN_SUSPEND_VERSION);
                                    page.createNewVersionButton().readAndAssert(ProducerEServiceDetailPage.BTN_CREATE_NEW_VERSION);
                                }),
                        new WebScenario<>("Verifica sezione Informazioni e-service",
                                page -> {},
                                page -> {
                                    ProducerEServiceGeneralInfoPanel panel = page.generalInfoPanel();
                                    panel.eServiceInfoTitle().readAndAssert(ProducerEServiceGeneralInfoPanel.SECTION_ESERVICE_INFO);
                                    Assertions.assertThat(panel.eServiceName().read()).as("Nome").contains(eService.getName());
                                    Assertions.assertThat(panel.eServiceDescription().read()).as("Descrizione").isNotBlank();
                                    Assertions.assertThat(panel.dataExchangeType().read()).as("Tipologia scambio dati").isNotBlank();
                                    Assertions.assertThat(panel.eServiceType().read()).as("Tipologia e-service").isNotBlank();
                                    Assertions.assertThat(panel.personalData().read()).as("Dati personali").isNotBlank();
                                }),
                        new WebScenario<>("Verifica sezione Informazioni versione",
                                page -> {},
                                page -> {
                                    ProducerEServiceGeneralInfoPanel panel = page.generalInfoPanel();
                                    panel.versionInfoTitle().readAndAssert(ProducerEServiceGeneralInfoPanel.SECTION_VERSION_INFO);
                                    Assertions.assertThat(panel.agreementApproval().read()).as("Approvazione richieste").isNotBlank();
                                    Assertions.assertThat(panel.publicationDate().read()).as("Data pubblicazione").matches(DATE_PATTERN);
                                }),
                        new WebScenario<>("Verifica sezione Download",
                                page -> {},
                                page -> {
                                    ProducerEServiceGeneralInfoPanel panel = page.generalInfoPanel();
                                    panel.downloadTitle().readAndAssert(ProducerEServiceGeneralInfoPanel.SECTION_DOWNLOAD);
                                    Assertions.assertThat(panel.downloadVersionButton().read())
                                            .contains(ProducerEServiceGeneralInfoPanel.DOWNLOAD_VERSION_FRAGMENT);
                                    Assertions.assertThat(panel.downloadConsumersButton().read())
                                            .contains(ProducerEServiceGeneralInfoPanel.DOWNLOAD_CONSUMERS_FRAGMENT);
                                }),
                        new WebScenario<>("Verifica Identificativi nella tab Specifiche tecniche",
                                ProducerEServiceDetailPage::openTechnicalSpecsTab,
                                page -> {
                                    ProducerEServiceTechnicalSpecsPanel panel = page.technicalSpecsPanel();
                                    panel.identifiersTitle().readAndAssert(ProducerEServiceTechnicalSpecsPanel.SECTION_IDENTIFIERS);
                                    Assertions.assertThat(panel.eServiceId().read().trim()).as("ID e-service")
                                            .isEqualTo(eService.getId().toString());
                                    Assertions.assertThat(panel.versionId().read().trim()).as("ID versione")
                                            .isEqualTo(eService.getActiveDescriptor().getId().toString());
                                    Assertions.assertThat(panel.producerId().read().trim()).as("ID erogatore")
                                            .isEqualTo(PRODUCER.getOrganizationId().toString());
                                }),
                        new WebScenario<>("Verifica Portachiavi associati nella tab Specifiche tecniche",
                                ProducerEServiceDetailPage::openTechnicalSpecsTab,
                                page -> {
                                    ProducerEServiceTechnicalSpecsPanel panel = page.technicalSpecsPanel();
                                    panel.keychainsTitle().readAndAssert(ProducerEServiceTechnicalSpecsPanel.SECTION_KEYCHAINS);
                                    panel.addKeychainButton().readAndAssert(ProducerEServiceTechnicalSpecsPanel.BTN_ADD);
                                }),
                        new WebScenario<>("Verifica soglie nella tab Requisiti di accesso",
                                ProducerEServiceDetailPage::openEntryRequirementsTab,
                                page -> {
                                    ProducerEServiceEntryRequirementsPanel panel = page.entryRequirementsPanel();
                                    panel.apiCallsThresholdTitle().readAndAssert(ProducerEServiceEntryRequirementsPanel.SUBSECTION_API_THRESHOLDS);
                                    Assertions.assertThat(panel.consumerDailyThreshold().read()).contains(String.valueOf(CONSUMER_THRESHOLD));
                                    Assertions.assertThat(panel.totalDailyThreshold().read()).contains(String.valueOf(TOTAL_THRESHOLD));
                                    panel.addAttributesButton().readAndAssert(ProducerEServiceEntryRequirementsPanel.BTN_ADD_ATTRIBUTES);
                                })
                ));
    }

    @TestFactory
    @DisplayName("Verifica contratto dettaglio erogatore con versione sospesa")
    Stream<DynamicTest> suspendedVersionContractTests() {
        EService published = publishEService();
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN)
                .bringEServiceDescriptorToState(published, 1, EServiceDescriptorState.SUSPENDED);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asProducer()
                .on(ProducerEServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica stato sospeso della versione",
                                page -> {},
                                page -> Assertions.assertThat(page.versionStateChip().text().read())
                                        .as("Stato versione").containsIgnoringCase("sospes"))
                ));
    }

    @TestFactory
    @DisplayName("Verifica contratto dettaglio erogatore con e-service in archiviazione")
    Stream<DynamicTest> archivingEServiceContractTests() {
        publishEService();
        interopJourney.withProducer(PRODUCER, UserRole.ADMIN).archiveEService(GracePeriodDays.NUMBER_30);
        EService eService = entityStore.getLastOrThrow(EService.class);

        return asProducer()
                .on(ProducerEServiceDetailPage.class, firstVersionPath(eService))
                .tests(Stream.of(
                        new WebScenario<>("Verifica azione Annulla archiviazione e-service",
                                page -> {},
                                page -> page.cancelArchivingButton().readAndAssert(ProducerEServiceDetailPage.BTN_CANCEL_ARCHIVING))
                ));
    }

    private EService publishEService() {
        interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .createEService(eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false), EServiceDescriptorState.DRAFT)
                .updateDescriptor(eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(CONSUMER_THRESHOLD, TOTAL_THRESHOLD),
                        EServiceDescriptorState.PUBLISHED);
        return entityStore.getLastOrThrow(EService.class);
    }

    private WebContractStages.UserStage asProducer() {
        return webContractValidator.as(User.getTenantAdmin(PRODUCER), PRODUCER);
    }

    /**
     * Parametri di path del dettaglio erogatore della versione 1.
     */
    private static String[] firstVersionPath(EService eService) {
        return new String[]{eService.getId().toString(), eService.getDescriptorOrThrow(1).getId().toString()};
    }
}
