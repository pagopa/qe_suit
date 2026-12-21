package it.pagopa.send.ioconnector.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// TODO: client generato
import it.pagopa.send.generated.openapi.clients.ioconnectorwebhook.ApiClient;

@Configuration
public class IoConnectorWebhookRestApiClientConfig {

    @Bean("ioConnectorWebhookApiClient")
    public ApiClient ioConnectorWebhookApiClient(IoConnectorWebhookRequestSpecFactory requestSpecFactory) {
        return ApiClient.api(ApiClient.Config.apiConfig().reqSpecSupplier(requestSpecFactory::create));
    }
}