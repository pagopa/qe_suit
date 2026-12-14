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

import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerEServiceListPage;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerEServiceDetailPage;
import it.pagopa.interop.web.infrastructure.suit.component.NotFoundComponent;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.DashboardMenuLink;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCatalogPage;
import it.pagopa.interop.web.infrastructure.suit.component.UnauthorizedComponent;

@DisplayName("Dashboard erogatore - Feature flag")
@Description("La configurazione del prodotto governa la visibilità e l'accesso alla panoramica e al monitoraggio.")
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardFeatureFlagContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "true")
    @ApiMock(PopulatedDashboardMock.class)
    @DisplayName("Panoramica disponibile con funzionalità attiva")
    @Description("Con la funzionalità attiva la voce Panoramica consente di raggiungere la pagina e consultare le metriche.")
    Stream<DynamicTest> enabledOverview() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(DashboardChecks.scenarios(ProducerDashboardPage.class, Stream.of(new WebScenario<>(
                        "Panoramica disponibile con funzionalità attiva",
                        page -> {},
                        (page, browser) -> {
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:67 assertThat(browser.bind(DashboardMenuLink.class).exists()).isTrue();", () -> {
                                assertThat(browser.bind(DashboardMenuLink.class).exists()).isTrue();
                            });
                            assertThat(PollingUtils.pollUntil(() -> page.pendingAgreementsCard().pendingAgreements().read(),
                                    "7"::equals, "Metriche non disponibili")).isEqualTo("7");
                        }))));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "true")
    @ApiMock(DashboardMonitoringMock.class)
    @DisplayName("Monitoraggio disponibile con funzionalità attiva")
    @Description("Con la funzionalità attiva la tab Monitoraggio è visibile e permette di consultare i consumi.")
    Stream<DynamicTest> enabledMonitoring() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringPage.class, Stream.of(new WebScenario<>(
                        "Monitoraggio disponibile con funzionalità attiva",
                        page -> {},
                        page -> {
                            assertThat(page.monitoringTab().isActive()).isTrue();
                            assertThat(PollingUtils.pollUntil(() -> page.totalConsumptionCard().consumptionPercentage().read(),
                                    "120%"::equals, "Consumi non disponibili")).isEqualTo("120%");
                        })), ESERVICE_ID, DESCRIPTOR_ID));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    @ApiMock(DashboardFlowMock.DisabledDashboardMock.class)
    @DisplayName("Voce Panoramica e tab Monitoraggio nascoste")
    @Description("Con la funzionalità disattivata il menu e la scheda e-service non mostrano le nuove azioni.")
    Stream<DynamicTest> disabledMenuAndTab() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Voce Panoramica e tab Monitoraggio nascoste",
                        page -> {},
                        (page, browser) -> {
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:105 assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();", () -> {
                                assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                            });
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:106 assertThat(browser.bind(ProducerEServiceMonitoringPage.class).monitoringTab().exists()).isFalse", () -> {
                                assertThat(browser.bind(ProducerEServiceMonitoringPage.class).monitoringTab().exists()).isFalse();
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    @ApiMock(DashboardFlowMock.DisabledDashboardMock.class)
    @DisplayName("Monitoraggio non accessibile tramite URL con funzionalità disattivata")
    @Description("La scheda e-service rimane consultabile, ma il parametro di navigazione non abilita la tab Monitoraggio.")
    Stream<DynamicTest> disabledMonitoringDirect() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceDetailPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceDetailPage.class, Stream.of(new WebScenario<>(
                        "Monitoraggio non accessibile tramite URL con funzionalità disattivata",
                        (page, browser) -> browser.bind(ProducerEServiceMonitoringPage.class).navigateTo(ESERVICE_ID, DESCRIPTOR_ID),
                        (page, browser) -> {
                            page.assertLoaded();
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:124 assertThat(browser.bind(ProducerEServiceMonitoringPage.class).monitoringTab().exists()).isFalse", () -> {
                                assertThat(browser.bind(ProducerEServiceMonitoringPage.class).monitoringTab().exists()).isFalse();
                            });
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:125 assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();", () -> {
                                assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    @ApiMock(DashboardFlowMock.DisabledDashboardMock.class)
    @DisplayName("Accesso diretto negato con funzionalità disattivata")
    @Description("Con la funzionalità disattivata la route della dashboard non è accessibile nemmeno tramite URL diretto.")
    Stream<DynamicTest> disabledOverviewDirect() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceListPage.class)
                .tests(DashboardChecks.scenarios(ProducerEServiceListPage.class, Stream.of(new WebScenario<>(
                        "Accesso diretto negato con funzionalità disattivata",
                        (page, browser) -> browser.bind(ProducerDashboardPage.class).navigateTo(),
                        (page, browser) -> {
                            PollingUtils.pollUntil(() -> !browser.bind(NotFoundComponent.class).title().readAll().isEmpty()
                                            || !browser.bind(UnauthorizedComponent.class).title().readAll().isEmpty(),
                                    Boolean.TRUE::equals, "La route non è stata rifiutata");
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:145 assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();", () -> {
                                assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                            });
                        }))));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    @ApiMock(DashboardFlowMock.DisabledDashboardMock.class)
    @DisplayName("Accesso diretto negato con funzionalità disattivata")
    @Description("Con la funzionalità disattivata la route della dashboard non è accessibile nemmeno tramite URL diretto.")
    Stream<DynamicTest> disabledConsumersDirect() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceListPage.class)
                .tests(DashboardChecks.scenarios(ProducerEServiceListPage.class, Stream.of(new WebScenario<>(
                        "Accesso diretto negato con funzionalità disattivata",
                        (page, browser) -> browser.bind(ProducerDashboardConsumerListPage.class).navigateTo(),
                        (page, browser) -> {
                            PollingUtils.pollUntil(() -> !browser.bind(NotFoundComponent.class).title().readAll().isEmpty()
                                            || !browser.bind(UnauthorizedComponent.class).title().readAll().isEmpty(),
                                    Boolean.TRUE::equals, "La route non è stata rifiutata");
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:165 assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();", () -> {
                                assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                            });
                        }))));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    @ApiMock(DashboardFlowMock.DisabledDashboardMock.class)
    @DisplayName("Accesso diretto negato con funzionalità disattivata")
    @Description("Con la funzionalità disattivata la route della dashboard non è accessibile nemmeno tramite URL diretto.")
    Stream<DynamicTest> disabledConsumerDetailDirect() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceListPage.class)
                .tests(DashboardChecks.scenarios(ProducerEServiceListPage.class, Stream.of(new WebScenario<>(
                        "Accesso diretto negato con funzionalità disattivata",
                        (page, browser) -> browser.bind(ProducerDashboardConsumerDetailPage.class).navigateTo(CONSUMER_ID),
                        (page, browser) -> {
                            PollingUtils.pollUntil(() -> !browser.bind(NotFoundComponent.class).title().readAll().isEmpty()
                                            || !browser.bind(UnauthorizedComponent.class).title().readAll().isEmpty(),
                                    Boolean.TRUE::equals, "La route non è stata rifiutata");
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:185 assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();", () -> {
                                assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                            });
                        }))));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    @ApiMock(DashboardFlowMock.DisabledDashboardMock.class)
    @DisplayName("Accesso diretto negato con funzionalità disattivata")
    @Description("Con la funzionalità disattivata la route della dashboard non è accessibile nemmeno tramite URL diretto.")
    Stream<DynamicTest> disabledSaturationDirect() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceListPage.class)
                .tests(DashboardChecks.scenarios(ProducerEServiceListPage.class, Stream.of(new WebScenario<>(
                        "Accesso diretto negato con funzionalità disattivata",
                        (page, browser) -> browser.bind(ProducerSaturationRatePage.class).navigateTo(),
                        (page, browser) -> {
                            PollingUtils.pollUntil(() -> !browser.bind(NotFoundComponent.class).title().readAll().isEmpty()
                                            || !browser.bind(UnauthorizedComponent.class).title().readAll().isEmpty(),
                                    Boolean.TRUE::equals, "La route non è stata rifiutata");
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:205 assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();", () -> {
                                assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                            });
                        }))));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    @ApiMock(DashboardFlowMock.DisabledDashboardMock.class)
    @DisplayName("Accesso diretto negato con funzionalità disattivata")
    @Description("Con la funzionalità disattivata la route della dashboard non è accessibile nemmeno tramite URL diretto.")
    Stream<DynamicTest> disabledMonitoringSaturationDirect() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceListPage.class)
                .tests(DashboardChecks.scenarios(ProducerEServiceListPage.class, Stream.of(new WebScenario<>(
                        "Accesso diretto negato con funzionalità disattivata",
                        (page, browser) -> browser.bind(ProducerEServiceMonitoringSaturationPage.class).navigateTo(ESERVICE_ID, DESCRIPTOR_ID),
                        (page, browser) -> {
                            PollingUtils.pollUntil(() -> !browser.bind(NotFoundComponent.class).title().readAll().isEmpty()
                                            || !browser.bind(UnauthorizedComponent.class).title().readAll().isEmpty(),
                                    Boolean.TRUE::equals, "La route non è stata rifiutata");
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:225 assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();", () -> {
                                assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                            });
                        }))));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    @ApiMock(DashboardFlowMock.DisabledDashboardMock.class)
    @DisplayName("Accesso diretto negato con funzionalità disattivata")
    @Description("Con la funzionalità disattivata la route della dashboard non è accessibile nemmeno tramite URL diretto.")
    Stream<DynamicTest> disabledArchivingDirect() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceListPage.class)
                .tests(DashboardChecks.scenarios(ProducerEServiceListPage.class, Stream.of(new WebScenario<>(
                        "Accesso diretto negato con funzionalità disattivata",
                        (page, browser) -> browser.bind(ProducerEServiceMonitoringArchivingVersionsConsumersPage.class).navigateTo(ESERVICE_ID, PREVIOUS_DESCRIPTOR_ID),
                        (page, browser) -> {
                            PollingUtils.pollUntil(() -> !browser.bind(NotFoundComponent.class).title().readAll().isEmpty()
                                            || !browser.bind(UnauthorizedComponent.class).title().readAll().isEmpty(),
                                    Boolean.TRUE::equals, "La route non è stata rifiutata");
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:245 assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();", () -> {
                                assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                            });
                        }))));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    @ApiMock(DashboardFlowMock.DisabledDashboardMock.class)
    @DisplayName("Accesso diretto negato con funzionalità disattivata")
    @Description("Con la funzionalità disattivata la route della dashboard non è accessibile nemmeno tramite URL diretto.")
    Stream<DynamicTest> disabledMonitoringPurposesDirect() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceListPage.class)
                .tests(DashboardChecks.scenarios(ProducerEServiceListPage.class, Stream.of(new WebScenario<>(
                        "Accesso diretto negato con funzionalità disattivata",
                        (page, browser) -> browser.bind(ProducerMonitoringConsumerEServiceDetailPage.class).navigateTo(ESERVICE_ID, DESCRIPTOR_ID, CONSUMER_ID),
                        (page, browser) -> {
                            PollingUtils.pollUntil(() -> !browser.bind(NotFoundComponent.class).title().readAll().isEmpty()
                                            || !browser.bind(UnauthorizedComponent.class).title().readAll().isEmpty(),
                                    Boolean.TRUE::equals, "La route non è stata rifiutata");
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:265 assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();", () -> {
                                assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                            });
                        }))));
    }

    @TestFactory
    @EnabledIfSystemProperty(named = "qa.producer-dashboard.expected-enabled", matches = "false")
    @ApiMock(DashboardFlowMock.DisabledDashboardMock.class)
    @DisplayName("Accesso diretto negato con funzionalità disattivata")
    @Description("Con la funzionalità disattivata la route della dashboard non è accessibile nemmeno tramite URL diretto.")
    Stream<DynamicTest> disabledDashboardPurposesDirect() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceListPage.class)
                .tests(DashboardChecks.scenarios(ProducerEServiceListPage.class, Stream.of(new WebScenario<>(
                        "Accesso diretto negato con funzionalità disattivata",
                        (page, browser) -> browser.bind(ProducerDashboardConsumerEServiceDetailPage.class).navigateTo(CONSUMER_ID, ESERVICE_ID, DESCRIPTOR_ID),
                        (page, browser) -> {
                            PollingUtils.pollUntil(() -> !browser.bind(NotFoundComponent.class).title().readAll().isEmpty()
                                            || !browser.bind(UnauthorizedComponent.class).title().readAll().isEmpty(),
                                    Boolean.TRUE::equals, "La route non è stata rifiutata");
                            DashboardChecks.check("WebProducerDashboardFeatureFlagContractTest:285 assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();", () -> {
                                assertThat(browser.bind(DashboardMenuLink.class).exists()).isFalse();
                            });
                        }))));
    }
}
