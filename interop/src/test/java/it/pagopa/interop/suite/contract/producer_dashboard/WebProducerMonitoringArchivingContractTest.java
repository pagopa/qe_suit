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

@DisplayName("Dashboard erogatore - Fruitori della versione in archiviazione")
@Description("""
        L’erogatore deve consultare e interrogare la fruitori della versione in archiviazione nel contesto corretto.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerMonitoringArchivingContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardListsMock.ArchivingRenderMock.class)
    @DisplayName("Rendering iniziale della fruitori della versione in archiviazione")
    @Description("""
            La fruitori della versione in archiviazione mostra i dati di riepilogo, le informazioni delle righe
             e le azioni previste. La richiesta iniziale usa la dimensione di dieci risultati e l'ordinamento predefinito.
            """)
    Stream<DynamicTest> renderDefaultList() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, Stream.of(new WebScenario<>(
                        "Rendering iniziale della fruitori della versione in archiviazione",
                        page -> {},
                        page -> {
                            var actual = DashboardChecks.observeRows("Table rendering", () -> awaitRows(page.consumersTable(), 10, "Comune di Milano"));
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerMonitoringArchivingContractTest:66 softly.assertThat(page.versionValue().read()).contains(\"2\");", () -> {
                                    softly.assertThat(page.versionValue().read()).contains("2");
                                });
                                DashboardChecks.check("WebProducerMonitoringArchivingContractTest:67 softly.assertThat(page.archivingDateValue().read()).contains(REFERENCE_DATE.plusDays(15).format", () -> {
                                    softly.assertThat(page.archivingDateValue().read()).contains(REFERENCE_DATE.plusDays(15).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                                });
                                DashboardChecks.check("WebProducerMonitoringArchivingContractTest:68 softly.assertThat(page.countdown().read()).contains(\"tra 15 giorni\");", () -> {
                                    softly.assertThat(page.countdown().read()).contains("tra 15 giorni");
                                });
                                DashboardChecks.check("WebProducerMonitoringArchivingContractTest:69 softly.assertThat(actual.get(0).get(0)).isEqualTo(\"Comune di Milano\");", () -> {
                                    softly.assertThat(actual.get(0).get(0)).isEqualTo("Comune di Milano");
                                });
                                DashboardChecks.check("WebProducerMonitoringArchivingContractTest:70 softly.assertThat(actual.get(0).get(1)).containsIgnoringCase(\"attiv\");", () -> {
                                    softly.assertThat(actual.get(0).get(1)).containsIgnoringCase("attiv");
                                });
                                DashboardChecks.check("WebProducerMonitoringArchivingContractTest:71 softly.assertThat(actual.get(0).get(2)).isEqualTo(\"25/11/2026\");", () -> {
                                    softly.assertThat(actual.get(0).get(2)).isEqualTo("25/11/2026");
                                });
                                DashboardChecks.check("WebProducerMonitoringArchivingContractTest:72 softly.assertThat(actual.get(2).get(1)).containsIgnoringCase(\"sospes\");", () -> {
                                    softly.assertThat(actual.get(2).get(1)).containsIgnoringCase("sospes");
                                });
                                DashboardChecks.check("WebProducerMonitoringArchivingContractTest:73 softly.assertThat(page.agreementDetailButtons()).hasSize(10);", () -> {
                                    softly.assertThat(page.agreementDetailButtons()).hasSize(10);
                                });
                            });
                        })), ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ArchivingSearchMock.class)
    @DisplayName("Ricerca e ripristino della fruitori della versione in archiviazione")
    @Description("""
            La ricerca per nome invia il testo al BFF e rappresenta soltanto i risultati restituiti.
            Una ricerca senza corrispondenze presenta lo stato vuoto mantenendo il riepilogo; la cancellazione
            ripristina la prima pagina senza il parametro di ricerca.
            """)
    Stream<DynamicTest> searchAndReset() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, Stream.of(new WebScenario<>(
                        "Ricerca e ripristino della fruitori della versione in archiviazione",
                        (page, browser) -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            page.searchInput().fill("Comune di Milano");
                            page.searchButton().click();
                            assertThat(awaitRows(page.consumersTable(), 1, "Comune di Milano")).hasSize(1);
                            page.searchInput().fill(NO_MATCH);
                            page.searchButton().click();
                            PollingUtils.pollUntil(() -> page.emptyState().exists(), Boolean.TRUE::equals,
                                    "Lo stato vuoto della ricerca non è stato visualizzato");
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:101 assertThat(rows(page.consumersTable())).isEmpty();", () -> {
                                assertThat(rows(page.consumersTable())).isEmpty();
                            });
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:102 assertThat(page.versionValue().read()).contains(\"2\");", () -> {
                                assertThat(page.versionValue().read()).contains("2");
                            });
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:103 assertThat(page.countdown().read()).contains(\"tra 15 giorni\");", () -> {
                                assertThat(page.countdown().read()).contains("tra 15 giorni");
                            });
                            long requestsBeforeReset = browser.mockRequestCount("list-archiving-2-0-10-DATE_DESC");
                            page.resetFiltersButton().click();
                            PollingUtils.pollUntil(() -> browser.mockRequestCount("list-archiving-2-0-10-DATE_DESC"),
                                    count -> count > requestsBeforeReset, "La richiesta senza ricerca non è stata inviata dopo il reset");
                        },
                        (page, browser) -> {
                            assertThat(awaitRows(page.consumersTable(), 10, "Comune di Milano")).hasSize(10);
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:111 assertThat(page.searchInput().read()).isBlank();", () -> {
                                assertThat(page.searchInput().read()).isBlank();
                            });
                            assertThat(java.util.Objects.toString(java.net.URI.create(browser.getLocation().getUrl()).getQuery(), ""))
                                    .doesNotContain("q=");
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:114 assertThat(page.emptyState().exists()).isFalse();", () -> {
                                assertThat(page.emptyState().exists()).isFalse();
                            });
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:115 assertThat(page.versionValue().read()).contains(\"2\");", () -> {
                                assertThat(page.versionValue().read()).contains("2");
                            });
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:116 assertThat(page.countdown().read()).contains(\"tra 15 giorni\");", () -> {
                                assertThat(page.countdown().read()).contains("tra 15 giorni");
                            });
                        })), ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ArchivingSortMock.class)
    @DisplayName("Ordinamento inverso della fruitori della versione in archiviazione")
    @Description("""
            Selezionando l'ordinamento opposto, il frontend invia il valore di sortBy corrispondente
             e visualizza le righe nell'ordine restituito dal BFF, senza riutilizzare le righe precedenti.
            """)
    Stream<DynamicTest> reverseSort() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, Stream.of(new WebScenario<>(
                        "Ordinamento inverso della fruitori della versione in archiviazione",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            page.sortingMenu().click();
                            page.sortingMenu().find("Dal meno recente").orElseThrow().click();
                        },
                        page -> {
                            var actual = awaitRows(page.consumersTable(), 10, "Ente 24");
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:140 assertThat(actual.stream().map(row -> row.get(0)).toList())", () -> {
                                assertThat(actual.stream().map(row -> row.get(0)).toList())
                                        .containsExactly("Ente 24", "Ente 23", "Ente 22", "Ente 21", "Ente 20", "Ente 19", "Ente 18", "Ente 17", "Ente 16", "Ente 15");
                            });
                        })), ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ArchivingPagingMock.class)
    @DisplayName("Paginazione della fruitori della versione in archiviazione")
    @Description("""
            Dalla prima pagina di dieci risultati, passando alla successiva il frontend invia offset dieci.
            Cambiando la dimensione a ventiquattro, invia offset zero e il nuovo limite e rappresenta
            le prime ventiquattro righe, senza mantenere l'offset precedente.
            """)
    Stream<DynamicTest> changePageAndSize() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, Stream.of(new WebScenario<>(
                        "Paginazione della fruitori della versione in archiviazione",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            page.pagination().goNext();
                            assertThat(awaitRows(page.consumersTable(), 10, "Ente 10").stream().map(row -> row.get(0)).toList())
                                    .containsExactly("Ente 10", "Ente 11", "Ente 12", "Ente 13", "Ente 14", "Ente 15", "Ente 16", "Ente 17", "Ente 18", "Ente 19");
                            page.pageSize().setSize(24);
                        },
                        page -> {
                            assertThat(awaitRows(page.consumersTable(), 24, "Comune di Milano").stream().map(row -> row.get(0)).toList())
                                    .containsExactly("Comune di Milano", "Ente 01", "Ente 02", "Ente 03", "Ente 04", "Ente 05", "Ente 06", "Ente 07", "Ente 08", "Ente 09", "Ente 10", "Ente 11", "Ente 12", "Ente 13", "Ente 14", "Ente 15", "Ente 16", "Ente 17", "Ente 18", "Ente 19", "Ente 20", "Ente 21", "Ente 22", "Ente 23");
                            assertThat(page.pagination().hasPrevious()).isFalse();
                        })), ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ArchivingEmptyMock.class)
    @DisplayName("Versione in archiviazione senza fruitori")
    @Description("""
            Una versione in archiviazione senza fruitori mantiene la propria intestazione e data,
            mostrando uno stato vuoto senza azioni verso richieste di fruizione inesistenti.
            """)
    Stream<DynamicTest> renderNoConsumers() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, Stream.of(new WebScenario<>(
                        "Versione in archiviazione senza fruitori",
                        page -> {},
                        page -> {
                            PollingUtils.pollUntil(() -> page.emptyState().exists(), Boolean.TRUE::equals,
                                    "Lo stato vuoto dei fruitori non è stato visualizzato");
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:190 assertThat(page.versionValue().read()).contains(\"2\");", () -> {
                                assertThat(page.versionValue().read()).contains("2");
                            });
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:191 assertThat(page.countdown().read()).contains(\"tra 15 giorni\");", () -> {
                                assertThat(page.countdown().read()).contains("tra 15 giorni");
                            });
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:192 assertThat(rows(page.consumersTable())).isEmpty();", () -> {
                                assertThat(rows(page.consumersTable())).isEmpty();
                            });
                            assertThat(page.agreementDetailButtons()).isEmpty();
                        })), ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ArchivingVersionMock.class)
    @DisplayName("Cambio della versione selezionata")
    @Description("""
            Selezionando una versione diversa, la pagina mantiene il contesto di approfondimento,
            richiede il descriptor scelto e sostituisce le righe e il riepilogo della versione precedente.
            """)
    Stream<DynamicTest> changeVersion() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, Stream.of(new WebScenario<>(
                        "Cambio della versione selezionata",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            page.changeVersionButton().click();
                            var drawer = page.versionSelectorDrawer();
                            drawer.versionSelect().click();
                            drawer.versionOptions().stream().filter(option -> option.getMenuText().matches("(?s).*\\b1\\b.*"))
                                    .findFirst().orElseThrow().click();
                            drawer.confirmButton().click();
                        },
                        page -> {
                            assertThat(awaitRows(page.consumersTable(), 1, "Fruitore versione precedente")).hasSize(1);
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:221 assertThat(page.versionValue().read()).contains(\"1\");", () -> {
                                assertThat(page.versionValue().read()).contains("1");
                            });
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:222 assertThat(rows(page.consumersTable()).stream().map(row -> row.get(0))).doesNotContain(\"Comune ", () -> {
                                assertThat(rows(page.consumersTable()).stream().map(row -> row.get(0))).doesNotContain("Comune di Milano");
                            });
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:223 assertThat(page.countdown().read()).contains(\"tra 30 giorni\");", () -> {
                                assertThat(page.countdown().read()).contains("tra 30 giorni");
                            });
                            DashboardChecks.check("WebProducerMonitoringArchivingContractTest:224 assertThat(rows(page.consumersTable())).anySatisfy(row -> assertThat(row.get(1)).containsIgnori", () -> {
                                assertThat(rows(page.consumersTable())).anySatisfy(row -> assertThat(row.get(1)).containsIgnoringCase("sospes"));
                            });
                        })), ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID));
    }

    private static String normalize(String value) {
        return DashboardChecks.requireText(value).replace('\u00a0', ' ').replace('\u202f', ' ')
                .replaceAll("\\s+", " ").replaceAll("\\s*/\\s*", "/").strip();
    }

    private static List<List<String>> rows(Table table) {
        return table.exists() ? table.readCurrentRows().stream()
                .map(row -> row.stream().map(WebProducerMonitoringArchivingContractTest::normalize).filter(cell -> !cell.isBlank()).toList())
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
