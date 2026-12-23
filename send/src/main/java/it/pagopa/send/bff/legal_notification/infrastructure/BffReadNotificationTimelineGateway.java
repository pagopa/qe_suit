package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.ReadNotificationTimelineGateway;
import it.pagopa.send.common.legal_notification.domain.NotificationTimeline;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Legge la cronologia degli stati della notifica dal BFF. */
@Service
@RequiredArgsConstructor
public class BffReadNotificationTimelineGateway implements ReadNotificationTimelineGateway {

    private final LegalNotificationRestClient restClient;
    private final BffNotificationTimelineMapper timelineMapper;

    @Override
    public NotificationTimeline readNotificationTimeline(String iun) {
        return restClient.readTimeline(iun)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(timelineMapper::toDomain)
                .get();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }
}
