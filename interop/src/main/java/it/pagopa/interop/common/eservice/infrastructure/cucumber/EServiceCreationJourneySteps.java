package it.pagopa.interop.common.eservice.infrastructure.cucumber;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.common.agreement.domain.AgreementApprovalPolicy;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.attribute.domain.Attributes;
import it.pagopa.interop.common.attribute.application.AttributeUseCase;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.application.EServiceRequestFactory;
import it.pagopa.interop.common.eservice.application.command.EServiceCreationCommand;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.eservice.domain.EServiceTechnology;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.attribute.domain.Attribute;
import it.pagopa.interop.common.eservice.infrastructure.cucumber.dto.EServicePreparationConfiguration;
import it.pagopa.interop.common.eservice.infrastructure.cucumber.dto.mapper.EServicePreparationConfigurationMapper;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.common.purpose.domain.PurposeVersionState;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class EServiceCreationJourneySteps {

    private final InteropJourney interopJourney;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private final EServiceRequestFactory eServiceRequestFactory;
    private final EServicePreparationConfigurationMapper eServicePreparationConfigurationMapper;
    private final EntityStore entityStore;
    private final AttributeUseCase attributeUseCase;

    @Given("un e-service pubblicato da/dal {tenant} con approvazione manuale delle richieste di fruizione")
    public void createPublishedEServiceWithManualAgreementApproval(Tenant producer) {
        interopJourney.createPublishedEServiceWithManualAgreementApproval(producer);
    }

    @Given("i seguenti e-service in bozza:")
    public void prepareEServicesForPublication(List<EServicePreparationConfiguration> configurations) {
        for (EServicePreparationConfiguration configuration : configurations) {
            EServiceCreationCommand command = eServiceRequestFactory.defaultCreationEServiceCommand();
            eServicePreparationConfigurationMapper.apply(configuration, command);

            interopJourney
                    .withProducer(configuration.getProducer(), UserRole.ADMIN)
                    .createEService(command);
            configureDescriptor(configuration, EServiceDescriptorState.DRAFT);
        }
    }

    @Given("i seguenti e-service pubblicati:")
    public void publishEServices(List<EServicePreparationConfiguration> configurations) {
        for (EServicePreparationConfiguration configuration : configurations) {
            EServiceCreationCommand command = eServiceRequestFactory.defaultCreationEServiceCommand();
            eServicePreparationConfigurationMapper.apply(configuration, command);

            interopJourney
                    .withProducer(configuration.getProducer(), UserRole.ADMIN)
                    .createEService(command);
            if (!configureDescriptor(configuration, EServiceDescriptorState.PUBLISHED)) {
                interopJourney.prepareEServiceDescriptorForPublication(1).publishDescriptor(1);
            }
        }
    }

    private boolean configureDescriptor(EServicePreparationConfiguration configuration, EServiceDescriptorState state) {
        if (configuration.getDailyCallsTotal() == null && configuration.getDailyCallsPerConsumer() == null
                && configuration.getApprovalPolicy() == null) return false;
        interopJourney.updateDescriptor(update -> {
            if (configuration.getDailyCallsTotal() != null) update.dailyCallsTotal(configuration.getDailyCallsTotal());
            if (configuration.getDailyCallsPerConsumer() != null) update.dailyCallsPerConsumer(configuration.getDailyCallsPerConsumer());
            if (configuration.getApprovalPolicy() != null) update.agreementApprovalPolicy(switch (configuration.getApprovalPolicy()) {
                case "automatica" -> AgreementApprovalPolicy.AUTOMATIC;
                case "manuale" -> AgreementApprovalPolicy.MANUAL;
                default -> throw new IllegalArgumentException("Unknown approval policy: " + configuration.getApprovalPolicy());
            });
        }, state);
        return true;
    }

    @Given("un EService/eservice creato da/dal {tenant} con una richiesta di fruizione e una finalità associate da/dal {tenant}")
    public void createEServiceAndLinkAgreementAndPurpose(Tenant producer, Tenant consumer) {
        interopJourney
                .withProducer(producer)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .withConsumer(consumer)
                .linkAgreement(AgreementState.ACTIVE)
                .createPurpose(PurposeVersionState.ACTIVE);
    }

    @Given("un EService/eservice creato da/dal {tenant} con una richiesta di fruizione in stato ACTIVE e una finalità in stato {purposeState} associate da/dal {tenant}")
    public void createEServiceAndLinkAgreementAndPurpose(Tenant producer, PurposeVersionState purposeState, Tenant consumer) {
        interopJourney
                .withProducer(producer)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .withConsumer(consumer)
                .linkAgreement(AgreementState.ACTIVE)
                .createPurpose(purposeState);
    }

    @Given("un EService/eservice creato da/dal {tenant} con una richiesta di fruizione associata da/dal {tenant}")
    public void createEServiceAndLinkAgreement(Tenant producer, Tenant consumer) {
        interopJourney
                .withProducer(producer)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .withConsumer(consumer)
                .linkAgreement(AgreementState.ACTIVE);
    }

    @Given("un EService/eservice creato da/dal {tenant} con una richiesta di fruizione associata da/dal {tenant} in attesa di approvazione")
    public void createEServiceAndLinkAgreementInPending(Tenant producer, Tenant consumer) {
        EServiceCreationCommand creationCommand = eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false);
        interopJourney
                .withProducer(producer)
                .createEService(creationCommand, EServiceDescriptorState.DRAFT)
                .updateDescriptor(
                        command -> command.agreementApprovalPolicy(AgreementApprovalPolicy.MANUAL),
                        EServiceDescriptorState.PUBLISHED
                )
                .withConsumer(consumer)
                .linkAgreement(AgreementState.PENDING);
    }

    @Given("un EService/eservice creato da/dal {tenant} con un descrittore divenuto DEPRECATED/deprecato dopo la fruizione di/del {tenant}")
    @Given("un EService/eservice creato da/dal {tenant} con una versione divenuta DEPRECATED/deprecata dopo la fruizione di/del {tenant}")
    public void createDeprecatedEServiceDescriptor(Tenant producer, Tenant consumer) {
        interopJourney
                .withProducer(producer)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .withConsumer(consumer)
                .linkAgreement(AgreementState.ACTIVE)
                .withProducer(producer)
                .addDescriptor(EServiceDescriptorState.PUBLISHED)
                .waitUntilEService(eservice -> eservice.getDescriptors().get(0).getState() == EServiceDescriptorState.DEPRECATED);
    }

    @Given("un EService creato dal {tenant} con una versione divenuta deprecata dopo la fruizione di {tenant} ed EService in archiviazione")
    public void createDeprecatedAndArchivedEserviceDescriptor(Tenant producer, Tenant consumer) {
        interopJourney
                .withProducer(producer)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .withConsumer(consumer)
                .linkAgreement(AgreementState.ACTIVE)
                .withProducer(producer)
                .addDescriptor(EServiceDescriptorState.PUBLISHED)
                .waitUntilEService(eservice -> eservice.getDescriptors().get(0).getState() == EServiceDescriptorState.DEPRECATED)
                .archiveEService(GracePeriodDays.NUMBER_60);
    }

    @Given("un e-service (in ){eServiceDescriptorState}, creato dal {tenant}, con un attributo certificato e una soglia personalizzata per fruitore pari a {int}")
    public void createEService(EServiceDescriptorState state, Tenant producer, int customThreshold, DataTable defaultThresholds) {

        Map<String, Integer> thresholdsMap = defaultThresholds.asMap(String.class, Integer.class);

        interopJourney
                .withProducer(producer)
                .createCertifiedAttribute()
                .createEService(EServiceDescriptorState.DRAFT)
                .updateDescriptorWithContextAttributes(
                        config -> config
                                .dailyCallsPerConsumer(thresholdsMap.get("consumerThreshold"))
                                .dailyCallsTotal(thresholdsMap.get("totalThreshold")),
                        customThreshold,
                        state
                )
                .waitUntilEService(eService ->
                        eService.getLatestDescriptor().getState() == state
                );
    }

    @Given("un e-service (in ){eServiceDescriptorState}, creato da/dal {tenant}, con l'attributo certificato {string}")
    public void createEService(EServiceDescriptorState state, Tenant producer, String attributeName) {
        interopJourney.withProducer(producer);
        Attribute attribute = attributeUseCase.getCertifiedAttributeByName(attributeName);

        interopJourney
                .createEService(EServiceDescriptorState.DRAFT)
                .updateDescriptor(
                        command -> command.attributes(Attributes.builder().certified(attribute).build()),
                        state
                )
                .waitUntilEService(eService -> eService.getLatestDescriptor().getState() == state);
    }

    @Given("un e-service in stato {eServiceDescriptorState}, creato dal {tenant}, con soglie base:")
    public void createEServiceWithBaseThresholds(
            EServiceDescriptorState state,
            Tenant producer,
            DataTable baseThresholds
    ) {
        Map<String, Integer> thresholdsMap = baseThresholds.asMap(String.class, Integer.class);

        interopJourney
                .withProducer(producer)
                .createEService(EServiceDescriptorState.DRAFT)
                .updateDescriptor(
                        command -> command
                                .dailyCallsPerConsumer(thresholdsMap.get("consumerThreshold"))
                                .dailyCallsTotal(thresholdsMap.get("totalThreshold")),
                        state
                );
    }

    @Given("una nuova versione dell'e-service in {eServiceDescriptorState}, creata dal {tenant}, con un attributo certificato e una soglia personalizzata per fruitore pari a {int}")
    public void createNewInstanceDraftEService(EServiceDescriptorState state, Tenant producer, int customThreshold, DataTable defaultThresholds) {
        Map<String, Integer> thresholdsMap = defaultThresholds.asMap(String.class, Integer.class);

        interopJourney
                .withProducer(producer)
                .createCertifiedAttribute()
                .createEService(EServiceDescriptorState.DRAFT)
                .updateDescriptorWithContextAttributes(
                        config -> config
                                .dailyCallsPerConsumer(thresholdsMap.get("consumerThreshold"))
                                .dailyCallsTotal(thresholdsMap.get("totalThreshold")),
                        customThreshold,
                        EServiceDescriptorState.PUBLISHED
                )
                .waitUntilEService(eService ->
                        eService.getLatestDescriptor().getState() == EServiceDescriptorState.PUBLISHED
                )
                .addDescriptor(state)
                .waitUntilEService(eService ->
                        eService.getDescriptors().size() == 2 && eService.getLatestDescriptor().getState() == state
                );
    }
}
