package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.delegation.domain.Delegation;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.m2m.eservice_template.infrastructure.FileDownloadMultipartUtils;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.mandate.infrastructure.ProducerDelegationDetailsPage;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome", "channel.web.headless=false"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebDelegationDetailsPageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    /**
     * Verifies that the ProducerDelegationDetailsPage shows the expected elements for the tenant administrator.
     */
    @TestFactory
    Stream<DynamicTest> ProducerDelegationDetailsPageContract() {
        EService eService = interopJourney
                .withProducer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .get(EService.class);
        Delegation delegation = interopJourney
                .createConsumerDelegation(TenantRef.of(Tenant.COMUNE_DI_POZZALLO.getOrganizationId()), eService.getRef())
                .get(Delegation.class);
        interopJourney
                .withConsumer(Tenant.COMUNE_DI_POZZALLO)
                .approveConsumerDelegation(delegation.getRef());
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(ProducerDelegationDetailsPage.class, delegation.getId().toString())
                .tests(contractScenarios());
    }

    private Stream<WebScenario<ProducerDelegationDetailsPage>> contractScenarios() {
        return Stream.of(
                new WebScenario<>(
                        "Delegation details page shows the expected content and filters",
                        page -> {
                        },
                        page -> assertSoftly(softly -> {
                                    FileDownloadMultipartUtils.createAndEmptyDownloadFolder();

                                    softly.assertThat(page.backToDelegationsButton().read())
                                            .as("Back to delegations button")
                                            .isEqualTo("Torna a deleghe");
                                    softly.assertThat(page.revokeButton().read())
                                            .as("Revoke button")
                                            .isEqualTo("Revoca");
                                    softly.assertThat(page.generalInfoSectionTitle().read())
                                            .as("General Info section title")
                                            .isEqualTo("Informazioni generali");
                                    softly.assertThat(page.eServiceLabel().read())
                                            .as("E-Service label")
                                            .isEqualTo("Nome e-service");
                                    softly.assertThat(page.eServiceLink().getHref())
                                            .as("E-service link")
                                            .isNotEmpty();
                                    softly.assertThat(page.providerLabel().read())
                                            .as("Provider label")
                                            .isEqualTo("Erogatore");
                                    softly.assertThat(page.providerValue().read())
                                            .as("Provider value")
                                            .isEqualTo("Comune di Milano");
                                    softly.assertThat(page.typeLabel().read())
                                            .as("Type label")
                                            .isEqualTo("Tipologia");
                                    softly.assertThat(page.typeValue().read())
                                            .as("Type value")
                                            .isEqualTo("Delega alla fruizione");
                                    softly.assertThat(page.delegateLabel().read())
                                            .as("Delegate label")
                                            .isEqualTo("Delegato");
                                    softly.assertThat(page.delegateValue().read())
                                            .as("Delegate value")
                                            .isEqualTo("Comune di Pozzallo");
                                    softly.assertThat(page.requestDateLabel().read())
                                            .as("Request date label")
                                            .isEqualTo("Data di richiesta");
                                    softly.assertThat(page.requestDateValue().read())
                                            .as("Request date value")
                                            .isEqualTo(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM uuuu", Locale.ITALIAN)));
                                    softly.assertThat(page.delegationStatusLabel().read())
                                            .as("Mandate status label")
                                            .isEqualTo("Stato della delega");
                                    softly.assertThat(page.delegationStatusChip().isSuccess())
                                            .as("Mandate status chip color")
                                            .isTrue();
                                    softly.assertThat(page.delegationStatusChip().text().read())
                                            .as("Mandate status chip value")
                                            .isEqualTo("attiva");
                                    softly.assertThat(page.downloadDelegationButton().read())
                                            .as("")
                                            .isEqualTo("Scarica il documento di delega");
                                    page.downloadDelegationButton().testDownload(5);
                                }
                        )));
    }
}
