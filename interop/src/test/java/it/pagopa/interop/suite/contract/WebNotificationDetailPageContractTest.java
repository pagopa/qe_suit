package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.notification.infrastructure.page.NotificationDetailPage;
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
    private final Tenant tenant = Tenant.COMUNE_DI_MILANO;
    private static final String EXPECTED_MANUAL_LINK_HREF = "https://developer.pagopa.it/pdnd-interoperabilita/guides/manuale-operativo-pdnd-interoperabilita/v1.0/riferimenti-tecnici/notifiche";

    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
             return webContractValidator
                .as(User.getTenantAdmin(tenant), tenant)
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
                                            .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
                                    Assertions.assertThat(page.title().read()).as("The page title must be correct").isEqualTo("Gestisci le notifiche");
                                    String fullText = page.pageDescriptionContainer().read();
                                    Assertions.assertThat(fullText)
                                            .contains("Scegli quali notifiche vuoi ricevere via piattaforma e via email.")
                                            .contains("Hai dubbi su come impostare le notifiche? Consulta il manuale");
                                    Assertions.assertThat(page.manualLink().get(Gettable.FindPolicy.CLICKABLE))
                                            .as("Manual link should be clickable")
                                            .isPresent();
                                    Assertions.assertThat(page.manualLink().getHref())
                                            .as("Manual link href should be correct")
                                            .isEqualTo(EXPECTED_MANUAL_LINK_HREF);
                                    //--End assertions for QA-18872 - QA-19844
                                }
                        )
                ));
    }
}
