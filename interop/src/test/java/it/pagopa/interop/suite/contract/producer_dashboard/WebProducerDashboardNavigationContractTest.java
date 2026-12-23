package it.pagopa.interop.suite.contract.producer_dashboard;

import it.pagopa.infrastructure.contract.Description;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.mocking.ApiMock;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.suite.contract.mock.producer_dashboard.DashboardNavigationMock;
import it.pagopa.interop.suite.contract.mock.producer_dashboard.PopulatedDashboardMock;
import it.pagopa.interop.web.agreement.infrastructure.page.ProducerAgreementListPage;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerEServiceListPage;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerPurposesListPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerDashboardConsumerListPage;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerDashboardPage;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerEServiceMonitoringPage;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerSaturationRatePage;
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
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@DisplayName("Panoramica erogatore - Navigazione")
@Description("""
        Come erogatore, voglio raggiungere dalla panoramica le pagine di gestione
        e approfondimento, affinché possa intervenire sulle richieste e consultare
        i dettagli degli e-service nel contesto corretto e con i filtri previsti.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardNavigationContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardNavigationMock.EServicesMock.class)
    @DisplayName("Accesso ai propri e-service")
    @Description("""
            Dalla card dello stato degli e-service, l'erogatore accede alla pagina
            di gestione dei propri e-service.
            """)
    Stream<DynamicTest> navigateToEServices() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "L'erogatore accede all'elenco dei propri e-service",
                        page -> {
                            awaitDashboardTables(page);
                            page.eservicesCard().viewEServicesButton().click();
                        },
                        (page, browser) -> {
                            browser.bind(ProducerEServiceListPage.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardNavigationMock.PendingAgreementsMock.class)
    @DisplayName("Accesso alle richieste da approvare")
    @Description("""
            Dalla card delle richieste in attesa, l'erogatore accede alle richieste ricevute
            con il filtro sullo stato in attesa di approvazione.
            """)
    Stream<DynamicTest> navigateToPendingAgreements() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "L'erogatore consulta le richieste ricevute filtrate per stato in attesa",
                        page -> {
                            awaitDashboardTables(page);
                            page.pendingAgreementsCard().viewPendingAgreementsButton().click();
                        },
                        (page, browser) -> {
                            browser.bind(ProducerAgreementListPage.class).assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getQuery()).contains("PENDING");
                        })));
    }

    @TestFactory
    @ApiMock(DashboardNavigationMock.PendingPurposesMock.class)
    @DisplayName("Accesso alle finalità da approvare")
    @Description("""
            Dalla card delle finalità in attesa, l'erogatore accede alle finalità ricevute
            con il filtro sullo stato in attesa di approvazione.
            """)
    Stream<DynamicTest> navigateToPendingPurposes() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "L'erogatore consulta le finalità ricevute filtrate per stato in attesa",
                        page -> {
                            awaitDashboardTables(page);
                            page.pendingPurposesCard().viewPendingPurposesButton().click();
                        },
                        (page, browser) -> {
                            browser.bind(ProducerPurposesListPage.class).assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getQuery()).contains("WAITING_FOR_APPROVAL");
                        })));
    }

    @TestFactory
    @ApiMock(DashboardNavigationMock.PendingAgreementCountMock.class)
    @DisplayName("P2 - Coerenza del contatore con la lista delle richieste")
    @Description("PIN-11823: con 17 richieste pendenti e 10 risultati per pagina, il totale della lista coincide con il contatore letto sulla panoramica.")
    Stream<DynamicTest> comparePendingAgreementCount() {
        var cardCount = new AtomicReference<String>();
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "P2 - Contatore e totale delle richieste ricevute",
                        page -> {
                            awaitDashboardTables(page);
                            cardCount.set(page.pendingAgreementsCard().pendingAgreements().read());
                            page.pendingAgreementsCard().viewPendingAgreementsButton().click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerAgreementListPage.class);
                            destination.assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getQuery())
                                    .contains("states=PENDING");
                            var total = awaitResultsCount(destination.resultsCount());
                            assertSoftly(softly -> {
                                softly.assertThat(cardCount.get()).as("P2 card value").isEqualTo("17");
                                softly.assertThat(total).as("P2 list total").isEqualTo("17");
                                softly.assertThat(total).as("PIN-11823 - P2 card vs list").isEqualTo(cardCount.get());
                            });
                        })));
    }

    @TestFactory
    @ApiMock(DashboardNavigationMock.PendingPurposeCountMock.class)
    @DisplayName("P3 - Coerenza del contatore con la lista delle finalità")
    @Description("PIN-11823: con 12 finalità pendenti e 10 risultati per pagina, il totale della lista coincide con il contatore letto sulla panoramica.")
    Stream<DynamicTest> comparePendingPurposeCount() {
        var cardCount = new AtomicReference<String>();
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "P3 - Contatore e totale delle finalità ricevute",
                        page -> {
                            awaitDashboardTables(page);
                            cardCount.set(page.pendingPurposesCard().pendingPurposes().read());
                            page.pendingPurposesCard().viewPendingPurposesButton().click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerPurposesListPage.class);
                            destination.assertLoaded();
                            assertThat(destination.pageTitle().read()).isEqualTo("Finalità ricevute");
                            assertThat(URI.create(browser.getLocation().getUrl()).getQuery())
                                    .contains("states=WAITING_FOR_APPROVAL");
                            var total = awaitResultsCount(destination.resultsCount());
                            assertThat(browser.mockRequestCount("destination-purposes-count")
                                    + browser.mockRequestCount("destination-purposes-count-legacy-query"))
                                    .as("One of the two known destination requests was mocked")
                                    .isGreaterThan(0L);
                            assertSoftly(softly -> {
                                softly.assertThat(cardCount.get()).as("P3 card value").isEqualTo("12");
                                softly.assertThat(total).as("P3 list total").isEqualTo("12");
                                softly.assertThat(total).as("PIN-11823 - P3 card vs list").isEqualTo(cardCount.get());
                            });
                        })));
    }

    private static String awaitResultsCount(Label label) {
        var value = PollingUtils.pollUntil(() -> label.exists() ? label.read() : null,
                text -> text != null && text.strip().matches("[1-9][0-9]*\\s+risultat[oi]"),
                "Il totale della lista non è stato rappresentato dopo il caricamento");
        return value.strip().split("\\s+")[0];
    }

    @TestFactory
    @ApiMock(DashboardNavigationMock.ConsumersMock.class)
    @DisplayName("Accesso alla lista dei fruitori")
    @Description("""
            Dalla card dei fruitori, l'erogatore accede all'elenco completo degli enti fruitori,
            con i risultati restituiti dall'API della lista.
            """)
    Stream<DynamicTest> navigateToConsumers() {
        SoftAssertions softly = new SoftAssertions();
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(

                "L'erogatore accede alla lista dei fruitori dalla panoramica",
                        page -> {
                            awaitDashboardTables(page);
                            softly.assertThat(page.consumersCard().totalConsumers().read()).isEqualTo("24");
                            page.consumersCard().viewConsumersButton().click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerDashboardConsumerListPage.class);
                            destination.assertLoaded();
                            assertThat(PollingUtils.pollUntil(() -> destination.totalConsumersValue().read(),
                                    "24"::equals, "Consumers summary not loaded"))
                                    .as("Destination displays the total distinct consumers").isEqualTo("24");
                            softly.assertThat(destination.breadcrumbs().getPath()).contains("Erogazione/Panoramica");
                            destination.breadcrumbs().links().stream()
                                    .filter(link -> URI.create(link.getHref()).getPath().endsWith("/erogazione/panoramica"))
                                    .findFirst().orElseThrow().click();
                            browser.bind(ProducerDashboardPage.class).assertLoaded();
                            softly.assertAll();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardNavigationMock.ReceivedPurposesMock.class)
    @DisplayName("Accesso alle finalità ricevute")
    @Description("""
            Dalla card della media delle finalità, l'erogatore accede all'elenco
            delle finalità ricevute senza un filtro di stato preimpostato.
            """)
    Stream<DynamicTest> navigateToReceivedPurposes() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "L'erogatore consulta tutte le finalità ricevute",
                        page -> {
                            awaitDashboardTables(page);
                            page.averagePurposesCard().viewReceivedPurposesButton().click();
                        },
                        (page, browser) -> {
                            browser.bind(ProducerPurposesListPage.class).assertLoaded();
                            assertThat(java.util.Objects.toString(URI.create(browser.getLocation().getUrl()).getQuery(), "")).doesNotContain("states=");
                        })));
    }

    @TestFactory
    @ApiMock(DashboardNavigationMock.SaturationMock.class)
    @DisplayName("Accesso alla lista dei consumi previsti")
    @Description("""
            Dall'anteprima dei consumi previsti, l'erogatore accede alla lista completa
            delle versioni degli e-service ordinate per saturazione crescente.
            """)
    Stream<DynamicTest> navigateToSaturationRate() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(

                "L'erogatore consulta l'elenco completo dei consumi previsti",
                        page -> {
                            awaitDashboardTables(page);
                            page.viewAllEServicesButton().click();
                        },
                        (page, browser) -> assertSoftly(softly -> {
                            var destination = browser.bind(ProducerSaturationRatePage.class);
                            destination.assertLoaded();
                            assertThat(PollingUtils.pollUntil(() -> destination.totalVersionsValue().read(),
                                    "25"::equals, "Saturation summary not loaded"))
                                    .as("Destination displays the total e-service versions").isEqualTo("25");
                            softly.assertThat(destination.breadcrumbs().getPath()).contains("Erogazione/Panoramica");
                            destination.breadcrumbs().links().stream()
                                    .filter(link -> URI.create(link.getHref()).getPath().endsWith("/erogazione/panoramica"))
                                    .findFirst().orElseThrow().click();
                            browser.bind(ProducerDashboardPage.class).assertLoaded();
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardNavigationMock.MonitoringMock.class)
    @DisplayName("Accesso al monitoraggio della versione selezionata")
    @Description("""
            Selezionando una versione dall'anteprima dei consumi, si apre il dettaglio
            di quella versione con la tab Monitoraggio attiva.
            """)
    Stream<DynamicTest> navigateToMonitoring() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(

                "L'erogatore accede al monitoraggio di Anagrafe, versione 3",
                        page -> {
                            awaitDashboardTables(page);
                            page.eserviceDetailButton("Anagrafe", "3").click();
                        },
                        (page, browser) -> assertSoftly(softly -> {
                            var destination = browser.bind(ProducerEServiceMonitoringPage.class);
                            destination.assertLoaded();
                            var location = URI.create(browser.getLocation().getUrl());
                            softly.assertThat(location.getPath())
                                    .as("Selected e-service and descriptor are preserved in navigation")
                                    .endsWith("/erogazione/e-service/" + PopulatedDashboardMock.eserviceId("Anagrafe")
                                            + "/" + PopulatedDashboardMock.descriptorId("Anagrafe", "3"));
                            assertThat(destination.monitoringTab().isActive())
                                    .as("Monitoring tab is selected on arrival").isTrue();
                        }))));
    }

    @TestFactory
    @ApiMock(DashboardNavigationMock.ArchivingAgreementsMock.class)
    @DisplayName("Accesso alle richieste dell'e-service in archiviazione")
    @Description("""
            Dalla tabella di archiviazione, l'erogatore accede alle richieste ricevute
            filtrate per l'e-service selezionato.
            """)
    Stream<DynamicTest> navigateToArchivingAgreements() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "L'erogatore consulta le richieste di fruizione di Catasto in archiviazione",
                        page -> {
                            awaitDashboardTables(page);
                            page.archivingDetailButton("Catasto").click();
                        },
                        (page, browser) -> {
                            browser.bind(ProducerAgreementListPage.class).assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getQuery()).contains(PopulatedDashboardMock.eserviceId("Catasto").toString());
                        })));
    }

    private void awaitDashboardTables(ProducerDashboardPage page) {
        PollingUtils.pollUntil(() -> page.saturationTable().exists()
                        && page.saturationTable().getTotalRows() == 5
                        && page.archivingTable().exists() && page.archivingTable().getTotalRows() == 5
                        && !page.eserviceDetailButtons().isEmpty() && !page.archivingDetailButtons().isEmpty(),
                Boolean.TRUE::equals, "Dashboard tables are not loaded");
    }
}
