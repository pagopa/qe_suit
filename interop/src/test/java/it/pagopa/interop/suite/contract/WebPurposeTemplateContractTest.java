package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplate;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplateState;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.purpose_template.infrastructure.page.PurposeTemplateCreationPage;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.stream.Stream;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                WebJUnitSuitConfig.class
        },
        properties = {
                "channel.web.browser=chrome",
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebPurposeTemplateContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    private final String EXPECTED_EXIT_LINK_HREF = "/ui/it/fruizione/template-finalita";

    @TestFactory
    Stream<DynamicTest> createPurposeTemplate() {
        var purposeTemplateId = interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(Tenant.COMUNE_DI_MILANO)
                .createPurposeTemplate(Tenant.COMUNE_DI_MILANO, PurposeTemplateState.DRAFT)
                .get(PurposeTemplate.class)
                .getId();

        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(PurposeTemplateCreationPage.class, purposeTemplateId.toString())
                .tests(createPurposeTemplateScenarios());
    }

    private Stream<WebScenario<PurposeTemplateCreationPage>> createPurposeTemplateScenarios() {
        return Stream.of(
                new WebScenario<>(
                        "purpose template form displays its main fields",
                        page -> {
                        },
                        (page) -> SoftAssertions.assertSoftly(softly -> {
                            //--Start assertions for QA-18872 - QA-19844
                            backButtonAbsenceCheck();
                            breadcrumbsAbsenceCheck();
                            Assertions.assertThat(page.exitLink().exists(Gettable.FindPolicy.CLICKABLE)).as("The exit link must be clickable").isTrue();
                            Assertions.assertThat(page.exitLink().read()).as("The exit link text must be correct").contains("Esci");
                            Assertions.assertThat(page.exitLink().getHref()).as("The exit link must be correct").isEqualTo(EXPECTED_EXIT_LINK_HREF);
                            //--End assertions for QA-18872 - QA-19844

                            softly.assertThat(page.nameField().read())
                                    .as("Purpose template name is not blank")
                                    .isNotBlank();
                            softly.assertThat(page.descriptionField().read())
                                    .as("Purpose template description is readable")
                                    .isNotNull();
                            softly.assertThat(page.freeOfChargeSwitch().get())
                                    .as("Free-of-charge switch is present")
                                    .isPresent();
                        })
                ),
                new WebScenario<>(
                        "enabling the free-of-charge switch shows the explanation field",
                        page -> {
                            if (!page.freeOfChargeSwitch().isChecked()) page.freeOfChargeSwitch().click();
                        },
                        (page) -> {
                            SoftAssertions.assertSoftly(softly -> {
                                softly.assertThat(page.freeOfChargeSwitch().isChecked())
                                        .as("Free-of-charge switch is checked")
                                        .isTrue();
                                softly.assertThat(page.freeOfChargeExplanationField().exists())
                                        .as("Free-of-charge explanation field is present when switch is on")
                                        .isTrue();
                            });
                        }
                ),
                new WebScenario<>(
                        "disabling the free-of-charge switch hides the explanation field",
                        page -> {
                            if (page.freeOfChargeSwitch().isChecked()) page.freeOfChargeSwitch().click();
                        },
                        (page) -> SoftAssertions.assertSoftly(softly -> {
                            softly.assertThat(page.freeOfChargeSwitch().isChecked())
                                    .as("Free-of-charge switch is not checked")
                                    .isFalse();
                            softly.assertThat(page.freeOfChargeExplanationField().exists())
                                    .as("Free-of-charge explanation field is absent when switch is off")
                                    .isFalse();
                        })
                ),
                new WebScenario<>(
                        "asserting the exit confirmation dialog",
                        page ->{},
                        page -> {
                            //--Start assertions for QA-18872 - QA-19844
                            assertExitDialog(page);
                            //--End assertions for QA-18872 - QA-19844
                        }
                )
        );
    }

    private static void backButtonAbsenceCheck (){
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='Torna ai template di finalità']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back to purposes link should not be present").isFalse();
    }

    private static void breadcrumbsAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//nav[contains(@class, 'MuiBreadcrumbs-root')]"),
                        Gettable.FindPolicy.PRESENT))
                .as("Breadcrumbs should not be present").isFalse();
    }

    /**
     * Verifies the exit confirmation dialog after editing a field: "Torna alla compilazione" keeps the user
     * on the page, "Esci" returns to the purposes list. Must be the last step of a scenario because it navigates away.
     */
    private void assertExitDialog(PurposeTemplateCreationPage page) {
        String pageUrl = currentUrl();
        page.nameField().fill("test");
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
                WebPurposeTemplateContractTest::currentUrl,
                url -> url.endsWith(EXPECTED_EXIT_LINK_HREF.replace("/ui/it", "")),
                "User was not redirected to the consumer purposes list"
        );
    }

    private static String currentUrl() {
        return WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0).getLocation().getUrl();
    }
}
