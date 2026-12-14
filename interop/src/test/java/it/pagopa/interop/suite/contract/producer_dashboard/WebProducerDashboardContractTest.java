package it.pagopa.interop.suite.contract.producer_dashboard;

import it.pagopa.infrastructure.contract.Description;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Table;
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

import static it.pagopa.interop.suite.contract.producer_dashboard.DashboardChecks.assertSoftly;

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
                .tests(DashboardChecks.scenarios(ProducerDashboardPage.class, contractScenarios()));
    }

    private Stream<WebScenario<ProducerDashboardPage>> contractScenarios() {
        return Stream.of(new WebScenario<>(
                "La panoramica rappresenta le sezioni e le metriche restituite dal BFF",
                page -> {
                },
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
        DashboardChecks.check("WebProducerDashboardContractTest:87 softly.assertThat(page.pageTitle().read())", () -> {
            softly.assertThat(page.pageTitle().read())
                    .as("Dashboard title is displayed")
                    .isEqualTo("Panoramica");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:91 softly.assertThat(normalizeText(page.description().read()))", () -> {
            softly.assertThat(normalizeText(page.description().read()))
                    .as("Dashboard description explains the purpose of the page")
                    .isEqualTo("In questa pagina trovi una visione completa di come stanno andando "
                            + "i tuoi e-service e se ci sono delle azioni da fare.");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:96 softly.assertThat(page.breadcrumbs().getPath())", () -> {
            softly.assertThat(page.breadcrumbs().getPath())
                    .as("Breadcrumb identifies the dashboard navigation path")
                    .isEqualTo("Erogazione/Panoramica");
        });
    }

    private void assertEServiceStatus(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.eservicesCard();

        DashboardChecks.check("WebProducerDashboardContractTest:104 softly.assertThat(card.heading().read())", () -> {
            softly.assertThat(card.heading().read())
                    .as("E-service status card heading is displayed")
                    .isEqualTo("Stato dei tuoi e-service");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:108 softly.assertThat(card.totalEServices().read())", () -> {
            softly.assertThat(card.totalEServices().read())
                    .as("Total e-services count is displayed")
                    .isEqualTo("25");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:112 softly.assertThat(card.activeEServices().read())", () -> {
            softly.assertThat(card.activeEServices().read())
                    .as("Active e-services count is displayed")
                    .isEqualTo("15");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:116 softly.assertThat(card.suspendedEServices().read())", () -> {
            softly.assertThat(card.suspendedEServices().read())
                    .as("Suspended e-services count is displayed")
                    .isEqualTo("5");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:120 softly.assertThat(card.archivingEServices().read())", () -> {
            softly.assertThat(card.archivingEServices().read())
                    .as("Archiving e-services count is displayed")
                    .isEqualTo("3");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:124 softly.assertThat(card.suspendedArchivingEServices().read())", () -> {
            softly.assertThat(card.suspendedArchivingEServices().read())
                    .as("Suspended archiving e-services count is displayed")
                    .isEqualTo("2");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:128 softly.assertThat(card.statusChart().exists())", () -> {
            softly.assertThat(card.statusChart().exists())
                    .as("E-service status chart is present")
                    .isTrue();
        });

        DashboardChecks.check("WebProducerDashboardContractTest:132 softly.assertThat(card.viewEServicesButton().read())", () -> {
            softly.assertThat(card.viewEServicesButton().read())
                    .as("Action to access the e-service list is displayed")
                    .isEqualTo("Vai ai miei e-service");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:136 softly.assertThat(card.emptyState().exists())", () -> {
            softly.assertThat(card.emptyState().exists())
                    .as("Empty state is hidden when e-services exist")
                    .isFalse();
        });
    }

    private void assertPendingAgreements(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.pendingAgreementsCard();

        DashboardChecks.check("WebProducerDashboardContractTest:144 softly.assertThat(normalizeText(card.heading().read()))", () -> {
            softly.assertThat(normalizeText(card.heading().read()))
                    .as("Pending agreements card heading is displayed")
                    .isEqualTo("Richieste di fruizione in attesa di approvazione");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:148 softly.assertThat(card.pendingAgreements().read())", () -> {
            softly.assertThat(card.pendingAgreements().read())
                    .as("Agreements awaiting approval count is displayed")
                    .isEqualTo("7");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:152 softly.assertThat(card.viewPendingAgreementsButton().read())", () -> {
            softly.assertThat(card.viewPendingAgreementsButton().read())
                    .as("Action to review pending agreements is displayed")
                    .isEqualTo("Vai alle richieste da approvare");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:156 softly.assertThat(card.emptyState().exists())", () -> {
            softly.assertThat(card.emptyState().exists())
                    .as("Empty state is hidden when pending agreements exist")
                    .isFalse();
        });
    }

    private void assertPendingPurposes(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.pendingPurposesCard();

        DashboardChecks.check("WebProducerDashboardContractTest:164 softly.assertThat(card.heading().read())", () -> {
            softly.assertThat(card.heading().read())
                    .as("Pending purposes card heading is displayed")
                    .isEqualTo("Finalità in attesa di approvazione");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:168 softly.assertThat(card.pendingPurposes().read())", () -> {
            softly.assertThat(card.pendingPurposes().read())
                    .as("Purposes awaiting approval count is displayed")
                    .isEqualTo("12");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:172 softly.assertThat(card.viewPendingPurposesButton().read())", () -> {
            softly.assertThat(card.viewPendingPurposesButton().read())
                    .as("Action to review pending purposes is displayed")
                    .isEqualTo("Vai alle finalità da approvare");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:176 softly.assertThat(card.emptyState().exists())", () -> {
            softly.assertThat(card.emptyState().exists())
                    .as("Empty state is hidden when pending purposes exist")
                    .isFalse();
        });
    }

    private void assertConsumers(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.consumersCard();

        DashboardChecks.check("WebProducerDashboardContractTest:184 softly.assertThat(card.heading().read())", () -> {
            softly.assertThat(card.heading().read())
                    .as("Consumers card heading is displayed")
                    .isEqualTo("Fruitori dei tuoi e-service");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:188 softly.assertThat(card.consumersUnit().read()).as(\"P4 unit\").isEqualTo(\"fruitori\");", () -> {
            softly.assertThat(card.consumersUnit().read()).as("P4 unit").isEqualTo("fruitori");
        });
        DashboardChecks.check("WebProducerDashboardContractTest:189 softly.assertThat(card.totalConsumers().read()).as(\"P4 distinct consumers, not agreements\").isE", () -> {
            softly.assertThat(card.totalConsumers().read()).as("P4 distinct consumers, not agreements").isEqualTo("24");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:191 softly.assertThat(card.viewConsumersButton().read())", () -> {
            softly.assertThat(card.viewConsumersButton().read())
                    .as("Action to access the consumers list is displayed")
                    .isEqualTo("Vai alla lista fruitori");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:195 softly.assertThat(card.emptyState().exists())", () -> {
            softly.assertThat(card.emptyState().exists())
                    .as("Empty state is hidden when consumers exist")
                    .isFalse();
        });
    }

    private void assertAgreementPurposeAlignment(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.agreementPurposeAlignmentCard();

        DashboardChecks.check("WebProducerDashboardContractTest:203 softly.assertThat(normalizeText(card.heading().read()))", () -> {
            softly.assertThat(normalizeText(card.heading().read()))
                    .as("Agreement and purpose alignment heading is displayed")
                    .isEqualTo("Dettaglio richieste di fruizione e finalità");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:207 softly.assertThat(card.metricDescriptions()).extracting(label -> normalizeText(label.read()))", () -> {
            softly.assertThat(card.metricDescriptions()).extracting(label -> normalizeText(label.read()))
                    .containsExactly("richieste di fruizione attive con almeno una finalità attiva",
                            "richieste di fruizione attive senza finalità o con finalità sospesa",
                            "richieste di fruizione sospese con almeno una finalità attiva");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:212 softly.assertThat(card.activeAgreementWithActivePurpose().read())", () -> {
            softly.assertThat(card.activeAgreementWithActivePurpose().read())
                    .as("Active relationships with active purposes are counted")
                    .isEqualTo("30");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:216 softly.assertThat(card.activeAgreementWithoutActivePurpose().read())", () -> {
            softly.assertThat(card.activeAgreementWithoutActivePurpose().read())
                    .as("Active relationships without active purposes are counted")
                    .isEqualTo("10");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:220 softly.assertThat(card.suspendedAgreementWithActivePurpose().read())", () -> {
            softly.assertThat(card.suspendedAgreementWithActivePurpose().read())
                    .as("Suspended relationships with active purposes are counted")
                    .isEqualTo("4");
        });
    }

    private void assertAveragePurposes(ProducerDashboardPage page, SoftAssertions softly) {
        var card = page.averagePurposesCard();

        DashboardChecks.check("WebProducerDashboardContractTest:228 softly.assertThat(card.heading().read())", () -> {
            softly.assertThat(card.heading().read())
                    .as("Average purposes card heading is displayed")
                    .isEqualTo("Media di finalità per e-service");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:232 softly.assertThat(card.averageActivePurposes().read())", () -> {
            softly.assertThat(card.averageActivePurposes().read())
                    .as("Average active purposes per e-service uses Italian decimal formatting")
                    .isEqualTo("3,2");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:236 softly.assertThat(card.viewReceivedPurposesButton().read())", () -> {
            softly.assertThat(card.viewReceivedPurposesButton().read())
                    .as("Action to access received purposes is displayed")
                    .isEqualTo("Vai alle finalità ricevute");
        });
    }

    private void assertEServiceSaturation(ProducerDashboardPage page, SoftAssertions softly) {
        DashboardChecks.check("WebProducerDashboardContractTest:242 softly.assertThat(page.saturationHeading().read())", () -> {
            softly.assertThat(page.saturationHeading().read())
                    .as("E-service saturation section heading is displayed")
                    .isEqualTo("Consumi previsti della soglia totale per e-service");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:246 softly.assertThat(normalizeText(page.saturationDescription().read()))", () -> {
            softly.assertThat(normalizeText(page.saturationDescription().read()))
                    .as("Saturation description explains the version ordering")
                    .isEqualTo("Vedi le versioni dei tuoi e-service ordinate per i consumi previsti "
                            + "della soglia totale di chiamate API.");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:251 softly.assertThat(page.viewAllEServicesButton().read())", () -> {
            softly.assertThat(page.viewAllEServicesButton().read())
                    .as("Action to access the complete saturation list is displayed")
                    .isEqualTo("Vai a tutti i consumi previsti");
        });

        var table = page.saturationTable();
        if (!awaitPopulatedTable(table, softly, "Saturation")) {
            return;
        }

        DashboardChecks.check("WebProducerDashboardContractTest:260 softly.assertThat(readHeaders(table))", () -> {
            softly.assertThat(readHeaders(table))
                    .as("Saturation table displays the expected columns in order")
                    .containsExactly("Nome e-service e versione", "Finalità", "Percentuale soglia totale",
                            "Chiamate approvate/totale disponibile", "Chiamate da approvare");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:265 softly.assertThat(table.getTotalRows())", () -> {
            softly.assertThat(table.getTotalRows())
                    .as("Saturation preview displays five e-service versions")
                    .isEqualTo(5);
        });

        DashboardChecks.check("WebProducerDashboardContractTest:269 softly.assertThat(readRows(table))", () -> {
            softly.assertThat(readRows(table))
                    .as("Saturation rows display version, purposes, percentage and daily calls in order")
                    .containsExactly(
                            List.of("Anagrafe VERSIONE 3", "12", "120%", "600/500", "80"),
                            List.of("Tributi VERSIONE 2", "8", "95%", "475/500", "35"),
                            List.of("Catasto VERSIONE 3", "6", "80%", "400/500", "20"),
                            List.of("Protocollo VERSIONE 4", "4", "50%", "250/500", "0"),
                            List.of("Pagamenti VERSIONE 1", "3", "25%", "125/500", "0"));
        });

        DashboardChecks.check("WebProducerDashboardContractTest:278 softly.assertThat(page.saturationIndicators())", () -> {
            softly.assertThat(page.saturationIndicators())
                    .as("Every saturation row includes a graphical indicator")
                    .hasSize(5)
                    .allMatch(indicator -> indicator.chart().exists());
        });

        DashboardChecks.check("WebProducerDashboardContractTest:283 softly.assertThat(page.eserviceDetailButtons())", () -> {
            softly.assertThat(page.eserviceDetailButtons())
                    .as("Every saturation row provides a detail action")
                    .hasSize(5);
        });

        DashboardChecks.check("WebProducerDashboardContractTest:287 softly.assertThat(page.saturationEmptyState().exists())", () -> {
            softly.assertThat(page.saturationEmptyState().exists())
                    .as("Empty state is hidden when saturation data exists")
                    .isFalse();
        });
    }

    private void assertArchivingEServices(ProducerDashboardPage page, SoftAssertions softly) {
        DashboardChecks.check("WebProducerDashboardContractTest:293 softly.assertThat(page.archivingHeading().read())", () -> {
            softly.assertThat(page.archivingHeading().read())
                    .as("Archiving section heading is displayed")
                    .isEqualTo("In fase di archiviazione");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:297 softly.assertThat(normalizeText(page.archivingDescription().read()))", () -> {
            softly.assertThat(normalizeText(page.archivingDescription().read()))
                    .as("Archiving description explains which e-services and versions are listed")
                    .isEqualTo("Vedi le versioni o gli e-service che stanno per essere archiviati "
                            + "e quanti fruitori ci sono.");
        });

        var table = page.archivingTable();
        if (!awaitPopulatedTable(table, softly, "Archiving")) {
            return;
        }

        DashboardChecks.check("WebProducerDashboardContractTest:307 softly.assertThat(readHeaders(table))", () -> {
            softly.assertThat(readHeaders(table))
                    .as("Archiving table displays the expected columns in order")
                    .containsExactly("Nome e-service", "Versione", "Fruitori", "Data di archiviazione");
        });

        DashboardChecks.check("WebProducerDashboardContractTest:311 softly.assertThat(table.getTotalRows())", () -> {
            softly.assertThat(table.getTotalRows())
                    .as("Archiving table displays all five entries")
                    .isEqualTo(5);
        });

        DashboardChecks.check("WebProducerDashboardContractTest:315 softly.assertThat(readRows(table))", () -> {
            softly.assertThat(readRows(table))
                    .as("Archiving rows distinguish whole e-services and versions, with dates and countdowns")
                    .containsExactly(
                            List.of("Catasto", "Tutte le versioni", "6", archivingDate(9)),
                            List.of("Tributi", "2", "5", archivingDate(15)),
                            List.of("Toponomastica", "1", "2", archivingDate(30)),
                            List.of("Edilizia", "Tutte le versioni", "3", archivingDate(45)),
                            List.of("Archivio", "2", "4", archivingDate(62)));
        });

        DashboardChecks.check("WebProducerDashboardContractTest:324 softly.assertThat(page.archivingDetailButtons())", () -> {
            softly.assertThat(page.archivingDetailButtons())
                    .as("Every archiving row provides a detail action")
                    .hasSize(5);
        });

        DashboardChecks.check("WebProducerDashboardContractTest:328 softly.assertThat(page.archivingEmptyState().exists())", () -> {
            softly.assertThat(page.archivingEmptyState().exists())
                    .as("Empty state is hidden when archiving data exists")
                    .isFalse();
        });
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
            if (!DashboardChecks.isObservationFailure(failure)) throw failure;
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
        return DashboardChecks.requireText(value).replace('\u00a0', ' ')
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
