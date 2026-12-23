package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.application.context.EntityStore;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.ObserveNotificationStatusGateway;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationDomain;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/** Osserva la storia degli stati dell'ultima notifica creata, letta dalla cronologia nel portale della PA. */
@Service
@RequiredArgsConstructor
public class WebObserveNotificationStatusGateway implements ObserveNotificationStatusGateway {

    // senza annullamento la consegna arriva pochi secondi dopo l'esito dell'invio e il perfezionamento circa un minuto dopo
    private static final Duration OBSERVATION = Duration.ofMinutes(3);
    // ogni lettura apre la cronologia ed espande i gruppi di eventi
    private static final Duration INTERVAL = Duration.ofSeconds(15);
    private static final Duration READ_MARGIN = Duration.ofMinutes(2);

    private final EntityStore entityStore;
    private final WebReadNotificationTimelineGateway readNotificationTimelineGateway;

    @Override
    public boolean reachesNotificationStatus(NotificationStatus targetStatus) {
        String iun = entityStore.getLastOrThrow(LegalNotificationDomain.class).getIun();
        Instant start = Instant.now();
        return PollingUtils.pollUntil(
                () -> readNotificationTimelineGateway.readNotificationTimeline(iun).statuses().contains(targetStatus),
                reached -> reached || observationOver(start),
                OBSERVATION.plus(READ_MARGIN),
                INTERVAL);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }

    private static boolean observationOver(Instant start) {
        return Duration.between(start, Instant.now()).compareTo(OBSERVATION) >= 0;
    }
}
