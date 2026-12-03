package it.pagopa.send.stream.infrastructure.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.Filter;
import it.pagopa.infrastructure.http.restassured.HttpLoggingFilter;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.infrastructure.config.UsersProperties;
import it.pagopa.send.generated.openapi.clients.streamlegacy.JacksonObjectMapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;
import static io.restassured.config.RestAssuredConfig.config;

/**
 * Richieste pn-stream legacy con l'api-key delivery dell'ente corrente. L'header e' aggiunto dopo
 * {@link HttpLoggingFilter}, che non scrive il body degli eventi (dati delle notifiche).
 */
@Component
public class StreamLegacyRequestSpecFactory {

    private static final String API_KEY_HEADER = "x-api-key";
    private static final String EVENTS_PATH = "/events";

    private final ObjectProvider<CurrentUserSession> currentUserSessionProvider;
    private final UsersProperties usersProperties;

    @Value("${stream.api.base-url:${delivery.api.base-url}}")
    private String baseUrl;

    public StreamLegacyRequestSpecFactory(
            ObjectProvider<CurrentUserSession> currentUserSessionProvider,
            UsersProperties usersProperties
    ) {
        this.currentUserSessionProvider = currentUserSessionProvider;
        this.usersProperties = usersProperties;
    }

    public RequestSpecBuilder create() {
        User sender = currentUserSessionProvider.getObject().getUser();
        if (sender == null) {
            throw new IllegalStateException("Nessuna utenza in sessione per le chiamate pn-stream legacy");
        }
        String apiKey = usersProperties.findByUsername(sender.getUsername())
                .map(UsersProperties.UserEntry::deliveryApiKey)
                .orElse(null);
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Nessuna api-key delivery configurata per l'utenza " + sender.getUsername()
                            + " (campo delivery-api-key in users/application-users-<ambiente>.yaml)");
        }

        return new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setConfig(config().objectMapperConfig(
                        objectMapperConfig().defaultObjectMapper(JacksonObjectMapper.jackson())
                ))
                .addFilter(new HttpLoggingFilter(request -> request.getURI().contains(EVENTS_PATH)))
                .addFilter(apiKeyHeader(apiKey));
    }

    private static Filter apiKeyHeader(String apiKey) {
        return (request, response, context) -> {
            request.header(API_KEY_HEADER, apiKey);
            return context.next(request, response);
        };
    }
}
