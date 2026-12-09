package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.notification.infrastructure.page.NotificationDetailPage;
import it.pagopa.interop.web.notification.infrastructure.page.NotificationPage;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.stream.Stream;

//@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@ActiveProfiles({"dev","junit"})
@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                WebJUnitSuitConfig.class
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebNotificationDetailPageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private static final String EXPECTED_BREADCRUMBS_PATH = "Notifiche/Gestisci notifiche";

    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(NotificationDetailPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Consumer purpose template details page shows the expected content and filters",
                                page -> {
                                },
                                page -> {
                                    //--Start assertions for QA-18872 - QA-19844
                                    Assertions.assertThat(page.breadcrumbs().items().stream().map(it.frontend.e2e.framework.core.capability.core.Readable::read).toList())
                                            .as("Breadcrumbs should be present and in the correct order")
                                            .containsExactly(EXPECTED_BREADCRUMBS_PATH);
                                    Assertions.assertThat(page.title().read()).as("The page title must be correct").isEqualTo("Gestisci le notifiche");
                                    Assertions.assertThat(page.subtitle().read()).as("The page description must be correct").isEqualTo("Scegli quali notifiche vuoi ricevere via piattaforma e via email.\u2028Hai dubbi su come impostare le notifiche? Consulta il manuale");
                                    //--End assertions for QA-18872 - QA-19844
                                }
                        )
                ));
    }
}
