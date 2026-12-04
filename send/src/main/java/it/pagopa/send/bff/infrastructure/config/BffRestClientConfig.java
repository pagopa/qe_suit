package it.pagopa.send.bff.infrastructure.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import it.pagopa.send.generated.openapi.clients.bff.ApiClient;
import it.pagopa.send.generated.openapi.clients.bff.JacksonObjectMapper;
import it.pagopa.send.generated.openapi.clients.bff.api.NotificationSentApi;
import it.pagopa.send.generated.openapi.clients.bff.apikeys.api.ApiKeysApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BffRestClientConfig {

    @Value("${bff.api.base-url}")
    private String basePath;

    @Value("${bff.api.bearer-token}")
    private String bearerToken;

    // la spec delle API Key ha già "/bff" nei percorsi: la base è quella della webapi, come per deleghe e campagne
    @Value("${webapi.base-url}")
    private String webapiBaseUrl;

    /**
     * Client BFF con autenticazione per utenza: il {@code reqSpecSupplier} viene risolto a ogni
     * costruzione di operazione, cosi' il token segue l'utenza in sessione sul thread corrente.
     * Usato dai contract test di autorizzazione; il bean {@link #notificationSentApi()} resta
     * invariato per i flussi preesistenti, che usano il token statico del profilo.
     */
    @Bean
    public ApiClient bffApiClient(BffRequestSpecFactory requestSpecFactory) {
        return ApiClient.api(ApiClient.Config.apiConfig()
                .reqSpecSupplier(requestSpecFactory::create));
    }

    @Bean
    public NotificationSentApi notificationSentApi() {
        ApiClient.Config config = ApiClient.Config.apiConfig()
                .reqSpecSupplier(() -> new RequestSpecBuilder()
                        .setBaseUri(basePath)
                        .setConfig(RestAssuredConfig.config()
                                .objectMapperConfig(ObjectMapperConfig.objectMapperConfig()
                                        .defaultObjectMapper(JacksonObjectMapper.jackson())))
                        .addHeader("Authorization", "Bearer " + bearerToken));

        return ApiClient.api(config).notificationSent();
    }

    @Bean
    public ApiKeysApi apiKeysApi() {
        it.pagopa.send.generated.openapi.clients.bff.apikeys.ApiClient.Config config =
                it.pagopa.send.generated.openapi.clients.bff.apikeys.ApiClient.Config.apiConfig()
                        .reqSpecSupplier(() -> new RequestSpecBuilder()
                                .setBaseUri(webapiBaseUrl)
                                .setConfig(RestAssuredConfig.config()
                                        .objectMapperConfig(ObjectMapperConfig.objectMapperConfig()
                                                .defaultObjectMapper(it.pagopa.send.generated.openapi.clients.bff.apikeys.JacksonObjectMapper.jackson())))
                                .addHeader("Authorization", "Bearer " + bearerToken));

        return it.pagopa.send.generated.openapi.clients.bff.apikeys.ApiClient.api(config).apiKeys();
    }

}
