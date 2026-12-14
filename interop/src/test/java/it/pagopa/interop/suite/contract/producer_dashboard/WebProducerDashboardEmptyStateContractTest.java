package it.pagopa.interop.suite.contract.producer_dashboard;

import it.pagopa.infrastructure.contract.Description;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.mocking.ApiMock;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.suite.contract.mock.producer_dashboard.*;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.*;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.stream.Stream;

import static it.pagopa.interop.suite.contract.mock.producer_dashboard.DashboardMonitoringMock.*;
import static it.pagopa.interop.suite.contract.mock.producer_dashboard.DashboardListsMock.NO_MATCH;
import static org.assertj.core.api.Assertions.assertThat;
import static it.pagopa.interop.suite.contract.producer_dashboard.DashboardChecks.assertSoftly;

@DisplayName("Panoramica erogatore - Stati vuoti")
@Description("""
        La panoramica deve essere comprensibile anche quando l’ente non dispone ancora di e-service.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardEmptyStateContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(EmptyDashboardMock.class)
    @DisplayName("Panoramica di un erogatore senza e-service")
    @Description("""
            In assenza di e-service e fruizioni, la panoramica mostra gli stati vuoti,
            contatori coerenti con l'assenza di dati e nessuna riga nelle tabelle.
            """)
    Stream<DynamicTest> renderEmptyDashboard() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(DashboardChecks.scenarios(ProducerDashboardPage.class, Stream.of(new WebScenario<>(
                        "Panoramica di un erogatore senza e-service",
                        page -> {},
                        page -> {
                            DashboardChecks.check("Empty P1", () -> PollingUtils.pollUntil(() -> page.eservicesCard().emptyState().exists(), Boolean.TRUE::equals, "Empty P1"));
                            DashboardChecks.check("Empty P7", () -> PollingUtils.pollUntil(() -> page.saturationEmptyState().exists(), Boolean.TRUE::equals, "Empty P7"));
                            DashboardChecks.check("Empty P8", () -> PollingUtils.pollUntil(() -> page.archivingEmptyState().exists(), Boolean.TRUE::equals, "Empty P8"));
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:68 softly.assertThat(page.agreementPurposeAlignmentCard().heading().read())", () -> {
                                    softly.assertThat(page.agreementPurposeAlignmentCard().heading().read())
                                            .isEqualTo("Dettaglio richieste di fruizione e finalità");
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:70 softly.assertThat(page.pendingAgreementsCard().viewPendingAgreementsButton().exists()).isFalse(", () -> {
                                    softly.assertThat(page.pendingAgreementsCard().viewPendingAgreementsButton().exists()).isFalse();
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:71 softly.assertThat(page.pendingPurposesCard().viewPendingPurposesButton().exists()).isFalse();", () -> {
                                    softly.assertThat(page.pendingPurposesCard().viewPendingPurposesButton().exists()).isFalse();
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:72 softly.assertThat(page.consumersCard().viewConsumersButton().exists()).isFalse();", () -> {
                                    softly.assertThat(page.consumersCard().viewConsumersButton().exists()).isFalse();
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:73 softly.assertThat(page.averagePurposesCard().viewReceivedPurposesButton().exists()).isFalse();", () -> {
                                    softly.assertThat(page.averagePurposesCard().viewReceivedPurposesButton().exists()).isFalse();
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:74 softly.assertThat(page.eservicesCard().emptyState().exists()).isTrue();", () -> {
                                    softly.assertThat(page.eservicesCard().emptyState().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:75 softly.assertThat(page.eservicesCard().createEServiceButton().exists()).isTrue();", () -> {
                                    softly.assertThat(page.eservicesCard().createEServiceButton().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:76 softly.assertThat(page.pendingAgreementsCard().emptyState().exists()).isTrue();", () -> {
                                    softly.assertThat(page.pendingAgreementsCard().emptyState().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:77 softly.assertThat(page.pendingPurposesCard().emptyState().exists()).isTrue();", () -> {
                                    softly.assertThat(page.pendingPurposesCard().emptyState().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:78 softly.assertThat(page.consumersCard().emptyState().exists()).isTrue();", () -> {
                                    softly.assertThat(page.consumersCard().emptyState().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:79 softly.assertThat(page.agreementPurposeAlignmentCard().activeAgreementWithActivePurpose().read(", () -> {
                                    softly.assertThat(page.agreementPurposeAlignmentCard().activeAgreementWithActivePurpose().read()).isEqualTo("0");
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:80 softly.assertThat(page.agreementPurposeAlignmentCard().activeAgreementWithoutActivePurpose().re", () -> {
                                    softly.assertThat(page.agreementPurposeAlignmentCard().activeAgreementWithoutActivePurpose().read()).isEqualTo("0");
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:81 softly.assertThat(page.agreementPurposeAlignmentCard().suspendedAgreementWithActivePurpose().re", () -> {
                                    softly.assertThat(page.agreementPurposeAlignmentCard().suspendedAgreementWithActivePurpose().read()).isEqualTo("0");
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:82 softly.assertThat(page.averagePurposesCard().averageActivePurposes().read()).isIn(\"0\", \"0,0\");", () -> {
                                    softly.assertThat(page.averagePurposesCard().averageActivePurposes().read()).isIn("0", "0,0");
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:83 softly.assertThat(page.eserviceDetailButtons()).isEmpty();", () -> {
                                    softly.assertThat(page.eserviceDetailButtons()).isEmpty();
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:84 softly.assertThat(page.archivingDetailButtons()).isEmpty();", () -> {
                                    softly.assertThat(page.archivingDetailButtons()).isEmpty();
                                });
                                DashboardChecks.check("WebProducerDashboardEmptyStateContractTest:85 softly.assertThat(page.viewAllEServicesButton().exists()).isFalse();", () -> {
                                    softly.assertThat(page.viewAllEServicesButton().exists()).isFalse();
                                });
                            });
                        }))));
    }

}
