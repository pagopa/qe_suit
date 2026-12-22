package it.pagopa.send.web.legal_notification.infrastructure;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.notification_details.infrastructure.page.RecipientNotificationDetailsPage;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.RecipientNotificationTimelinePage;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.TimelineComponent;
import it.pagopa.send.web.notification_search.infrastructure.suit.RecipientNotificationsPage;
import it.pagopa.utils.async.PollingUtils;
import org.springframework.plugin.core.Plugin;

import java.time.Duration;

/**
 * Apre le pagine della notifica ricevuta nel portale del destinatario della sessione: quello dei cittadini per una
 * persona fisica, quello delle imprese per una persona giuridica.
 */
public interface ReceivedNotificationNavigator extends Plugin<UserType> {

    Duration RECIPIENT_ACCESS_TIMEOUT = Duration.ofSeconds(60);
    Duration RECIPIENT_ACCESS_INTERVAL = Duration.ofSeconds(5);

    RecipientNotificationsPage notifications();

    void openDetail(String iun);

    void assertDetailLoaded();

    // va letto con il dettaglio aperto
    RecipientNotificationDetailsPage detail();

    // va chiamato con il dettaglio aperto
    Button firstAttachment();

    void openTimeline(String iun);

    /**
     * Apre la cronologia con l'attestazione di avvenuto accesso: la pagina la elenca solo se al caricamento l'accesso era
     * già registrato, quindi la si riapre finché compare.
     */
    default void openTimelineWithRecipientAccess(String iun) {
        PollingUtils.pollUntil(
                () -> {
                    openTimeline(iun);
                    return recipientAccessLegalFact().exists(FindPolicy.PRESENT);
                },
                Boolean::booleanValue,
                RECIPIENT_ACCESS_TIMEOUT,
                RECIPIENT_ACCESS_INTERVAL,
                "La cronologia della notifica " + iun + " non mostra l'attestazione di avvenuto accesso");
    }

    // va letta con la cronologia aperta
    RecipientNotificationTimelinePage timelinePage();

    // va chiamato con la cronologia aperta
    default TimelineComponent timeline() {
        return timelinePage().timeline();
    }

    // va chiamato con la cronologia aperta
    default Button recipientAccessLegalFact() {
        return timelinePage().recipientAccessLegalFact();
    }
}
