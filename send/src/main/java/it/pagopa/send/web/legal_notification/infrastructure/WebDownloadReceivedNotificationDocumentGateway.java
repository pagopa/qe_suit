package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadReceivedNotificationDocumentGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Scarica il primo atto dal dettaglio della notifica ricevuta, nel portale del destinatario. */
@Service
@RequiredArgsConstructor
public class WebDownloadReceivedNotificationDocumentGateway implements DownloadReceivedNotificationDocumentGateway {

    private final WebReceivedNotificationPages pages;
    private final WebPdfDownloader pdfDownloader;

    @Override
    public String downloadReceivedNotificationDocument(String iun) {
        pages.openDetail(iun);
        pages.firstDocument().click();
        return pdfDownloader.downloadPdfFromCurrentUrl();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }
}
