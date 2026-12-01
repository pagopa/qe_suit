package it.pagopa.send.bff.infrastructure.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import it.pagopa.send.generated.openapi.clients.mandate.ApiClient;
import it.pagopa.send.generated.openapi.clients.mandate.JacksonObjectMapper;
import it.pagopa.send.generated.openapi.clients.mandate.api.MandateApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Client delle deleghe del BFF. Il bearer non è nel bean: ogni chiamata usa il session token dell'utente che la fa
 * (delegante o delegato), aggiunto da {@code BffDelegationRestClient}.
 */
@Configuration
public class BffMandateClientConfig {

    @Value("${webapi.base-url}")
    private String basePath;

    @Bean
    public MandateApi mandateApi() {
        ApiClient.Config config = ApiClient.Config.apiConfig()
                .reqSpecSupplier(() -> new RequestSpecBuilder()
                        .setBaseUri(basePath)
                        .setConfig(RestAssuredConfig.config()
                                .objectMapperConfig(ObjectMapperConfig.objectMapperConfig()
                                        .defaultObjectMapper(JacksonObjectMapper.jackson()))));

        return ApiClient.api(config).mandate();
    }

    /**
     * Client delle deleghe con autenticazione per utenza, per i contract test: il token è quello dell'utenza in
     * {@code CurrentUserSession} quando si costruisce l'operazione, come per {@code bffApiClient}. Il mapper è quello
     * dei DTO del package {@code clients.mandate}.
     */
    @Bean
    public ApiClient mandateContractApiClient(BffRequestSpecFactory requestSpecFactory) {
        return ApiClient.api(ApiClient.Config.apiConfig()
                .reqSpecSupplier(() -> requestSpecFactory.create()
                        .setConfig(RestAssuredConfig.config()
                                .objectMapperConfig(ObjectMapperConfig.objectMapperConfig()
                                        .defaultObjectMapper(JacksonObjectMapper.jackson())))));
    }
}
