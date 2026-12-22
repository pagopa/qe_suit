package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.agreement.domain.Agreement;
import it.pagopa.interop.common.agreement.domain.AgreementApprovalPolicy;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.page.AgreementProducerPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome", "channel.web.headless=true"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebAgreementProducerPageContractTest {

    private static final Tenant PRODUCER = Tenant.PAGO_PA;
    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    /**
     * Verifies that the producer agreements list page shows the expected
     * copies, filters, table headers, created agreement row, actions and pagination controls.
     */
    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> producerAgreementsListPageContract() {
        EService eservice = interopJourney
                .withProducer(PRODUCER, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.DRAFT)
                .updateDescriptor(config -> config
                                .agreementApprovalPolicy(AgreementApprovalPolicy.MANUAL),
                        EServiceDescriptorState.PUBLISHED)
                .get(EService.class);

        UUID eserviceId = eservice.getId();
        UUID descriptorId = eservice.getActiveDescriptor().getId();

        Agreement agreement = interopJourney
                .withConsumer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .linkAgreement(eservice, AgreementState.PENDING)
                .get(Agreement.class);

        return webContractValidator
                .as(User.getTenantAdmin(PRODUCER), PRODUCER)
                .on(AgreementProducerPage.class, "")
                .tests(contractScenario(eservice, eserviceId, descriptorId, agreement));
    }

    private Stream<WebScenario<AgreementProducerPage>> contractScenario(
            EService eservice,
            UUID eserviceId,
            UUID descriptorId,
            Agreement agreement
    ) {
        String expectedEServiceLabel = eservice.getName() + ", v. " + eservice.getActiveDescriptor().getVersion();
        return Stream.of(
                new WebScenario<>(
                        "Producer agreements list page shows the expected copies, filters, agreement row and actions",
                        page -> {
                        },
                        page -> assertSoftly(softly -> {
                            page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                            softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                                    .as("Breadcrumbs should be present and in the correct order")
                                    .containsExactly("Erogazione", "Richieste ricevute");
                            softly.assertThat(page.pageDescription().read())
                                    .as("Page description")
                                    .isEqualTo("Visualizza e gestisci le richieste che gli enti ti hanno inviato per scambiare dati con i tuoi e-service.");

                            softly.assertThat(eserviceId)
                                    .as("Created e-service id")
                                    .isNotNull();
                            softly.assertThat(descriptorId)
                                    .as("Published descriptor id")
                                    .isNotNull();

                            softly.assertThat(page.eServiceFilterInput().getLabelText())
                                    .as("E-service filter label")
                                    .isEqualTo("Cerca per e-service");
                            softly.assertThat(page.eServiceFilterInput().read())
                                    .as("E-service filter initial value")
                                    .isEmpty();
                            softly.assertThat(page.consumerFilterInput().getLabelText())
                                    .as("Consumer filter label")
                                    .isEqualTo("Cerca per fruitore");
                            softly.assertThat(page.consumerFilterInput().read())
                                    .as("Consumer filter initial value")
                                    .isEmpty();
                            softly.assertThat(page.statusFilterInput().getLabelText())
                                    .as("Status filter label")
                                    .isEqualTo("Stato della richiesta");
                            softly.assertThat(page.statusFilterInput().read())
                                    .as("Status filter initial value")
                                    .isEmpty();

                            softly.assertThat(page.agreementsTable().get().isPresent())
                                    .as("Agreements table should be present")
                                    .isTrue();
                            softly.assertThat(page.agreementsTable().getColumnHeaders())
                                    .as("Agreements table headers")
                                    .containsExactly("E-service", "Fruitore", "Stato richiesta", "");

                            List<Integer> sizeValues = page.rowsPerPageSelector().getSizeValues();
                            softly.assertThat(sizeValues.size())
                                    .as("Rows per page selector should have more than one option")
                                    .isGreaterThan(1);
                            int initialSize = page.rowsPerPageSelector().getSelectedSize();
                            softly.assertThat(initialSize)
                                    .as("Rows per page should be initialized to the lowest value")
                                    .isEqualTo(sizeValues.get(0));

                            int nextSize = sizeValues.get(1);
                            boolean initialPaginationExists = page.pagination().exists();
                            int initialRowCount = page.agreementsTable().tBody().rows().size();

                            page.rowsPerPageSelector().setSize(nextSize);
                            int updatedRowCount = PollingUtils.pollUntil(
                                    () -> page.agreementsTable().tBody().rows().size(),
                                    updated -> {
                                        if (initialPaginationExists) {
                                            return updated > initialRowCount;
                                        }
                                        return page.rowsPerPageSelector().get()
                                                .map(el -> el.getText().trim())
                                                .filter(text -> !text.isEmpty())
                                                .map(Integer::parseInt)
                                                .map(size -> size == nextSize)
                                                .orElse(false);
                                    },
                                    Duration.ofSeconds(20),
                                    Duration.ofMillis(500),
                                    "Records affected by new pagination size have not been rendered yet"
                            );

                            page.rowsPerPageSelector().setSize(initialSize);
                            PollingUtils.pollUntil(
                                    () -> page.agreementsTable().tBody().rows().size(),
                                    updated -> updated == initialRowCount,
                                    Duration.ofSeconds(20),
                                    Duration.ofMillis(500),
                                    "Pagination size did not revert to initial value"
                            );

                            if (updatedRowCount > initialRowCount) {
                                softly.assertThat(page.pagination().exists())
                                        .as("Pagination should be displayed when more rows than the first page are available")
                                        .isTrue();
                            } else {
                                softly.assertThat(page.pagination().exists())
                                        .as("Pagination should not be required when all %s rows fit into a single page of %s elements", updatedRowCount, initialRowCount)
                                        .isFalse();
                            }

                            AgreementProducerPage.AgreementRow agreementRow = page.findAgreementRow(
                                    eservice.getName(),
                                    eservice.getActiveDescriptor().getVersion()
                            );
                            softly.assertThat(agreementRow.cellComponents().get(0).read().trim())
                                    .as("Agreement row e-service cell")
                                    .isEqualTo(expectedEServiceLabel);
                            softly.assertThat(agreementRow.cellComponents().get(1).read().trim())
                                    .as("Agreement row consumer cell")
                                    .isEqualTo(Tenant.COMUNE_DI_MILANO.getName());
                            softly.assertThat(agreementRow.statusChip().text().read().trim())
                                    .as("Agreement row status chip")
                                    .isEqualTo("in attesa di approvazione");
                            softly.assertThat(agreementRow.inspectLink().read().trim())
                                    .as("Agreement row inspect link text")
                                    .isBlank();
                            softly.assertThat(agreementRow.inspectLink().getHref())
                                    .as("Agreement row inspect link href")
                                    .contains("/erogazione/richieste/" + agreement.getId());
                        })
                )
        );
    }

    @Tag("work-item:QA-17502")
    @TestFactory
    Stream<DynamicTest> noResultOnConsumerAgreementPageContract() {
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(
                        AgreementProducerPage.class,
                        "?eservicesIds=11111111-1111-1111-1111-111111111111"
                )
                .tests(noResultContractScenarios());
    }

    private Stream<WebScenario<AgreementProducerPage>> noResultContractScenarios() {
        return Stream.of(
                new WebScenario<>(
                        "Consumer agreements list page hides the rows per page selector",
                        page -> {
                        },
                        page -> assertSoftly(softly -> {
                            softly.assertThat(page.noResultMessage().read()).isEqualTo("Questa ricerca non ha prodotto risultati");
                            softly.assertThat(page.rowsPerPageSelector().exists()).isFalse();
                            softly.assertThat(page.pagination().exists()).isFalse();
                        })
                )
        );
    }
}

