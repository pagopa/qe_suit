package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.notification.infrastructure.page.NotificationPage;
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
public class WebNotificationPageContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(NotificationPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Consumer purpose template details page shows the expected content and filters",
                                page -> {
                                },
                                page -> {

                                    //--Start assertions for QA-18872 - QA-19844
                                    Assertions.assertThat(page.title().read()).as("The page title must be correct").isEqualTo("Notifiche");
                                    Assertions.assertThat(page.subtitle().read()).as("The page description must be correct").isEqualTo("Qui trovi le notifiche per le attività del tuo ente, ma anche quelle relative alle deleghe.");
                                    Assertions.assertThat(page.manageNotifications().isDisabled())
                                            .as("Manage Notifications button must be enabled")
                                            .isFalse();
                                    page.manageNotifications().readAndAssert("Gestisci notifiche");
                                    //--End assertions for QA-18872 - QA-19844
                                }
                        )
                ));
    }
}
