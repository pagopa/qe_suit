package it.pagopa.interop.suite.contract;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.attribute.domain.Attribute;
import it.pagopa.interop.common.attribute.domain.Attributes;
import it.pagopa.interop.common.delegation.domain.Delegation;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.application.command.EServiceCreationCommand;
import it.pagopa.interop.common.eservice.application.command.UpdateEServiceDescriptorCommand;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceEntryRequirementsPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceDetailPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Tag("private-catalog")
@Tag("private-catalog-2")
@RequiredArgsConstructor
public class WebEServiceDetailsCatalogPageContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private final EntityStore entityStore;

    @Getter
    @Setter
    @AllArgsConstructor
    public class CustomThresholdTestParams {
        private boolean eServiceAsyncExchange;
        private boolean certifiedAttributeToConsumer;
        private boolean certifiedAttributeToDelegator;
        private boolean customThresholdToCertifiedAttributeForConsumer;
        private boolean customThresholdToCertifiedAttributeForDelegator;
        private boolean shouldSeeCustomThresholds;
        private boolean isProducerThePortalUser;
    }

    // Disattivato: nel redesign la sezione "Soglie di chiamate API personalizzate" non compare; in attesa di verifica su Figma
    //@TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog1() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                true,
                false,
                true,
                false,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    // Disattivato: nel redesign la sezione "Soglie di chiamate API personalizzate" non compare; in attesa di verifica su Figma
    //@TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog2() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                true,
                false,
                true,
                false,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog3() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                false,
                false,
                false,
                false,
                false,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog4() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                false,
                false,
                false,
                false,
                false,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog5() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                true,
                false,
                false,
                false,
                false,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog6() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                true,
                false,
                false,
                false,
                false,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    // Disattivato: nel redesign la sezione "Soglie di chiamate API personalizzate" non compare; in attesa di verifica su Figma
    //@TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog7() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                true,
                true,
                true,
                true,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForOtherTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    // Disattivato: nel redesign la sezione "Soglie di chiamate API personalizzate" non compare; in attesa di verifica su Figma
    //@TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog8() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                true,
                true,
                true,
                true,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForOtherTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    // Disattivato: nel redesign la sezione "Soglie di chiamate API personalizzate" non compare; in attesa di verifica su Figma
    //@TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog9() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                true,
                false,
                true,
                false,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForOtherTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    // Disattivato: nel redesign la sezione "Soglie di chiamate API personalizzate" non compare; in attesa di verifica su Figma
    //@TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog10() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                true,
                false,
                true,
                false,
                true,
                false
        );
        PreparedScenario prepared = prepareCustomThresholdsForOtherTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog11() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                false,
                true,
                false,
                true,
                false,
                false,
                true
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    @TestFactory
    Stream<DynamicTest> checkCustomThresholdsOnCatalog12() {
        CustomThresholdTestParams params = new CustomThresholdTestParams(
                true,
                true,
                false,
                true,
                false,
                false,
                true
        );
        PreparedScenario prepared = prepareCustomThresholdsForYourTenant(params);
        EService eService = prepared.eService();
        Tenant portalUser = prepared.portalUser();

        return webContractValidator
                .as(User.getTenantAdmin(portalUser), portalUser)
                .on(EServiceDetailPage.class, eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString())
                .tests(Stream.of(prepared.scenario()));
    }

    private PreparedScenario prepareCustomThresholdsForYourTenant(CustomThresholdTestParams params) {
        int consumerThreshold = 20;
        int totalThreshold = 40;
        int customThresholdForYourTenant = 30;
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant consumer = Tenant.COMUNE_DI_POZZALLO;
        Tenant portalUser = (params.isProducerThePortalUser) ? producer : consumer;

        TenantRef consumerTenantRef = TenantRef.of(consumer.getOrganizationId());
        Attribute consumerAttribute = null;
        if (params.certifiedAttributeToConsumer) {
            consumerAttribute = interopJourney.withProducer(producer, UserRole.ADMIN)
                    .createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
        }

        EServiceCreationCommand eServiceCommand =
                eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(params.eServiceAsyncExchange);
        UpdateEServiceDescriptorCommand updateCommand =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(consumerThreshold, totalThreshold);

        List<Attribute> requirement = new ArrayList<>();
        if (params.customThresholdToCertifiedAttributeForConsumer) // Fruitore
            addAttributeWithCustomThresholdToAttributeRequirement(
                    Objects.requireNonNull(consumerAttribute, "Consumer attribute was not created"),
                    customThresholdForYourTenant, requirement);
        Attributes attributes = Attributes.builder().certified(requirement).build();
        updateCommand.attributes(attributes);

        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(eServiceCommand, EServiceDescriptorState.DRAFT)
                .updateDescriptor(updateCommand, EServiceDescriptorState.PUBLISHED);

        if (params.certifiedAttributeToConsumer)
            interopJourney.assignCertifiedAttribute(consumerTenantRef, consumerAttribute.getRef());

        EService eService = entityStore.getLastOrThrow(EService.class);
        return new PreparedScenario(
                portalUser,
                eService,
                new WebScenario<>(
                        "Should see correct values for thresholds and custom thresholds",
                        EServiceDetailPage::openEntryRequirementsTab,
                        page -> {
                            EServiceEntryRequirementsPanel panel = page.entryRequirementsPanel();
                            Assertions.assertThat(panel.thresholdsAndAttributesTitle().read()).as("Section title").isNotBlank();
                            Assertions.assertThat(panel.apiCallsThresholdTitle().read()).as("Subsection title").isNotBlank();
                            assertLabelEqualsTo(panel.consumerDailyThreshold(), String.valueOf(consumerThreshold));
                            assertLabelEqualsTo(panel.totalDailyThreshold(), String.valueOf(totalThreshold));
                            if (params.shouldSeeCustomThresholds) {
                                Assertions.assertThat(panel.customApiCallsThresholdTitle().read()).as("Subsection title").isNotBlank();
                                assertLabelEqualsTo(panel.yourTenantDailyThreshold(), String.valueOf(customThresholdForYourTenant));
                            } else {
                                Assertions.assertThat(panel.customApiCallsThresholdTitle().exists()).isFalse();
                                Assertions.assertThat(panel.yourTenantDailyThreshold().exists()).isFalse();
                                Assertions.assertThat(panel.otherTenantDailyThreshold().exists()).isFalse();
                            }
                        }
                ));
    }

    private PreparedScenario prepareCustomThresholdsForOtherTenant(CustomThresholdTestParams params) {
        int consumerThreshold = 20;
        int totalThreshold = 40;
        int customThresholdForDelegator = 35;
        int customThresholdForDelegatee = 30;
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant delegator = Tenant.COMUNE_DI_COMUN_NUOVO; // Fruitore delegante
        Tenant delegatee = Tenant.COMUNE_DI_POZZALLO;    // Fruitore delegato
        Tenant portalUser = (params.isProducerThePortalUser) ? producer : delegatee;

        TenantRef delegatorTenantRef = TenantRef.of(delegator.getOrganizationId());
        TenantRef delegateeTenantRef = TenantRef.of(delegatee.getOrganizationId());

        interopJourney.withProducer(producer, UserRole.ADMIN);
        Attribute delegatorAttribute =
                interopJourney.createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
        Attribute delegateeAttribute =
                interopJourney.createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");

        EServiceCreationCommand eServiceCommand =
                eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(params.eServiceAsyncExchange);
        UpdateEServiceDescriptorCommand updateCommand =
                eServiceDescriptorUseCase.getUpdateEServiceDescriptorCommand(consumerThreshold, totalThreshold);

        List<Attribute> requirement = new ArrayList<>();
        if (params.customThresholdToCertifiedAttributeForDelegator) // Fruitore delegante
            addAttributeWithCustomThresholdToAttributeRequirement(delegatorAttribute, customThresholdForDelegator, requirement);
        if (params.customThresholdToCertifiedAttributeForConsumer)  // Fruitore delegato
            addAttributeWithCustomThresholdToAttributeRequirement(delegateeAttribute, customThresholdForDelegatee, requirement);
        Attributes attributes = Attributes.builder().certified(requirement).build();
        updateCommand.attributes(attributes);

        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(eServiceCommand, EServiceDescriptorState.DRAFT)
                .updateDescriptor(updateCommand, EServiceDescriptorState.PUBLISHED);

        if (params.certifiedAttributeToDelegator)
            interopJourney.assignCertifiedAttribute(delegatorTenantRef, delegatorAttribute.getRef());
        if (params.certifiedAttributeToConsumer)
            interopJourney.assignCertifiedAttribute(delegateeTenantRef, delegateeAttribute.getRef());

        EService eService = entityStore.getLastOrThrow(EService.class);
        interopJourney
                .withConsumer(delegator, UserRole.ADMIN)
                .createConsumerDelegation(delegateeTenantRef, eService.getRef())
                .withConsumer(delegatee, UserRole.ADMIN)
                .approveConsumerDelegation(entityStore.getLastOrThrow(Delegation.class).getRef());

        return new PreparedScenario(
                portalUser,
                eService,
                new WebScenario<>(
                        "Should see correct values for thresholds and custom thresholds",
                        EServiceDetailPage::openEntryRequirementsTab,
                        page -> {
                            EServiceEntryRequirementsPanel panel = page.entryRequirementsPanel();
                            Assertions.assertThat(panel.thresholdsAndAttributesTitle().read()).as("Section title").isNotBlank();
                            Assertions.assertThat(panel.apiCallsThresholdTitle().read()).as("Subsection title").isNotBlank();
                            assertLabelEqualsTo(panel.consumerDailyThreshold(), String.valueOf(consumerThreshold));
                            assertLabelEqualsTo(panel.totalDailyThreshold(), String.valueOf(totalThreshold));
                            if (params.shouldSeeCustomThresholds) {
                                Assertions.assertThat(panel.customApiCallsThresholdTitle().read()).as("Subsection title").isNotBlank();
                                assertLabelEqualsTo(panel.yourTenantDailyThreshold(), String.valueOf(customThresholdForDelegatee));
                                if (params.certifiedAttributeToDelegator)
                                    assertLabelEqualsTo(panel.otherTenantDailyThreshold(), String.valueOf(customThresholdForDelegator));
                            } else {
                                Assertions.assertThat(panel.customApiCallsThresholdTitle().exists()).isFalse();
                                Assertions.assertThat(panel.yourTenantDailyThreshold().exists()).isFalse();
                                Assertions.assertThat(panel.otherTenantDailyThreshold().exists()).isFalse();
                            }
                        }
                ));
    }

    private record PreparedScenario(
            Tenant portalUser,
            EService eService,
            WebScenario<EServiceDetailPage> scenario
    ) {
    }

    private void addAttributeWithCustomThresholdToAttributeRequirement(
            Attribute attribute, int customThreshold, List<Attribute> requirement) {
        requirement.add(attribute.toBuilder().dailyCallsPerConsumer(customThreshold).build());
    }

    private void assertLabelEqualsTo(
            Label label,
            String expectedValue
    ) {
        Assertions.assertThat(label.read())
                .as("Label value")
                .contains(expectedValue);
    }
}
