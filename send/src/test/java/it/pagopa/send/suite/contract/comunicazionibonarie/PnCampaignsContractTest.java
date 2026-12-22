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
import it.pagopa.send.pncampaigns.infrastructure.config.PnCampaignsApiContractConfig;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, PnCampaignsApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class PnCampaignsContractTest {

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final UserProvider userProvider;
    private final String campaignId;

    public PnCampaignsContractTest(
            @Qualifier("pnCampaignsApiClient") ApiClient apiClient,
            @Qualifier("pnCampaignsHttpContractValidator") SendHttpContractValidator validator,
            UserProvider userProvider,
            @Value("${pn.campaign.contract.private-campaign-id:}") String campaignId
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.userProvider = userProvider;
        this.campaignId = campaignId;
    }

    @Tag("work-item:QA-20158")
    @TestFactory
    Stream<DynamicTest> getCampaign() {
        User sender = userProvider.resolve(UserAlias.COMUNE_1);
        String fixtureCampaignId = requireCampaignId();
        TargetExpression<Map<String, String>> campaignIdTarget = params -> params.get("campaignId");

        return validator.as(sender)
                .apiCall(() -> apiClient.campaigns().getCampaign())
                .pathParams(() -> Map.of("campaignId", fixtureCampaignId))
                .targets(
                        List.of(FuzzScenario.values()),
                        response -> org.assertj.core.api.Assertions.assertThat(response.statusCode()).isIn(400, 404),
                        List.of(campaignIdTarget)
                )
                .queryParams(() -> Map.of("strongly", false))
                .tests();
    }

    private String requireCampaignId() {
        if (campaignId == null || campaignId.isBlank()) {
            throw new IllegalStateException(
                    "Configurare pn.campaign.contract.private-campaign-id con una campagna esistente");
        }
        return campaignId;
    }
}
