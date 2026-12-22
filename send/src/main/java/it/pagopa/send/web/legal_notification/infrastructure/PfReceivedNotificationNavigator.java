package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationDetailsPFPage;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationPFPage;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationTimelinePFPage;
import it.pagopa.send.web.notification_details.infrastructure.page.RecipientNotificationDetailsPage;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.RecipientNotificationTimelinePage;
import it.pagopa.send.web.notification_search.infrastructure.suit.RecipientNotificationsPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class PfReceivedNotificationNavigator implements ReceivedNotificationNavigator {

    private final NotificationPFPage notifications;
    private final NotificationDetailsPFPage detail;
    private final NotificationTimelinePFPage timeline;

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
        return detail.firstDocumentButton();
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
        return userType == UserType.PF;
    }
}
