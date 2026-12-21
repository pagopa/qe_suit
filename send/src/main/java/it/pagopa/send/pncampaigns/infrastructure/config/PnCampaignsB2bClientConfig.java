package it.pagopa.send.pncampaigns.infrastructure.config;

import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.ApiClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class PnCampaignsB2bClientConfig {

    @Bean("pnCampaignsB2bApiClient")
    ApiClient pnCampaignsB2bApiClient(PnCampaignsB2bRequestSpecFactory requestSpecFactory) {
        return ApiClient.api(ApiClient.Config.apiConfig().reqSpecSupplier(requestSpecFactory::create));
    }
}
