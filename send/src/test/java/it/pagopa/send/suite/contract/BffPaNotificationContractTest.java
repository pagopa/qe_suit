package it.pagopa.send.suite.contract;

import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.bff.infrastructure.config.BffApiContractConfig;
import it.pagopa.send.bff.infrastructure.config.BffContractValidatorFactory;
import it.pagopa.send.bff.legal_notification.infrastructure.BffNotificationRequestFactory;
import it.pagopa.send.bff.legal_notification.infrastructure.BffNotificationRequestFactory.PreLoadRequests;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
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
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Contract test con fuzzing delle API BFF mittente di {@code api-external-pn-bff-pa-notifications.yaml}
 * (tag {@code NotificationSent}, 8 operazioni), eseguite come PA mittente.
 * <p>
 * Distinti da {@code BffSenderPaAuthorizationContractTest}, che verifica solo il 403 per le utenze fuori
 * dalla platea PA: qui la richiesta parte valida e ogni caso ne muta un solo campo (payload, path o query).
 * <p>
 * Precondizioni, create una sola volta per classe tramite {@link SendJourney}:
 * <ul>
 *   <li>una notifica ACCETTATA con un pagamento pagoPA, letta da ricerca, dettaglio, timeline, documenti e
 *       pagamenti e usata come IUN di partenza dei casi mutati di annullamento (nessuna mutazione produce
 *       uno IUN valido, quindi non viene mai annullata);</li>
 *   <li>una notifica ACCETTATA dedicata al caso baseline dell'annullamento, che la annulla davvero.</li>
 * </ul>
 * Il framework genera solo casi mutati: ogni operazione ha anche un caso baseline, la richiesta valida con
 * lo status documentato.
 */
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, BffApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BffPaNotificationContractTest {

    private static final UserAlias SENDER = UserAlias.COMUNE_1;
    private static final UserAlias RECIPIENT = UserAlias.USER_1;
    private static final String SUBJECT = "SUIT contract test BFF notifiche mittente";

    /** Indici fuori dagli elementi della notifica: negativo, minimo e massimo intero. */
    private static final List<FuzzScenario> OUT_OF_RANGE_INDEX = List.of(
            FuzzScenario.REPLACED_WITH_NEGATIVE_VALUE,
            FuzzScenario.REPLACED_WITH_MIN_VALUE,
            FuzzScenario.REPLACED_WITH_MAX_VALUE);

    /** Indirizzo fisico gestito dal mock del recapito analogico (come negli altri contract test della PA). */
    private static final Map<String, String> PHYSICAL_ADDRESS = Map.of(
            "physicalAddress_address", "Via@ok_890",
            "physicalAddress_municipality", "COLLELUNGO",
            "physicalAddress_province", "TR",
            "physicalAddress_zip", "05010"
    );

    private final ApiClient apiClient;
    private final BffContractValidatorFactory validators;
    private final BffNotificationRequestFactory requestFactory;
    private final SendJourney sendJourney;
    private final RecipientSpecFactory recipientSpecFactory;
    private final UserProvider userProvider;
    private final CurrentUserSession currentUserSession;

    private String acceptedIun;
    private RuntimeException acceptedIunFailure;

    public BffPaNotificationContractTest(
            ApiClient apiClient,
            BffContractValidatorFactory validators,
            BffNotificationRequestFactory requestFactory,
            SendJourney sendJourney,
            RecipientSpecFactory recipientSpecFactory,
            UserProvider userProvider,
            CurrentUserSession currentUserSession
    ) {
        this.apiClient = apiClient;
        this.validators = validators;
        this.requestFactory = requestFactory;
        this.sendJourney = sendJourney;
        this.recipientSpecFactory = recipientSpecFactory;
        this.userProvider = userProvider;
        this.currentUserSession = currentUserSession;
    }

    // ===========================
    // GET /bff/v1/notifications/sent
    // ===========================

    /**
     * Aspettative dedicate:
     * <ul>
     *   <li>{@code startDate} e {@code endDate} sono required nello spec, ma il framework tratta come opzionali
     *       tutti i query param: rimossi → 400;</li>
     *   <li>il framework invia {@code REPLACED_WITH_NULL} come stringa {@code "null"}: non e' una data, un
     *       intero o uno stato validi → 400; per i filtri testuali e' un valore qualsiasi → 200;</li>
     *   <li>{@code recipientId} e {@code iunMatch} sono stringhe senza vincoli: vuota, blank, URL o numero
     *       filtrano senza risultati → 200; {@code status} vuoto e' trattato come filtro assente → 200;</li>
     *   <li>stringa di 5000 caratteri: 403, la query string supera il limite del WAF.</li>
     * </ul>
     * Scostamento dallo spec osservato al primo run: {@code size} e' opzionale, ma senza il BFF risponde 400.
     */
    @TestFactory
    Stream<DynamicTest> searchSentNotificationsV1() {
        Supplier<Map<String, Object>> query = () -> requestFactory.searchQueryParams(acceptedIun(), recipient());
        return withBaseline(
                baseline(() -> {
                    Map<String, Object> valid = query.get();
                    return apiClient.notificationSent().searchSentNotificationsV1()
                            .startDateQuery(valid.get("startDate"))
                            .endDateQuery(valid.get("endDate"))
                            .recipientIdQuery(valid.get("recipientId"))
                            .statusQuery(valid.get("status"))
                            .iunMatchQuery(valid.get("iunMatch"))
                            .sizeQuery(valid.get("size"))
                            .execute(Function.identity());
                }, BffApiContractConfig.SUCCESS_STATUS),
                validators.ok()
                        .as(SENDER)
                        .apiCall(() -> apiClient.notificationSent().searchSentNotificationsV1())
                        .queryParams(query)
                        .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, wafBlocked())
                        .targets(FuzzScenario.REMOVED, validationError(), named("startDate", "endDate", "size"))
                        .targets(FuzzScenario.REPLACED_WITH_NULL, validationError(), named("startDate", "endDate", "size", "status"))
                        .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, ok(), named("recipientId", "iunMatch", "status"))
                        .targets(List.of(FuzzScenario.REPLACED_WITH_BLANK_STRING, FuzzScenario.REPLACED_WITH_URL_INJECTION,
                                FuzzScenario.REPLACED_WITH_WRONG_TYPE_NUMBER), ok(), named("recipientId", "iunMatch"))
                        .tests());
    }

    // ===========================
    // POST /bff/v1/notifications/sent
    // ===========================

    /**
     * Il BFF valida in modo sincrono solo lo schema ({@code schemas-pn-notification.yaml} di pn-delivery):
     * i controlli di business (documenti, indirizzi, pagamenti) sono asincroni e portano la richiesta in
     * REFUSED dopo il 202. Molti campi testuali dello schema non hanno {@code minLength} e hanno pattern
     * permissivi ({@code ^.*$}, ASCII stampabile), quindi stringa vuota, blank e URL sono valori conformi:
     * le aspettative dedicate sotto riportano a 202 i casi che il default della policy (400) tratterebbe
     * come errori. Ogni elenco cita il vincolo dello spec che rende il valore valido.
     * <p>
     * Scostamento dallo spec osservato al primo run: {@code physicalAddress.province} e' opzionale nello
     * schema, ma senza il BFF risponde 400 (la provincia e' richiesta per un indirizzo italiano).
     */
    @TestFactory
    Stream<DynamicTest> newSentNotificationV1() {
        return withBaseline(
                baseline(() -> apiClient.notificationSent().newSentNotificationV1()
                        .body(requestFactory.newNotificationRequest(sender(), recipientSpec(0)))
                        .execute(Function.identity()), BffApiContractConfig.ACCEPTED_STATUS),
                validators.accepted()
                        .as(SENDER)
                        .apiCall(() -> apiClient.notificationSent().newSentNotificationV1())
                        .payload(() -> requestFactory.newNotificationRequest(sender(), recipientSpec(0)))
                        .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, accepted(), NewNotificationTargets.EMPTY_ALLOWED)
                        .targets(FuzzScenario.REPLACED_WITH_BLANK_STRING, accepted(), NewNotificationTargets.BLANK_ALLOWED)
                        .targets(FuzzScenario.REPLACED_WITH_URL_INJECTION, accepted(), NewNotificationTargets.URL_ALLOWED)
                        .targets(FuzzScenario.REPLACED_WITH_LONG_STRING, accepted(), NewNotificationTargets.LONG_ALLOWED)
                        .targets(FuzzScenario.REPLACED_WITH_ZERO, accepted(), NewNotificationTargets.ZERO_ALLOWED)
                        .targets(FuzzScenario.REPLACED_WITH_NEGATIVE_VALUE, accepted(), NewNotificationTargets.NEGATIVE_ALLOWED)
                        .targets(FuzzScenario.REMOVED, validationError(), NewNotificationTargets.REQUIRED_BY_BFF)
                        .tests());
    }

    /**
     * Campi di {@link NewNotificationRequestV26} per cui il valore mutato e' conforme allo schema, raggruppati
     * per scenario. I campi assenti da un elenco ricevono il 400 di default (vincolo violato o controllo del
     * BFF piu' stretto dello schema, es. {@code recipients[].denomination} blank).
     */
    private static final class NewNotificationTargets {

        /** Nessun {@code minLength}: pattern {@code ^.*$}, ASCII stampabile ({@code idempotenceToken},
         *  {@code group}) o {@code ^(\w|\ |\-)*$} con {@code minLength: 0} ({@code zip}). */
        static final List<TargetExpression<NewNotificationRequestV26>> EMPTY_ALLOWED = List.of(
                NewNotificationRequestV26::getIdempotenceToken,
                NewNotificationRequestV26::getPaProtocolNumber,
                NewNotificationRequestV26::getSubject,
                NewNotificationRequestV26::getAbstract,
                NewNotificationRequestV26::getGroup,
                r -> r.getRecipients().get(0).getInternalId(),
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getAt();
                },
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getAddressDetails();
                },
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getZip();
                },
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getMunicipalityDetails();
                },
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getForeignState();
                },
                r -> r.getDocuments().get(0).getRef().getVersionToken());

        /** Come {@link #EMPTY_ALLOWED}, piu' i campi con {@code minLength} 1 o 2, che tre spazi rispettano. */
        static final List<TargetExpression<NewNotificationRequestV26>> BLANK_ALLOWED = concat(EMPTY_ALLOWED, List.of(
                NewNotificationRequestV26::getSenderDenomination,
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getAddress();
                },
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getMunicipality();
                },
                r -> r.getDocuments().get(0).getTitle()));

        /** Pattern {@code ^.*$} o ASCII stampabile. Esclusi {@code zip} (pattern senza {@code :/.}) e
         *  {@code group} (deve essere un gruppo del mittente). */
        static final List<TargetExpression<NewNotificationRequestV26>> URL_ALLOWED = List.of(
                NewNotificationRequestV26::getIdempotenceToken,
                NewNotificationRequestV26::getPaProtocolNumber,
                NewNotificationRequestV26::getSubject,
                NewNotificationRequestV26::getAbstract,
                NewNotificationRequestV26::getSenderDenomination,
                r -> r.getRecipients().get(0).getInternalId(),
                r -> r.getRecipients().get(0).getDenomination(),
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getAt();
                },
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getAddress();
                },
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getAddressDetails();
                },
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getMunicipality();
                },
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getMunicipalityDetails();
                },
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getProvince();
                },
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getForeignState();
                },
                r -> r.getDocuments().get(0).getRef().getVersionToken(),
                r -> r.getDocuments().get(0).getTitle());

        /** Nessun {@code maxLength} nello schema interno: {@code internalId} non ha vincoli,
         *  {@code Denomination} ha il {@code maxLength: 88} solo nella versione external. */
        static final List<TargetExpression<NewNotificationRequestV26>> LONG_ALLOWED = List.of(
                NewNotificationRequestV26::getSenderDenomination,
                r -> r.getRecipients().get(0).getInternalId());

        /** {@code minimum: 0} ({@code paFee}, {@code vat}, {@code physicalCommunicationPriority}) o nessun
         *  minimo ({@code amount}). */
        static final List<TargetExpression<NewNotificationRequestV26>> ZERO_ALLOWED = List.of(
                NewNotificationRequestV26::getAmount,
                NewNotificationRequestV26::getPaFee,
                NewNotificationRequestV26::getVat,
                NewNotificationRequestV26::getPhysicalCommunicationPriority);

        /** {@code amount}: intero senza {@code minimum}. */
        static final List<TargetExpression<NewNotificationRequestV26>> NEGATIVE_ALLOWED = List.of(
                NewNotificationRequestV26::getAmount);

        /** Opzionali nello schema, richiesti dal BFF (scostamento). */
        static final List<TargetExpression<NewNotificationRequestV26>> REQUIRED_BY_BFF = List.of(
                r -> {
                    NotificationPhysicalAddress physicalAddress = r.getRecipients().get(0).getPhysicalAddress();
                    assert physicalAddress != null;
                    return physicalAddress.getProvince();
                });

        private NewNotificationTargets() {
        }

        private static <T> List<T> concat(List<T> first, List<T> second) {
            return Stream.concat(first.stream(), second.stream()).toList();
        }
    }

    // ===========================
    // GET /bff/v1/notifications/sent/{iun}
    // ===========================

    /**
     * Stringa di 5000 caratteri nel path: 414 dall'API Gateway. Lo IUN vuoto ({@code /sent/}) risponde 400:
     * e' la ricerca, senza le date obbligatorie.
     */
    @TestFactory
    Stream<DynamicTest> getSentNotificationV1() {
        return withBaseline(
                baseline(() -> apiClient.notificationSent().getSentNotificationV1()
                        .iunPath(acceptedIun())
                        .execute(Function.identity()), BffApiContractConfig.SUCCESS_STATUS),
                validators.ok()
                        .as(SENDER)
                        .apiCall(() -> apiClient.notificationSent().getSentNotificationV1())
                        .pathParams(() -> params("iun", acceptedIun()))
                        .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, uriTooLong())
                        .tests());
    }

    // ===========================
    // GET /bff/v1/notifications/sent/{iun}/timeline
    // ===========================

    /**
     * Stringa di 5000 caratteri nel path: 414 dall'API Gateway.
     */
    @TestFactory
    Stream<DynamicTest> getSentNotificationTimelineV1() {
        return withBaseline(
                baseline(() -> apiClient.notificationSent().getSentNotificationTimelineV1()
                        .iunPath(acceptedIun())
                        .execute(Function.identity()), BffApiContractConfig.SUCCESS_STATUS),
                validators.ok()
                        .as(SENDER)
                        .apiCall(() -> apiClient.notificationSent().getSentNotificationTimelineV1())
                        .pathParams(() -> params("iun", acceptedIun()))
                        .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, uriTooLong())
                        .tests());
    }

    // ===========================
    // GET /bff/v1/notifications/sent/{iun}/documents/{documentType}
    // ===========================

    /**
     * Baseline: il primo documento allegato ({@code ATTACHMENT}, {@code documentIdx} 0). {@code AAR} e
     * {@code LEGAL_FACT} richiedono un {@code documentId} prodotto dal workflow, non disponibile appena accettata.
     * <p>
     * Aspettative dedicate:
     * <ul>
     *   <li>segmento di path vuoto: 403 dall'API Gateway (rotta inesistente); 5000 caratteri: 414;</li>
     *   <li>{@code documentIdx} 0 e' il documento della baseline → 200; negativo, minimo o massimo intero
     *       → 404 (documento inesistente, risposta documentata); {@code "null"} non e' un intero → 400.</li>
     * </ul>
     * Scostamento dallo spec osservato al primo run: {@code documentIdx} e' opzionale, ma per
     * {@code ATTACHMENT} senza il BFF risponde 400.
     */
    @TestFactory
    Stream<DynamicTest> getSentNotificationDocumentV1() {
        return withBaseline(
                baseline(() -> apiClient.notificationSent().getSentNotificationDocumentV1()
                        .iunPath(acceptedIun())
                        .documentTypePath(BffDocumentType.ATTACHMENT)
                        .documentIdxQuery(0)
                        .execute(Function.identity()), BffApiContractConfig.SUCCESS_STATUS),
                validators.ok()
                        .as(SENDER)
                        .apiCall(() -> apiClient.notificationSent().getSentNotificationDocumentV1())
                        .pathParams(() -> params("iun", acceptedIun(), "documentType", BffDocumentType.ATTACHMENT))
                        .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, noRoute(), named("iun", "documentType"))
                        .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, uriTooLong())
                        .queryParams(() -> params("documentIdx", 0))
                        .targets(List.of(FuzzScenario.REMOVED, FuzzScenario.REPLACED_WITH_NULL), validationError(), named("documentIdx"))
                        .targets(FuzzScenario.REPLACED_WITH_ZERO, ok(), named("documentIdx"))
                        .targets(OUT_OF_RANGE_INDEX, notFound(), named("documentIdx"))
                        .tests());
    }

    // ===========================
    // GET /bff/v1/notifications/sent/{iun}/payments/{recipientIdx}/{attachmentName}
    // ===========================

    /**
     * Baseline: l'avviso pagoPA del primo pagamento del primo destinatario.
     * <p>
     * Aspettative dedicate:
     * <ul>
     *   <li>segmento di path vuoto: 403 dall'API Gateway (rotta inesistente); 5000 caratteri: 414;</li>
     *   <li>indici a 0: sono quelli della baseline → 200; indici negativi, minimo o massimo intero → 404,
     *       come per {@code documentIdx} di {@code getSentNotificationDocumentV1};</li>
     *   <li>senza query param → 200 ({@code attachmentIdx} e' opzionale); {@code "null"} non e' un intero → 400.</li>
     * </ul>
     * Difetto osservato al primo run, lasciato fallire: {@code recipientIdx} negativo o minimo intero e
     * {@code attachmentIdx} negativo, minimo o massimo intero rispondono 500 "Unexpected error".
     */
    @TestFactory
    Stream<DynamicTest> getSentNotificationPaymentV1() {
        return withBaseline(
                baseline(() -> apiClient.notificationSent().getSentNotificationPaymentV1()
                        .iunPath(acceptedIun())
                        .recipientIdxPath(0)
                        .attachmentNamePath("PAGOPA")
                        .attachmentIdxQuery(0)
                        .execute(Function.identity()), BffApiContractConfig.SUCCESS_STATUS),
                validators.ok()
                        .as(SENDER)
                        .apiCall(() -> apiClient.notificationSent().getSentNotificationPaymentV1())
                        .pathParams(() -> params("iun", acceptedIun(), "recipientIdx", 0, "attachmentName", "PAGOPA"))
                        .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, noRoute(), named("iun", "attachmentName"))
                        .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, uriTooLong())
                        .targets(FuzzScenario.REPLACED_WITH_ZERO, ok(), named("recipientIdx"))
                        .targets(OUT_OF_RANGE_INDEX, notFound(), named("recipientIdx"))
                        .queryParams(() -> params("attachmentIdx", 0))
                        .targets(List.of(FuzzScenario.REMOVED, FuzzScenario.REPLACED_WITH_NULL), ok(), List.of(allParams()))
                        .targets(FuzzScenario.REPLACED_WITH_NULL, validationError(), named("attachmentIdx"))
                        .targets(FuzzScenario.REPLACED_WITH_ZERO, ok(), named("attachmentIdx"))
                        .targets(OUT_OF_RANGE_INDEX, notFound(), named("attachmentIdx"))
                        .tests());
    }

    // ===========================
    // PUT /bff/v1/notifications/sent/{iun}/cancel
    // ===========================

    /**
     * Baseline su una notifica accettata dedicata, che viene annullata. I casi mutati partono dalla notifica
     * condivisa: ogni mutazione dello IUN e' uno IUN non valido, quindi non la annullano.
     * <p>
     * Segmento di path vuoto ({@code /sent//cancel}): 403 dall'API Gateway (rotta inesistente);
     * 5000 caratteri: 414.
     */
    @TestFactory
    Stream<DynamicTest> notificationCancellationV1() {
        return withBaseline(
                baseline(() -> apiClient.notificationSent().notificationCancellationV1()
                        .iunPath(newAcceptedNotification(0))
                        .execute(Function.identity()), BffApiContractConfig.ACCEPTED_STATUS),
                validators.accepted()
                        .as(SENDER)
                        .apiCall(() -> apiClient.notificationSent().notificationCancellationV1())
                        .pathParams(() -> params("iun", acceptedIun()))
                        .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, noRoute(), named("iun"))
                        .scenario(FuzzScenario.REPLACED_WITH_LONG_STRING, uriTooLong())
                        .tests());
    }

    // ===========================
    // POST /bff/v1/notifications/sent/documents/preload
    // ===========================

    /**
     * Scostamento dallo spec osservato al primo run: {@code contentType} e' opzionale (solo {@code sha256} e'
     * required), ma senza il BFF risponde 400.
     */
    @TestFactory
    Stream<DynamicTest> preSignedUploadV1() {
        List<TargetExpression<PreLoadRequests>> contentType = List.of(requests -> requests.get(0).getContentType());
        return withBaseline(
                baseline(() -> apiClient.notificationSent().preSignedUploadV1()
                        .body(requestFactory.preloadRequest())
                        .execute(Function.identity()), BffApiContractConfig.SUCCESS_STATUS),
                validators.ok()
                        .as(SENDER)
                        .apiCall(() -> apiClient.notificationSent().preSignedUploadV1())
                        .payload(requestFactory::preloadRequest)
                        .targets(FuzzScenario.REMOVED, validationError(), contentType)
                        .tests());
    }

    // ===========================
    // Precondizioni e baseline
    // ===========================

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
     * Notifica accettata condivisa, con un pagamento pagoPA: creata alla prima richiesta. Se la creazione
     * fallisce (es. richiesta ferma in WAITING oltre il timeout) l'errore viene memorizzato, cosi' le altre
     * operazioni falliscono subito invece di ripetere l'attesa.
     */
    private String acceptedIun() {
        if (acceptedIunFailure != null) {
            throw new IllegalStateException("Precondizione non disponibile: la notifica accettata condivisa non e' stata creata",
                    acceptedIunFailure);
        }
        if (acceptedIun == null) {
            try {
                acceptedIun = newAcceptedNotification(1);
            } catch (RuntimeException e) {
                acceptedIunFailure = e;
                throw e;
            }
        }
        return acceptedIun;
    }

    private String newAcceptedNotification(int pagoPaPayments) {
        User sender = sender();
        return sendJourney
                .prepareNotification(new LegalNotificationCreationCommand()
                        .sender(sender)
                        .subject(SUBJECT)
                        .recipient(recipientSpec(pagoPaPayments)))
                .sendNotification(sender, NotificationStatus.ACCEPTED)
                .get(LegalNotificationDomain.class)
                .getIun();
    }

    /**
     * Caso baseline: la richiesta valida, senza mutazioni, eseguita come {@link #SENDER} con l'aspettativa
     * sullo status documentato. Le precondizioni create nel supplier usano la stessa utenza.
     */
    private DynamicTest baseline(Supplier<Response> call, int expectedStatus) {
        return DynamicTest.dynamicTest("[baseline] richiesta valida, status documentato", () -> {
            currentUserSession.setUser(sender());
            call.get().then().statusCode(expectedStatus);
        });
    }

    /**
     * Parametri path o query in una {@link LinkedHashMap}: le {@link TargetExpression} li selezionano con
     * {@code params -> params.get(nome)}, che richiede una mappa simulabile (non {@code Map.of}).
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

    /** L'intero insieme dei parametri, bersaglio dei casi che li rimuovono o annullano tutti insieme. */
    private static TargetExpression<Map<String, Object>> allParams() {
        return params -> params;
    }

    private static Consumer<Response> ok() {
        return BffApiContractConfig.status(BffApiContractConfig.SUCCESS_STATUS);
    }

    private static Consumer<Response> accepted() {
        return BffApiContractConfig.status(BffApiContractConfig.ACCEPTED_STATUS);
    }

    private static Consumer<Response> validationError() {
        return BffApiContractConfig.status(BffApiContractConfig.VALIDATION_ERROR_STATUS);
    }

    private static Consumer<Response> notFound() {
        return BffApiContractConfig.status(BffApiContractConfig.NOT_FOUND_STATUS);
    }

    private static Consumer<Response> wafBlocked() {
        return BffApiContractConfig.status(BffApiContractConfig.WAF_BLOCKED_STATUS);
    }

    private static Consumer<Response> noRoute() {
        return BffApiContractConfig.status(BffApiContractConfig.NO_ROUTE_STATUS);
    }

    private static Consumer<Response> uriTooLong() {
        return BffApiContractConfig.status(BffApiContractConfig.URI_TOO_LONG_STATUS);
    }

    private static Stream<DynamicTest> withBaseline(DynamicTest baseline, Stream<DynamicTest> fuzzCases) {
        return Stream.concat(Stream.of(baseline), fuzzCases);
    }
}
