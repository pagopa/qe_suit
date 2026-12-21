package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadNotificationDocumentGateway;
import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import it.pagopa.send.web.notification_details.infrastructure.page.MittenteNotificationDetailsPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Scarica un documento dal dettaglio della notifica nel portale della PA: l'atto dai documenti allegati, l'avviso di
 * avvenuta ricezione dalla sezione "Dettaglio della notifica" (c'è solo dall'invio in corso in poi).
 */
@Service
@RequiredArgsConstructor
public class WebDownloadNotificationDocumentGateway implements DownloadNotificationDocumentGateway {

    private final MittenteNotificationDetailsPage notificationDetailsPage;
    private final WebPdfDownloader pdfDownloader;

    @Override
    public String downloadDocument(String iun, NotificationDocumentType type) {
        clickDocument(iun, type);
        return pdfDownloader.downloadPdfFromCurrentUrl();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }

    // dal dettaglio, il primo documento del tipo richiesto
    private void clickDocument(String iun, NotificationDocumentType type) {
        notificationDetailsPage.navigateTo(iun);
        notificationDetailsPage.assertLoaded();
        List<Button> buttons = switch (type) {
            case ATTACHMENT -> notificationDetailsPage.attachmentSection().documentButtons();
            case AAR -> notificationDetailsPage.aarButtons();
        };
        buttons.stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("Nessun documento " + type + " nel dettaglio della notifica " + iun))
                .click();
    }
}
