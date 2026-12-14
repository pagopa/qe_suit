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

@DisplayName("Dashboard erogatore - Finalità del fruitore")
@Description("""
        L’erogatore deve consultare e interrogare la finalità del fruitore nel contesto corretto.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerMonitoringPurposesContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesRenderMock.class)
    @DisplayName("Rendering iniziale della finalità del fruitore")
    @Description("""
            La finalità del fruitore mostra i dati di riepilogo, le informazioni delle righe
             e le azioni previste. La richiesta iniziale usa la dimensione di dieci risultati e l'ordinamento predefinito.
            """)
    Stream<DynamicTest> renderDefaultList() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Rendering iniziale della finalità del fruitore",
                        page -> {},
                        page -> {
                            var actual = DashboardChecks.observeRows("Table rendering", () -> awaitRows(page.purposesTable(), 10, "Consultazione anagrafica"));
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:66 softly.assertThat(page.consumerTitle().read()).isEqualTo(\"Comune di Milano\");", () -> {
                                    softly.assertThat(page.consumerTitle().read()).isEqualTo("Comune di Milano");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:67 softly.assertThat(page.eserviceNameAndVersion().read()).contains(\"Anagrafe\", \"3\");", () -> {
                                    softly.assertThat(page.eserviceNameAndVersion().read()).contains("Anagrafe", "3");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:68 softly.assertThat(page.perConsumerThresholdValue().read()).contains(\"200\");", () -> {
                                    softly.assertThat(page.perConsumerThresholdValue().read()).contains("200");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:69 softly.assertThat(page.approvedCallsValue().read()).contains(\"240\");", () -> {
                                    softly.assertThat(page.approvedCallsValue().read()).contains("240");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:70 softly.assertThat(page.saturationBadge().text().read()).isEqualTo(\"120%\");", () -> {
                                    softly.assertThat(page.saturationBadge().text().read()).isEqualTo("120%");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:71 softly.assertThat(page.saturationBadge().isError()).isTrue();", () -> {
                                    softly.assertThat(page.saturationBadge().isError()).isTrue();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:72 softly.assertThat(page.customThresholdBadge().exists()).isTrue();", () -> {
                                    softly.assertThat(page.customThresholdBadge().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:73 softly.assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                                    softly.assertThat(page.waitingApprovalMessage().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:74 softly.assertThat(actual.get(0).get(0)).isEqualTo(\"Consultazione anagrafica\");", () -> {
                                    softly.assertThat(actual.get(0).get(0)).isEqualTo("Consultazione anagrafica");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:75 softly.assertThat(actual.get(0).get(1)).isEqualTo(\"100\");", () -> {
                                    softly.assertThat(actual.get(0).get(1)).isEqualTo("100");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:76 softly.assertThat(actual.get(0).get(2)).containsIgnoringCase(\"attivo\");", () -> {
                                    softly.assertThat(actual.get(0).get(2)).containsIgnoringCase("attivo");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:77 softly.assertThat(actual.get(0).get(3)).isEqualTo(\"25/11/2026\");", () -> {
                                    softly.assertThat(actual.get(0).get(3)).isEqualTo("25/11/2026");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:78 softly.assertThat(page.pendingQuotaChangeBadges()).hasSize(2);", () -> {
                                    softly.assertThat(page.pendingQuotaChangeBadges()).hasSize(2);
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:79 softly.assertThat(page.purposeDetailLinks()).hasSize(10);", () -> {
                                    softly.assertThat(page.purposeDetailLinks()).hasSize(10);
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:80 softly.assertThat(actual.get(2).get(2)).containsIgnoringCase(\"sospeso dal fruitore\");", () -> {
                                    softly.assertThat(actual.get(2).get(2)).containsIgnoringCase("sospeso dal fruitore");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:81 softly.assertThat(actual.get(3).get(2)).containsIgnoringCase(\"sospeso dall'erogatore\");", () -> {
                                    softly.assertThat(actual.get(3).get(2)).containsIgnoringCase("sospeso dall'erogatore");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:82 softly.assertThat(actual.get(4).get(2)).containsIgnoringCase(\"sospeso dall'erogatore\")", () -> {
                                    softly.assertThat(actual.get(4).get(2)).containsIgnoringCase("sospeso dall'erogatore")
                                            .containsIgnoringCase("sospeso dal fruitore");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:84 softly.assertThat(actual.get(5).get(2)).containsIgnoringCase(\"approvazione\");", () -> {
                                    softly.assertThat(actual.get(5).get(2)).containsIgnoringCase("approvazione");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:85 softly.assertThat(actual.get(6).get(2)).containsIgnoringCase(\"rifiutat\");", () -> {
                                    softly.assertThat(actual.get(6).get(2)).containsIgnoringCase("rifiutat");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:86 softly.assertThat(actual.get(2).get(1)).isEqualTo(\"0\");", () -> {
                                    softly.assertThat(actual.get(2).get(1)).isEqualTo("0");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:87 softly.assertThat(actual.get(3).get(1)).isEqualTo(\"0\");", () -> {
                                    softly.assertThat(actual.get(3).get(1)).isEqualTo("0");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:88 softly.assertThat(actual.get(4).get(1)).isEqualTo(\"0\");", () -> {
                                    softly.assertThat(actual.get(4).get(1)).isEqualTo("0");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:89 softly.assertThat(actual.get(5).get(1)).isEqualTo(\"30\");", () -> {
                                    softly.assertThat(actual.get(5).get(1)).isEqualTo("30");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:90 softly.assertThat(actual.get(6).get(1)).isEqualTo(\"0\");", () -> {
                                    softly.assertThat(actual.get(6).get(1)).isEqualTo("0");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:91 softly.assertThat(page.stateFiltersButton().read()).isEqualTo(\"Filtri\");", () -> {
                                    softly.assertThat(page.stateFiltersButton().read()).isEqualTo("Filtri");
                                });
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesSearchMock.class)
    @DisplayName("Ricerca e ripristino della finalità del fruitore")
    @Description("""
            La ricerca per nome invia il testo al BFF e rappresenta soltanto i risultati restituiti.
            Una ricerca senza corrispondenze presenta lo stato vuoto mantenendo il riepilogo; la cancellazione
            ripristina la prima pagina senza il parametro di ricerca.
            """)
    Stream<DynamicTest> searchAndReset() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Ricerca e ripristino della finalità del fruitore",
                        (page, browser) -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            page.searchInput().fill("Consultazione anagrafica");
                            page.searchButton().click();
                            assertThat(awaitRows(page.purposesTable(), 1, "Consultazione anagrafica")).hasSize(1);
                            page.searchInput().fill(NO_MATCH);
                            page.searchButton().click();
                            PollingUtils.pollUntil(() -> page.emptyState().exists(), Boolean.TRUE::equals,
                                    "Lo stato vuoto della ricerca non è stato visualizzato");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:119 assertThat(rows(page.purposesTable())).isEmpty();", () -> {
                                assertThat(rows(page.purposesTable())).isEmpty();
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:120 assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                                assertThat(page.waitingApprovalMessage().exists()).isTrue();
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:121 assertThat(page.approvedCallsValue().read()).contains(\"240\");", () -> {
                                assertThat(page.approvedCallsValue().read()).contains("240");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:122 assertThat(page.saturationBadge().text().read()).isEqualTo(\"120%\");", () -> {
                                assertThat(page.saturationBadge().text().read()).isEqualTo("120%");
                            });
                            long requestsBeforeReset = browser.mockRequestCount("list-purposes-3-0-10-DATE_DESC");
                            page.resetFiltersButton().click();
                            PollingUtils.pollUntil(() -> browser.mockRequestCount("list-purposes-3-0-10-DATE_DESC"),
                                    count -> count > requestsBeforeReset, "La richiesta senza ricerca non è stata inviata dopo il reset");
                        },
                        (page, browser) -> {
                            assertThat(awaitRows(page.purposesTable(), 10, "Consultazione anagrafica")).hasSize(10);
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:130 assertThat(page.searchInput().read()).isBlank();", () -> {
                                assertThat(page.searchInput().read()).isBlank();
                            });
                            assertThat(java.util.Objects.toString(java.net.URI.create(browser.getLocation().getUrl()).getQuery(), ""))
                                    .doesNotContain("q=");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:133 assertThat(page.emptyState().exists()).isFalse();", () -> {
                                assertThat(page.emptyState().exists()).isFalse();
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:134 assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                                assertThat(page.waitingApprovalMessage().exists()).isTrue();
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:135 assertThat(page.approvedCallsValue().read()).contains(\"240\");", () -> {
                                assertThat(page.approvedCallsValue().read()).contains("240");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:136 assertThat(page.saturationBadge().text().read()).isEqualTo(\"120%\");", () -> {
                                assertThat(page.saturationBadge().text().read()).isEqualTo("120%");
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesSortMock.class)
    @DisplayName("Ordinamento inverso della finalità del fruitore")
    @Description("""
            Selezionando l'ordinamento opposto, il frontend invia il valore di sortBy corrispondente
             e visualizza le righe nell'ordine restituito dal BFF, senza riutilizzare le righe precedenti.
            """)
    Stream<DynamicTest> reverseSort() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Ordinamento inverso della finalità del fruitore",
                        page -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            page.sortingMenu().click();
                            page.sortingMenu().find("Dal meno recente").orElseThrow().click();
                        },
                        page -> {
                            var actual = awaitRows(page.purposesTable(), 10, "Finalità 25");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:160 assertThat(actual.stream().map(row -> row.get(0)).toList())", () -> {
                                assertThat(actual.stream().map(row -> row.get(0)).toList())
                                        .containsExactly("Finalità 25", "Finalità 24", "Finalità 23", "Finalità 22", "Finalità 21", "Finalità 20", "Finalità 19", "Finalità 18", "Finalità 17", "Finalità 16");
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesPagingMock.class)
    @DisplayName("Paginazione della finalità del fruitore")
    @Description("""
            Dalla prima pagina di dieci risultati, passando alla successiva il frontend invia offset dieci.
            Cambiando la dimensione a ventiquattro, invia offset zero e il nuovo limite e rappresenta
            le prime ventiquattro righe, senza mantenere l'offset precedente.
            """)
    Stream<DynamicTest> changePageAndSize() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Paginazione della finalità del fruitore",
                        page -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            page.pagination().goNext();
                            assertThat(awaitRows(page.purposesTable(), 10, "Finalità 11").stream().map(row -> row.get(0)).toList())
                                    .containsExactly("Finalità 11", "Finalità 12", "Finalità 13", "Finalità 14", "Finalità 15", "Finalità 16", "Finalità 17", "Finalità 18", "Finalità 19", "Finalità 20");
                            page.pageSize().setSize(24);
                        },
                        page -> {
                            assertThat(awaitRows(page.purposesTable(), 24, "Consultazione anagrafica").stream().map(row -> row.get(0)).toList())
                                    .containsExactly("Consultazione anagrafica", "Lettura anagrafe", "Sospesa dal fruitore", "Sospesa dall'erogatore", "Sospesa da entrambi", "Da approvare", "Rifiutata", "Finalità 08", "Finalità 09", "Finalità 10", "Finalità 11", "Finalità 12", "Finalità 13", "Finalità 14", "Finalità 15", "Finalità 16", "Finalità 17", "Finalità 18", "Finalità 19", "Finalità 20", "Finalità 21", "Finalità 22", "Finalità 23", "Finalità 24");
                            assertThat(page.pagination().hasPrevious()).isFalse();
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesNoRelationshipMock.class)
    @DisplayName("Assenza di finalità per la relazione selezionata")
    @Description("""
            Quando il BFF non restituisce il fruitore perché non esiste la relazione con la versione,
            la pagina espone il messaggio informativo e non rappresenta dati di un fruitore diverso.
            """)
    Stream<DynamicTest> renderMissingRelationship() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Assenza di finalità per la relazione selezionata",
                        page -> {},
                        page -> {
                            PollingUtils.pollUntil(() -> page.noRelationshipAlert().exists(), Boolean.TRUE::equals,
                                    "Il messaggio di assenza di relazione non è stato visualizzato");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:210 assertThat(rows(page.purposesTable())).isEmpty();", () -> {
                                assertThat(rows(page.purposesTable())).isEmpty();
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:211 assertThat(page.waitingApprovalMessage().exists()).isFalse();", () -> {
                                assertThat(page.waitingApprovalMessage().exists()).isFalse();
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesStatesMock.class)
    @DisplayName("Filtro per finalità attive")
    @Description("""
            Applicando il filtro per stato attivo, il frontend invia il parametro states e visualizza
            solo le finalità della response, senza alterare il riepilogo o il warning.
            """)
    Stream<DynamicTest> filterActivePurposes() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Filtro per finalità attive",
                        page -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            page.stateFiltersButton().click();
                            var drawer = page.purposeFiltersDrawer();
                            drawer.statesSelect().click();
                            drawer.stateOptions().stream().filter(item -> item.getMenuText().equalsIgnoreCase("Attivo"))
                                    .findFirst().orElseThrow().click();
                            drawer.statesSelect().click();
                            drawer.applyFiltersButton().click();
                        },
                        page -> {
                            var actual = awaitRows(page.purposesTable(), 2, "Consultazione anagrafica");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:240 assertThat(actual).extracting(row -> row.get(0)).containsExactly(\"Consultazione anagrafica\", \"L", () -> {
                                assertThat(actual).extracting(row -> row.get(0)).containsExactly("Consultazione anagrafica", "Lettura anagrafe");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:241 assertThat(actual).allMatch(row -> row.get(2).equalsIgnoreCase(\"attivo\"));", () -> {
                                assertThat(actual).allMatch(row -> row.get(2).equalsIgnoreCase("attivo"));
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:242 assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                                assertThat(page.waitingApprovalMessage().exists()).isTrue();
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesCombinedFiltersMock.class)
    @DisplayName("Applicazione e rimozione combinata dei filtri delle finalità")
    @Description("""
            Selezionando contemporaneamente gli stati attivo e sospeso e includendo le finalità archiviate,
            il frontend invia entrambi gli stati e il flag di inclusione. Il reset rimuove tutte le selezioni,
            ripristina le finalità iniziali e invia una richiesta senza stati e con inclusione disattivata.
            """)
    Stream<DynamicTest> combinedFiltersAndReset() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Applicazione e rimozione combinata dei filtri delle finalità",
                        (page, browser) -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            page.stateFiltersButton().click();
                            var drawer = page.purposeFiltersDrawer();
                            drawer.statesSelect().click();
                            drawer.stateOptions().stream().filter(item -> item.getMenuText().equalsIgnoreCase("Attivo"))
                                    .findFirst().orElseThrow().click();
                            drawer.stateOptions().stream().filter(item -> item.getMenuText().equalsIgnoreCase("Sospeso"))
                                    .findFirst().orElseThrow().click();
                            drawer.statesSelect().click();
                            drawer.includeArchivedSwitch().setChecked(true);
                            drawer.applyFiltersButton().click();
                            var actual = PollingUtils.pollUntil(() -> rows(page.purposesTable()),
                                    values -> values.size() == 10 && values.get(5).get(0).equals("Finalità 08"),
                                    "Le finalità filtrate non sono state visualizzate");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:275 assertThat(actual).extracting(row -> row.get(0)).containsExactly(", () -> {
                                assertThat(actual).extracting(row -> row.get(0)).containsExactly(
                                        "Consultazione anagrafica", "Lettura anagrafe", "Sospesa dal fruitore",
                                        "Sospesa dall'erogatore", "Sospesa da entrambi", "Finalità 08", "Finalità 09",
                                        "Finalità 10", "Finalità 11", "Finalità 12");
                            });
                            page.stateFiltersButton().click();
                            long requestsBeforeReset = browser.mockRequestCount("list-purposes-3-0-10-DATE_DESC");
                            page.purposeFiltersDrawer().removeFiltersButton().click();
                            PollingUtils.pollUntil(() -> browser.mockRequestCount("list-purposes-3-0-10-DATE_DESC"),
                                    count -> count > requestsBeforeReset, "La richiesta senza filtri non è stata inviata dopo il reset");
                        },
                        (page, browser) -> {
                            var actual = PollingUtils.pollUntil(() -> rows(page.purposesTable()),
                                    values -> values.size() == 10 && values.get(5).get(0).equals("Da approvare"),
                                    "Le finalità iniziali non sono state ripristinate");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:289 assertThat(actual).extracting(row -> row.get(0)).containsExactly(", () -> {
                                assertThat(actual).extracting(row -> row.get(0)).containsExactly(
                                        "Consultazione anagrafica", "Lettura anagrafe", "Sospesa dal fruitore",
                                        "Sospesa dall'erogatore", "Sospesa da entrambi", "Da approvare", "Rifiutata",
                                        "Finalità 08", "Finalità 09", "Finalità 10");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:293 assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                                assertThat(page.waitingApprovalMessage().exists()).isTrue();
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesArchivedMock.class)
    @DisplayName("Inclusione delle finalità archiviate e reset filtri")
    @Description("""
            Abilitando l'inclusione delle finalità archiviate, il frontend invia includeArchived vero
             e rappresenta la finalità archiviata. Rimuovendo i filtri torna all'elenco originario con includeArchived falso.
            """)
    Stream<DynamicTest> includeArchivedAndReset() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Inclusione delle finalità archiviate e reset filtri",
                        page -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            page.stateFiltersButton().click();
                            var drawer = page.purposeFiltersDrawer();
                            drawer.includeArchivedSwitch().setChecked(true);
                            drawer.applyFiltersButton().click();
                            var actual = awaitRows(page.purposesTable(), 10, "Finalità archiviata");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:317 assertThat(actual.get(0).get(2)).containsIgnoringCase(\"archiviat\");", () -> {
                                assertThat(actual.get(0).get(2)).containsIgnoringCase("archiviat");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:318 assertThat(actual.get(0).get(1)).isEqualTo(\"0\");", () -> {
                                assertThat(actual.get(0).get(1)).isEqualTo("0");
                            });
                            page.stateFiltersButton().click();
                            page.purposeFiltersDrawer().removeFiltersButton().click();
                        },
                        page -> {
                            var actual = awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:324 assertThat(actual).noneMatch(row -> row.get(0).equals(\"Finalità archiviata\"));", () -> {
                                assertThat(actual).noneMatch(row -> row.get(0).equals("Finalità archiviata"));
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:325 assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                                assertThat(page.waitingApprovalMessage().exists()).isTrue();
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.WarningBelowMock.class)
    @DisplayName("Warning presente con saturazione del 65%")
    @Description("""
            Con una saturazione del 65%, il warning deve essere presente quando esistono finalità da approvare,
            indipendentemente dal superamento della soglia per fruitore.
            """)
    Stream<DynamicTest> warningBelow() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Warning presente con saturazione del 65%",
                        page -> {},
                        page -> {
                            awaitRows(page.purposesTable(), 2, "Consultazione anagrafica");
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:346 softly.assertThat(page.saturationBadge().text().read()).isEqualTo(\"65%\");", () -> {
                                    softly.assertThat(page.saturationBadge().text().read()).isEqualTo("65%");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:347 softly.assertThat(page.saturationBadge().isSuccess()).isTrue();", () -> {
                                    softly.assertThat(page.saturationBadge().isSuccess()).isTrue();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:348 softly.assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                                    softly.assertThat(page.waitingApprovalMessage().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:349 softly.assertThat(page.customThresholdBadge().exists()).isFalse();", () -> {
                                    softly.assertThat(page.customThresholdBadge().exists()).isFalse();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:350 softly.assertThat(page.perConsumerThresholdValue().read()).contains(\"100\");", () -> {
                                    softly.assertThat(page.perConsumerThresholdValue().read()).contains("100");
                                });
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.WarningAboveMock.class)
    @DisplayName("Warning presente con saturazione del 120%")
    @Description("""
            Con una saturazione del 120%, il warning deve essere presente quando esistono finalità da approvare,
            indipendentemente dal superamento della soglia per fruitore.
            """)
    Stream<DynamicTest> warningAbove() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Warning presente con saturazione del 120%",
                        page -> {},
                        page -> {
                            awaitRows(page.purposesTable(), 2, "Consultazione anagrafica");
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:372 softly.assertThat(page.saturationBadge().text().read()).isEqualTo(\"120%\");", () -> {
                                    softly.assertThat(page.saturationBadge().text().read()).isEqualTo("120%");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:373 softly.assertThat(page.saturationBadge().isError()).isTrue();", () -> {
                                    softly.assertThat(page.saturationBadge().isError()).isTrue();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:374 softly.assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                                    softly.assertThat(page.waitingApprovalMessage().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:375 softly.assertThat(page.customThresholdBadge().exists()).isTrue();", () -> {
                                    softly.assertThat(page.customThresholdBadge().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:376 softly.assertThat(page.perConsumerThresholdValue().read()).contains(\"200\");", () -> {
                                    softly.assertThat(page.perConsumerThresholdValue().read()).contains("200");
                                });
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.NoWarningBelowMock.class)
    @DisplayName("Warning assente con saturazione del 65%")
    @Description("""
            Con una saturazione del 65%, il warning deve essere assente quando non esistono finalità da approvare,
            indipendentemente dal superamento della soglia per fruitore.
            """)
    Stream<DynamicTest> noWarningBelow() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Warning assente con saturazione del 65%",
                        page -> {},
                        page -> {
                            awaitRows(page.purposesTable(), 1, "Consultazione anagrafica");
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:398 softly.assertThat(page.saturationBadge().text().read()).isEqualTo(\"65%\");", () -> {
                                    softly.assertThat(page.saturationBadge().text().read()).isEqualTo("65%");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:399 softly.assertThat(page.saturationBadge().isSuccess()).isTrue();", () -> {
                                    softly.assertThat(page.saturationBadge().isSuccess()).isTrue();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:400 softly.assertThat(page.waitingApprovalMessage().exists()).isFalse();", () -> {
                                    softly.assertThat(page.waitingApprovalMessage().exists()).isFalse();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:401 softly.assertThat(page.customThresholdBadge().exists()).isFalse();", () -> {
                                    softly.assertThat(page.customThresholdBadge().exists()).isFalse();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:402 softly.assertThat(page.perConsumerThresholdValue().read()).contains(\"100\");", () -> {
                                    softly.assertThat(page.perConsumerThresholdValue().read()).contains("100");
                                });
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.NoWarningAboveMock.class)
    @DisplayName("Warning assente con saturazione del 120%")
    @Description("""
            Con una saturazione del 120%, il warning deve essere assente quando non esistono finalità da approvare,
            indipendentemente dal superamento della soglia per fruitore.
            """)
    Stream<DynamicTest> noWarningAbove() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Warning assente con saturazione del 120%",
                        page -> {},
                        page -> {
                            awaitRows(page.purposesTable(), 1, "Consultazione anagrafica");
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:424 softly.assertThat(page.saturationBadge().text().read()).isEqualTo(\"120%\");", () -> {
                                    softly.assertThat(page.saturationBadge().text().read()).isEqualTo("120%");
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:425 softly.assertThat(page.saturationBadge().isError()).isTrue();", () -> {
                                    softly.assertThat(page.saturationBadge().isError()).isTrue();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:426 softly.assertThat(page.waitingApprovalMessage().exists()).isFalse();", () -> {
                                    softly.assertThat(page.waitingApprovalMessage().exists()).isFalse();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:427 softly.assertThat(page.customThresholdBadge().exists()).isTrue();", () -> {
                                    softly.assertThat(page.customThresholdBadge().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerMonitoringPurposesContractTest:428 softly.assertThat(page.perConsumerThresholdValue().read()).contains(\"200\");", () -> {
                                    softly.assertThat(page.perConsumerThresholdValue().read()).contains("200");
                                });
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesSuspendedMock.class)
    @DisplayName("Filtro finalità: Sospeso")
    @Description("""
            Applicando il singolo stato selezionato, vengono richieste e rappresentate soltanto le finalità corrispondenti, mantenendo il riepilogo del fruitore.
            """)
    Stream<DynamicTest> filterSuspendedPurposes() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Filtro finalità: Sospeso",
                        page -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            page.stateFiltersButton().click();
                            var drawer = page.purposeFiltersDrawer();
                            drawer.statesSelect().click();
                            drawer.stateOptions().stream().filter(item -> item.getMenuText().equalsIgnoreCase("Sospeso"))
                                    .findFirst().orElseThrow().click();
                            drawer.statesSelect().click();
                            drawer.applyFiltersButton().click();
                        },
                        page -> {
                            var actual = awaitRows(page.purposesTable(), 10, "Sospesa dal fruitore");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:457 assertThat(actual).allSatisfy(row -> assertThat(row.get(2)).containsIgnoringCase(\"sospeso\"));", () -> {
                                assertThat(actual).allSatisfy(row -> assertThat(row.get(2)).containsIgnoringCase("sospeso"));
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:458 assertThat(actual).allSatisfy(row -> assertThat(row.get(1)).isEqualTo(\"0\"));", () -> {
                                assertThat(actual).allSatisfy(row -> assertThat(row.get(1)).isEqualTo("0"));
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:459 assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                                assertThat(page.waitingApprovalMessage().exists()).isTrue();
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesWaitingMock.class)
    @DisplayName("Filtro finalità: In attesa di approvazione")
    @Description("""
            Applicando il singolo stato selezionato, vengono richieste e rappresentate soltanto le finalità corrispondenti, mantenendo il riepilogo del fruitore.
            """)
    Stream<DynamicTest> filterWaitingPurposes() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Filtro finalità: In attesa di approvazione",
                        page -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            page.stateFiltersButton().click();
                            var drawer = page.purposeFiltersDrawer();
                            drawer.statesSelect().click();
                            drawer.stateOptions().stream().filter(item -> item.getMenuText().equalsIgnoreCase("In attesa di approvazione"))
                                    .findFirst().orElseThrow().click();
                            drawer.statesSelect().click();
                            drawer.applyFiltersButton().click();
                        },
                        page -> {
                            var actual = awaitRows(page.purposesTable(), 1, "Da approvare");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:487 assertThat(actual.get(0).get(2)).containsIgnoringCase(\"approvazione\");", () -> {
                                assertThat(actual.get(0).get(2)).containsIgnoringCase("approvazione");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:488 assertThat(actual.get(0).get(1)).isEqualTo(\"30\");", () -> {
                                assertThat(actual.get(0).get(1)).isEqualTo("30");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:489 assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                                assertThat(page.waitingApprovalMessage().exists()).isTrue();
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesRejectedMock.class)
    @DisplayName("Filtro finalità: Rifiutato")
    @Description("""
            Applicando il singolo stato selezionato, vengono richieste e rappresentate soltanto le finalità corrispondenti, mantenendo il riepilogo del fruitore.
            """)
    Stream<DynamicTest> filterRejectedPurposes() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Filtro finalità: Rifiutato",
                        page -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            page.stateFiltersButton().click();
                            var drawer = page.purposeFiltersDrawer();
                            drawer.statesSelect().click();
                            drawer.stateOptions().stream().filter(item -> item.getMenuText().equalsIgnoreCase("Rifiutato"))
                                    .findFirst().orElseThrow().click();
                            drawer.statesSelect().click();
                            drawer.applyFiltersButton().click();
                        },
                        page -> {
                            var actual = awaitRows(page.purposesTable(), 1, "Rifiutata");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:517 assertThat(actual.get(0).get(2)).containsIgnoringCase(\"rifiutato\");", () -> {
                                assertThat(actual.get(0).get(2)).containsIgnoringCase("rifiutato");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:518 assertThat(actual.get(0).get(1)).isEqualTo(\"0\");", () -> {
                                assertThat(actual.get(0).get(1)).isEqualTo("0");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:519 assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                                assertThat(page.waitingApprovalMessage().exists()).isTrue();
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesVersionChangeMock.class)
    @DisplayName("Cambio versione conservando il fruitore")
    @Description("""
            Selezionando un’altra versione dal riepilogo delle finalità, il fruitore e l’e-service restano invariati. Vengono visualizzati esclusivamente i consumi e le finalità della nuova versione.
            """)
    Stream<DynamicTest> changeVersionKeepingConsumer() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Cambio versione conservando il fruitore",
                        page -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:537 assertThat(page.consumerTitle().read()).isEqualTo(\"Comune di Milano\");", () -> {
                                assertThat(page.consumerTitle().read()).isEqualTo("Comune di Milano");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:538 assertThat(page.eserviceNameAndVersion().read()).contains(\"Anagrafe\", \"3\");", () -> {
                                assertThat(page.eserviceNameAndVersion().read()).contains("Anagrafe", "3");
                            });
                            page.otherVersionLinks().stream()
                                    .filter(link -> java.net.URI.create(link.getHref()).getPath().endsWith(
                                            "/" + PREVIOUS_DESCRIPTOR_ID + "/monitoraggio/fruitori/" + CONSUMER_ID))
                                    .findFirst().orElseThrow().click();
                        },
                        (page, browser) -> {
                            assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath()).endsWith(
                                    "/erogazione/e-service/" + ESERVICE_ID + "/" + PREVIOUS_DESCRIPTOR_ID + "/monitoraggio/fruitori/" + CONSUMER_ID);
                            assertThat(awaitRows(page.purposesTable(), 1, "Finalità versione precedente"))
                                    .extracting(row -> row.get(0)).containsExactly("Finalità versione precedente");
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:549 assertThat(page.consumerTitle().read()).isEqualTo(\"Comune di Milano\");", () -> {
                                assertThat(page.consumerTitle().read()).isEqualTo("Comune di Milano");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:550 assertThat(page.eserviceNameAndVersion().read()).contains(\"Anagrafe\", \"2\");", () -> {
                                assertThat(page.eserviceNameAndVersion().read()).contains("Anagrafe", "2");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:551 assertThat(page.perConsumerThresholdValue().read()).contains(\"100\");", () -> {
                                assertThat(page.perConsumerThresholdValue().read()).contains("100");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:552 assertThat(page.saturationBadge().text().read()).contains(\"40%\");", () -> {
                                assertThat(page.saturationBadge().text().read()).contains("40%");
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:553 assertThat(page.customThresholdBadge().exists()).isFalse();", () -> {
                                assertThat(page.customThresholdBadge().exists()).isFalse();
                            });
                            DashboardChecks.check("WebProducerMonitoringPurposesContractTest:554 assertThat(page.waitingApprovalMessage().exists()).isFalse();", () -> {
                                assertThat(page.waitingApprovalMessage().exists()).isFalse();
                            });
                            assertThat(browser.mockRequestCount("purpose-version-2")).isPositive();
                        })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    private static String normalize(String value) {
        return DashboardChecks.requireText(value).replace('\u00a0', ' ').replace('\u202f', ' ')
                .replaceAll("\\s+", " ").replaceAll("\\s*/\\s*", "/").strip();
    }

    private static List<List<String>> rows(Table table) {
        return table.exists() ? table.readCurrentRows().stream()
                .map(row -> row.stream().map(WebProducerMonitoringPurposesContractTest::normalize).filter(cell -> !cell.isBlank()).toList())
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
    @ApiMock(DashboardListsMock.PurposesMissingDateMock.class)
    @DisplayName("D11 - Data di creazione assente")
    @Description("Una data assente viene mostrata come trattino e non impedisce la consultazione delle finalità.")
    Stream<DynamicTest> renderMissingCreationDate() {
        return webContractValidator.as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(DashboardChecks.scenarios(ProducerMonitoringConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>("Data assente", page -> {}, page -> {
                    var actual = DashboardChecks.observeRows("D11 table", () -> awaitRows(page.purposesTable(), 10, "Consultazione anagrafica"));
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:591 assertThat(actual).anySatisfy(row -> {", () -> {
                        assertThat(actual).anySatisfy(row -> {
                            assertThat(row.get(0)).isEqualTo("Lettura anagrafe");
                            assertThat(row.get(1)).isEqualTo("140");
                            assertThat(row.get(2)).containsIgnoringCase("attivo");
                            assertThat(row.get(3)).isEqualTo("-");
                        });
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:597 assertThat(page.consumerTitle().read()).isEqualTo(\"Comune di Milano\");", () -> {
                        assertThat(page.consumerTitle().read()).isEqualTo("Comune di Milano");
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:598 assertThat(page.approvedCallsValue().read()).contains(\"240\");", () -> {
                        assertThat(page.approvedCallsValue().read()).contains("240");
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:599 assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                        assertThat(page.waitingApprovalMessage().exists()).isTrue();
                    });
                })), ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesRenderMock.class)
    @DisplayName("D11 - Contenuti dal percorso Panoramica")
    @Description("Dal dettaglio del fruitore sono visibili i consumi e le finalità della stessa relazione, con intestazione e origine corrette.")
    Stream<DynamicTest> renderPurposesFromDashboard() {
        return webContractValidator.as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerDashboardConsumerEServiceDetailPage.class,
                        CONSUMER_ID, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerDashboardConsumerEServiceDetailPage.class, Stream.of(new WebScenario<>("D11 dalla panoramica", page -> {}, page -> {
                    var actual = DashboardChecks.observeRows("D11 table", () -> awaitRows(page.purposesTable(), 10, "Consultazione anagrafica"));
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:613 assertThat(page.eserviceTitle().read()).contains(\"Anagrafe\", \"3\");", () -> {
                        assertThat(page.eserviceTitle().read()).contains("Anagrafe", "3");
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:614 assertThat(page.consumerName().read()).isEqualTo(\"Comune di Milano\");", () -> {
                        assertThat(page.consumerName().read()).isEqualTo("Comune di Milano");
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:615 assertThat(page.perConsumerThresholdValue().read()).contains(\"200\");", () -> {
                        assertThat(page.perConsumerThresholdValue().read()).contains("200");
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:616 assertThat(page.approvedCallsValue().read()).contains(\"240\");", () -> {
                        assertThat(page.approvedCallsValue().read()).contains("240");
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:617 assertThat(page.waitingApprovalMessage().exists()).isTrue();", () -> {
                        assertThat(page.waitingApprovalMessage().exists()).isTrue();
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:618 assertThat(page.stateFiltersButton().read()).isEqualTo(\"Filtri\");", () -> {
                        assertThat(page.stateFiltersButton().read()).isEqualTo("Filtri");
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:619 assertThat(actual.get(0).get(1)).isEqualTo(\"100\");", () -> {
                        assertThat(actual.get(0).get(1)).isEqualTo("100");
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:620 assertThat(actual.get(2).get(1)).isEqualTo(\"0\");", () -> {
                        assertThat(actual.get(2).get(1)).isEqualTo("0");
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:621 assertThat(actual.get(5).get(1)).isEqualTo(\"30\");", () -> {
                        assertThat(actual.get(5).get(1)).isEqualTo("30");
                    });
                    DashboardChecks.check("WebProducerMonitoringPurposesContractTest:622 assertThat(actual.get(6).get(1)).isEqualTo(\"0\");", () -> {
                        assertThat(actual.get(6).get(1)).isEqualTo("0");
                    });
                })), CONSUMER_ID, ESERVICE_ID, DESCRIPTOR_ID));
    }
}
