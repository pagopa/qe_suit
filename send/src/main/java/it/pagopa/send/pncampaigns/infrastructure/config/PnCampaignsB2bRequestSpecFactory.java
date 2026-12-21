package it.pagopa.send.pncampaigns.infrastructure.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.Filter;
import it.pagopa.infrastructure.http.restassured.HttpLoggingFilter;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.infrastructure.config.UsersProperties;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.JacksonObjectMapper;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;
import static io.restassured.config.RestAssuredConfig.config;

@Component
public class PnCampaignsB2bRequestSpecFactory {

    private static final String API_KEY_HEADER = "x-api-key";

    private final ObjectProvider<@NonNull CurrentUserSession> currentUserSessionProvider;
    private final UsersProperties usersProperties;
    private final String baseUrl;

    public PnCampaignsB2bRequestSpecFactory(
            ObjectProvider<@NonNull CurrentUserSession> currentUserSessionProvider,
            UsersProperties usersProperties,
            @Value("${pn.campaign.contract.base-url:http://localhost:8886}") String baseUrl
    ) {
        this.currentUserSessionProvider = currentUserSessionProvider;
        this.usersProperties = usersProperties;
        this.baseUrl = baseUrl;
    }

    public RequestSpecBuilder create() {
        User user = currentUserSessionProvider.getObject().getUser();
        if (user == null) {
            throw new IllegalStateException("Nessuna utenza in sessione per le chiamate PN Campaign B2B");
        }

        String apiKey = usersProperties.findByUsername(user.getUsername())
                .map(UsersProperties.UserEntry::deliveryApiKey)
                .filter(value -> !value.isBlank())
                .orElseThrow(() -> new IllegalStateException(
                        "Nessuna delivery API key configurata per l'utenza " + user.getUsername()));

        return new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setConfig(config().objectMapperConfig(
                        objectMapperConfig().defaultObjectMapper(JacksonObjectMapper.jackson())
                ))
                .addFilter(new HttpLoggingFilter())
                .addFilter(apiKeyHeader(apiKey));
    }

    private static Filter apiKeyHeader(String apiKey) {
        return (request, response, context) -> {
            request.header(API_KEY_HEADER, apiKey);
            return context.next(request, response);
        };
    }
}
