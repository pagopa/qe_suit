package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationDetailPGPage;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationPage;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationTimelinePGPage;
import it.pagopa.send.web.notification_details.infrastructure.page.RecipientNotificationDetailsPage;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.RecipientNotificationTimelinePage;
import it.pagopa.send.web.notification_search.infrastructure.suit.RecipientNotificationsPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class PgReceivedNotificationNavigator implements ReceivedNotificationNavigator {

    private final NotificationPage notifications;
    private final NotificationDetailPGPage detail;
    private final NotificationTimelinePGPage timeline;

    @Override
    public RecipientNotificationsPage notifications() {
        return notifications;
    }

    @Override
    public void openDetail(String iun) {
        detail.navigateTo(iun);
        assertDetailLoaded();
    }

    @Override
    public void assertDetailLoaded() {
        detail.assertLoaded();
    }

    @Override
    public RecipientNotificationDetailsPage detail() {
        return detail;
    }

    @Override
    public Button firstAttachment() {
        return detail.firstDocument();
    }

    @Override
    public void openTimeline(String iun) {
        timeline.navigateTo(iun);
        timeline.assertLoaded();
    }

    @Override
    public RecipientNotificationTimelinePage timelinePage() {
        return timeline;
    }

    @Override
    public boolean supports(UserType userType) {
        return userType == UserType.PG;
    }
}
