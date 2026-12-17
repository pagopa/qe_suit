package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadRecipientAccessLegalFactGateway;
import it.pagopa.send.common.legal_notification.infrastructure.StoredFilePrefix;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Scarica l'attestazione di avvenuto accesso dalla pagina "Stato della notifica" del portale del destinatario.
 */
@Service
@RequiredArgsConstructor
public class WebDownloadRecipientAccessLegalFactGateway implements DownloadRecipientAccessLegalFactGateway {

    private final WebReceivedNotificationNavigator navigator;
    private final WebPdfDownloader pdfDownloader;

    @Override
    public String downloadRecipientAccessLegalFact(String iun) {
        navigator.openTimelineWithRecipientAccess(iun);
        navigator.recipientAccessLegalFact().click();
        return pdfDownloader.downloadPdfFromCurrentUrl(StoredFilePrefix.LEGAL_FACT.getValue());
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }
}
