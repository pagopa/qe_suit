package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.organization_profile.infrastructure.page.OrganizationCertifierPage;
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
public class WebOrganizationCertifierPageContractTest {

    private final WebBrowserContractValidator webContractValidator;

    private static final String EXPECTED_TITLE = "Gestione attributi certificati";
    private static final String EXPECTED_SUBTITLE = "Crea nuovi attributi certificati e assegnali agli enti.";
    private static final String EXPECTED_BREADCRUMBS_PATH = "Profilo ente/Gestione attributi";

    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(OrganizationCertifierPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Organization certifier page shows title, subtitle and breadcrumbs",
                                page -> {
                                },
                                page -> {
                                    //--Start assertions for QA-18872 - QA-19844
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    Assertions.assertThat(page.breadcrumbs().items().stream().map(it.frontend.e2e.framework.core.capability.core.Readable::read).toList())
                                            .as("Breadcrumbs should be present and in the correct order")
                                            .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
                                    Assertions.assertThat(page.title().read()).as("The page title must be correct").isEqualTo(EXPECTED_TITLE);
                                    Assertions.assertThat(page.subtitle().read()).as("The page subtitle must be correct").isEqualTo(EXPECTED_SUBTITLE);
                                    //--End assertions for QA-18872 - QA-19844
                                }
                        )
                ));
    }

}
