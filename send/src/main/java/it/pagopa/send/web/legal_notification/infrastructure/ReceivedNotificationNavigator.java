package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.TimelineComponent;
import it.pagopa.send.web.notification_search.infrastructure.suit.RecipientNotificationsPage;
import org.springframework.plugin.core.Plugin;

/**
 * Apre le pagine della notifica ricevuta nel portale del destinatario della sessione: quello dei cittadini per una
 * persona fisica, quello delle imprese per una persona giuridica.
 */
public interface ReceivedNotificationNavigator extends Plugin<UserType> {

    RecipientNotificationsPage notifications();

    void openDetail(String iun);

    void assertDetailLoaded();

    // va chiamato con il dettaglio aperto
    Button firstAttachment();

    void openTimeline(String iun);

    // va chiamato con la cronologia aperta
    TimelineComponent timeline();

    // va chiamato con la cronologia aperta
    Button recipientAccessLegalFact();
}
