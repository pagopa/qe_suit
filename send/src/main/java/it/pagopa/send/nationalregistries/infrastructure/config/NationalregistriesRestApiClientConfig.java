package it.pagopa.send.nationalregistries.infrastructure.config;

import it.pagopa.send.generated.openapi.clients.nationalregistries.ApiClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NationalregistriesRestApiClientConfig {

    @Bean("nationalRegistriesApiClient")
    public ApiClient nationalRegistriesApiClient(NationalregistriesRequestSpecFactory requestSpecFactory) {
        return ApiClient.api(ApiClient.Config.apiConfig().reqSpecSupplier(requestSpecFactory::create));
    }
}
