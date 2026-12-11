package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.TableRow;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.eservice.infrastructure.page.ConsumerAgreementsListPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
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

import static it.pagopa.interop.common.kernel.domain.UserRole.ADMIN;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebConsumerAgreementsListPageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    /**
     * Verifies that the consumer agreements list page shows the expected
     * title, description, filter labels and table of elements for the tenant administrator.
     */
    @TestFactory
    Stream<DynamicTest> consumerAgreementsListPageContract() {
        interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(Tenant.PAGO_PA, ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .withConsumer(Tenant.COMUNE_DI_MILANO, ADMIN)
                .linkAgreement(AgreementState.ACTIVE);

        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(ConsumerAgreementsListPage.class, "")
                .tests(contractScenarios());
    }

    @TestFactory
    Stream<DynamicTest> noResultOnConsumerAgreementPageContract() {
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(
                        ConsumerAgreementsListPage.class,
                        "?eservicesIds=%5B%5B\"no-result\"%2C\"11111111-1111-1111-1111-111111111111\"%5D%5D"
                )
                .tests(noResultContractScenarios());
    }

    private Stream<WebScenario<ConsumerAgreementsListPage>> contractScenarios() {
        return Stream.of(
                new WebScenario<>(
                        "Consumer agreements list page shows the expected content and filters",
                        page -> {
                        },
                        page -> assertSoftly(softly -> {

                            //--Start assertions for QA-18872 - QA-19844
                            page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                            softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                                    .as("Breadcrumbs should be present and in the correct order")
                                    .containsExactly("Fruizione", "Richieste inviate");
                            softly.assertThat(page.pageTitle().read())
                                    .as("Page title")
                                    .isEqualTo("Richieste di fruizione inviate");
                            softly.assertThat(page.pageDescription().read())
                                    .as("Page description")
                                    .isEqualTo("Consulta e gestisci le richieste di fruizione inviate per scambiare dati con gli e-service.");
                            //--End assertions for QA-18872 - QA-19844

                            softly.assertThat(page.agreementsTable().get())
                                    .as("Agreements table should be present")
                                    .isPresent();
                             softly.assertThat(page.eServiceFilterInput().read())
                                    .as("E-Service filter initial value")
                                    .isEmpty();
                            softly.assertThat(page.eServiceFilterInput().getLabelText())
                                    .as("E-Service filter label")
                                    .isEqualTo("Cerca per e-service");
                            softly.assertThat(page.providerFilterInput().read())
                                    .as("Producer filter initial value")
                                    .isEmpty();
                            softly.assertThat(page.providerFilterInput().getLabelText())
                                    .as("Producer filter label")
                                    .isEqualTo("Cerca per erogatore");
                            softly.assertThat(page.statusFilterInput().read())
                                    .as("Status filter initial value")
                                    .isEmpty();
                            softly.assertThat(page.statusFilterInput().getLabelText())
                                    .as("Status filter label")
                                    .isEqualTo("Stato della richiesta");

                            softly.assertThat(page.agreementsTable().exists()).isTrue();
                            TableRow header = page.agreementsTable().tHead().rows().get(0);

                            softly.assertThat(header.cells().get(0).read())
                                    .as("E-Service column")
                                    .isEqualTo("E-service");

                            softly.assertThat(header.cells().get(1).read())
                                    .as("Erogatore column")
                                    .isEqualTo("Erogatore");

                            softly.assertThat(header.cells().get(2).read())
                                    .as("Status column")
                                    .isEqualTo("Stato richiesta");

                            List<TableRow> rows = page.agreementsTable().tBody().rows();
                            AtomicInteger rowCounter = new AtomicInteger(1);
                            rows.forEach(row -> {
                                softly.assertThat(row.cells().get(0).read())
                                        .as("E-Service cell value at row %s", rowCounter)
                                        .isNotBlank();

                                softly.assertThat(row.cells().get(1).read())
                                        .as("Provider cell value at row %s", rowCounter)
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

                            int initialRowCount = page.agreementsTable().tBody().rows().size();
                            page.rowsPerPageSelector().setSize(sizeValues.get(1));
                            int updatedRowCount = PollingUtils.pollUntil(
                                    () -> page.agreementsTable().tBody().rows().size(),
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
                        })
                )
        );
    }

    private Stream<WebScenario<ConsumerAgreementsListPage>> noResultContractScenarios() {
        return Stream.of(
                new WebScenario<>(
                        "Consumer agreements list page hides the rows per page selector",
                        page -> {
                        },
                        page -> assertSoftly(softly -> {
                            softly.assertThat(page.noResultMessage().exists()).isTrue();
                            softly.assertThat(page.rowsPerPageSelector().exists()).isTrue();
                            softly.assertThat(page.pagination().exists()).isFalse();
                        })
                )
        );
    }
}
