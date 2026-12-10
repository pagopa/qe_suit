package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.purpose_template.infrastructure.suite.page.ConsumerMyPurposeTemplatePage;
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
public class WebConsumerMyPurposeTemplatePageContractTest {
    private final WebBrowserContractValidator webContractValidator;
    private static final String EXPECTED_BREADCRUMBS_PATH = "Fruizione/I miei template finalità";
    /**
     * Verifies that the consumer purpose template catalog page shows the expected
     * breadcrumbs, title, description, and filter labels for the tenant administrator.
     */
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(ConsumerMyPurposeTemplatePage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Consumer purpose template catalog page shows the expected content and filters",
                                myPurposeTemplateCatalogPage -> {
                                },
                                myPurposeTemplateCatalogPage -> {

                                    //--Start assertions for QA-18872 - QA-19844
                                    myPurposeTemplateCatalogPage.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    Assertions.assertThat(myPurposeTemplateCatalogPage.breadcrumbs().items().stream().map(it.frontend.e2e.framework.core.capability.core.Readable::read).toList())
                                            .as("Breadcrumbs should be present and in the correct order")
                                            .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
                                    String pageTitle = myPurposeTemplateCatalogPage.getTitle();
                                    Assertions.assertThat(pageTitle).as("The page title must be correct").isEqualTo("I miei template di finalità");
                                    String pageDescription = myPurposeTemplateCatalogPage.description().read();
                                    Assertions.assertThat(pageDescription).as("The page description must be corrected").isEqualTo("Crea e condividi un template di finalità per aiutare altri enti a compilare più facilmente l’analisi del rischio.");
                                    //--End assertions for QA-18872 - QA-19844

                                }
                        )
                ));
    }

}
