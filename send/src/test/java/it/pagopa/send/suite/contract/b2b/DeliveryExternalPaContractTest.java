package it.pagopa.send.suite.contract.b2b;

import io.restassured.response.Response;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.b2b.infrastructure.config.DeliveryExternalPaApiContractConfig;
import it.pagopa.send.b2b.legal_notification.infrastructure.B2BLegalNotificationRequestFactory;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.legal_notification.domain.*;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.generated.openapi.clients.delivery.external.b2b.pa.ApiClient;
import it.pagopa.send.generated.openapi.clients.delivery.external.b2b.pa.model.NewNotificationRequestStatusResponseV26;
import it.pagopa.send.generated.openapi.clients.delivery.external.b2b.pa.model.NewNotificationResponse;
import it.pagopa.utils.async.PollingUtils;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;


@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, DeliveryExternalPaApiContractConfig.class},
        properties = "spring.profiles.include=junit")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DeliveryExternalPaContractTest {

    /** Notifica inviata e accettata: dati che i test di lettura della classe usano per interrogarla. */
    private record AcceptedNotification(String iun, String requestId, String recipientTaxId, String noticeCode) {}

    // una sola notifica per classe, condivisa da tutti i test di lettura. @TestInstance(PER_CLASS):
    // un'unica istanza per tutti i @TestFactory
    private final Supplier<AcceptedNotification> acceptedNotification = new LazyReference<>(this::sendAndWaitForAccepted);

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final B2BLegalNotificationRequestFactory requestFactory;
    private final UserProvider userProvider;
    private final CurrentUserSession currentUserSession;

    DeliveryExternalPaContractTest(
            @Qualifier("deliveryExternalPaApiClient") ApiClient apiClient,
            @Qualifier("deliveryExternalPaHttpContractValidator") SendHttpContractValidator validator,
            B2BLegalNotificationRequestFactory requestFactory,
            UserProvider userProvider,
            CurrentUserSession currentUserSession
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.requestFactory = requestFactory;
        this.userProvider = userProvider;
        this.currentUserSession = currentUserSession;
    }

    // ---------- nessuna risorsa esistente necessaria ----------

    /**
     * Niente scope payload/path/query: una factory con solo .tests() non genera casi,
     * quindi la chiamata e l'asserzione vanno eseguite esplicitamente.
     */
    @TestFactory
    Stream<DynamicTest> status() {
        return Stream.of(DynamicTest.dynamicTest("status", () -> {
            currentUserSession.setUser(userProvider.resolve(UserAlias.COMUNE_1));
            apiClient.healthCheck().status()
                    .execute(Function.identity())
                    .then().statusCode(200);
        }));
    }

    @TestFactory
    Stream<DynamicTest> presignedUploadRequest() {
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.newNotification().presignedUploadRequest())
                .payload(requestFactory::preLoadRequest)
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> sendNewNotification() {
        User sender = userProvider.resolve(UserAlias.COMUNE_1);
        User recipient = userProvider.resolve(UserAlias.USER_1);
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.newNotification().sendNewNotificationV26())
                .payload(() -> requestFactory.newNotificationRequest(sender, recipient))
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> retrieveNotificationPrice() {
        AcceptedNotification notification = acceptedNotification.get();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.notificationPriceV23().retrieveNotificationPriceV23())
                .pathParams(() -> requestFactory.notificationPricePath(notification.noticeCode()))
                .tests();
    }

    // ---------- richiesta inviata (POST, ancora in validazione) ----------

    /**
     * Senza notificationRequestId non resta nessun identificativo: l'API richiede
     * requestId oppure la coppia paProtocolNumber + idempotenceToken. Sia la rimozione
     * sia il null (serializzato come stringa "null") vanno quindi respinti con 400.
     */
    @TestFactory
    Stream<DynamicTest> retrieveNotificationRequestStatus() {
        AcceptedNotification notification = acceptedNotification.get();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.senderReadB2B().retrieveNotificationRequestStatusV26())
                .queryParams(() -> requestFactory.notificationRequestStatusQuery(notification.requestId()))
                .scenario(List.of(FuzzScenario.REMOVED, FuzzScenario.REPLACED_WITH_NULL),
                        r -> r.then().statusCode(400))
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> paymentEventsRequestF24() {
        AcceptedNotification notification = acceptedNotification.get();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.paymentEvents().paymentEventsRequestF24())
                .payload(() -> requestFactory.paymentEventsRequestF24(notification.iun(), notification.recipientTaxId()))
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> paymentEventsRequestPagoPa() {
        AcceptedNotification notification = acceptedNotification.get();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.paymentEvents().paymentEventsRequestPagoPa())
                .payload(() -> requestFactory.paymentEventsRequestPagoPa(notification.noticeCode()))
                .targets(FuzzScenario.REPLACED_WITH_ZERO, r -> r.then().statusCode(204), List.of(body -> body.getEvents().get(0).getAmount()))
                .tests();
    }

    // ---------- notifica accettata (attende la validazione, fino a 10 minuti) ----------

    @TestFactory
    Stream<DynamicTest> retrieveSentNotification() {
        AcceptedNotification notification = acceptedNotification.get();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.senderReadB2B().retrieveSentNotificationV29())
                .pathParams(() -> requestFactory.sentNotificationPath(notification.iun()))
                .tests();
    }

    /**
     * REPLACED_WITH_ZERO lascia docIdx al valore valido della fixture (0): il server risponde 200.
     */
    @TestFactory
    Stream<DynamicTest> retrieveSentNotificationDocument() {
        AcceptedNotification notification = acceptedNotification.get();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.senderReadB2B().retrieveSentNotificationDocument())
                .pathParams(() -> requestFactory.sentNotificationDocumentPath(notification.iun()))
                .targets(FuzzScenario.REPLACED_WITH_ZERO,
                        r -> r.then().statusCode(200),
                        List.of(params -> params.get("docIdx")))
                .tests();
    }

    /**
     * - REPLACED_WITH_ZERO su recipientIdx e attachmentIdx lascia il valore valido 0: 200.
     * - attachmentIdx=null viene inviato come "null" (non omesso) e viola il tipo integer: 400.
     *   La rimozione di attachmentIdx resta un caso di omissione valida.
     */
    @TestFactory
    Stream<DynamicTest> retrieveSentNotificationAttachment() {
        AcceptedNotification notification = acceptedNotification.get();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.senderReadB2B().retrieveSentNotificationAttachment())
                .pathParams(() -> requestFactory.sentNotificationAttachmentPath(notification.iun()))
                .targets(FuzzScenario.REPLACED_WITH_ZERO,
                        r -> r.then().statusCode(200),
                        List.of(params -> params.get("recipientIdx")))
                .queryParams(requestFactory::sentNotificationAttachmentQuery)
                .scenario(FuzzScenario.REPLACED_WITH_NULL,
                        r -> r.then().statusCode(400))
                .targets(FuzzScenario.REPLACED_WITH_ZERO,
                        r -> r.then().statusCode(200),
                        List.of(params -> params.get("attachmentIdx")))
                .tests();
    }


    // ---------- fixture ----------

    /** POST con un avviso pagoPA, poi attesa dell'accettazione: basta a tutti i test di lettura della classe. */
    private AcceptedNotification sendAndWaitForAccepted() {
        User sender = userProvider.resolve(UserAlias.COMUNE_1);
        User recipient = userProvider.resolve(UserAlias.USER_1);
        currentUserSession.setUser(sender);   // l'api-key si risolve da qui

        String noticeCode = requestFactory.noticeCode();
        Response response = apiClient.newNotification().sendNewNotificationV26()
                .body(requestFactory.newNotificationRequestWithPagoPa(sender, recipient, noticeCode))
                .execute(Function.identity());
        if (response.getStatusCode() != 202) {
            throw new IllegalStateException("Invio notifica fallito: " + response.getStatusCode()
                    + " " + response.asString());
        }
        String requestId = response.as(NewNotificationResponse.class).getNotificationRequestId();
        String iun = new String(Base64.getDecoder().decode(requestId), StandardCharsets.UTF_8);

        NewNotificationRequestStatusResponseV26 status = PollingUtils.pollUntil(
                () -> apiClient.senderReadB2B().retrieveNotificationRequestStatusV26()
                        .notificationRequestIdQuery(requestId)
                        .executeAs(Function.identity()),
                s -> !"WAITING".equals(s.getNotificationRequestStatus()),
                Duration.ofMinutes(10),
                Duration.ofSeconds(10),
                "La richiesta " + requestId + " è ancora in validazione");

        if (!"ACCEPTED".equals(status.getNotificationRequestStatus())) {
            throw new IllegalStateException("Richiesta " + requestId + " in stato "
                    + status.getNotificationRequestStatus() + ", errori: " + status.getErrors());
        }
        return new AcceptedNotification(iun, requestId, recipient.getTaxId(), noticeCode);
    }

    /**
     * Cache lazy e thread-safe di una singola risorsa, calcolata al più una volta. {@code synchronized}
     * poichè la classe supporta l'esecuzione parallela dei {@code DynamicTest} (vedi
     * junit-platform.properties), quindi più {@code @TestFactory} possono chiamare {@code get()} in
     * concorrenza.
     */
    private static final class LazyReference<T> implements Supplier<T> {
        private final Supplier<T> factory;
        private T value;

        private LazyReference(Supplier<T> factory) {
            this.factory = factory;
        }

        @Override
        public synchronized T get() {
            if (value == null) {
                value = factory.get();
            }
            return value;
        }
    }
}
