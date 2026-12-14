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

@DisplayName("Dashboard erogatore - Lista dei consumi per fruitore")
@Description("""
        L’erogatore deve consultare e interrogare la lista dei consumi per fruitore nel contesto corretto.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerMonitoringSaturationContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardListsMock.MonitoringSaturationRenderMock.class)
    @DisplayName("Rendering iniziale della lista dei consumi per fruitore")
    @Description("""
            La lista dei consumi per fruitore mostra i dati di riepilogo, le informazioni delle righe
             e le azioni previste. La richiesta iniziale usa la dimensione di dieci risultati e l'ordinamento predefinito.
            """)
    Stream<DynamicTest> renderDefaultList() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringSaturationPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringSaturationPage.class, Stream.of(new WebScenario<>(
                        "Rendering iniziale della lista dei consumi per fruitore",
                        page -> {},
                        page -> {
                            var actual = DashboardChecks.observeRows("Table rendering", () -> awaitRows(page.consumersTable(), 10, "Ente 24"));
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerMonitoringSaturationContractTest:66 softly.assertThat(page.versionValue().read()).contains(\"Anagrafe\", \"3\");", () -> {
                                    softly.assertThat(page.versionValue().read()).contains("Anagrafe", "3");
                                });
                                DashboardChecks.check("WebProducerMonitoringSaturationContractTest:67 softly.assertThat(normalize(page.perConsumerThresholdValue().read())).contains(\"100\");", () -> {
                                    softly.assertThat(normalize(page.perConsumerThresholdValue().read())).contains("100");
                                });
                                DashboardChecks.check("WebProducerMonitoringSaturationContractTest:68 softly.assertThat(normalize(page.totalThresholdValue().read())).contains(\"650\");", () -> {
                                    softly.assertThat(normalize(page.totalThresholdValue().read())).contains("650");
                                });
                                DashboardChecks.check("WebProducerMonitoringSaturationContractTest:69 softly.assertThat(normalize(page.customThresholdsValue().read())).contains(\"1/25\");", () -> {
                                    softly.assertThat(normalize(page.customThresholdsValue().read())).contains("1/25");
                                });
                                DashboardChecks.check("WebProducerMonitoringSaturationContractTest:70 softly.assertThat(actual.get(0)).containsExactly(\"Ente 24\", \"1\", \"5%\", \"5/100\", \"0\");", () -> {
                                    softly.assertThat(actual.get(0)).containsExactly("Ente 24", "1", "5%", "5/100", "0");
                                });
                                DashboardChecks.check("WebProducerMonitoringSaturationContractTest:71 softly.assertThat(actual.get(1)).containsExactly(\"Ente 23\", \"1\", \"6%\", \"6/100\", \"0\");", () -> {
                                    softly.assertThat(actual.get(1)).containsExactly("Ente 23", "1", "6%", "6/100", "0");
                                });
                                DashboardChecks.check("WebProducerMonitoringSaturationContractTest:72 softly.assertThat(page.saturationIndicators()).hasSize(10).allMatch(indicator -> indicator.char", () -> {
                                    softly.assertThat(page.saturationIndicators()).hasSize(10).allMatch(indicator -> indicator.chart().exists());
                                });
                                DashboardChecks.check("WebProducerMonitoringSaturationContractTest:73 softly.assertThat(page.consumerDetailButtons()).hasSize(10);", () -> {
                                    softly.assertThat(page.consumerDetailButtons()).hasSize(10);
                                });
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.MonitoringSaturationSearchMock.class)
    @DisplayName("Ricerca e ripristino della lista dei consumi per fruitore")
    @Description("""
            La ricerca per nome invia il testo al BFF e rappresenta soltanto i risultati restituiti.
            Una ricerca senza corrispondenze presenta lo stato vuoto mantenendo il riepilogo; la cancellazione
            ripristina la prima pagina senza il parametro di ricerca.
            """)
    Stream<DynamicTest> searchAndReset() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringSaturationPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringSaturationPage.class, Stream.of(new WebScenario<>(
                        "Ricerca e ripristino della lista dei consumi per fruitore",
                        (page, browser) -> {
                            awaitRows(page.consumersTable(), 10, "Ente 24");
                            page.searchInput().fill("Comune di Milano");
                            page.searchButton().click();
                            assertThat(awaitRows(page.consumersTable(), 1, "Comune di Milano")).hasSize(1);
                            page.searchInput().fill(NO_MATCH);
                            page.searchButton().click();
                            PollingUtils.pollUntil(() -> page.emptyState().exists(), Boolean.TRUE::equals,
                                    "Lo stato vuoto della ricerca non è stato visualizzato");
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:101 assertThat(rows(page.consumersTable())).isEmpty();", () -> {
                                assertThat(rows(page.consumersTable())).isEmpty();
                            });
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:102 assertThat(normalize(page.customThresholdsValue().read())).contains(\"1/25\");", () -> {
                                assertThat(normalize(page.customThresholdsValue().read())).contains("1/25");
                            });
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:103 assertThat(page.totalThresholdValue().read()).contains(\"650\");", () -> {
                                assertThat(page.totalThresholdValue().read()).contains("650");
                            });
                            long requestsBeforeReset = browser.mockRequestCount("list-monitoring_saturation-3-0-10-PERCENTAGE_ASC");
                            page.resetFiltersButton().click();
                            PollingUtils.pollUntil(() -> browser.mockRequestCount("list-monitoring_saturation-3-0-10-PERCENTAGE_ASC"),
                                    count -> count > requestsBeforeReset, "La richiesta senza ricerca non è stata inviata dopo il reset");
                        },
                        (page, browser) -> {
                            assertThat(awaitRows(page.consumersTable(), 10, "Ente 24")).hasSize(10);
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:111 assertThat(page.searchInput().read()).isBlank();", () -> {
                                assertThat(page.searchInput().read()).isBlank();
                            });
                            assertThat(java.util.Objects.toString(java.net.URI.create(browser.getLocation().getUrl()).getQuery(), ""))
                                    .doesNotContain("q=");
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:114 assertThat(page.emptyState().exists()).isFalse();", () -> {
                                assertThat(page.emptyState().exists()).isFalse();
                            });
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:115 assertThat(normalize(page.customThresholdsValue().read())).contains(\"1/25\");", () -> {
                                assertThat(normalize(page.customThresholdsValue().read())).contains("1/25");
                            });
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:116 assertThat(page.totalThresholdValue().read()).contains(\"650\");", () -> {
                                assertThat(page.totalThresholdValue().read()).contains("650");
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.MonitoringSaturationSortMock.class)
    @DisplayName("Ordinamento inverso della lista dei consumi per fruitore")
    @Description("""
            Selezionando l'ordinamento opposto, il frontend invia il valore di sortBy corrispondente
             e visualizza le righe nell'ordine restituito dal BFF, senza riutilizzare le righe precedenti.
            """)
    Stream<DynamicTest> reverseSort() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringSaturationPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringSaturationPage.class, Stream.of(new WebScenario<>(
                        "Ordinamento inverso della lista dei consumi per fruitore",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Ente 24");
                            page.sortingMenu().click();
                            page.sortingMenu().find("Percentuale (decrescente)").orElseThrow().click();
                        },
                        page -> {
                            var actual = awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:140 assertThat(actual.stream().map(row -> row.get(0)).toList())", () -> {
                                assertThat(actual.stream().map(row -> row.get(0)).toList())
                                        .containsExactly("Comune di Milano", "Ente 01", "Ente 02", "Ente 03", "Ente 04", "Ente 05", "Ente 06", "Ente 07", "Ente 08", "Ente 09");
                            });
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:142 assertThat(actual.get(0)).containsExactly(\"Comune di Milano\", \"2\", \"120%\", \"240/200\", \"30\");", () -> {
                                assertThat(actual.get(0)).containsExactly("Comune di Milano", "2", "120%", "240/200", "30");
                            });
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:143 assertThat(actual.get(1)).containsExactly(\"Ente 01\", \"2\", \"95%\", \"95/100\", \"20\");", () -> {
                                assertThat(actual.get(1)).containsExactly("Ente 01", "2", "95%", "95/100", "20");
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.MonitoringSaturationPagingMock.class)
    @DisplayName("Paginazione della lista dei consumi per fruitore")
    @Description("""
            Dalla prima pagina di dieci risultati, passando alla successiva il frontend invia offset dieci.
            Cambiando la dimensione a ventiquattro, invia offset zero e il nuovo limite e rappresenta
            le prime ventiquattro righe, senza mantenere l'offset precedente.
            """)
    Stream<DynamicTest> changePageAndSize() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringSaturationPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringSaturationPage.class, Stream.of(new WebScenario<>(
                        "Paginazione della lista dei consumi per fruitore",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Ente 24");
                            page.pagination().goNext();
                            assertThat(awaitRows(page.consumersTable(), 10, "Ente 14").stream().map(row -> row.get(0)).toList())
                                    .containsExactly("Ente 14", "Ente 13", "Ente 12", "Ente 11", "Ente 10", "Ente 09", "Ente 08", "Ente 07", "Ente 06", "Ente 05");
                            page.pageSize().setSize(24);
                        },
                        page -> {
                            assertThat(awaitRows(page.consumersTable(), 24, "Ente 24").stream().map(row -> row.get(0)).toList())
                                    .containsExactly("Ente 24", "Ente 23", "Ente 22", "Ente 21", "Ente 20", "Ente 19", "Ente 18", "Ente 17", "Ente 16", "Ente 15", "Ente 14", "Ente 13", "Ente 12", "Ente 11", "Ente 10", "Ente 09", "Ente 08", "Ente 07", "Ente 06", "Ente 05", "Ente 04", "Ente 03", "Ente 02", "Ente 01");
                            assertThat(page.pagination().hasPrevious()).isFalse();
                        })), ESERVICE_ID, DESCRIPTOR_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.MonitoringSaturationVersionMock.class)
    @DisplayName("Cambio della versione selezionata")
    @Description("""
            Selezionando una versione diversa, la pagina mantiene il contesto di approfondimento,
            richiede il descriptor scelto e sostituisce le righe e il riepilogo della versione precedente.
            """)
    Stream<DynamicTest> changeVersion() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringSaturationPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringSaturationPage.class, Stream.of(new WebScenario<>(
                        "Cambio della versione selezionata",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Ente 24");
                            page.changeVersionButton().click();
                            var drawer = page.versionSelectorDrawer();
                            drawer.versionSelect().click();
                            drawer.versionOptions().stream().filter(option -> "2".equals(option.getMenuText().strip()))
                                    .findFirst().orElseThrow().click();
                            PollingUtils.pollUntil(() -> String.valueOf(drawer.versionSelect().read()).strip(),
                                    "2"::equals, "Il selettore non mostra la versione 2 dopo il click");
                            drawer.confirmButton().click();
                        },
                        (page, browser) -> {
                            String target = "/erogazione/e-service/" + ESERVICE_ID + "/" + PREVIOUS_DESCRIPTOR_ID
                                    + "/monitoraggio/consumi-previsti";
                            PollingUtils.pollUntil(() -> java.net.URI.create(browser.getLocation().getUrl()).getPath(),
                                    path -> path.endsWith(target), "Il cambio versione non ha navigato al descriptor 2");
                            PollingUtils.pollUntil(() -> browser.mockRequestCount("list-monitoring_saturation-2-0-10-PERCENTAGE_ASC"),
                                    count -> count > 0, "Richiesta di saturazione del descriptor 2 non intercettata");
                            assertThat(awaitRows(page.consumersTable(), 2, "Versione precedente B")).hasSize(2);
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:207 assertThat(page.versionValue().read()).contains(\"2\");", () -> {
                                assertThat(page.versionValue().read()).contains("2");
                            });
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:208 assertThat(rows(page.consumersTable()).stream().map(row -> row.get(0))).doesNotContain(\"Comune ", () -> {
                                assertThat(rows(page.consumersTable()).stream().map(row -> row.get(0))).doesNotContain("Comune di Milano");
                            });
                            DashboardChecks.check("WebProducerMonitoringSaturationContractTest:209 assertThat(page.totalThresholdValue().read()).contains(\"800\");", () -> {
                                assertThat(page.totalThresholdValue().read()).contains("800");
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID));
    }

    private static String normalize(String value) {
        return DashboardChecks.requireText(value).replace('\u00a0', ' ').replace('\u202f', ' ')
                .replaceAll("\\s+", " ").replaceAll("\\s*/\\s*", "/").strip();
    }

    private static List<List<String>> rows(Table table) {
        return table.exists() ? table.readCurrentRows().stream()
                .map(row -> row.stream().map(WebProducerMonitoringSaturationContractTest::normalize).filter(cell -> !cell.isBlank()).toList())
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


    @TestFactory
    @ApiMock(DashboardListsMock.ZeroApprovedCallsMock.class)
    @DisplayName("D9 - Fruitori senza finalità attive")
    @Description("Un fruitore con agreement attivo resta consultabile anche se le chiamate approvate sono zero.")
    Stream<DynamicTest> renderConsumersWithZeroApprovedCalls() {
        return webContractValidator.as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringSaturationPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringSaturationPage.class, Stream.of(new WebScenario<>("D9 con zero chiamate approvate", page -> {}, page -> {
                    var actual = DashboardChecks.observeRows("D9 zero calls", () -> awaitRows(page.consumersTable(), 2, "Fruitore senza finalità"));
                    DashboardChecks.check("WebProducerMonitoringSaturationContractTest:245 assertThat(actual).containsExactlyInAnyOrder(", () -> {
                        assertThat(actual).containsExactlyInAnyOrder(
                                List.of("Fruitore in attesa", "1", "0%", "0/100", "30"),
                                List.of("Fruitore senza finalità", "0", "0%", "0/100", "0"));
                    });
                    DashboardChecks.check("WebProducerMonitoringSaturationContractTest:248 assertThat(page.emptyState().exists()).isFalse();", () -> {
                        assertThat(page.emptyState().exists()).isFalse();
                    });
                    DashboardChecks.check("WebProducerMonitoringSaturationContractTest:249 assertThat(normalize(page.customThresholdsValue().read())).contains(\"0/2\");", () -> {
                        assertThat(normalize(page.customThresholdsValue().read())).contains("0/2");
                    });
                })), ESERVICE_ID, DESCRIPTOR_ID));
    }
}
