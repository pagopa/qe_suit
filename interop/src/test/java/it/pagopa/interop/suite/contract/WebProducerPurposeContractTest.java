package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.capability.core.Readable;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.agreement.domain.Agreement;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.common.purpose.domain.Purpose;
import it.pagopa.interop.common.purpose.domain.PurposeVersionState;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.purpose.infrastructure.page.ProducerPurposeDetailPage;
import it.pagopa.interop.web.purpose.infrastructure.page.ProducerPurposeListPage;
import it.pagopa.utils.async.DelayUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.stream.Stream;

//@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@ActiveProfiles({"dev","junit"})
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerPurposeContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final List<String> EXPECTED_BREADCRUMB_LABELS = List.of("Erogazione", "Finalità ricevute", "Gestisci finalità");

    @TestFactory
    Stream<DynamicTest> shouldShowReceivedPurposeListToProducer() {
        Tenant producer = Tenant.COMUNE_DI_MILANO;

        return Stream.of(UserRole.API, UserRole.ADMIN)
                .flatMap(role -> webContractValidator
                        .as(User.getTenantUser(producer, role), producer)
                        .on(ProducerPurposeListPage.class)
                        .tests(Stream.of(new WebScenario<>(
                                "finalità ricevute visibili all'utente " + role.name() + " del Comune di Milano",
                                page -> DelayUtils.waitForSeconds(10),
                                page -> {
                                    page.assertLoaded();
                                    page.purposeHeader().readAndAssert("Finalità");
                                    page.consumerHeader().readAndAssert("Fruitore");
                                    page.stateHeader().readAndAssert("Stato finalità");
                                }
                        ))));
    }

    @TestFactory
    Stream<DynamicTest> shouldShowPurposeDetailToProducer() {
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant consumer = Tenant.PAGO_PA;
        InteropJourney setup = interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .withConsumer(consumer, UserRole.ADMIN)
                .linkAgreement(AgreementState.ACTIVE);

        Agreement agreement = setup.get(Agreement.class);
        Purpose purpose = setup.createPurpose(PurposeVersionState.ACTIVE).get(Purpose.class);

        Assertions.assertThat(purpose.getEserviceId()).isEqualTo(agreement.getEserviceId());
        Assertions.assertThat(purpose.getConsumerId()).isEqualTo(agreement.getConsumerId());

        return Stream.of(UserRole.API, UserRole.ADMIN)
                .flatMap(role -> webContractValidator
                        .as(User.getTenantUser(producer, role), producer)
                        .on(ProducerPurposeDetailPage.class, purpose.getId().toString())
                        .tests(Stream.of(new WebScenario<>(
                                "finalità ricevuta visibile all'utente " + role.name() + " del Comune di Milano",
                                page -> DelayUtils.waitForSeconds(10),
                                page -> {
                                    page.assertLoaded();
                                    page.pageTitle().readAndAssert(purpose.getTitle());
                                    //--Start assertions for QA-18872 - QA-19844
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    Assertions.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                                            .as("E-service creation breadcrumb labels in order")
                                            .containsExactlyElementsOf(EXPECTED_BREADCRUMB_LABELS);
                                    backButtonAbsenceCheck();
                                    //--End assertions for QA-18872 - QA-19844
                                }
                        ))));
    }

    private static void backButtonAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='Torna alle richieste']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back to requests link should not be present").isFalse();
    }
}
