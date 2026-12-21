package it.pagopa.send.pncampaigns.infrastructure.config;

import io.restassured.builder.RequestSpecBuilder;
import it.pagopa.infrastructure.http.restassured.HttpLoggingFilter;
import it.pagopa.send.generated.openapi.clients.pncampaignsprivate.JacksonObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;
import static io.restassured.config.RestAssuredConfig.config;

@Component
public class PnCampaignsRequestSpecFactory {

    private final String baseUrl;

    public PnCampaignsRequestSpecFactory(
            @Value("${pn.campaign.private.api.base-url:${webapi.base-url}}") String baseUrl
    ) {
        this.baseUrl = baseUrl;
    }

    public RequestSpecBuilder create() {
        return new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setConfig(config().objectMapperConfig(
                        objectMapperConfig().defaultObjectMapper(JacksonObjectMapper.jackson())
                ))
                .addFilter(new HttpLoggingFilter());
    }
}
