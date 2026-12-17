package it.pagopa.send.suite.contract.comunicazionibonarie;

import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.generated.openapi.clients.pncampaignsprivate.ApiClient;
import it.pagopa.send.generated.openapi.clients.pncampaignsprivate.api.CampaignsApi;
import it.pagopa.send.generated.openapi.clients.pncampaignsprivate.model.CampaignSearchResponse;
import it.pagopa.send.pncampaigns.infrastructure.config.PnCampaignsApiContractConfig;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, PnCampaignsApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class PnCampaignsContractTest {

    // Provisional: the discussion points to a header, while the pinned OpenAPI spec still says path parameter.
    private static final String SENDER_ID_HEADER = "senderId";

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final UserProvider userProvider;

    public PnCampaignsContractTest(
            @Qualifier("pnCampaignsApiClient") ApiClient apiClient,
            @Qualifier("pnCampaignsHttpContractValidator") SendHttpContractValidator validator,
            UserProvider userProvider
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.userProvider = userProvider;
    }

    @Tag("work-item:QA-20158")
    @TestFactory
    Stream<DynamicTest> getCampaignsBySender() {
        User sender = sender();
        String senderId = sender.getOrganizationId();
        String nextPagesKey = nextPagesKey(senderId);

        return validator.as(sender)
                .apiCall(() -> campaignsBySender(senderId))
                .queryParams(() -> Map.of("size", 1, "nextPagesKey", nextPagesKey))
                .tests();
    }

    @Tag("work-item:QA-20158")
    @TestFactory
    Stream<DynamicTest> getCampaign() {
        User sender = sender();
        String senderId = sender.getOrganizationId();
        String campaignId = firstCampaignId(senderId);
        TargetExpression<Map<String, String>> campaignIdTarget = params -> params.get("campaignId");

        return validator.as(sender)
                .apiCall(() -> campaignById(senderId))
                .pathParams(() -> Map.of("campaignId", campaignId))
                .targets(
                        Arrays.asList(FuzzScenario.values()),
                        response -> org.assertj.core.api.Assertions.assertThat(response.statusCode()).isIn(400, 404),
                        List.of(campaignIdTarget)
                )
                .queryParams(() -> Map.of("strongly", false))
                .tests();
    }

    private User sender() {
        return userProvider.resolve(UserAlias.COMUNE_1);
    }

    private String nextPagesKey(String senderId) {
        CampaignSearchResponse page = firstCampaignPage(senderId);
        if (!Boolean.TRUE.equals(page.getMoreResult())
                || page.getNextPagesKey() == null
                || page.getNextPagesKey().isBlank()) {
            throw new IllegalStateException(
                    "Il baseline deve restituire una nextPagesKey valida per il fuzzing della paginazione");
        }
        return page.getNextPagesKey();
    }

    private String firstCampaignId(String senderId) {
        CampaignSearchResponse page = firstCampaignPage(senderId);
        if (page.getResultsPage() == null || page.getResultsPage().isEmpty()) {
            throw new IllegalStateException("Il sender di test deve avere almeno una campagna");
        }
        return page.getResultsPage().get(0).getCampaignId();
    }

    private CampaignSearchResponse firstCampaignPage(String senderId) {
        return campaignsBySender(senderId)
                .sizeQuery(1)
                .executeAs(response -> response.then().statusCode(200).extract().response());
    }

    private CampaignsApi.GetCampaignsBySenderOper campaignsBySender(String senderId) {
        return apiClient.campaigns().getCampaignsBySender()
                .reqSpec(request -> request.addHeader(SENDER_ID_HEADER, senderId));
    }

    private CampaignsApi.GetCampaignOper campaignById(String senderId) {
        return apiClient.campaigns().getCampaign()
                .reqSpec(request -> request.addHeader(SENDER_ID_HEADER, senderId));
    }
}
