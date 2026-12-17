package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationDetailsPFPage;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationPFPage;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationTimelinePFPage;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationDetailPGPage;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationPage;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationTimelinePGPage;
import it.pagopa.send.web.login.infrastructure.page.component.OneTrustBanner;
import it.pagopa.send.web.notification_details.infrastructure.page.RecipientNotificationDetailsPage;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.RecipientNotificationTimelinePage;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.TimelineComponent;
import it.pagopa.send.web.notification_search.infrastructure.suit.RecipientNotificationsPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Apre le pagine della notifica ricevuta nel portale del destinatario della sessione: quello dei cittadini per una
 * persona fisica, quello delle imprese per una persona giuridica.
 */
@Component
@RequiredArgsConstructor
class WebReceivedNotificationNavigator {

    private final CurrentUserSession currentUserSession;
    private final NotificationPFPage pfNotifications;
    private final NotificationDetailsPFPage pfDetail;
    private final NotificationTimelinePFPage pfTimeline;
    private final NotificationPage pgNotifications;
    private final NotificationDetailPGPage pgDetail;
    private final NotificationTimelinePGPage pgTimeline;

    RecipientNotificationsPage notifications() {
        return isLegalPerson() ? pgNotifications : pfNotifications;
    }

    void openDetail(String iun) {
        if (isLegalPerson()) {
            pgDetail.navigateTo(iun);
        } else {
            pfDetail.navigateTo(iun);
        }
        assertDetailLoaded();
    }

    void assertDetailLoaded() {
        if (isLegalPerson()) {
            pgDetail.assertLoaded();
        } else {
            pfDetail.assertLoaded();
            // il dettaglio PF, a differenza di quello PG, non accetta il banner dei cookie, che copre gli atti
            pfDetail.oneTrustBanner().ifPresent(OneTrustBanner::acceptIfShown);
        }
    }

    // va letto con il dettaglio aperto
    RecipientNotificationDetailsPage detail() {
        return isLegalPerson() ? pgDetail : pfDetail;
    }

    // va chiamato con il dettaglio aperto
    Button firstAttachment() {
        return isLegalPerson() ? pgDetail.firstDocument() : pfDetail.firstDocumentButton();
    }

    void openTimeline(String iun) {
        if (isLegalPerson()) {
            pgTimeline.navigateTo(iun);
            pgTimeline.assertLoaded();
        } else {
            pfTimeline.navigateTo(iun);
            pfTimeline.assertLoaded();
        }
    }

    // va letta con la cronologia aperta
    RecipientNotificationTimelinePage timelinePage() {
        return isLegalPerson() ? pgTimeline : pfTimeline;
    }

    // va chiamato con la cronologia aperta
    TimelineComponent timeline() {
        return timelinePage().timeline();
    }

    // va chiamato con la cronologia aperta
    Button recipientAccessLegalFact() {
        return timelinePage().recipientAccessLegalFact();
    }

    private boolean isLegalPerson() {
        return currentUserSession.getUser().getType() == UserType.PG;
    }
}
