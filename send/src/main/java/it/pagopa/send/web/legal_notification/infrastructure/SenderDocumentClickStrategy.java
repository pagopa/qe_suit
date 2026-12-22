package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.notification_details.infrastructure.page.MittenteNotificationDetailsPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Dal dettaglio della notifica del mittente, il primo documento del tipo richiesto: l'atto dai documenti allegati o
 * l'avviso di avvenuta ricezione dalla sezione "Dettaglio della notifica" (c'è solo dall'invio in corso in poi).
 */
@Component
@RequiredArgsConstructor
class SenderDocumentClickStrategy implements DocumentClickStrategy {

    private final MittenteNotificationDetailsPage notificationDetailsPage;

    @Override
    public void clickDocument(String iun, NotificationDocumentType type) {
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

    @Override
    public boolean supports(UserType userType) {
        return userType == UserType.PA;
    }
}
