package it.pagopa.send.suite.contract;



import it.pagopa.send.common.infrastructure.RandomNumericGenerator;
import it.pagopa.send.common.legal_notification.infrastructure.factory.RecipientSpecFactory;

import io.restassured.response.Response;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.journey.application.SendJourney;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.legal_notification.domain.*;
import it.pagopa.send.common.legal_notification.infrastructure.factory.RecipientSpecFactory;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.deliverypa.infrastructure.DeliveryExternalPaRequestFactory;
import it.pagopa.send.deliverypa.infrastructure.config.DeliveryExternalPaApiContractConfig;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.ApiClient;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NewNotificationRequestStatusResponseV26;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NewNotificationResponse;
import it.pagopa.utils.async.PollingUtils;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, DeliveryExternalPaApiContractConfig.class},
        properties = "spring.profiles.include=junit")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class BffDeliveryExternalPaContractTest {

    private record Fixture(String iun, String requestId, String recipientTaxId) {
    }

    // una sola notifica per tutta la classe
    private static Fixture fixture;
    private static Fixture created;    // dopo il POST, ancora in validazione
    private static Fixture accepted;   // validazione conclusa con ACCEPTED

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final DeliveryExternalPaRequestFactory requestFactory;
    private final UserProvider userProvider;
    private final CurrentUserSession currentUserSession;
    private final SendJourney sendJourney;
    private final RecipientSpecFactory recipientSpecFactory;

    BffDeliveryExternalPaContractTest(
            @Qualifier("deliveryExternalPaApiClient") ApiClient apiClient,
            @Qualifier("deliveryExternalPaHttpContractValidator") SendHttpContractValidator validator,
            DeliveryExternalPaRequestFactory requestFactory,
            UserProvider userProvider,
            CurrentUserSession currentUserSession, SendJourney sendJourney, RecipientSpecFactory recipientSpecFactory
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.requestFactory = requestFactory;
        this.userProvider = userProvider;
        this.currentUserSession = currentUserSession;
        this.sendJourney = sendJourney;
        this.recipientSpecFactory = recipientSpecFactory;
    }

    /** Solo POST: basta per il test sullo stato della richiesta. */
    private synchronized Fixture createdFixture() {
        if (created != null) {
            return created;
        }
        User sender = userProvider.resolve(UserAlias.COMUNE_1);
        User recipient = userProvider.resolve(UserAlias.USER_1);
        currentUserSession.setUser(sender);   // l'api-key si risolve da qui

        Response response = apiClient.newNotification().sendNewNotificationV26()
                .body(requestFactory.newNotificationRequest(sender, recipient))
                .execute(Function.identity());
        if (response.getStatusCode() != 202) {
            throw new IllegalStateException("Invio notifica fallito: " + response.getStatusCode()
                    + " " + response.asString());
        }
        String requestId = response.as(NewNotificationResponse.class).getNotificationRequestId();
        String iun = new String(Base64.getDecoder().decode(requestId), StandardCharsets.UTF_8);
        created = new Fixture(iun, requestId, recipient.getTaxId());
        return created;
    }

    /** POST + attesa dell'accettazione: serve ai GET che leggono la notifica per IUN. */
    private synchronized Fixture acceptedFixture() {
        if (accepted != null) {
            return accepted;
        }
        Fixture f = createdFixture();
        currentUserSession.setUser(userProvider.resolve(UserAlias.COMUNE_1));

        NewNotificationRequestStatusResponseV26 status = PollingUtils.pollUntil(
                () -> apiClient.senderReadB2B().retrieveNotificationRequestStatusV26()
                        .notificationRequestIdQuery(f.requestId())
                        .executeAs(Function.identity()),
                s -> !"WAITING".equals(s.getNotificationRequestStatus()),
                Duration.ofMinutes(10),
                Duration.ofSeconds(10),
                "La richiesta " + f.requestId() + " è ancora in validazione");

        if (!"ACCEPTED".equals(status.getNotificationRequestStatus())) {
            throw new IllegalStateException("Richiesta " + f.requestId() + " in stato "
                    + status.getNotificationRequestStatus() + ", errori: " + status.getErrors());
        }
        accepted = f;
        return accepted;
    }

    // ---------- solo payload: nessuna notifica necessaria ----------

    @TestFactory
    Stream<DynamicTest> status() {
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.healthCheck().status())
                .tests();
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

    // ---------- con la notifica creata ----------

    @TestFactory
    Stream<DynamicTest> retrieveNotificationPrice() {
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.notificationPriceV23().retrieveNotificationPriceV23())
                .pathParams(() -> requestFactory.notificationPricePath(requestFactory.noticeCode()))
                .tests();
    }


    @TestFactory
    Stream<DynamicTest> paymentEventsRequestF24() {
        Fixture f = createdFixture();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.paymentEvents().paymentEventsRequestF24())
                .payload(() -> requestFactory.paymentEventsRequestF24(f.iun(), f.recipientTaxId()))
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> retrieveNotificationRequestStatus() {
        Fixture f = createdFixture();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.senderReadB2B().retrieveNotificationRequestStatusV26())
                .queryParams(() -> requestFactory.notificationRequestStatusQuery(f.requestId()))
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> retrieveSentNotification() {
        Fixture f = acceptedFixture();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.senderReadB2B().retrieveSentNotificationV29())
                .pathParams(() -> requestFactory.sentNotificationPath(f.iun()))
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> retrieveSentNotificationDocument() {
        Fixture f = acceptedFixture();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.senderReadB2B().retrieveSentNotificationDocument())
                .pathParams(() -> requestFactory.sentNotificationDocumentPath(f.iun()))
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> retrieveSentNotificationAttachment() {
        Fixture f = acceptedFixture();
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.senderReadB2B().retrieveSentNotificationAttachment())
                .pathParams(() -> requestFactory.sentNotificationAttachmentPath(f.iun()))
                .queryParams(requestFactory::sentNotificationAttachmentQuery)
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> paymentEventsRequestPagoPa() {
        return validator.as(UserAlias.COMUNE_1)
                .apiCall(() -> apiClient.paymentEvents().paymentEventsRequestPagoPa())
                .payload(() -> requestFactory.paymentEventsRequestPagoPa(requestFactory.noticeCode()))
                .tests();
    }


}