package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Stepper;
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
import it.pagopa.interop.web.purpose_template.infrastructure.page.PurposeTemplateCreationPage;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateAddAnnotationDrawer;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateEditLinkedResourcesStep;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateEditRiskAnalysisStep;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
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
        },
        properties = {
                "channel.web.browser=chrome",
                "channel.web.headless=true"
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebConsumerPurposeTemplateEditPageContractTest {

    private static final String EXPECTED_EXIT_LINK_HREF = "/ui/it/fruizione/template-finalita";
    private static final String EXPECTED_PAGE_TITLE = "Crea template finalità";

    private static final List<String> EXPECTED_STEPPER_LABELS = List.of(
            "Informazioni generali",
            "E-service e template e-service suggeriti",
            "Analisi del rischio"
    );

    private static final String STEP1_SECTION_TITLE = "Informazioni generali";
    private static final String NAME_LABEL = "Nome finalità";
    private static final String NAME_HELPER_TEXT = "Min 5 caratteri, max 60 caratteri";
    private static final String DESCRIPTION_LABEL = "Descrizione finalità (richiesto)";
    private static final String DESCRIPTION_HELPER_TEXT = "Min 10 caratteri, max 250 caratteri";
    private static final String TARGET_DESCRIPTION_LABEL = "A chi è rivolto il template (richiesto)";
    private static final String TARGET_DESCRIPTION_HELPER_TEXT = "Min 10 caratteri, max 250 caratteri";
    private static final String DAILY_CALLS_LABEL = "Quante chiamate API/giorno suggerisci al fruitore? (opzionale)";
    private static final String FREE_OF_CHARGE_SWITCH_LABEL = "Ho diritto all’utilizzo dell’e-service a titolo gratuito";
    private static final String FREE_OF_CHARGE_REASON_LABEL = "Spiega perché puoi usare l’e-service a titolo gratuito (richiesto)";
    private static final String FREE_OF_CHARGE_REASON_HELPER_TEXT =
            "Indica se lo fai in base a un’esenzione o a un’esclusione prevista dalla legge, oppure per un altro motivo. Min 10, max 250 caratteri";

    private static final String ERROR_REQUIRED = "Campo richiesto";
    private static final String ERROR_MIN_5 = "Questo campo deve contenere almeno 5 caratteri";
    private static final String ERROR_MIN_10 = "Questo campo deve contenere almeno 10 caratteri";

    private static final String STEP2_SECTION_TITLE = "E-service e template e-service suggeriti per questo template";
    private static final String STEP2_SECTION_DESCRIPTION =
            "Qui puoi selezionare degli e-service o dei template e-service che suggerisci per questa finalità agevolata. Potrai farlo anche dopo la pubblicazione della finalità.";
    private static final String STEP2_AUTOCOMPLETE_LABEL = "E-service o template e-service suggeriti";
    private static final String STEP2_ESERVICE_SUBTITLE =
            "Puoi inserire e-service che hanno un trattamento dei dati personali simile a quello che hai indicato.";

    private static final String STEP3_SECTION_TITLE = "Analisi del rischio";
    private static final String STEP3_SECTION_DESCRIPTION =
            "Le domande del questionario varieranno in base alle risposte fornite man mano. Modificando la risposta a una domanda precedente, le successive domande potrebbero variare.";
    private static final String STEP3_PERSONAL_DATA_TITLE = "Trattamento dati personali";
    private static final String STEP3_PERSONAL_DATA_TRUE_CONTENT = "Hai dichiarato di trattare dati personali";
    private static final String STEP3_PERSONAL_DATA_FALSE_CONTENT = "Hai dichiarato di non trattare dati personali";
    private static final String STEP3_PERSONAL_DATA_WARNING =
            "Attenzione non inserire dati personali all’interno dei campi liberi di testo";
    private static final String STEP3_ASSIGN_TO_USERS_LABEL =
            "Assegna la compilazione di questo elemento all’utilizzatore del template";

    private static final String DRAWER_TITLE = "Aggiungi annotazioni";
    private static final String DRAWER_DESCRIPTION_SNIPPET = "Fornisci all’utilizzatore indicazioni";
    private static final String DRAWER_ANNOTATION_LABEL = "Annotazioni";
    private static final String DRAWER_ANNOTATION_EMPTY_ERROR = "L'annotazione non può essere vuota.";

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> consumerPurposeTemplateEditPageContract() {
        EService eservice = interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(Tenant.PAGO_PA, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .get(EService.class);

        interopJourney
                .withConsumer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .linkAgreement(eservice, AgreementState.ACTIVE);

        PurposeTemplate purposeTemplate = interopJourney
                .withProducer(Tenant.COMUNE_DI_MILANO)
                .createPurposeTemplate(Tenant.COMUNE_DI_MILANO, PurposeTemplateState.DRAFT)
                .get(PurposeTemplate.class);
        UUID purposeTemplateId = purposeTemplate.getId();

        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(PurposeTemplateCreationPage.class, purposeTemplateId.toString())
                .tests(Stream.of(singleContractScenario(purposeTemplate)));
    }

    private WebScenario<PurposeTemplateCreationPage> singleContractScenario(PurposeTemplate purposeTemplate) {
        return new WebScenario<>(
                "Consumer purpose template edit wizard validates header, stepper, all steps, annotation drawer and exit dialog",
                page -> {
                },
                page -> {
                    assertSoftly(softly -> {
                        assertPhaseAHeaderAndStepper(softly, page);
                        assertPhaseBGeneralInfoStep(softly, page, purposeTemplate);
                        assertPhaseCLinkedResourcesStep(softly, page);
                        assertPhaseDRiskAnalysisStep(softly, page, purposeTemplate);
                    });
                    assertPhaseEExitConfirmationDialog(page);
                }
        );
    }

    private void assertPhaseAHeaderAndStepper(SoftAssertions softly, PurposeTemplateCreationPage page) {
        WebNavigationAssertions.isBreadcrumbsAbsent();
        WebNavigationAssertions.isActionLinkAbsent("Torna ai template di finalità");

        softly.assertThat(page.exitLink().exists(Gettable.FindPolicy.CLICKABLE))
                .as("Exit link must be clickable")
                .isTrue();
        softly.assertThat(page.exitLink().read())
                .as("Exit link text")
                .isEqualTo("Esci");
        softly.assertThat(page.exitLink().getHref())
                .as("Exit link href")
                .isEqualTo(EXPECTED_EXIT_LINK_HREF);
        softly.assertThat(page.pageTitle().read())
                .as("Page title")
                .isEqualTo(EXPECTED_PAGE_TITLE);

        assertStepperState(softly, page.stepper(), 0);
    }

    private void assertPhaseBGeneralInfoStep(
            SoftAssertions softly,
            PurposeTemplateCreationPage page,
            PurposeTemplate purposeTemplate
    ) {
        softly.assertThat(page.sectionTitle().read())
                .as("Step 1 section title")
                .isEqualTo(STEP1_SECTION_TITLE);

        String initialTitle = page.nameField().read();
        String initialDescription = page.descriptionField().read();
        String initialTargetDescription = page.targetDescriptionField().read();
        String initialDailyCalls = page.dailyCallsField().read();

        softly.assertThat(page.nameField().getLabelText())
                .as("Name field label")
                .isEqualTo(NAME_LABEL);
        softly.assertThat(page.nameField().getHelperText("purposeTitle-infoLabel"))
                .as("Name field helper text")
                .isEqualTo(NAME_HELPER_TEXT);
        softly.assertThat(initialTitle)
                .as("Purpose template name is not blank")
                .isNotBlank();
        softly.assertThat(initialTitle)
                .as("Name field initial value")
                .isEqualTo(purposeTemplate.getTitle());

        softly.assertThat(page.descriptionField().getLabelText())
                .as("Description field label")
                .isEqualTo(DESCRIPTION_LABEL);
        softly.assertThat(page.descriptionField().getHelperText("purposeDescription-infoLabel"))
                .as("Description field helper text")
                .isEqualTo(DESCRIPTION_HELPER_TEXT);
        softly.assertThat(initialDescription)
                .as("Purpose template description is readable")
                .isNotNull();

        softly.assertThat(page.targetDescriptionField().getLabelText())
                .as("Target description field label")
                .isEqualTo(TARGET_DESCRIPTION_LABEL);
        softly.assertThat(page.targetDescriptionField().getHelperText("targetDescription-infoLabel"))
                .as("Target description field helper text")
                .isEqualTo(TARGET_DESCRIPTION_HELPER_TEXT);

        softly.assertThat(page.dailyCallsField().getLabelText())
                .as("Daily calls field label")
                .isEqualTo(DAILY_CALLS_LABEL);

        softly.assertThat(page.freeOfChargeSwitch().get())
                .as("Free-of-charge switch is present")
                .isPresent();
        softly.assertThat(page.freeOfChargeSwitchLabel().read())
                .as("Free-of-charge switch label")
                .isEqualTo(FREE_OF_CHARGE_SWITCH_LABEL);

        page.freeOfChargeSwitch().setChecked(true);
        softly.assertThat(page.freeOfChargeSwitch().isChecked())
                .as("Free-of-charge switch is checked")
                .isTrue();
        softly.assertThat(page.freeOfChargeExplanationField().exists())
                .as("Free-of-charge explanation field visible when switch is ON")
                .isTrue();
        softly.assertThat(page.freeOfChargeExplanationField().getLabelText())
                .as("Free-of-charge explanation field label")
                .startsWith(FREE_OF_CHARGE_REASON_LABEL);
        softly.assertThat(page.freeOfChargeExplanationField().getHelperText("purposeFreeOfChargeReason-infoLabel"))
                .as("Free-of-charge explanation field helper text")
                .isEqualTo(FREE_OF_CHARGE_REASON_HELPER_TEXT);

        page.freeOfChargeSwitch().setChecked(false);
        softly.assertThat(page.freeOfChargeSwitch().isChecked())
                .as("Free-of-charge switch is not checked")
                .isFalse();
        softly.assertThat(page.freeOfChargeExplanationField().exists())
                .as("Free-of-charge explanation field hidden when switch is OFF")
                .isFalse();

        // Client-side validation: required & min-length
        page.nameField().fill("");
        page.descriptionField().fill("breve");
        page.targetDescriptionField().fill("breve");
        page.saveDraftAndContinueButton().click();

        softly.assertThat(page.nameField().getErrorMessage("purposeTitle-error"))
                .as("Name field required error message")
                .isEqualTo(ERROR_REQUIRED);
        softly.assertThat(page.descriptionField().getErrorMessage("purposeDescription-error"))
                .as("Description field min-length error message")
                .isEqualTo(ERROR_MIN_10);
        softly.assertThat(page.targetDescriptionField().getErrorMessage("targetDescription-error"))
                .as("Target description field min-length error message")
                .isEqualTo(ERROR_MIN_10);
        softly.assertThat(page.stepper().steps().get(0).isActiveOnLabel())
                .as("Must remain on Step 1 when validation fails")
                .isTrue();

        page.nameField().fill("abc");
        page.saveDraftAndContinueButton().click();
        softly.assertThat(page.nameField().getErrorMessage("purposeTitle-error"))
                .as("Name field min-length error message")
                .isEqualTo(ERROR_MIN_5);
        softly.assertThat(page.stepper().steps().get(0).isActiveOnLabel())
                .as("Must remain on Step 1 when name is below 5 chars")
                .isTrue();

        // Restore valid values and proceed to Step 2
        page.nameField().fill(initialTitle);
        page.descriptionField().fill(initialDescription);
        page.targetDescriptionField().fill(initialTargetDescription);
        if (initialDailyCalls != null && !initialDailyCalls.isEmpty()) {
            page.dailyCallsField().fill(initialDailyCalls);
        }
        page.saveDraftAndContinueButton().click();
    }

    private void assertPhaseCLinkedResourcesStep(SoftAssertions softly, PurposeTemplateCreationPage page) {
        PurposeTemplateEditLinkedResourcesStep step2 = page.linkedResourcesStep();
        step2.assertLoaded();

        assertStepperState(softly, page.stepper(), 1);

        softly.assertThat(step2.sectionTitle().read())
                .as("Step 2 section title")
                .isEqualTo(STEP2_SECTION_TITLE);
        softly.assertThat(step2.sectionDescription().read())
                .as("Step 2 section description")
                .isEqualTo(STEP2_SECTION_DESCRIPTION);
        softly.assertThat(step2.resourceAutocompleteField().getLabelText())
                .as("Step 2 autocomplete label")
                .isEqualTo(STEP2_AUTOCOMPLETE_LABEL);
        softly.assertThat(step2.eserviceSelectionSubtitle().read())
                .as("Step 2 e-service selection subtitle")
                .isEqualTo(STEP2_ESERVICE_SUBTITLE);

        softly.assertThat(step2.saveResourceButton().read())
                .as("Step 2 save resource button label")
                .isEqualTo("Salva");
        softly.assertThat(step2.saveResourceButton().isDisabled())
                .as("Step 2 save resource button must be initially disabled")
                .isTrue();

        softly.assertThat(step2.backButton().read())
                .as("Step 2 back button label")
                .isEqualTo("Indietro");
        softly.assertThat(step2.backButton().isDisabled())
                .as("Step 2 back button must be enabled")
                .isFalse();

        softly.assertThat(step2.saveDraftAndContinueButton().read())
                .as("Step 2 save draft and continue button label")
                .isEqualTo("Salva bozza e prosegui");
        softly.assertThat(step2.saveDraftAndContinueButton().isDisabled())
                .as("Step 2 save draft and continue button must be enabled")
                .isFalse();

        step2.saveDraftAndContinueButton().click();
    }

    private void assertPhaseDRiskAnalysisStep(
            SoftAssertions softly,
            PurposeTemplateCreationPage page,
            PurposeTemplate purposeTemplate
    ) {
        PurposeTemplateEditRiskAnalysisStep step3 = page.riskAnalysisStep();
        step3.assertLoaded();

        assertStepperState(softly, page.stepper(), 2);

        softly.assertThat(step3.sectionTitle().read())
                .as("Step 3 section title")
                .isEqualTo(STEP3_SECTION_TITLE);
        softly.assertThat(step3.sectionDescription().read())
                .as("Step 3 section description")
                .isEqualTo(STEP3_SECTION_DESCRIPTION);
        softly.assertThat(step3.personalDataTitle().read())
                .as("Step 3 personal data title")
                .isEqualTo(STEP3_PERSONAL_DATA_TITLE);

        String expectedPersonalDataContent = Boolean.FALSE.equals(purposeTemplate.getHandlesPersonalData())
                ? STEP3_PERSONAL_DATA_FALSE_CONTENT
                : STEP3_PERSONAL_DATA_TRUE_CONTENT;
        softly.assertThat(step3.personalDataContent().read())
                .as("Step 3 personal data content")
                .isEqualTo(expectedPersonalDataContent);

        softly.assertThat(step3.personalDataWarningAlert().message().read())
                .as("Step 3 personal data warning alert message")
                .isEqualTo(STEP3_PERSONAL_DATA_WARNING);

        var assignSwitchLabels = step3.assignToUsersSwitchLabels();
        softly.assertThat(assignSwitchLabels)
                .as("Step 3 assign-to-users switch labels must be present")
                .isNotEmpty();
        assignSwitchLabels.forEach(label ->
                softly.assertThat(label.read())
                        .as("Assign-to-users switch label")
                        .isEqualTo(STEP3_ASSIGN_TO_USERS_LABEL)
        );

        List<Button> addAnnotationButtons = step3.addAnnotationButtons();
        softly.assertThat(addAnnotationButtons)
                .as("Step 3 add-annotation buttons must be present")
                .isNotEmpty();

        Button firstEnabledAnnotationButton = addAnnotationButtons.stream()
                .filter(button -> !button.isDisabled())
                .findFirst()
                .orElseThrow(() -> new AssertionError("No enabled 'Aggiungi annotazioni' button found in Step 3"));

        firstEnabledAnnotationButton.click();
        PurposeTemplateAddAnnotationDrawer drawer = step3.addAnnotationDrawer();
        drawer.awaitOpened();

        softly.assertThat(drawer.title().read())
                .as("Add annotation drawer title")
                .isEqualTo(DRAWER_TITLE);
        softly.assertThat(drawer.description().read())
                .as("Add annotation drawer description")
                .contains(DRAWER_DESCRIPTION_SNIPPET);
        softly.assertThat(drawer.questionLabel().read())
                .as("Add annotation drawer question label prefix")
                .startsWith("Domanda:");
        softly.assertThat(drawer.annotationField().getLabelText())
                .as("Add annotation drawer field label")
                .isEqualTo(DRAWER_ANNOTATION_LABEL);

        drawer.addButton().click();
        softly.assertThat(drawer.annotationField().getErrorMessage("annotation.text-error"))
                .as("Add annotation drawer empty validation error")
                .isEqualTo(DRAWER_ANNOTATION_EMPTY_ERROR);

        drawer.closeButton().click();
        drawer.awaitClosed();

        softly.assertThat(step3.backButton().read())
                .as("Step 3 back button label")
                .isEqualTo("Indietro");
        softly.assertThat(step3.backButton().isDisabled())
                .as("Step 3 back button must be enabled")
                .isFalse();

        softly.assertThat(step3.saveDraftAndContinueButton().read())
                .as("Step 3 save draft and continue button label")
                .isEqualTo("Salva bozza e prosegui");
        softly.assertThat(step3.saveDraftAndContinueButton().isDisabled())
                .as("Step 3 save draft and continue button must be enabled")
                .isFalse();
    }

    /**
     * Navigates back to Step 1, dirties the form, and verifies the exit confirmation dialog:
     * "Torna alla compilazione" keeps the user on the page, "Esci" redirects to the purpose templates list.
     * Must be the last step of the scenario because it navigates away.
     */
    private void assertPhaseEExitConfirmationDialog(PurposeTemplateCreationPage page) {
        page.riskAnalysisStep().backButton().click();
        page.linkedResourcesStep().assertLoaded();
        page.linkedResourcesStep().backButton().click();

        PollingUtils.pollUntil(
                () -> page.nameField().exists(Gettable.FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "Step 1 did not reload after navigating back"
        );

        String pageUrl = currentUrl();
        page.nameField().fill("test");
        page.exitLink().click();

        var dialog = page.exitConfirmationDialog();
        dialog.awaitOpened();
        dialog.assertLoaded();
        Assertions.assertThat(dialog.backToEditingButton().isDisabled())
                .as("Back to editing button must be enabled")
                .isFalse();
        Assertions.assertThat(dialog.exitButton().isDisabled())
                .as("Exit button must be enabled")
                .isFalse();

        dialog.backToEditingButton().click();
        dialog.awaitClosed();
        Assertions.assertThat(currentUrl())
                .as("User must stay on the same page after cancelling exit")
                .isEqualTo(pageUrl);

        page.exitLink().click();
        dialog.awaitOpened();
        dialog.exitButton().click();
        PollingUtils.pollUntil(
                WebConsumerPurposeTemplateEditPageContractTest::currentUrl,
                url -> url.endsWith(EXPECTED_EXIT_LINK_HREF.replace("/ui/it", "")),
                "User was not redirected to the purpose templates list"
        );
    }

    private void assertStepperState(SoftAssertions softly, Stepper stepper, int activeStepIndex) {
        List<Stepper.Step> steps = stepper.steps();
        softly.assertThat(steps)
                .as("Stepper must have 3 steps")
                .hasSize(EXPECTED_STEPPER_LABELS.size());

        for (int i = 0; i < Math.min(steps.size(), EXPECTED_STEPPER_LABELS.size()); i++) {
            softly.assertThat(steps.get(i).label().read())
                    .as("Step %d label", i + 1)
                    .isEqualTo(EXPECTED_STEPPER_LABELS.get(i));
            softly.assertThat(steps.get(i).isActiveOnLabel())
                    .as("Step %d active state", i + 1)
                    .isEqualTo(i == activeStepIndex);
        }
    }

    private static String currentUrl() {
        return WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0).getLocation().getUrl();
    }
}

