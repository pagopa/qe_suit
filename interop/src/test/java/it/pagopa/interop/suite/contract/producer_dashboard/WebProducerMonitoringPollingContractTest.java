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

import java.time.Duration;
import static org.awaitility.Awaitility.await;

@DisplayName("Monitoraggio dell’e-service - Refresh")
@Description("""
        Le metriche devono aggiornarsi periodicamente senza ricaricare la pagina, sospendendo il polling in background.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerMonitoringPollingContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardMonitoringMock.PollingMock.class)
    @DisplayName("Aggiornamento automatico delle metriche del monitoraggio")
    @Description("""
            Il contatore delle richieste di fruizione in attesa si aggiorna automaticamente
            alla successiva risposta del BFF, senza ricaricamento del documento.
            """)
    Stream<DynamicTest> automaticallyUpdateMonitoring() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Aggiornamento automatico delle metriche del monitoraggio",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID);
                        },
                        (page, browser) -> {
                            awaitLabel(page.pendingAgreementsCard().pendingAgreements(), "7");
                            var identity = browser.documentIdentity();
                            PollingUtils.pollUntil(() -> page.pendingAgreementsCard().pendingAgreements().read(), "9"::equals,
                                    Duration.ofSeconds(85), Duration.ofSeconds(1), "Le metriche di monitoraggio non si aggiornano automaticamente");
                            assertThat(browser.mockRequestCount("monitoring-metrics-3")).isGreaterThanOrEqualTo(2L);
                            assertThat(browser.documentIdentity()).isEqualTo(identity);
                        })));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.PollingMock.class)
    @DisplayName("Sospensione e ripresa del polling del monitoraggio")
    @Description("""
            Mantenendo il monitoraggio in background per più di un intervallo di polling,
            non devono partire richieste periodiche. Tornando alla scheda, riprendono e aggiornano le metriche
            senza ricaricare il documento.
            """)
    Stream<DynamicTest> pauseAndResumeMonitoring() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Sospensione e ripresa del polling del monitoraggio",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID);
                        },
                        (page, browser) -> {
                            awaitLabel(page.pendingAgreementsCard().pendingAgreements(), "7");
                            var identity = browser.documentIdentity();
                            var hiddenFor = browser.withPageInBackground(() -> {
                                long count = browser.mockRequestCount("monitoring-metrics-3");
                                assertThat(count).isEqualTo(1L);
                                await().pollInSameThread().pollInterval(Duration.ofSeconds(1))
                                        .during(Duration.ofSeconds(70)).atMost(Duration.ofSeconds(75))
                                        .untilAsserted(() -> assertThat(browser.mockRequestCount("monitoring-metrics-3")).isEqualTo(count));
                            });
                            assertThat(hiddenFor).isGreaterThanOrEqualTo(Duration.ofSeconds(60));
                            PollingUtils.pollUntil(() -> page.pendingAgreementsCard().pendingAgreements().read(), "9"::equals,
                                    Duration.ofSeconds(85), Duration.ofSeconds(1), "Il polling di monitoraggio non è ripreso");
                            assertThat(browser.mockRequestCount("monitoring-metrics-3")).isGreaterThanOrEqualTo(2L);
                            assertThat(browser.documentIdentity()).isEqualTo(identity);
                        })));
    }

    private static String normalize(String value) {
        if (value == null) return null;
        return value.replace('\u00a0', ' ').replace('\u202f', ' ')
                .replaceAll("\\s+", " ").replaceAll("\\s*/\\s*", "/").strip();
    }

    private static List<List<String>> rows(Table table) {
        return table.exists() ? table.readCurrentRows().stream()
                .map(row -> row.stream().map(WebProducerMonitoringPollingContractTest::normalize).filter(cell -> !cell.isBlank()).toList())
                .filter(row -> !row.isEmpty()).toList() : List.of();
    }

    private static List<List<String>> awaitRows(Table table, int size, String first) {
        return PollingUtils.pollUntil(() -> rows(table),
                rows -> rows.size() == size && rows.get(0).get(0).contains(first),
                "La tabella non mostra il numero di risultati e la prima riga attesi: " + first);
    }

    private static String awaitLabel(Label label, String expected) {
        return PollingUtils.pollUntil(() -> label.exists() ? normalize(label.read()) : "",
                expected::equals, "Valore non rappresentato: " + expected);
    }

}
