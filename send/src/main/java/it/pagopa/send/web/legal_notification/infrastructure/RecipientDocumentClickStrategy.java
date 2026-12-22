package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import it.pagopa.send.common.user.domain.UserType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Dal dettaglio della notifica ricevuta, il primo atto.
 */
@Component
@RequiredArgsConstructor
class RecipientDocumentClickStrategy implements DocumentClickStrategy {

    private final ReceivedNotificationNavigator receivedNotificationNavigator;

    @Override
    public void clickDocument(String iun, NotificationDocumentType type) {
        receivedNotificationNavigator.openDetail(iun);
        receivedNotificationNavigator.firstAttachment().click();
    }

    @Override
    public boolean supports(UserType userType) {
        return userType == UserType.PF || userType == UserType.PG;
    }
}
