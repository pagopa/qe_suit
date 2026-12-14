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
import org.assertj.core.api.SoftAssertions;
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
import static org.assertj.core.api.SoftAssertions.assertSoftly;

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
                .tests(Stream.of(new WebScenario<>(
                        "Panoramica di un erogatore senza e-service",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica");
                        },
                        page -> assertSoftly(softly -> {
                            softly.assertThatCode(() -> PollingUtils.pollUntil(() -> page.eservicesCard().emptyState().exists(), Boolean.TRUE::equals, "Empty P1")).as("Empty P1").doesNotThrowAnyException();
                            softly.assertThatCode(() -> PollingUtils.pollUntil(() -> page.saturationEmptyState().exists(), Boolean.TRUE::equals, "Empty P7")).as("Empty P7").doesNotThrowAnyException();
                            softly.assertThatCode(() -> PollingUtils.pollUntil(() -> page.archivingEmptyState().exists(), Boolean.TRUE::equals, "Empty P8")).as("Empty P8").doesNotThrowAnyException();
                            softly.assertThat(page.agreementPurposeAlignmentCard().heading().read())
                                    .isEqualTo("Dettaglio richieste di fruizione e finalità");
                            softly.assertThat(page.pendingAgreementsCard().viewPendingAgreementsButton().exists()).isFalse();
                            softly.assertThat(page.pendingPurposesCard().viewPendingPurposesButton().exists()).isFalse();
                            softly.assertThat(page.consumersCard().viewConsumersButton().exists()).isFalse();
                            softly.assertThat(page.averagePurposesCard().viewReceivedPurposesButton().exists()).isFalse();
                            softly.assertThat(page.eservicesCard().emptyState().exists()).isTrue();
                            softly.assertThat(page.eservicesCard().createEServiceButton().exists()).isTrue();
                            softly.assertThat(page.pendingAgreementsCard().emptyState().exists()).isTrue();
                            softly.assertThat(page.pendingPurposesCard().emptyState().exists()).isTrue();
                            softly.assertThat(page.consumersCard().emptyState().exists()).isTrue();
                            softly.assertThat(page.agreementPurposeAlignmentCard().activeAgreementWithActivePurpose().read()).isEqualTo("0");
                            softly.assertThat(page.agreementPurposeAlignmentCard().activeAgreementWithoutActivePurpose().read()).isEqualTo("0");
                            softly.assertThat(page.agreementPurposeAlignmentCard().suspendedAgreementWithActivePurpose().read()).isEqualTo("0");
                            softly.assertThat(page.averagePurposesCard().averageActivePurposes().read()).isIn("0", "0,0");
                            softly.assertThat(page.eserviceDetailButtons()).isEmpty();
                            softly.assertThat(page.archivingDetailButtons()).isEmpty();
                            softly.assertThat(page.viewAllEServicesButton().exists()).isFalse();
                        }))));
    }

}
