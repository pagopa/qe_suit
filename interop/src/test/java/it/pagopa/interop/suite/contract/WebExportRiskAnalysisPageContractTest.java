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
import it.pagopa.interop.web.dev_tools.infrastructure.page.ExportRiskAnalysisPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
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
public class WebExportRiskAnalysisPageContractTest {

    private static final String EXPECTED_EXIT_LINK_HREF = "/ui/it/tool-sviluppo";
    private final WebBrowserContractValidator webContractValidator;

    private static final String EXPECTED_TITLE = "Export analisi del rischio";
    private static final String EXPECTED_SUBTITLE = "Esporta in formato JSON l’analisi del rischio compilata in piattaforma e usala nelle chiamate API per creare una finalità nei flussi machine to machine.";

    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(ExportRiskAnalysisPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Export risk analysis page shows exit button, title and subtitle",
                                page -> {
                                },
                                page -> {
                                    breadcrumbsAbsenceCheck();
                                    Assertions.assertThat(page.exitLink().exists(Gettable.FindPolicy.CLICKABLE)).as("The exit link must be clickable").isTrue();
                                    Assertions.assertThat(page.exitLink().read()).as("The exit link text must be correct").contains("Esci");
                                    Assertions.assertThat(page.exitLink().getHref()).as("The exit link must be correct").isEqualTo(EXPECTED_EXIT_LINK_HREF);
                                    Assertions.assertThat(page.title().read()).as("The page title must be correct").isEqualTo(EXPECTED_TITLE);
                                    Assertions.assertThat(page.subtitle().read()).as("The page subtitle must be correct").isEqualTo(EXPECTED_SUBTITLE);
                                    assertExitDialog(page);
                                }
                        )
                ));
    }

    /** Must be the last step of a scenario because "Esci" navigates away. */
    private void assertExitDialog(ExportRiskAnalysisPage page) {
        String value = "test-exit-dialog";
        page.institutionalPurposeInput().cleanAndWriteAndAssert(value);
        page.exitLink().click();

        var dialog = page.exitConfirmationDialog();
        dialog.awaitOpened();
        dialog.assertLoaded();
        Assertions.assertThat(dialog.backToEditingButton().isDisabled()).as("Back to editing must be enabled").isFalse();
        Assertions.assertThat(dialog.exitButton().isDisabled()).as("Exit must be enabled").isFalse();

        dialog.backToEditingButton().click();
        dialog.awaitClosed();
        Assertions.assertThat(currentUrl()).as("User must stay on the page").endsWith("/export-analisi-del-rischio");
        Assertions.assertThat(page.institutionalPurposeInput().read()).as("Entered value must be preserved").isEqualTo(value);

        page.exitLink().click();
        dialog.awaitOpened();
        dialog.exitButton().click();
        PollingUtils.pollUntil(
                () -> currentUrl(),
                url -> url.endsWith(EXPECTED_EXIT_LINK_HREF.replace("/ui/it", "")),
                "User was not redirected to the dev tools page"
        );
    }

    private static String currentUrl() {
        return WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0).getLocation().getUrl();
    }

    private static void breadcrumbsAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//nav[contains(@class, 'MuiBreadcrumbs-root')]"),
                        Gettable.FindPolicy.PRESENT))
                .as("Breadcrumbs should not be present").isFalse();
    }

}
