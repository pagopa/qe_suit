package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.attribute.domain.Attribute;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.organization_profile.infrastructure.page.OrganizationCertifierAttributePage;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.UUID;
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
public class WebOrganizationCertifierAttributePageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final AuthSession authSession;

    private static final String EXPECTED_BREADCRUMBS_PATH = "Profilo ente/Gestione attributi/Visualizza attributo";

    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        Attribute attribute = createPreconditionCertifiedAttribute();
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(OrganizationCertifierAttributePage.class, attribute.getId().toString())
                .tests(Stream.of(
                        new WebScenario<>(
                                "Organization certifier attribute page shows attribute name as title and breadcrumbs",
                                page -> {
                                },
                                page -> {
                                    //--Start assertions for QA-18872 - QA-19844
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    backButtonAbsenceCheck();
                                    Assertions.assertThat(page.breadcrumbs().items().stream().map(it.frontend.e2e.framework.core.capability.core.Readable::read).toList())
                                            .as("Breadcrumbs should be present and in the correct order")
                                            .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
                                    Assertions.assertThat(page.title().read()).as("The page title must be the attribute name").isEqualTo(attribute.getName());
                                    //--End assertions for QA-18872 - QA-19844
                                }
                        )
                ));
    }

    private Attribute createPreconditionCertifiedAttribute() {
        try (AuthSession.Snapshot ignored = authSession.snapshot()) {
            return interopJourney
                    .switchChannel(Channel.BFF)
                    .withProducer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                    .createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
        }
    }

    private static void backButtonAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='Torna alla lista degli attributi']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back link should not be present").isFalse();
    }

}
