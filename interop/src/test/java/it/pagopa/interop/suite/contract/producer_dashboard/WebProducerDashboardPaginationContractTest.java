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
        Come erogatore, voglio scegliere quanti risultati consultare nell'anteprima
        dei consumi previsti e scorrere le pagine, senza lasciare la panoramica.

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
    @DisplayName("Anteprima da dieci risultati")
    @Description("""
            Selezionando dieci risultati, il BFF riceve offset 0 e limit 10
            e la tabella mostra le prime dieci versioni in ordine decrescente.
            """)
    Stream<DynamicTest> selectTenResults() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "L'erogatore amplia l'anteprima da cinque a dieci risultati",
                        page -> {
                            assertPreview(page, 5, 0);
                            page.saturationPreviewSize().setSize(10);
                        },
                        page -> assertPreview(page, 10, 0))));
    }

    @TestFactory
    @ApiMock(DashboardPaginationMock.FifteenResultsMock.class)
    @DisplayName("Anteprima da quindici risultati")
    @Description("""
            Selezionando quindici risultati, il BFF riceve offset 0 e limit 15
            e la tabella mostra le prime quindici versioni in ordine decrescente.
            """)
    Stream<DynamicTest> selectFifteenResults() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "L'erogatore amplia l'anteprima da cinque a quindici risultati",
                        page -> {
                            assertPreview(page, 5, 0);
                            page.saturationPreviewSize().setSize(15);
                        },
                        page -> assertPreview(page, 15, 0))));
    }

    @TestFactory
    @ApiMock(DashboardPaginationMock.NextPageMock.class)
    @DisplayName("Pagina successiva dell'anteprima")
    @Description("""
            Passando alla pagina successiva con cinque risultati per pagina,
            il BFF riceve offset 5 e limit 5 e la tabella mostra le versioni successive.
            """)
    Stream<DynamicTest> nextPreviewPage() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "L'erogatore consulta le successive cinque versioni",
                        page -> {
                            assertPreview(page, 5, 0);
                            page.saturationPagination().goNext();
                        },
                        page -> assertPreview(page, 5, 5))));
    }

    @TestFactory
    @ApiMock(DashboardPaginationMock.ResetOffsetMock.class)
    @DisplayName("Cambio dimensione dalla seconda pagina")
    @Description("""
            Modificando il numero di risultati dalla seconda pagina,
            la richiesta torna a offset 0 e la tabella mostra le prime dieci versioni.
            """)
    Stream<DynamicTest> resetOffsetWhenChangingSize() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA)
                .on(ProducerDashboardPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "L'erogatore modifica la dimensione dalla seconda pagina",
                        page -> {
                            assertPreview(page, 5, 0);
                            page.saturationPagination().goNext();
                            assertPreview(page, 5, 5);
                            page.saturationPreviewSize().setSize(10);
                        },
                        page -> assertPreview(page, 10, 0))));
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

        assertThat(rows).as("Preview displays the requested number of rows").hasSize(limit);
        for (int i = 0; i < limit; i++) {
            assertThat(normalize(rows.get(i).get(0)))
                    .as("E-service name and version at row %s", i + 1)
                    .isEqualToIgnoringCase(expectedNames.get(i));
        }
        assertThat(page.saturationPercentages())
                .as("Preview displays saturation percentages in response order")
                .extracting(label -> normalize(label.read()).replace(" ", ""))
                .containsExactlyElementsOf(expectedPercentages);
    }

    private String normalize(String value) {
        return value.replace('\u00a0', ' ').replace('\u202f', ' ').replaceAll("\\s+", " ").strip();
    }
}
