package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.web.capability.core.Gettable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.client_management.infrastructure.page.MyInteropApiClientPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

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
public class WebMyInteropApiClientPageContractTest {

    private static final List<String> EXPECTED_BREADCRUMB_LABELS = List.of("Gestione dei client", "Client Interoperabilità");

    private final WebBrowserContractValidator webContractValidator;

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(MyInteropApiClientPage.class)
                .tests(contractScenario());
    }

    private Stream<WebScenario<MyInteropApiClientPage>> contractScenario() {
        return Stream.of(
                new WebScenario<>(
                        "My Interop API client page shows the expected content, actions, filter and table headers",
                        page -> {
                        },
                        page -> assertSoftly(softly -> {
                            page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                            softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                                    .as("Breadcrumbs should be present and in the correct order")
                                    .containsExactlyElementsOf(EXPECTED_BREADCRUMB_LABELS);

                            softly.assertThat(page.title().read())
                                    .as("The page title must be present")
                                    .isNotBlank();
                            softly.assertThat(page.title().read())
                                    .as("The page title must be correct")
                                    .isEqualTo("I miei client Interoperabilità");

                            softly.assertThat(page.description().read())
                                    .as("The page description must be present")
                                    .isNotBlank();
                            softly.assertThat(page.description().read())
                                    .as("The page description must be correct")
                                    .isEqualTo("Crea e gestisci i client Interoperabilità che ti permettono di usare le API della piattaforma PDND.");

                            softly.assertThat(page.createNewButton().exists(Gettable.FindPolicy.PRESENT))
                                    .as("Create new button should be present")
                                    .isTrue();
                            softly.assertThat(page.createNewButton().exists(Gettable.FindPolicy.VISIBLE))
                                    .as("Create new button should be visible")
                                    .isTrue();
                            softly.assertThat(page.createNewButton().isDisabled())
                                    .as("Create new button should be enabled")
                                    .isFalse();
                            softly.assertThat(page.createNewButton().read())
                                    .as("Create new button label")
                                    .isEqualTo("Crea nuovo");

                            softly.assertThat(page.nameFilterInput().exists(Gettable.FindPolicy.PRESENT))
                                    .as("Name filter input should be present")
                                    .isTrue();
                            softly.assertThat(page.nameFilterInput().exists(Gettable.FindPolicy.VISIBLE))
                                    .as("Name filter input should be visible")
                                    .isTrue();
                            softly.assertThat(page.nameFilterInput().get(Gettable.FindPolicy.PRESENT))
                                    .as("Name filter input should be enabled")
                                    .hasValueSatisfying(el -> softly.assertThat(el.getAttributes())
                                            .doesNotContainKey("disabled"));
                            softly.assertThat(page.nameFilterInput().getLabelText())
                                    .as("Name filter label")
                                    .isEqualTo("Cerca per nome");
                            softly.assertThat(page.nameFilterInput().read())
                                    .as("Name filter initial value")
                                    .isEmpty();

                            softly.assertThat(page.clientsTable().exists(Gettable.FindPolicy.PRESENT))
                                    .as("Clients table should be present")
                                    .isTrue();
                            softly.assertThat(page.clientsTable().exists(Gettable.FindPolicy.VISIBLE))
                                    .as("Clients table should be visible")
                                    .isTrue();
                            softly.assertThat(page.clientsTable().getColumnHeaders())
                                    .as("Clients table headers")
                                    .containsExactly("Client", "Admin API", "");
                        })
                )
        );
    }

}
