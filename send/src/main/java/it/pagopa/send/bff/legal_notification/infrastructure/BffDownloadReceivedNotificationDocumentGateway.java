package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadReceivedNotificationDocumentGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Scarica dal BFF il primo atto della notifica ricevuta, con la sessione del destinatario. */
@Service
@RequiredArgsConstructor
public class BffDownloadReceivedNotificationDocumentGateway implements DownloadReceivedNotificationDocumentGateway {

    private final ReceivedNotificationRestClient restClient;
    private final BffDocumentDownloader documentDownloader;

    @Override
    public String downloadReceivedNotificationDocument(String iun) {
        return documentDownloader.downloadPdf(() -> restClient.downloadAttachment(iun, 0),
                "L'atto della notifica ricevuta " + iun);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }
}
