package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadNotificationDocumentGateway;
import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import it.pagopa.send.common.legal_notification.infrastructure.PdfSignatureReader;
import it.pagopa.send.generated.openapi.clients.bff.model.BffDocumentDownloadMetadataResponse;
import it.pagopa.send.generated.openapi.clients.bff.model.BffFullNotificationV1;
import it.pagopa.send.generated.openapi.clients.bff.model.BffNotificationDetailDocument;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Scarica un documento della notifica dal BFF: l'atto per indice, l'avviso di avvenuta ricezione del primo
 * destinatario con il suo id tra gli altri documenti del dettaglio. Il BFF restituisce l'indirizzo firmato del file, o
 * un tempo di attesa se il documento non è ancora pronto; del file si verificano i primi byte.
 */
@Service
@RequiredArgsConstructor
public class BffDownloadNotificationDocumentGateway implements DownloadNotificationDocumentGateway {

    private static final Duration READY_TIMEOUT = Duration.ofMinutes(2);
    private static final Duration READY_INTERVAL = Duration.ofSeconds(5);

    private final LegalNotificationRestClient restClient;
    private final PdfSignatureReader pdfSignatureReader;

    @Override
    public String downloadDocument(String iun, NotificationDocumentType type) {
        Supplier<TestChain<BffDocumentDownloadMetadataResponse>> download = switch (type) {
            case ATTACHMENT -> () -> restClient.downloadDocument(iun, type.name(), 0);
            case AAR -> {
                String receiptNoticeId = firstReceiptNoticeId(iun);
                yield () -> restClient.downloadDocumentById(iun, type.name(), receiptNoticeId);
            }
        };
        BffDocumentDownloadMetadataResponse document = PollingUtils.pollUntil(
                () -> read(download.get(), iun, type),
                response -> response.getUrl() != null,
                READY_TIMEOUT,
                READY_INTERVAL,
                "Il documento " + type + " della notifica " + iun + " non è pronto");
        pdfSignatureReader.assertPdf(document.getUrl(), "Il documento " + type + " della notifica " + iun);
        return document.getFilename();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }

    // un errore del BFF fallisce subito: non va scambiato per un documento ancora da preparare
    private static BffDocumentDownloadMetadataResponse read(TestChain<BffDocumentDownloadMetadataResponse> download,
                                                            String iun, NotificationDocumentType type) {
        ApiResponse response = (ApiResponse) download.withoutPolling().getRaw();
        if (!response.is2xxSuccessful()) {
            throw new IllegalStateException("Download del documento " + type + " della notifica " + iun + " rifiutato: HTTP "
                    + response.getStatusCode() + " " + new String(response.asByteArray(), StandardCharsets.UTF_8));
        }
        return response.as(BffDocumentDownloadMetadataResponse.class);
    }

    // c'è un avviso per destinatario, dall'invio in corso in poi
    private String firstReceiptNoticeId(String iun) {
        BffFullNotificationV1 notification = restClient.read(iun).withPolling(PollingStrategy.UNTIL_SUCCESS).get();
        return Optional.ofNullable(notification.getOtherDocuments()).orElse(List.of()).stream()
                .filter(document -> NotificationDocumentType.AAR.name().equals(document.getDocumentType()))
                .map(BffNotificationDetailDocument::getDocumentId)
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Nessun avviso di avvenuta ricezione per la notifica " + iun));
    }
}
