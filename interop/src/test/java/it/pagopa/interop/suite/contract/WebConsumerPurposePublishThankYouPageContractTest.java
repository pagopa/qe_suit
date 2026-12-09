package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.application.EServiceUseCase;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.common.purpose_template.application.PurposeTemplateUseCase;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplate;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplateState;
import it.pagopa.interop.web.eservice.infrastructure.page.ConsumerPurposeFromTemplateEditPage;
import it.pagopa.interop.web.eservice.infrastructure.page.ConsumerPurposePublishThankYouPage;
import it.pagopa.interop.web.eservice.infrastructure.page.ConsumerPurposeSummaryPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.purpose.infrastructure.page.ConsumerPurposeEditPage;
import it.pagopa.interop.web.purpose_template.infrastructure.page.ConsumerPurposeCreateWithoutTemplatePage;
import it.pagopa.utils.RandomUtils;
import it.pagopa.utils.async.DelayUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.openqa.selenium.Keys;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.Duration;
import java.util.stream.Stream;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebConsumerPurposePublishThankYouPageContractTest {

    private static final Tenant PRODUCER_TENANT = Tenant.PAGO_PA;
    private static final Tenant CONSUMER_TENANT = Tenant.COMUNE_DI_MILANO;

    private static final String THANK_YOU_TITLE = "Hai pubblicato una finalità";
    private static final String THANK_YOU_TITLE_ASK_PERMISSION =
            "La tua finalità è stata inviata all\u2019erogatore in approvazione";

    private static final String THANK_YOU_DESCRIPTION =
            "La finalità è attiva. Associa il tuo primo client per accedere ai dati dell'e-service.";
    private static final String THANK_YOU_DESCRIPTION_ASK_PERMISSION =
            "Quando sarà approvata riceverai una notifica e potrai accedere ai dati dell\u2019e-service e associare un client.";

    private static final String THANK_YOU_ACTION_BUTTON_LABEL = "Vai alla finalità";

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceUseCase eServiceUseCase;
    private final PurposeTemplateUseCase purposeTemplateUseCase;

    private EService createdEService;
    private PurposeTemplate createdPurposeTemplate;

    @AfterEach
    void cleanupCreatedResources() {
        if (createdPurposeTemplate != null) {
            try {
                interopJourney
                        .switchChannel(Channel.BFF)
                        .withProducer(PRODUCER_TENANT, UserRole.ADMIN);
                purposeTemplateUseCase.archivePurposeTemplate(createdPurposeTemplate);
            } catch (Exception ignored) {
                // Best-effort cleanup
            } finally {
                createdPurposeTemplate = null;
            }
        }
        if (createdEService != null) {
            try {
                interopJourney
                        .switchChannel(Channel.BFF)
                        .withProducer(PRODUCER_TENANT, UserRole.ADMIN);
                eServiceUseCase.archiveEService(createdEService, GracePeriodDays.NUMBER_60);
            } catch (Exception ignored) {
                // Best-effort cleanup
            } finally {
                createdEService = null;
            }
        }
    }

    @TestFactory
    Stream<DynamicTest> shouldPublishCustomPurposeAndVerifyThankYouPageContractWoAskPermission() {
        EService eService = preparePublishedEServiceWithActiveAgreement();
        String purposeTitle = RandomUtils.randomAlphanumericName("FinalitaCustom", 8);

        return webContractValidator
                .as(User.getTenantAdmin(CONSUMER_TENANT), CONSUMER_TENANT)
                .on(ConsumerPurposeCreateWithoutTemplatePage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Pubblicazione finalita custom da wizard UI: verifica pagina di feedback e navigazione al dettaglio",
                        page -> completeCustomPurposeWizardAndPublish(page, eService, purposeTitle, "1"),
                        page -> assertThankYouPageAndNavigateToDetails(page, THANK_YOU_TITLE, THANK_YOU_DESCRIPTION)
                )));
    }

    @TestFactory
    Stream<DynamicTest> shouldPublishCustomPurposeAndVerifyThankYouPageContractWithAskPermission() {
        EService eService = preparePublishedEServiceWithActiveAgreement();
        String purposeTitle = RandomUtils.randomAlphanumericName("FinalitaCustom", 8);

        return webContractValidator
                .as(User.getTenantAdmin(CONSUMER_TENANT), CONSUMER_TENANT)
                .on(ConsumerPurposeCreateWithoutTemplatePage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Pubblicazione finalita custom da wizard UI: verifica pagina di feedback e navigazione al dettaglio con richiesta ad erogatore",
                        page -> completeCustomPurposeWizardAndPublish(page, eService, purposeTitle, "10"),
                        page -> assertThankYouPageAndNavigateToDetails(page, THANK_YOU_TITLE_ASK_PERMISSION, THANK_YOU_DESCRIPTION_ASK_PERMISSION)
                )));
    }

    @TestFactory
    Stream<DynamicTest> shouldPublishPurposeFromTemplateAndVerifyThankYouPageContractWoAskPermission() {
        EService eService = preparePublishedEServiceWithActiveAgreement();
        PurposeTemplate purposeTemplate = preparePublishedPurposeTemplate(eService);
        String purposeTitle = RandomUtils.randomAlphanumericName("FinalitaTemplate", 8);

        return webContractValidator
                .as(User.getTenantAdmin(CONSUMER_TENANT), CONSUMER_TENANT)
                .on(ConsumerPurposeCreateWithoutTemplatePage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Pubblicazione finalita con compilazione agevolata: verifica pagina di feedback e navigazione al dettaglio",
                        page -> completeTemplatePurposeWizardAndPublish(page, eService, purposeTemplate, purposeTitle, "1"),
                        page -> assertThankYouPageAndNavigateToDetails(page, THANK_YOU_TITLE, THANK_YOU_DESCRIPTION)
                )));
    }

    @TestFactory
    Stream<DynamicTest> shouldPublishPurposeFromTemplateAndVerifyThankYouPageContractWithAskPermission() {
        EService eService = preparePublishedEServiceWithActiveAgreement();
        PurposeTemplate purposeTemplate = preparePublishedPurposeTemplate(eService);
        String purposeTitle = RandomUtils.randomAlphanumericName("FinalitaTemplate", 8);

        return webContractValidator
                .as(User.getTenantAdmin(CONSUMER_TENANT), CONSUMER_TENANT)
                .on(ConsumerPurposeCreateWithoutTemplatePage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Pubblicazione finalita con compilazione agevolata: verifica pagina di feedback e navigazione al dettaglio con richiesta ad erogatore",
                        page -> completeTemplatePurposeWizardAndPublish(page, eService, purposeTemplate, purposeTitle, "10"),
                        page -> assertThankYouPageAndNavigateToDetails(page, THANK_YOU_TITLE_ASK_PERMISSION, THANK_YOU_DESCRIPTION_ASK_PERMISSION)
                )));
    }

    private EService preparePublishedEServiceWithActiveAgreement() {
        createdEService = interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(PRODUCER_TENANT, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .get(EService.class);
        interopJourney
                .withConsumer(CONSUMER_TENANT, UserRole.ADMIN)
                .linkAgreement(AgreementState.ACTIVE);
        return createdEService;
    }

    private PurposeTemplate preparePublishedPurposeTemplate(EService eService) {
        createdPurposeTemplate = interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(PRODUCER_TENANT, UserRole.ADMIN)
                .createPurposeTemplate(CONSUMER_TENANT, PurposeTemplateState.PUBLISHED)
                .get(PurposeTemplate.class);
        createdPurposeTemplate = interopJourney
                .linkEServiceToPurposeTemplate(eService)
                .get(PurposeTemplate.class);
        return createdPurposeTemplate;
    }

    private void selectEServiceAndWaitTemplateSection(
            ConsumerPurposeCreateWithoutTemplatePage page,
            EService eService
    ) {
        page.assertLoaded();
        page.preliminaryInformationSection().eServiceInput().write(eService.getName());
        DelayUtils.waitFor(Duration.ofSeconds(5));
        page.preliminaryInformationSection().eServiceInput().write("" + Keys.ARROW_DOWN + Keys.ENTER);
        PollingUtils.pollUntil(
                () -> page.purposeTemplateSection().exists(Gettable.FindPolicy.VISIBLE),
                visible -> visible,
                "Purpose template section did not appear after selecting E-Service"
        );
    }

    private void completeCustomPurposeWizardAndPublish(
            ConsumerPurposeCreateWithoutTemplatePage page,
            EService eService,
            String purposeTitle,
            String dailyCalls
    ) {
        selectEServiceAndWaitTemplateSection(page, eService);
        Assertions.assertThat(page.purposeTemplateSection().usePurposeTemplateSwitch().isChecked())
                .as("Use purpose template switch must be OFF for custom purpose scenario")
                .isFalse();
        page.createDraftButton().click();

        ConsumerPurposeEditPage editPage = page.editPage();
        editPage.assertLoaded();

        var generalInfoCard = editPage.generalInfoStep().generalInfoCard();
        generalInfoCard.titleInput().write(purposeTitle);
        generalInfoCard.descriptionInput().write("Descrizione finalita custom per verifica pagina di feedback");
        if (generalInfoCard.freeOfChargeSwitch().isChecked()) {
            generalInfoCard.freeOfChargeReasonInput().write("Motivazione esenzione per test automatizzato");
        }
        editPage.generalInfoStep().apiCallsEstimateCard().dailyCallsInput().cleanAndWrite(dailyCalls);
        editPage.saveDraftAndContinueButton().click();

        PollingUtils.pollUntil(
                () -> editPage.assignmentStep().exists(Gettable.FindPolicy.VISIBLE),
                visible -> visible,
                "Assignment step did not appear"
        );
        editPage.assignmentStep().assignmentCard().adminWritesAdminSignsRadio().select();
        editPage.saveDraftAndContinueButton().click();

        PollingUtils.pollUntil(
                () -> editPage.riskAnalysisStep().exists(Gettable.FindPolicy.VISIBLE),
                visible -> visible,
                "Risk analysis step did not appear"
        );
        var riskStep = editPage.riskAnalysisStep();
        riskStep.purposeQuestionCard().otherPurposeRadio().select();
        PollingUtils.pollUntil(
                () -> riskStep.otherPurposeQuestionCard().exists(Gettable.FindPolicy.VISIBLE),
                visible -> visible,
                "Other purpose question card did not appear"
        );
        riskStep.otherPurposeQuestionCard().otherPurposeTextField()
                .write("Finalita istituzionale per test automatizzato");
        if (Boolean.TRUE.equals(eService.getPersonalData())) {
            riskStep.usesPersonalDataQuestionCard().yesRadio().select();
        } else {
            riskStep.usesPersonalDataQuestionCard().noRadio().select();
        }
        riskStep.usesThirdPartyPersonalDataQuestionCard().noRadio().select();
        riskStep.requestOnBehalfOfThirdPartiesQuestionCard().noRadio().select();
        editPage.saveDraftAndContinueButton().click();

        ConsumerPurposeSummaryPage summaryPage = page.summaryPage();
        summaryPage.assertLoaded();
        PollingUtils.pollUntil(
                () -> !summaryPage.publishButton().isDisabled(),
                enabled -> enabled,
                "Publish button did not become enabled on ConsumerPurposeSummaryPage"
        );
        summaryPage.publishButton().click();
        DelayUtils.waitFor(Duration.ofSeconds(2));
        summaryPage.publishButtonInDialog().click();
    }

    private void completeTemplatePurposeWizardAndPublish(
            ConsumerPurposeCreateWithoutTemplatePage page,
            EService eService,
            PurposeTemplate purposeTemplate,
            String purposeTitle,
            String dailyCalls
    ) {
        selectEServiceAndWaitTemplateSection(page, eService);

        page.purposeTemplateSection().usePurposeTemplateSwitch().click();
        PollingUtils.pollUntil(
                () -> page.purposeTemplateSection().purposeTemplateInput().exists(Gettable.FindPolicy.VISIBLE),
                visible -> visible,
                "Purpose template input did not appear after enabling switch"
        );
        page.purposeTemplateSection().purposeTemplateInput().write(purposeTemplate.getTitle());
        DelayUtils.waitFor(Duration.ofSeconds(5));
        page.purposeTemplateSection().purposeTemplateInput().write("" + Keys.ARROW_DOWN + Keys.ENTER);
        page.purposeTemplateSection().acknowledgeResponsibilitySwitch().click();
        page.createDraftButton().click();

        ConsumerPurposeFromTemplateEditPage fromTemplateEditPage = page.fromTemplateEditPage();
        fromTemplateEditPage.assertLoaded();

        fromTemplateEditPage.generalStepPanel().assertLoaded();
        fromTemplateEditPage.generalStepPanel().instanceNameInput().write(purposeTitle);
        fromTemplateEditPage.generalStepPanel().dailyCallsInput().cleanAndWrite(dailyCalls);
        fromTemplateEditPage.generalStepPanel().saveDraftAndContinueButton().click();

        fromTemplateEditPage.riskAnalysisStepPanel().assertLoaded();
        fromTemplateEditPage.riskAnalysisStepPanel().suggestedAnswersSelector().write("" + Keys.ARROW_DOWN + Keys.ENTER);
        fromTemplateEditPage.riskAnalysisStepPanel().saveDraftAndContinueButton().click();

        ConsumerPurposeSummaryPage summaryPage = page.summaryPage();
        summaryPage.assertLoaded();
        PollingUtils.pollUntil(
                () -> !summaryPage.publishButton().isDisabled(),
                enabled -> enabled,
                "Publish button did not become enabled on ConsumerPurposeSummaryPage"
        );
        summaryPage.publishButton().click();
        DelayUtils.waitFor(Duration.ofSeconds(5));
        summaryPage.publishButtonInDialog().click();
    }

    private void assertThankYouPageAndNavigateToDetails(
            ConsumerPurposeCreateWithoutTemplatePage page,
            String expectedTitle,
            String expectedDescription
    ) {
        ConsumerPurposePublishThankYouPage thankYouPage = page.publishThankYouPage();
        thankYouPage.assertLoaded();

        DelayUtils.waitFor(Duration.ofSeconds(5));

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(thankYouPage.sideNavContainer().exists(Gettable.FindPolicy.PRESENT))
                    .as("TY-01: SideNav must be absent on ConsumerPurposePublishThankYouPage")
                    .isFalse();
            softly.assertThat(thankYouPage.breadcrumbs().exists(Gettable.FindPolicy.PRESENT))
                    .as("TY-01: Breadcrumbs must be absent on ConsumerPurposePublishThankYouPage")
                    .isFalse();
            softly.assertThat(thankYouPage.checkIcon().exists(Gettable.FindPolicy.VISIBLE))
                    .as("TY-02: Confirmation check icon is visible")
                    .isTrue();
            softly.assertThat(thankYouPage.title().exists(Gettable.FindPolicy.VISIBLE))
                    .as("TY-03: Thank you title is visible")
                    .isTrue();
            softly.assertThat(thankYouPage.title().read())
                    .as("TY-03: Thank you title copy")
                    .isEqualTo(expectedTitle);
            softly.assertThat(thankYouPage.description().exists(Gettable.FindPolicy.VISIBLE))
                    .as("TY-04: Thank you description is visible")
                    .isTrue();
            softly.assertThat(thankYouPage.description().read())
                    .as("TY-04: Thank you description copy")
                    .isEqualTo(expectedDescription);
            softly.assertThat(thankYouPage.actionButton().exists(Gettable.FindPolicy.VISIBLE))
                    .as("TY-05: Action button is visible")
                    .isTrue();
            softly.assertThat(thankYouPage.actionButton().isDisabled())
                    .as("TY-05: Action button is enabled")
                    .isFalse();
            softly.assertThat(thankYouPage.actionButton().read())
                    .as("TY-05: Action button label")
                    .isEqualTo(THANK_YOU_ACTION_BUTTON_LABEL);
        });

        thankYouPage.actionButton().click();
        PollingUtils.pollUntil(
                () -> page.detailsPage().breadcrumbs().exists(Gettable.FindPolicy.VISIBLE),
                visible -> visible,
                "Purpose details page did not appear after clicking Vai alla finalità"
        );
        page.detailsPage().assertLoaded();
    }
}

