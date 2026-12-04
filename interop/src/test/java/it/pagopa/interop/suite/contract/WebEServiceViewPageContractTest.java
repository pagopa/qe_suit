package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.page.EServiceViewPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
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
public class WebEServiceViewPageContractTest {
    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private static final String EXPECTED_BREADCRUMBS_PATH = "Erogazione/I miei e-service/Gestisci e-service";
    /**
     * Verifies that the e-service view page shows the expected
     * breadcrumbs, title.
     */
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        final var eService = interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .createEService().get(EService.class);
        String[] pathParams = {eService.getId().toString(), eService.getLastDraftDescriptor().getId().toString()};

        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(EServiceViewPage.class, pathParams)
                .tests(Stream.of(
                        new WebScenario<>(
                                "EService view page shows the expected content and filters",
                                page -> {
                                },
                                page -> {

                                    //--Start assertions for QA-18872 - QA-19844
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    Assertions.assertThat(page.breadcrumbs().items().stream().map(it.frontend.e2e.framework.core.capability.core.Readable::read).toList())
                                            .as("Breadcrumbs should be present and in the correct order")
                                            .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
                                    backButtonAbsenceCheck();
                                    String pageTitle = page.pageTitle().read();
                                    Assertions.assertThat(pageTitle).as("The page title must be correct").isEqualTo(eService.getName());
                                    //--End assertions for QA-18872 - QA-19844

                                }
                        )
                ));
    }

    private static void backButtonAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='Torna agli e-service']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back to purposes link should not be present").isFalse();
    }
}
