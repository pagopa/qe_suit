package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.dev_tools.infrastructure.page.DebugClientAssertionPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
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
public class WebDebugClientAssertionContractTest {

    private final WebBrowserContractValidator webContractValidator;

    private static final String EXPECTED_BREADCRUMBS_PATH = "Strumenti per lo sviluppo/Debug client assertion";

    @TestFactory
    Stream<DynamicTest> shouldValidateDebugClientAssertionForm() {
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(DebugClientAssertionPage.class)
                .tests(scenarios());
    }

    private Stream<WebScenario<DebugClientAssertionPage>> scenarios() {
        return Stream.of(
                new WebScenario<>(
                        "pagina mostra breadcrumbs, titolo e sottotitolo",
                        page -> {
                        },
                        page -> {
                            //--Start assertions for QA-18872 - QA-19844
                            page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();

                            Assertions.assertThat(page.breadcrumbs().items().stream().map(it.frontend.e2e.framework.core.capability.core.Readable::read).toList())
                                    .as("Breadcrumbs should be present and in the correct order")
                                    .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
                            Assertions.assertThat(page.pageTitle().read()).as("The page title must be correct").isEqualTo("Debug della client assertion");
                            Assertions.assertThat(page.subtitle().read()).as("The page subtitle must be correct")
                                    .isEqualTo("Usa il simulatore per verificare la richiesta del voucher e individuare eventuali errori.");
                            //--End assertions for QA-18872 - QA-19844
                        }
                ),

                new WebScenario<>(
                        "client assertion vuota",
                        page -> {
                            page.clientAssertionInput().fill(" ");
                            page.submitButton().click();
                        },
                        page -> Assertions.assertThat(
                                page.getClientAssertionErrorMessage()
                        ).isEqualTo("Inserisci un JWT valido.")
                ),

                new WebScenario<>(
                        "client assertion non valida",
                        page -> {
                            page.clientAssertionInput()
                                    .fill("invalid client assertion");
                            page.submitButton().click();
                        },
                        page -> Assertions.assertThat(
                                page.getClientAssertionErrorMessage()
                        ).isEqualTo("Inserisci un JWT valido.")
                ),

                new WebScenario<>(
                        "client id vuoto",
                        page -> {
                            page.clientIdInput().fill(" ");
                            page.submitButton().click();
                        },
                        page -> Assertions.assertThat(
                                page.getClientIdErrorMessage()
                        ).isEqualTo("Inserisci un UUID valido.")
                )
        );
    }
}