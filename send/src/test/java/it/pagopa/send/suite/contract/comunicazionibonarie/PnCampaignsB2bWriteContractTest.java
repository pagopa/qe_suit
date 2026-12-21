package it.pagopa.send.suite.contract.comunicazionibonarie;

import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.ApiClient;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.NewCampaignRequestV1;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.UpdateOpenCampaignRequestV1;
import it.pagopa.send.pncampaigns.infrastructure.PnCampaignsB2bRequestFactory;
import it.pagopa.send.pncampaigns.infrastructure.config.PnCampaignsB2bApiContractConfig;
import it.pagopa.send.pncampaigns.infrastructure.config.PnCampaignsB2bClientConfig;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                PnCampaignsB2bClientConfig.class,
                PnCampaignsB2bApiContractConfig.class
        },
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@EnabledIfSystemProperty(
        named = "pn.campaign.api.contract.base-url",
        matches = "base-url"
)
public class PnCampaignsB2bWriteContractTest {

    private static final Consumer<Response> EXPECT_BAD_REQUEST =
            response -> response.then().statusCode(400);
    private static final Consumer<Response> EXPECT_NOT_FOUND =
            response -> assertThat(response.statusCode()).isIn(400, 404);

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final UserProvider userProvider;
    private final PnCampaignsB2bRequestFactory requestFactory;
    private final String workflowId;
    private final String taxonomyCode;
    private final String openCampaignId;

    public PnCampaignsB2bWriteContractTest(
            @Qualifier("pnCampaignsB2bApiClient") ApiClient apiClient,
            @Qualifier("pnCampaignsB2bHttpContractValidator") SendHttpContractValidator validator,
            UserProvider userProvider,
            PnCampaignsB2bRequestFactory requestFactory,
            @Value("${pn.campaign.contract.workflow-id:}") String workflowId,
            @Value("${pn.campaign.contract.taxonomy-code:}") String taxonomyCode,
            @Value("${pn.campaign.contract.open-campaign-id:}") String openCampaignId
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.userProvider = userProvider;
        this.requestFactory = requestFactory;
        this.workflowId = workflowId;
        this.taxonomyCode = taxonomyCode;
        this.openCampaignId = openCampaignId;
    }

    @Tag("live-contract")
    @Tag("work-item:QA-20158")
    @EnabledIfSystemProperty(named = "pn.campaign.contract.create-fixture-ready", matches = "true")
    @TestFactory
    Stream<DynamicTest> createCampaignRejectsMissingRequiredFields() {
        User sender = userProvider.resolve(UserAlias.COMUNE_1);
        String campaignId = requestFactory.newCampaignId();
        NewCampaignRequestV1 baseline = requestFactory.newCampaignRequest(
                campaignId,
                "QE contract " + UUID.randomUUID(),
                requireProperty(workflowId, "pn.campaign.contract.workflow-id"),
                requireProperty(taxonomyCode, "pn.campaign.contract.taxonomy-code")
        );
        List<TargetExpression<NewCampaignRequestV1>> requiredFields = List.of(
                NewCampaignRequestV1::getCampaignId,
                NewCampaignRequestV1::getTitle,
                NewCampaignRequestV1::getWorkflowId,
                NewCampaignRequestV1::getTaxonomyCode
        );

        return validator.as(sender)
                .apiCall(() -> apiClient.campaign().createNewCampaignV1()
                        .xPagopaPnCxIdHeader(sender.getOrganizationId()))
                .payload(() -> baseline)
                .targets(FuzzScenario.REMOVED, EXPECT_BAD_REQUEST, requiredFields)
                .targets(FuzzScenario.REPLACED_WITH_NULL, EXPECT_BAD_REQUEST, requiredFields)
                .tests();
    }

    @Tag("live-contract")
    @Tag("work-item:QA-20158")
    @EnabledIfSystemProperty(named = "pn.campaign.contract.patch-fixture-ready", matches = "true")
    @TestFactory
    Stream<DynamicTest> patchRejectsAnEmptyUpdate() {
        User sender = userProvider.resolve(UserAlias.COMUNE_1);
        String campaignId = requireProperty(openCampaignId, "pn.campaign.contract.open-campaign-id");
        TargetExpression<UpdateOpenCampaignRequestV1> title = UpdateOpenCampaignRequestV1::getTitle;

        return validator.as(sender)
                .apiCall(() -> apiClient.campaign().updateOpenCampaignV1()
                        .xPagopaPnCxIdHeader(sender.getOrganizationId()))
                .pathParams(() -> Map.of("campaignId", campaignId))
                .payload(() -> requestFactory.updateOpenCampaignRequest("QE contract no-op"))
                .targets(FuzzScenario.REMOVED, EXPECT_BAD_REQUEST, List.of(title))
                .targets(FuzzScenario.REPLACED_WITH_NULL, EXPECT_BAD_REQUEST, List.of(title))
                .tests();
    }

    @Tag("live-contract")
    @Tag("work-item:QA-20158")
    @TestFactory
    Stream<DynamicTest> activateCampaignDoesNotChangeAnUnknownCampaign() {
        User sender = userProvider.resolve(UserAlias.COMUNE_1);
        return unknownCampaignPathCases(
                sender,
                () -> apiClient.campaign().activateCampaignV1()
                        .xPagopaPnCxIdHeader(sender.getOrganizationId())
        );
    }

    @Tag("live-contract")
    @Tag("work-item:QA-20158")
    @TestFactory
    Stream<DynamicTest> closeCampaignDoesNotChangeAnUnknownCampaign() {
        User sender = userProvider.resolve(UserAlias.COMUNE_1);
        return unknownCampaignPathCases(
                sender,
                () -> apiClient.campaign().closeCampaignV1()
                        .xPagopaPnCxIdHeader(sender.getOrganizationId())
        );
    }

    private Stream<DynamicTest> unknownCampaignPathCases(
            User sender,
            Supplier<?> operationFactory
    ) {
        String unknownCampaignId = "qe-contract-missing-" + UUID.randomUUID();
        TargetExpression<Map<String, String>> campaignId =
                params -> params.get("campaignId");

        return validator.as(sender)
                .apiCall(operationFactory)
                .pathParams(() -> Map.of("campaignId", unknownCampaignId))
                .targets(FuzzScenario.REMOVED, EXPECT_NOT_FOUND, List.of(campaignId))
                .targets(FuzzScenario.REPLACED_WITH_NULL, EXPECT_NOT_FOUND, List.of(campaignId))
                .tests();
    }

    private static String requireProperty(String value, String propertyName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Configurare la proprietà richiesta: " + propertyName);
        }
        return value;
    }
}
