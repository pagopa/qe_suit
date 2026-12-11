package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.suit.component.RadioButton;
import it.pagopa.infrastructure.suit.component.RadioGroup;
import it.pagopa.interop.common.eservice.domain.EServiceMode;
import it.pagopa.interop.common.eservice.domain.EServiceTechnology;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_form.AboutEServiceTemplateSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_form.EServiceDetailsSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_form.EServiceTemplateSignalHubSection;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.additional_info_form.EServiceTemplateAdditionalInfoForm;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.technical_specs_form.EServiceTemplateTechnicalSpecsForm;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.threshold_attribute_form.ThresholdAndAttributeForm;
import it.pagopa.interop.web.infrastructure.suit.utils.WebNavigationAssertions;
import static org.assertj.core.api.Assertions.assertThat;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplate;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplateVersion;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplateVersionState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerEServiceTemplateEditPage;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.EServiceTemplateGeneralDataCompiledStep;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

//@ActiveProfiles({"dev","junit"})
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = "spring.profiles.include=junit")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
class WebProducerEServiceTemplateEditPageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    private static final String EXPECTED_EXIT_LINK_HREF = "/ui/it/erogazione/template-eservice";
    private static final List<String> EXPECTED_STEP_LABELS = List.of(
            "Informazioni generali", "Soglie e attributi", "Specifiche tecniche", "Informazioni aggiuntive");

    private static final String CARD_SIGNAL_HUB_TITLE = "Signal Hub";
    private static final String BTN_SAVE_DRAFT = "Salva bozza e prosegui";

    private static final String ABOUT_TEMPLATE_SECTION_TITLE = "Informazioni sul template";
    private static final String TEMPLATE_NAME_LABEL = "Nome del template";
    private static final String TEMPLATE_NAME_HELPER_TEXT =
            "È il nome che comparirà nel catalogo template e-service e che diventerà il nome di base di tutti gli e-service creati a partire da questo template. Min 5 caratteri, max 45 caratteri.";
    private static final String TEMPLATE_INTENDED_TARGET_LABEL = "A chi è rivolto il template?";
    private static final String TEMPLATE_INTENDED_TARGET_HELPER_TEXT = "Min 10 caratteri, max 250 caratteri";
    private static final String TEMPLATE_DESCRIPTION_LABEL = "Cosa permette di fare questo e-service?";
    private static final String TEMPLATE_DESCRIPTION_HELPER_TEXT = "Min 10 caratteri, max 400 caratteri";

    private static final String ESERVICE_DETAILS_SECTION_TITLE = "Dettagli dell'e-service";
    private static final String EXCHANGE_MODE_QUESTION = "In che modo vuoi scambiare i dati dell’e-service?";
    private static final String TECHNOLOGY_QUESTION = "Con quale tecnologia è costruita la tua API?";
    private static final String DATA_FLOW_QUESTION = "L’e-service eroga o riceve dati?";
    private static final String PERSONAL_DATA_DELIVER_QUESTION = "L’e-service eroga dati personali?";
    private static final String ESERVICE_DETAILS_SECTION_SYNC_LABEL = "Sincrono (standard)";
    private static final String ESERVICE_DETAILS_SECTION_ASYNC_LABEL = "Asincrono / massivo (in differita)";
    private static final String ESERVICE_DETAILS_SECTION_REST_LABEL = "REST";
    private static final String ESERVICE_DETAILS_SECTION_SOAP_LABEL = "SOAP";
    private static final String ESERVICE_DETAILS_SECTION_DELIVER_LABEL = "Eroga";
    private static final String ESERVICE_DETAILS_SECTION_RECEIVE_LABEL = "Riceve";

    private static final String SIGNAL_HUB_SECTION_TITLE = "Signal Hub";
    private static final String SIGNAL_HUB_LABEL =
            "Suggerisci a chi userà questo template di segnalare le variazioni dei dati con Signal Hub";
    private static final String SIGNAL_HUB_INFO_LABEL =
            "Signal Hub invia notifiche push in caso di variazioni dei dati dell'e-service.";
    private static final String SIGNAL_HUB_GUIDE_URL =
            "https://developer.pagopa.it/pdnd-interoperabilita/guides/manuale-operativo-signal-hub";

    private static final String ATTRIBUTES_GUIDE_URL =
            "https://developer.pagopa.it/pdnd-interoperabilita/guides/manuale-operativo-pdnd-interoperabilita/v1.0/riferimenti-tecnici/attributi";
    private static final String MOST_USED_ATTRIBUTES_GUIDE_URL =
            "https://developer.pagopa.it/pdnd-interoperabilita/guides/manuale-operativo-pdnd-interoperabilita/v1.0/riferimenti-tecnici/attributi/gli-attributi-piu-utilizzati";

    private static final String OPENAPI_FIXTURE_RESOURCE = "assets/eservice-template/openapi3-riferimenti.yaml";
    private static final String OPENAPI_FIXTURE_FILENAME = "Specifica API";

    @TestFactory
    @DisplayName("Contract test for ProducerEServiceTemplateEditPage")
    Stream<DynamicTest> producerEServiceTemplateEditPageContractTest() {

        EServiceTemplate template = interopJourney
                .withProducer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .createEServiceTemplate(EServiceTemplateVersionState.PUBLISHED)
                .waitUntilEServiceTemplate(t ->
                        t.getLatestVersion().getState() == EServiceTemplateVersionState.PUBLISHED)
                .addVersion(EServiceTemplateVersionState.DRAFT)
                .waitUntilEServiceTemplate(t -> t.getVersions().stream()
                        .anyMatch(v -> v.getState() == EServiceTemplateVersionState.DRAFT))
                .get(EServiceTemplate.class);
        EServiceTemplateVersion version = template.getLastDraftVersion();

        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(ProducerEServiceTemplateEditPage.class, template.getId().toString(), version.getId().toString())
                .tests(
                        Stream.of(
                                new WebScenario<>(
                                        "Verify initial static state, copy, and Signal Hub card on ProducerEServiceTemplateEditPage",
                                        page -> {},
                                        page -> {
                                            //--Start assertions for QA-18872 - QA-19844
                                            assertBreadcrumbs(page);
                                            //--End assertions for QA-18872 - QA-19844
                                            assertStepper(page);
                                            assertInfoStep(page.generalInfoStep());
                                            //--Start assertions for QA-18872 - QA-19844
                                            assertExitDialog(page);
                                            //--End assertions for QA-18872 - QA-19844
                                        })));
    }

    @TestFactory
    @DisplayName("Verify visual and contractual state along the entire DRAFT e-service template wizard (Step 1 to Step 4)")
    Stream<DynamicTest> draftEServiceTemplateUpdateWizardContractMustBeCompliant() {
        EServiceTemplate template = interopJourney
                .withProducer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .createEServiceTemplate(
                        cmd -> cmd.dailyCallsPerConsumer(null).dailyCallsTotal(null),
                        EServiceTemplateVersionState.DRAFT
                )
                .get(EServiceTemplate.class);
        EServiceTemplateVersion draftVersion = template.getLastDraftVersion();

        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(
                        ProducerEServiceTemplateEditPage.class,
                        template.getId().toString(),
                        draftVersion.getId().toString()
                )
                .tests(Stream.of(
                        new WebScenario<>(
                                "Header, stepper, Step 1, Step 2, Step 3 (with OpenAPI upload) and Step 4 must comply with the contract",
                                ProducerEServiceTemplateEditPage::assertLoaded,
                                page -> {
                                    assertThat(page.requiredFieldsLabel().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE))
                                            .as("*Campi obbligatori label must be visible")
                                            .isPresent();
                                    page.requiredFieldsLabel().readAndAssert("*Campi obbligatori");

                                    assertStepper(page);
                                    var form = page.generalDataForm();
                                    assertAboutEServiceTemplateSection(form.aboutEServiceTemplateSection(), template);
                                    assertEServiceDetailsSection(form.eServiceDetailsSection(), template);
                                    assertSignalHubSection(form.signalHubSection());
                                    assertSubmitAction(page);

                                    form.saveDraft();
                                    assertStep2ThresholdsAndAttributes(page);
                                    page.thresholdAndAttributeForm().saveDraftButton().click();
                                    assertStep3TechnicalSpecs(page);
                                    page.technicalSpecsForm().saveDraftButton().click();
                                    assertStep4AdditionalInfo(page);

                                }
                        )
                ));
    }
    private void assertInfoStep(EServiceTemplateGeneralDataCompiledStep eServiceTemplateGeneralDataCompiledStep) {
        assertEServiceTemplateCaratherizationCard(eServiceTemplateGeneralDataCompiledStep.eServiceTemplateCharacterizationCard());
        assertEServiceDetailsCard(eServiceTemplateGeneralDataCompiledStep.eServiceDetailsCard());
        assertSignalHubCard(eServiceTemplateGeneralDataCompiledStep.signalHubCard());

        assertThat(eServiceTemplateGeneralDataCompiledStep.saveDraftButton().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("Save Draft button must be present and VISIBLE in DOM")
                .isTrue();
        eServiceTemplateGeneralDataCompiledStep.saveDraftButton().readAndAssert(BTN_SAVE_DRAFT);
    }

    private void assertEServiceDetailsCard(EServiceTemplateGeneralDataCompiledStep.EServiceDetailsCard eServiceDetailsCard) {
        assertThat(eServiceDetailsCard.get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Details card container must be present and VISIBLE in DOM")
                .isTrue();

        assertThat(eServiceDetailsCard.eserviceDetailsCardTitle().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Details card title must be present in DOM")
                .isTrue();
        eServiceDetailsCard.eserviceDetailsCardTitle().readAndAssert("Dettagli dell'e-service");

        assertThat(eServiceDetailsCard.subTitle().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Details card subtitle must be present in DOM")
                .isTrue();
        eServiceDetailsCard.subTitle().readAndAssert("Queste informazioni non sono modificabili.");

        assertThat(eServiceDetailsCard.exchangeDataLabel().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Details card exchange data label must be present in DOM")
                .isTrue();
        eServiceDetailsCard.exchangeDataLabel().readAndAssert("Scambio dati");
        assertThat(eServiceDetailsCard.exchangeDataValue().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Details card exchange data value must be present in DOM")
                .isTrue();

        assertThat(eServiceDetailsCard.technologyLabel().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Details card technology label must be present in DOM")
                .isTrue();
        eServiceDetailsCard.technologyLabel().readAndAssert("Tecnologia API");
        assertThat(eServiceDetailsCard.technologyValue().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Details card technology value must be present in DOM")
                .isTrue();

        assertThat(eServiceDetailsCard.producerOrConsumerLabel().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Details card producer or consumer label must be present in DOM")
                .isTrue();
        eServiceDetailsCard.producerOrConsumerLabel().readAndAssert("L’e-service eroga o riceve dati?");
        assertThat(eServiceDetailsCard.producerOrConsumerValue().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Details card producer or consumer value must be present in DOM")
                .isTrue();

        assertThat(eServiceDetailsCard.personalDataLabel().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Details card personal data label must be present in DOM")
                .isTrue();
        eServiceDetailsCard.personalDataLabel().readAndAssert("Eroga dati personali");
        assertThat(eServiceDetailsCard.personalDataValue().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Details card personal data value must be present in DOM")
                .isTrue();
    }

    private void assertEServiceTemplateCaratherizationCard(EServiceTemplateGeneralDataCompiledStep.EServiceTemplateCharacterizationCard eServiceTemplateCharacterizationCard) {
        assertThat(eServiceTemplateCharacterizationCard.get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Template Characterization card container must be present and VISIBLE in DOM")
                .isTrue();

        assertThat(eServiceTemplateCharacterizationCard.templateCharacterizationCardTitle().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Template Characterization card title must be present in DOM")
                .isTrue();
        eServiceTemplateCharacterizationCard.templateCharacterizationCardTitle().readAndAssert("Caratterizzazione template di e-service");

        assertThat(eServiceTemplateCharacterizationCard.subtitle().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Template Characterization card subtitle must be present in DOM")
                .isTrue();
        eServiceTemplateCharacterizationCard.subtitle().readAndAssert("Queste informazioni non sono modificabili.");

        assertThat(eServiceTemplateCharacterizationCard.eserviceTemplateNameLabel().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Template Characterization card eservice name label must be present in DOM")
                .isTrue();
        eServiceTemplateCharacterizationCard.eserviceTemplateNameLabel().readAndAssert("Nome del template di e-service");
        assertThat(eServiceTemplateCharacterizationCard.eserviceTemplateNameValue().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Template Characterization card eservice name value must be present in DOM")
                .isTrue();

        assertThat(eServiceTemplateCharacterizationCard.templateScopeLabel().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Template Characterization card template scope label must be present in DOM")
                .isTrue();
        eServiceTemplateCharacterizationCard.templateScopeLabel().readAndAssert("A chi è rivolto questo template?");
        assertThat(eServiceTemplateCharacterizationCard.templateScopeValue().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Template Characterization card template scope value must be present in DOM")
                .isTrue();

        assertThat(eServiceTemplateCharacterizationCard.templateUseLabel().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Template Characterization card template use label must be present in DOM")
                .isTrue();
        eServiceTemplateCharacterizationCard.templateUseLabel().readAndAssert("Cosa permette di fare questo template?");
        assertThat(eServiceTemplateCharacterizationCard.templateUseValue().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("EService Template Characterization card template use value must be present in DOM")
                .isTrue();

    }

    private void assertBreadcrumbs(ProducerEServiceTemplateEditPage page) {
        //--Start assertions for QA-18872 - QA-19844
        WebNavigationAssertions.isActionLinkAbsent("Torna ai template");
        WebNavigationAssertions.isBreadcrumbsAbsent();
        Assertions.assertThat(page.exitLink().read()).as("The exit link text must be correct").contains("Esci");
        Assertions.assertThat(page.exitLink().getHref()).as("The exit link must be correct").isEqualTo(EXPECTED_EXIT_LINK_HREF);
        Assertions.assertThat(page.exitLink().exists(Gettable.FindPolicy.CLICKABLE)).as("The exit link must be clickable").isTrue();
        //--End assertions for QA-18872 - QA-19844
        assertThat(page.pageTitle().get(Gettable.FindPolicy.VISIBLE))
                .as("Page title must be present and VISIBLE in DOM")
                .isPresent();
        assertThat(page.pageDescription().get(Gettable.FindPolicy.VISIBLE))
                .as("Page description must be present and VISIBLE in DOM")
                .isPresent();
    }

    /**
     * Verifies the exit confirmation dialog after editing a field: "Torna alla compilazione" keeps the user
     * on the page, "Esci" returns to the purposes list. Must be the last step of a scenario because it navigates away.
     */
    private void assertExitDialog(ProducerEServiceTemplateEditPage page) {
        String pageUrl = currentUrl();
        page.generalInfoStep().saveDraftButton().click();
        page.thresholdAndAttributeForm().apiCallThresholdSection().dailyCallsPerConsumerInput().fill("10");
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
                WebProducerEServiceTemplateEditPageContractTest::currentUrl,
                url -> url.endsWith(EXPECTED_EXIT_LINK_HREF.replace("/ui/it", "")),
                "User was not redirected to the consumer purposes list"
        );
    }

    private static String currentUrl() {
        return WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0).getLocation().getUrl();
    }

    private void assertStepper(ProducerEServiceTemplateEditPage page) {
        var stepper = page.stepper();
        var stepperElement = stepper.get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE);
        assertThat(stepperElement).as("The stepper must be visible").isPresent();
        assertThat(stepperElement.orElseThrow().getAttributes())
                .containsEntry("role", "list");

        var steps = stepper.steps();
        assertThat(steps).as("The stepper must contain four steps").hasSize(4);
        var visibleSteps = steps.stream()
                .map(step -> step.get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE))
                .toList();
        assertThat(visibleSteps)
                .as("All four steps must be visible")
                .allSatisfy(element -> assertThat(element).isPresent());
        var stepElements = visibleSteps.stream()
                .map(Optional::orElseThrow)
                .toList();
        assertThat(steps.stream().map(step -> step.number().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE).isPresent()).toList())
                .as("All four step numbers must be visible")
                .containsExactly(true, true, true, true);
        assertThat(steps.stream().map(step -> step.label().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE).isPresent()).toList())
                .as("All four step labels must be visible")
                .containsExactly(true, true, true, true);

        assertThat(steps.stream().map(step -> step.number().read()).toList())
                .containsExactly("1", "2", "3", "4");
        assertThat(steps.stream().map(step -> step.label().read()).toList())
                .containsExactlyElementsOf(EXPECTED_STEP_LABELS);

        assertThat(stepElements.stream()
                .map(element -> element.getAttributes().get("aria-current"))
                .toList())
                .as("Only the first step must be current")
                .containsExactly("step", null, null, null);
        assertThat(steps.get(0).isActiveOnLabel())
                .as("The first step must be active")
                .isTrue();
        for (int index = 1; index < steps.size(); index++) {
            assertThat(steps.get(index).isActiveOnLabel())
                    .as("Step %s must not be active", index + 1)
                    .isFalse();
        }
    }

    private void assertSignalHubCard(EServiceTemplateGeneralDataCompiledStep.SignalHubCard signalHub) {
        assertThat(signalHub.get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("Signal Hub card container must be present and VISIBLE in DOM")
                .isTrue();

        assertThat(signalHub.signalHubCardTitle().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("Signal Hub card title must be present in DOM")
                .isTrue();
        signalHub.signalHubCardTitle().readAndAssert(CARD_SIGNAL_HUB_TITLE);

        assertThat(signalHub.switchDescription().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("Signal Hub description paragraph must be present in DOM")
                .isTrue();

        assertThat(signalHub.switchPrimaryLabel().get(Gettable.FindPolicy.VISIBLE).isPresent())
                .as("Signal Hub primary label must be present in DOM")
                .isTrue();
        signalHub.switchPrimaryLabel().readAndAssert("Suggerisci a chi userà questo template di segnalare le variazioni dei dati con Signal Hub");

        assertThat(signalHub.switchSignalHub().isDisabled())
                .as("Signal Hub switch input must be initially disabled")
                .isTrue();
    }

    private void assertAboutEServiceTemplateSection(AboutEServiceTemplateSection section, EServiceTemplate template) {
        assertThat(section.title().read()).isEqualTo(ABOUT_TEMPLATE_SECTION_TITLE);

        assertThat(section.nameInput().getLabelText()).contains(TEMPLATE_NAME_LABEL);
        assertThat(section.nameInput().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.CLICKABLE)).as("The name field must be present and enabled").isPresent();
        assertThat(section.nameInput().read()).as("Prefilled template name").isEqualTo(template.getName());
        section.nameHelperText().readAndAssert(TEMPLATE_NAME_HELPER_TEXT);

        assertThat(section.intendedTargetInput().getLabelText()).contains(TEMPLATE_INTENDED_TARGET_LABEL);
        assertThat(section.intendedTargetInput().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.CLICKABLE))
                .as("The intendedTarget field must be present and enabled")
                .isPresent();
        assertThat(section.intendedTargetInput().read())
                .as("Prefilled template intendedTarget")
                .isEqualTo(template.getIntendedTarget());
        assertThat(section.intendedTargetInput().getHelperText("intendedTarget-infoLabel"))
                .as("Intended target helper text")
                .isEqualTo(TEMPLATE_INTENDED_TARGET_HELPER_TEXT);

        assertThat(section.descriptionInput().getLabelText()).contains(TEMPLATE_DESCRIPTION_LABEL);
        assertThat(section.descriptionInput().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.CLICKABLE))
                .as("The description field must be present and enabled")
                .isPresent();
        assertThat(section.descriptionInput().read())
                .as("Prefilled template description")
                .isEqualTo(template.getDescription());
        assertThat(section.descriptionInput().getHelperText("description-infoLabel"))
                .as("Description helper text")
                .isEqualTo(TEMPLATE_DESCRIPTION_HELPER_TEXT);
    }

    private void assertEServiceDetailsSection(EServiceDetailsSection section, EServiceTemplate template) {
        assertThat(section.title().read()).isEqualTo(ESERVICE_DETAILS_SECTION_TITLE);
        assertThat(section.exchangeModeQuestion().read()).contains(EXCHANGE_MODE_QUESTION);
        assertThat(section.technologyQuestion().read()).contains(TECHNOLOGY_QUESTION);
        assertThat(section.dataFlowQuestion().read()).contains(DATA_FLOW_QUESTION);
        assertThat(section.personalDataQuestion().read()).contains(PERSONAL_DATA_DELIVER_QUESTION);

        assertRadioGroup("Data exchange", section.asyncExchange(),
                List.of(ESERVICE_DETAILS_SECTION_SYNC_LABEL, ESERVICE_DETAILS_SECTION_ASYNC_LABEL),
                ESERVICE_DETAILS_SECTION_SYNC_LABEL);

        String expectedTechnologyLabel = template.getTechnology() == EServiceTechnology.SOAP
                ? ESERVICE_DETAILS_SECTION_SOAP_LABEL
                : ESERVICE_DETAILS_SECTION_REST_LABEL;
        assertRadioGroup("API technology", section.technology(),
                List.of(ESERVICE_DETAILS_SECTION_REST_LABEL, ESERVICE_DETAILS_SECTION_SOAP_LABEL),
                expectedTechnologyLabel);

        String expectedModeLabel = template.getMode() == EServiceMode.RECEIVE
                ? ESERVICE_DETAILS_SECTION_RECEIVE_LABEL
                : ESERVICE_DETAILS_SECTION_DELIVER_LABEL;
        assertRadioGroup("Data flow", section.mode(),
                List.of(ESERVICE_DETAILS_SECTION_DELIVER_LABEL, ESERVICE_DETAILS_SECTION_RECEIVE_LABEL),
                expectedModeLabel);

        String expectedPersonalDataLabel = Boolean.TRUE.equals(template.getPersonalData())
                ? "Eroga dati personali"
                : "Non eroga dati personali";
        assertRadioGroup("Personal data", section.personalData(),
                List.of("Eroga dati personali", "Non eroga dati personali"),
                expectedPersonalDataLabel);
    }

    private void assertRadioGroup(String name, RadioGroup group, List<String> expectedLabels, String... expectedSelectedLabels) {
        var buttons = group.radioButtons();
        assertThat(buttons).as("E-service template update: %s radio group options", name)
                .extracting(RadioButton::getLabel)
                .containsExactlyInAnyOrderElementsOf(expectedLabels);
        assertThat(buttons.stream()
                .filter(RadioButton::isSelected)
                .map(RadioButton::getLabel)
                .toList())
                .as("E-service template update: %s initially selected radio group options", name)
                .containsExactly(expectedSelectedLabels);
    }

    private void assertSignalHubSection(EServiceTemplateSignalHubSection section) {
        assertThat(section.title().read()).isEqualTo(SIGNAL_HUB_SECTION_TITLE);
        section.signalHubLabel().readAndAssert(SIGNAL_HUB_LABEL);
        assertThat(section.infoLabel().read()).isEqualToNormalizingWhitespace(SIGNAL_HUB_INFO_LABEL);
        assertThat(section.pushNotificationsLink().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.PRESENT))
                .as("The link 'notifiche push' must be present")
                .isPresent();
        assertThat(section.pushNotificationsLink().getHref())
                .as("The Signal Hub guide link href must be correct")
                .isEqualTo(SIGNAL_HUB_GUIDE_URL);
        assertThat(section.signalHubSwitch().isDisabled())
                .as("Signal Hub switch must be enabled")
                .isFalse();
        assertThat(section.signalHubSwitch().isChecked())
                .as("Signal Hub switch must be disabled by default")
                .isFalse();
    }

    private void assertSubmitAction(ProducerEServiceTemplateEditPage page) {
        var button = page.generalDataForm().saveDraftButton();
        assertThat(button.get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(button.isDisabled()).isFalse();
        button.readAndAssert(BTN_SAVE_DRAFT);
    }

    private void assertStep2ThresholdsAndAttributes(ProducerEServiceTemplateEditPage page) {
        ThresholdAndAttributeForm form = page.thresholdAndAttributeForm();
        form.assertLoaded();

        var thresholdSection = form.apiCallThresholdSection();
        assertThat(thresholdSection.title().read()).isEqualTo("Soglie di chiamate API");
        assertThat(thresholdSection.thresholdsSwitchLabel().read())
                .contains("Suggerisci delle soglie di chiamate API/giorno a chi userà questo template");
        assertThat(thresholdSection.thresholdsSwitch().isDisabled())
                .as("Thresholds switch must be enabled")
                .isFalse();
        assertThat(thresholdSection.thresholdsSwitch().isChecked())
                .as("Thresholds switch must be OFF by default")
                .isFalse();

        thresholdSection.thresholdsSwitch().setChecked(true);
        assertThat(thresholdSection.dailyCallsPerConsumerInput().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE))
                .as("dailyCallsPerConsumer input must appear when thresholds switch is ON")
                .isPresent();
        assertThat(thresholdSection.dailyCallsPerConsumerInput().getLabelText())
                .contains("Chiamate API/giorno per fruitore");
        assertThat(thresholdSection.dailyCallsPerConsumerHelperText().read())
                .isEqualTo("Inserisci un numero superiore o uguale a 1");

        assertThat(thresholdSection.dailyCallsTotalInput().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE))
                .as("dailyCallsTotal input must appear when thresholds switch is ON")
                .isPresent();
        assertThat(thresholdSection.dailyCallsTotalInput().getLabelText())
                .contains("Chiamate API/giorno totali");
        assertThat(thresholdSection.dailyCallsTotalHelperText().read())
                .isEqualTo("Inserisci un numero superiore al precedente");

        assertThat(thresholdSection.thresholdsInfoAlert().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE))
                .as("Thresholds info alert must be visible when switch is ON")
                .isPresent();
        assertThat(thresholdSection.thresholdsInfoAlert().isInfo()).isTrue();
        assertThat(thresholdSection.thresholdsInfoAlert().message().read())
                .isEqualTo("Chi userà questo template potrà modificare le soglie suggerite e personalizzarle per gli attributi certificati.");

        thresholdSection.thresholdsSwitch().setChecked(false);

        var attributeSection = form.requiredAttributeSection();
        assertThat(attributeSection.attributeLink().getHref())
                .as("The attribute link must be correct")
                .isEqualTo(ATTRIBUTES_GUIDE_URL);

        assertThat(attributeSection.attributesTabs().tabs().stream()
                .map(tab -> tab.getLabel().toLowerCase())
                .toList())
                .as("All three attribute tabs must be present")
                .containsExactly("attributi certificati", "attributi verificati", "attributi dichiarati");

        var certifiedTab = attributeSection.selectCertifiedAttributeTab();
        assertThat(certifiedTab.findOutMoreAboutAttributesToUseLink().getHref())
                .as("The certified attributes guide link must be correct")
                .isEqualTo(MOST_USED_ATTRIBUTES_GUIDE_URL);
        assertThat(certifiedTab.description().read())
                .as("The certified attribute description must be correct")
                .isEqualTo("Sono attributi riconosciuti da fonti certificate come IPA. Tra i più usati, per esempio, ci sono Comuni e loro Consorzi e Associazioni, Province e loro Consorzi e Associazioni, Gestori di Pubblici Servizi. Scopri di più su quali attributi usare.");
        assertThat(certifiedTab.createRequirementButton().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(certifiedTab.createRequirementButton().isDisabled()).isFalse();

        var verifiedTab = attributeSection.selectVerifiedAttributeTab();
        assertThat(verifiedTab.createRequirementButton().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(verifiedTab.createRequirementButton().isDisabled()).isFalse();
        assertThat(verifiedTab.createNewAttributeButton().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(verifiedTab.createNewAttributeButton().isDisabled()).isFalse();

        var declaredTab = attributeSection.selectDeclaredAttributeTab();
        assertThat(declaredTab.createRequirementButton().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(declaredTab.createRequirementButton().isDisabled()).isFalse();
        assertThat(declaredTab.createNewAttributeButton().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(declaredTab.createNewAttributeButton().isDisabled()).isFalse();

        assertThat(form.backButton().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(form.backButton().isDisabled()).isFalse();
        assertThat(form.saveDraftButton().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(form.saveDraftButton().isDisabled()).isFalse();
    }

    private void assertStep3TechnicalSpecs(ProducerEServiceTemplateEditPage page) {
        EServiceTemplateTechnicalSpecsForm form = page.technicalSpecsForm();
        form.assertLoaded();

        assertThat(form.interfaceTitle().read()).isEqualTo("Interfaccia");
        assertThat(form.interfaceDescription().read())
                .contains("Carica il file OpenAPI che descrive l'API.");
        assertThat(form.openApiCheckerLink().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.PRESENT)).isPresent();
        assertThat(form.openApiCheckerLink().getHref()).isNotBlank();
        assertThat(form.schemaEditorLink().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.PRESENT)).isPresent();
        assertThat(form.schemaEditorLink().getHref()).isNotBlank();

        assertThat(form.interfaceAlert().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(form.interfaceAlert().isInfo()).isTrue();
        assertThat(form.interfaceAlert().message().read())
                .isEqualTo("Puoi caricare un file senza dati di contatto, Termini e Condizioni e indirizzi dei server: queste informazioni saranno inserite in una fase successiva da chi userà il template.");

        form.uploadInterface(resolveAssetAbsolutePath(OPENAPI_FIXTURE_RESOURCE));
        assertThat(form.uploadedInterfaceDocument().read())
                .as("Uploaded OpenAPI interface document name")
                .contains(OPENAPI_FIXTURE_FILENAME);

        assertThat(form.voucherTitle().read()).isEqualTo("Voucher");
        assertThat(form.voucherLifespanInput().getLabelText())
                .contains("Durata validità (in minuti)");
        assertThat(form.voucherLifespanInput().getHelperText("voucherLifespan-infoLabel"))
                .isEqualTo("Valore massimo: 1440 minuti (24 ore)");
        assertThat(form.voucherLifespanInput().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.CLICKABLE)).isPresent();
        assertThat(form.voucherLifespanInput().read())
                .as("Prefilled voucher lifespan must be a valid positive number")
                .matches("\\d+");

        assertThat(form.backButton().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(form.backButton().isDisabled()).isFalse();
        assertThat(form.saveDraftButton().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(form.saveDraftButton().isDisabled()).isFalse();
    }

    private void assertStep4AdditionalInfo(ProducerEServiceTemplateEditPage page) {
        EServiceTemplateAdditionalInfoForm form = page.additionalInfoForm();
        form.assertLoaded();

        assertThat(form.versionDescriptionTitle().read()).isEqualTo("Descrizione della versione");
        assertThat(form.versionDescriptionLabel().read())
                .contains("Descrivi questa versione dell'e-service");
        assertThat(form.versionDescriptionHelperText().read())
                .isEqualTo("Se è una nuova versione, indica cosa è cambiato rispetto alla precedente");
        assertThat(form.versionDescriptionInput().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.CLICKABLE)).isPresent();

        assertThat(form.documentationTitle().read()).isEqualTo("Documentazione");
        assertThat(form.documentationDescription().read())
                .isEqualTo("Allega la documentazione tecnica utile ai fruitori degli e-service creati a partire da questo template.");

        form.uploadDocument(resolveAssetAbsolutePath(OPENAPI_FIXTURE_RESOURCE));

        assertThat(form.documentNameLabel().read()).contains("Nome documento");
        assertThat(form.documentNameInput().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.CLICKABLE)).isPresent();

        assertThat(form.requestManagementTitle().read()).isEqualTo("Gestione richieste");
        assertThat(form.manualApprovalLabel().read())
                .contains("Suggerisci a chi userà questo template l'approvazione manuale delle richieste di fruizione ricevute");
        assertThat(form.manualApprovalSwitch().isDisabled()).isFalse();
        assertThat(form.manualApprovalSwitch().isChecked())
                .as("Manual approval switch must be OFF (AUTOMATIC) by default")
                .isFalse();

        assertThat(form.backButton().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(form.backButton().isDisabled()).isFalse();
        assertThat(form.goToSummaryButton().get(it.frontend.e2e.framework.web.capability.core.Gettable.FindPolicy.VISIBLE)).isPresent();
        assertThat(form.goToSummaryButton().isDisabled()).isFalse();
    }

    private String resolveAssetAbsolutePath(String resourcePath) {
        URL resource = getClass().getClassLoader().getResource(resourcePath);
        if (resource == null) {
            throw new IllegalStateException("Fixture non trovata nel classpath: " + resourcePath);
        }
        try {
            return Path.of(resource.toURI()).toAbsolutePath().toString();
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Impossibile risolvere il percorso assoluto per: " + resourcePath, e);
        }
    }
}