package it.pagopa.interop.suite.contract.producer_dashboard;

import it.pagopa.infrastructure.contract.Description;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.base.Label;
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

import java.net.URI;
import java.util.List;
import java.util.stream.Stream;

import static it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy.CLICKABLE;
import static it.pagopa.interop.suite.contract.mock.producer_dashboard.DashboardMonitoringMock.*;
import static it.pagopa.interop.suite.contract.mock.producer_dashboard.DashboardListsMock.NO_MATCH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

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
    @ApiMock(DashboardListsMock.ArchivingSingleConsumerPresentationMock.class)
    @DisplayName("D10 - Intestazione e assenza paginazione con un fruitore")
    @Description("Con un fruitore, D10 mostra versione e cambio versione, data e countdown e nessuna paginazione (PIN-11859).")
    Stream<DynamicTest> renderSingleArchivingConsumer() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(Stream.of(archivingPresentationScenario(1, true)));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ArchivingSingleConsumerPresentationMock.class)
    @DisplayName("D10 - Concordanza singolare del contatore dei risultati")
    @Description("Con un solo fruitore, il contatore mostra 1 risultato anziché 1 risultati (PIN-11908).")
    Stream<DynamicTest> renderSingleArchivingConsumerResultCount() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "D10 - Contatore con un solo risultato (PIN-11908)",
                        page -> {},
                        (page, browser) -> {
                            awaitRows(page.consumersTable(), 1, "Comune di Milano");
                            assertThat(browser.mockRequestCount("d10-presentation-strict")
                                            + browser.mockRequestCount("d10-presentation-legacy-query"))
                                    .as("D10 presentation response delivered").isPositive();
                            assertThat(page.resultsCount().exists())
                                    .as("PIN-11908 - results count visible").isTrue();
                            assertThat(normalize(page.resultsCount().read()))
                                    .as("PIN-11908 - singular count").isEqualTo("1 risultato");
                        })));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ArchivingNineConsumersPresentationMock.class)
    @DisplayName("D10 - Plurale senza paginazione sotto dieci risultati")
    @Description("Con nove fruitori, D10 mostra 9 risultati e non mostra i controlli di paginazione (PIN-11859).")
    Stream<DynamicTest> renderNineArchivingConsumers() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(Stream.of(archivingPresentationScenario(9, false)));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ArchivingElevenConsumersPresentationMock.class)
    @DisplayName("D10 - Paginazione con più di dieci risultati")
    @Description("Con undici fruitori, D10 mostra 11 risultati, dieci righe e la paginazione utilizzabile (PIN-11859).")
    Stream<DynamicTest> renderElevenArchivingConsumers() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(Stream.of(archivingPresentationScenario(11, false)));
    }

    private WebScenario<ProducerEServiceMonitoringArchivingVersionsConsumersPage> archivingPresentationScenario(
            int total, boolean checkHeader) {
        return new WebScenario<>(
                        "D10 - Presentazione con " + total + " fruitori",
                        page -> {},
                        (page, browser) -> assertSoftly(softly -> {
                            awaitRows(page.consumersTable(), Math.min(total, 10), "Comune di Milano");
                            softly.assertThat(browser.mockRequestCount("d10-presentation-strict")
                                            + browser.mockRequestCount("d10-presentation-legacy-query"))
                                    .as("D10 presentation response delivered").isPositive();
                            if (checkHeader) {
                                var version = page.versionValue().exists()
                                        ? normalize(page.versionValue().read()) : null;
                                softly.assertThat(version).as("D10 - version value readable").isNotBlank();
                                if (version != null && !version.isBlank()) {
                                    softly.assertThat(version.replace('’', '\'')
                                                    .replace("Vai a un'altra versione", "").strip())
                                            .as("PIN-11859 - version number without e-service name")
                                            .matches("(?i)(?:(?:versione|v)\\s*)?2");
                                }
                                boolean changeVersionVisible = page.changeVersionButton().exists();
                                softly.assertThat(changeVersionVisible).as("PIN-11859 - change version action").isTrue();
                                if (changeVersionVisible) {
                                    var action = normalize(page.changeVersionButton().read());
                                    softly.assertThat(action == null ? null : action.replace('’', '\''))
                                            .as("PIN-11859 - change version action copy")
                                            .isEqualTo("Vai a un'altra versione");
                                }
                                var date = page.archivingDateValue().exists()
                                        ? normalize(page.archivingDateValue().read()) : null;
                                softly.assertThat(date).as("D10 - archiving date")
                                        .contains(REFERENCE_DATE.plusDays(15).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                                boolean countdownVisible = page.countdown().exists();
                                softly.assertThat(countdownVisible).as("PIN-11859 - archiving countdown").isTrue();
                                if (countdownVisible) {
                                    softly.assertThat(normalize(page.countdown().read())).contains("tra 15 giorni");
                                }
                            }
                            // The one-result copy is verified independently by the PIN-11908 scenario.
                            // Keep the existing plural total checks for the nine- and eleven-row presentation.
                            if (total > 1) {
                                boolean countVisible = page.resultsCount().exists();
                                softly.assertThat(countVisible).as("D10 - results count visible").isTrue();
                                if (countVisible) {
                                    softly.assertThat(normalize(page.resultsCount().read()))
                                            .as("D10 - plural count").isEqualTo(total + " risultati");
                                }
                            }
                            boolean paginationVisible = page.pagination().exists();
                            softly.assertThat(paginationVisible)
                                    .as("PIN-11859 - pagination controls").isEqualTo(total > 10);
                            softly.assertThat(page.pageSize().exists())
                                    .as("PIN-11859 - page size selector").isEqualTo(total > 10);
                            if (total > 10 && paginationVisible) {
                                softly.assertThat(page.pagination().hasNext()).as("D10 next page available").isTrue();
                            }
                        }));
    }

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
                .tests(Stream.of(new WebScenario<>(
                        "Rendering iniziale della fruitori della versione in archiviazione",
                        page -> {},
                        page -> assertSoftly(softly -> {
                            var actual = awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            softly.assertThat(page.versionValue().read()).contains("2");
                            softly.assertThat(page.archivingDateValue().read()).contains(REFERENCE_DATE.plusDays(15).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                            softly.assertThat(page.countdown().read()).contains("tra 15 giorni");
                            softly.assertThat(actual.get(0).get(0)).isEqualTo("Comune di Milano");
                            softly.assertThat(actual.get(0).get(1)).containsIgnoringCase("attiv");
                            softly.assertThat(actual.get(0).get(2)).isEqualTo("25/11/2026");
                            softly.assertThat(actual.get(2).get(1)).containsIgnoringCase("sospes");
                            softly.assertThat(page.agreementDetailButtons()).hasSize(10);
                        }))));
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
        SoftAssertions softly = new SoftAssertions();
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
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
                            softly.assertThat(rows(page.consumersTable())).isEmpty();
                            softly.assertThat(page.versionValue().read()).contains("2");
                            softly.assertThat(page.countdown().read()).contains("tra 15 giorni");
                            long requestsBeforeReset = browser.mockRequestCount("list-archiving-2-0-10-DATE_DESC");
                            page.resetFiltersButton().click();
                            PollingUtils.pollUntil(() -> browser.mockRequestCount("list-archiving-2-0-10-DATE_DESC"),
                                    count -> count > requestsBeforeReset, "La richiesta senza ricerca non è stata inviata dopo il reset");
                        },
                        (page, browser) -> {
                            assertThat(awaitRows(page.consumersTable(), 10, "Comune di Milano")).hasSize(10);
                            softly.assertThat(page.searchInput().read()).isBlank();
                            assertThat(java.util.Objects.toString(java.net.URI.create(browser.getLocation().getUrl()).getQuery(), ""))
                                    .doesNotContain("q=");
                            softly.assertThat(page.emptyState().exists()).isFalse();
                            softly.assertThat(page.versionValue().read()).contains("2");
                            softly.assertThat(page.countdown().read()).contains("tra 15 giorni");
                            softly.assertAll();
                        })));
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
                .tests(Stream.of(new WebScenario<>(
                        "Ordinamento inverso della fruitori della versione in archiviazione",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            page.sortingMenu().click();
                            page.sortingMenu().find("Dal meno recente").orElseThrow().click();
                        },
                        page -> assertSoftly(softly -> {
                            var actual = awaitRows(page.consumersTable(), 10, "Ente 24");
                            softly.assertThat(actual.stream().map(row -> row.get(0)).toList())
                                    .containsExactly("Ente 24", "Ente 23", "Ente 22", "Ente 21", "Ente 20", "Ente 19", "Ente 18", "Ente 17", "Ente 16", "Ente 15");
                        }))));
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
                .tests(Stream.of(new WebScenario<>(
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
                        })));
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
                .tests(Stream.of(new WebScenario<>(
                        "Versione in archiviazione senza fruitori",
                        page -> {},
                        page -> assertSoftly(softly -> {
                            PollingUtils.pollUntil(() -> page.emptyState().exists(), Boolean.TRUE::equals,
                                    "Lo stato vuoto dei fruitori non è stato visualizzato");
                            softly.assertThat(page.versionValue().read()).contains("2");
                            softly.assertThat(page.countdown().read()).contains("tra 15 giorni");
                            softly.assertThat(rows(page.consumersTable())).isEmpty();
                            assertThat(page.agreementDetailButtons()).isEmpty();
                        }))));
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
                .tests(Stream.of(new WebScenario<>(
                        "Cambio della versione selezionata",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            page.changeVersionButton().click();
                            var drawer = page.versionSelectorDrawer();
                            PollingUtils.pollUntil(() -> drawer.versionSelect().exists(CLICKABLE),
                                    Boolean.TRUE::equals, "Il selettore versione non è utilizzabile");
                            drawer.versionSelect().click();
                            drawer.versionOptions().stream().filter(option -> option.getMenuText().matches("(?s).*\\b1\\b.*"))
                                    .findFirst().orElseThrow().click();
                            PollingUtils.pollUntil(
                                    () -> !drawer.versionMenuPopup().exists()
                                            && drawer.versionSelect().exists()
                                            && "1".equals(normalize(drawer.versionSelect().read()))
                                            && drawer.confirmButton().exists(CLICKABLE),
                                    Boolean.TRUE::equals,
                                    "La versione 1 non è selezionata o il menu copre ancora il pulsante di conferma");
                            drawer.confirmButton().click();
                        },
                        (page, browser) -> {
                            String expectedPath = "/erogazione/e-service/" + ESERVICE_ID + "/"
                                    + DashboardListsMock.OLDEST_DESCRIPTOR_ID + "/monitoraggio/versioni-in-archiviazione";
                            PollingUtils.pollUntil(() -> URI.create(browser.getLocation().getUrl()).getPath(),
                                    path -> path.endsWith(expectedPath),
                                    "Il click di conferma non ha aperto D10 sulla versione 1");
                            PollingUtils.pollUntil(() -> browser.mockRequestCount("list-archiving-1-0-10-DATE_DESC"),
                                    count -> count > 0,
                                    "La pagina D10 non ha richiesto la lista dei fruitori della versione 1");
                            // Wait for the new header before reading the live table: React can replace
                            // the previous ten rows with one row while the table is being traversed.
                            PollingUtils.pollUntil(() -> {
                                if (!page.versionValue().exists()) return false;
                                String version = normalize(page.versionValue().read());
                                return version != null && version.matches("(?is)(?:versione\\s*|v\\s*)?1\\b.*");
                            }, Boolean.TRUE::equals, "D10 non mostra la versione 1 dopo l'aggiornamento");
                            PollingUtils.pollUntil(() -> page.consumersTable().exists()
                                            && page.consumersTable().getTotalRows() == 1,
                                    Boolean.TRUE::equals, "D10 non mostra una sola riga per la versione 1");
                            var currentRows = awaitRows(page.consumersTable(), 1, "Fruitore versione precedente");
                            assertSoftly(softly -> {
                                softly.assertThat(currentRows).hasSize(1);
                                softly.assertThat(page.versionValue().read()).contains("1");
                                softly.assertThat(currentRows.stream().map(row -> row.get(0))).doesNotContain("Comune di Milano");
                                softly.assertThat(page.countdown().read()).contains("tra 30 giorni");
                                softly.assertThat(currentRows).anySatisfy(row -> assertThat(row.get(1)).containsIgnoringCase("sospes"));
                            });
                        })));
    }

    private static String normalize(String value) {
        if (value == null) return null;
        return value.replace('\u00a0', ' ').replace('\u202f', ' ')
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
