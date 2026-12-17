package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.template.RestClient;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.infrastructure.template.action.TestChainFactory;
import it.pagopa.send.generated.openapi.clients.bff.ApiClient;
import it.pagopa.send.generated.openapi.clients.bff.model.BffDocumentDownloadMetadataResponse;
import it.pagopa.send.generated.openapi.clients.bff.model.BffFullNotificationV1;
import it.pagopa.send.generated.openapi.clients.bff.model.BffFullNotificationsResponse;
import it.pagopa.send.generated.openapi.clients.bff.model.BffNotificationTimelineResponse;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * API del BFF per le notifiche ricevute, chiamate con la sessione dell'utente dello scenario (il destinatario):
 * ricerca, dettaglio e cronologia della notifica e download di atti, attestazioni e bollettini.
 */
@Component
public class ReceivedNotificationRestClient extends RestClient {

    private static final int SEARCH_PAGE_SIZE = 10;

    private final ApiClient apiClient;

    public ReceivedNotificationRestClient(TestChainFactory chainFactory, ApiClient apiClient) {
        super(chainFactory);
        this.apiClient = apiClient;
    }

    /**
     * Notifiche ricevute con lo IUN indicato; il BFF vuole sempre le date, come istanti, e la dimensione della pagina.
     */
    public TestChain<BffFullNotificationsResponse> searchByIun(String iun, String startDate, String endDate) {
        return execute(
                () -> apiClient.notificationReceived().searchReceivedNotificationsV1()
                        .iunMatchQuery(iun).startDateQuery(startDate).endDateQuery(endDate)
                        .sizeQuery(SEARCH_PAGE_SIZE)
                        .execute(Function.identity()),
                BffFullNotificationsResponse.class
        );
    }

    public TestChain<BffFullNotificationV1> read(String iun) {
        return execute(
                () -> apiClient.notificationReceived().getReceivedNotificationV1().iunPath(iun).execute(Function.identity()),
                BffFullNotificationV1.class
        );
    }

    public TestChain<BffNotificationTimelineResponse> readTimeline(String iun) {
        return execute(
                () -> apiClient.notificationReceived().getReceivedNotificationTimelineV1().iunPath(iun).execute(Function.identity()),
                BffNotificationTimelineResponse.class
        );
    }

    /** Documento allegato alla notifica, per indice. */
    public TestChain<BffDocumentDownloadMetadataResponse> downloadAttachment(String iun, int documentIndex) {
        return execute(
                () -> apiClient.notificationReceived().getReceivedNotificationDocumentV1()
                        .iunPath(iun).documentTypePath("ATTACHMENT").documentIdxQuery(documentIndex)
                        .execute(Function.identity()),
                BffDocumentDownloadMetadataResponse.class
        );
    }

    /** Avviso di avvenuta ricezione, per id. */
    public TestChain<BffDocumentDownloadMetadataResponse> downloadReceiptNotice(String iun, String documentId) {
        return execute(
                () -> apiClient.notificationReceived().getReceivedNotificationDocumentV1()
                        .iunPath(iun).documentTypePath("AAR").documentIdQuery(documentId)
                        .execute(Function.identity()),
                BffDocumentDownloadMetadataResponse.class
        );
    }

    /** Attestazione opponibile a terzi, per chiave (es. {@code safestorage://PN_LEGAL_FACTS-...}). */
    public TestChain<BffDocumentDownloadMetadataResponse> downloadLegalFact(String iun, String legalFactKey) {
        return execute(
                () -> apiClient.notificationReceived().getReceivedNotificationDocumentV1()
                        .iunPath(iun).documentTypePath("LEGAL_FACT").documentIdQuery(legalFactKey)
                        .execute(Function.identity()),
                BffDocumentDownloadMetadataResponse.class
        );
    }

    /** Bollettino di pagamento (es. {@code PAGOPA}), per indice del pagamento. */
    public TestChain<BffDocumentDownloadMetadataResponse> downloadPaymentAttachment(String iun, String attachmentName,
                                                                                   int paymentIndex) {
        return execute(
                () -> apiClient.notificationReceived().getReceivedNotificationPaymentV1()
                        .iunPath(iun).attachmentNamePath(attachmentName).attachmentIdxQuery(paymentIndex)
                        .execute(Function.identity()),
                BffDocumentDownloadMetadataResponse.class
        );
    }
}
