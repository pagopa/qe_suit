package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.send.common.legal_notification.domain.NotificationTimeline;
import it.pagopa.send.common.legal_notification.domain.NotificationTimeline.RecipientEvents;
import it.pagopa.send.common.legal_notification.domain.NotificationTimeline.StatusChange;
import it.pagopa.send.generated.openapi.clients.bff.model.BffNotificationTimelineEvent;
import it.pagopa.send.generated.openapi.clients.bff.model.BffNotificationTimelineStep;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationRecipientV24;
import it.pagopa.send.generated.openapi.clients.bff.model.BffNotificationTimelineResponse;
import it.pagopa.send.generated.openapi.clients.bff.model.BffNotificationTimelineStatusHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converte la cronologia della notifica del BFF in quella di dominio: gli stati dal più recente al primo, con le date
 * nell'ora italiana come le mostra il portale, e i gruppi di eventi per destinatario.
 */
@Component
@RequiredArgsConstructor
public class BffNotificationTimelineMapper {

    private static final ZoneId PORTAL_ZONE = ZoneId.of("Europe/Rome");
    // "RECINDEX_n" nell'identificativo dell'evento
    private static final Pattern REC_INDEX_IN_ELEMENT_ID = Pattern.compile("(?:^|\\.)RECINDEX_(\\d+)(?:\\.|$)");

    private final BffLegalNotificationMapper legalNotificationMapper;

    public NotificationTimeline toDomain(BffNotificationTimelineResponse source) {
        List<StatusChange> history = source.getNotificationStatusHistory().stream()
                .map(this::toStatusChange)
                .sorted(Comparator.comparing(StatusChange::activeFrom).reversed())
                .toList();
        return new NotificationTimeline(source.getIun(), history, recipientEvents(source));
    }

    /**
     * I gruppi di eventi per destinatario (es. gli invii PEC a un destinatario), come li raggruppa il BFF: il gruppo
     * riporta "nome - codice fiscale" del destinatario, e ogni evento il proprio tipo con il codice fiscale del
     * destinatario a cui si riferisce, ricavato dall'indice del destinatario dell'evento stesso.
     */
    private static List<RecipientEvents> recipientEvents(BffNotificationTimelineResponse source) {
        List<NotificationRecipientV24> recipients = source.getRecipients();
        return source.getNotificationStatusHistory().stream()
                .flatMap(change -> change.getSteps().stream())
                .map(BffNotificationTimelineStep::getGroup)
                // gli eventi che non riguardano un destinatario (es. l'accettazione) non sono in un gruppo
                .filter(Objects::nonNull)
                .map(group -> new RecipientEvents(group.getDenomination() + " - " + group.getTaxId(),
                        group.getEvents().stream().map(event -> describe(event, recipients)).toList()))
                .toList();
    }

    private static String describe(BffNotificationTimelineEvent event, List<NotificationRecipientV24> recipients) {
        return event.getCategory() + " - " + recipients.get(recIndex(event)).getTaxId();
    }

    // l'indice del destinatario può mancare nei dettagli: il BFF lo ricava allora dall'identificativo dell'evento
    private static int recIndex(BffNotificationTimelineEvent event) {
        Number recIndex = event.getDetails().getRecIndex();
        if (recIndex != null) {
            return recIndex.intValue();
        }
        Matcher matcher = REC_INDEX_IN_ELEMENT_ID.matcher(event.getElementId());
        if (!matcher.find()) {
            throw new IllegalStateException("Indice del destinatario assente nell'evento " + event.getElementId());
        }
        return Integer.parseInt(matcher.group(1));
    }

    private StatusChange toStatusChange(BffNotificationTimelineStatusHistory source) {
        LocalDateTime activeFrom = OffsetDateTime.parse(source.getActiveFrom()).atZoneSameInstant(PORTAL_ZONE).toLocalDateTime();
        return new StatusChange(legalNotificationMapper.toDomainStatus(source.getStatus()), activeFrom);
    }
}
