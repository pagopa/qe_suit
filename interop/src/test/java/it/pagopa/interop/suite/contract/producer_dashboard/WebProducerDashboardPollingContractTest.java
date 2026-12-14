package it.pagopa.interop.suite.contract.producer_dashboard;

import it.pagopa.infrastructure.contract.Description;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.mocking.ApiMock;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.suite.contract.mock.producer_dashboard.DashboardPollingMock;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerDashboardPage;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.Duration;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@DisplayName("Panoramica erogatore - Aggiornamento automatico")
@Description("""
        Le metriche della panoramica devono aggiornarsi periodicamente senza ricaricare
        il documento. Il polling deve essere sospeso quando la scheda non è attiva
        e riprendere quando l'erogatore torna a consultarla.

        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardPollingContractTest {

    private static final Duration POLLING_TIMEOUT = Duration.ofSeconds(85);
    private static final Duration BACKGROUND_INTERVAL = Duration.ofSeconds(70);
    private static final Duration SAMPLE_INTERVAL = Duration.ofSeconds(1);

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardPollingMock.class)
    @DisplayName("Aggiornamento delle metriche senza reload")
    @Description("""
            Dato il conteggio iniziale di sette richieste in attesa, il BFF restituisce
            nove richieste alla chiamata successiva. Il frontend aggiorna il contatore
            senza ricaricare il documento o richiedere interazioni dell'utente.

            """)
    Stream<DynamicTest> automaticallyUpdateMetrics() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Il contatore delle richieste si aggiorna automaticamente da 7 a 9",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica");
                        },
                        (page, browser) -> {
                            assertInitialMetrics(page);
                            var document = browser.documentIdentity();
                            assertUpdatedMetrics(page);
                            assertThat(browser.mockRequestCount("dashboard-metrics"))
                                    .as("Dashboard metrics API is called again")
                                    .isGreaterThanOrEqualTo(2L);
                            assertThat(browser.documentIdentity())
                                    .as("Dashboard document has not been reloaded")
                                    .isEqualTo(document);
                        })));
    }

    @TestFactory
    @ApiMock(DashboardPollingMock.class)
    @DisplayName("Sospensione e ripresa del polling")
    @Description("""
            Con la panoramica in background per più di un intervallo di polling,
            non devono partire nuove richieste delle metriche. Tornando alla scheda,
            il polling riprende e i dati vengono aggiornati senza reload.
            """)
    Stream<DynamicTest> pauseAndResumePolling() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Le richieste periodiche si fermano in background e riprendono in primo piano",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica");
                        },
                        (page, browser) -> {
                            assertInitialMetrics(page);
                            var document = browser.documentIdentity();
                            var hiddenFor = browser.withPageInBackground(() -> {
                                long metricsRequests = browser.mockRequestCount("dashboard-metrics");
                                long consumersRequests = browser.mockRequestCount("dashboard-consumers-preview");
                                assertThat(metricsRequests).as("Only the initial metrics request has occurred")
                                        .isEqualTo(1L);
                                assertThat(consumersRequests).as("Only the initial consumers request has occurred")
                                        .isEqualTo(1L);
                                await().pollInSameThread().pollInterval(SAMPLE_INTERVAL)
                                        .during(BACKGROUND_INTERVAL)
                                        .atMost(BACKGROUND_INTERVAL.plusSeconds(5))
                                        .untilAsserted(() -> {
                                            assertThat(browser.mockRequestCount("dashboard-metrics"))
                                                    .as("No dashboard metrics polling in background")
                                                    .isEqualTo(metricsRequests);
                                            assertThat(browser.mockRequestCount("dashboard-consumers-preview"))
                                                    .as("No dashboard consumers polling in background")
                                                    .isEqualTo(consumersRequests);
                                        });
                            });
                            assertThat(hiddenFor)
                                    .as("Dashboard remained hidden for longer than one polling interval")
                                    .isGreaterThanOrEqualTo(Duration.ofSeconds(60));
                            assertUpdatedMetrics(page);
                            PollingUtils.pollUntil(
                                    () -> browser.mockRequestCount("dashboard-consumers-preview"),
                                    count -> count >= 2L, POLLING_TIMEOUT, SAMPLE_INTERVAL,
                                    "Consumers polling did not resume");
                            assertThat(browser.documentIdentity())
                                    .as("Returning to the dashboard does not reload the document")
                                    .isEqualTo(document);
                        })));
    }

    private void assertInitialMetrics(ProducerDashboardPage page) {
        assertThat(page.pendingAgreementsCard().pendingAgreements().read())
                .as("Initial pending agreements count")
                .isEqualTo("7");
    }

    private void assertUpdatedMetrics(ProducerDashboardPage page) {
        PollingUtils.pollUntil(() -> page.pendingAgreementsCard().pendingAgreements().read(),
                "9"::equals, POLLING_TIMEOUT, SAMPLE_INTERVAL,
                "Dashboard metrics did not update after polling");
        assertThat(page.pendingAgreementsCard().pendingAgreements().read())
                .as("Updated pending agreements count")
                .isEqualTo("9");
    }
}
