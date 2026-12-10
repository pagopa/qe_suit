package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.TableRow;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.frontend.e2e.framework.core.capability.core.Readable;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerPurposesListPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.async.DelayUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerPurposesListPageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final List<String> EXPECTED_BREADCRUMB_LABELS = List.of("Erogazione", "Finalità ricevute");

    /**
     * Verifies that the producer purposes list page shows the expected
     * title, description, filter labels and table of elements for the tenant administrator.
     */
    @TestFactory
    Stream<DynamicTest> producerPurposesListPageContract() {
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(ProducerPurposesListPage.class)
                .tests(contractScenarios());
    }

    private Stream<WebScenario<ProducerPurposesListPage>> contractScenarios() {
        return Stream.of(
                new WebScenario<>(
                        "Producer purposes list page shows the expected content and filters",
                        page -> {
                        },
                        page -> assertSoftly(softly -> {

                                    //--Start assertions for QA-18872 - QA-19844
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                                            .as("E-service creation breadcrumb labels in order")
                                            .containsExactlyElementsOf(EXPECTED_BREADCRUMB_LABELS);
                                    softly.assertThat(page.pageDescription().read())
                                            .as("Page description")
                                            .isEqualTo("Visualizza e gestisci le finalità che descrivono come gli enti tratteranno i dati scambiati con i tuoi e-service.");
                                    //--End assertions for QA-18872 - QA-19844

                                    softly.assertThat(page.purposeNameFilterLabel().read())
                                            .as("Purpose name filter label")
                                            .isEqualTo("Cerca per nome finalità");
                                    softly.assertThat(page.purposeNameFilterInput().read())
                                            .as("Purpose name filter initial value")
                                            .isEmpty();
                                    softly.assertThat(page.eServiceFilterLabel().read())
                                            .as("E-Service filter label")
                                            .isEqualTo("Cerca per e-service");
                                    softly.assertThat(page.eServiceFilterInput().read())
                                            .as("E-Service filter initial value")
                                            .isEmpty();
                                    softly.assertThat(page.consumerFilterLabel().read())
                                            .as("Consumer filter label")
                                            .isEqualTo("Cerca per fruitore");
                                    softly.assertThat(page.consumerFilterInput().read())
                                            .as("Consumer filter initial value")
                                            .isEmpty();
                                    softly.assertThat(page.statusFilterLabel().read())
                                            .as("Status filter label")
                                            .isEqualTo("Stato della finalità");
                                    softly.assertThat(page.statusFilterInput().read())
                                            .as("Status filter initial value")
                                            .isEmpty();

                                    softly.assertThat(page.purposesTable().get().isPresent()).isTrue();
                                    TableRow header = page.purposesTable().tHead().rows().get(0);

                                    softly.assertThat(header.cells().get(0).read())
                                            .as("Purpose column")
                                            .isEqualTo("Finalità");

                                    softly.assertThat(header.cells().get(1).read())
                                            .as("Fruitore column")
                                            .isEqualTo("Fruitore");

                                    softly.assertThat(header.cells().get(2).read())
                                            .as("Status column")
                                            .isEqualTo("Stato finalità");

                                    List<TableRow> rows = page.purposesTable().tBody().rows();
                                    AtomicInteger rowCounter = new AtomicInteger(1);
                                    rows.forEach(row -> {
                                        softly.assertThat(row.cells().get(0).read())
                                                .as("Purpose cell value at row %s", rowCounter)
                                                .isNotBlank();

                                        softly.assertThat(row.cells().get(1).read())
                                                .as("Consumer cell value at row %s", rowCounter)
                                                .isNotBlank();

                                        softly.assertThat(row.cells().get(2).read())
                                                .as("Status cell value at row %s", rowCounter)
                                                .isNotBlank();

                                        softly.assertThat(row.cells().get(3).read())
                                                .as("Cell with detail button at row %s", rowCounter)
                                                .isNotBlank();
                                        rowCounter.getAndIncrement();
                                    });

                                    List<Integer> sizeValues = page.rowsPerPageSelector().getSizeValues();
                                    softly.assertThat(sizeValues.size())
                                            .as("Rows per page selector should have more than one option")
                                            .isGreaterThan(1);
                                    int initialSize = page.rowsPerPageSelector().getSelectedSize();
                                    softly.assertThat(initialSize)
                                            .as("Rows per page should be initialized to the lowest value")
                                            .isEqualTo(sizeValues.get(0));

                                    int initialRowCount = page.purposesTable().tBody().rows().size();
                                    page.rowsPerPageSelector().setSize(sizeValues.get(1));
                                    int updatedRowCount = PollingUtils.pollUntil(
                                            () -> page.purposesTable().tBody().rows().size(),
                                            updated -> updated >= initialRowCount,
                                            Duration.ofSeconds(20),
                                            Duration.ofSeconds(1),
                                            "Records affected by new pagination size have not been rendered yet"
                                    );
                                    page.rowsPerPageSelector().setSize(initialSize);
                                    if (updatedRowCount > initialRowCount) {
                                        softly.assertThat(page.pagination().exists())
                                                .as("Pagination should be displayed when more rows than the first page are available")
                                                .isTrue();
                                    } else {
                                        softly.assertThat(page.pagination().exists())
                                                .as("Pagination should not be required when all %s rows fit into a single page of %s elements", updatedRowCount, initialRowCount)
                                                .isFalse();
                                    }
                                }
                        )));
    }

    @TestFactory
    Stream<DynamicTest> shouldShowReceivedPurposeListToProducer() {
        Tenant producer = Tenant.COMUNE_DI_MILANO;

        return Stream.of(UserRole.API, UserRole.ADMIN)
                .flatMap(role -> webContractValidator
                        .as(User.getTenantUser(producer, role), producer)
                        .on(ProducerPurposesListPage.class)
                        .tests(Stream.of(new WebScenario<>(
                                "finalità ricevute visibili all'utente " + role.name() + " del Comune di Milano",
                                page -> DelayUtils.waitForSeconds(10),
                                page -> {
                                    page.assertLoaded();
                                    page.purposesTable().getColumnHeaders().get(0).contains("Finalità");
                                    page.purposesTable().getColumnHeaders().get(1).contains("Fruitore");;
                                    page.purposesTable().getColumnHeaders().get(2).contains("Stato finalità");;
                                }
                        ))));
    }
}