package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.capability.core.Readable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.application.EServiceUseCase;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptor;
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
import it.pagopa.interop.web.eservice.application.WebEServiceTechnicalData;
import it.pagopa.interop.web.eservice.infrastructure.page.EServiceEditPage;
import it.pagopa.interop.web.eservice.infrastructure.page.EServicePublishThankYouPage;
import it.pagopa.interop.web.eservice.infrastructure.page.component.PublishEServiceDialog;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.ProducerEServiceSummaryPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.RandomUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.stream.Stream;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebPublishThankYouPageContractTest {
    private static final Tenant PRODUCER_TENANT = Tenant.COMUNE_DI_MILANO;
    private static final String VERSION_DESCRIPTION = "Descrizione versione bozza per test pubblicazione";
    private static final String PUBLISH_MODAL_TITLE = "Pubblica e-service";
    private static final String PUBLISH_MODAL_DESCRIPTION =
            "Una volta pubblicata, questa versione sarà disponibile nel catalogo degli e-service e non potrà più essere cancellata. "
                    + "Potrai comunque sospenderla o renderla obsoleta quando pubblicherai una nuova versione.";
    private static final String MODAL_CANCEL_LABEL = "Annulla";
    private static final String MODAL_CONFIRM_LABEL = "Pubblica";
    private static final String THANK_YOU_TITLE = "Hai pubblicato l'e-service";
    private static final String THANK_YOU_DESCRIPTION =
            "Ora l'e-service è disponibile nel catalogo e potrai ricevere richieste di fruizione.";
    private static final String THANK_YOU_CLOSE_BUTTON_LABEL = "Chiudi";
    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceUseCase eServiceUseCase;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private EService createdEService;

    @AfterEach
    void cleanupCreatedEService() {
        if (createdEService == null) {
            return;
        }
        interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(PRODUCER_TENANT, UserRole.ADMIN);
        List<EServiceDescriptor> refreshedDescriptors = createdEService.getDescriptors().stream()
                .map(descriptor -> eServiceDescriptorUseCase.getDescriptor(createdEService, descriptor))
                .toList();

        boolean allDraft = refreshedDescriptors.stream()
                .allMatch(descriptor -> descriptor.getState() == EServiceDescriptorState.DRAFT);
        if (allDraft) {
            eServiceUseCase.deleteEService(createdEService);
            return;
        }

        boolean hasPublished = refreshedDescriptors.stream()
                .anyMatch(descriptor -> descriptor.getState() == EServiceDescriptorState.PUBLISHED);
        if (hasPublished) {
            eServiceUseCase.archiveEService(createdEService, GracePeriodDays.NUMBER_60);
        }
    }

    @TestFactory
    Stream<DynamicTest> shouldPublishDraftEServiceAndVerifyPublishThankYouPageContract() {
        EService eService = prepareDraftEService();
        return webContractValidator
                .as(User.getTenantAdmin(PRODUCER_TENANT), PRODUCER_TENANT)
                .on(
                        EServiceEditPage.class,
                        eService.getId().toString(),
                        eService.getLastDraftDescriptor().getId().toString()
                )
                .tests(Stream.of(publishThankYouPageScenario(eService)));
    }
    private EService prepareDraftEService() {
        createdEService = interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(PRODUCER_TENANT, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.DRAFT)
                .get(EService.class);
        createdEService = interopJourney
                .updateDescriptor(
                        cmd -> cmd.description(VERSION_DESCRIPTION).audience(List.of()),
                        EServiceDescriptorState.DRAFT
                )
                .get(EService.class);
        return createdEService;
    }

    private WebScenario<EServiceEditPage> publishThankYouPageScenario(EService eService) {
        return new WebScenario<>(
                "Pubblicazione bozza e-service da wizard UI: verifica modale di conferma e pagina di feedback",
                this::completeWizardAndConfirmPublish,
                page -> assertPublishThankYouPageContract(page, eService)
        );
    }

    private void completeWizardAndConfirmPublish(EServiceEditPage page) {
        page.generalDataForm().saveDraft();
        page.thresholdAndAttributeForm().assertLoaded();
        page.thresholdAndAttributeForm().saveDraftButton().click();
        page.technicalSpecsForm().assertLoaded();
        String interfacePath = WebEServiceTechnicalData.buildDefault().interfaceAttachmentPath();
        page.technicalSpecsForm().uploadInterface(interfacePath);
        page.technicalSpecsForm().audienceInput().fill(RandomUtils.randomAlphanumericName("audience", 12));
        page.technicalSpecsForm().saveDraftButton().click();
        page.additionalInfoForm().assertLoaded();
        page.additionalInfoForm().goToSummaryButton().click();
        ProducerEServiceSummaryPage summaryPage = page.summaryPage();
        summaryPage.assertLoaded();
        summaryPage.publishButton().click();
        PublishEServiceDialog dialog = summaryPage.publishConfirmationDialog();
        PollingUtils.pollUntil(
                () -> dialog.exists(Gettable.FindPolicy.VISIBLE),
                visible -> visible,
                "Publish confirmation dialog did not appear"
        );
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(dialog.exists(Gettable.FindPolicy.VISIBLE))
                    .as("MOD-01: Publish confirmation dialog is visible")
                    .isTrue();
            softly.assertThat(dialog.title().exists(Gettable.FindPolicy.VISIBLE))
                    .as("MOD-02: Publish confirmation dialog title is visible")
                    .isTrue();
            softly.assertThat(dialog.title().read())
                    .as("MOD-02: Publish confirmation dialog title")
                    .isEqualTo(PUBLISH_MODAL_TITLE);
            softly.assertThat(dialog.description().exists(Gettable.FindPolicy.VISIBLE))
                    .as("MOD-03: Publish confirmation dialog description is visible")
                    .isTrue();
            softly.assertThat(dialog.description().read())
                    .as("MOD-03: Publish confirmation dialog description")
                    .isEqualTo(PUBLISH_MODAL_DESCRIPTION);
            softly.assertThat(dialog.cancelButton().exists(Gettable.FindPolicy.VISIBLE))
                    .as("MOD-04: Publish confirmation dialog cancel button is visible")
                    .isTrue();
            softly.assertThat(dialog.cancelButton().isDisabled())
                    .as("MOD-04: Publish confirmation dialog cancel button is enabled")
                    .isFalse();
            softly.assertThat(dialog.cancelButton().read())
                    .as("MOD-04: Publish confirmation dialog cancel button label")
                    .isEqualTo(MODAL_CANCEL_LABEL);
            softly.assertThat(dialog.confirmButton().exists(Gettable.FindPolicy.VISIBLE))
                    .as("MOD-05: Publish confirmation dialog confirm button is visible")
                    .isTrue();
            softly.assertThat(dialog.confirmButton().isDisabled())
                    .as("MOD-05: Publish confirmation dialog confirm button is enabled")
                    .isFalse();
            softly.assertThat(dialog.confirmButton().read())
                    .as("MOD-05: Publish confirmation dialog confirm button label")
                    .isEqualTo(MODAL_CONFIRM_LABEL);
        });
        dialog.confirmButton().click();
    }

    private void assertPublishThankYouPageContract(EServiceEditPage page, EService eService) {
        EServicePublishThankYouPage thankYouPage = page.publishThankYouPage();
        thankYouPage.assertLoaded();
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(thankYouPage.sideNavContainer().exists(Gettable.FindPolicy.PRESENT))
                    .as("TY-01: SideNav must be absent on PublishThankYouPage")
                    .isFalse();
            softly.assertThat(thankYouPage.breadcrumbs().exists(Gettable.FindPolicy.PRESENT))
                    .as("TY-01: Breadcrumbs must be absent on PublishThankYouPage")
                    .isFalse();
            softly.assertThat(thankYouPage.checkIcon().exists(Gettable.FindPolicy.VISIBLE))
                    .as("TY-02: Confirmation check icon is visible")
                    .isTrue();
            softly.assertThat(thankYouPage.title().exists(Gettable.FindPolicy.VISIBLE))
                    .as("TY-03: Thank you title is visible")
                    .isTrue();
            softly.assertThat(thankYouPage.title().read())
                    .as("TY-03: Thank you title copy")
                    .isEqualTo(THANK_YOU_TITLE);
            softly.assertThat(thankYouPage.description().exists(Gettable.FindPolicy.VISIBLE))
                    .as("TY-04: Thank you description is visible")
                    .isTrue();
            softly.assertThat(thankYouPage.description().read())
                    .as("TY-04: Thank you description copy")
                    .isEqualTo(THANK_YOU_DESCRIPTION);
            softly.assertThat(thankYouPage.bulletList().exists(Gettable.FindPolicy.PRESENT))
                    .as("TY-05: Bullet list must be absent for first version")
                    .isFalse();
            softly.assertThat(thankYouPage.actionButton().exists(Gettable.FindPolicy.VISIBLE))
                    .as("TY-06: Action button is visible")
                    .isTrue();
            softly.assertThat(thankYouPage.actionButton().isDisabled())
                    .as("TY-06: Action button is enabled")
                    .isFalse();
            softly.assertThat(thankYouPage.actionButton().read())
                    .as("TY-06: Action button label")
                    .isEqualTo(THANK_YOU_CLOSE_BUTTON_LABEL);
        });
        thankYouPage.actionButton().click();
        PollingUtils.pollUntil(
                () -> thankYouPage.breadcrumbs().exists(Gettable.FindPolicy.VISIBLE),
                visible -> visible,
                "ProducerEServiceDetailPage breadcrumbs did not appear after clicking Chiudi"
        );
        Assertions.assertThat(thankYouPage.breadcrumbs().items().stream().map(Readable::read).toList())
                .as("TY-07: Detail page breadcrumbs after clicking Chiudi")
                .containsExactly("Erogazione", "I miei e-service", "Visualizza e-service");
        Assertions.assertThat(thankYouPage.title().read())
                .as("TY-07: Detail page title matches published E-Service name")
                .isEqualTo(eService.getName());
    }
}