package it.pagopa.send.b2b.infrastructure.config;

import it.pagopa.send.generated.openapi.clients.delivery.external.b2b.pa.ApiClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeliveryExternalPaRestApiClientConfig {

    @Bean("deliveryExternalPaApiClient")
    public ApiClient deliveryExternalPaApiClient(
            DeliveryExternalPaRequestSpecFactory requestSpecFactory
    ) {
        return ApiClient.api(
                ApiClient.Config.apiConfig()
                        .reqSpecSupplier(requestSpecFactory::create)
        );
    }
}