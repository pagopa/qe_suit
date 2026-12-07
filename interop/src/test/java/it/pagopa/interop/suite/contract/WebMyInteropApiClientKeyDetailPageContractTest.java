package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.client.domain.Client;
import it.pagopa.interop.common.client.domain.ClientKind;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.*;
import it.pagopa.interop.web.client_management.infrastructure.page.MyInteropApiClientKeyDetailPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.RandomUtils;
import it.pagopa.utils.jwt.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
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
public class WebMyInteropApiClientKeyDetailPageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final AuthSession authSession;

    private static final String KEY_NAME = "Chiave di test";
    private static final String EXPECTED_BREADCRUMBS_PATH = "Gestione dei client/Client Interoperabilità/Gestisci client Interoperabilità/Gestisci chiave";

    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        User admin = User.getTenantAdmin(Tenant.COMUNE_DI_MILANO);
        Client client = createPreconditionApiClient(admin);
        String keyId = keyIdOf(client);
        return webContractValidator
                .as(admin, Tenant.COMUNE_DI_MILANO)
                .on(MyInteropApiClientKeyDetailPage.class, client.getId().toString(), keyId)
                .tests(Stream.of(
                        new WebScenario<>(
                                "My Interop API client key detail page shows the expected content and filters",
                                page -> {
                                },
                                page -> {
                                    //--Start assertions for QA-18872 - QA-19844
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    backButtonAbsenceCheck();
                                    Assertions.assertThat(page.breadcrumbs().items().stream().map(it.frontend.e2e.framework.core.capability.core.Readable::read).toList())
                                            .as("Breadcrumbs should be present and in the correct order")
                                            .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
                                    Assertions.assertThat(page.title().read()).as("The page title must be correct").isEqualTo(KEY_NAME);
                                    //--End assertions for QA-18872 - QA-19844
                                }
                        )
                ));
    }

    private Client createPreconditionApiClient(User admin) {
        try (AuthSession.Snapshot ignored = authSession.snapshot()) {
            return interopJourney
                    .switchChannel(Channel.BFF)
                    .withConsumer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                    .createClient(clientConfig -> clientConfig
                            .name(RandomUtils.randomAlphanumericName("client"))
                            .description("Descrizione del client di test")
                            .kind(ClientKind.API)
                            .users(UserRef.of(admin, Tenant.COMUNE_DI_MILANO))
                            .keys(List.of(key -> key.randomClientKey().name(KEY_NAME)))
                    )
                    .get(Client.class);
        }
    }

    @SneakyThrows
    private static String keyIdOf(Client client) {
        return JwtUtils.calculateKidFromPublicKey(client.getLastKey().pair().getPublic());
    }

    private static void backButtonAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='Torna alla lista dei client']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back to clients link should not be present").isFalse();
    }

}
