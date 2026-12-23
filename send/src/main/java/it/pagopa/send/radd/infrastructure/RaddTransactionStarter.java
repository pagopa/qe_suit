package it.pagopa.send.radd.infrastructure;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import it.pagopa.send.generated.openapi.clients.radd.ApiClient;
import it.pagopa.send.radd.infrastructure.RaddDocumentUploader.RaddUpload;
import it.pagopa.utils.async.PollingUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Avvio delle transazioni RADD ACT/AOR usate come precondizione dei contract test. Ogni tentativo usa un
 * {@code operationId} nuovo (uno gia' usato risponde code 5). Se i documenti sono temporaneamente non disponibili
 * (code 2, NotReady) lo spec chiede di riprovare con una nuova transazione: qui si ripete upload + start fino a un
 * esito diverso da NotReady.
 * <p>
 * Le start non falliscono se il servizio risponde con uno {@code status.code} diverso da 0 (HTTP 200 con esito di
 * business): la {@link RaddTransaction} lo riporta e il chiamante decide con {@link RaddTransaction#started()}. Lo
 * {@code status.code} si legge dal JSON e non dal DTO generato: gli enum dei codici non coprono tutti i valori che il
 * servizio puo' restituire e la deserializzazione fallirebbe.
 */
@Slf4j
@Component
public class RaddTransactionStarter {

    private static final Duration NOT_READY_TIMEOUT = Duration.ofMinutes(5);
    private static final Duration NOT_READY_INTERVAL = Duration.ofSeconds(10);

    private final ApiClient apiClient;
    private final RaddRequestFactory requestFactory;
    private final RaddDocumentUploader uploader;

    public RaddTransactionStarter(
            @Qualifier("raddApiClient") ApiClient apiClient,
            RaddRequestFactory requestFactory,
            RaddDocumentUploader uploader
    ) {
        this.apiClient = apiClient;
        this.requestFactory = requestFactory;
        this.uploader = uploader;
    }

    public RaddTransaction startAct(String iun, String recipientTaxId) {
        return startUntilReady("ACT", upload -> apiClient.actOperations().startActTransaction()
                .body(requestFactory.actStartRequest(upload, iun, recipientTaxId))
                .execute(Function.identity()));
    }

    public RaddTransaction startAor(String recipientTaxId) {
        return startUntilReady("AOR", upload -> apiClient.aorOperations().startAorTransaction()
                .body(requestFactory.aorStartRequest(upload, recipientTaxId))
                .execute(Function.identity()));
    }

    private RaddTransaction startUntilReady(String type, Function<RaddUpload, Response> start) {
        Supplier<RaddTransaction> attempt = () -> {
            RaddUpload upload = uploader.uploadValidDocuments();
            RaddTransaction transaction = toTransaction(type, upload.operationId(), start.apply(upload));
            log.info("Start transaction RADD {} {}: status.code {}", type, transaction.operationId(), transaction.code());
            return transaction;
        };
        return PollingUtils.pollUntil(
                attempt,
                transaction -> !transaction.notReady(),
                NOT_READY_TIMEOUT,
                NOT_READY_INTERVAL,
                "Documenti RADD ancora non disponibili (status.code 2) dopo " + NOT_READY_TIMEOUT
        );
    }

    private static RaddTransaction toTransaction(String type, String operationId, Response response) {
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Start transaction RADD " + type + " " + operationId
                    + " fallita con HTTP " + response.statusCode() + ": " + response.asString());
        }
        JsonPath body = response.jsonPath();
        return new RaddTransaction(operationId, body.getInt("status.code"));
    }

    /**
     * Transazione RADD richiesta con una start. Le API RADD rispondono HTTP 200 anche agli esiti di business: lo
     * stato reale e' {@code status.code} della risposta.
     *
     * @param operationId identificativo dell'operazione, scelto dal chiamante
     * @param code        {@code status.code} della start: 0 OK, 2 NotReady, 3 stampa gia' eseguita, 4 documenti non
     *                    disponibili, 5 operationId gia' presente, 10 input non valido, 80 notifica annullata, 99 KO
     */
    public record RaddTransaction(String operationId, int code) {

        public static final int OK = 0;
        public static final int UNKNOWN_TRANSACTION = 1;
        public static final int NOT_READY = 2;
        public static final int ALREADY_PRINTED = 3;
        public static final int INVALID_INPUT = 10;

        public boolean started() {
            return code == OK;
        }

        public boolean notReady() {
            return code == NOT_READY;
        }

        public boolean alreadyPrinted() {
            return code == ALREADY_PRINTED;
        }
    }
}
