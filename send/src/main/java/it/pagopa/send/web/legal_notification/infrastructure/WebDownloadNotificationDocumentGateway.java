package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadNotificationDocumentGateway;
import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import it.pagopa.send.common.legal_notification.infrastructure.StoredFilePrefix;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Scarica un documento dal dettaglio della notifica, nel portale dell'utente della sessione.
 */
@Service
@RequiredArgsConstructor
public class WebDownloadNotificationDocumentGateway implements DownloadNotificationDocumentGateway {

    private final DocumentClickStrategy documentClickStrategy;
    private final WebPdfDownloader pdfDownloader;

    @Override
    public String downloadDocument(String iun, NotificationDocumentType type) {
        documentClickStrategy.clickDocument(iun, type);
        return pdfDownloader.downloadPdfFromCurrentUrl(StoredFilePrefix.of(type).getValue());
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }
}
