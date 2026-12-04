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
import it.pagopa.interop.web.purpose.infrastructure.page.ConsumerPurposeTemplateDetailsPage;
import it.pagopa.interop.web.purpose_template.infrastructure.suite.page.ConsumerPurposeTemplateCatalogPage;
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
public class WebConsumerPurposeTemplateDetailsPageContractTest {
    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private static final String EXPECTED_BREADCRUMBS_PATH = "Fruizione/Tutti i template finalità/Visualizza template";

    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        var purposeTemplate = interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(Tenant.COMUNE_DI_MILANO)
                .createPurposeTemplate(Tenant.COMUNE_DI_MILANO, PurposeTemplateState.DRAFT)
                .get(PurposeTemplate.class);

        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(ConsumerPurposeTemplateDetailsPage.class, purposeTemplate.getId().toString())
                .tests(Stream.of(
                        new WebScenario<>(
                                "Consumer purpose template details page shows the expected content and filters",
                                page -> {
                                },
                                page -> {

                                    //--Start assertions for QA-18872 - QA-19844
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    backButtonAbsenceCheck();
                                    Assertions.assertThat(page.breadcrumbs().items().stream().map(it.frontend.e2e.framework.core.capability.core.Readable::read).toList())
                                            .as("Breadcrumbs should be present and in the correct order")
                                            .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
                                    String pageTitle = page.title().read();
                                    Assertions.assertThat(pageTitle).as("The page title must be correct").isEqualTo(purposeTemplate.getTitle());
                                     //--End assertions for QA-18872 - QA-19844
                                }
                        )
                ));
    }

    private static void backButtonAbsenceCheck (){
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='Torna ai template']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back to purposes link should not be present").isFalse();
    }
}
