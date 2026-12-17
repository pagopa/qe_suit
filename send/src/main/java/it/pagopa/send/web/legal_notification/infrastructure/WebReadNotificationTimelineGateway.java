package it.pagopa.send.web.legal_notification.infrastructure;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.ReadNotificationTimelineGateway;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.send.common.legal_notification.domain.NotificationTimeline;
import it.pagopa.send.common.legal_notification.domain.NotificationTimeline.RecipientEvents;
import it.pagopa.send.common.legal_notification.domain.NotificationTimeline.StatusChange;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.TimelineComponent;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.TimelineDetailsPage;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.TimelineItemComponent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Legge la cronologia della notifica dalla pagina "Stato della notifica" del portale dell'utente della sessione, la PA o il
 * destinatario: una card per stato, dal più recente, con l'etichetta dello stato come titolo e la data da cui è attivo; gli eventi di invio si leggono
 * dai gruppi dei destinatari, aperti prima della lettura.
 */
@Service
@RequiredArgsConstructor
public class WebReadNotificationTimelineGateway implements ReadNotificationTimelineGateway {

    private final CurrentUserSession currentUserSession;
    private final TimelineDetailsPage timelineDetailsPage;
    private final WebReceivedNotificationNavigator receivedNotificationNavigator;
    private final WebPortalDateMapper dateMapper;

    @Override
    public NotificationTimeline readNotificationTimeline(String iun) {
        TimelineComponent timeline = isSender() ? openTimelineAsSender(iun) : openTimelineAsRecipient(iun);
        timeline.expandGroups();
        List<StatusChange> history = timeline.items().stream()
                .map(item -> toStatusChange(iun, item))
                .toList();
        List<RecipientEvents> recipientEvents = timeline.recipientGroups().stream()
                .map(group -> new RecipientEvents(group.recipient(), group.events()))
                .toList();
        return new NotificationTimeline(iun, history, recipientEvents);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }

    private TimelineComponent openTimelineAsSender(String iun) {
        timelineDetailsPage.navigateTo(iun);
        timelineDetailsPage.assertLoaded();
        return timelineDetailsPage.timeline();
    }

    private TimelineComponent openTimelineAsRecipient(String iun) {
        receivedNotificationNavigator.openTimeline(iun);
        return receivedNotificationNavigator.timeline();
    }

    private boolean isSender() {
        return currentUserSession.getUser().getType() == UserType.PA;
    }

    private StatusChange toStatusChange(String iun, TimelineItemComponent item) {
        String label = item.statusLabel();
        NotificationStatus status = NotificationStatus.fromLabel(label).orElseThrow(() ->
                new IllegalStateException("Stato non riconosciuto nella cronologia della notifica " + iun + ": " + label));
        // la data non c'è in tutte le card (es. "Invio in corso"): exists non attende quella assente
        LocalDateTime activeFrom = item.statusDate().exists(FindPolicy.PRESENT)
                ? dateMapper.fromTimelineDate(item.statusDate().get(FindPolicy.PRESENT).orElseThrow().getText())
                : null;
        return new StatusChange(status, activeFrom);
    }
}
