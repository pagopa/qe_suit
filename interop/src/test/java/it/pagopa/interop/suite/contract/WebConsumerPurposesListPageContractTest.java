package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.TableRow;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.eservice.infrastructure.page.ConsumerPurposesListPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import it.frontend.e2e.framework.web.capability.core.Readable;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

//@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@ActiveProfiles({"dev", "junit"})
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebConsumerPurposesListPageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final List<String> EXPECTED_BREADCRUMB_LABELS = List.of("Fruizione", "Finalità inviate");

    /**
     * Verifies that the consumer purposes list page shows the expected
     * title, description, filter labels and table of elements for the tenant administrator.
     */
    @TestFactory
    Stream<DynamicTest> consumerPurposesListPageContract() {
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(ConsumerPurposesListPage.class)
                .tests(contractScenarios());
    }

    private Stream<WebScenario<ConsumerPurposesListPage>> contractScenarios() {
        return Stream.of(
                new WebScenario<>(
                        "Consumer purposes list page shows the expected content and filters",
                        page -> {
                        },
                        page -> assertSoftly(softly -> {
                                    //--Start assertions for QA-18872 - QA-19844
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                                            .as("E-service creation breadcrumb labels in order")
                                            .containsExactlyElementsOf(EXPECTED_BREADCRUMB_LABELS);

                                    softly.assertThat(page.pageTitle().read())
                                            .as("Page Title")
                                            .isEqualTo("Finalità inviate");
                                    softly.assertThat(page.pageDescription().read())
                                            .as("Page description")
                                            .isEqualTo("Quando le tue richieste di fruizione sono approvate, dovrai compilare una finalità per descrivere come tratterai i dati che ricevi. Qui puoi gestirle o crearne di nuove.");
                                    //--End assertions for QA-18872 - QA-19844

                                    softly.assertThat(page.createPurposeButton().read())
                                            .as("Create Purpose button")
                                            .isEqualTo("Crea nuovo");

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
                                    softly.assertThat(page.providerFilterLabel().read())
                                            .as("Provider filter label")
                                            .isEqualTo("Cerca per erogatore");
                                    softly.assertThat(page.providerFilterInput().read())
                                            .as("Provider filter initial value")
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
                                            .as("E-Service column")
                                            .isEqualTo("E-service");

                                    softly.assertThat(header.cells().get(2).read())
                                            .as("Erogatore column")
                                            .isEqualTo("Erogatore");

                                    softly.assertThat(header.cells().get(3).read())
                                            .as("Status column")
                                            .isEqualTo("Stato finalità");

                                    List<TableRow> rows = page.purposesTable().tBody().rows();
                                    AtomicInteger rowCounter = new AtomicInteger(1);
                                    rows.forEach(row -> {
                                        softly.assertThat(row.cells().get(0).read())
                                                .as("Purpose cell value at row %s", rowCounter)
                                                .isNotBlank();

                                        softly.assertThat(row.cells().get(1).read())
                                                .as("E-Service cell value at row %s", rowCounter)
                                                .isNotBlank();

                                        softly.assertThat(row.cells().get(2).read())
                                                .as("Provider cell value at row %s", rowCounter)
                                                .isNotBlank();

                                        softly.assertThat(row.cells().get(3).read())
                                                .as("Status cell value at row %s", rowCounter)
                                                .isNotBlank();

                                        softly.assertThat(row.cells().get(4).read())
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
}