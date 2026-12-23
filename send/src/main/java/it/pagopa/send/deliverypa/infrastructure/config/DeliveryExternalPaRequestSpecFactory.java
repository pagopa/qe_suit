package it.pagopa.send.deliverypa.infrastructure.config;

import io.restassured.builder.RequestSpecBuilder;
import it.pagopa.infrastructure.http.restassured.HttpLoggingFilter;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.infrastructure.config.UsersProperties;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.JacksonObjectMapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;
import static io.restassured.config.RestAssuredConfig.config;

@Component
public class DeliveryExternalPaRequestSpecFactory {

    private final ObjectProvider<CurrentUserSession> currentUserSessionProvider;
    private final UsersProperties usersProperties;

    @Value("${delivery.api.base-url}")
    private String baseUrl;

    public DeliveryExternalPaRequestSpecFactory(
            ObjectProvider<CurrentUserSession> currentUserSessionProvider,
            UsersProperties usersProperties
    ) {
        this.currentUserSessionProvider = currentUserSessionProvider;
        this.usersProperties = usersProperties;
    }

    public RequestSpecBuilder create() {

        User sender = currentUserSessionProvider.getObject().getUser();

        String apiKey = usersProperties.findByUsername(sender.getUsername())
                .map(UsersProperties.UserEntry::apiKey)
                .filter(key -> !key.isBlank())
                .orElseThrow(() -> new IllegalStateException(
                        "Nessuna api-key configurata per l'utenza " + sender.getUsername()
                                + " (campo api-key in users/application-users-<ambiente>.yaml,"
                                + " valore in secrets/application-secrets-<ambiente>.yaml sotto"
                                + " pn.external.api-key.<username>)"));

        return new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setConfig(config().objectMapperConfig(
                        objectMapperConfig()
                                .defaultObjectMapper(JacksonObjectMapper.jackson())
                ))
                .addHeader("x-api-key", apiKey)
                .addFilter(new HttpLoggingFilter());
    }
}
