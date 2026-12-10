package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.infrastructure.suit.component.RadioButton;
import it.pagopa.infrastructure.suit.component.RadioGroup;
import it.pagopa.infrastructure.suit.component.Stepper;
import it.pagopa.infrastructure.suit.component.TextField;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerEServiceTemplateCreatePage;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.GeneralInfoCreateStep;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.SignalHubCreateSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.TemplateInfoSection;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.general_data_form.EServiceDetailsSection;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.purpose.infrastructure.page.ConsumerPurposeEditPage;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
class WebProducerEServiceTemplateCreatePageContractTest {

    private static final Tenant TARGET_TENANT = Tenant.COMUNE_DI_MILANO;
    private static final String EXPECTED_EXIT_LINK_HREF = "/ui/it/erogazione/template-eservice";

    private static final String PAGE_TITLE = "Crea template di e-service";
    private static final String REQUIRED_FIELDS_TEXT = "*Campi obbligatori";

    private static final List<String> EXPECTED_FOUR_STEP_LABELS = List.of(
            "Informazioni generali", "Soglie e attributi", "Specifiche tecniche", "Informazioni aggiuntive"
    );
    private static final List<String> EXPECTED_FIVE_STEP_LABELS = List.of(
            "Informazioni generali", "Finalità", "Soglie e attributi", "Specifiche tecniche", "Informazioni aggiuntive"
    );

    private static final String TEMPLATE_INFO_TITLE = "Informazioni sul template";
    private static final String NAME_MAX_LENGTH = "45";
    private static final String INTENDED_TARGET_MAX_LENGTH = "250";
    private static final String DESCRIPTION_MAX_LENGTH = "400";

    private static final String DETAILS_SECTION_TITLE = "Dettagli dell'e-service";
    private static final String EXCHANGE_MODE_QUESTION = "In che modo vuoi scambiare i dati dell’e-service?";
    private static final String TECHNOLOGY_QUESTION = "Con quale tecnologia è costruita la tua API?";
    private static final String DATA_FLOW_QUESTION = "L’e-service eroga o riceve dati?";
    private static final String PERSONAL_DATA_DELIVER_QUESTION = "L’e-service eroga dati personali?";
    private static final String PERSONAL_DATA_RECEIVE_QUESTION = "L’e-service riceve dati personali?";
    private static final String SYNC_LABEL = "Sincrono (standard)";
    private static final String ASYNC_LABEL = "Asincrono / massivo (in differita)";
    private static final String REST_LABEL = "REST";
    private static final String SOAP_LABEL = "SOAP";
    private static final String DELIVER_LABEL = "Eroga";
    private static final String RECEIVE_LABEL = "Riceve";

    private static final String SIGNAL_HUB_TITLE = "Signal Hub";
    private static final String SIGNAL_HUB_PRIMARY_LABEL =
            "Suggerisci a chi userà questo template di segnalare le variazioni dei dati con Signal Hub";
    private static final String SAVE_DRAFT_BUTTON_LABEL = "Salva bozza e prosegui";

    private static final String REQUIRED_FIELD_ERROR = "Campo richiesto";
    private static final String NAME_MIN_LENGTH_ERROR = "Questo campo deve contenere almeno 5 caratteri";
    private static final String MIN_10_CHARS_ERROR = "Questo campo deve contenere almeno 10 caratteri";

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @DisplayName("Producer e-service template create page UI contract")
    Stream<DynamicTest> producerEServiceTemplateCreatePageContract() {
        User adminUser = User.getTenantAdmin(TARGET_TENANT);

        return webContractValidator
                .as(adminUser, TARGET_TENANT)
                .on(ProducerEServiceTemplateCreatePage.class)
                .tests(Stream.of(producerEServiceTemplateCreateScenario()));
    }

    private WebScenario<ProducerEServiceTemplateCreatePage> producerEServiceTemplateCreateScenario() {
        return new WebScenario<>(
                "Producer e-service template create page exposes expected initial copy, dynamic details rules and client-side validations",
                page -> {
                },
                page -> assertSoftly(softly -> {
                    assertHeaderAndBreadcrumbsAndStepper(softly, page);
                    assertTemplateInfoInitialState(softly, page.generalInfoStep().templateInfoSection());
                    assertEServiceDetailsInitialState(softly, page.generalInfoStep().eServiceDetailsSection());
                    assertSignalHubAndSubmitInitialState(softly, page.generalInfoStep());
                    assertDetailsDynamicInteractions(softly, page);
                    assertClientSideValidations(softly, page);

                    //--Start assertions for QA-18872 - QA-19844
                    assertExitDialog(page);
                    //--End assertions for QA-18872 - QA-19844
                })
        );
    }

    /**
     * Verifies the exit confirmation dialog after editing a field: "Torna alla compilazione" keeps the user
     * on the page, "Esci" returns to the purposes list. Must be the last step of a scenario because it navigates away.
     */
    private void assertExitDialog(ProducerEServiceTemplateCreatePage page) {
        String pageUrl = currentUrl();
        page.generalInfoStep().templateInfoSection().nameInput().fill("test");
        page.exitLink().click();

        var dialog = page.exitConfirmationDialog();
        dialog.awaitOpened();
        dialog.assertLoaded();
        Assertions.assertThat(dialog.backToEditingButton().isDisabled()).as("Back to editing must be enabled").isFalse();
        Assertions.assertThat(dialog.exitButton().isDisabled()).as("Exit must be enabled").isFalse();

        dialog.backToEditingButton().click();
        dialog.awaitClosed();
        Assertions.assertThat(currentUrl()).as("User must stay on the same page").isEqualTo(pageUrl);

        page.exitLink().click();
        dialog.awaitOpened();
        dialog.exitButton().click();
        PollingUtils.pollUntil(
                WebProducerEServiceTemplateCreatePageContractTest::currentUrl,
                url -> url.endsWith(EXPECTED_EXIT_LINK_HREF.replace("/ui/it", "")),
                "User was not redirected to the consumer purposes list"
        );
    }

    private static String currentUrl() {
        return WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0).getLocation().getUrl();
    }

    private void assertHeaderAndBreadcrumbsAndStepper(
            SoftAssertions softly,
            ProducerEServiceTemplateCreatePage page
    ) {
        //--Start assertions for QA-18872 - QA-19844
        backButtonAbsenceCheck();
        breadcrumbsAbsenceCheck();
        Assertions.assertThat(page.exitLink().exists(Gettable.FindPolicy.CLICKABLE)).as("The exit link must be clickable").isTrue();
        Assertions.assertThat(page.exitLink().read()).as("The exit link text must be correct").contains("Esci");
        Assertions.assertThat(page.exitLink().getHref()).as("The exit link must be correct").isEqualTo(EXPECTED_EXIT_LINK_HREF);
        //--End assertions for QA-18872 - QA-19844

        softly.assertThat(page.pageTitle().exists(FindPolicy.VISIBLE))
                .as("HDR-01: Page title h1 visible")
                .isTrue();
        softly.assertThat(page.pageTitle().read())
                .as("HDR-01: Page title copy")
                .isEqualTo(PAGE_TITLE);

        softly.assertThat(page.requiredFieldsLabel().exists(FindPolicy.VISIBLE))
                .as("HDR-02: Required fields label visible")
                .isTrue();
        softly.assertThat(page.requiredFieldsLabel().read())
                .as("HDR-02: Required fields label copy")
                .isEqualTo(REQUIRED_FIELDS_TEXT);

        assertStepperState(softly, page.stepper(), EXPECTED_FOUR_STEP_LABELS, List.of("1", "2", "3", "4"), "STP-01");
    }

    private static void backButtonAbsenceCheck (){
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='Torna ai template']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back to purposes link should not be present").isFalse();
    }

    private static void breadcrumbsAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//nav[contains(@class, 'MuiBreadcrumbs-root')]"),
                        Gettable.FindPolicy.PRESENT))
                .as("Breadcrumbs should not be present").isFalse();
    }

    private void assertStepperState(
            SoftAssertions softly,
            Stepper stepper,
            List<String> expectedLabels,
            List<String> expectedNumbers,
            String requirementId
    ) {
        var stepperElement = stepper.get(FindPolicy.VISIBLE);
        softly.assertThat(stepperElement)
                .as("%s: Stepper visible", requirementId)
                .isPresent();
        stepperElement.ifPresent(el -> softly.assertThat(el.getAttributes())
                .as("%s: Stepper role=list", requirementId)
                .containsEntry("role", "list"));

        List<Stepper.Step> steps = stepper.steps();
        softly.assertThat(steps)
                .as("%s: Stepper steps count", requirementId)
                .hasSize(expectedLabels.size());

        softly.assertThat(steps.stream().map(step -> step.number().read()).toList())
                .as("%s: Step numbers", requirementId)
                .containsExactlyElementsOf(expectedNumbers);
        softly.assertThat(steps.stream().map(step -> step.label().read()).toList())
                .as("%s: Step labels", requirementId)
                .containsExactlyElementsOf(expectedLabels);

        for (int i = 0; i < steps.size(); i++) {
            Stepper.Step step = steps.get(i);
            boolean expectedActive = i == 0;
            softly.assertThat(step.isActiveOnLabel())
                    .as("%s: Step %d active state", requirementId, i + 1)
                    .isEqualTo(expectedActive);
            var stepElement = step.get(FindPolicy.VISIBLE);
            softly.assertThat(stepElement)
                    .as("%s: Step %d visible", requirementId, i + 1)
                    .isPresent();
            int stepIndex = i;
            stepElement.ifPresent(el -> {
                String ariaCurrent = el.getAttributes().get("aria-current");
                if (stepIndex == 0) {
                    softly.assertThat(ariaCurrent)
                            .as("%s: First step aria-current", requirementId)
                            .isEqualTo("step");
                } else {
                    softly.assertThat(ariaCurrent)
                            .as("%s: Step %d aria-current absent", requirementId, stepIndex + 1)
                            .isNull();
                }
            });
        }
    }

    private void assertTemplateInfoInitialState(SoftAssertions softly, TemplateInfoSection section) {
        softly.assertThat(section.exists(FindPolicy.VISIBLE))
                .as("INF-01: Template info section card visible")
                .isTrue();
        softly.assertThat(section.sectionTitle().read())
                .as("INF-01: Template info section title")
                .isEqualTo(TEMPLATE_INFO_TITLE);

        assertInitialTextField(softly, section.nameInput(), "name-infoLabel", "name-error", NAME_MAX_LENGTH, "INF-02");
        assertInitialTextField(softly, section.intendedTargetInput(), "intendedTarget-infoLabel", "intendedTarget-error", INTENDED_TARGET_MAX_LENGTH, "INF-03");
        assertInitialTextField(softly, section.descriptionInput(), "description-infoLabel", "description-error", DESCRIPTION_MAX_LENGTH, "INF-04");
    }

    private void assertInitialTextField(
            SoftAssertions softly,
            TextField field,
            String helperId,
            String errorId,
            String expectedMaxLength,
            String requirementId
    ) {
        softly.assertThat(field.getLabelText())
                .as("%s: Field label present", requirementId)
                .isNotBlank();
        var element = field.get(FindPolicy.VISIBLE);
        softly.assertThat(element)
                .as("%s: Field visible", requirementId)
                .isPresent();
        element.ifPresent(el -> {
            Map<String, String> attrs = el.getAttributes();
            softly.assertThat(attrs)
                    .as("%s: Field enabled", requirementId)
                    .doesNotContainKey("disabled");
            softly.assertThat(attrs.get("maxlength"))
                    .as("%s: Field maxlength", requirementId)
                    .isEqualTo(expectedMaxLength);
        });
        softly.assertThat(field.read())
                .as("%s: Field initially empty", requirementId)
                .isEmpty();
        softly.assertThat(field.getHelperText(helperId))
                .as("%s: Field helper text present", requirementId)
                .isNotBlank();
        softly.assertThat(field.getErrorMessage(errorId))
                .as("%s: Field error text initially absent", requirementId)
                .isNullOrEmpty();
    }

    private void assertEServiceDetailsInitialState(SoftAssertions softly, EServiceDetailsSection section) {
        softly.assertThat(section.exists(FindPolicy.VISIBLE))
                .as("DET-01: EService details section visible")
                .isTrue();
        softly.assertThat(section.title().read())
                .as("DET-01: EService details section title")
                .isEqualTo(DETAILS_SECTION_TITLE);
        softly.assertThat(section.generalAlert().exists(FindPolicy.VISIBLE))
                .as("DET-01: General warning alert is not visible")
                .isFalse();

        softly.assertThat(section.exchangeModeQuestion().read())
                .as("DET-02: Exchange mode question")
                .contains(EXCHANGE_MODE_QUESTION);
        assertRadioGroupState(softly, "asyncExchange", section.asyncExchange(),
                List.of(SYNC_LABEL, ASYNC_LABEL), List.of(SYNC_LABEL), "DET-02");

        softly.assertThat(section.technologyQuestion().read())
                .as("DET-03: Technology question")
                .contains(TECHNOLOGY_QUESTION);
        assertRadioGroupState(softly, "technology", section.technology(),
                List.of(REST_LABEL, SOAP_LABEL), List.of(REST_LABEL), "DET-03");

        softly.assertThat(section.dataFlowQuestion().read())
                .as("DET-05: Data flow question")
                .contains(DATA_FLOW_QUESTION);
        assertRadioGroupState(softly, "mode", section.mode(),
                List.of(DELIVER_LABEL, RECEIVE_LABEL), List.of(DELIVER_LABEL), "DET-05");
        softly.assertThat(section.mode().isDisabled())
                .as("DET-05: Mode radio group initially enabled")
                .isFalse();

        softly.assertThat(section.personalDataQuestion().read())
                .as("DET-06: Personal data question")
                .contains(PERSONAL_DATA_DELIVER_QUESTION);
        assertRadioGroupState(softly, "personalData", section.personalData(),
                List.of("Eroga dati personali", "Non eroga dati personali"), List.of(), "DET-06");

        softly.assertThat(section.soapAsyncAlert().exists(FindPolicy.VISIBLE))
                .as("DET-04: SOAP async alert initially hidden")
                .isFalse();
    }

    private void assertRadioGroupState(
            SoftAssertions softly,
            String groupName,
            RadioGroup group,
            List<String> expectedLabels,
            List<String> expectedSelectedLabels,
            String requirementId
    ) {
        List<RadioButton> buttons = group.radioButtons();
        softly.assertThat(buttons.stream().map(RadioButton::getLabel).toList())
                .as("%s: %s radio group options", requirementId, groupName)
                .containsExactlyInAnyOrderElementsOf(expectedLabels);
        softly.assertThat(buttons.stream().filter(RadioButton::isSelected).map(RadioButton::getLabel).toList())
                .as("%s: %s selected radio options", requirementId, groupName)
                .containsExactlyElementsOf(expectedSelectedLabels);
    }

    private void assertSignalHubAndSubmitInitialState(SoftAssertions softly, GeneralInfoCreateStep step) {
        SignalHubCreateSection signalHub = step.signalHubSection();
        softly.assertThat(signalHub.exists(FindPolicy.VISIBLE))
                .as("SH-01: Signal Hub section visible")
                .isTrue();
        softly.assertThat(signalHub.title().read())
                .as("SH-01: Signal Hub section title")
                .isEqualTo(SIGNAL_HUB_TITLE);
        softly.assertThat(signalHub.switchPrimaryLabel().read())
                .as("SH-02: Signal Hub switch primary label")
                .isEqualTo(SIGNAL_HUB_PRIMARY_LABEL);
        softly.assertThat(signalHub.switchDescription().read())
                .as("SH-02: Signal Hub switch description present")
                .isNotBlank();
        softly.assertThat(signalHub.pushNotificationsLink().exists(FindPolicy.VISIBLE))
                .as("SH-02: Signal Hub push notifications link visible")
                .isTrue();
        softly.assertThat(signalHub.signalHubSwitch().isChecked())
                .as("SH-03: Signal Hub switch initially unchecked")
                .isFalse();
        softly.assertThat(signalHub.signalHubSwitch().isDisabled())
                .as("SH-03: Signal Hub switch initially enabled")
                .isFalse();

        softly.assertThat(step.saveDraftButton().exists(FindPolicy.VISIBLE))
                .as("ACT-01: Save draft button visible")
                .isTrue();
        softly.assertThat(step.saveDraftButton().isDisabled())
                .as("ACT-01: Save draft button initially enabled")
                .isFalse();
        softly.assertThat(step.saveDraftButton().read())
                .as("ACT-01: Save draft button copy")
                .isEqualTo(SAVE_DRAFT_BUTTON_LABEL);
    }

    private void assertDetailsDynamicInteractions(
            SoftAssertions softly,
            ProducerEServiceTemplateCreatePage page
    ) {
        EServiceDetailsSection details = page.generalInfoStep().eServiceDetailsSection();

        details.mode().select(RECEIVE_LABEL);
        PollingUtils.pollUntil(
                () -> page.stepper().steps().size() == 5
                        && details.personalDataQuestion().read().contains(PERSONAL_DATA_RECEIVE_QUESTION),
                updated -> updated,
                "Stepper did not update to 5 steps or personalData legend did not update after selecting 'Riceve'"
        );
        assertStepperState(softly, page.stepper(), EXPECTED_FIVE_STEP_LABELS, List.of("1", "2", "3", "4", "5"), "STP-02");
        softly.assertThat(details.personalDataQuestion().read())
                .as("DET-07: Personal data question updates for RECEIVE mode")
                .contains(PERSONAL_DATA_RECEIVE_QUESTION);
        assertRadioGroupState(softly, "personalData", details.personalData(),
                List.of("Riceve dati personali", "Non riceve dati personali"), List.of(), "DET-07");

        details.asyncExchange().select(ASYNC_LABEL);
        details.technology().select(SOAP_LABEL);
        PollingUtils.pollUntil(
                () -> details.soapAsyncAlert().exists(FindPolicy.VISIBLE)
                        && DELIVER_LABEL.equals(details.mode().getSelected())
                        && details.mode().isDisabled(),
                updated -> updated,
                "SOAP async alert did not appear or mode was not forced/disabled to 'Eroga'"
        );
        softly.assertThat(details.soapAsyncAlert().exists(FindPolicy.VISIBLE))
                .as("DET-04: SOAP async alert visible when Asincrono + SOAP selected")
                .isTrue();
        softly.assertThat(details.mode().getSelected())
                .as("DET-05: Mode forced to 'Eroga' when Asincrono + SOAP selected")
                .isEqualTo(DELIVER_LABEL);
        softly.assertThat(details.mode().isDisabled())
                .as("DET-05: Mode radio group disabled when Asincrono + SOAP selected")
                .isTrue();

        details.asyncExchange().select(SYNC_LABEL);
        details.technology().select(REST_LABEL);
        PollingUtils.pollUntil(
                () -> !details.soapAsyncAlert().exists(FindPolicy.VISIBLE)
                        && !details.mode().isDisabled(),
                restored -> restored,
                "Mode or SOAP async alert did not restore after switching back to Sincrono + REST"
        );
    }

    private void assertClientSideValidations(
            SoftAssertions softly,
            ProducerEServiceTemplateCreatePage page
    ) {
        GeneralInfoCreateStep step = page.generalInfoStep();
        TemplateInfoSection templateInfo = step.templateInfoSection();
        EServiceDetailsSection details = step.eServiceDetailsSection();

        step.saveDraftButton().click();
        PollingUtils.pollUntil(
                () -> !templateInfo.nameInput().getErrorMessage("name-error").isBlank()
                        && !templateInfo.intendedTargetInput().getErrorMessage("intendedTarget-error").isBlank()
                        && !templateInfo.descriptionInput().getErrorMessage("description-error").isBlank()
                        && !details.personalData().getErrorMessage().isBlank(),
                errorsVisible -> errorsVisible,
                "Required field validation errors did not appear on empty submit"
        );

        softly.assertThat(templateInfo.nameInput().getErrorMessage("name-error"))
                .as("VAL-01: Name required validation error")
                .isEqualTo(REQUIRED_FIELD_ERROR);
        softly.assertThat(templateInfo.intendedTargetInput().getErrorMessage("intendedTarget-error"))
                .as("VAL-02: Intended target required validation error")
                .isEqualTo(REQUIRED_FIELD_ERROR);
        softly.assertThat(templateInfo.descriptionInput().getErrorMessage("description-error"))
                .as("VAL-03: Description required validation error")
                .isEqualTo(REQUIRED_FIELD_ERROR);
        softly.assertThat(details.personalData().getErrorMessage())
                .as("VAL-04: Personal data required validation error")
                .isEqualTo(REQUIRED_FIELD_ERROR);

        templateInfo.nameInput().fill("abc");
        templateInfo.intendedTargetInput().fill("abc");
        templateInfo.descriptionInput().fill("abc");
        step.saveDraftButton().click();

        PollingUtils.pollUntil(
                () -> NAME_MIN_LENGTH_ERROR.equals(templateInfo.nameInput().getErrorMessage("name-error"))
                        && MIN_10_CHARS_ERROR.equals(templateInfo.intendedTargetInput().getErrorMessage("intendedTarget-error"))
                        && MIN_10_CHARS_ERROR.equals(templateInfo.descriptionInput().getErrorMessage("description-error")),
                minLengthErrorsVisible -> minLengthErrorsVisible,
                "Minimum length validation errors did not appear for short inputs"
        );

        softly.assertThat(templateInfo.nameInput().getErrorMessage("name-error"))
                .as("VAL-05: Name minLength validation error (< 5 chars)")
                .isEqualTo(NAME_MIN_LENGTH_ERROR);
        softly.assertThat(templateInfo.intendedTargetInput().getErrorMessage("intendedTarget-error"))
                .as("VAL-06: Intended target minLength validation error (< 10 chars)")
                .isEqualTo(MIN_10_CHARS_ERROR);
        softly.assertThat(templateInfo.descriptionInput().getErrorMessage("description-error"))
                .as("VAL-07: Description minLength validation error (< 10 chars)")
                .isEqualTo(MIN_10_CHARS_ERROR);
    }
}

