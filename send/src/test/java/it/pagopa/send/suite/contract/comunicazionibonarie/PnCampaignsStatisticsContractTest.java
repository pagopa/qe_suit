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
import it.pagopa.send.generated.openapi.clients.pncampaignsprivate.ApiClient;
import it.pagopa.send.pncampaigns.infrastructure.config.PnCampaignsApiContractConfig;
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
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, PnCampaignsApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@EnabledIfSystemProperty(
        named = "pn.campaign.private.api.base-url",
        matches = "http://localhost:8886"
)
public class PnCampaignsStatisticsContractTest {

    private static final String SENDER_ID_HEADER = "senderId";

    private static final Consumer<Response> EXPECT_NOT_FOUND =
            response -> assertThat(response.statusCode()).isIn(400, 404);

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final UserProvider userProvider;
    private final String campaignId;

    public PnCampaignsStatisticsContractTest(
            @Qualifier("pnCampaignsApiClient") ApiClient apiClient,
            @Qualifier("pnCampaignsHttpContractValidator") SendHttpContractValidator validator,
            UserProvider userProvider,
            @Value("${pn.campaign.contract.statistics-campaign-id:MessaMoraMonitor}") String campaignId
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.userProvider = userProvider;
        this.campaignId = campaignId;
    }

    @Tag("live-contract")
    @Tag("work-item:QA-20158")
    @TestFactory
    Stream<DynamicTest> getCampaignStatisticsRejectsMissingCampaignId() {
        User sender = userProvider.resolve(UserAlias.COMUNE_1);
        TargetExpression<Map<String, String>> target = params -> params.get("campaignId");

        return validator.as(sender)
                .apiCall(() -> apiClient.campaignStatistics().getCampaignStatistics()
                        .xPagopaPnCxIdHeader(sender.getOrganizationId())
                        .reqSpec(request -> request.addHeader(SENDER_ID_HEADER, sender.getOrganizationId())))
                .pathParams(() -> Map.of("campaignId", campaignId))
                .targets(FuzzScenario.REMOVED, EXPECT_NOT_FOUND, List.of(target))
                .targets(FuzzScenario.REPLACED_WITH_NULL, EXPECT_NOT_FOUND, List.of(target))
                .tests();
    }
}
