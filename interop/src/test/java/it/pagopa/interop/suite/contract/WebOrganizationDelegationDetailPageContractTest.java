package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.delegation.application.command.ProducerDelegationCreationCommand;
import it.pagopa.interop.common.delegation.domain.Delegation;
import it.pagopa.interop.common.delegation.domain.DelegationState;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.EServiceRef;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.organization_profile.infrastructure.page.OrganizationDelegationDetailPage;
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
public class WebOrganizationDelegationDetailPageContractTest {

    private static final Tenant DELEGATOR = Tenant.COMUNE_DI_MILANO;
    private static final Tenant DELEGATE = Tenant.COMUNE_DI_COMUN_NUOVO;

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final AuthSession authSession;
    private final EntityStore entityStore;

    private static final String EXPECTED_TITLE = "Gestisci delega";
    private static final String EXPECTED_BREADCRUMBS_PATH = "Profilo ente/Deleghe/Gestisci delega";

    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        UUID delegationId = createPreconditionDelegation();
        return webContractValidator
                .as(User.getTenantAdmin(DELEGATOR), DELEGATOR)
                .on(OrganizationDelegationDetailPage.class, delegationId.toString())
                .tests(Stream.of(
                        new WebScenario<>(
                                "Organization delegation detail page shows title and breadcrumbs",
                                page -> {
                                },
                                page -> {
                                    //--Start assertions for QA-18872 - QA-19844
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    backButtonAbsenceCheck();
                                    Assertions.assertThat(page.breadcrumbs().items().stream().map(it.frontend.e2e.framework.core.capability.core.Readable::read).toList())
                                            .as("Breadcrumbs should be present and in the correct order")
                                            .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
                                    Assertions.assertThat(page.title().read()).as("The page title must be correct").isEqualTo(EXPECTED_TITLE);
                                    //--End assertions for QA-18872 - QA-19844
                                }
                        )
                ));
    }

    private UUID createPreconditionDelegation() {
        try (AuthSession.Snapshot ignored = authSession.snapshot()) {
            EService eService = interopJourney
                    .switchChannel(Channel.BFF)
                    .withProducer(DELEGATOR, UserRole.ADMIN)
                    .createEService(EServiceDescriptorState.PUBLISHED)
                    .get(EService.class);

            interopJourney.createProducerDelegation(ProducerDelegationCreationCommand.builder()
                    .delegator(DELEGATOR)
                    .delegate(DELEGATE)
                    .targetState(DelegationState.WAITING_FOR_APPROVAL)
                    .eServiceRef(EServiceRef.of(eService.getId()))
                    .build());

            return entityStore.getLastOrThrow(Delegation.class).getId();
        }
    }

    private static void backButtonAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='Torna a deleghe']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back link should not be present").isFalse();
    }

}
