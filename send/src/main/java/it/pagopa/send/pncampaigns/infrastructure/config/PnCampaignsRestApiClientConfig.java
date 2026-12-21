package it.pagopa.send.pncampaigns.infrastructure.config;

import it.pagopa.send.generated.openapi.clients.pncampaignsprivate.ApiClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PnCampaignsRestApiClientConfig {

    @Bean("pnCampaignsApiClient")
    public ApiClient pnCampaignsApiClient(PnCampaignsRequestSpecFactory requestSpecFactory) {
        return ApiClient.api(ApiClient.Config.apiConfig().reqSpecSupplier(requestSpecFactory::create));
    }
}
