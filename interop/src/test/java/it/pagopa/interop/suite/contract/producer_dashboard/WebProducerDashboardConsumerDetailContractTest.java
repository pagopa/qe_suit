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

@DisplayName("Dashboard erogatore - Dettaglio fruitore")
@Description("""
        L’erogatore deve consultare e interrogare la dettaglio fruitore nel contesto corretto.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardConsumerDetailContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumerDetailRenderMock.class)
    @DisplayName("Rendering iniziale della dettaglio fruitore")
    @Description("""
            La dettaglio fruitore mostra i dati di riepilogo, le informazioni delle righe
             e le azioni previste. La richiesta iniziale usa la dimensione di dieci risultati e l'ordinamento predefinito.
            """)
    Stream<DynamicTest> renderDefaultList() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerDetailPage.class, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerDashboardConsumerDetailPage.class, Stream.of(new WebScenario<>(
                        "Rendering iniziale della dettaglio fruitore",
                        page -> {},
                        page -> {
                            var actual = DashboardChecks.observeRows("Table rendering", () -> awaitRows(page.eservicesTable(), 10, "Anagrafe"));
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:66 softly.assertThat(awaitLabel(page.totalEServicesValue(), \"25\")).isEqualTo(\"25\");", () -> {
                                    softly.assertThat(awaitLabel(page.totalEServicesValue(), "25")).isEqualTo("25");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:67 softly.assertThat(page.pageTitle().read()).isEqualTo(\"Comune di Milano\");", () -> {
                                    softly.assertThat(page.pageTitle().read()).isEqualTo("Comune di Milano");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:68 softly.assertThat(actual.get(0).get(0)).contains(\"Anagrafe\", \"3\");", () -> {
                                    softly.assertThat(actual.get(0).get(0)).contains("Anagrafe", "3");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:69 softly.assertThat(actual.get(0).get(2)).containsIgnoringCase(\"attiv\");", () -> {
                                    softly.assertThat(actual.get(0).get(2)).containsIgnoringCase("attiv");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:70 softly.assertThat(actual.get(0).get(1)).isEqualTo(\"2\");", () -> {
                                    softly.assertThat(actual.get(0).get(1)).isEqualTo("2");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:71 softly.assertThat(actual.get(0).get(3)).isEqualTo(\"240\");", () -> {
                                    softly.assertThat(actual.get(0).get(3)).isEqualTo("240");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:72 softly.assertThat(actual.get(1).get(0)).contains(\"Catasto\", \"3\");", () -> {
                                    softly.assertThat(actual.get(1).get(0)).contains("Catasto", "3");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:73 softly.assertThat(actual.get(1).get(2)).containsIgnoringCase(\"sospes\");", () -> {
                                    softly.assertThat(actual.get(1).get(2)).containsIgnoringCase("sospes");
                                });
                                DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:74 softly.assertThat(page.eserviceDetailLinks()).hasSize(10);", () -> {
                                    softly.assertThat(page.eserviceDetailLinks()).hasSize(10);
                                });
                            });
                        })), CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumerDetailSearchMock.class)
    @DisplayName("Ricerca e ripristino della dettaglio fruitore")
    @Description("""
            La ricerca per nome invia il testo al BFF e rappresenta soltanto i risultati restituiti.
            Una ricerca senza corrispondenze presenta lo stato vuoto mantenendo il riepilogo; la cancellazione
            ripristina la prima pagina senza il parametro di ricerca.
            """)
    Stream<DynamicTest> searchAndReset() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerDetailPage.class, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerDashboardConsumerDetailPage.class, Stream.of(new WebScenario<>(
                        "Ricerca e ripristino della dettaglio fruitore",
                        (page, browser) -> {
                            awaitRows(page.eservicesTable(), 10, "Anagrafe");
                            page.searchInput().fill("Anagrafe");
                            page.searchButton().click();
                            assertThat(awaitRows(page.eservicesTable(), 1, "Anagrafe")).hasSize(1);
                            page.searchInput().fill(NO_MATCH);
                            page.searchButton().click();
                            PollingUtils.pollUntil(() -> page.emptyState().exists(), Boolean.TRUE::equals,
                                    "Lo stato vuoto della ricerca non è stato visualizzato");
                            DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:102 assertThat(rows(page.eservicesTable())).isEmpty();", () -> {
                                assertThat(rows(page.eservicesTable())).isEmpty();
                            });
                            DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:103 assertThat(page.totalEServicesValue().read()).isEqualTo(\"25\");", () -> {
                                assertThat(page.totalEServicesValue().read()).isEqualTo("25");
                            });
                            long requestsBeforeReset = browser.mockRequestCount("list-consumer_detail-3-0-10-NAME_ASC");
                            page.resetFiltersButton().click();
                            PollingUtils.pollUntil(() -> browser.mockRequestCount("list-consumer_detail-3-0-10-NAME_ASC"),
                                    count -> count > requestsBeforeReset, "La richiesta senza ricerca non è stata inviata dopo il reset");
                        },
                        (page, browser) -> {
                            assertThat(awaitRows(page.eservicesTable(), 10, "Anagrafe")).hasSize(10);
                            DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:111 assertThat(page.searchInput().read()).isBlank();", () -> {
                                assertThat(page.searchInput().read()).isBlank();
                            });
                            assertThat(java.util.Objects.toString(java.net.URI.create(browser.getLocation().getUrl()).getQuery(), ""))
                                    .doesNotContain("q=");
                            DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:114 assertThat(page.emptyState().exists()).isFalse();", () -> {
                                assertThat(page.emptyState().exists()).isFalse();
                            });
                            DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:115 assertThat(page.totalEServicesValue().read()).isEqualTo(\"25\");", () -> {
                                assertThat(page.totalEServicesValue().read()).isEqualTo("25");
                            });
                        })), CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumerDetailSortMock.class)
    @DisplayName("Ordinamento inverso della dettaglio fruitore")
    @Description("""
            Selezionando l'ordinamento opposto, il frontend invia il valore di sortBy corrispondente
             e visualizza le righe nell'ordine restituito dal BFF, senza riutilizzare le righe precedenti.
            """)
    Stream<DynamicTest> reverseSort() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerDetailPage.class, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerDashboardConsumerDetailPage.class, Stream.of(new WebScenario<>(
                        "Ordinamento inverso della dettaglio fruitore",
                        page -> {
                            awaitRows(page.eservicesTable(), 10, "Anagrafe");
                            page.sortingMenu().click();
                            page.sortingMenu().find("Nome e-service (Z-A)").orElseThrow().click();
                        },
                        page -> {
                            var actual = awaitRows(page.eservicesTable(), 10, "Tributi");
                            assertThat(actual.stream().map(row -> row.get(0).replaceFirst("(?i)\\s+versione\\s+\\d+$", "")).toList())
                                    .containsExactly("Tributi", "Servizio 20", "Servizio 19", "Servizio 18", "Servizio 17", "Servizio 16", "Servizio 15", "Servizio 14", "Servizio 13", "Servizio 12");
                        })), CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumerDetailPagingMock.class)
    @DisplayName("Paginazione della dettaglio fruitore")
    @Description("""
            Dalla prima pagina di dieci risultati, passando alla successiva il frontend invia offset dieci.
            Cambiando la dimensione a ventiquattro, invia offset zero e il nuovo limite e rappresenta
            le prime ventiquattro righe, senza mantenere l'offset precedente.
            """)
    Stream<DynamicTest> changePageAndSize() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerDetailPage.class, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerDashboardConsumerDetailPage.class, Stream.of(new WebScenario<>(
                        "Paginazione della dettaglio fruitore",
                        page -> {
                            awaitRows(page.eservicesTable(), 10, "Anagrafe");
                            page.pagination().goNext();
                            assertThat(awaitRows(page.eservicesTable(), 10, "Servizio 07").stream().map(row -> row.get(0).replaceFirst("(?i)\\s+versione\\s+\\d+$", "")).toList())
                                    .containsExactly("Servizio 07", "Servizio 08", "Servizio 09", "Servizio 10", "Servizio 11", "Servizio 12", "Servizio 13", "Servizio 14", "Servizio 15", "Servizio 16");
                            page.pageSize().setSize(24);
                        },
                        page -> {
                            assertThat(awaitRows(page.eservicesTable(), 24, "Anagrafe").stream().map(row -> row.get(0).replaceFirst("(?i)\\s+versione\\s+\\d+$", "")).toList())
                                    .containsExactly("Anagrafe", "Catasto", "Pagamenti", "Protocollo", "Servizio 01", "Servizio 02", "Servizio 03", "Servizio 04", "Servizio 05", "Servizio 06", "Servizio 07", "Servizio 08", "Servizio 09", "Servizio 10", "Servizio 11", "Servizio 12", "Servizio 13", "Servizio 14", "Servizio 15", "Servizio 16", "Servizio 17", "Servizio 18", "Servizio 19", "Servizio 20");
                            assertThat(page.pagination().hasPrevious()).isFalse();
                        })), CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumerDetailNoRelationshipMock.class)
    @DisplayName("Fruitore senza relazione con l’erogatore")
    @Description("""
            Accedendo al dettaglio di un ente che non fruisce di alcun e-service dell'erogatore,
            la pagina presenta il messaggio di assenza di relazione e non mostra righe di altri enti.
            """)
    Stream<DynamicTest> renderMissingRelationship() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerDetailPage.class, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerDashboardConsumerDetailPage.class, Stream.of(new WebScenario<>(
                        "Fruitore senza relazione con l’erogatore",
                        page -> {},
                        page -> {
                            PollingUtils.pollUntil(() -> page.noRelationshipAlert().exists(), Boolean.TRUE::equals,
                                    "Il messaggio di assenza di relazione non è stato visualizzato");
                            DashboardChecks.check("WebProducerDashboardConsumerDetailContractTest:189 assertThat(rows(page.eservicesTable())).isEmpty();", () -> {
                                assertThat(rows(page.eservicesTable())).isEmpty();
                            });
                            assertThat(page.eserviceDetailLinks()).isEmpty();
                        })), CONSUMER_ID));
    }

    private static String normalize(String value) {
        return DashboardChecks.requireText(value).replace('\u00a0', ' ').replace('\u202f', ' ')
                .replaceAll("\\s+", " ").replaceAll("\\s*/\\s*", "/").strip();
    }

    private static List<List<String>> rows(Table table) {
        return table.exists() ? table.readCurrentRows().stream()
                .map(row -> row.stream().map(WebProducerDashboardConsumerDetailContractTest::normalize).filter(cell -> !cell.isBlank()).toList())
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
