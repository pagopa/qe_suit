package it.pagopa.send.common.legal_notification.domain;

/**
 * Tipi di documento di una notifica, come li classifica SEND nel download dei documenti (il {@code documentType} di
 * {@code /notifications/sent/{iun}/documents/{documentType}}): l'atto notificato e l'avviso di avvenuta ricezione.
 * Il nome del file sul server documentale inizia con un prefisso diverso per ogni tipo.
 */
public enum NotificationDocumentType {
    ATTACHMENT("PN_NOTIFICATION_ATTACHMENTS-"),
    AAR("PN_AAR-");

    private final String storedFilePrefix;

    NotificationDocumentType(String storedFilePrefix) {
        this.storedFilePrefix = storedFilePrefix;
    }

    /** Se il file del server documentale con questo nome è un documento di questo tipo. */
    public boolean isTypeOf(String storedFileName) {
        return storedFileName.startsWith(storedFilePrefix);
    }
}
