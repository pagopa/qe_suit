package it.pagopa.interop.suite.contract;

import it.pagopa.interop.web.infrastructure.suit.utils.WebNavigationAssertions;
import it.frontend.e2e.framework.core.capability.core.Gettable;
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
import it.pagopa.interop.web.purpose_template.infrastructure.page.PurposeTemplateCreationSummaryPage;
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
        },
        properties = {
                "channel.web.browser=chrome",
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebPurposeTemplateCreationSummaryPageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private static final String EXPECTED_EXIT_LINK_HREF = "/ui/it/fruizione/template-finalita";

    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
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
                .on(PurposeTemplateCreationSummaryPage.class, purposeTemplateId.toString())
                .tests(Stream.of(
                        new WebScenario<>(
                                "Consumer purpose template details page shows the expected content and filters",
                                page -> {
                                },
                                page -> {

                                    //--Start assertions for QA-18872 - QA-19844
                                    WebNavigationAssertions.isActionLinkAbsent("Torna ai template");
                                    WebNavigationAssertions.isBreadcrumbsAbsent();
                                    Assertions.assertThat(page.exitLink().exists(Gettable.FindPolicy.CLICKABLE)).as("The exit link must be clickable").isTrue();
                                    Assertions.assertThat(page.exitLink().read()).as("The exit link text must be correct").contains("Esci");
                                    Assertions.assertThat(page.exitLink().getHref()).as("The exit link must be correct").isEqualTo(EXPECTED_EXIT_LINK_HREF);
                                    //--End assertions for QA-18872 - QA-19844
                                }
                        )
                ));
    }

}
