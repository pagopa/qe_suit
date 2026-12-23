package it.pagopa.interop.suite.contract;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.infrastructure.fuzzing.PersonalDataSample;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataField;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.infrastructure.contract.InteropHttpContractValidator;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.generated.openapi.clients.m2m.v3.ApiClient;
import it.pagopa.interop.generated.openapi.clients.m2m.v3.model.AgreementApprovalPolicy;
import it.pagopa.interop.generated.openapi.clients.m2m.v3.model.DescriptorSeedForEServiceCreation;
import it.pagopa.interop.generated.openapi.clients.m2m.v3.model.EServiceDescriptionUpdateSeed;
import it.pagopa.interop.generated.openapi.clients.m2m.v3.model.EServiceDraftUpdateSeed;
import it.pagopa.interop.generated.openapi.clients.m2m.v3.model.EServiceMode;
import it.pagopa.interop.generated.openapi.clients.m2m.v3.model.EServiceNameUpdateSeed;
import it.pagopa.interop.generated.openapi.clients.m2m.v3.model.EServiceSeed;
import it.pagopa.interop.generated.openapi.clients.m2m.v3.model.EServiceTechnology;
import it.pagopa.interop.m2m.kernel.domain.M2MRole;
import it.pagopa.interop.m2m.v3.infrastructure.config.M2Mv3ApiContractConfig;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static it.pagopa.interop.common.infrastructure.contract.PersonalDataContractSupport.m2mRejectsPersonalData;
import static it.pagopa.utils.RandomUtils.randomAlphanumericName;
import static org.hamcrest.Matchers.is;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, M2Mv3ApiContractConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class M2Mv3EServiceContractTest {
    private final ApiClient apiClient;
    private final InteropHttpContractValidator validator;
    private final InteropJourney journey;
    private final CurrentChannel<Channel> currentChannel;
    private final ObjectMapper objectMapper;

    public M2Mv3EServiceContractTest(
            ApiClient apiClient,
            @Qualifier("m2mV3InteropHttpContractValidator") InteropHttpContractValidator validator,
            InteropJourney journey,
            CurrentChannel<Channel> currentChannel,
            ObjectMapper objectMapper
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.journey = journey;
        this.currentChannel = currentChannel;
        this.objectMapper = objectMapper;
        currentChannel.setCurrentChannel(Channel.M2M_V3);
    }

    @Tag("work-item:QA-19839")
    @TestFactory
    Stream<DynamicTest> createEService() {
        var stage = validator.as(Tenant.COMUNE_DI_MILANO, M2MRole.M2M_ADMIN)
                .apiCall(() -> apiClient.eservices().createEService())
                .payload(() -> onM2mChannel(M2Mv3EServiceContractTest::creationSeed));
        for (var sample : PersonalDataSample.values()) {
            stage
                .targets(sample.scenario(),
                        m2mRejectsPersonalData(objectMapper, "m2mV3.createEService", EServicePersonalDataField.NAME, sample),
                        List.of(EServiceSeed::getName))
                .targets(sample.scenario(),
                        m2mRejectsPersonalData(objectMapper, "m2mV3.createEService", EServicePersonalDataField.DESCRIPTION, sample),
                        List.of(EServiceSeed::getDescription));
        }
        return stage.tests();
    }

    @Tag("work-item:QA-19839")
    @TestFactory
    Stream<DynamicTest> updateDraftEService() {
        var stage = validator.as(Tenant.COMUNE_DI_MILANO, M2MRole.M2M_ADMIN)
                .apiCall(() -> apiClient.eservices().updateDraftEService())
                .pathParams(() -> Map.of("eserviceId", createEServiceId(EServiceDescriptorState.DRAFT)))
                .payload(() -> new EServiceDraftUpdateSeed().name(name()).description(description()));
        // The policy success status is 201, while this PATCH answers 200: an omitted field is left unchanged.
        // Null on name/description is rejected, as for the non-nullable fields of the BFF PATCH.
        for (var sample : PersonalDataSample.values()) {
            stage
                .targets(sample.scenario(),
                        m2mRejectsPersonalData(objectMapper, "m2mV3.updateDraftEService", EServicePersonalDataField.NAME, sample),
                        List.of(EServiceDraftUpdateSeed::getName))
                .targets(sample.scenario(),
                        m2mRejectsPersonalData(objectMapper, "m2mV3.updateDraftEService", EServicePersonalDataField.DESCRIPTION, sample),
                        List.of(EServiceDraftUpdateSeed::getDescription));
        }
        return stage
                .targets(FuzzScenario.REMOVED, expectStatus(200), DRAFT_UPDATE_FIELDS)
                .targets(FuzzScenario.REPLACED_WITH_NULL, expectStatus(400), DRAFT_NOT_NULLABLE_FIELDS)
                .targets(FuzzScenario.REPLACED_WITH_NULL, expectStatus(200), DRAFT_NULLABLE_FIELDS)
                .tests();
    }

    @Tag("work-item:QA-19839")
    @TestFactory
    Stream<DynamicTest> updatePublishedEServiceName() {
        var stage = validator.as(Tenant.COMUNE_DI_MILANO, M2MRole.M2M_ADMIN)
                .apiCall(() -> apiClient.eservices().updatePublishedEServiceName())
                .pathParams(() -> Map.of("eserviceId", createEServiceId(EServiceDescriptorState.PUBLISHED)))
                .payload(() -> new EServiceNameUpdateSeed().name(name()));
        for (var sample : PersonalDataSample.values()) {
            stage.targets(sample.scenario(),
                    m2mRejectsPersonalData(objectMapper, "m2mV3.updatePublishedEServiceName", EServicePersonalDataField.NAME, sample),
                    List.of(EServiceNameUpdateSeed::getName));
        }
        return stage.tests();
    }

    @Tag("work-item:QA-19839")
    @TestFactory
    Stream<DynamicTest> updatePublishedEServiceDescription() {
        var stage = validator.as(Tenant.COMUNE_DI_MILANO, M2MRole.M2M_ADMIN)
                .apiCall(() -> apiClient.eservices().updatePublishedEServiceDescription())
                .pathParams(() -> Map.of("eserviceId", createEServiceId(EServiceDescriptorState.PUBLISHED)))
                .payload(() -> new EServiceDescriptionUpdateSeed().description(description()));
        for (var sample : PersonalDataSample.values()) {
            stage.targets(sample.scenario(),
                    m2mRejectsPersonalData(objectMapper, "m2mV3.updatePublishedEServiceDescription", EServicePersonalDataField.DESCRIPTION, sample),
                    List.of(EServiceDescriptionUpdateSeed::getDescription));
        }
        return stage.tests();
    }

    private static final List<TargetExpression<EServiceDraftUpdateSeed>> DRAFT_UPDATE_FIELDS =
            List.of(EServiceDraftUpdateSeed::getName, EServiceDraftUpdateSeed::getDescription,
                    EServiceDraftUpdateSeed::getTechnology, EServiceDraftUpdateSeed::getMode,
                    EServiceDraftUpdateSeed::getIsSignalHubEnabled, EServiceDraftUpdateSeed::getIsConsumerDelegable,
                    EServiceDraftUpdateSeed::getIsClientAccessDelegable,
                    EServiceDraftUpdateSeed::getPersonalData, EServiceDraftUpdateSeed::getAsyncExchange
            );

    private static final List<TargetExpression<EServiceDraftUpdateSeed>> DRAFT_NOT_NULLABLE_FIELDS =
            List.of(EServiceDraftUpdateSeed::getName, EServiceDraftUpdateSeed::getDescription,
                    EServiceDraftUpdateSeed::getTechnology, EServiceDraftUpdateSeed::getMode,
                    EServiceDraftUpdateSeed::getIsSignalHubEnabled, EServiceDraftUpdateSeed::getIsConsumerDelegable,
                    EServiceDraftUpdateSeed::getIsClientAccessDelegable
            );

    private static final List<TargetExpression<EServiceDraftUpdateSeed>> DRAFT_NULLABLE_FIELDS =
            List.of(EServiceDraftUpdateSeed::getPersonalData, EServiceDraftUpdateSeed::getAsyncExchange);

    private static Consumer<Response> expectStatus(int status) {
        return response -> response.then().statusCode(is(status));
    }

    private UUID createEServiceId(EServiceDescriptorState state) {
        return onM2mChannel(() -> journey.switchChannel(Channel.BFF)
                .withProducer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .createEService(state)
                .get(EService.class)
                .getId());
    }

    /**
     * Leaves the executing thread on {@code M2M_V3} after setup, even if setup throws.
     * For example, a parallel {@code createEService} case may run on a worker that still has
     * the default {@code BFF} channel: without this step, the validator rejects the case before
     * authentication with "Expected channel M2M_V3, found BFF". For PATCH cases, the
     * {@code finally} block also switches back to M2M if creating the fixture via BFF throws.
     */
    private <T> T onM2mChannel(Supplier<T> setup) {
        try {
            return setup.get();
        } finally {
            currentChannel.setCurrentChannel(Channel.M2M_V3);
        }
    }

    private static EServiceSeed creationSeed() {
        return new EServiceSeed()
                .name(name())
                .description(description())
                .technology(EServiceTechnology.REST)
                .mode(EServiceMode.DELIVER)
                .descriptor(new DescriptorSeedForEServiceCreation()
                        .description("contract descriptor description")
                        .audience(List.of("QA"))
                        .voucherLifespan(60)
                        .dailyCallsPerConsumer(50)
                        .dailyCallsTotal(1000)
                        .agreementApprovalPolicy(AgreementApprovalPolicy.AUTOMATIC));
    }

    private static String name() {
        return randomAlphanumericName("contract", 20);
    }

    private static String description() {
        return randomAlphanumericName("contract description", 20);
    }
}
