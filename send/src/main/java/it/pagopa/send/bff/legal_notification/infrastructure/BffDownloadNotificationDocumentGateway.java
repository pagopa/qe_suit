package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadNotificationDocumentGateway;
import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import it.pagopa.send.common.legal_notification.infrastructure.StoredFilePrefix;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.generated.openapi.clients.bff.model.BffFullNotificationV1;
import it.pagopa.send.generated.openapi.clients.bff.model.BffNotificationDetailDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Scarica un documento della notifica dal BFF, tra quelle inviate per la PA e tra quelle ricevute per il destinatario:
 * l'atto per indice, l'avviso di avvenuta ricezione del primo destinatario con il suo id tra gli altri documenti del
 * dettaglio.
 */
@Service
@RequiredArgsConstructor
public class BffDownloadNotificationDocumentGateway implements DownloadNotificationDocumentGateway {

    private final CurrentUserSession currentUserSession;
    private final LegalNotificationRestClient restClient;
    private final ReceivedNotificationRestClient receivedRestClient;
    private final BffDocumentDownloader documentDownloader;

    @Override
    public String downloadDocument(String iun, NotificationDocumentType type) {
        String description = "Il documento " + type + " della notifica " + iun;
        return isSender() ? downloadAsSender(iun, type, description) : downloadAsRecipient(iun, type, description);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }

    private String downloadAsSender(String iun, NotificationDocumentType type, String description) {
        return switch (type) {
            case ATTACHMENT -> documentDownloader.downloadPdf(
                    () -> restClient.downloadDocument(iun, type.name(), 0),
                    StoredFilePrefix.of(type).getValue(), description);
            case AAR -> {
                String receiptNoticeId = firstReceiptNoticeId(iun);
                yield documentDownloader.downloadPdf(
                        () -> restClient.downloadDocumentById(iun, type.name(), receiptNoticeId),
                        StoredFilePrefix.of(type).getValue(), description);
            }
        };
    }

    private String downloadAsRecipient(String iun, NotificationDocumentType type, String description) {
        return documentDownloader.downloadPdf(() -> receivedRestClient.downloadAttachment(iun, 0),
                StoredFilePrefix.of(type).getValue(), description);
    }

    private boolean isSender() {
        return currentUserSession.getUser().getType() == UserType.PA;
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
