package it.pagopa.send.radd.infrastructure.config;

import it.pagopa.send.generated.openapi.clients.raddregistry.ApiClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Client generato delle API B2B RADD di censimento dei punti di ritiro ({@code pn-radd-alt-registry-v2-external.yaml}).
 */
@Configuration
public class RaddAltRegistryRestApiClientConfig {

    @Bean("raddRegistryApiClient")
    public ApiClient raddRegistryApiClient(RaddAltRegistryRequestSpecFactory requestSpecFactory) {
        return ApiClient.api(ApiClient.Config.apiConfig().reqSpecSupplier(requestSpecFactory::create));
    }
}
