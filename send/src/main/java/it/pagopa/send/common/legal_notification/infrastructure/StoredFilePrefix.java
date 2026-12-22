package it.pagopa.send.common.legal_notification.infrastructure;

import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Inizio del nome dei file sul server documentale di SEND, diverso per ogni tipo di documento: dice se il file scaricato
 * è quello richiesto. Le attestazioni opponibili a terzi hanno tutte lo stesso, qualunque sia la categoria.
 */
@Getter
@RequiredArgsConstructor
public enum StoredFilePrefix {
    ATTACHMENT("PN_NOTIFICATION_ATTACHMENTS-"),
    AAR("PN_AAR-"),
    LEGAL_FACT("PN_LEGAL_FACTS-");

    private final String value;

    public static StoredFilePrefix of(NotificationDocumentType type) {
        return switch (type) {
            case ATTACHMENT -> ATTACHMENT;
            case AAR -> AAR;
        };
    }
}
