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

@DisplayName("Dashboard erogatore - Lista fruitori")
@Description("""
        L’erogatore deve consultare e interrogare la lista fruitori nel contesto corretto.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardConsumersContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumersRenderMock.class)
    @DisplayName("Rendering iniziale della lista fruitori")
    @Description("""
            La lista fruitori mostra i dati di riepilogo, le informazioni delle righe
             e le azioni previste. La richiesta iniziale usa la dimensione di dieci risultati e l'ordinamento predefinito.
            """)
    Stream<DynamicTest> renderDefaultList() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerListPage.class)
                .tests(DashboardChecks.scenarios(ProducerDashboardConsumerListPage.class, Stream.of(new WebScenario<>(
                        "Rendering iniziale della lista fruitori",
                        page -> {},
                        page -> {
                            var actual = DashboardChecks.observeRows("Table rendering", () -> awaitRows(page.consumersTable(), 10, "Comune di Milano"));
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerDashboardConsumersContractTest:66 softly.assertThat(actual).contains(List.of(\"Ente 03\", \"2\", \"0\"));", () -> {
                                    softly.assertThat(actual).contains(List.of("Ente 03", "2", "0"));
                                });
                                DashboardChecks.check("WebProducerDashboardConsumersContractTest:67 softly.assertThat(awaitLabel(page.totalConsumersValue(), \"24\")).isEqualTo(\"24\");", () -> {
                                    softly.assertThat(awaitLabel(page.totalConsumersValue(), "24")).isEqualTo("24");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumersContractTest:68 softly.assertThat(page.pageTitle().read()).isEqualTo(\"Fruitori dei tuoi e-service\");", () -> {
                                    softly.assertThat(page.pageTitle().read()).isEqualTo("Fruitori dei tuoi e-service");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumersContractTest:69 softly.assertThat(actual.get(0)).containsExactly(\"Comune di Milano\", \"25\", \"26\");", () -> {
                                    softly.assertThat(actual.get(0)).containsExactly("Comune di Milano", "25", "26");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumersContractTest:70 softly.assertThat(actual.get(1)).containsExactly(\"Ente 01\", \"2\", \"4\");", () -> {
                                    softly.assertThat(actual.get(1)).containsExactly("Ente 01", "2", "4");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumersContractTest:71 softly.assertThat(page.consumerDetailButtons()).hasSize(10);", () -> {
                                    softly.assertThat(page.consumerDetailButtons()).hasSize(10);
                                });
                            });
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumersSearchMock.class)
    @DisplayName("Ricerca e ripristino della lista fruitori")
    @Description("""
            La ricerca per nome invia il testo al BFF e rappresenta soltanto i risultati restituiti.
            Una ricerca senza corrispondenze presenta lo stato vuoto mantenendo il riepilogo; la cancellazione
            ripristina la prima pagina senza il parametro di ricerca.
            """)
    Stream<DynamicTest> searchAndReset() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerListPage.class)
                .tests(DashboardChecks.scenarios(ProducerDashboardConsumerListPage.class, Stream.of(new WebScenario<>(
                        "Ricerca e ripristino della lista fruitori",
                        (page, browser) -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            page.searchInput().fill("Comune di Milano");
                            page.searchButton().click();
                            assertThat(awaitRows(page.consumersTable(), 1, "Comune di Milano")).hasSize(1);
                            page.searchInput().fill(NO_MATCH);
                            page.searchButton().click();
                            PollingUtils.pollUntil(() -> page.emptyState().exists(), Boolean.TRUE::equals,
                                    "Lo stato vuoto della ricerca non è stato visualizzato");
                            DashboardChecks.check("WebProducerDashboardConsumersContractTest:99 assertThat(rows(page.consumersTable())).isEmpty();", () -> {
                                assertThat(rows(page.consumersTable())).isEmpty();
                            });
                            DashboardChecks.check("WebProducerDashboardConsumersContractTest:100 assertThat(page.totalConsumersValue().read()).isEqualTo(\"24\");", () -> {
                                assertThat(page.totalConsumersValue().read()).isEqualTo("24");
                            });
                            long requestsBeforeReset = browser.mockRequestCount("list-consumers-3-0-10-NAME_ASC");
                            page.resetFiltersButton().click();
                            PollingUtils.pollUntil(() -> browser.mockRequestCount("list-consumers-3-0-10-NAME_ASC"),
                                    count -> count > requestsBeforeReset, "La richiesta senza ricerca non è stata inviata dopo il reset");
                        },
                        (page, browser) -> {
                            assertThat(awaitRows(page.consumersTable(), 10, "Comune di Milano")).hasSize(10);
                            DashboardChecks.check("WebProducerDashboardConsumersContractTest:108 assertThat(page.searchInput().read()).isBlank();", () -> {
                                assertThat(page.searchInput().read()).isBlank();
                            });
                            assertThat(java.util.Objects.toString(java.net.URI.create(browser.getLocation().getUrl()).getQuery(), ""))
                                    .doesNotContain("q=");
                            DashboardChecks.check("WebProducerDashboardConsumersContractTest:111 assertThat(page.emptyState().exists()).isFalse();", () -> {
                                assertThat(page.emptyState().exists()).isFalse();
                            });
                            DashboardChecks.check("WebProducerDashboardConsumersContractTest:112 assertThat(page.totalConsumersValue().read()).isEqualTo(\"24\");", () -> {
                                assertThat(page.totalConsumersValue().read()).isEqualTo("24");
                            });
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumersSortMock.class)
    @DisplayName("Ordinamento inverso della lista fruitori")
    @Description("""
            Selezionando l'ordinamento opposto, il frontend invia il valore di sortBy corrispondente
             e visualizza le righe nell'ordine restituito dal BFF, senza riutilizzare le righe precedenti.
            """)
    Stream<DynamicTest> reverseSort() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerListPage.class)
                .tests(DashboardChecks.scenarios(ProducerDashboardConsumerListPage.class, Stream.of(new WebScenario<>(
                        "Ordinamento inverso della lista fruitori",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            page.sortingMenu().click();
                            page.sortingMenu().find("Nome fruitore (Z-A)").orElseThrow().click();
                        },
                        page -> {
                            var actual = awaitRows(page.consumersTable(), 10, "Ente 23");
                            DashboardChecks.check("WebProducerDashboardConsumersContractTest:136 assertThat(actual.stream().map(row -> row.get(0)).toList())", () -> {
                                assertThat(actual.stream().map(row -> row.get(0)).toList())
                                        .containsExactly("Ente 23", "Ente 22", "Ente 21", "Ente 20", "Ente 19", "Ente 18", "Ente 17", "Ente 16", "Ente 15", "Ente 14");
                            });
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumersPagingMock.class)
    @DisplayName("Paginazione della lista fruitori")
    @Description("""
            Dalla prima pagina di dieci risultati, passando alla successiva il frontend invia offset dieci.
            Cambiando la dimensione a ventiquattro, invia offset zero e il nuovo limite e rappresenta
            le prime ventiquattro righe, senza mantenere l'offset precedente.
            """)
    Stream<DynamicTest> changePageAndSize() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerListPage.class)
                .tests(DashboardChecks.scenarios(ProducerDashboardConsumerListPage.class, Stream.of(new WebScenario<>(
                        "Paginazione della lista fruitori",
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
                        }))));
    }

    private static String normalize(String value) {
        return DashboardChecks.requireText(value).replace('\u00a0', ' ').replace('\u202f', ' ')
                .replaceAll("\\s+", " ").replaceAll("\\s*/\\s*", "/").strip();
    }

    private static List<List<String>> rows(Table table) {
        return table.exists() ? table.readCurrentRows().stream()
                .map(row -> row.stream().map(WebProducerDashboardConsumersContractTest::normalize).filter(cell -> !cell.isBlank()).toList())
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
