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
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import it.pagopa.interop.web.eservice.infrastructure.page.ProducerEServiceDetailPage;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerAgreementDetailsPage;
import it.pagopa.interop.web.agreement.infrastructure.page.ProducerAgreementListPage;
import it.pagopa.interop.web.purpose.infrastructure.page.ProducerPurposeDetailPage;
import it.pagopa.interop.web.purpose.infrastructure.page.ProducerPurposeListPage;
import java.net.URI;
import static it.pagopa.interop.suite.contract.mock.producer_dashboard.DashboardFlowMock.ARCHIVING_AGREEMENT_ID;
import static it.pagopa.interop.suite.contract.mock.producer_dashboard.DashboardFlowMock.PURPOSE_ID;

@DisplayName("Dashboard erogatore - Navigazione dei dettagli")
@Description("""
        L’erogatore deve raggiungere le pagine di approfondimento conservando identità, versione e origine di navigazione.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardDetailNavigationContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardFlowMock.ConsumersToDetailMock.class)
    @DisplayName("Accesso al dettaglio del fruitore selezionato")
    @Description("""
            Dall'elenco dei fruitori l'erogatore apre il dettaglio di un ente e consulta
            soltanto gli e-service di quell'ente, mantenendo il percorso della panoramica.
            """)
    Stream<DynamicTest> navigateToConsumerDetail() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerListPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso al dettaglio del fruitore selezionato",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            page.consumerDetailButtons().get(0).click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerDashboardConsumerDetailPage.class);
                            destination.assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getPath()).endsWith("/erogazione/panoramica/fruitori/" + CONSUMER_ID);
                            assertThat(awaitLabel(destination.totalEServicesValue(), "25")).isEqualTo("25");
                            assertThat(destination.pageTitle().read()).isEqualTo("Comune di Milano");
                            assertThat(destination.breadcrumbs().getPath()).contains("Erogazione/Panoramica");
                            assertThat(destination.breadcrumbs().links()).anyMatch(link -> link.getHref().contains("/erogazione/panoramica/fruitori"));
                            destination.breadcrumbs().links().stream()
                                    .filter(link -> URI.create(link.getHref()).getPath().endsWith("/erogazione/panoramica/fruitori"))
                                    .findFirst().orElseThrow().click();
                            var origin = browser.bind(ProducerDashboardConsumerListPage.class);
                            origin.assertLoaded();
                            assertThat(awaitLabel(origin.totalConsumersValue(), "24")).isEqualTo("24");
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ConsumerDetailToPurposesMock.class)
    @DisplayName("Accesso ai consumi dell’e-service fruito")
    @Description("""
            Dal dettaglio di un fruitore si apre il riepilogo dei consumi e delle finalità della versione
            selezionata, preservando il fruitore, l'e-service, il descriptor e l'origine dalla panoramica.
            """)
    Stream<DynamicTest> navigateToConsumerEService() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerDetailPage.class, CONSUMER_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso ai consumi dell’e-service fruito",
                        page -> {
                            awaitRows(page.eservicesTable(), 10, "Anagrafe");
                            page.eserviceDetailLinks().get(0).click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerDashboardConsumerEServiceDetailPage.class);
                            destination.assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getPath()).endsWith(
                                    "/erogazione/panoramica/fruitori/" + CONSUMER_ID + "/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID);
                            awaitRows(destination.purposesTable(), 10, "Consultazione anagrafica");
                            assertThat(destination.eserviceTitle().read()).contains("Anagrafe", "3");
                            assertThat(destination.consumerName().read()).isEqualTo("Comune di Milano");
                            assertThat(destination.breadcrumbs().getPath()).contains("Erogazione/Panoramica", "Comune di Milano");
                            assertThat(destination.breadcrumbs().links()).anyMatch(link -> link.getHref().contains("/erogazione/panoramica/fruitori/" + CONSUMER_ID));
                            destination.breadcrumbs().links().stream()
                                    .filter(link -> URI.create(link.getHref()).getPath().endsWith("/erogazione/panoramica/fruitori/" + CONSUMER_ID))
                                    .findFirst().orElseThrow().click();
                            var origin = browser.bind(ProducerDashboardConsumerDetailPage.class);
                            origin.assertLoaded();
                            assertThat(awaitLabel(origin.totalEServicesValue(), "25")).isEqualTo("25");
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.SaturationToMonitoringMock.class)
    @DisplayName("Accesso al monitoraggio dalla lista completa")
    @Description("""
            Selezionando una versione nella lista completa di saturazione, si raggiunge la tab Monitoraggio
            con l'e-service e il descriptor della riga scelta, senza aprire una versione diversa.
            """)
    Stream<DynamicTest> navigateFromCompleteSaturation() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerSaturationRatePage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso al monitoraggio dalla lista completa",
                        page -> {
                            awaitRows(page.eservicesTable(), 10, "Servizio 20");
                            page.sortingMenu().click();
                            page.sortingMenu()
                                    .find("Percentuale (decrescente)")
                                    .orElseThrow()
                                    .click();

                            awaitRows(page.eservicesTable(), 10, "Anagrafe");
                            page.eserviceDetailButtons().get(0).click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerEServiceMonitoringPage.class);
                            destination.assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getPath()).endsWith("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID);
                            assertThat(destination.monitoringTab().isActive()).isTrue();
                            assertThat(awaitLabel(destination.totalConsumptionCard().consumptionPercentage(), "120%")).isEqualTo("120%");
                        })));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.class)
    @DisplayName("Apertura della tab Monitoraggio dalla gestione dell’e-service")
    @Description("""
            Dalla pagina di gestione di una versione l'erogatore apre la tab Monitoraggio.
            I dati visualizzati corrispondono alla versione già selezionata.
            """)
    Stream<DynamicTest> openMonitoringTab() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Apertura della tab Monitoraggio dalla gestione dell’e-service",
                        (page, browser) -> {
                            var monitoring = browser.bind(ProducerEServiceMonitoringPage.class);
                            assertThat(monitoring.monitoringTab().exists()).isTrue();
                            assertThat(monitoring.monitoringTab().isActive()).isFalse();
                            monitoring.monitoringTab().click();
                        },
                        (page, browser) -> {
                            var monitoring = browser.bind(ProducerEServiceMonitoringPage.class);
                            monitoring.assertLoaded();
                            assertThat(awaitLabel(monitoring.totalConsumptionCard().consumptionPercentage(), "120%")).isEqualTo("120%");
                            assertThat(URI.create(browser.getLocation().getUrl()).getPath()).endsWith("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID);
                        })));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.FullSaturationMock.class)
    @DisplayName("Accesso a tutti i consumi previsti per fruitore")
    @Description("""
            Dall'anteprima del monitoraggio si raggiunge la lista completa di saturazione,
            con il riepilogo delle quote della stessa versione e i risultati della prima pagina.
            """)
    Stream<DynamicTest> navigateToFullConsumerSaturation() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso a tutti i consumi previsti per fruitore",
                        page -> {
                            awaitRows(page.consumerSaturationTable(), 5, "Comune di Milano");
                            page.viewAllConsumersButton().click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerEServiceMonitoringSaturationPage.class);
                            destination.assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getPath()).endsWith("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID + "/monitoraggio/consumi-previsti");
                            awaitRows(destination.consumersTable(), 10, "Ente 24");
                            assertThat(destination.versionValue().read()).contains("Anagrafe", "3");
                            assertThat(normalize(destination.customThresholdsValue().read())).contains("1/25");
                            destination.breadcrumbs().links().stream()
                                    .filter(link -> URI.create(link.getHref()).getPath().endsWith("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID))
                                    .findFirst().orElseThrow().click();
                            var origin = browser.bind(ProducerEServiceMonitoringPage.class);
                            origin.assertLoaded();
                            assertThat(origin.monitoringTab().isActive()).isTrue();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.MonitoringToPurposesMock.class)
    @DisplayName("Accesso alle finalità del fruitore dalla anteprima")
    @Description("""
            Selezionando un fruitore nella tabella dei consumi, si raggiunge il dettaglio delle sue finalità
            per la stessa versione, mantenendo il percorso di provenienza dal monitoraggio.
            """)
    Stream<DynamicTest> navigateToPurposesFromPreview() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso alle finalità del fruitore dalla anteprima",
                        page -> {
                            awaitRows(page.consumerSaturationTable(), 5, "Comune di Milano");
                            page.consumerDetailButtons().get(0).click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerMonitoringConsumerEServiceDetailPage.class);
                            destination.assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getPath()).endsWith("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID + "/monitoraggio/fruitori/" + CONSUMER_ID);
                            awaitRows(destination.purposesTable(), 10, "Consultazione anagrafica");
                            assertThat(destination.consumerTitle().read()).isEqualTo("Comune di Milano");
                            assertThat(destination.eserviceNameAndVersion().read()).contains("Anagrafe", "3");
                            assertThat(destination.breadcrumbs().getPath()).contains("Erogazione").doesNotContain("Panoramica");
                            assertThat(destination.breadcrumbs().links()).anyMatch(link -> link.getHref().contains("/erogazione/e-service"));
                            destination.breadcrumbs().links().stream()
                                    .filter(link -> URI.create(link.getHref()).getPath().endsWith("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID))
                                    .findFirst().orElseThrow().click();
                            var origin = browser.bind(ProducerEServiceMonitoringPage.class);
                            origin.assertLoaded();
                            assertThat(origin.monitoringTab().isActive()).isTrue();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.MonitoringSaturationToPurposesMock.class)
    @DisplayName("Accesso alle finalità del fruitore dalla lista completa")
    @Description("""
            Selezionando un fruitore nella tabella dei consumi, si raggiunge il dettaglio delle sue finalità
            per la stessa versione, mantenendo il percorso di provenienza dal monitoraggio.
            """)
    Stream<DynamicTest> navigateToPurposesFromFullList() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringSaturationPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso alle finalità del fruitore dalla lista completa",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Ente 24");
                            page.sortingMenu().click();
                            page.sortingMenu().find("Percentuale (decrescente)").orElseThrow().click();
                            awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            page.consumerDetailButtons().get(0).click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerMonitoringConsumerEServiceDetailPage.class);
                            destination.assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getPath()).endsWith("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID + "/monitoraggio/fruitori/" + CONSUMER_ID);
                            awaitRows(destination.purposesTable(), 10, "Consultazione anagrafica");
                            assertThat(destination.consumerTitle().read()).isEqualTo("Comune di Milano");
                            assertThat(destination.eserviceNameAndVersion().read()).contains("Anagrafe", "3");
                            assertThat(destination.breadcrumbs().getPath()).contains("Erogazione").doesNotContain("Panoramica");
                            assertThat(destination.breadcrumbs().links()).anyMatch(link -> link.getHref().contains("/erogazione/e-service"));
                        })));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.PendingAgreementsMock.class)
    @DisplayName("Accesso alle richieste in attesa dell’e-service")
    @Description("""
            Dal monitoraggio l'erogatore accede alle richieste di fruizione pendenti con i filtri
            sull'e-service selezionato e sullo stato in attesa di approvazione.
            """)
    Stream<DynamicTest> navigateToMonitoringPendingAgreements() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso alle richieste in attesa dell’e-service",
                        page -> {
                            awaitLabel(page.pendingAgreementsCard().pendingAgreements(), "7");
                            page.pendingAgreementsCard().viewPendingAgreementsButton().click();
                        },
                        (page, browser) -> {
                            browser.bind(ProducerAgreementListPage.class).assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getQuery()).contains("eservicesIds", ESERVICE_ID, "PENDING");
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.MonitoringToArchivingMock.class)
    @DisplayName("Accesso ai fruitori della versione in archiviazione")
    @Description("""
            Dalla tabella delle versioni in archiviazione si apre la lista dei fruitori della versione
            selezionata, con intestazione e data di archiviazione coerenti.
            """)
    Stream<DynamicTest> navigateToArchivingConsumers() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso ai fruitori della versione in archiviazione",
                        page -> {
                            awaitRows(page.archivingTable(), 2, "2");
                            page.archivingDetailButtons().get(0).click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class);
                            destination.assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getPath()).endsWith("/erogazione/e-service/" + ESERVICE_ID + "/" + PREVIOUS_DESCRIPTOR_ID + "/monitoraggio/versioni-in-archiviazione");
                            awaitRows(destination.consumersTable(), 10, "Comune di Milano");
                            assertThat(destination.versionValue().read()).contains("2");
                            assertThat(destination.countdown().read()).contains("tra 15 giorni");
                            destination.breadcrumbs().links().stream()
                                    .filter(link -> URI.create(link.getHref()).getPath().endsWith(
                                            "/erogazione/e-service/" + ESERVICE_ID + "/" + PREVIOUS_DESCRIPTOR_ID))
                                    .findFirst().orElseThrow().click();
                            var origin = browser.bind(ProducerEServiceMonitoringPage.class);
                            origin.assertLoaded();
                            assertThat(awaitLabel(origin.totalConsumptionCard().consumptionPercentage(), "50%")).isEqualTo("50%");
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ArchivingToAgreementMock.class)
    @DisplayName("Accesso alla richiesta di fruizione della versione in archiviazione")
    @Description("""
            Selezionando un fruitore della versione in archiviazione, si raggiunge la richiesta di fruizione
            associata a quella riga, con il suo identificativo e i suoi dati.
            """)
    Stream<DynamicTest> navigateToArchivingAgreement() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso alla richiesta di fruizione della versione in archiviazione",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano");
                            page.agreementDetailButtons().get(0).click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerAgreementDetailsPage.class);
                            destination.assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getPath()).endsWith("/erogazione/richieste/" + ARCHIVING_AGREEMENT_ID);
                            assertThat(destination.statusChip().text().read()).containsIgnoringCase("attivo");
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.PurposesToDetailMock.class)
    @DisplayName("Accesso al dettaglio della finalità selezionata")
    @Description("""
            Dal dettaglio del fruitore si apre la specifica finalità scelta, preservandone
            l'identificativo e visualizzandone il titolo nella pagina di gestione.
            """)
    Stream<DynamicTest> navigateToPurpose() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso al dettaglio della finalità selezionata",
                        page -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica");
                            page.purposeDetailLinks().get(0).click();
                        },
                        (page, browser) -> {
                            var destination = browser.bind(ProducerPurposeDetailPage.class);
                            destination.assertLoaded();
                            assertThat(URI.create(browser.getLocation().getUrl()).getPath()).endsWith("/erogazione/finalita/" + PURPOSE_ID);
                            assertThat(destination.pageTitle().read()).isEqualTo("Consultazione anagrafica");
                        })));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.MonitoringSaturationRenderMock.class)
    @DisplayName("Modifica della soglia per fruitore")
    @Description("""
            L'erogatore autorizzato può aprire l'azione di modifica della quota dalla lista dei consumi.
            Il modulo è inizializzato con il valore corrente del descriptor selezionato.
            """)
    Stream<DynamicTest> openPerConsumerThresholdEditor() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringSaturationPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Modifica della soglia per fruitore",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Ente 24");
                            page.modifyPerConsumerThresholdButton().click();
                        },
                        page -> {
                            var drawer = page.thresholdEditorDrawer();
                            PollingUtils.pollUntil(() -> drawer.dailyCallsPerConsumerInput().exists(), Boolean.TRUE::equals,
                                    "Il modulo di modifica della soglia non è disponibile");
                            assertThat(drawer.dailyCallsPerConsumerInput().read()).isEqualTo("100");
                            assertThat(drawer.saveButton().exists()).isTrue();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.MonitoringSaturationRenderMock.class)
    @DisplayName("Modifica della soglia totale")
    @Description("""
            L'erogatore autorizzato può aprire l'azione di modifica della quota dalla lista dei consumi.
            Il modulo è inizializzato con il valore corrente del descriptor selezionato.
            """)
    Stream<DynamicTest> openTotalThresholdEditor() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringSaturationPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Modifica della soglia totale",
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Ente 24");
                            page.modifyTotalThresholdButton().click();
                        },
                        page -> {
                            var drawer = page.thresholdEditorDrawer();
                            PollingUtils.pollUntil(() -> drawer.dailyCallsTotalInput().exists(), Boolean.TRUE::equals,
                                    "Il modulo di modifica della soglia non è disponibile");
                            assertThat(drawer.dailyCallsTotalInput().read()).isEqualTo("650");
                            assertThat(drawer.saveButton().exists()).isTrue();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.VersionMonitoringMock.class)
    @DisplayName("Aggiornamento del monitoraggio al cambio versione")
    @Description("""
            Selezionando un'altra versione dell'e-service, vengono richieste le metriche e la saturazione
             del nuovo descriptor; i dati della versione precedente non devono essere mantenuti.
            """)
    Stream<DynamicTest> changeMonitoringVersion() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Aggiornamento del monitoraggio al cambio versione",
                        page -> {
                            awaitRows(page.consumerSaturationTable(), 5, "Comune di Milano");
                            awaitLabel(page.totalConsumptionCard().consumptionPercentage(), "120%");
                            page.changeVersionButton().click();
                            PollingUtils.pollUntil(() -> page.versionDialogLinks().stream()
                                            .anyMatch(link -> "Versione 2".equals(link.read())),
                                    Boolean.TRUE::equals, "La versione 2 non compare nel dialog Stato versioni");
                            page.versionDialogLinks().stream().filter(link -> "Versione 2".equals(link.read()))
                                    .findFirst().orElseThrow().click();
                        },
                        (page, browser) -> {
                            String target = "/erogazione/e-service/" + ESERVICE_ID + "/" + PREVIOUS_DESCRIPTOR_ID;
                            PollingUtils.pollUntil(() -> URI.create(browser.getLocation().getUrl()).getPath(),
                                    path -> path.endsWith(target), "Il dialog non ha aperto il descriptor 2");
                            PollingUtils.pollUntil(() -> String.valueOf(page.changeVersionButton().read()).strip(),
                                    "2"::equals, "Il dettaglio non mostra la versione 2");
                            assertThat(page.monitoringTab().isActive())
                                    .as("Il cambio versione deve preservare la tab Monitoraggio").isTrue();
                            assertThat(awaitLabel(page.totalConsumptionCard().consumptionPercentage(), "50%")).isEqualTo("50%");
                            assertThat(normalize(page.totalConsumptionCard().approvedCallsOverTotal().read())).isEqualTo("400/800");
                            assertThat(awaitLabel(page.pendingPurposesCard().newPurposesAwaitingApproval(), "2")).isEqualTo("2");
                            assertThat(awaitLabel(page.pendingQuotaChangesCard().pendingQuotaChanges(), "1")).isEqualTo("1");
                            assertThat(awaitLabel(page.pendingAgreementsCard().pendingAgreements(), "2")).isEqualTo("2");
                            assertThat(awaitRows(page.consumerSaturationTable(), 2, "Versione precedente A")).hasSize(2);
                            assertThat(rows(page.consumerSaturationTable()).stream().map(row -> row.get(0))).doesNotContain("Comune di Milano");
                            assertThat(awaitRows(page.archivingTable(), 2, "2")).hasSize(2);
                        })));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.PendingPurposeRequestsMock.class)
    @DisplayName("Accesso alle nuove finalità da approvare")
    @Description("""
            Dal monitoraggio l’erogatore raggiunge le finalità ricevute filtrate per l’e-service selezionato e lo stato in attesa di approvazione.
            """)
    Stream<DynamicTest> navigateToNewPurposes() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso alle nuove finalità da approvare",
                        page -> {
                            PollingUtils.pollUntil(() -> page.pendingPurposesCard().newPurposesAwaitingApproval().exists(), Boolean.TRUE::equals,
                                    "Il contatore delle richieste non è disponibile");
                            assertThat(page.pendingPurposesCard().viewPendingPurposesButton().isDisabled()).isFalse();
                            page.pendingPurposesCard().viewPendingPurposesButton().click();
                        },
                        (page, browser) -> {
                            browser.bind(ProducerPurposeListPage.class).assertLoaded();
                            var url = URI.create(browser.getLocation().getUrl());
                            assertThat(url.getPath()).endsWith("/erogazione/finalita");
                            assertThat(url.getQuery()).contains(ESERVICE_ID, "WAITING_FOR_APPROVAL");
                            assertThat(browser.mockRequestCount("monitoring-pending-purposes")).isPositive();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.PendingPurposeRequestsMock.class)
    @DisplayName("Accesso alle richieste di cambio stima")
    @Description("""
            Dal monitoraggio l’erogatore raggiunge le finalità ricevute filtrate per l’e-service selezionato e lo stato in attesa di approvazione.
            """)
    Stream<DynamicTest> navigateToQuotaChanges() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso alle richieste di cambio stima",
                        page -> {
                            PollingUtils.pollUntil(() -> page.pendingQuotaChangesCard().pendingQuotaChanges().exists(), Boolean.TRUE::equals,
                                    "Il contatore delle richieste non è disponibile");
                            assertThat(page.pendingQuotaChangesCard().viewPendingQuotaChangesButton().isDisabled()).isFalse();
                            page.pendingQuotaChangesCard().viewPendingQuotaChangesButton().click();
                        },
                        (page, browser) -> {
                            browser.bind(ProducerPurposeListPage.class).assertLoaded();
                            var url = URI.create(browser.getLocation().getUrl());
                            assertThat(url.getPath()).endsWith("/erogazione/finalita");
                            assertThat(url.getQuery()).contains(ESERVICE_ID, "WAITING_FOR_APPROVAL");
                            assertThat(browser.mockRequestCount("monitoring-pending-purposes")).isPositive();
                        })));
    }

    private static String normalize(String value) {
        return value.replace('\u00a0', ' ').replace('\u202f', ' ')
                .replaceAll("\\s+", " ").replaceAll("\\s*/\\s*", "/").strip();
    }

    private static List<List<String>> rows(Table table) {
        return table.exists() ? table.readCurrentRows().stream()
                .map(row -> row.stream().map(WebProducerDashboardDetailNavigationContractTest::normalize).filter(cell -> !cell.isBlank()).toList())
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
