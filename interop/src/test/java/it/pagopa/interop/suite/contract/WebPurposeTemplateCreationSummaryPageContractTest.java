package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Chip;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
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
import it.pagopa.interop.web.purpose_template.infrastructure.page.PurposeTemplateCreationSummaryPage;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateSummaryGeneralInfoAccordion;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateSummaryLinkedResourceAccordion;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateSummaryRiskAnalysisAccordion;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                WebJUnitSuitConfig.class
        },
        properties = {
                "channel.web.browser=chrome",
                "channel.web.headless=true"
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebPurposeTemplateCreationSummaryPageContractTest {

    private static final String EXPECTED_EXIT_LINK_HREF = "/ui/it/fruizione/template-finalita";
    private static final String EXPECTED_CATALOG_ESERVICE_HREF_PREFIX = "/ui/it/catalogo-e-service/";

    private static final String EXPECTED_PAGE_TITLE = "Riepilogo";
    private static final String EXPECTED_STATUS_CHIP = "in bozza";

    private static final String EXPECTED_GENERAL_INFO_STEP = "1";
    private static final String EXPECTED_GENERAL_INFO_TITLE = "Informazioni generali";
    private static final String EXPECTED_DESCRIPTION_TITLE = "Descrizione";
    private static final String EXPECTED_PURPOSE_NAME_LABEL = "Nome finalità";
    private static final String EXPECTED_HANDLES_PERSONAL_DATA_LABEL = "Tratta dati personali";
    private static final String EXPECTED_TARGET_DESCRIPTION_LABEL = "A chi è rivolto";
    private static final String EXPECTED_THRESHOLD_TITLE = "Stime di carico";
    private static final String EXPECTED_THRESHOLD_LABEL = "Il tuo piano suggerito";
    private static final String EXPECTED_DAILY_CALLS_SUFFIX = "chiamate API/giorno";

    private static final String EXPECTED_LINKED_RESOURCES_STEP = "2";
    private static final String EXPECTED_LINKED_RESOURCES_TITLE = "E-service e template e-service suggeriti";
    private static final String EXPECTED_PROVIDED_BY_ESERVICE_PREFIX = " - e-service erogato da ";

    private static final String EXPECTED_RISK_ANALYSIS_STEP = "3";
    private static final String EXPECTED_RISK_ANALYSIS_TITLE = "Analisi del rischio";
    private static final String EXPECTED_RISK_ANALYSIS_PA_SECTION_TITLE = "Analisi del rischio (Pubbliche Amministrazioni)";
    private static final String EXPECTED_NOT_EDITABLE_CHIP = "Non modificabile";
    private static final String EXPECTED_READ_ANNOTATION_BUTTON = "Leggi le annotazioni";
    private static final String EXPECTED_ANNOTATION_SECTION_TITLE = "Annotazioni fornite dal creatore";

    private static final String EXPECTED_DELETE_DRAFT_BUTTON = "Elimina bozza";
    private static final String EXPECTED_EDIT_DRAFT_BUTTON = "Modifica bozza";
    private static final String EXPECTED_PUBLISH_BUTTON = "Pubblica";

    private static final String ARIA_EXPANDED = "aria-expanded";
    private static final String EXPANDED_TRUE = "true";
    private static final String EXPANDED_FALSE = "false";

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        EService createdEService = interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(Tenant.PAGO_PA, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .get(EService.class);

        PurposeTemplate purposeTemplate = interopJourney
                .withConsumer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .linkAgreement(AgreementState.ACTIVE)
                .createPurposeTemplate(Tenant.COMUNE_DI_MILANO, PurposeTemplateState.DRAFT)
                .linkEServiceToPurposeTemplate(createdEService)
                .addAnnotationToPurposeTemplateRiskAnalysisAnswer()
                .get(PurposeTemplate.class);

        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(PurposeTemplateCreationSummaryPage.class, purposeTemplate.getId().toString())
                .tests(Stream.of(
                        new WebScenario<>(
                                "Consumer purpose template creation summary page shows header, accordions, linked e-service, risk analysis with annotations and footer actions",
                                page -> {
                                },
                                page -> {
                                    assertHeaderAndNavigation(page);
                                    assertGeneralInfoAccordion(page.generalInfoAccordion(), purposeTemplate);
                                    assertLinkedResourceAccordion(page.linkedResourceAccordion(), createdEService);
                                    assertRiskAnalysisAccordion(page.riskAnalysisAccordion());
                                    assertFooterActions(page);
                                }
                        )
                ));
    }

    private void assertHeaderAndNavigation(PurposeTemplateCreationSummaryPage page) {
        WebNavigationAssertions.isActionLinkAbsent("Torna ai template");
        WebNavigationAssertions.isBreadcrumbsAbsent();

        assertThat(page.exitLink().exists(Gettable.FindPolicy.CLICKABLE))
                .as("The exit link must be clickable")
                .isTrue();
        assertThat(page.exitLink().read())
                .as("The exit link text must be correct")
                .contains("Esci");
        assertThat(page.exitLink().getHref())
                .as("The exit link href must be correct")
                .isEqualTo(EXPECTED_EXIT_LINK_HREF);

        page.pageTitle().readAndAssert(EXPECTED_PAGE_TITLE);
        assertThat(page.statusChip().exists(Gettable.FindPolicy.VISIBLE))
                .as("Status chip must be visible")
                .isTrue();
        page.statusChip().text().readAndAssert(EXPECTED_STATUS_CHIP);
    }

    private void assertGeneralInfoAccordion(
            PurposeTemplateSummaryGeneralInfoAccordion accordion,
            PurposeTemplate purposeTemplate
    ) {
        assertThat(accordion.exists(Gettable.FindPolicy.VISIBLE))
                .as("General Info accordion must be visible")
                .isTrue();
        assertThat(accordion.getAriaExpanded())
                .as("General Info accordion must be expanded initially")
                .isEqualTo(EXPANDED_TRUE);

        accordion.stepNumber().readAndAssert(EXPECTED_GENERAL_INFO_STEP);
        accordion.title().readAndAssert(EXPECTED_GENERAL_INFO_TITLE);

        accordion.descriptionSectionTitle().readAndAssert(EXPECTED_DESCRIPTION_TITLE);
        accordion.purposeNameLabel().readAndAssert(EXPECTED_PURPOSE_NAME_LABEL);
        accordion.purposeNameValue().readAndAssert(purposeTemplate.getTitle());

        accordion.handlesPersonalDataLabel().readAndAssert(EXPECTED_HANDLES_PERSONAL_DATA_LABEL);
        String expectedPersonalDataCopy = Boolean.TRUE.equals(purposeTemplate.getHandlesPersonalData()) ? "Sì" : "No";
        accordion.handlesPersonalDataValue().readAndAssert(expectedPersonalDataCopy);

        accordion.descriptionLabel().readAndAssert(EXPECTED_DESCRIPTION_TITLE);
        accordion.descriptionValue().readAndAssert(purposeTemplate.getDescription());

        accordion.targetDescriptionLabel().readAndAssert(EXPECTED_TARGET_DESCRIPTION_LABEL);
        accordion.targetDescriptionValue().readAndAssert(purposeTemplate.getTargetDescription());

        accordion.thresholdSectionTitle().readAndAssert(EXPECTED_THRESHOLD_TITLE);
        accordion.thresholdLabel().readAndAssert(EXPECTED_THRESHOLD_LABEL);
        String expectedDailyCalls = purposeTemplate.getPurposeDailyCalls() == null
                ? "- " + EXPECTED_DAILY_CALLS_SUFFIX
                : purposeTemplate.getPurposeDailyCalls() + " "
                + (purposeTemplate.getPurposeDailyCalls() == 1 ? "chiamata API/giorno" : EXPECTED_DAILY_CALLS_SUFFIX);
    }

    private void assertLinkedResourceAccordion(
            PurposeTemplateSummaryLinkedResourceAccordion accordion,
            EService createdEService
    ) {
        assertThat(accordion.exists(Gettable.FindPolicy.VISIBLE))
                .as("Linked resources accordion must be visible")
                .isTrue();
        accordion.stepNumber().readAndAssert(EXPECTED_LINKED_RESOURCES_STEP);
        accordion.title().readAndAssert(EXPECTED_LINKED_RESOURCES_TITLE);
        assertThat(accordion.getAriaExpanded())
                .as("Linked resources accordion must be collapsed initially")
                .isEqualTo(EXPANDED_FALSE);

        accordion.expandAndAwait();
        assertThat(accordion.getAriaExpanded())
                .as("Linked resources accordion must be expanded after click")
                .isEqualTo(EXPANDED_TRUE);

        PollingUtils.pollUntil(
                () -> !accordion.linkedResourceLinks().isEmpty(),
                Boolean.TRUE::equals,
                "Linked e-service links did not appear inside Linked Resources accordion"
        );

        String expectedHref = EXPECTED_CATALOG_ESERVICE_HREF_PREFIX
                + createdEService.getId()
                + "/"
                + createdEService.getActiveDescriptor().getId();

        List<Link> resourceLinks = accordion.linkedResourceLinks();
        Link linkedEServiceLink = resourceLinks.stream()
                .filter(link -> createdEService.getName().equals(link.read()))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "Expected linked e-service '" + createdEService.getName() + "' not found in accordion links"
                ));

        assertThat(linkedEServiceLink.exists(Gettable.FindPolicy.CLICKABLE))
                .as("Linked e-service link must be clickable")
                .isTrue();
        assertThat(linkedEServiceLink.getHref())
                .as("Linked e-service href must point to catalog descriptor")
                .isEqualTo(expectedHref);

        List<String> entryTexts = accordion.linkedResourceEntries().stream()
                .map(Label::read)
                .toList();
        assertThat(entryTexts)
                .as("Linked resources entries must include the e-service provider copy")
                .anySatisfy(text -> {
                    assertThat(text).contains(createdEService.getName());
                    assertThat(text).contains(EXPECTED_PROVIDED_BY_ESERVICE_PREFIX);
                    assertThat(text).containsIgnoringCase(Tenant.PAGO_PA.getName());
                });
    }

    private void assertRiskAnalysisAccordion(PurposeTemplateSummaryRiskAnalysisAccordion accordion) {
        assertThat(accordion.exists(Gettable.FindPolicy.VISIBLE))
                .as("Risk analysis accordion must be visible")
                .isTrue();
        accordion.stepNumber().readAndAssert(EXPECTED_RISK_ANALYSIS_STEP);
        accordion.title().readAndAssert(EXPECTED_RISK_ANALYSIS_TITLE);
        assertThat(accordion.getAriaExpanded())
                .as("Risk analysis accordion must be collapsed initially")
                .isEqualTo(EXPANDED_FALSE);

        accordion.expandAndAwait();
        assertThat(accordion.getAriaExpanded())
                .as("Risk analysis accordion must be expanded after click")
                .isEqualTo(EXPANDED_TRUE);

        accordion.riskAnalysisSectionTitle().readAndAssert(EXPECTED_RISK_ANALYSIS_PA_SECTION_TITLE);

        List<Label> questionItems = accordion.questionItems();
        assertThat(questionItems)
                .as("At least one risk analysis question item must be rendered")
                .isNotEmpty()
                .allSatisfy(item -> assertThat(item.read())
                        .as("Risk analysis question item text must not be blank")
                        .isNotBlank());

        List<String> answerTexts = accordion.answerBlocks().stream()
                .map(Label::read)
                .toList();
        assertThat(answerTexts)
                .as("Risk analysis must contain single/multi answers prefixed with 'Risposta:'")
                .anySatisfy(text -> assertThat(text).contains("Risposta:"));
        assertThat(answerTexts)
                .as("Risk analysis must contain suggested values answers prefixed with 'Risposte:'")
                .anySatisfy(text -> assertThat(text).contains("Risposte:"));

        List<String> questionTexts = questionItems.stream()
                .map(Label::read)
                .toList();
        assertThat(questionTexts)
                .as("Risk analysis FREETEXT suggested answers must render 'Opzione 1:'")
                .anySatisfy(text -> assertThat(text).contains("Opzione 1:"));

        List<Chip> notEditableChips = accordion.notEditableChips();
        assertThat(notEditableChips)
                .as("Non-editable SINGLE/MULTI answers must display 'Non modificabile' chip")
                .isNotEmpty()
                .allSatisfy(chip -> chip.text().readAndAssert(EXPECTED_NOT_EDITABLE_CHIP));

        List<Button> annotationButtons = accordion.readAnnotationButtons();
        assertThat(annotationButtons)
                .as("At least one 'Leggi le annotazioni' button must be present")
                .isNotEmpty();

        Button firstAnnotationButton = annotationButtons.get(0);
        assertThat(firstAnnotationButton.read())
                .as("Annotation toggle button copy")
                .contains(EXPECTED_READ_ANNOTATION_BUTTON);
        firstAnnotationButton.click();
        PollingUtils.pollUntil(
                () -> firstAnnotationButton.get(Gettable.FindPolicy.PRESENT)
                        .map(el -> el.getAttributes().get(ARIA_EXPANDED))
                        .orElse(null),
                EXPANDED_TRUE::equals,
                "Annotation accordion did not expand after click"
        );

        assertThat(accordion.annotationSectionTitles())
                .as("Expanded annotation section must show title 'Annotazioni fornite dal creatore'")
                .isNotEmpty()
                .anySatisfy(title -> assertThat(title.read()).contains(EXPECTED_ANNOTATION_SECTION_TITLE));

        assertThat(accordion.annotationDetailsContainers())
                .as("Expanded annotation container must contain non-blank annotation text")
                .isNotEmpty()
                .anySatisfy(container -> assertThat(container.read()).isNotBlank());
    }

    private void assertFooterActions(PurposeTemplateCreationSummaryPage page) {
        assertThat(page.deleteDraftButton().exists(Gettable.FindPolicy.VISIBLE))
                .as("Delete draft button must be visible")
                .isTrue();
        assertThat(page.deleteDraftButton().isDisabled())
                .as("Delete draft button must be enabled")
                .isFalse();
        page.deleteDraftButton().readAndAssert(EXPECTED_DELETE_DRAFT_BUTTON);

        assertThat(page.editDraftButton().exists(Gettable.FindPolicy.VISIBLE))
                .as("Edit draft button must be visible")
                .isTrue();
        assertThat(page.editDraftButton().isDisabled())
                .as("Edit draft button must be enabled")
                .isFalse();
        page.editDraftButton().readAndAssert(EXPECTED_EDIT_DRAFT_BUTTON);

        assertThat(page.publishButton().exists(Gettable.FindPolicy.VISIBLE))
                .as("Publish button must be visible")
                .isTrue();
        assertThat(page.publishButton().isDisabled())
                .as("Publish button must be enabled")
                .isFalse();
        page.publishButton().readAndAssert(EXPECTED_PUBLISH_BUTTON);
    }
}
