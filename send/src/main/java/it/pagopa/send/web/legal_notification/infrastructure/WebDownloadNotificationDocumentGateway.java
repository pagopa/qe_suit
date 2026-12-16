package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadNotificationDocumentGateway;
import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.notification_details.infrastructure.page.MittenteNotificationDetailsPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Scarica un documento dal dettaglio della notifica, nel portale dell'utente della sessione: l'atto dai documenti
 * allegati e, solo per la PA, l'avviso di avvenuta ricezione dalla sezione "Dettaglio della notifica" (c'è solo
 * dall'invio in corso in poi).
 */
@Service
@RequiredArgsConstructor
public class WebDownloadNotificationDocumentGateway implements DownloadNotificationDocumentGateway {

    private final CurrentUserSession currentUserSession;
    private final MittenteNotificationDetailsPage notificationDetailsPage;
    private final WebReceivedNotificationPages receivedNotificationPages;
    private final WebPdfDownloader pdfDownloader;

    @Override
    public String downloadDocument(String iun, NotificationDocumentType type) {
        if (isSender()) {
            clickDocumentAsSender(iun, type);
        } else {
            clickDocumentAsRecipient(iun, type);
        }
        return pdfDownloader.downloadPdfFromCurrentUrl();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }

    // dal dettaglio, il primo documento del tipo richiesto
    private void clickDocumentAsSender(String iun, NotificationDocumentType type) {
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

    private void clickDocumentAsRecipient(String iun, NotificationDocumentType type) {
        if (type != NotificationDocumentType.ATTACHMENT) {
            throw new UnsupportedOperationException("Il destinatario può scaricare solo l'atto, non il documento " + type);
        }
        receivedNotificationPages.openDetail(iun);
        receivedNotificationPages.firstDocument().click();
    }

    private boolean isSender() {
        return currentUserSession.getUser().getType() == UserType.PA;
    }
}
