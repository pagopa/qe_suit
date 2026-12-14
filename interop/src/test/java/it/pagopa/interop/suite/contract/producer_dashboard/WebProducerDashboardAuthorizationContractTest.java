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

import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerEServiceListPage;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.DashboardMenuLink;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.DashboardReviewerCatalogPage;
import it.pagopa.interop.web.infrastructure.suit.component.UnauthorizedComponent;

@DisplayName("Dashboard erogatore - Autorizzazioni")
@Description("""
        I dati e le azioni della dashboard devono essere accessibili soltanto ai ruoli autorizzati, anche tramite navigazione diretta.
        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardAuthorizationContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(PopulatedDashboardMock.class)
    @DisplayName("Panoramica disponibile al viewer")
    @Description("""
            Un utente viewer dell'ente erogatore può consultare le metriche e gli approfondimenti
            consentiti dal suo ruolo, senza modificare i dati.
            """)
    Stream<DynamicTest> viewerCanReadOverview() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.VIEWER), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Panoramica disponibile al viewer",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica");
                        },
                        page -> {
                            assertThat(awaitLabel(page.pendingAgreementsCard().pendingAgreements(), "7")).isEqualTo("7");
                            assertThat(page.consumersCard().viewConsumersButton().exists()).isTrue();
                            assertThat(page.viewAllEServicesButton().exists()).isTrue();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.class)
    @DisplayName("Monitoraggio disponibile al viewer")
    @Description("""
            Il viewer può aprire direttamente la tab Monitoraggio di un e-service dell'ente
             e visualizzarne i consumi senza autorizzazioni di modifica.
            """)
    Stream<DynamicTest> viewerCanReadMonitoring() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.VIEWER), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Monitoraggio disponibile al viewer",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID);
                        },
                        page -> {
                            assertThat(page.monitoringTab().isActive()).isTrue();
                            assertThat(awaitLabel(page.totalConsumptionCard().consumptionPercentage(), "120%")).isEqualTo("120%");
                            assertThat(page.viewAllConsumersButton().exists()).isTrue();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.MonitoringSaturationRenderMock.class)
    @DisplayName("Azioni di modifica non disponibili al viewer")
    @Description("""
            Il viewer può consultare il dettaglio della saturazione dei fruitori,
            ma non può accedere alle azioni di modifica della soglia totale o per fruitore.
            """)
    Stream<DynamicTest> viewerCannotEditThresholds() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.VIEWER), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringSaturationPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Azioni di modifica non disponibili al viewer",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID + "/monitoraggio/consumi-previsti");
                        },
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Ente 24");
                            assertThat(page.modifyPerConsumerThresholdButton().exists()).isFalse();
                            assertThat(page.modifyTotalThresholdButton().exists()).isFalse();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("Accesso diretto negato: panoramica")
    @Description("""
            Il reviewer non è autorizzato ad accedere alla pagina di panoramica tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> reviewerCannotAccessOverview() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.REVIEWER), Tenant.PAGO_PA)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: panoramica",
                        (page, browser) -> {
                            browser.bind(ProducerDashboardPage.class).navigateTo();
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("Accesso diretto negato: monitoraggio")
    @Description("""
            Il reviewer non è autorizzato ad accedere alla pagina di monitoraggio tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> reviewerCannotAccessMonitoring() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.REVIEWER), Tenant.PAGO_PA)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: monitoraggio",
                        (page, browser) -> {
                            browser.bind(ProducerEServiceMonitoringPage.class).navigateTo(ESERVICE_ID, DESCRIPTOR_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("Accesso diretto negato: elenco fruitori")
    @Description("""
            Il reviewer non è autorizzato ad accedere alla pagina di elenco fruitori tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> reviewerCannotAccessConsumers() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.REVIEWER), Tenant.PAGO_PA)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: elenco fruitori",
                        (page, browser) -> {
                            browser.bind(ProducerDashboardConsumerListPage.class).navigateTo();
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("Accesso diretto negato: dettaglio fruitore")
    @Description("""
            Il reviewer non è autorizzato ad accedere alla pagina di dettaglio fruitore tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> reviewerCannotAccessConsumerDetail() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.REVIEWER), Tenant.PAGO_PA)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: dettaglio fruitore",
                        (page, browser) -> {
                            browser.bind(ProducerDashboardConsumerDetailPage.class).navigateTo(CONSUMER_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("Accesso diretto negato: saturazione degli e-service")
    @Description("""
            Il reviewer non è autorizzato ad accedere alla pagina di saturazione degli e-service tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> reviewerCannotAccessSaturation() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.REVIEWER), Tenant.PAGO_PA)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: saturazione degli e-service",
                        (page, browser) -> {
                            browser.bind(ProducerSaturationRatePage.class).navigateTo();
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("Accesso diretto negato: saturazione dei fruitori")
    @Description("""
            Il reviewer non è autorizzato ad accedere alla pagina di saturazione dei fruitori tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> reviewerCannotAccessMonitoringSaturation() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.REVIEWER), Tenant.PAGO_PA)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: saturazione dei fruitori",
                        (page, browser) -> {
                            browser.bind(ProducerEServiceMonitoringSaturationPage.class).navigateTo(ESERVICE_ID, DESCRIPTOR_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("Accesso diretto negato: fruitori in archiviazione")
    @Description("""
            Il reviewer non è autorizzato ad accedere alla pagina di fruitori in archiviazione tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> reviewerCannotAccessArchiving() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.REVIEWER), Tenant.PAGO_PA)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: fruitori in archiviazione",
                        (page, browser) -> {
                            browser.bind(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class).navigateTo(ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("Accesso diretto negato: finalità dal monitoraggio")
    @Description("""
            Il reviewer non è autorizzato ad accedere alla pagina di finalità dal monitoraggio tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> reviewerCannotAccessMonitoringPurposes() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.REVIEWER), Tenant.PAGO_PA)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: finalità dal monitoraggio",
                        (page, browser) -> {
                            browser.bind(ProducerMonitoringConsumerEServiceDetailPage.class).navigateTo(ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("Accesso diretto negato: finalità dalla panoramica")
    @Description("""
            Il reviewer non è autorizzato ad accedere alla pagina di finalità dalla panoramica tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> reviewerCannotAccessDashboardPurposes() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.REVIEWER), Tenant.PAGO_PA)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: finalità dalla panoramica",
                        (page, browser) -> {
                            browser.bind(ProducerDashboardConsumerEServiceDetailPage.class).navigateTo(CONSUMER_ID, ESERVICE_ID, DESCRIPTOR_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(PopulatedDashboardMock.class)
    @DisplayName("Consultazione panoramica con ruolo API")
    @Description("Un utente autorizzato dell'ente erogatore può consultare la panoramica e le relative metriche.")
    Stream<DynamicTest> apiCanReadOverview() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.API), Tenant.COMUNE_DI_POZZALLO)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Consultazione panoramica con ruolo API",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica");
                        },
                        (page, browser) -> {
                            assertThat(awaitLabel(page.pendingAgreementsCard().pendingAgreements(), "7")).isEqualTo("7");
                            assertThat(browser.bind(DashboardMenuLink.class).exists()).isTrue();
                        })));
    }


    @TestFactory
    @ApiMock(PopulatedDashboardMock.class)
    @DisplayName("Consultazione panoramica con ruolo API_SECURITY")
    @Description("Un utente autorizzato dell'ente erogatore può consultare la panoramica e le relative metriche.")
    Stream<DynamicTest> apiSecurityCanReadOverview() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.API_SECURITY), Tenant.COMUNE_DI_POZZALLO)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Consultazione panoramica con ruolo API_SECURITY",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica");
                        },
                        (page, browser) -> {
                            assertThat(awaitLabel(page.pendingAgreementsCard().pendingAgreements(), "7")).isEqualTo("7");
                            assertThat(browser.bind(DashboardMenuLink.class).exists()).isTrue();
                        })));
    }

    @TestFactory
    @ApiMock(PopulatedDashboardMock.class)
    @DisplayName("Consultazione panoramica con ruolo SUPPORT")
    @Description("Un utente autorizzato dell'ente erogatore può consultare la panoramica e le relative metriche.")
    Stream<DynamicTest> supportCanReadOverview() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.SUPPORT), Tenant.COMUNE_DI_POZZALLO)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Consultazione panoramica con ruolo SUPPORT",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica");
                        },
                        (page, browser) -> {
                            assertThat(awaitLabel(page.pendingAgreementsCard().pendingAgreements(), "7")).isEqualTo("7");
                            assertThat(browser.bind(DashboardMenuLink.class).exists()).isTrue();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumersRenderMock.class)
    @DisplayName("Consultazione diretta del dettaglio con ruolo viewer")
    @Description("Il viewer dell'ente erogatore accede direttamente al dettaglio e visualizza i dati restituiti dal servizio.")
    Stream<DynamicTest> viewerCanReadConsumers() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.VIEWER), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerListPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Consultazione diretta del dettaglio con ruolo viewer",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica/fruitori");
                        },
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano"); 
                        })));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ConsumerDetailRenderMock.class)
    @DisplayName("Consultazione diretta del dettaglio con ruolo viewer")
    @Description("Il viewer dell'ente erogatore accede direttamente al dettaglio e visualizza i dati restituiti dal servizio.")
    Stream<DynamicTest> viewerCanReadConsumerDetail() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.VIEWER), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerDetailPage.class, CONSUMER_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Consultazione diretta del dettaglio con ruolo viewer",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica/fruitori/" + CONSUMER_ID);
                        },
                        page -> {
                            awaitRows(page.eservicesTable(), 10, "Anagrafe"); 
                        })));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.SaturationRenderMock.class)
    @DisplayName("Consultazione diretta del dettaglio con ruolo viewer")
    @Description("Il viewer dell'ente erogatore accede direttamente al dettaglio e visualizza i dati restituiti dal servizio.")
    Stream<DynamicTest> viewerCanReadSaturation() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.VIEWER), Tenant.PAGO_PA)
                .on(ProducerSaturationRatePage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Consultazione diretta del dettaglio con ruolo viewer",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica/tasso-di-saturazione");
                        },
                        page -> {
                            awaitRows(page.eservicesTable(), 10, "Servizio 20"); 
                        })));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.ArchivingRenderMock.class)
    @DisplayName("Consultazione diretta del dettaglio con ruolo viewer")
    @Description("Il viewer dell'ente erogatore accede direttamente al dettaglio e visualizza i dati restituiti dal servizio.")
    Stream<DynamicTest> viewerCanReadArchiving() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.VIEWER), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class, ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Consultazione diretta del dettaglio con ruolo viewer",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/e-service/" + ESERVICE_ID + "/" + PREVIOUS_DESCRIPTOR_ID + "/monitoraggio/versioni-in-archiviazione");
                        },
                        page -> {
                            awaitRows(page.consumersTable(), 10, "Comune di Milano"); 
                        })));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesRenderMock.class)
    @DisplayName("Consultazione diretta del dettaglio con ruolo viewer")
    @Description("Il viewer dell'ente erogatore accede direttamente al dettaglio e visualizza i dati restituiti dal servizio.")
    Stream<DynamicTest> viewerCanReadMonitoringPurposes() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.VIEWER), Tenant.PAGO_PA)
                .on(ProducerMonitoringConsumerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Consultazione diretta del dettaglio con ruolo viewer",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID + "/monitoraggio/fruitori/" + CONSUMER_ID);
                        },
                        page -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica"); 
                        })));
    }

    @TestFactory
    @ApiMock(DashboardListsMock.PurposesRenderMock.class)
    @DisplayName("Consultazione diretta del dettaglio con ruolo viewer")
    @Description("Il viewer dell'ente erogatore accede direttamente al dettaglio e visualizza i dati restituiti dal servizio.")
    Stream<DynamicTest> viewerCanReadDashboardPurposes() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.VIEWER), Tenant.PAGO_PA)
                .on(ProducerDashboardConsumerEServiceDetailPage.class, CONSUMER_ID, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(Stream.of(new WebScenario<>(
                        "Consultazione diretta del dettaglio con ruolo viewer",
                        (page, browser) -> {
                            org.assertj.core.api.Assertions.assertThat(java.net.URI.create(browser.getLocation().getUrl()).getPath())
                                    .as("Dashboard route").isEqualTo("/erogazione/panoramica/fruitori/" + CONSUMER_ID + "/e-service/" + ESERVICE_ID + "/" + DESCRIPTOR_ID);
                        },
                        page -> {
                            awaitRows(page.purposesTable(), 10, "Consultazione anagrafica"); 
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("Voce Panoramica non disponibile al reviewer")
    @Description("Un reviewer non deve poter accedere alla panoramica dal menu di navigazione.")
    Stream<DynamicTest> reviewerCannotSeeOverviewMenu() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.PAGO_PA, UserRole.REVIEWER), Tenant.PAGO_PA)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Voce Panoramica non disponibile al reviewer",
                        page -> {},
                        (page, browser) -> {
                            assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                        })));
    }

    private static String normalize(String value) {
        if (value == null) return null;
        return value.replace('\u00a0', ' ').replace('\u202f', ' ')
                .replaceAll("\\s+", " ").replaceAll("\\s*/\\s*", "/").strip();
    }

    private static List<List<String>> rows(Table table) {
        return table.exists() ? table.readCurrentRows().stream()
                .map(row -> row.stream().map(WebProducerDashboardAuthorizationContractTest::normalize).filter(cell -> !cell.isBlank()).toList())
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
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("SECURITY - Accesso diretto negato: panoramica")
    @Description("""
            Il security non è autorizzato ad accedere alla pagina di panoramica tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> securityCannotAccessOverview() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.SECURITY), Tenant.COMUNE_DI_POZZALLO)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: panoramica",
                        (page, browser) -> {
                            browser.bind(ProducerDashboardPage.class).navigateTo();
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("SECURITY - Accesso diretto negato: monitoraggio")
    @Description("""
            Il security non è autorizzato ad accedere alla pagina di monitoraggio tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> securityCannotAccessMonitoring() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.SECURITY), Tenant.COMUNE_DI_POZZALLO)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: monitoraggio",
                        (page, browser) -> {
                            browser.bind(ProducerEServiceMonitoringPage.class).navigateTo(ESERVICE_ID, DESCRIPTOR_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("SECURITY - Accesso diretto negato: elenco fruitori")
    @Description("""
            Il security non è autorizzato ad accedere alla pagina di elenco fruitori tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> securityCannotAccessConsumers() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.SECURITY), Tenant.COMUNE_DI_POZZALLO)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: elenco fruitori",
                        (page, browser) -> {
                            browser.bind(ProducerDashboardConsumerListPage.class).navigateTo();
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("SECURITY - Accesso diretto negato: dettaglio fruitore")
    @Description("""
            Il security non è autorizzato ad accedere alla pagina di dettaglio fruitore tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> securityCannotAccessConsumerDetail() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.SECURITY), Tenant.COMUNE_DI_POZZALLO)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: dettaglio fruitore",
                        (page, browser) -> {
                            browser.bind(ProducerDashboardConsumerDetailPage.class).navigateTo(CONSUMER_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("SECURITY - Accesso diretto negato: saturazione degli e-service")
    @Description("""
            Il security non è autorizzato ad accedere alla pagina di saturazione degli e-service tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> securityCannotAccessSaturation() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.SECURITY), Tenant.COMUNE_DI_POZZALLO)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: saturazione degli e-service",
                        (page, browser) -> {
                            browser.bind(ProducerSaturationRatePage.class).navigateTo();
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("SECURITY - Accesso diretto negato: saturazione dei fruitori")
    @Description("""
            Il security non è autorizzato ad accedere alla pagina di saturazione dei fruitori tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> securityCannotAccessMonitoringSaturation() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.SECURITY), Tenant.COMUNE_DI_POZZALLO)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: saturazione dei fruitori",
                        (page, browser) -> {
                            browser.bind(ProducerEServiceMonitoringSaturationPage.class).navigateTo(ESERVICE_ID, DESCRIPTOR_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("SECURITY - Accesso diretto negato: fruitori in archiviazione")
    @Description("""
            Il security non è autorizzato ad accedere alla pagina di fruitori in archiviazione tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> securityCannotAccessArchiving() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.SECURITY), Tenant.COMUNE_DI_POZZALLO)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: fruitori in archiviazione",
                        (page, browser) -> {
                            browser.bind(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class).navigateTo(ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("SECURITY - Accesso diretto negato: finalità dal monitoraggio")
    @Description("""
            Il security non è autorizzato ad accedere alla pagina di finalità dal monitoraggio tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> securityCannotAccessMonitoringPurposes() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.SECURITY), Tenant.COMUNE_DI_POZZALLO)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: finalità dal monitoraggio",
                        (page, browser) -> {
                            browser.bind(ProducerMonitoringConsumerEServiceDetailPage.class).navigateTo(ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("SECURITY - Accesso diretto negato: finalità dalla panoramica")
    @Description("""
            Il security non è autorizzato ad accedere alla pagina di finalità dalla panoramica tramite URL.
            Il frontend deve impedire l'accesso e non inviare richieste ai servizi della dashboard.
            """)
    Stream<DynamicTest> securityCannotAccessDashboardPurposes() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.SECURITY), Tenant.COMUNE_DI_POZZALLO)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Accesso diretto negato: finalità dalla panoramica",
                        (page, browser) -> {
                            browser.bind(ProducerDashboardConsumerEServiceDetailPage.class).navigateTo(CONSUMER_ID, ESERVICE_ID, DESCRIPTOR_ID);
                        },
                        (page, browser) -> {
                            browser.bind(UnauthorizedComponent.class).assertLoaded();
                        })));
    }

    @TestFactory
    @ApiMock(DashboardFlowMock.ForbiddenDashboardMock.class)
    @DisplayName("SECURITY - Voce Panoramica non disponibile al security")
    @Description("Un security non deve poter accedere alla panoramica dal menu di navigazione.")
    Stream<DynamicTest> securityCannotSeeOverviewMenu() {
        return webContractValidator
                .as(User.getTenantUser(Tenant.COMUNE_DI_POZZALLO, UserRole.SECURITY), Tenant.COMUNE_DI_POZZALLO)
                .on(DashboardReviewerCatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Voce Panoramica non disponibile al security",
                        page -> {},
                        (page, browser) -> {
                            assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                        })));
    }
}
