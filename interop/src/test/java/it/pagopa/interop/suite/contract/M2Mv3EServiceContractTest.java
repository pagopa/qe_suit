package it.pagopa.interop.suite.contract;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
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
import java.util.stream.Stream;

import static it.pagopa.interop.common.infrastructure.contract.PersonalDataContractSupport.descriptionAt;
import static it.pagopa.interop.common.infrastructure.contract.PersonalDataContractSupport.m2m;
import static it.pagopa.interop.common.infrastructure.contract.PersonalDataContractSupport.nameAt;
import static it.pagopa.utils.RandomUtils.randomAlphanumericName;
import static org.hamcrest.Matchers.is;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, M2Mv3ApiContractConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class M2Mv3EServiceContractTest {
    private final ApiClient apiClient;
    private final InteropHttpContractValidator validator;
    private final InteropJourney journey;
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
        this.objectMapper = objectMapper;
        currentChannel.setCurrentChannel(Channel.M2M_V3);
    }

    @Tag("work-item:QA-19839")
    @TestFactory
    Stream<DynamicTest> createEService() {
        var stage = validator.as(Tenant.COMUNE_DI_MILANO, M2MRole.M2M_ADMIN)
                .apiCall(() -> apiClient.eservices().createEService())
                .payload(M2Mv3EServiceContractTest::creationSeed);
        return m2m(stage, objectMapper, "m2mV3.createEService",
                nameAt(EServiceSeed::getName), descriptionAt(EServiceSeed::getDescription)).tests();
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
        return m2m(stage, objectMapper, "m2mV3.updateDraftEService",
                        nameAt(EServiceDraftUpdateSeed::getName), descriptionAt(EServiceDraftUpdateSeed::getDescription))
                .targets(FuzzScenario.REMOVED, expectStatus(200), DRAFT_UPDATE_FIELDS)
                .targets(FuzzScenario.REPLACED_WITH_NULL, expectStatus(400), DRAFT_UPDATE_FIELDS)
                .tests();
    }

    @Tag("work-item:QA-19839")
    @TestFactory
    Stream<DynamicTest> updatePublishedEServiceName() {
        var stage = validator.as(Tenant.COMUNE_DI_MILANO, M2MRole.M2M_ADMIN)
                .apiCall(() -> apiClient.eservices().updatePublishedEServiceName())
                .pathParams(() -> Map.of("eserviceId", createEServiceId(EServiceDescriptorState.PUBLISHED)))
                .payload(() -> new EServiceNameUpdateSeed().name(name()));
        return m2m(stage, objectMapper, "m2mV3.updatePublishedEServiceName",
                nameAt(EServiceNameUpdateSeed::getName)).tests();
    }

    @Tag("work-item:QA-19839")
    @TestFactory
    Stream<DynamicTest> updatePublishedEServiceDescription() {
        var stage = validator.as(Tenant.COMUNE_DI_MILANO, M2MRole.M2M_ADMIN)
                .apiCall(() -> apiClient.eservices().updatePublishedEServiceDescription())
                .pathParams(() -> Map.of("eserviceId", createEServiceId(EServiceDescriptorState.PUBLISHED)))
                .payload(() -> new EServiceDescriptionUpdateSeed().description(description()));
        return m2m(stage, objectMapper, "m2mV3.updatePublishedEServiceDescription",
                descriptionAt(EServiceDescriptionUpdateSeed::getDescription)).tests();
    }

    private static final List<TargetExpression<EServiceDraftUpdateSeed>> DRAFT_UPDATE_FIELDS =
            List.of(EServiceDraftUpdateSeed::getName, EServiceDraftUpdateSeed::getDescription);

    private static Consumer<Response> expectStatus(int status) {
        return response -> response.then().statusCode(is(status));
    }

    private UUID createEServiceId(EServiceDescriptorState state) {
        return journey.switchChannel(Channel.BFF)
                .withProducer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .createEService(state)
                .resetChannel(Channel.M2M_V3)
                .get(EService.class)
                .getId();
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
