package it.pagopa.send.suite.contract.ioconnector;

import io.restassured.response.Response;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.ioconnector.infrastructure.IoConnectorWebhookRequestFactory;
import it.pagopa.send.ioconnector.infrastructure.config.IoConnectorWebhookApiContractConfig;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import it.pagopa.send.generated.openapi.clients.ioconnectorwebhook.ApiClient;


/**
 * [QA-20157] Contratto di POST /io-connector/webhook/{serviceId} (PN-22516, WI 1). Lo schema del body e'
 * volutamente permissivo (nessun campo obbligatorio, nessun enum su eventType, campi aggiuntivi ammessi): ogni
 * test fissa esplicitamente l'aspettativa sui campi dell'evento, cosi' che un futuro irrigidimento dello schema
 * faccia fallire il test invece di passare inosservato.
 */
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, IoConnectorWebhookApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class IoConnectorWebhookContractTest {
    private static final Consumer<Response> EVENT_ACCEPTED = response -> response.then().statusCode(204);
    private static final Consumer<Response> BODY_REJECTED = response -> response.then().statusCode(400);

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final IoConnectorWebhookRequestFactory requestFactory;

    public IoConnectorWebhookContractTest(
            @Qualifier("ioConnectorWebhookApiClient") ApiClient apiClient,
            @Qualifier("ioConnectorWebhookHttpContractValidator") SendHttpContractValidator validator,
            IoConnectorWebhookRequestFactory requestFactory
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.requestFactory = requestFactory;
    }

    // La spec non dichiara proprieta' dell'evento (additionalProperties: true): l'unico vincolo del body e'
    // essere un array di oggetti, quindi l'unico caso negativo di contratto e' sull'elemento dell'array.
    @TestFactory
    Stream<DynamicTest> receiveIoWebhookEvents() {
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.ioWebhook().receiveIoWebhookEvents().serviceIdPath(requestFactory.serviceId()))
                .payload(requestFactory::messageTestEvents)
                .targets(List.of(FuzzScenario.REPLACED_WITH_WRONG_TYPE_STRING, FuzzScenario.REPLACED_WITH_WRONG_TYPE_NUMBER),
                        BODY_REJECTED, List.of(body -> body.get(0)))
                .tests();
    }
}