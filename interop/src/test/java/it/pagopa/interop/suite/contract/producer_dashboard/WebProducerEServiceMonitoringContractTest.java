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
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@DisplayName("Monitoraggio dell’e-service - Contenuti")
@Description("""
        Come erogatore voglio consultare consumi, finalità, fruitori e versioni in archiviazione del mio e-service.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerEServiceMonitoringContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardMonitoringMock.SinglePendingRequestsMock.class)
    @DisplayName("D3/D7 - Una richiesta in attesa per card")
    @Description("Con una sola richiesta di cambio stima e una di fruizione, entrambe le card usano il singolare (PIN-11855).")
    Stream<DynamicTest> renderSinglePendingRequests() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(pendingRequestScenario("1", "1", "richiesta")));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.class)
    @DisplayName("D3/D7 - Più richieste in attesa per card")
    @Description("Con più richieste di cambio stima e di fruizione, entrambe le card mantengono il plurale (PIN-11855).")
    Stream<DynamicTest> renderMultiplePendingRequests() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(pendingRequestScenario("3", "7", "richieste")));
    }

    private WebScenario<ProducerEServiceMonitoringPage> pendingRequestScenario(
            String quotaCount, String agreementCount, String unit) {
        return new WebScenario<>(
                "D3/D7 - Concordanza " + unit,
                page -> {},
                page -> assertSoftly(softly -> {
                    var quota = page.pendingQuotaChangesCard();
                    var agreements = page.pendingAgreementsCard();
                    softly.assertThat(quota.pendingQuotaChanges().read()).as("D3 count").isEqualTo(quotaCount);
                    softly.assertThat(quota.requestUnit().read()).as("D3 request unit").isEqualTo(unit);
                    softly.assertThat(agreements.pendingAgreements().read()).as("D7 count").isEqualTo(agreementCount);
                    softly.assertThat(agreements.requestUnit().read()).as("D7 request unit").isEqualTo(unit);
                }));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.class)
    @DisplayName("Rappresentazione delle metriche del monitoraggio")
    @Description("""
            Dato un e-service con più versioni, fruitori e finalità, quando l'erogatore apre il monitoraggio,
            le sei card rappresentano il consumo totale, le richieste da approvare, i cambi stima,
            il numero di fruitori per versione e tipologia e le richieste di fruizione pendenti.
            """)
    Stream<DynamicTest> renderMonitoringCards() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Rappresentazione delle metriche del monitoraggio",
                        page -> {},
                        page -> assertSoftly(softly -> {
                            softly.assertThat(page.totalConsumptionCard().consumptionPercentage().read()).as("D1 value").isEqualTo("120%");
                            softly.assertThat(normalize(page.totalConsumptionCard().approvedCallsOverTotal().read()))
                                    .isEqualTo("780/650");
                            softly.assertThat(page.totalConsumptionCard().consumptionChart().exists()).isTrue();
                            softly.assertThat(page.totalConsumptionCard().heading().read()).isEqualTo("Consumo previsto della soglia totale");
                            softly.assertThat(page.pendingPurposesCard().heading().read()).isEqualTo("Finalità in attesa di approvazione");
                            softly.assertThat(page.pendingQuotaChangesCard().heading().read()).isEqualTo("Richieste di cambio stima in attesa di approvazione");
                            softly.assertThat(page.consumersByKindCard().categoryLabels()).extracting(Label::read)
                                    .containsExactly("PUBBLICHE AMMINISTRAZIONI", "GPS/SCP", "AZIENDE PRIVATE");
                            softly.assertThat(page.pendingPurposesCard().newPurposesAwaitingApproval().read()).isEqualTo("4");
                            softly.assertThat(page.pendingQuotaChangesCard().pendingQuotaChanges().read()).isEqualTo("3");
                            softly.assertThat(page.consumersByVersionCard().totalConsumers().read()).isEqualTo("28");
                            softly.assertThat(page.consumersByVersionCard().versionLabels()).extracting(Label::read)
                                    .containsExactly("ULTIMA VERSIONE", "VERSIONE 2", "VERSIONE 1");
                            softly.assertThat(page.consumersByVersionCard().consumersPerVersion()).extracting(Label::read)
                                    .containsExactly("25 fruitori", "2 fruitori", "1 fruitore");
                            softly.assertThat(page.consumersByVersionCard().medianUpgradeTime().read()).contains("8 giorni");
                            softly.assertThat(page.consumersByVersionCard().versionsChart().exists()).isTrue();
                            softly.assertThat(page.consumersByKindCard().publicAdministrations().read()).isEqualTo("20");
                            softly.assertThat(page.consumersByKindCard().publicServiceProviders().read()).isEqualTo("5");
                            softly.assertThat(page.consumersByKindCard().privateCompanies().read()).isEqualTo("3");
                            softly.assertThat(page.pendingAgreementsCard().pendingAgreements().read()).isEqualTo("7");
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.GroupedVersionsMock.class)
    @DisplayName("Raggruppamento dei fruitori delle versioni precedenti")
    @Description("""
            Per un e-service con più di tre versioni, la card mostra separatamente l'ultima versione
            e quella immediatamente precedente, raggruppando i fruitori delle altre versioni.
            Il totale e il dettaglio per tipologia rappresentano i valori restituiti dal BFF.
            """)
    Stream<DynamicTest> renderGroupedVersions() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Raggruppamento dei fruitori delle versioni precedenti",
                        page -> {},
                        page -> assertSoftly(softly -> {
                            softly.assertThat(page.consumersByVersionCard().totalConsumers().read()).as("D5 value").isEqualTo("30");
                            softly.assertThat(page.consumersByVersionCard().versionLabels()).extracting(Label::read)
                                    .containsExactly("ULTIMA VERSIONE", "VERSIONE 3", "VERSIONI PRECEDENTI");
                            softly.assertThat(page.consumersByVersionCard().consumersPerVersion()).extracting(Label::read)
                                    .containsExactly("2 fruitori", "25 fruitori", "3 fruitori");
                            softly.assertThat(page.consumersByVersionCard().olderVersionsConsumers().read()).isEqualTo("3 fruitori");
                            softly.assertThat(page.consumersByVersionCard().medianUpgradeTime().read()).contains("8 giorni");
                            softly.assertThat(page.consumersByKindCard().publicAdministrations().read()).isEqualTo("22");
                            softly.assertThat(page.consumersByKindCard().publicServiceProviders().read()).isEqualTo("5");
                            softly.assertThat(page.consumersByKindCard().privateCompanies().read()).isEqualTo("3");
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.SingleConsumerVersionMock.class)
    @DisplayName("D5 - Copy singolare e plurale dei fruitori per versione")
    @Description("""
            Con un solo fruitore sull'ultima versione e più fruitori sulle altre versioni,
            la card usa correttamente il singolare e il plurale (PIN-11861), senza dipendere
            dalla rappresentazione di tre versioni distinte (PIN-11863).
            """)
    Stream<DynamicTest> renderSingleConsumerVersion() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "D5 - Copy singolare e plurale dei fruitori per versione",
                        page -> {},
                        page -> assertSoftly(softly -> {
                            var card = page.consumersByVersionCard();
                            softly.assertThat(card.totalConsumers().read()).as("D5 total").isEqualTo("29");
                            softly.assertThat(card.versionLabels()).extracting(Label::read)
                                    .containsExactly("ULTIMA VERSIONE", "VERSIONE 3", "VERSIONI PRECEDENTI");
                            softly.assertThat(card.consumersPerVersion()).extracting(Label::read)
                                    .containsExactly("1 fruitore", "25 fruitori", "3 fruitori");
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.RecoveryMock.class)
    @DisplayName("Ripristino delle metriche del monitoraggio dopo indisponibilità temporanea")
    @Description("""
            Una risposta temporaneamente non disponibile non deve impedire il ripristino delle metriche
            del monitoraggio. La risposta valida successiva aggiorna le card senza ricaricare il documento.
            """)
    Stream<DynamicTest> recoverMonitoringAfterTemporaryError() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Ripristino delle metriche del monitoraggio dopo indisponibilità temporanea",
                        page -> {},
                        (page, browser) -> {
                            var identity = browser.documentIdentity();
                            PollingUtils.pollUntil(() -> page.pendingAgreementsCard().pendingAgreements().exists()
                                            ? page.pendingAgreementsCard().pendingAgreements().read() : "", "7"::equals,
                                    java.time.Duration.ofSeconds(85), java.time.Duration.ofSeconds(1),
                                    "Le metriche di monitoraggio non si sono ripristinate");
                            assertThat(browser.mockRequestCount("monitoring-metrics-3")).isGreaterThanOrEqualTo(2L);
                            assertThat(browser.documentIdentity()).isEqualTo(identity);
                        })));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.class)
    @DisplayName("Anteprima dei consumi per fruitore")
    @Description("""
            L'anteprima mostra i cinque fruitori con i consumi previsti più elevati, mantenendo l'ordine della response,
            il numero di finalità, la percentuale, le chiamate approvate rispetto alla quota effettiva e quelle da approvare.
            """)
    Stream<DynamicTest> renderConsumerPreview() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Anteprima dei consumi per fruitore",
                        page -> {},
                        page -> assertSoftly(softly -> {
                            var actual = awaitRows(page.consumerSaturationTable(), 5, "Comune di Milano");
                            softly.assertThat(actual).containsExactly(
                                    List.of("Comune di Milano", "2", "120%", "240/200", "30"),
                                    List.of("Ente 01", "2", "95%", "95/100", "20"),
                                    List.of("Ente 02", "2", "80%", "80/100", "0"),
                                    List.of("Ente 03", "2", "50%", "50/100", "0"),
                                    List.of("Ente 04", "2", "25%", "25/100", "0"));
                            softly.assertThat(page.consumerSaturationTable().getColumnHeaders().stream().map(WebProducerEServiceMonitoringContractTest::normalize)
                                    .filter(cell -> !cell.isBlank()).toList()).contains("Nome fruitore", "Finalità create",
                                            "Percentuale soglia per fruitore", "Chiamate da approvare");
                            softly.assertThat(page.saturationIndicators()).hasSize(5).allMatch(indicator -> indicator.chart().exists());
                            softly.assertThat(page.consumerDetailButtons()).hasSize(5);
                            softly.assertThat(page.consumerSaturationEmptyState().exists()).isFalse();
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.class)
    @DisplayName("Versioni in fase di archiviazione")
    @Description("""
            Il monitoraggio mostra le sole versioni in archiviazione dell'e-service selezionato,
            con il numero di fruitori, la data di archiviazione e il conto alla rovescia di ciascuna versione.
            """)
    Stream<DynamicTest> renderArchivingVersions() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Versioni in fase di archiviazione",
                        page -> {},
                        page -> assertSoftly(softly -> {
                            var actual = awaitRows(page.archivingTable(), 2, "2");
                            var format = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                            softly.assertThat(actual.get(0)).hasSize(3);
                            softly.assertThat(actual.get(0).get(0)).contains("2");
                            softly.assertThat(actual.get(0).get(1)).isEqualTo("25");
                            softly.assertThat(actual.get(0).get(2)).contains(REFERENCE_DATE.plusDays(15).format(format), "tra 15 giorni");
                            softly.assertThat(actual.get(1).get(0)).contains("1");
                            softly.assertThat(actual.get(1).get(1)).isEqualTo("1");
                            softly.assertThat(actual.get(1).get(2)).contains(REFERENCE_DATE.plusDays(30).format(format), "tra 30 giorni");
                            softly.assertThat(page.archivingDetailButtons()).hasSize(2);
                            softly.assertThat(page.archivingEmptyState().exists()).isFalse();
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.EmptyMock.class)
    @DisplayName("Monitoraggio senza fruitori e finalità")
    @Description("""
            Un e-service senza fruitori, finalità o richieste in attesa mostra consumo nullo,
            contatori a zero e stati vuoti, senza azioni di approfondimento per dati inesistenti.
            """)
    Stream<DynamicTest> renderEmptyMonitoring() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Monitoraggio senza fruitori e finalità",
                        page -> {},
                        page -> assertSoftly(softly -> {
                            softly.assertThat(page.totalConsumptionCard().consumptionPercentage().read()).as("D1 zero").isEqualTo("0%");
                            softly.assertThatCode(() -> PollingUtils.pollUntil(() -> page.consumerSaturationEmptyState().exists(), Boolean.TRUE::equals, "D4 empty")).as("D4 empty").doesNotThrowAnyException();
                            softly.assertThat(normalize(page.consumerSaturationEmptyState().read()))
                                    .as("PIN-11846 - D4 empty message")
                                    .isEqualTo("Non ci sono fruitori con finalità attive per questo e-service");
                            softly.assertThatCode(() -> PollingUtils.pollUntil(() -> page.archivingEmptyState().exists(), Boolean.TRUE::equals, "D8 empty")).as("D8 empty").doesNotThrowAnyException();
                            softly.assertThat(normalize(page.totalConsumptionCard().approvedCallsOverTotal().read())).isEqualTo("0/650");
                            softly.assertThat(page.pendingPurposesCard().emptyState().exists()).isTrue();
                            assertDailyCallThreshold(page, softly, "100", "chiamate API/giorno");
                            softly.assertThat(page.pendingPurposesCard().viewPendingPurposesButton().exists()).isFalse();
                            softly.assertThat(page.pendingQuotaChangesCard().viewPendingQuotaChangesButton().exists()).isFalse();
                            softly.assertThat(page.pendingAgreementsCard().viewPendingAgreementsButton().exists()).isFalse();
                            softly.assertThat(page.pendingQuotaChangesCard().emptyState().exists()).isTrue();
                            softly.assertThat(page.pendingAgreementsCard().emptyState().exists()).isTrue();
                            softly.assertThat(page.consumersByVersionCard().totalConsumers().read()).isEqualTo("0");
                            softly.assertThat(page.consumersByKindCard().publicAdministrations().read()).isEqualTo("0");
                            softly.assertThat(page.consumersByKindCard().publicServiceProviders().read()).isEqualTo("0");
                            softly.assertThat(page.consumersByKindCard().privateCompanies().read()).isEqualTo("0");
                            softly.assertThat(page.consumerDetailButtons()).isEmpty();
                            softly.assertThat(page.archivingDetailButtons()).isEmpty();
                            softly.assertThat(page.viewAllConsumersButton().exists()).isFalse();
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.SingleDailyCallEmptyMock.class)
    @DisplayName("D2 - Soglia di una chiamata API al giorno")
    @Description("In assenza di finalità da approvare, la soglia per fruitore pari a uno usa il singolare (PIN-11846).")
    Stream<DynamicTest> renderSingleDailyCallThreshold() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "D2 - Singolare della soglia per fruitore",
                        page -> {},
                        page -> assertSoftly(softly -> {
                            softly.assertThat(page.pendingPurposesCard().emptyState().exists()).isTrue();
                            softly.assertThat(normalize(page.totalConsumptionCard().approvedCallsOverTotal().read()))
                                    .isEqualTo("0/650");
                            assertDailyCallThreshold(page, softly, "1", "chiamata API/giorno");
                        }))));
    }

    private static void assertDailyCallThreshold(ProducerEServiceMonitoringPage page,
            SoftAssertions softly, String expectedValue, String expectedUnit) {
        var card = page.pendingPurposesCard();
        softly.assertThat(normalize(card.perConsumerThreshold().read()))
                .as("PIN-11846 - D2 threshold value").isEqualTo(expectedValue);
        softly.assertThat(normalize(card.perConsumerThresholdUnit().read()))
                .as("PIN-11846 - D2 threshold unit").isEqualTo(expectedUnit);
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.class)
    @DisplayName("Anteprima fissa dei cinque fruitori")
    @Description("L'anteprima contiene i primi cinque fruitori, senza controlli di paginazione, anche quando il totale è maggiore di cinque.")
    Stream<DynamicTest> renderFixedConsumerPreview() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Anteprima fissa dei cinque fruitori",
                        page -> {},
                        page -> assertSoftly(softly -> {
                            assertFixedConsumerPreview(page, softly);
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.FullSaturationPagingMock.class)
    @DisplayName("Paginazione nella lista completa raggiunta dall'anteprima")
    @Description("Dall'anteprima si raggiunge la lista di dieci fruitori; la pagina successiva e il cambio dimensione a 24 aggiornano offset e limite nella lista completa.")
    Stream<DynamicTest> paginateCompleteConsumerListFromPreview() {
        SoftAssertions softly = new SoftAssertions();
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Paginazione nella lista completa raggiunta dall'anteprima",
                        page -> {
                            assertFixedConsumerPreview(page, softly);
                            page.viewAllConsumersButton().click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerEServiceMonitoringSaturationPage.class);
                            destination.assertLoaded();
                            assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .endsWith("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID + "/monitoraggio/consumi-previsti");
                            assertCompleteConsumerPage(destination, 10, 24);
                            destination.pagination().goNext();
                            assertCompleteConsumerPage(destination, 10, 14);
                            assertThat(destination.pagination().hasPrevious()).isTrue();
                            destination.pageSize().setSize(24);
                            assertCompleteConsumerPage(destination, 24, 24);
                            assertThat(destination.pagination().hasPrevious()).isFalse();
                            softly.assertAll();
                        })));
    }

    private void assertFixedConsumerPreview(ProducerEServiceMonitoringPage page, SoftAssertions softly) {
        var actual = awaitRows(page.consumerSaturationTable(), 5, "Comune di Milano");
        softly.assertThat(actual).extracting(row -> row.get(0))
                .containsExactly("Comune di Milano", "Ente 01", "Ente 02", "Ente 03", "Ente 04");
        softly.assertThat(page.consumerPreviewSize().exists()).as("No size selector in consumer preview").isFalse();
        softly.assertThat(page.consumerPreviewPagination().exists()).as("No pagination in consumer preview").isFalse();
        softly.assertThat(page.viewAllConsumersButton().exists()).isTrue();
    }

    private void assertCompleteConsumerPage(ProducerEServiceMonitoringSaturationPage page, int size, int first) {
        var expected = java.util.stream.IntStream.range(0, size)
                .mapToObj(i -> "Ente %02d".formatted(first - i)).toList();
        assertThat(awaitRows(page.consumersTable(), size, expected.get(0)))
                .extracting(row -> row.get(0)).containsExactlyElementsOf(expected);
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.WholeEServiceArchivingMock.class)
    @DisplayName("Archiviazione dell’intero e-service")
    @Description("""
            Quando l’intero e-service è in archiviazione, tutte le versioni sono rappresentate separatamente con i rispettivi fruitori e la stessa data di archiviazione.
            """)
    Stream<DynamicTest> renderAllVersionsOfArchivingEService() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Archiviazione dell’intero e-service",
                        page -> {},
                        page -> assertSoftly(softly -> {
                            var actual = PollingUtils.pollUntil(() -> rows(page.archivingTable()),
                                    values -> values.size() == 3, "Non sono rappresentate tutte le versioni");
                            var expectedDate = REFERENCE_DATE.plusDays(15).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                            softly.assertThat(actual.stream().map(row -> row.get(0).replace("Versione", "").strip()))
                                    .containsExactlyInAnyOrder("3", "2", "1");
                            softly.assertThat(actual).allSatisfy(row -> {
                                assertThat(row.get(0)).doesNotContain("Tutte le versioni");
                                assertThat(row.get(2)).contains(expectedDate, "tra 15 giorni");
                            });
                            assertThat(page.archivingDetailButtons()).hasSize(3);
                        }))));
    }

    private static String normalize(String value) {
        if (value == null) return null;
        return value.replace('\u00a0', ' ').replace('\u202f', ' ')
                .replaceAll("\\s+", " ").replaceAll("\\s*/\\s*", "/").strip();
    }

    private static List<List<String>> rows(Table table) {
        return table.exists() ? table.readCurrentRows().stream()
                .map(row -> row.stream().map(WebProducerEServiceMonitoringContractTest::normalize).filter(cell -> !cell.isBlank()).toList())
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
