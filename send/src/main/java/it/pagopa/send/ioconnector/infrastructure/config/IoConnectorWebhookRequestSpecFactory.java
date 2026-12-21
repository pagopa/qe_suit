package it.pagopa.send.ioconnector.infrastructure.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import it.pagopa.infrastructure.http.restassured.HttpLoggingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;
import static io.restassured.config.RestAssuredConfig.config;

// TODO: JacksonObjectMapper del client generato
import it.pagopa.send.generated.openapi.clients.ioconnectorwebhook.JacksonObjectMapper;

/**
 * Il webhook e' autenticato solo dalla firma Standard Webhooks (HMAC-SHA256 su {webhook-id}.{webhook-timestamp}.{body}):
 * e' calcolata in un filtro sul body finale, cosi' che anche il body mutato dal fuzzer arrivi firmato correttamente.
 */
@Component
public class IoConnectorWebhookRequestSpecFactory {

    @Value("${io-connector.webhook.base-url}")
    private String baseUrl;

    // TODO: segreto whsec_ del serviceId di test, da secret della pipeline, mai in chiaro nel repo.
    @Value("${io-connector.webhook.secret}")
    private String secret;

    public RequestSpecBuilder create() {
        return new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setConfig(config().objectMapperConfig(
                        objectMapperConfig().defaultObjectMapper(JacksonObjectMapper.jackson())
                ))
                .addFilter(new HttpLoggingFilter())
                .addFilter(this::sign);
    }

    private Response sign(FilterableRequestSpecification request, FilterableResponseSpecification response, FilterContext ctx) {
        String id = "msg_" + UUID.randomUUID();
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String body = request.getBody() == null ? "" : request.getBody().toString();
        request.replaceHeader("webhook-id", id);
        request.replaceHeader("webhook-timestamp", timestamp);
        request.replaceHeader("webhook-signature", "v1," + hmacSha256(id + "." + timestamp + "." + body));
        return ctx.next(request, response);
    }

    private String hmacSha256(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(Base64.getDecoder().decode(secret.substring("whsec_".length())), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Firma del webhook non riuscita", e);
        }
    }
}