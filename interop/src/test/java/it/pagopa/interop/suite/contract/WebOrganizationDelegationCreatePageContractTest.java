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
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.organization_profile.infrastructure.page.OrganizationDelegationCreatePage;
import it.pagopa.utils.RandomUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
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
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebOrganizationDelegationCreatePageContractTest {

    private static final String EXPECTED_EXIT_LINK_HREF = "/ui/it/aderente/deleghe";
    private static final String BACK_TO_DELEGATIONS_LABEL = "Torna alle deleghe";

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(OrganizationDelegationCreatePage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Organization delegation create page shows the expected content and exit dialog",
                                page -> {
                                },
                                page -> {
                                    //--Start assertions for QA-18872 - QA-19844
                                    backButtonAbsenceCheck();
                                    breadcrumbsAbsenceCheck();
                                    Assertions.assertThat(page.exitLink().exists(Gettable.FindPolicy.CLICKABLE)).as("The exit link must be clickable").isTrue();
                                    Assertions.assertThat(page.exitLink().read()).as("The exit link text must be correct").contains("Esci");
                                    Assertions.assertThat(page.exitLink().getHref()).as("The exit link must be correct").isEqualTo(EXPECTED_EXIT_LINK_HREF);
                                    //--End assertions for QA-18872 - QA-19844
                                    assertExitDialog(page);
                                }
                        )
                ));
    }

    /** Must be the last step of a scenario because "Esci" navigates away. */
    private void assertExitDialog(OrganizationDelegationCreatePage page) {
        Assertions.assertThat(page.firstStep().title().read()).as("First step must be displayed").isEqualTo("Tipologie di delega");

        page.firstStep().selectProducerDelegation();
        page.continueButton().click();
        var secondStep = page.secondStep();
        PollingUtils.pollUntil(
                () -> secondStep.title().read(),
                title -> title != null && title.contains("erogazione"),
                "Second step did not become active"
        );
        secondStep.eServiceToBeCreatedSwitch().setChecked(true);

        String name = RandomUtils.randomAlphanumericName("eservice-delega", 12);
        secondStep.eServiceNameInput().cleanAndWriteAndAssert(name);
        page.exitLink().click();

        var dialog = page.exitConfirmationDialog();
        dialog.awaitOpened();
        dialog.assertLoaded();
        Assertions.assertThat(dialog.backToEditingButton().isDisabled()).as("Back to editing must be enabled").isFalse();
        Assertions.assertThat(dialog.exitButton().isDisabled()).as("Exit must be enabled").isFalse();

        dialog.backToEditingButton().click();
        dialog.awaitClosed();
        Assertions.assertThat(currentUrl()).as("User must stay on the create page").endsWith("/crea");
        Assertions.assertThat(secondStep.eServiceNameInput().read())
                .as("Entered value must be preserved")
                .isEqualTo(name);

        page.exitLink().click();
        dialog.awaitOpened();
        dialog.exitButton().click();
        PollingUtils.pollUntil(
                () -> currentUrl(),
                url -> url.endsWith(EXPECTED_EXIT_LINK_HREF.replace("/ui/it", "")),
                "User was not redirected to the delegations list"
        );
    }

    private static String currentUrl() {
        return WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0).getLocation().getUrl();
    }

    private static void backButtonAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='" + BACK_TO_DELEGATIONS_LABEL + "']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back to delegations link should not be present").isFalse();
    }

    private static void breadcrumbsAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//nav[contains(@class, 'MuiBreadcrumbs-root')]"),
                        Gettable.FindPolicy.PRESENT))
                .as("Breadcrumbs should not be present").isFalse();
    }
}
