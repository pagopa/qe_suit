package it.pagopa.send.common.legal_notification.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Cronologia di una notifica vista dalla PA mittente o dal destinatario: gli stati attraversati, dal più recente al primo, ognuno con la
 * data da cui è attivo, e gli eventi di invio raggruppati per destinatario.
 */
public record NotificationTimeline(String iun, List<StatusChange> history, List<RecipientEvents> recipientEvents) {

    public NotificationTimeline {
        history = List.copyOf(history);
        recipientEvents = List.copyOf(recipientEvents);
    }

    /** Uno stato della cronologia; la data è {@code null} quando il canale non la mostra (es. "Invio in corso"). */
    public record StatusChange(NotificationStatus status, LocalDateTime activeFrom) {
    }

    /**
     * Un gruppo di eventi di invio (es. "Invio via PEC") con il destinatario sotto cui il canale lo mostra; il
     * destinatario è vuoto se il canale non lo indica (notifica con un solo destinatario).
     */
    public record RecipientEvents(String recipient, List<String> events) {

        public RecipientEvents {
            events = List.copyOf(events);
        }
    }

    public List<NotificationStatus> statuses() {
        return history.stream().map(StatusChange::status).toList();
    }

    public Optional<StatusChange> find(NotificationStatus status) {
        return history.stream().filter(change -> change.status() == status).findFirst();
    }
}
