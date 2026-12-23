package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplate;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplateState;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.infrastructure.suit.utils.WebNavigationAssertions;
import it.pagopa.interop.web.purpose.infrastructure.page.component.PurposeTemplateCatalogDetailsTab;
import it.pagopa.interop.web.purpose.infrastructure.page.component.PurposeTemplateCatalogLinkedResourcesTab;
import it.pagopa.interop.web.purpose.infrastructure.page.component.PurposeTemplateCatalogRiskAnalysisTab;
import it.pagopa.interop.web.purpose.infrastructure.page.component.PurposeTemplateRiskAnalysisQuestionItem;
import it.pagopa.interop.web.purpose_template.infrastructure.page.ConsumerPurposeTemplateDetailsPage;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                WebJUnitSuitConfig.class
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebConsumerPurposeTemplateDetailsPageContractTest {
    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private static final String EXPECTED_BREADCRUMBS_PATH = "Fruizione/Tutti i template finalità/Visualizza template";

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        EService eservice = interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(Tenant.PAGO_PA, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .get(EService.class);

        interopJourney
                .withConsumer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .linkAgreement(AgreementState.ACTIVE);

        PurposeTemplate purposeTemplate = interopJourney
                .withProducer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .createPurposeTemplate(Tenant.COMUNE_DI_MILANO, PurposeTemplateState.PUBLISHED)
                .linkEServiceToPurposeTemplate(eservice)
                .get(PurposeTemplate.class);

        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(ConsumerPurposeTemplateDetailsPage.class, purposeTemplate.getId().toString())
                .tests(Stream.of(scenario(purposeTemplate, eservice)));
    }

    private WebScenario<ConsumerPurposeTemplateDetailsPage> scenario(
            PurposeTemplate purposeTemplate,
            EService eservice
    ) {
        return new WebScenario<>(
                "Consumer purpose template details page displays expected header, tabs, details, linked resources and risk analysis",
                page -> {
                },
                page -> assertSoftly(softly -> {
                    // 1. Header & Navigazione
                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                    WebNavigationAssertions.isActionLinkAbsent("Torna ai template");
                    softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                            .as("Breadcrumbs should be present and in the correct order")
                            .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));

                    softly.assertThat(page.pageTitle().read())
                            .as("The page title must be correct")
                            .isEqualTo(purposeTemplate.getTitle());

                    softly.assertThat(page.statusChip().text().read())
                            .as("Status chip text")
                            .isEqualTo("attivo");
                    softly.assertThat(page.statusChip().isSuccess())
                            .as("Status chip should have success style")
                            .isTrue();

                    softly.assertThat(page.useTemplateButton().read())
                            .as("Use template button text")
                            .isEqualTo("Usa template");
                    softly.assertThat(page.useTemplateButton().isDisabled())
                            .as("Use template button should be enabled")
                            .isFalse();

                    softly.assertThat(page.suspendButton().exists())
                            .as("Suspend button should not be present on catalog details page")
                            .isFalse();
                    softly.assertThat(page.archiveButton().exists())
                            .as("Archive button should not be present on catalog details page")
                            .isFalse();

                    // 2. Stato iniziale Tab
                    softly.assertThat(page.detailsTabButton().read())
                            .as("Details tab label")
                            .isEqualTo("Dettaglio template");
                    softly.assertThat(page.linkedResourcesTabButton().read())
                            .as("Linked resources tab label")
                            .isEqualTo("E-service e template e-service suggeriti");
                    softly.assertThat(page.riskAnalysisTabButton().read())
                            .as("Risk analysis tab label")
                            .isEqualTo("Analisi del rischio");

                    softly.assertThat(page.detailsTabButton().isSelected())
                            .as("Details tab should be selected initially")
                            .isTrue();
                    softly.assertThat(page.linkedResourcesTabButton().isSelected())
                            .as("Linked resources tab should not be selected initially")
                            .isFalse();
                    softly.assertThat(page.riskAnalysisTabButton().isSelected())
                            .as("Risk analysis tab should not be selected initially")
                            .isFalse();

                    // 3. Tab 1 - Dettaglio template
                    PurposeTemplateCatalogDetailsTab detailsTab = page.detailsTabPanel();

                    softly.assertThat(detailsTab.generalInfoSectionTitle().read())
                            .as("General info section title")
                            .isEqualTo("Informazioni generali");
                    softly.assertThat(detailsTab.nameDescriptionTargetsSubsectionTitle().read())
                            .as("Name, description and targets subsection title")
                            .isEqualTo("Nome, descrizione e destinatari");
                    softly.assertThat(detailsTab.purposeTitleLabel().read())
                            .as("Purpose title label")
                            .isEqualTo("Nome della finalità");
                    softly.assertThat(detailsTab.purposeTitleValue().read())
                            .as("Purpose title value")
                            .isEqualTo(purposeTemplate.getTitle());
                    softly.assertThat(detailsTab.purposeDescriptionLabel().read())
                            .as("Purpose description label")
                            .isEqualTo("Descrizione della finalità");
                    softly.assertThat(detailsTab.purposeDescriptionValue().read())
                            .as("Purpose description value")
                            .isEqualTo(purposeTemplate.getDescription());
                    softly.assertThat(detailsTab.targetDescriptionLabel().read())
                            .as("Target description label")
                            .isEqualTo("A chi è rivolto il template");
                    softly.assertThat(detailsTab.targetDescriptionValue().read())
                            .as("Target description value")
                            .isEqualTo(purposeTemplate.getTargetDescription());

                    softly.assertThat(detailsTab.specificationsSubsectionTitle().read())
                            .as("Specifications subsection title")
                            .isEqualTo("Specifiche");
                    softly.assertThat(detailsTab.createdByLabel().read())
                            .as("Created by label")
                            .isEqualTo("Realizzato da");
                    softly.assertThat(detailsTab.createdByValue().read())
                            .as("Created by value")
                            .isEqualTo("Comune di Milano");
                    softly.assertThat(detailsTab.intendedForLabel().read())
                            .as("Intended for label")
                            .isEqualTo("Destinato a");
                    softly.assertThat(detailsTab.intendedForValue().read())
                            .as("Intended for value")
                            .isEqualTo("Pubbliche Amministrazioni");
                    softly.assertThat(detailsTab.handlesPersonalDataLabel().read())
                            .as("Handles personal data label")
                            .isEqualTo("Tratta dati personali");
                    String expectedPersonalData = Boolean.TRUE.equals(purposeTemplate.getHandlesPersonalData()) ? "Sì" : "No";
                    softly.assertThat(detailsTab.handlesPersonalDataValue().read())
                            .as("Handles personal data value")
                            .isEqualTo(expectedPersonalData);

                    softly.assertThat(detailsTab.downloadRiskAnalysisButton().read())
                            .as("Download risk analysis button text")
                            .contains("Scarica analisi del rischio");
                    softly.assertThat(detailsTab.editMetadataButton().exists())
                            .as("Edit metadata button should not be present on catalog details page")
                            .isFalse();

                    softly.assertThat(detailsTab.linkedResourcesSectionTitle().read())
                            .as("Linked resources section title")
                            .isEqualTo("E-service e template e-service suggeriti");
                    softly.assertThat(detailsTab.linkedResourcesSectionDescription().read())
                            .as("Linked resources section description")
                            .isNotBlank();
                    softly.assertThat(detailsTab.viewLinkedResourcesButton().read())
                            .as("View linked resources CTA button text")
                            .contains("Visualizza gli e-service e i template collegati");

                    softly.assertThat(detailsTab.documentationSectionTitle().read())
                            .as("Documentation section title")
                            .isEqualTo("Documentazione");
                    softly.assertThat(detailsTab.documentationSectionDescription().read())
                            .as("Documentation section description")
                            .isNotBlank();
                    softly.assertThat(detailsTab.supportDocumentsLabel().read())
                            .as("Support documents label")
                            .isEqualTo("Documenti a supporto");
                    softly.assertThat(detailsTab.supportDocumentsValue().read())
                            .as("Support documents value")
                            .isEqualTo("-");

                    softly.assertThat(detailsTab.loadEstimateSectionTitle().read())
                            .as("Load estimate section title")
                            .isEqualTo("Stima di carico suggerita");
                    softly.assertThat(detailsTab.loadEstimateSectionDescription().read())
                            .as("Load estimate section description")
                            .isNotBlank();
                    softly.assertThat(detailsTab.suggestedPlanTitle().read())
                            .as("Suggested plan card title")
                            .isEqualTo("Il piano suggerito");
                    softly.assertThat(detailsTab.suggestedPlanUnitLabel().read())
                            .as("Suggested plan unit label")
                            .isEqualTo("Chiamate API/giorno");
                    softly.assertThat(detailsTab.suggestedPlanDailyCallsValue().read())
                            .as("Suggested plan daily calls value")
                            .isEqualTo(String.valueOf(purposeTemplate.getPurposeDailyCalls()));

                    // 4. Transizione al Tab 2 tramite CTA nel Tab 1
                    detailsTab.viewLinkedResourcesButton().click();

                    softly.assertThat(page.linkedResourcesTabButton().isSelected())
                            .as("Linked resources tab should be selected after clicking CTA")
                            .isTrue();
                    softly.assertThat(page.detailsTabButton().isSelected())
                            .as("Details tab should not be selected after clicking CTA")
                            .isFalse();

                    PurposeTemplateCatalogLinkedResourcesTab linkedResourcesTab = page.linkedResourcesTabPanel();

                    softly.assertThat(linkedResourcesTab.sectionTitle().read())
                            .as("Linked resources tab section title")
                            .isEqualTo("E-service e template e-service suggeriti");
                    softly.assertThat(linkedResourcesTab.sectionDescription().read())
                            .as("Linked resources tab section description")
                            .isNotBlank();
                    softly.assertThat(linkedResourcesTab.documentationLink().read())
                            .as("Documentation link text")
                            .isEqualTo("Link alla documentazione");
                    softly.assertThat(linkedResourcesTab.documentationLink().getHref())
                            .as("Documentation link href")
                            .isNotBlank();
                    softly.assertThat(linkedResourcesTab.editLinkedResourcesButton().exists())
                            .as("Edit linked resources button should not be present on catalog details page")
                            .isFalse();

                    softly.assertThat(linkedResourcesTab.resourceNameFilter().getLabelText())
                            .as("Resource name filter label")
                            .isEqualTo("Nome e-service o template");
                    softly.assertThat(linkedResourcesTab.providerFilter().getLabelText())
                            .as("Provider filter label")
                            .isEqualTo("Cerca per erogatore");
                    softly.assertThat(linkedResourcesTab.searchButton().read())
                            .as("Search button text")
                            .isEqualTo("Cerca");

                    softly.assertThat(linkedResourcesTab.linkedResourcesTable().getColumnHeaders())
                            .as("Linked resources table column headers")
                            .contains("E-service o template e-service", "Tipo", "Nome erogatore");

                    List<List<String>> rows = linkedResourcesTab.linkedResourcesTable().readCurrentRows();
                    softly.assertThat(rows)
                            .as("Linked resources table should contain the linked e-service row")
                            .anySatisfy(row -> {
                                softly.assertThat(row).anyMatch(cell -> cell.contains(eservice.getName()));
                                softly.assertThat(row).contains("E-service", "PagoPA S.p.A.");
                            });

                    // Verifica stato vuoto tramite filtro con stringa inesistente
                    linkedResourcesTab.resourceNameFilter().fill("nessun-risultato-" + UUID.randomUUID());
                    linkedResourcesTab.searchButton().click();
                    softly.assertThat(linkedResourcesTab.noResultsLabel().read())
                            .as("Empty search results message")
                            .isEqualTo("Questa ricerca non ha prodotto risultati");

                    // 5. Transizione al Tab 3 - Analisi del rischio
                    page.riskAnalysisTabButton().click();

                    softly.assertThat(page.riskAnalysisTabButton().isSelected())
                            .as("Risk analysis tab should be selected")
                            .isTrue();

                    PurposeTemplateCatalogRiskAnalysisTab riskAnalysisTab = page.riskAnalysisTabPanel();

                    softly.assertThat(riskAnalysisTab.sectionTitle().read())
                            .as("Risk analysis section title")
                            .isEqualTo("Analisi del rischio (Pubbliche Amministrazioni)");

                    List<PurposeTemplateRiskAnalysisQuestionItem> questions = riskAnalysisTab.questionItems();
                    softly.assertThat(questions)
                            .as("Risk analysis question items should not be empty")
                            .isNotEmpty();

                    softly.assertThat(questions)
                            .as("At least one risk analysis question should show the 'Non modificabile' chip")
                            .anyMatch(item -> item.notEditableChip().exists()
                                    && "Non modificabile".equals(item.notEditableChip().text().read()));

                    softly.assertThat(questions)
                            .as("Risk analysis questions should display 'Risposta:' or 'Risposte:'")
                            .anyMatch(item -> {
                                if (!item.answerSection().exists()) {
                                    return false;
                                }
                                String answerText = item.answerSection().read();
                                return answerText.startsWith("Risposta:") || answerText.startsWith("Risposte:");
                            });
                })
        );
    }

}
