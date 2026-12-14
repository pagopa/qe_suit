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
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringPage.class, Stream.of(new WebScenario<>(
                        "Rappresentazione delle metriche del monitoraggio",
                        page -> {},
                        page -> {
                            DashboardChecks.check("D1 value", () -> awaitLabel(page.totalConsumptionCard().consumptionPercentage(), "120%"));
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:67 softly.assertThat(normalize(page.totalConsumptionCard().approvedCallsOverTotal().read()))", () -> {
                                    softly.assertThat(normalize(page.totalConsumptionCard().approvedCallsOverTotal().read()))
                                            .isEqualTo("780/650");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:69 softly.assertThat(page.totalConsumptionCard().consumptionChart().exists()).isTrue();", () -> {
                                    softly.assertThat(page.totalConsumptionCard().consumptionChart().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:70 softly.assertThat(page.totalConsumptionCard().heading().read()).isEqualTo(\"Consumo previsto del", () -> {
                                    softly.assertThat(page.totalConsumptionCard().heading().read()).isEqualTo("Consumo previsto della soglia totale");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:71 softly.assertThat(page.pendingPurposesCard().heading().read()).isEqualTo(\"Finalità in attesa di", () -> {
                                    softly.assertThat(page.pendingPurposesCard().heading().read()).isEqualTo("Finalità in attesa di approvazione");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:72 softly.assertThat(page.pendingQuotaChangesCard().heading().read()).isEqualTo(\"Richieste di camb", () -> {
                                    softly.assertThat(page.pendingQuotaChangesCard().heading().read()).isEqualTo("Richieste di cambio stima in attesa di approvazione");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:73 softly.assertThat(page.consumersByKindCard().categoryLabels()).extracting(Label::read)", () -> {
                                    softly.assertThat(page.consumersByKindCard().categoryLabels()).extracting(Label::read)
                                            .containsExactly("PUBBLICHE AMMINISTRAZIONI", "GPS/SCP", "AZIENDE PRIVATE");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:75 softly.assertThat(awaitLabel(page.pendingPurposesCard().newPurposesAwaitingApproval(), \"4\")).is", () -> {
                                    softly.assertThat(awaitLabel(page.pendingPurposesCard().newPurposesAwaitingApproval(), "4")).isEqualTo("4");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:76 softly.assertThat(awaitLabel(page.pendingQuotaChangesCard().pendingQuotaChanges(), \"3\")).isEqua", () -> {
                                    softly.assertThat(awaitLabel(page.pendingQuotaChangesCard().pendingQuotaChanges(), "3")).isEqualTo("3");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:77 softly.assertThat(awaitLabel(page.consumersByVersionCard().totalConsumers(), \"28\")).isEqualTo(\"", () -> {
                                    softly.assertThat(awaitLabel(page.consumersByVersionCard().totalConsumers(), "28")).isEqualTo("28");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:78 softly.assertThat(page.consumersByVersionCard().versionLabels()).extracting(Label::read)", () -> {
                                    softly.assertThat(page.consumersByVersionCard().versionLabels()).extracting(Label::read)
                                            .containsExactly("ULTIMA VERSIONE", "VERSIONE 2", "VERSIONE 1");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:80 softly.assertThat(page.consumersByVersionCard().consumersPerVersion()).extracting(Label::read)", () -> {
                                    softly.assertThat(page.consumersByVersionCard().consumersPerVersion()).extracting(Label::read)
                                            .containsExactly("25 fruitori", "2 fruitori", "1 fruitore");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:82 softly.assertThat(page.consumersByVersionCard().medianUpgradeTime().read()).contains(\"8 giorni\"", () -> {
                                    softly.assertThat(page.consumersByVersionCard().medianUpgradeTime().read()).contains("8 giorni");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:83 softly.assertThat(page.consumersByVersionCard().versionsChart().exists()).isTrue();", () -> {
                                    softly.assertThat(page.consumersByVersionCard().versionsChart().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:84 softly.assertThat(awaitLabel(page.consumersByKindCard().publicAdministrations(), \"20\")).isEqual", () -> {
                                    softly.assertThat(awaitLabel(page.consumersByKindCard().publicAdministrations(), "20")).isEqualTo("20");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:85 softly.assertThat(awaitLabel(page.consumersByKindCard().publicServiceProviders(), \"5\")).isEqual", () -> {
                                    softly.assertThat(awaitLabel(page.consumersByKindCard().publicServiceProviders(), "5")).isEqualTo("5");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:86 softly.assertThat(awaitLabel(page.consumersByKindCard().privateCompanies(), \"3\")).isEqualTo(\"3\"", () -> {
                                    softly.assertThat(awaitLabel(page.consumersByKindCard().privateCompanies(), "3")).isEqualTo("3");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:87 softly.assertThat(awaitLabel(page.pendingAgreementsCard().pendingAgreements(), \"7\")).isEqualTo(", () -> {
                                    softly.assertThat(awaitLabel(page.pendingAgreementsCard().pendingAgreements(), "7")).isEqualTo("7");
                                });
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID));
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
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringPage.class, Stream.of(new WebScenario<>(
                        "Raggruppamento dei fruitori delle versioni precedenti",
                        page -> {},
                        page -> {
                            DashboardChecks.check("D5 value", () -> awaitLabel(page.consumersByVersionCard().totalConsumers(), "30"));
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:110 softly.assertThat(page.consumersByVersionCard().versionLabels()).extracting(Label::read)", () -> {
                                    softly.assertThat(page.consumersByVersionCard().versionLabels()).extracting(Label::read)
                                            .containsExactly("ULTIMA VERSIONE", "VERSIONE 3", "VERSIONI PRECEDENTI");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:112 softly.assertThat(page.consumersByVersionCard().consumersPerVersion()).extracting(Label::read)", () -> {
                                    softly.assertThat(page.consumersByVersionCard().consumersPerVersion()).extracting(Label::read)
                                            .containsExactly("2 fruitori", "25 fruitori", "3 fruitori");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:114 softly.assertThat(page.consumersByVersionCard().olderVersionsConsumers().read()).isEqualTo(\"3 f", () -> {
                                    softly.assertThat(page.consumersByVersionCard().olderVersionsConsumers().read()).isEqualTo("3 fruitori");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:115 softly.assertThat(page.consumersByVersionCard().medianUpgradeTime().read()).contains(\"8 giorni\"", () -> {
                                    softly.assertThat(page.consumersByVersionCard().medianUpgradeTime().read()).contains("8 giorni");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:116 softly.assertThat(page.consumersByKindCard().publicAdministrations().read()).isEqualTo(\"22\");", () -> {
                                    softly.assertThat(page.consumersByKindCard().publicAdministrations().read()).isEqualTo("22");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:117 softly.assertThat(page.consumersByKindCard().publicServiceProviders().read()).isEqualTo(\"5\");", () -> {
                                    softly.assertThat(page.consumersByKindCard().publicServiceProviders().read()).isEqualTo("5");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:118 softly.assertThat(page.consumersByKindCard().privateCompanies().read()).isEqualTo(\"3\");", () -> {
                                    softly.assertThat(page.consumersByKindCard().privateCompanies().read()).isEqualTo("3");
                                });
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID));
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
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringPage.class, Stream.of(new WebScenario<>(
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
                        })), ESERVICE_ID, DESCRIPTOR_ID));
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
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringPage.class, Stream.of(new WebScenario<>(
                        "Anteprima dei consumi per fruitore",
                        page -> {},
                        page -> {
                            var actual = DashboardChecks.observeRows("Table rendering", () -> awaitRows(page.consumerSaturationTable(), 5, "Comune di Milano"));
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:165 softly.assertThat(actual).containsExactly(", () -> {
                                    softly.assertThat(actual).containsExactly(
                                            List.of("Comune di Milano", "2", "120%", "240/200", "30"),
                                            List.of("Ente 01", "2", "95%", "95/100", "20"),
                                            List.of("Ente 02", "2", "80%", "80/100", "0"),
                                            List.of("Ente 03", "2", "50%", "50/100", "0"),
                                            List.of("Ente 04", "2", "25%", "25/100", "0"));
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:171 softly.assertThat(page.consumerSaturationTable().getColumnHeaders().stream().map(WebProducerESe", () -> {
                                    softly.assertThat(page.consumerSaturationTable().getColumnHeaders().stream().map(WebProducerEServiceMonitoringContractTest::normalize)
                                            .filter(cell -> !cell.isBlank()).toList()).contains("Nome fruitore", "Finalità create",
                                                    "Percentuale soglia per fruitore", "Chiamate da approvare");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:174 softly.assertThat(page.saturationIndicators()).hasSize(5).allMatch(indicator -> indicator.chart", () -> {
                                    softly.assertThat(page.saturationIndicators()).hasSize(5).allMatch(indicator -> indicator.chart().exists());
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:175 softly.assertThat(page.consumerDetailButtons()).hasSize(5);", () -> {
                                    softly.assertThat(page.consumerDetailButtons()).hasSize(5);
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:176 softly.assertThat(page.consumerSaturationEmptyState().exists()).isFalse();", () -> {
                                    softly.assertThat(page.consumerSaturationEmptyState().exists()).isFalse();
                                });
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID));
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
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringPage.class, Stream.of(new WebScenario<>(
                        "Versioni in fase di archiviazione",
                        page -> {},
                        page -> {
                            var actual = awaitRows(page.archivingTable(), 2, "2");
                            var format = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:199 softly.assertThat(actual.get(0)).hasSize(3);", () -> {
                                    softly.assertThat(actual.get(0)).hasSize(3);
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:200 softly.assertThat(actual.get(0).get(0)).contains(\"2\");", () -> {
                                    softly.assertThat(actual.get(0).get(0)).contains("2");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:201 softly.assertThat(actual.get(0).get(1)).isEqualTo(\"25\");", () -> {
                                    softly.assertThat(actual.get(0).get(1)).isEqualTo("25");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:202 softly.assertThat(actual.get(0).get(2)).contains(REFERENCE_DATE.plusDays(15).format(format), \"t", () -> {
                                    softly.assertThat(actual.get(0).get(2)).contains(REFERENCE_DATE.plusDays(15).format(format), "tra 15 giorni");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:203 softly.assertThat(actual.get(1).get(0)).contains(\"1\");", () -> {
                                    softly.assertThat(actual.get(1).get(0)).contains("1");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:204 softly.assertThat(actual.get(1).get(1)).isEqualTo(\"1\");", () -> {
                                    softly.assertThat(actual.get(1).get(1)).isEqualTo("1");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:205 softly.assertThat(actual.get(1).get(2)).contains(REFERENCE_DATE.plusDays(30).format(format), \"t", () -> {
                                    softly.assertThat(actual.get(1).get(2)).contains(REFERENCE_DATE.plusDays(30).format(format), "tra 30 giorni");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:206 softly.assertThat(page.archivingDetailButtons()).hasSize(2);", () -> {
                                    softly.assertThat(page.archivingDetailButtons()).hasSize(2);
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:207 softly.assertThat(page.archivingEmptyState().exists()).isFalse();", () -> {
                                    softly.assertThat(page.archivingEmptyState().exists()).isFalse();
                                });
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID));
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
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringPage.class, Stream.of(new WebScenario<>(
                        "Monitoraggio senza fruitori e finalità",
                        page -> {},
                        page -> {
                            DashboardChecks.check("D1 zero", () -> awaitLabel(page.totalConsumptionCard().consumptionPercentage(), "0%"));
                            DashboardChecks.check("D4 empty", () -> PollingUtils.pollUntil(() -> page.consumerSaturationEmptyState().exists(), Boolean.TRUE::equals, "D4 empty"));
                            DashboardChecks.check("D8 empty", () -> PollingUtils.pollUntil(() -> page.archivingEmptyState().exists(), Boolean.TRUE::equals, "D8 empty"));
                            assertSoftly(softly -> {
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:231 softly.assertThat(normalize(page.totalConsumptionCard().approvedCallsOverTotal().read())).isEqu", () -> {
                                    softly.assertThat(normalize(page.totalConsumptionCard().approvedCallsOverTotal().read())).isEqualTo("0/650");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:232 softly.assertThat(page.pendingPurposesCard().emptyState().exists()).isTrue();", () -> {
                                    softly.assertThat(page.pendingPurposesCard().emptyState().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:233 softly.assertThat(page.pendingPurposesCard().perConsumerThreshold().read()).contains(\"100\");", () -> {
                                    softly.assertThat(page.pendingPurposesCard().perConsumerThreshold().read()).contains("100");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:234 softly.assertThat(page.pendingPurposesCard().viewPendingPurposesButton().exists()).isFalse();", () -> {
                                    softly.assertThat(page.pendingPurposesCard().viewPendingPurposesButton().exists()).isFalse();
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:235 softly.assertThat(page.pendingQuotaChangesCard().viewPendingQuotaChangesButton().exists()).isFa", () -> {
                                    softly.assertThat(page.pendingQuotaChangesCard().viewPendingQuotaChangesButton().exists()).isFalse();
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:236 softly.assertThat(page.pendingAgreementsCard().viewPendingAgreementsButton().exists()).isFalse(", () -> {
                                    softly.assertThat(page.pendingAgreementsCard().viewPendingAgreementsButton().exists()).isFalse();
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:237 softly.assertThat(page.pendingQuotaChangesCard().emptyState().exists()).isTrue();", () -> {
                                    softly.assertThat(page.pendingQuotaChangesCard().emptyState().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:238 softly.assertThat(page.pendingAgreementsCard().emptyState().exists()).isTrue();", () -> {
                                    softly.assertThat(page.pendingAgreementsCard().emptyState().exists()).isTrue();
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:239 softly.assertThat(page.consumersByVersionCard().totalConsumers().read()).isEqualTo(\"0\");", () -> {
                                    softly.assertThat(page.consumersByVersionCard().totalConsumers().read()).isEqualTo("0");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:240 softly.assertThat(page.consumersByKindCard().publicAdministrations().read()).isEqualTo(\"0\");", () -> {
                                    softly.assertThat(page.consumersByKindCard().publicAdministrations().read()).isEqualTo("0");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:241 softly.assertThat(page.consumersByKindCard().publicServiceProviders().read()).isEqualTo(\"0\");", () -> {
                                    softly.assertThat(page.consumersByKindCard().publicServiceProviders().read()).isEqualTo("0");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:242 softly.assertThat(page.consumersByKindCard().privateCompanies().read()).isEqualTo(\"0\");", () -> {
                                    softly.assertThat(page.consumersByKindCard().privateCompanies().read()).isEqualTo("0");
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:243 softly.assertThat(page.consumerDetailButtons()).isEmpty();", () -> {
                                    softly.assertThat(page.consumerDetailButtons()).isEmpty();
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:244 softly.assertThat(page.archivingDetailButtons()).isEmpty();", () -> {
                                    softly.assertThat(page.archivingDetailButtons()).isEmpty();
                                });
                                DashboardChecks.check("WebProducerEServiceMonitoringContractTest:245 softly.assertThat(page.viewAllConsumersButton().exists()).isFalse();", () -> {
                                    softly.assertThat(page.viewAllConsumersButton().exists()).isFalse();
                                });
                            });
                        })), ESERVICE_ID, DESCRIPTOR_ID));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.class)
    @DisplayName("Anteprima fissa dei cinque fruitori")
    @Description("L'anteprima contiene i primi cinque fruitori, senza controlli di paginazione, anche quando il totale è maggiore di cinque.")
    Stream<DynamicTest> renderFixedConsumerPreview() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringPage.class, Stream.of(new WebScenario<>(
                        "Anteprima fissa dei cinque fruitori",
                        page -> {},
                        this::assertFixedConsumerPreview)), ESERVICE_ID, DESCRIPTOR_ID));
    }

    @TestFactory
    @ApiMock(DashboardMonitoringMock.FullSaturationPagingMock.class)
    @DisplayName("Paginazione nella lista completa raggiunta dall'anteprima")
    @Description("Dall'anteprima si raggiunge la lista di dieci fruitori; la pagina successiva e il cambio dimensione a 24 aggiornano offset e limite nella lista completa.")
    Stream<DynamicTest> paginateCompleteConsumerListFromPreview() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerEServiceMonitoringPage.class, ESERVICE_ID, DESCRIPTOR_ID)
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringPage.class, Stream.of(new WebScenario<>(
                        "Paginazione nella lista completa raggiunta dall'anteprima",
                        page -> {
                            assertFixedConsumerPreview(page);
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
                        })), ESERVICE_ID, DESCRIPTOR_ID));
    }

    private void assertFixedConsumerPreview(ProducerEServiceMonitoringPage page) {
        var actual = awaitRows(page.consumerSaturationTable(), 5, "Comune di Milano");
        DashboardChecks.check("WebProducerEServiceMonitoringContractTest:295 assertThat(actual).extracting(row -> row.get(0))", () -> {
            assertThat(actual).extracting(row -> row.get(0))
                    .containsExactly("Comune di Milano", "Ente 01", "Ente 02", "Ente 03", "Ente 04");
        });
        DashboardChecks.check("WebProducerEServiceMonitoringContractTest:297 assertThat(page.consumerPreviewSize().exists()).as(\"No size selector in consumer preview\").isFa", () -> {
            assertThat(page.consumerPreviewSize().exists()).as("No size selector in consumer preview").isFalse();
        });
        DashboardChecks.check("WebProducerEServiceMonitoringContractTest:298 assertThat(page.consumerPreviewPagination().exists()).as(\"No pagination in consumer preview\").i", () -> {
            assertThat(page.consumerPreviewPagination().exists()).as("No pagination in consumer preview").isFalse();
        });
        DashboardChecks.check("WebProducerEServiceMonitoringContractTest:299 assertThat(page.viewAllConsumersButton().exists()).isTrue();", () -> {
            assertThat(page.viewAllConsumersButton().exists()).isTrue();
        });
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
                .tests(DashboardChecks.scenarios(ProducerEServiceMonitoringPage.class, Stream.of(new WebScenario<>(
                        "Archiviazione dell’intero e-service",
                        page -> {},
                        page -> {
                            var actual = PollingUtils.pollUntil(() -> rows(page.archivingTable()),
                                    values -> values.size() == 3, "Non sono rappresentate tutte le versioni");
                            var expectedDate = REFERENCE_DATE.plusDays(15).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                            DashboardChecks.check("WebProducerEServiceMonitoringContractTest:326 assertThat(actual.stream().map(row -> row.get(0).replace(\"Versione\", \"\").strip()))", () -> {
                                assertThat(actual.stream().map(row -> row.get(0).replace("Versione", "").strip()))
                                        .containsExactlyInAnyOrder("3", "2", "1");
                            });
                            DashboardChecks.check("WebProducerEServiceMonitoringContractTest:328 assertThat(actual).allSatisfy(row -> {", () -> {
                                assertThat(actual).allSatisfy(row -> {
                                    assertThat(row.get(0)).doesNotContain("Tutte le versioni");
                                    assertThat(row.get(2)).contains(expectedDate, "tra 15 giorni");
                                });
                            });
                            assertThat(page.archivingDetailButtons()).hasSize(3);
                        })), ESERVICE_ID, DESCRIPTOR_ID));
    }

    private static String normalize(String value) {
        return DashboardChecks.requireText(value).replace('\u00a0', ' ').replace('\u202f', ' ')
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
