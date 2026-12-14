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

@DisplayName("Dashboard erogatore - Lista dei consumi per e-service")
@Description("""
        L’erogatore deve consultare e interrogare la lista dei consumi per e-service nel contesto corretto.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardSaturationContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardListsMock.SaturationRenderMock.class)
    @DisplayName("Rendering iniziale della lista dei consumi per e-service")
    @Description("""
            La lista dei consumi per e-service mostra i dati di riepilogo, le informazioni delle righe
             e le azioni previste. La richiesta iniziale usa la dimensione di dieci risultati e l'ordinamento predefinito.
            """)
    Stream<DynamicTest> renderDefaultList() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerSaturationRatePage.class)
                .tests(DashboardChecks.scenarios(ProducerSaturationRatePage.class, Stream.of(new WebScenario<>(
                        "Rendering iniziale della lista dei consumi per e-service",
                        page -> {},
                        page -> {
                            var actual = DashboardChecks.observeRows("Table rendering", () -> awaitRows(page.eservicesTable(), 10, "Servizio 20"));
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerDashboardSaturationContractTest:66 softly.assertThat(awaitLabel(page.totalVersionsValue(), \"25\")).isEqualTo(\"25\");", () -> {
                                    softly.assertThat(awaitLabel(page.totalVersionsValue(), "25")).isEqualTo("25");
                                });
                                DashboardChecks.check("WebProducerDashboardSaturationContractTest:67 softly.assertThat(page.overThresholdValue().read()).isEqualTo(\"1\");", () -> {
                                    softly.assertThat(page.overThresholdValue().read()).isEqualTo("1");
                                });
                                DashboardChecks.check("WebProducerDashboardSaturationContractTest:68 softly.assertThat(page.nearThresholdValue().read()).isEqualTo(\"1\");", () -> {
                                    softly.assertThat(page.nearThresholdValue().read()).isEqualTo("1");
                                });
                                DashboardChecks.check("WebProducerDashboardSaturationContractTest:69 softly.assertThat(actual.get(0)).containsExactly(\"Servizio 20 VERSIONE 1\", \"2\", \"5%\", \"25/500\",", () -> {
                                    softly.assertThat(actual.get(0)).containsExactly("Servizio 20 VERSIONE 1", "2", "5%", "25/500", "0");
                                });
                                DashboardChecks.check("WebProducerDashboardSaturationContractTest:70 softly.assertThat(actual.get(1)).containsExactly(\"Servizio 19 VERSIONE 1\", \"2\", \"6%\", \"30/500\",", () -> {
                                    softly.assertThat(actual.get(1)).containsExactly("Servizio 19 VERSIONE 1", "2", "6%", "30/500", "0");
                                });
                                DashboardChecks.check("WebProducerDashboardSaturationContractTest:71 softly.assertThat(page.saturationIndicators()).hasSize(10).allMatch(indicator -> indicator.char", () -> {
                                    softly.assertThat(page.saturationIndicators()).hasSize(10).allMatch(indicator -> indicator.chart().exists());
                                });
                                DashboardChecks.check("WebProducerDashboardSaturationContractTest:72 softly.assertThat(page.eserviceDetailButtons()).hasSize(10);", () -> {
                                    softly.assertThat(page.eserviceDetailButtons()).hasSize(10);
                                });
                            });
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.SaturationSearchMock.class)
    @DisplayName("Ricerca e ripristino della lista dei consumi per e-service")
    @Description("""
            La ricerca per nome invia il testo al BFF e rappresenta soltanto i risultati restituiti.
            Una ricerca senza corrispondenze presenta lo stato vuoto mantenendo il riepilogo; la cancellazione
            ripristina la prima pagina senza il parametro di ricerca.
            """)
    Stream<DynamicTest> searchAndReset() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerSaturationRatePage.class)
                .tests(DashboardChecks.scenarios(ProducerSaturationRatePage.class, Stream.of(new WebScenario<>(
                        "Ricerca e ripristino della lista dei consumi per e-service",
                        (page, browser) -> {
                            awaitRows(page.eservicesTable(), 10, "Servizio 20");
                            page.searchInput().fill("Anagrafe");
                            page.searchButton().click();
                            assertThat(awaitRows(page.eservicesTable(), 1, "Anagrafe")).hasSize(1);
                            page.searchInput().fill(NO_MATCH);
                            page.searchButton().click();
                            PollingUtils.pollUntil(() -> page.emptyState().exists(), Boolean.TRUE::equals,
                                    "Lo stato vuoto della ricerca non è stato visualizzato");
                            DashboardChecks.check("WebProducerDashboardSaturationContractTest:100 assertThat(rows(page.eservicesTable())).isEmpty();", () -> {
                                assertThat(rows(page.eservicesTable())).isEmpty();
                            });
                            DashboardChecks.check("WebProducerDashboardSaturationContractTest:101 assertThat(page.totalVersionsValue().read()).isEqualTo(\"25\");", () -> {
                                assertThat(page.totalVersionsValue().read()).isEqualTo("25");
                            });
                            DashboardChecks.check("WebProducerDashboardSaturationContractTest:102 assertThat(page.overThresholdValue().read()).isEqualTo(\"1\");", () -> {
                                assertThat(page.overThresholdValue().read()).isEqualTo("1");
                            });
                            DashboardChecks.check("WebProducerDashboardSaturationContractTest:103 assertThat(page.nearThresholdValue().read()).isEqualTo(\"1\");", () -> {
                                assertThat(page.nearThresholdValue().read()).isEqualTo("1");
                            });
                            long requestsBeforeReset = browser.mockRequestCount("list-saturation-3-0-10-PERCENTAGE_ASC");
                            page.resetFiltersButton().click();
                            PollingUtils.pollUntil(() -> browser.mockRequestCount("list-saturation-3-0-10-PERCENTAGE_ASC"),
                                    count -> count > requestsBeforeReset, "La richiesta senza ricerca non è stata inviata dopo il reset");
                        },
                        (page, browser) -> {
                            assertThat(awaitRows(page.eservicesTable(), 10, "Servizio 20")).hasSize(10);
                            DashboardChecks.check("WebProducerDashboardSaturationContractTest:111 assertThat(page.searchInput().read()).isBlank();", () -> {
                                assertThat(page.searchInput().read()).isBlank();
                            });
                            assertThat(java.util.Objects.toString(java.net.URI.create(browser.getLocation().getUrl()).getQuery(), ""))
                                    .doesNotContain("q=");
                            DashboardChecks.check("WebProducerDashboardSaturationContractTest:114 assertThat(page.emptyState().exists()).isFalse();", () -> {
                                assertThat(page.emptyState().exists()).isFalse();
                            });
                            DashboardChecks.check("WebProducerDashboardSaturationContractTest:115 assertThat(page.totalVersionsValue().read()).isEqualTo(\"25\");", () -> {
                                assertThat(page.totalVersionsValue().read()).isEqualTo("25");
                            });
                            DashboardChecks.check("WebProducerDashboardSaturationContractTest:116 assertThat(page.overThresholdValue().read()).isEqualTo(\"1\");", () -> {
                                assertThat(page.overThresholdValue().read()).isEqualTo("1");
                            });
                            DashboardChecks.check("WebProducerDashboardSaturationContractTest:117 assertThat(page.nearThresholdValue().read()).isEqualTo(\"1\");", () -> {
                                assertThat(page.nearThresholdValue().read()).isEqualTo("1");
                            });
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.SaturationSortMock.class)
    @DisplayName("Ordinamento inverso della lista dei consumi per e-service")
    @Description("""
            Selezionando l'ordinamento opposto, il frontend invia il valore di sortBy corrispondente
             e visualizza le righe nell'ordine restituito dal BFF, senza riutilizzare le righe precedenti.
            """)
    Stream<DynamicTest> reverseSort() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerSaturationRatePage.class)
                .tests(DashboardChecks.scenarios(ProducerSaturationRatePage.class, Stream.of(new WebScenario<>(
                        "Ordinamento inverso della lista dei consumi per e-service",
                        page -> {
                            awaitRows(page.eservicesTable(), 10, "Servizio 20");
                            page.sortingMenu().click();
                            page.sortingMenu().find("Percentuale (decrescente)").orElseThrow().click();
                        },
                        page -> {
                            var actual = awaitRows(page.eservicesTable(), 10, "Anagrafe");
                            assertThat(actual.stream().map(row -> row.get(0).replaceFirst("(?i)\\s+versione\\s+\\d+$", "")).toList())
                                    .containsExactly("Anagrafe", "Tributi", "Catasto", "Protocollo", "Pagamenti", "Servizio 01", "Servizio 02", "Servizio 03", "Servizio 04", "Servizio 05");
                            DashboardChecks.check("WebProducerDashboardSaturationContractTest:143 assertThat(actual.get(0)).containsExactly(\"Anagrafe VERSIONE 3\", \"12\", \"120%\", \"600/500\", \"80\")", () -> {
                                assertThat(actual.get(0)).containsExactly("Anagrafe VERSIONE 3", "12", "120%", "600/500", "80");
                            });
                            DashboardChecks.check("WebProducerDashboardSaturationContractTest:144 assertThat(actual.get(1)).containsExactly(\"Tributi VERSIONE 2\", \"8\", \"95%\", \"475/500\", \"35\");", () -> {
                                assertThat(actual.get(1)).containsExactly("Tributi VERSIONE 2", "8", "95%", "475/500", "35");
                            });
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.SaturationPagingMock.class)
    @DisplayName("Paginazione della lista dei consumi per e-service")
    @Description("""
            Dalla prima pagina di dieci risultati, passando alla successiva il frontend invia offset dieci.
            Cambiando la dimensione a ventiquattro, invia offset zero e il nuovo limite e rappresenta
            le prime ventiquattro righe, senza mantenere l'offset precedente.
            """)
    Stream<DynamicTest> changePageAndSize() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerSaturationRatePage.class)
                .tests(DashboardChecks.scenarios(ProducerSaturationRatePage.class, Stream.of(new WebScenario<>(
                        "Paginazione della lista dei consumi per e-service",
                        page -> {
                            awaitRows(page.eservicesTable(), 10, "Servizio 20");
                            page.pagination().goNext();
                            assertThat(awaitRows(page.eservicesTable(), 10, "Servizio 10").stream().map(row -> row.get(0).replaceFirst("(?i)\\s+versione\\s+\\d+$", "")).toList())
                                    .containsExactly("Servizio 10", "Servizio 09", "Servizio 08", "Servizio 07", "Servizio 06", "Servizio 05", "Servizio 04", "Servizio 03", "Servizio 02", "Servizio 01");
                            page.pageSize().setSize(24);
                        },
                        page -> {
                            assertThat(awaitRows(page.eservicesTable(), 24, "Servizio 20").stream().map(row -> row.get(0).replaceFirst("(?i)\\s+versione\\s+\\d+$", "")).toList())
                                    .containsExactly("Servizio 20", "Servizio 19", "Servizio 18", "Servizio 17", "Servizio 16", "Servizio 15", "Servizio 14", "Servizio 13", "Servizio 12", "Servizio 11", "Servizio 10", "Servizio 09", "Servizio 08", "Servizio 07", "Servizio 06", "Servizio 05", "Servizio 04", "Servizio 03", "Servizio 02", "Servizio 01", "Pagamenti", "Protocollo", "Catasto", "Tributi");
                            assertThat(page.pagination().hasPrevious()).isFalse();
                        }))));
    }

    private static String normalize(String value) {
        return DashboardChecks.requireText(value).replace('\u00a0', ' ').replace('\u202f', ' ')
                .replaceAll("\\s+", " ").replaceAll("\\s*/\\s*", "/").strip();
    }

    private static List<List<String>> rows(Table table) {
        return table.exists() ? table.readCurrentRows().stream()
                .map(row -> row.stream().map(WebProducerDashboardSaturationContractTest::normalize).filter(cell -> !cell.isBlank()).toList())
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
