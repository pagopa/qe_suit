package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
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
public class WebConsumerPurposeTemplateCatalogPageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private static final String EXPECTED_BREADCRUMBS_PATH = "Fruizione/Tutti i template finalità";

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
                .on(ConsumerPurposeTemplateCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Consumer purpose template catalog page shows the expected content and filters",
                                purposeTemplateCatalogPage -> {
                                },
                                purposeTemplateCatalogPage -> {

                                    //--Start assertions for QA-18872 - QA-19844
                                    purposeTemplateCatalogPage.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    backButtonAbsenceCheck();
                                    Assertions.assertThat(purposeTemplateCatalogPage.breadcrumbs().items().stream().map(it.frontend.e2e.framework.core.capability.core.Readable::read).toList())
                                            .as("Breadcrumbs should be present and in the correct order")
                                            .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
                                    String pageTitle = purposeTemplateCatalogPage.getTitle();
                                    Assertions.assertThat(pageTitle).as("The page title must be correct").isEqualTo("Tutti i template di finalità");
                                    String pageDescription = purposeTemplateCatalogPage.getDescription();
                                    Assertions.assertThat(pageDescription).as("The page description must be corrected").isEqualTo("Qui trovi i template di finalità creati e condivisi da tutti gli enti: usali per creare una finalità che include un’analisi del rischio precompilata.");
                                    //--End assertions for QA-18872 - QA-19844



                                    purposeTemplateCatalogPage.nameFilter().label().readAndAssert("Cerca per nome");
                                    purposeTemplateCatalogPage.creatorFilter().label().readAndAssert("Ente realizzatore");
                                    purposeTemplateCatalogPage.eServiceFilter().label().readAndAssert("Cerca per e-service");
                                    purposeTemplateCatalogPage.targetTenantKindFilter().label().readAndAssert("Ente destinatario");
                                }
                        )
                ));
    }

    private static void backButtonAbsenceCheck (){
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='Torna alle finalità']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back to purposes link should not be present").isFalse();
    }
}
