package it.pagopa.send.campaign.infrastructure.config;

import it.pagopa.send.generated.openapi.clients.informal.statisticscampaign.ApiClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CampaignRestApiClientConfig {

    @Bean("campaignApiClient")
    public ApiClient campaignApiClient(CampaignRequestSpecFactory requestSpecFactory) {
        return ApiClient.api(ApiClient.Config.apiConfig().reqSpecSupplier(requestSpecFactory::create));
    }
}
