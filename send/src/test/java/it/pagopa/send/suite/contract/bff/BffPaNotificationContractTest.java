package it.pagopa.send.suite.contract.bff;

import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.bff.legal_notification.infrastructure.BffNotificationRequestFactory;
import it.pagopa.send.bff.legal_notification.infrastructure.config.BffPaNotificationApiContractConfig;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.generated.openapi.clients.bff.ApiClient;
import it.pagopa.send.generated.openapi.clients.bff.model.BffDocumentType;
import it.pagopa.send.generated.openapi.clients.bff.model.NewNotificationRequestV26;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationPhysicalAddress;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Contract test delle API BFF mittente di {@code api-external-pn-bff-pa-notifications.yaml} (tag
 * {@code NotificationSent}, 8 operazioni), eseguite come PA mittente: ogni operazione parte dalla richiesta
 * valida di {@link BffNotificationRequestFactory}, che il fuzzer muta un campo alla volta.
 * <p>
 * Aspettative di default in {@link BffPaNotificationApiContractConfig}; qui solo quelle che se ne discostano.
 * Dove lo spec e il servizio divergono, l'aspettativa segue lo spec e il caso resta rosso finche' il
 * servizio non viene allineato: lo scostamento e' indicato sull'operazione.
 * <p>
 * Nessuna precondizione: lo IUN e' statico e inesistente, quindi le letture con parametri validi rispondono
 * 404. Nei body lo spec non dichiara {@code nullable} i campi opzionali: un {@code null} esplicito e' 400,
 * anche dove il client generato li annota {@code @Nullable}. I parametri con target sono in una
 * {@link LinkedHashMap}: le {@link TargetExpression} li selezionano
 * con {@code get(nome)}, che richiede una mappa simulabile (non {@code Map.of}).
 */
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, BffPaNotificationApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class BffPaNotificationContractTest {

    private static final UserAlias SENDER = UserAlias.COMUNE_1;
    private static final String IUN = "ABCD-EFGH-IJKL-202612-M-1";
    private static final Consumer<Response> OK = response -> response.then().statusCode(200);
    private static final Consumer<Response> ACCEPTED = response -> response.then().statusCode(202);
    private static final Consumer<Response> VALIDATION_ERROR = response -> response.then().statusCode(400);
    private static final Consumer<Response> WAF_BLOCKED = response -> response.then().statusCode(403);
    /** Segmento di path vuoto: l'API Gateway non ha una rotta e risponde 403 prima del BFF. */
    private static final Consumer<Response> NO_ROUTE = response -> response.then().statusCode(403);
    private static final Consumer<Response> NOT_FOUND = response -> response.then().statusCode(404);
    /** Stringa di 5000 caratteri nel path: l'API Gateway risponde 414. */
    private static final Consumer<Response> URI_TOO_LONG = response -> response.then().statusCode(414);
    private static final List<FuzzScenario> INDEX_VALUES = List.of(
            FuzzScenario.REPLACED_WITH_ZERO,
            FuzzScenario.REPLACED_WITH_NEGATIVE_VALUE,
            FuzzScenario.REPLACED_WITH_MIN_VALUE,
            FuzzScenario.REPLACED_WITH_MAX_VALUE);

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final SendHttpContractValidator acceptedValidator;
    private final BffNotificationRequestFactory requestFactory;

    public BffPaNotificationContractTest(
            ApiClient apiClient,
            @Qualifier("bffPaNotificationHttpContractValidator") SendHttpContractValidator validator,
            @Qualifier("bffPaNotificationAcceptedHttpContractValidator") SendHttpContractValidator acceptedValidator,
            BffNotificationRequestFactory requestFactory
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.acceptedValidator = acceptedValidator;
        this.requestFactory = requestFactory;
    }

    /**
     * {@code startDate} e {@code endDate} sono required: rimossi 400. Il framework invia
     * {@code REPLACED_WITH_NULL} come stringa {@code "null"}: non e' una data, un intero o uno stato (400), per
     * i filtri testuali e' un valore qualsiasi (200). 5000 caratteri: 403, la query supera il limite del WAF.
     * <p>
     * Scostamenti, casi rossi: {@code size} e' opzionale ma senza il BFF risponde 400; {@code status} vuoto
     * non appartiene all'enum ma il BFF lo tratta come filtro assente (200).
     */
    @TestFactory
    Stream<DynamicTest> searchSentNotificationsV1() {
        return validator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().searchSentNotificationsV1())
                .queryParams(requestFactory::searchQueryParams)
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, WAF_BLOCKED)
                .targets(FuzzScenario.REMOVED, VALIDATION_ERROR, List.of(query -> query.get("startDate"), query -> query.get("endDate")))
                .targets(FuzzScenario.REMOVED, OK, List.of(query -> query.get("size")))
                .targets(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR, List.of(
                        query -> query.get("startDate"), query -> query.get("endDate"),
                        query -> query.get("size"), query -> query.get("status")))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, OK, List.of(query -> query.get("recipientId"), query -> query.get("iunMatch")))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, VALIDATION_ERROR, List.of(query -> query.get("status")))
                .targets(List.of(FuzzScenario.REPLACED_WITH_BLANK_STRING, FuzzScenario.REPLACED_WITH_URL_INJECTION,
                                FuzzScenario.REPLACED_WITH_WRONG_TYPE_NUMBER), OK,
                        List.of(query -> query.get("recipientId"), query -> query.get("iunMatch")))
                .tests();
    }

    /**
     * Il BFF valida in modo sincrono solo lo schema: i controlli di business (documento, destinatario) sono
     * asincroni e portano la richiesta in REFUSED dopo il 202. Le aspettative di {@link NewNotificationTargets}
     * riportano a 202 i valori conformi allo schema, citando il vincolo che li rende validi.
     * <p>
     * Scostamento, caso rosso: {@code physicalAddress.province} e' opzionale ma senza il BFF risponde 400.
     */
    @TestFactory
    Stream<DynamicTest> newSentNotificationV1() {
        return acceptedValidator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().newSentNotificationV1())
                .payload(requestFactory::newNotificationRequest)
                .scenario(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR)
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, ACCEPTED, NewNotificationTargets.EMPTY_ALLOWED)
                .targets(FuzzScenario.REPLACED_WITH_BLANK_STRING, ACCEPTED, NewNotificationTargets.BLANK_ALLOWED)
                .targets(FuzzScenario.REPLACED_WITH_URL_INJECTION, ACCEPTED, NewNotificationTargets.URL_ALLOWED)
                .targets(FuzzScenario.REPLACED_WITH_LONG_STRING, ACCEPTED, NewNotificationTargets.LONG_ALLOWED)
                .targets(FuzzScenario.REPLACED_WITH_ZERO, ACCEPTED, NewNotificationTargets.ZERO_ALLOWED)
                .targets(FuzzScenario.REPLACED_WITH_NEGATIVE_VALUE, ACCEPTED, NewNotificationTargets.NEGATIVE_ALLOWED)
                .targets(FuzzScenario.REMOVED, ACCEPTED, List.of(request -> address(request).getProvince()))
                .tests();
    }

    /**
     * Lo IUN vuoto ({@code /sent/}) e' la ricerca senza le date obbligatorie: 400.
     */
    @TestFactory
    Stream<DynamicTest> getSentNotificationV1() {
        return validator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().getSentNotificationV1())
                .pathParams(Map.of("iun", IUN))
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, URI_TOO_LONG)
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> getSentNotificationTimelineV1() {
        return validator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().getSentNotificationTimelineV1())
                .pathParams(Map.of("iun", IUN))
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, URI_TOO_LONG)
                .tests();
    }

    /**
     * Primo documento allegato ({@code ATTACHMENT}, {@code documentIdx} 0): {@code AAR} e {@code LEGAL_FACT}
     * richiedono un {@code documentId} prodotto dal workflow. Indici validi sulla notifica inesistente: 404.
     * <p>
     * Scostamento, caso rosso: {@code documentIdx} e' opzionale ma per {@code ATTACHMENT} senza il BFF
     * risponde 400.
     */
    @TestFactory
    Stream<DynamicTest> getSentNotificationDocumentV1() {
        return validator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().getSentNotificationDocumentV1())
                .pathParams(() -> new LinkedHashMap<String, Object>(Map.of("iun", IUN, "documentType", BffDocumentType.ATTACHMENT)))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, NO_ROUTE, List.of(path -> path.get("iun"), path -> path.get("documentType")))
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, URI_TOO_LONG)
                .queryParams(() -> new LinkedHashMap<String, Object>(Map.of("documentIdx", 0)))
                .targets(FuzzScenario.REMOVED, NOT_FOUND, List.of(query -> query.get("documentIdx")))
                .targets(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR, List.of(query -> query.get("documentIdx")))
                .targets(INDEX_VALUES, NOT_FOUND, List.of(query -> query.get("documentIdx")))
                .tests();
    }

    /**
     * Avviso pagoPA del primo pagamento del primo destinatario. Indici validi sulla notifica inesistente: 404,
     * come per {@code documentIdx}.
     */
    @TestFactory
    Stream<DynamicTest> getSentNotificationPaymentV1() {
        return validator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().getSentNotificationPaymentV1())
                .pathParams(() -> new LinkedHashMap<String, Object>(Map.of("iun", IUN, "recipientIdx", 0, "attachmentName", "PAGOPA")))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, NO_ROUTE, List.of(path -> path.get("iun"), path -> path.get("attachmentName")))
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, URI_TOO_LONG)
                .targets(INDEX_VALUES, NOT_FOUND, List.of(path -> path.get("recipientIdx")))
                .queryParams(() -> new LinkedHashMap<String, Object>(Map.of("attachmentIdx", 0)))
                .targets(List.of(FuzzScenario.REMOVED, FuzzScenario.REPLACED_WITH_NULL), NOT_FOUND, List.of(query -> query))
                .targets(FuzzScenario.REMOVED, NOT_FOUND, List.of(query -> query.get("attachmentIdx")))
                .targets(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR, List.of(query -> query.get("attachmentIdx")))
                .targets(INDEX_VALUES, NOT_FOUND, List.of(query -> query.get("attachmentIdx")))
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> notificationCancellationV1() {
        return acceptedValidator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().notificationCancellationV1())
                .pathParams(() -> new LinkedHashMap<String, Object>(Map.of("iun", IUN)))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, NO_ROUTE, List.of(path -> path.get("iun")))
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, URI_TOO_LONG)
                .tests();
    }

    /**
     * Scostamento, caso rosso: {@code contentType} e' opzionale (solo {@code sha256} e' required) ma senza il
     * BFF risponde 400.
     */
    @TestFactory
    Stream<DynamicTest> preSignedUploadV1() {
        return validator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().preSignedUploadV1())
                .payload(requestFactory::preloadRequest)
                .scenario(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR)
                .targets(FuzzScenario.REMOVED, OK, List.of(requests -> requests.get(0).getContentType()))
                .tests();
    }

    private static NotificationPhysicalAddress address(NewNotificationRequestV26 request) {
        return Objects.requireNonNull(request.getRecipients().get(0).getPhysicalAddress());
    }

    /**
     * Campi di {@link NewNotificationRequestV26} per cui il valore mutato e' conforme allo schema, per
     * scenario. Gli altri ricevono il 400 di default (vincolo violato o controllo del BFF piu' stretto).
     */
    private static final class NewNotificationTargets {

        /** Nessun {@code minLength}: pattern {@code ^.*$}, ASCII stampabile o {@code minLength: 0} ({@code zip}). */
        static final List<TargetExpression<NewNotificationRequestV26>> EMPTY_ALLOWED = List.of(
                NewNotificationRequestV26::getIdempotenceToken,
                NewNotificationRequestV26::getPaProtocolNumber,
                NewNotificationRequestV26::getSubject,
                NewNotificationRequestV26::getAbstract,
                NewNotificationRequestV26::getGroup,
                r -> r.getRecipients().get(0).getInternalId(),
                r -> address(r).getAt(),
                r -> address(r).getAddressDetails(),
                r -> address(r).getZip(),
                r -> address(r).getMunicipalityDetails(),
                r -> address(r).getForeignState(),
                r -> r.getDocuments().get(0).getRef().getVersionToken());

        /** Come {@link #EMPTY_ALLOWED}, piu' i campi con {@code minLength} 1 o 2, che tre spazi rispettano. */
        static final List<TargetExpression<NewNotificationRequestV26>> BLANK_ALLOWED = Stream.concat(EMPTY_ALLOWED.stream(), Stream.of(
                NewNotificationRequestV26::getSenderDenomination,
                r -> address(r).getAddress(),
                r -> address(r).getMunicipality(),
                r -> r.getDocuments().get(0).getTitle())).toList();

        /** Pattern {@code ^.*$} o ASCII stampabile; esclusi {@code zip} e {@code group} (gruppo del mittente). */
        static final List<TargetExpression<NewNotificationRequestV26>> URL_ALLOWED = List.of(
                NewNotificationRequestV26::getIdempotenceToken,
                NewNotificationRequestV26::getPaProtocolNumber,
                NewNotificationRequestV26::getSubject,
                NewNotificationRequestV26::getAbstract,
                NewNotificationRequestV26::getSenderDenomination,
                r -> r.getRecipients().get(0).getInternalId(),
                r -> r.getRecipients().get(0).getDenomination(),
                r -> address(r).getAt(),
                r -> address(r).getAddress(),
                r -> address(r).getAddressDetails(),
                r -> address(r).getMunicipality(),
                r -> address(r).getMunicipalityDetails(),
                r -> address(r).getProvince(),
                r -> address(r).getForeignState(),
                r -> r.getDocuments().get(0).getRef().getVersionToken(),
                r -> r.getDocuments().get(0).getTitle());

        /** Nessun {@code maxLength} nello schema interno. */
        static final List<TargetExpression<NewNotificationRequestV26>> LONG_ALLOWED = List.of(
                NewNotificationRequestV26::getSenderDenomination,
                r -> r.getRecipients().get(0).getInternalId());

        /** {@code minimum: 0} o nessun minimo ({@code amount}). */
        static final List<TargetExpression<NewNotificationRequestV26>> ZERO_ALLOWED = List.of(
                NewNotificationRequestV26::getAmount,
                NewNotificationRequestV26::getPaFee,
                NewNotificationRequestV26::getVat,
                NewNotificationRequestV26::getPhysicalCommunicationPriority);

        /** {@code amount}: intero senza {@code minimum}. */
        static final List<TargetExpression<NewNotificationRequestV26>> NEGATIVE_ALLOWED = List.of(
                NewNotificationRequestV26::getAmount);

        private NewNotificationTargets() {
        }
    }
}
