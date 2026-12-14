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
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.DashboardRetryButton;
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

@DisplayName("Panoramica erogatore - Recupero degli errori")
@Description("""
        La panoramica deve recuperare la visualizzazione quando un errore temporaneo del BFF si risolve.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardRecoveryContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardPollingMock.RecoveryMock.class)
    @DisplayName("Recupero delle metriche dopo un errore temporaneo")
    @Description("""
            Una risposta temporanea di indisponibilità del BFF non impedisce il successivo caricamento
            delle metriche della panoramica. La risposta valida seguente è visualizzata senza ricaricare il documento.
            """)
    Stream<DynamicTest> recoverAfterTemporaryError() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Recupero delle metriche dopo un errore temporaneo",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica");
                        },
                        (page, browser) -> {
                            var identity = browser.documentIdentity();
                            PollingUtils.pollUntil(() -> page.pendingAgreementsCard().pendingAgreements().exists()
                                            ? page.pendingAgreementsCard().pendingAgreements().read() : "", "7"::equals,
                                    java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1), "Le metriche non si sono ripristinate");
                            assertThat(browser.mockRequestCount("dashboard-metrics")).isGreaterThanOrEqualTo(2L);
                            assertThat(browser.documentIdentity()).isEqualTo(identity);
                        })));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumersRecoveryMock.class)
    @DisplayName("Ripristino elenco Consumers")
    @Description("""
            Una temporanea indisponibilità del servizio non impedisce il successivo caricamento dei risultati della stessa ricerca, senza cambiare il contesto della pagina.
            """)
    Stream<DynamicTest> recoverConsumers() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerListPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Ripristino elenco Consumers",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica/fruitori");
                            PollingUtils.pollUntil(() -> page.consumersTable().exists() && page.consumersTable().getTotalRows() == 10,
                                    Boolean.TRUE::equals, "La prima pagina non è disponibile");
                            page.searchInput().fill("Comune di Milano");
                            page.searchButton().click();
                            var retry = browser.bind(DashboardRetryButton.class);
                            PollingUtils.pollUntil(() -> retry.exists() || browser.mockRequestCount(
                                            "list-consumers-3-0-10-NAME_ASC-q-716943d3-d480-32cc-b18c-5e8c37163b59") >= 2L,
                                    Boolean.TRUE::equals, java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "Non è disponibile il recupero della ricerca");
                            if (retry.exists()) retry.click();
                        },
                        (page, browser) -> assertSoftly(softly -> {
                            var actual = PollingUtils.pollUntil(() -> page.consumersTable().exists()
                                            ? page.consumersTable().readCurrentRows() : List.<List<String>>of(),
                                    values -> values.size() == 1 && values.get(0).get(0).contains("Comune di Milano"),
                                    java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "La ricerca non si è ripristinata");
                            softly.assertThat(actual).hasSize(1);
                            assertThat(browser.mockRequestCount("list-consumers-3-0-10-NAME_ASC-q-716943d3-d480-32cc-b18c-5e8c37163b59"))
                                    .isGreaterThanOrEqualTo(2L);
                            assertThat(java.net.URI.create(browser.getLocation().getUrl()).getQuery()).contains("q=");
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumerDetailRecoveryMock.class)
    @DisplayName("Ripristino elenco ConsumerDetail")
    @Description("""
            Una temporanea indisponibilità del servizio non impedisce il successivo caricamento dei risultati della stessa ricerca, senza cambiare il contesto della pagina.
            """)
    Stream<DynamicTest> recoverConsumerDetail() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerDetailPage.class, CONSUMER_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Ripristino elenco ConsumerDetail",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica/fruitori/" + CONSUMER_ID);
                            PollingUtils.pollUntil(() -> page.eservicesTable().exists() && page.eservicesTable().getTotalRows() == 10,
                                    Boolean.TRUE::equals, "La prima pagina non è disponibile");
                            page.searchInput().fill("Anagrafe");
                            page.searchButton().click();
                            var retry = browser.bind(DashboardRetryButton.class);
                            PollingUtils.pollUntil(() -> retry.exists() || browser.mockRequestCount(
                                            "list-consumer_detail-3-0-10-NAME_ASC-q-d3486fd8-4801-3f6e-bcb5-dd4153e38097") >= 2L,
                                    Boolean.TRUE::equals, java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "Non è disponibile il recupero della ricerca");
                            if (retry.exists()) retry.click();
                        },
                        (page, browser) -> assertSoftly(softly -> {
                            var actual = PollingUtils.pollUntil(() -> page.eservicesTable().exists()
                                            ? page.eservicesTable().readCurrentRows() : List.<List<String>>of(),
                                    values -> values.size() == 1 && values.get(0).get(0).contains("Anagrafe"),
                                    java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "La ricerca non si è ripristinata");
                            softly.assertThat(actual).hasSize(1);
                            assertThat(browser.mockRequestCount("list-consumer_detail-3-0-10-NAME_ASC-q-d3486fd8-4801-3f6e-bcb5-dd4153e38097"))
                                    .isGreaterThanOrEqualTo(2L);
                            assertThat(java.net.URI.create(browser.getLocation().getUrl()).getQuery()).contains("q=");
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.SaturationRecoveryMock.class)
    @DisplayName("Ripristino elenco Saturation")
    @Description("""
            Una temporanea indisponibilità del servizio non impedisce il successivo caricamento dei risultati della stessa ricerca, senza cambiare il contesto della pagina.
            """)
    Stream<DynamicTest> recoverSaturation() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerSaturationRatePage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Ripristino elenco Saturation",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica/tasso-di-saturazione");
                            PollingUtils.pollUntil(() -> page.eservicesTable().exists() && page.eservicesTable().getTotalRows() == 10,
                                    Boolean.TRUE::equals, "La prima pagina non è disponibile");
                            page.searchInput().fill("Anagrafe");
                            page.searchButton().click();
                            var retry = browser.bind(DashboardRetryButton.class);
                            PollingUtils.pollUntil(() -> retry.exists() || browser.mockRequestCount(
                                            "list-saturation-3-0-10-PERCENTAGE_ASC-q-d3486fd8-4801-3f6e-bcb5-dd4153e38097") >= 2L,
                                    Boolean.TRUE::equals, java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "Non è disponibile il recupero della ricerca");
                            if (retry.exists()) retry.click();
                        },
                        (page, browser) -> assertSoftly(softly -> {
                            var actual = PollingUtils.pollUntil(() -> page.eservicesTable().exists()
                                            ? page.eservicesTable().readCurrentRows() : List.<List<String>>of(),
                                    values -> values.size() == 1 && values.get(0).get(0).contains("Anagrafe"),
                                    java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "La ricerca non si è ripristinata");
                            softly.assertThat(actual).hasSize(1);
                            assertThat(browser.mockRequestCount("list-saturation-3-0-10-PERCENTAGE_ASC-q-d3486fd8-4801-3f6e-bcb5-dd4153e38097"))
                                    .isGreaterThanOrEqualTo(2L);
                            assertThat(java.net.URI.create(browser.getLocation().getUrl()).getQuery()).contains("q=");
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.MonitoringSaturationRecoveryMock.class)
    @DisplayName("Ripristino elenco MonitoringSaturation")
    @Description("""
            Una temporanea indisponibilità del servizio non impedisce il successivo caricamento dei risultati della stessa ricerca, senza cambiare il contesto della pagina.
            """)
    Stream<DynamicTest> recoverMonitoringSaturation() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringSaturationPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Ripristino elenco MonitoringSaturation",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID + "/monitoraggio/consumi-previsti");
                            PollingUtils.pollUntil(() -> page.consumersTable().exists() && page.consumersTable().getTotalRows() == 10,
                                    Boolean.TRUE::equals, "La prima pagina non è disponibile");
                            page.searchInput().fill("Comune di Milano");
                            page.searchButton().click();
                            var retry = browser.bind(DashboardRetryButton.class);
                            PollingUtils.pollUntil(() -> retry.exists() || browser.mockRequestCount(
                                            "list-monitoring_saturation-3-0-10-PERCENTAGE_ASC-q-716943d3-d480-32cc-b18c-5e8c37163b59") >= 2L,
                                    Boolean.TRUE::equals, java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "Non è disponibile il recupero della ricerca");
                            if (retry.exists()) retry.click();
                        },
                        (page, browser) -> assertSoftly(softly -> {
                            var actual = PollingUtils.pollUntil(() -> page.consumersTable().exists()
                                            ? page.consumersTable().readCurrentRows() : List.<List<String>>of(),
                                    values -> values.size() == 1 && values.get(0).get(0).contains("Comune di Milano"),
                                    java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "La ricerca non si è ripristinata");
                            softly.assertThat(actual).hasSize(1);
                            assertThat(browser.mockRequestCount("list-monitoring_saturation-3-0-10-PERCENTAGE_ASC-q-716943d3-d480-32cc-b18c-5e8c37163b59"))
                                    .isGreaterThanOrEqualTo(2L);
                            assertThat(java.net.URI.create(browser.getLocation().getUrl()).getQuery()).contains("q=");
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ArchivingRecoveryMock.class)
    @DisplayName("Ripristino elenco Archiving")
    @Description("""
            Una temporanea indisponibilità del servizio non impedisce il successivo caricamento dei risultati della stessa ricerca, senza cambiare il contesto della pagina.
            """)
    Stream<DynamicTest> recoverArchiving() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Ripristino elenco Archiving",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/e-service/" + ESERVICE_ID + "/" + PREVIOUS_DESCRIPTOR_ID + "/monitoraggio/versioni-in-archiviazione");
                            PollingUtils.pollUntil(() -> page.consumersTable().exists() && page.consumersTable().getTotalRows() == 10,
                                    Boolean.TRUE::equals, "La prima pagina non è disponibile");
                            page.searchInput().fill("Comune di Milano");
                            page.searchButton().click();
                            var retry = browser.bind(DashboardRetryButton.class);
                            PollingUtils.pollUntil(() -> retry.exists() || browser.mockRequestCount(
                                            "list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59") >= 2L,
                                    Boolean.TRUE::equals, java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "Non è disponibile il recupero della ricerca");
                            if (retry.exists()) retry.click();
                        },
                        (page, browser) -> assertSoftly(softly -> {
                            var actual = PollingUtils.pollUntil(() -> page.consumersTable().exists()
                                            ? page.consumersTable().readCurrentRows() : List.<List<String>>of(),
                                    values -> values.size() == 1 && values.get(0).get(0).contains("Comune di Milano"),
                                    java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "La ricerca non si è ripristinata");
                            softly.assertThat(actual).hasSize(1);
                            assertThat(browser.mockRequestCount("list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59"))
                                    .isGreaterThanOrEqualTo(2L);
                            assertThat(java.net.URI.create(browser.getLocation().getUrl()).getQuery()).contains("q=");
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesRecoveryMock.class)
    @DisplayName("Ripristino elenco Purposes")
    @Description("""
            Una temporanea indisponibilità del servizio non impedisce il successivo caricamento dei risultati della stessa ricerca, senza cambiare il contesto della pagina.
            """)
    Stream<DynamicTest> recoverPurposes() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Ripristino elenco Purposes",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID + "/monitoraggio/fruitori/" + CONSUMER_ID);
                            PollingUtils.pollUntil(() -> page.purposesTable().exists() && page.purposesTable().getTotalRows() == 10,
                                    Boolean.TRUE::equals, "La prima pagina non è disponibile");
                            page.searchInput().fill("Consultazione anagrafica");
                            page.searchButton().click();
                            var retry = browser.bind(DashboardRetryButton.class);
                            PollingUtils.pollUntil(() -> retry.exists() || browser.mockRequestCount(
                                            "list-purposes-3-0-10-DATE_DESC-q-9c7c2052-d160-3825-a9fb-e3b93e23dff4") >= 2L,
                                    Boolean.TRUE::equals, java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "Non è disponibile il recupero della ricerca");
                            if (retry.exists()) retry.click();
                        },
                        (page, browser) -> assertSoftly(softly -> {
                            var actual = PollingUtils.pollUntil(() -> page.purposesTable().exists()
                                            ? page.purposesTable().readCurrentRows() : List.<List<String>>of(),
                                    values -> values.size() == 1 && values.get(0).get(0).contains("Consultazione anagrafica"),
                                    java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "La ricerca non si è ripristinata");
                            softly.assertThat(actual).hasSize(1);
                            assertThat(browser.mockRequestCount("list-purposes-3-0-10-DATE_DESC-q-9c7c2052-d160-3825-a9fb-e3b93e23dff4"))
                                    .isGreaterThanOrEqualTo(2L);
                            assertThat(java.net.URI.create(browser.getLocation().getUrl()).getQuery()).contains("q=");
                        }))));
    }

}
