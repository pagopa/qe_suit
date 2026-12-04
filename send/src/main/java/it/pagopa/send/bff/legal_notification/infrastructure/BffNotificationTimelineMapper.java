package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.send.common.legal_notification.domain.NotificationTimeline;
import it.pagopa.send.common.legal_notification.domain.NotificationTimeline.StatusChange;
import it.pagopa.send.generated.openapi.clients.bff.model.BffNotificationTimelineResponse;
import it.pagopa.send.generated.openapi.clients.bff.model.BffNotificationTimelineStatusHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

/**
 * Converte la cronologia della notifica del BFF in quella di dominio: gli stati dal più recente al primo, con le date
 * nell'ora italiana come le mostra il portale. Gli eventi per destinatario non sono letti.
 */
@Component
@RequiredArgsConstructor
public class BffNotificationTimelineMapper {

    private static final ZoneId PORTAL_ZONE = ZoneId.of("Europe/Rome");

    private final BffLegalNotificationMapper legalNotificationMapper;

    public NotificationTimeline toDomain(BffNotificationTimelineResponse source) {
        List<StatusChange> history = source.getNotificationStatusHistory() == null
                ? List.of()
                : source.getNotificationStatusHistory().stream()
                        .map(this::toStatusChange)
                        .sorted(Comparator.comparing(StatusChange::activeFrom,
                                Comparator.nullsLast(Comparator.<LocalDateTime>naturalOrder())).reversed())
                        .toList();
        return new NotificationTimeline(source.getIun(), history, List.of());
    }

    private StatusChange toStatusChange(BffNotificationTimelineStatusHistory source) {
        LocalDateTime activeFrom = source.getActiveFrom() == null
                ? null
                : OffsetDateTime.parse(source.getActiveFrom()).atZoneSameInstant(PORTAL_ZONE).toLocalDateTime();
        return new StatusChange(legalNotificationMapper.toDomainStatus(source.getStatus()), activeFrom);
    }
}
