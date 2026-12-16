package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Tabs;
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
import it.pagopa.interop.web.purpose_template.infrastructure.page.ConsumerMyPurposeTemplateDetailsPage;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateDetailsTabPanel;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateDocumentationSection;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateGeneralInfoSection;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateLinkedResourcesSection;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateLinkedResourcesTabPanel;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateRiskAnalysisQuestionCard;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateRiskAnalysisTabPanel;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateThresholdSection;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateUpdateMetadataDrawer;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                WebJUnitSuitConfig.class
        },
        properties = {
                "channel.web.browser=chrome",
                "channel.web.headless=false"
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebConsumerMyPurposeTemplateDetailsPageContractTest {

    private static final String EXPECTED_BREADCRUMBS_PATH = "Fruizione/I miei template finalità/Gestisci template";
    private static final String EXPECTED_TABLIST_ARIA_LABEL =
            "Tre tab diverse per i dettagli del template della finalità, gli e-service collegati e l'analisi del rischio";
    private static final String DETAILS_TAB_LABEL = "Dettaglio template";
    private static final String LINKED_RESOURCES_TAB_LABEL = "E-service e template e-service suggeriti";
    private static final String RISK_ANALYSIS_TAB_LABEL = "Analisi del rischio";

    private static final String EXPECTED_LINKED_RESOURCES_DOC_HREF_SUFFIX =
            "/riferimenti-tecnici/template-finalita/relazione-tra-template-e-finalita";
    private static final List<String> EXPECTED_LINKED_RESOURCES_HEADERS =
            List.of("E-service o template e-service", "Tipo", "Nome erogatore", "");
    private static final String NO_RESULTS_MESSAGE = "Questa ricerca non ha prodotto risultati";
    private static final String NON_MATCHING_FILTER_QUERY = "non-existing-resource-xyz-99999";

    private static final String REQUIRED_FIELD_ERROR = "Campo richiesto";
    private static final String NAME_MIN_LENGTH_ERROR = "Questo campo deve contenere almeno 5 caratteri";

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        EService eService = interopJourney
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
                .linkEServiceToPurposeTemplate(eService)
//                .addAnnotationToPurposeTemplateRiskAnalysisAnswer()
                .get(PurposeTemplate.class);

        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(ConsumerMyPurposeTemplateDetailsPage.class, purposeTemplate.getId().toString())
                .tests(Stream.of(
                        new WebScenario<>(
                                "Consumer my purpose template details page verifies header, tabs, metadata drawer, linked resources and risk analysis",
                                page -> {
                                },
                                page -> assertSoftly(softly -> {
//                                    assertNavigationHeaderAndTabs(softly, page, purposeTemplate);
//                                    assertDetailsTab(softly, page, purposeTemplate);
                                    assertUpdateMetadataDrawer(softly, page, purposeTemplate);
                                    assertLinkedResourcesTab(softly, page, eService);
                                    assertRiskAnalysisTab(softly, page);
                                })
                        )
                ));
    }

    private void assertNavigationHeaderAndTabs(
            SoftAssertions softly,
            ConsumerMyPurposeTemplateDetailsPage page,
            PurposeTemplate purposeTemplate
    ) {
        page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
        WebNavigationAssertions.isActionLinkAbsent("Torna ai template", softly);
        softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                .as("NAV-01: Breadcrumbs should be present and in the correct order")
                .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));

        softly.assertThat(page.title().read())
                .as("HDR-01: Page title matches purpose template title")
                .isEqualTo(purposeTemplate.getTitle());

        softly.assertThat(page.statusChip().text().read())
                .as("HDR-02: Status chip text for PUBLISHED template")
                .isEqualTo("attivo");
        softly.assertThat(page.statusChip().isSuccess())
                .as("HDR-02: Status chip has success severity")
                .isTrue();

        softly.assertThat(page.useTemplateButton().exists(FindPolicy.VISIBLE))
                .as("ACT-01: 'Usa template' button visible")
                .isTrue();
        softly.assertThat(page.useTemplateButton().isDisabled())
                .as("ACT-01: 'Usa template' button enabled for matching PA tenantKind")
                .isFalse();
        softly.assertThat(page.useTemplateButton().read())
                .as("ACT-01: 'Usa template' button label")
                .isEqualTo("Usa template");

        softly.assertThat(page.suspendButton().exists(FindPolicy.VISIBLE))
                .as("ACT-02: 'Sospendi' button visible")
                .isTrue();
        softly.assertThat(page.suspendButton().isDisabled())
                .as("ACT-02: 'Sospendi' button enabled")
                .isFalse();
        softly.assertThat(page.suspendButton().read())
                .as("ACT-02: 'Sospendi' button label")
                .isEqualTo("Sospendi");

        softly.assertThat(page.archiveButton().exists(FindPolicy.VISIBLE))
                .as("ACT-03: 'Archivia' button visible")
                .isTrue();
        softly.assertThat(page.archiveButton().isDisabled())
                .as("ACT-03: 'Archivia' button enabled")
                .isFalse();
        softly.assertThat(page.archiveButton().read())
                .as("ACT-03: 'Archivia' button label")
                .isEqualTo("Archivia");

        softly.assertThat(page.deleteButton().exists(FindPolicy.VISIBLE))
                .as("ACT-04: 'Elimina' button absent in PUBLISHED state")
                .isFalse();
        softly.assertThat(page.activateButton().exists(FindPolicy.VISIBLE))
                .as("ACT-05: 'Attiva' button absent in PUBLISHED state")
                .isFalse();

        softly.assertThat(page.tabList().get(FindPolicy.VISIBLE)
                        .map(el -> el.getAttributes().get("aria-label"))
                        .orElse(""))
                .as("TAB-01: TabList aria-label")
                .isEqualTo(EXPECTED_TABLIST_ARIA_LABEL);

        List<Tabs.Tab> tabs = page.tabs().tabs();
        softly.assertThat(tabs)
                .as("TAB-02..04: Three tabs present")
                .hasSize(3);
        softly.assertThat(tabs.stream().map(Tabs.Tab::getLabel).toList())
                .as("TAB-02..04: Tab labels in exact order")
                .containsExactly(DETAILS_TAB_LABEL, LINKED_RESOURCES_TAB_LABEL, RISK_ANALYSIS_TAB_LABEL);

        softly.assertThat(page.detailsTabButton().isSelected())
                .as("TAB-02: Details tab selected initially")
                .isTrue();
        softly.assertThat(page.linkedResourcesTabButton().isSelected())
                .as("TAB-03: Linked resources tab unselected initially")
                .isFalse();
        softly.assertThat(page.riskAnalysisTabButton().isSelected())
                .as("TAB-04: Risk analysis tab unselected initially")
                .isFalse();
        softly.assertThat(page.linkedResourcesTabPanel().exists(FindPolicy.VISIBLE))
                .as("TAB-03: Linked resources panel hidden initially")
                .isFalse();
        softly.assertThat(page.riskAnalysisTabPanel().exists(FindPolicy.VISIBLE))
                .as("TAB-04: Risk analysis panel hidden initially")
                .isFalse();
    }

    private void assertDetailsTab(
            SoftAssertions softly,
            ConsumerMyPurposeTemplateDetailsPage page,
            PurposeTemplate purposeTemplate
    ) {
        PurposeTemplateDetailsTabPanel detailsTab = page.detailsTabPanel();

        PurposeTemplateGeneralInfoSection generalInfo = detailsTab.generalInfoSection();
        softly.assertThat(generalInfo.sectionTitle().read())
                .as("GEN-01: General info section title")
                .isEqualTo("Informazioni generali");
        softly.assertThat(generalInfo.nameAndDescriptionTitle().read())
                .as("GEN-02: Name and description subsection title")
                .isEqualTo("Nome, descrizione e destinatari");
        softly.assertThat(generalInfo.editMetadataButton().exists(FindPolicy.VISIBLE))
                .as("GEN-03: Edit metadata button visible")
                .isTrue();
        softly.assertThat(generalInfo.editMetadataButton().isDisabled())
                .as("GEN-03: Edit metadata button enabled")
                .isFalse();
        softly.assertThat(generalInfo.editMetadataButton().read())
                .as("GEN-03: Edit metadata button label")
                .isEqualTo("Modifica");

        softly.assertThat(generalInfo.purposeNameLabel().read())
                .as("GEN-04: Purpose name label")
                .isEqualTo("Nome della finalità");
        softly.assertThat(generalInfo.purposeNameValue().read())
                .as("GEN-05: Purpose name value")
                .isEqualTo(purposeTemplate.getTitle());

        softly.assertThat(generalInfo.purposeDescriptionLabel().read())
                .as("GEN-06: Purpose description label")
                .isEqualTo("Descrizione della finalità");
        softly.assertThat(generalInfo.purposeDescriptionValue().read())
                .as("GEN-07: Purpose description value")
                .isEqualTo(purposeTemplate.getDescription());

        softly.assertThat(generalInfo.targetDescriptionLabel().read())
                .as("GEN-08: Target description label")
                .isEqualTo("A chi è rivolto il template");
        softly.assertThat(generalInfo.targetDescriptionValue().read())
                .as("GEN-09: Target description value")
                .isEqualTo(purposeTemplate.getTargetDescription());

        softly.assertThat(generalInfo.specificationsTitle().read())
                .as("GEN-10: Specifications subsection title")
                .isEqualTo("Specifiche");
        softly.assertThat(generalInfo.creatorLabel().read())
                .as("GEN-11: Creator label")
                .isEqualTo("Realizzato da");
        softly.assertThat(generalInfo.creatorValue().read())
                .as("GEN-12: Creator value")
                .contains("Comune di Milano");
        softly.assertThat(generalInfo.targetTenantKindLabel().read())
                .as("GEN-13: Target tenant kind label")
                .isEqualTo("Destinato a");
        softly.assertThat(generalInfo.targetTenantKindValue().read())
                .as("GEN-14: Target tenant kind value")
                .isEqualTo("Pubbliche Amministrazioni");
        softly.assertThat(generalInfo.handlesPersonalDataLabel().read())
                .as("GEN-15: Handles personal data label")
                .isEqualTo("Tratta dati personali");
        softly.assertThat(generalInfo.handlesPersonalDataValue().read())
                .as("GEN-16: Handles personal data value")
                .isEqualTo("No");

        softly.assertThat(generalInfo.downloadRiskAnalysisButton().exists(FindPolicy.VISIBLE))
                .as("GEN-17: Download risk analysis button visible")
                .isTrue();
        softly.assertThat(generalInfo.downloadRiskAnalysisButton().isDisabled())
                .as("GEN-17: Download risk analysis button enabled")
                .isFalse();
        softly.assertThat(generalInfo.downloadRiskAnalysisButton().read())
                .as("GEN-17: Download risk analysis button label")
                .isEqualTo("Scarica analisi del rischio");

        PurposeTemplateLinkedResourcesSection linkedSection = detailsTab.linkedResourcesSection();
        softly.assertThat(linkedSection.sectionTitle().read())
                .as("LRS-01: Linked resources section title")
                .isEqualTo(LINKED_RESOURCES_TAB_LABEL);
        softly.assertThat(linkedSection.sectionDescription().read())
                .as("LRS-02: Linked resources section description")
                .isEqualTo("Qui trovi l’elenco degli e-service e dei template e-service suggeriti per questa finalità agevolata. Il template può essere usato anche per altri e-service non presenti nell’elenco.");
        softly.assertThat(linkedSection.viewLinkedResourcesButton().exists(FindPolicy.VISIBLE))
                .as("LRS-03: View linked resources button visible")
                .isTrue();
        softly.assertThat(linkedSection.viewLinkedResourcesButton().isDisabled())
                .as("LRS-03: View linked resources button enabled")
                .isFalse();
        softly.assertThat(linkedSection.viewLinkedResourcesButton().read())
                .as("LRS-03: View linked resources button label")
                .isEqualTo("Visualizza gli e-service e i template collegati");

        PurposeTemplateDocumentationSection documentationSection = detailsTab.documentationSection();
        softly.assertThat(documentationSection.sectionTitle().read())
                .as("DOC-01: Documentation section title")
                .isEqualTo("Documentazione");
        softly.assertThat(documentationSection.sectionDescription().read())
                .as("DOC-02: Documentation section description")
                .isEqualTo("Per questa analisi del rischio agevolata sono disponibili le seguenti linee guida.");
        softly.assertThat(documentationSection.documentsLabel().read())
                .as("DOC-03: Supporting documents label")
                .isEqualTo("Documenti a supporto");
        softly.assertThat(documentationSection.documentsValue().read())
                .as("DOC-04: Supporting documents default empty value")
                .isEqualTo("-");

        PurposeTemplateThresholdSection thresholdSection = detailsTab.thresholdSection();
        softly.assertThat(thresholdSection.sectionTitle().read())
                .as("THR-01: Threshold section title")
                .isEqualTo("Stima di carico suggerita");
        softly.assertThat(thresholdSection.sectionDescription().read())
                .as("THR-02: Threshold section description")
                .isEqualTo("Il numero di chiamate API/giorno che si stima di fare verso l’e-service dell’erogatore");
        softly.assertThat(thresholdSection.suggestedPlanCard().cardTitle().read())
                .as("THR-03: Suggested plan card title")
                .isEqualTo("Il piano suggerito");
        softly.assertThat(thresholdSection.suggestedPlanCard().cardSubtitle().read())
                .as("THR-04: Suggested plan card subtitle")
                .isEqualTo("Chiamate API/giorno");
        softly.assertThat(thresholdSection.suggestedPlanCard().dailyCallsValue().read())
                .as("THR-05: Suggested plan daily calls value")
                .isEqualTo(String.valueOf(purposeTemplate.getPurposeDailyCalls()));
    }

    private void assertUpdateMetadataDrawer(
            SoftAssertions softly,
            ConsumerMyPurposeTemplateDetailsPage page,
            PurposeTemplate purposeTemplate
    ) {
        PurposeTemplateUpdateMetadataDrawer drawer = page.updateMetadataDrawer();
        page.detailsTabPanel().generalInfoSection().editMetadataButton().click();
        drawer.awaitOpened();

        try {
//            softly.assertThat(drawer.drawerTitle().read())
//                    .as("DRW-01: Drawer title")
//                    .isEqualTo("Modifica nome, descrizione e destinatari");
//            softly.assertThat(drawer.drawerDescription().read())
//                    .as("DRW-02: Drawer description")
//                    .isEqualTo("Qui puoi aggiornare il nome, la descrizione e i destinatari del template finalità.");
//
//            softly.assertThat(drawer.nameField().getLabelText())
//                    .as("DRW-03: Name field label")
//                    .startsWith("Nome del template");
//            softly.assertThat(drawer.nameField().read())
//                    .as("DRW-03: Name field prefilled value")
//                    .isEqualTo(purposeTemplate.getTitle());
//            softly.assertThat(drawer.nameField().getHelperText("name-helper-text"))
//                    .as("DRW-03: Name field helper text")
//                    .isEqualTo("Min 5 caratteri, max 60 caratteri");
//
//            softly.assertThat(drawer.descriptionField().getLabelText())
//                    .as("DRW-04: Description field label")
//                    .startsWith("Descrizione del template");
//            softly.assertThat(drawer.descriptionField().read())
//                    .as("DRW-04: Description field prefilled value")
//                    .isEqualTo(purposeTemplate.getDescription());
//            softly.assertThat(drawer.descriptionField().getHelperText("description-helper-text"))
//                    .as("DRW-04: Description field helper text")
//                    .isEqualTo("Min 10 caratteri, max 250 caratteri");
//
//            softly.assertThat(drawer.targetField().getLabelText())
//                    .as("DRW-05: Target field label")
//                    .startsWith("A chi è rivolto il template?");
//            softly.assertThat(drawer.targetField().read())
//                    .as("DRW-05: Target field prefilled value")
//                    .isEqualTo(purposeTemplate.getTargetDescription());
//            softly.assertThat(drawer.targetField().getHelperText("target-helper-text"))
//                    .as("DRW-05: Target field helper text")
//                    .isEqualTo("Min 10 caratteri, max 250 caratteri");
//
//            softly.assertThat(drawer.saveEditsButton().exists(FindPolicy.VISIBLE))
//                    .as("DRW-06: Save edits button visible")
//                    .isTrue();
//            softly.assertThat(drawer.saveEditsButton().isDisabled())
//                    .as("DRW-06: Save edits button enabled")
//                    .isFalse();
//            softly.assertThat(drawer.saveEditsButton().read())
//                    .as("DRW-06: Save edits button label")
//                    .isEqualTo("Salva modifiche");
//
//            softly.assertThat(drawer.closeButton().exists(FindPolicy.VISIBLE))
//                    .as("DRW-07: Close drawer button visible")
//                    .isTrue();
//            softly.assertThat(drawer.closeButton().isDisabled())
//                    .as("DRW-07: Close drawer button enabled")
//                    .isFalse();
//
//            drawer.nameField().cleanAndAssert();
//            drawer.saveEditsButton().click();

            PollingUtils.pollUntil(
                    () -> REQUIRED_FIELD_ERROR.equals(drawer.nameField().getErrorMessage("purposeTitle-error")),
                    errorVisible -> errorVisible,
                    "Required field validation error did not appear for empty template name"
            );
            softly.assertThat(drawer.nameField().getErrorMessage("purposeTitle-error"))
                    .as("DRW-03: Name required validation error")
                    .isEqualTo(REQUIRED_FIELD_ERROR);

            drawer.nameField().cleanAndWriteAndAssert("abcd");
            drawer.saveEditsButton().click();
//            PollingUtils.pollUntil(
//                    () -> NAME_MIN_LENGTH_ERROR.equals(drawer.nameField().getErrorMessage("name-helper-text")),
//                    errorVisible -> errorVisible,
//                    "Min length validation error did not appear for short template name"
//            );
//            softly.assertThat(drawer.nameField().getErrorMessage("name-helper-text"))
//                    .as("DRW-03: Name minLength validation error (< 5 chars)")
//                    .isEqualTo(NAME_MIN_LENGTH_ERROR);
        } finally {
            drawer.close();
            drawer.awaitClosed();
        }
    }

    private void assertLinkedResourcesTab(
            SoftAssertions softly,
            ConsumerMyPurposeTemplateDetailsPage page,
            EService eService
    ) {
        page.detailsTabPanel().linkedResourcesSection().viewLinkedResourcesButton().click();
        PollingUtils.pollUntil(
                () -> page.linkedResourcesTabButton().isSelected()
                        && page.linkedResourcesTabPanel().exists(FindPolicy.VISIBLE),
                active -> active,
                "Linked resources tab did not become active after clicking CTA"
        );

        PurposeTemplateLinkedResourcesTabPanel linkedTab = page.linkedResourcesTabPanel();
        softly.assertThat(linkedTab.sectionTitle().read())
                .as("LRT-01: Linked resources tab title")
                .isEqualTo(LINKED_RESOURCES_TAB_LABEL);
        softly.assertThat(linkedTab.sectionDescription().read())
                .as("LRT-02: Linked resources tab description")
                .isEqualTo("L’ente ha definito un elenco di e-service per cui è suggerito usare la finalità agevolata. Il fruitore ha facoltà di utilizzare questo template anche per e-service che non compaiono nella lista. Link alla documentazione");

        softly.assertThat(linkedTab.documentationLink().exists(FindPolicy.VISIBLE))
                .as("LRT-03: Documentation link visible")
                .isTrue();
        softly.assertThat(linkedTab.documentationLink().read())
                .as("LRT-03: Documentation link text")
                .isEqualTo("Link alla documentazione");
        softly.assertThat(linkedTab.documentationLink().getHref())
                .as("LRT-03: Documentation link href")
                .endsWith(EXPECTED_LINKED_RESOURCES_DOC_HREF_SUFFIX);

        softly.assertThat(linkedTab.editButton().exists(FindPolicy.VISIBLE))
                .as("LRT-04: Edit linked resources button visible")
                .isTrue();
        softly.assertThat(linkedTab.editButton().isDisabled())
                .as("LRT-04: Edit linked resources button enabled in PUBLISHED state")
                .isFalse();
        softly.assertThat(linkedTab.editButton().read())
                .as("LRT-04: Edit linked resources button label")
                .isEqualTo("Modifica");

        softly.assertThat(linkedTab.resourceNameFilter().getLabelText())
                .as("LRT-05: Resource name filter label")
                .isEqualTo("Nome e-service o template");
        softly.assertThat(linkedTab.providerFilter().getLabelText())
                .as("LRT-06: Provider filter label")
                .isEqualTo("Cerca per erogatore");
        softly.assertThat(linkedTab.searchButton().exists(FindPolicy.VISIBLE))
                .as("LRT-07: Search button visible")
                .isTrue();
        softly.assertThat(linkedTab.searchButton().read())
                .as("LRT-07: Search button label")
                .isEqualTo("Cerca");

        softly.assertThat(linkedTab.resourcesTable().getColumnHeaders())
                .as("LRT-08: Linked resources table column headers")
                .containsExactlyElementsOf(EXPECTED_LINKED_RESOURCES_HEADERS);

        List<List<String>> rows = linkedTab.resourcesTable().readCurrentRows();
        softly.assertThat(rows)
                .as("LRT-09: Linked E-service row present for PagoPA S.p.A.")
                .anySatisfy(row -> {
                    softly.assertThat(row.get(0)).isEqualTo(eService.getName());
                    softly.assertThat(row.get(1)).isEqualTo("E-service");
                    softly.assertThat(row.get(2)).isEqualTo("PagoPA S.p.A.");
                });

        softly.assertThat(linkedTab.warningAlert().exists(FindPolicy.VISIBLE))
                .as("LRT-11: Warning alert absent in nominal scenario")
                .isFalse();

        linkedTab.resourceNameFilter().cleanAndWriteAndAssert(NON_MATCHING_FILTER_QUERY);
        linkedTab.searchButton().click();
        PollingUtils.pollUntil(
                () -> linkedTab.noResultsLabel().exists(FindPolicy.VISIBLE),
                emptyVisible -> emptyVisible,
                "Empty state message did not appear after filtering with non-matching resource name"
        );
        softly.assertThat(linkedTab.noResultsLabel().read())
                .as("LRT-10: Empty search result message")
                .isEqualTo(NO_RESULTS_MESSAGE);
    }

    private void assertRiskAnalysisTab(
            SoftAssertions softly,
            ConsumerMyPurposeTemplateDetailsPage page
    ) {
        page.riskAnalysisTabButton().click();
        PollingUtils.pollUntil(
                () -> page.riskAnalysisTabButton().isSelected()
                        && page.riskAnalysisTabPanel().exists(FindPolicy.VISIBLE),
                active -> active,
                "Risk analysis tab did not become active"
        );

        PurposeTemplateRiskAnalysisTabPanel riskAnalysisTab = page.riskAnalysisTabPanel();
        softly.assertThat(riskAnalysisTab.sectionTitle().read())
                .as("RAT-01: Risk analysis section title for PA")
                .isEqualTo("Analisi del rischio (Pubbliche Amministrazioni)");

        List<PurposeTemplateRiskAnalysisQuestionCard> questionCards = riskAnalysisTab.questionCards();
        softly.assertThat(questionCards)
                .as("RAT-02: At least one risk analysis question card present")
                .isNotEmpty();

        if (!questionCards.isEmpty()) {
            softly.assertThat(questionCards.get(0).questionText().read())
                    .as("RAT-02: Question text not blank")
                    .isNotBlank();
            softly.assertThat(questionCards)
                    .as("RAT-03: At least one non-editable question chip present")
                    .anySatisfy(card -> {
                        softly.assertThat(card.notEditableChip().exists(FindPolicy.VISIBLE)).isTrue();
                        softly.assertThat(card.notEditableChip().text().read()).isEqualTo("Non modificabile");
                    });
            softly.assertThat(questionCards)
                    .as("RAT-04: Each card displays answer label")
                    .allSatisfy(card -> softly.assertThat(card.answerSectionText().read())
                            .containsAnyOf("Risposta:", "Risposte:"));

            var annotatedCard = questionCards.stream()
                    .filter(card -> card.readAnnotationsButton().exists(FindPolicy.VISIBLE))
                    .findFirst();
            softly.assertThat(annotatedCard)
                    .as("RAT-05: At least one question card with 'Leggi le annotazioni' trigger present")
                    .isPresent();
            annotatedCard.ifPresent(card -> {
                softly.assertThat(card.readAnnotationsButton().read())
                        .as("RAT-05: Annotations accordion trigger label")
                        .contains("Leggi le annotazioni");
                card.readAnnotationsButton().click();
                PollingUtils.pollUntil(
                        () -> card.annotationTitle().exists(FindPolicy.VISIBLE),
                        expanded -> expanded,
                        "Annotation details did not expand after clicking 'Leggi le annotazioni'"
                );
                softly.assertThat(card.annotationTitle().read())
                        .as("RAT-06: Annotation title")
                        .isEqualTo("Annotazioni fornite dal creatore");
                softly.assertThat(card.annotationText().read())
                        .as("RAT-06: Annotation text not blank")
                        .isNotBlank();
            });
        }
    }
}
