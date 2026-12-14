package it.pagopa.interop.suite.contract.producer_dashboard;

import it.pagopa.infrastructure.contract.Description;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.mocking.ApiMock;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.suite.contract.mock.producer_dashboard.DashboardPaginationMock;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerDashboardPage;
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

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Panoramica erogatore - Paginazione")
@Description("""
        La panoramica mostra cinque consumi previsti senza paginazione.
        La tabella di archiviazione permette di cambiare limite e pagina indipendentemente.

        """)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerDashboardPaginationContractTest {

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @ApiMock(DashboardPaginationMock.TenResultsMock.class)
    @DisplayName("Archiviazione: dieci risultati")
    @Description("La dimensione 10 richiede offset 0 e limit 10; l'anteprima dei consumi rimane invariata.")
    Stream<DynamicTest> selectTenArchivingResults() {
        return archivingScenario("Archiviazione: dieci risultati", page -> page.archivingPageSize().setSize(10), 10, 0);
    }

    @TestFactory
    @ApiMock(DashboardPaginationMock.FifteenResultsMock.class)
    @DisplayName("Archiviazione: quindici risultati")
    @Description("La dimensione 15 richiede offset 0 e limit 15; l'anteprima dei consumi rimane invariata.")
    Stream<DynamicTest> selectFifteenArchivingResults() {
        return archivingScenario("Archiviazione: quindici risultati", page -> page.archivingPageSize().setSize(15), 15, 0);
    }

    @TestFactory
    @ApiMock(DashboardPaginationMock.NextPageMock.class)
    @DisplayName("Archiviazione: pagina successiva")
    @Description("La seconda pagina richiede offset 5 e limit 5 e mostra le cinque versioni successive.")
    Stream<DynamicTest> nextArchivingPage() {
        return archivingScenario("Archiviazione: pagina successiva", page -> page.archivingPagination().goNext(), 5, 5);
    }

    @TestFactory
    @ApiMock(DashboardPaginationMock.ResetOffsetMock.class)
    @DisplayName("Archiviazione: cambio dimensione dalla seconda pagina")
    @Description("Il cambio dimensione dalla seconda pagina torna a offset 0; la saturazione non viene paginata.")
    Stream<DynamicTest> resetArchivingOffsetWhenChangingSize() {
        return archivingScenario("Archiviazione: cambio dimensione dalla seconda pagina", page -> {
            page.archivingPagination().goNext();
            assertArchiving(page, 5, 5);
            assertThat(page.archivingPagination().hasPrevious()).isTrue();
            page.archivingPageSize().setSize(10);
        }, 10, 0);
    }

    private Stream<DynamicTest> archivingScenario(String description,
            java.util.function.Consumer<ProducerDashboardPage> action, int limit, int offset) {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(DashboardChecks.scenarios(ProducerDashboardPage.class, Stream.of(new WebScenario<>(description,
                        page -> {
                            DashboardChecks.check("P7 fixed preview", () -> assertFixedPreview(page));
                            assertArchiving(page, 5, 0);
                            action.accept(page);
                        },
                        page -> {
                            assertArchiving(page, limit, offset);
                            if (offset > 0 || limit < 15) {
                                assertThat(page.archivingPagination().hasPrevious()).isEqualTo(offset > 0);
                            }
                            DashboardChecks.check("P7 fixed preview", () -> assertFixedPreview(page));
                        }))));
    }

    private void assertFixedPreview(ProducerDashboardPage page) {
        assertPreview(page, 5, 0);
        DashboardChecks.check("WebProducerDashboardPaginationContractTest:105 assertThat(page.saturationPreviewSize().exists()).as(\"No size selector in saturation preview\").", () -> {
            assertThat(page.saturationPreviewSize().exists()).as("No size selector in saturation preview").isFalse();
        });
        DashboardChecks.check("WebProducerDashboardPaginationContractTest:106 assertThat(page.saturationPagination().exists()).as(\"No pagination in saturation preview\").isFa", () -> {
            assertThat(page.saturationPagination().exists()).as("No pagination in saturation preview").isFalse();
        });
        DashboardChecks.check("WebProducerDashboardPaginationContractTest:107 assertThat(page.viewAllEServicesButton().exists()).isTrue();", () -> {
            assertThat(page.viewAllEServicesButton().exists()).isTrue();
        });
    }

    private void assertArchiving(ProducerDashboardPage page, int limit, int offset) {
        var rows = PollingUtils.pollUntil(
                () -> page.archivingTable().exists()
                        ? page.archivingTable().readCurrentRows() : List.<List<String>>of(),
                actual -> actual.size() == limit && actual.get(0).size() >= 3
                        && normalize(actual.get(0).get(2)).equals(String.valueOf(offset + 1)),
                "Archiving table did not display the requested page");
        DashboardChecks.check("WebProducerDashboardPaginationContractTest:117 assertThat(rows).hasSize(limit);", () -> {
            assertThat(rows).hasSize(limit);
        });
        for (int i = 0; i < limit; i++) {
            int index = offset + i + 1;
            assertThat(normalize(rows.get(i).get(0))).isEqualTo("Archiviazione %02d".formatted((index - 1) / 3 + 1));
            assertThat(normalize(rows.get(i).get(1)).replaceFirst("(?i)^Versione ", ""))
                    .isEqualTo(String.valueOf((index - 1) % 3 + 1));
            assertThat(normalize(rows.get(i).get(2))).isEqualTo(String.valueOf(index));
        }
    }

    private void assertPreview(ProducerDashboardPage page, int limit, int offset) {
        var allNames = List.of("Anagrafe VERSIONE 3", "Tributi VERSIONE 2", "Catasto VERSIONE 3",
                "Protocollo VERSIONE 4", "Pagamenti VERSIONE 1", "Servizio 01 VERSIONE 1",
                "Servizio 02 VERSIONE 1", "Servizio 03 VERSIONE 1", "Servizio 04 VERSIONE 1",
                "Servizio 05 VERSIONE 1", "Servizio 06 VERSIONE 1", "Servizio 07 VERSIONE 1",
                "Servizio 08 VERSIONE 1", "Servizio 09 VERSIONE 1", "Servizio 10 VERSIONE 1");
        var allPercentages = List.of("120%", "95%", "80%", "50%", "25%", "24%", "23%", "22%",
                "21%", "20%", "19%", "18%", "17%", "16%", "15%");
        var expectedNames = allNames.subList(offset, offset + limit);
        var expectedPercentages = allPercentages.subList(offset, offset + limit);

        var rows = PollingUtils.pollUntil(
                () -> page.saturationTable().exists()
                        ? page.saturationTable().readCurrentRows() : List.<List<String>>of(),
                actual -> actual.size() == limit && !actual.get(0).isEmpty()
                        && normalize(actual.get(0).get(0)).equalsIgnoreCase(expectedNames.get(0)),
                "Saturation preview did not display the requested page");

        DashboardChecks.check("WebProducerDashboardPaginationContractTest:145 assertThat(rows).as(\"Preview displays the requested number of rows\").hasSize(limit);", () -> {
            assertThat(rows).as("Preview displays the requested number of rows").hasSize(limit);
        });
        for (int i = 0; i < limit; i++) {
            assertThat(normalize(rows.get(i).get(0)))
                    .as("E-service name and version at row %s", i + 1)
                    .isEqualToIgnoringCase(expectedNames.get(i));
        }
        DashboardChecks.check("WebProducerDashboardPaginationContractTest:151 assertThat(page.saturationPercentages())", () -> {
            assertThat(page.saturationPercentages())
                    .as("Preview displays saturation percentages in response order")
                    .extracting(label -> normalize(label.read()).replace(" ", ""))
                    .containsExactlyElementsOf(expectedPercentages);
        });
    }

    private String normalize(String value) {
        return DashboardChecks.requireText(value).replace('\u00a0', ' ').replace('\u202f', ' ').replaceAll("\\s+", " ").strip();
    }
}
