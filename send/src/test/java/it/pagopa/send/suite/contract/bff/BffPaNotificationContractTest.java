package it.pagopa.send.suite.contract.bff;

import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.bff.legal_notification.infrastructure.BffNotificationRequestFactory;
import it.pagopa.send.bff.legal_notification.infrastructure.BffNotificationRequestFactory.PreLoadRequests;
import it.pagopa.send.bff.legal_notification.infrastructure.config.BffPaNotificationApiContractConfig;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.journey.application.SendJourney;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationCreationCommand;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationDomain;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.send.common.legal_notification.domain.RecipientSpec;
import it.pagopa.send.common.legal_notification.infrastructure.factory.RecipientSpecFactory;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.generated.openapi.clients.bff.ApiClient;
import it.pagopa.send.generated.openapi.clients.bff.model.BffDocumentType;
import it.pagopa.send.generated.openapi.clients.bff.model.NewNotificationRequestV26;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationPhysicalAddress;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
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
 * Precondizione minima: le letture con uno IUN inesistente rispondono 404, quindi serve una notifica
 * ACCETTATA con un pagamento pagoPA. L'accettazione e' asincrona: la crea {@link SendJourney}, una volta per
 * classe, e a fine classe viene annullata. Le richieste accettate (202) dai casi di invio non hanno ancora
 * uno IUN e non si possono annullare.
 */
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, BffPaNotificationApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BffPaNotificationContractTest {

    private static final UserAlias SENDER = UserAlias.COMUNE_1;
    private static final UserAlias RECIPIENT = UserAlias.USER_1;
    private static final String SUBJECT = "SUIT contract test BFF notifiche mittente";
    private static final Consumer<Response> OK = status(200);
    private static final Consumer<Response> ACCEPTED = status(202);
    private static final Consumer<Response> VALIDATION_ERROR = status(400);
    private static final Consumer<Response> WAF_BLOCKED = status(403);
    /** Segmento di path vuoto: l'API Gateway non ha una rotta e risponde 403 prima del BFF. */
    private static final Consumer<Response> NO_ROUTE = status(403);
    private static final Consumer<Response> NOT_FOUND = status(404);
    /** Stringa di 5000 caratteri nel path: l'API Gateway risponde 414. */
    private static final Consumer<Response> URI_TOO_LONG = status(414);
    private static final List<FuzzScenario> OUT_OF_RANGE_INDEX = List.of(
            FuzzScenario.REPLACED_WITH_NEGATIVE_VALUE,
            FuzzScenario.REPLACED_WITH_MIN_VALUE,
            FuzzScenario.REPLACED_WITH_MAX_VALUE);
    /** Indirizzo fisico gestito dal mock del recapito analogico. */
    private static final Map<String, String> PHYSICAL_ADDRESS = Map.of(
            "physicalAddress_address", "Via@ok_890",
            "physicalAddress_municipality", "COLLELUNGO",
            "physicalAddress_province", "TR",
            "physicalAddress_zip", "05010");

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final SendHttpContractValidator acceptedValidator;
    private final BffNotificationRequestFactory requestFactory;
    private final SendJourney sendJourney;
    private final RecipientSpecFactory recipientSpecFactory;
    private final UserProvider userProvider;
    private final CurrentUserSession currentUserSession;

    private String acceptedIun;
    private RuntimeException acceptedIunFailure;

    public BffPaNotificationContractTest(
            ApiClient apiClient,
            @Qualifier("bffPaNotificationHttpContractValidator") SendHttpContractValidator validator,
            @Qualifier("bffPaNotificationAcceptedHttpContractValidator") SendHttpContractValidator acceptedValidator,
            BffNotificationRequestFactory requestFactory,
            SendJourney sendJourney,
            RecipientSpecFactory recipientSpecFactory,
            UserProvider userProvider,
            CurrentUserSession currentUserSession
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.acceptedValidator = acceptedValidator;
        this.requestFactory = requestFactory;
        this.sendJourney = sendJourney;
        this.recipientSpecFactory = recipientSpecFactory;
        this.userProvider = userProvider;
        this.currentUserSession = currentUserSession;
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
                .queryParams(() -> requestFactory.searchQueryParams(acceptedIun(), recipient()))
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, WAF_BLOCKED)
                .targets(FuzzScenario.REMOVED, VALIDATION_ERROR, named("startDate", "endDate"))
                .targets(FuzzScenario.REMOVED, OK, named("size"))
                .targets(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR, named("startDate", "endDate", "size", "status"))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, OK, named("recipientId", "iunMatch"))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, VALIDATION_ERROR, named("status"))
                .targets(List.of(FuzzScenario.REPLACED_WITH_BLANK_STRING, FuzzScenario.REPLACED_WITH_URL_INJECTION,
                        FuzzScenario.REPLACED_WITH_WRONG_TYPE_NUMBER), OK, named("recipientId", "iunMatch"))
                .tests();
    }

    /**
     * Il BFF valida in modo sincrono solo lo schema: i controlli di business sono asincroni e portano la
     * richiesta in REFUSED dopo il 202. Le aspettative di {@link NewNotificationTargets} riportano a 202 i
     * valori conformi allo schema, citando il vincolo che li rende validi.
     * <p>
     * Scostamento, caso rosso: {@code physicalAddress.province} e' opzionale ma senza il BFF risponde 400.
     */
    @TestFactory
    Stream<DynamicTest> newSentNotificationV1() {
        return acceptedValidator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().newSentNotificationV1())
                .payload(() -> requestFactory.newNotificationRequest(sender(), recipientSpec(0)))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, ACCEPTED, NewNotificationTargets.EMPTY_ALLOWED)
                .targets(FuzzScenario.REPLACED_WITH_BLANK_STRING, ACCEPTED, NewNotificationTargets.BLANK_ALLOWED)
                .targets(FuzzScenario.REPLACED_WITH_URL_INJECTION, ACCEPTED, NewNotificationTargets.URL_ALLOWED)
                .targets(FuzzScenario.REPLACED_WITH_LONG_STRING, ACCEPTED, NewNotificationTargets.LONG_ALLOWED)
                .targets(FuzzScenario.REPLACED_WITH_ZERO, ACCEPTED, NewNotificationTargets.ZERO_ALLOWED)
                .targets(FuzzScenario.REPLACED_WITH_NEGATIVE_VALUE, ACCEPTED, NewNotificationTargets.NEGATIVE_ALLOWED)
                .targets(FuzzScenario.REMOVED, ACCEPTED, List.of(r -> address(r).getProvince()))
                .tests();
    }

    /**
     * Lo IUN vuoto ({@code /sent/}) e' la ricerca senza le date obbligatorie: 400.
     */
    @TestFactory
    Stream<DynamicTest> getSentNotificationV1() {
        return validator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().getSentNotificationV1())
                .pathParams(() -> params("iun", acceptedIun()))
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, URI_TOO_LONG)
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> getSentNotificationTimelineV1() {
        return validator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().getSentNotificationTimelineV1())
                .pathParams(() -> params("iun", acceptedIun()))
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, URI_TOO_LONG)
                .tests();
    }

    /**
     * Primo documento allegato ({@code ATTACHMENT}, {@code documentIdx} 0): {@code AAR} e {@code LEGAL_FACT}
     * richiedono un {@code documentId} prodotto dal workflow. Indice fuori dai documenti: 404.
     * <p>
     * Scostamento, caso rosso: {@code documentIdx} e' opzionale ma per {@code ATTACHMENT} senza il BFF
     * risponde 400.
     */
    @TestFactory
    Stream<DynamicTest> getSentNotificationDocumentV1() {
        return validator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().getSentNotificationDocumentV1())
                .pathParams(() -> params("iun", acceptedIun(), "documentType", BffDocumentType.ATTACHMENT))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, NO_ROUTE, named("iun", "documentType"))
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, URI_TOO_LONG)
                .queryParams(() -> params("documentIdx", 0))
                .targets(FuzzScenario.REMOVED, OK, named("documentIdx"))
                .targets(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR, named("documentIdx"))
                .targets(FuzzScenario.REPLACED_WITH_ZERO, OK, named("documentIdx"))
                .targets(OUT_OF_RANGE_INDEX, NOT_FOUND, named("documentIdx"))
                .tests();
    }

    /**
     * Avviso pagoPA del primo pagamento del primo destinatario. Indici fuori dagli elementi della notifica:
     * 404, come per {@code documentIdx}.
     * <p>
     * Difetto di pn-delivery, casi rossi: {@code recipientIdx} negativo o minimo intero e {@code attachmentIdx}
     * negativo, minimo o massimo intero rispondono 500.
     */
    @TestFactory
    Stream<DynamicTest> getSentNotificationPaymentV1() {
        return validator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().getSentNotificationPaymentV1())
                .pathParams(() -> params("iun", acceptedIun(), "recipientIdx", 0, "attachmentName", "PAGOPA"))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, NO_ROUTE, named("iun", "attachmentName"))
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, URI_TOO_LONG)
                .targets(FuzzScenario.REPLACED_WITH_ZERO, OK, named("recipientIdx"))
                .targets(OUT_OF_RANGE_INDEX, NOT_FOUND, named("recipientIdx"))
                .queryParams(() -> params("attachmentIdx", 0))
                .targets(List.of(FuzzScenario.REMOVED, FuzzScenario.REPLACED_WITH_NULL), OK, List.of(params -> params))
                .targets(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR, named("attachmentIdx"))
                .targets(FuzzScenario.REPLACED_WITH_ZERO, OK, named("attachmentIdx"))
                .targets(OUT_OF_RANGE_INDEX, NOT_FOUND, named("attachmentIdx"))
                .tests();
    }

    /**
     * Ogni mutazione dello IUN e' uno IUN non valido: la notifica condivisa non viene annullata.
     */
    @TestFactory
    Stream<DynamicTest> notificationCancellationV1() {
        return acceptedValidator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().notificationCancellationV1())
                .pathParams(() -> params("iun", acceptedIun()))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, NO_ROUTE, named("iun"))
                .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, URI_TOO_LONG)
                .tests();
    }

    /**
     * Scostamento, caso rosso: {@code contentType} e' opzionale (solo {@code sha256} e' required) ma senza il
     * BFF risponde 400.
     */
    @TestFactory
    Stream<DynamicTest> preSignedUploadV1() {
        List<TargetExpression<PreLoadRequests>> contentType = List.of(requests -> requests.get(0).getContentType());
        return validator.as(SENDER)
                .apiCall(() -> apiClient.notificationSent().preSignedUploadV1())
                .payload(requestFactory::preloadRequest)
                .targets(FuzzScenario.REMOVED, OK, contentType)
                .tests();
    }

    /**
     * Annulla la notifica condivisa, se e' stata creata.
     */
    @AfterAll
    void cancelAcceptedNotification() {
        if (acceptedIun != null) {
            currentUserSession.setUser(sender());
            apiClient.notificationSent().notificationCancellationV1().iunPath(acceptedIun)
                    .execute(Function.identity()).then().statusCode(202);
        }
    }

    /**
     * Notifica accettata condivisa, con un pagamento pagoPA, creata alla prima richiesta. Se la creazione
     * fallisce l'errore viene memorizzato: le altre operazioni falliscono subito invece di ripetere l'attesa.
     */
    private String acceptedIun() {
        if (acceptedIunFailure != null) {
            throw new IllegalStateException("Precondizione non disponibile: notifica accettata non creata", acceptedIunFailure);
        }
        if (acceptedIun == null) {
            try {
                User sender = sender();
                acceptedIun = sendJourney
                        .prepareNotification(new LegalNotificationCreationCommand()
                                .sender(sender)
                                .subject(SUBJECT)
                                .recipient(recipientSpec(1)))
                        .sendNotification(sender, NotificationStatus.ACCEPTED)
                        .get(LegalNotificationDomain.class)
                        .getIun();
            } catch (RuntimeException e) {
                acceptedIunFailure = e;
                throw e;
            }
        }
        return acceptedIun;
    }

    private User sender() {
        return userProvider.resolve(SENDER);
    }

    private User recipient() {
        return userProvider.resolve(RECIPIENT);
    }

    private RecipientSpec recipientSpec(int pagoPaPayments) {
        Map<String, String> data = new HashMap<>(PHYSICAL_ADDRESS);
        data.put("pagoPA_number", String.valueOf(pagoPaPayments));
        data.put("F24_number", "0");
        return recipientSpecFactory.build(recipient(), data);
    }

    /**
     * Parametri in una {@link LinkedHashMap}: le {@link TargetExpression} li selezionano con
     * {@code params.get(nome)}, che richiede una mappa simulabile (non {@code Map.of}).
     */
    private static Map<String, Object> params(Object... nameValuePairs) {
        Map<String, Object> params = new LinkedHashMap<>();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            params.put((String) nameValuePairs[i], nameValuePairs[i + 1]);
        }
        return params;
    }

    private static List<TargetExpression<Map<String, Object>>> named(String... names) {
        return Arrays.stream(names)
                .<TargetExpression<Map<String, Object>>>map(name -> params -> params.get(name))
                .toList();
    }

    private static NotificationPhysicalAddress address(NewNotificationRequestV26 request) {
        return Objects.requireNonNull(request.getRecipients().get(0).getPhysicalAddress());
    }

    private static Consumer<Response> status(int status) {
        return response -> response.then().statusCode(status);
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
