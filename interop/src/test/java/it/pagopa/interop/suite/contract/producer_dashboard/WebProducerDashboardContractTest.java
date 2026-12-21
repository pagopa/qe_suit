package it.pagopa.interop.suite.contract.producer_dashboard;

import it.pagopa.infrastructure.contract.Description;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.mocking.ApiMock;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.suite.contract.mock.producer_dashboard.PopulatedDashboardMock;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerDashboardPage;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@DisplayName("Panoramica erogatore - Contenuti")
@Description("""
        Come erogatore, voglio consultare una panoramica dei miei e-service,
        delle richieste di fruizione, delle finalità e dei consumi previsti,
        per individuare le azioni da intraprendere e monitorare i servizi in archiviazione.

        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardContractTest {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(PopulatedDashboardMock.SinglePendingAgreementMock.class)
    @DisplayName("P2 - Una richiesta di fruizione in attesa")
    @Description("Con una sola richiesta in attesa, il contatore usa il singolare (PIN-11848).")
    Stream<DynamicTest> renderSinglePendingAgreement() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(pendingAgreementScenario("1", "richiesta")));
    }

    @TestFactory
    @ApiMock(PopulatedDashboardMock.class)
    @DisplayName("P2 - Più richieste di fruizione in attesa")
    @Description("Con più richieste in attesa, il contatore mantiene il plurale (PIN-11848).")
    Stream<DynamicTest> renderMultiplePendingAgreements() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(pendingAgreementScenario("7", "richieste")));
    }

    private WebScenario<ProducerDashboardPage> pendingAgreementScenario(String count, String unit) {
        return new WebScenario<>(
                "P2 - " + count + " " + unit,
                page -> {},
                page -> assertSoftly(softly -> {
                    var card = page.pendingAgreementsCard();
                    softly.assertThat(card.pendingAgreements().read()).as("P2 count").isEqualTo(count);
                    softly.assertThat(card.requestUnit().read()).as("P2 request unit").isEqualTo(unit);
                }));
    }

    @DisplayName("Rappresentazione della panoramica popolata")
    @Description("""
            Dato un erogatore con e-service e fruitori, quando accede alla panoramica,
            allora le card e le tabelle mostrano correttamente i dati restituiti dal BFF.

            """)
    @ApiMock(PopulatedDashboardMock.class)
    @TestFactory
    Stream<DynamicTest> producerDashboardContract() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(contractScenarios());
    }

    private Stream<WebScenario<ProducerDashboardPage>> contractScenarios() {
        return Stream.of(new WebScenario<>(
                "La panoramica rappresenta le sezioni e le metriche restituite dal BFF",
                page -> {},
                page -> assertSoftly(softly -> {
                    assertPageContent(page, softly);
                    assertEServiceStatus(page, softly);
                    assertPendingAgreements(page, softly);
                    assertPendingPurposes(page, softly);
                    assertConsumers(page, softly);
                    assertAgreementPurposeAlignment(page, softly);
                    assertAveragePurposes(page, softly);
                    assertEServiceSaturation(page, softly);
                    assertArchivingEServices(page, softly);
                })
        ));
    }

    private void assertPageContent(ProducerDashboardPage page, SoftAssertions softly) {
        softly.assertThat(page.pageTitle().read())
                .as("Dashboard title is displayed")
                .isEqualTo("Panoramica");

        softly.assertThat(normalizeText(page.description().read()))
                .as("Dashboard description explains the purpose of the page")
                .isEqualTo("In questa pagina trovi una visione completa di come stanno andando "
                        + "i tuoi e-service e se ci sono delle azioni da fare.");

        softly.assertThat(page.breadcrumbs().getPath())
                .as("Breadcrumb identifies the dashboard navigation path")
                .isEqualTo("Erogazione/Panoramica");
    }

    private void assertEServiceStatus(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.eservicesCard();

        softly.assertThat(card.heading().read())
                .as("E-service status card heading is displayed")
                .isEqualTo("Stato dei tuoi e-service");

        softly.assertThat(card.totalEServices().read())
                .as("Total e-services count is displayed")
                .isEqualTo("25");

        softly.assertThat(card.activeEServices().read())
                .as("Active e-services count is displayed")
                .isEqualTo("15");

        softly.assertThat(card.suspendedEServices().read())
                .as("Suspended e-services count is displayed")
                .isEqualTo("5");

        softly.assertThat(card.archivingEServices().read())
                .as("Archiving e-services count is displayed")
                .isEqualTo("3");

        softly.assertThat(card.suspendedArchivingEServices().read())
                .as("Suspended archiving e-services count is displayed")
                .isEqualTo("2");

        softly.assertThat(card.statusChart().exists())
                .as("E-service status chart is present")
                .isTrue();

        softly.assertThat(card.viewEServicesButton().read())
                .as("Action to access the e-service list is displayed")
                .isEqualTo("Vai ai miei e-service");

        softly.assertThat(card.emptyState().exists())
                .as("Empty state is hidden when e-services exist")
                .isFalse();
    }

    private void assertPendingAgreements(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.pendingAgreementsCard();

        softly.assertThat(normalizeText(card.heading().read()))
                .as("Pending agreements card heading is displayed")
                .isEqualTo("Richieste di fruizione in attesa di approvazione");

        softly.assertThat(card.pendingAgreements().read())
                .as("Agreements awaiting approval count is displayed")
                .isEqualTo("7");

        softly.assertThat(card.viewPendingAgreementsButton().read())
                .as("Action to review pending agreements is displayed")
                .isEqualTo("Vai alle richieste da approvare");

        softly.assertThat(card.emptyState().exists())
                .as("Empty state is hidden when pending agreements exist")
                .isFalse();
    }

    private void assertPendingPurposes(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.pendingPurposesCard();

        softly.assertThat(card.heading().read())
                .as("Pending purposes card heading is displayed")
                .isEqualTo("Finalità in attesa di approvazione");

        softly.assertThat(card.pendingPurposes().read())
                .as("Purposes awaiting approval count is displayed")
                .isEqualTo("12");

        softly.assertThat(card.viewPendingPurposesButton().read())
                .as("Action to review pending purposes is displayed")
                .isEqualTo("Vai alle finalità da approvare");

        softly.assertThat(card.emptyState().exists())
                .as("Empty state is hidden when pending purposes exist")
                .isFalse();
    }

    private void assertConsumers(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.consumersCard();

        softly.assertThat(card.heading().read())
                .as("Consumers card heading is displayed")
                .isEqualTo("Fruitori dei tuoi e-service");

        softly.assertThat(card.consumersUnit().read()).as("P4 unit").isEqualTo("fruitori");
        softly.assertThat(card.totalConsumers().read()).as("P4 distinct consumers, not agreements").isEqualTo("24");

        softly.assertThat(card.viewConsumersButton().read())
                .as("Action to access the consumers list is displayed")
                .isEqualTo("Vai alla lista fruitori");

        softly.assertThat(card.emptyState().exists())
                .as("Empty state is hidden when consumers exist")
                .isFalse();
    }

    private void assertAgreementPurposeAlignment(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.agreementPurposeAlignmentCard();

        softly.assertThat(normalizeText(card.heading().read()))
                .as("Agreement and purpose alignment heading is displayed")
                .isEqualTo("Dettaglio richieste di fruizione e finalità");

        softly.assertThat(card.metricDescriptions()).extracting(label -> normalizeText(label.read()))
                .containsExactly("richieste di fruizione attive con almeno una finalità attiva",
                        "richieste di fruizione attive senza finalità o con finalità sospesa",
                        "richieste di fruizione sospese con almeno una finalità attiva");

        softly.assertThat(card.activeAgreementWithActivePurpose().read())
                .as("Active relationships with active purposes are counted")
                .isEqualTo("30");

        softly.assertThat(card.activeAgreementWithoutActivePurpose().read())
                .as("Active relationships without active purposes are counted")
                .isEqualTo("10");

        softly.assertThat(card.suspendedAgreementWithActivePurpose().read())
                .as("Suspended relationships with active purposes are counted")
                .isEqualTo("4");
    }

    private void assertAveragePurposes(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.averagePurposesCard();

        softly.assertThat(card.heading().read())
                .as("Average purposes card heading is displayed")
                .isEqualTo("Media di finalità per e-service");

        softly.assertThat(card.averageActivePurposes().read())
                .as("Average active purposes per e-service uses Italian decimal formatting")
                .isEqualTo("3,2");

        softly.assertThat(card.viewReceivedPurposesButton().read())
                .as("Action to access received purposes is displayed")
                .isEqualTo("Vai alle finalità ricevute");
    }

    private void assertEServiceSaturation(ProducerDashboardPage page, SoftAssertions softly) {
        softly.assertThat(page.saturationHeading().read())
                .as("E-service saturation section heading is displayed")
                .isEqualTo("Consumi previsti della soglia totale per e-service");

        softly.assertThat(normalizeText(page.saturationDescription().read()))
                .as("Saturation description explains the version ordering")
                .isEqualTo("Vedi le versioni dei tuoi e-service ordinate per i consumi previsti "
                        + "della soglia totale di chiamate API.");

        softly.assertThat(page.viewAllEServicesButton().read())
                .as("Action to access the complete saturation list is displayed")
                .isEqualTo("Vai a tutti i consumi previsti");

        var table = page.saturationTable();
        if (!awaitPopulatedTable(table, softly, "Saturation")) {
            return;
        }

        softly.assertThat(readHeaders(table))
                .as("Saturation table displays the expected columns in order")
                .containsExactly("Nome e-service e versione", "Finalità", "Percentuale soglia totale",
                        "Chiamate approvate/totale disponibile", "Chiamate da approvare");

        softly.assertThat(table.getTotalRows())
                .as("Saturation preview displays five e-service versions")
                .isEqualTo(5);

        softly.assertThat(readRows(table))
                .as("Saturation rows display version, purposes, percentage and daily calls in order")
                .containsExactly(
                        List.of("Anagrafe Versione 3", "12", "120%", "600/500", "80"),
                        List.of("Tributi Versione 2", "8", "95%", "475/500", "35"),
                        List.of("Catasto Versione 3", "6", "80%", "400/500", "20"),
                        List.of("Protocollo Versione 4", "4", "50%", "250/500", "0"),
                        List.of("Pagamenti Versione 1", "3", "25%", "125/500", "0"));

        softly.assertThat(page.saturationIndicators())
                .as("Every saturation row includes a graphical indicator")
                .hasSize(5)
                .allMatch(indicator -> indicator.chart().exists());

        softly.assertThat(page.eserviceDetailButtons())
                .as("Every saturation row provides a detail action")
                .hasSize(5);

        softly.assertThat(page.saturationEmptyState().exists())
                .as("Empty state is hidden when saturation data exists")
                .isFalse();
    }

    private void assertArchivingEServices(ProducerDashboardPage page, SoftAssertions softly) {
        softly.assertThat(page.archivingHeading().read())
                .as("Archiving section heading is displayed")
                .isEqualTo("In fase di archiviazione");

        softly.assertThat(normalizeText(page.archivingDescription().read()))
                .as("Archiving description explains which e-services and versions are listed")
                .isEqualTo("Vedi le versioni o gli e-service che stanno per essere archiviati "
                        + "e quanti fruitori ci sono.");

        var table = page.archivingTable();
        if (!awaitPopulatedTable(table, softly, "Archiving")) {
            return;
        }

        softly.assertThat(readHeaders(table))
                .as("Archiving table displays the expected columns in order")
                .containsExactly("Nome e-service", "Versione", "Fruitori", "Data di archiviazione");

        softly.assertThat(table.getTotalRows())
                .as("Archiving table displays all five entries")
                .isEqualTo(5);

        softly.assertThat(readRows(table))
                .as("Archiving rows distinguish whole e-services and versions, with dates and countdowns")
                .containsExactly(
                        List.of("Catasto", "Tutte le versioni", "6", archivingDate(9)),
                        List.of("Tributi", "2", "5", archivingDate(15)),
                        List.of("Toponomastica", "1", "2", archivingDate(30)),
                        List.of("Edilizia", "Tutte le versioni", "3", archivingDate(45)),
                        List.of("Archivio", "2", "4", archivingDate(62)));

        softly.assertThat(page.archivingDetailButtons())
                .as("Every archiving row provides a detail action")
                .hasSize(5);

        softly.assertThat(page.archivingEmptyState().exists())
                .as("Empty state is hidden when archiving data exists")
                .isFalse();
    }

    private boolean awaitPopulatedTable(Table table, SoftAssertions softly, String section) {
        try {
            PollingUtils.pollUntil(
                    () -> table.exists() && table.readCurrentRows().stream()
                            .anyMatch(row -> !row.isEmpty() && !row.get(0).isBlank()),
                    Boolean.TRUE::equals,
                    section + " table has no populated rows");
            return true;
        } catch (IllegalStateException failure) {

            softly.assertThatCode(() -> { throw failure; })
                    .as("%s table loads the expected data", section)
                    .doesNotThrowAnyException();
            return false;
        }
    }

    private List<String> readHeaders(Table table) {
        return table.getColumnHeaders().stream()
                .map(this::normalizeText)
                .filter(header -> !header.isBlank())
                .toList();
    }

    private List<List<String>> readRows(Table table) {
        return table.readCurrentRows().stream()
                .map(row -> row.stream()
                        .map(this::normalizeText)
                        .filter(cell -> !cell.isBlank())
                        .toList())
                .toList();
    }

    private String normalizeText(String value) {
        if (value == null) return null;
        return value.replace('\u00a0', ' ')
                .replace('\u202f', ' ')
                .replaceAll("\\s+", " ")
                .replaceAll("\\s*/\\s*", "/")
                .strip();
    }

    private String archivingDate(int days) {
        return PopulatedDashboardMock.REFERENCE_DATE.plusDays(days).format(DATE_FORMAT)
                + " tra " + days + " giorni";
    }
}
