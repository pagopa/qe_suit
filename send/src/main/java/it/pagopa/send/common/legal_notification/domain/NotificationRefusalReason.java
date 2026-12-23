package it.pagopa.send.common.legal_notification.domain;

/**
 * Motivo per cui SEND rifiuta una richiesta di notifica in validazione, con il codice d'errore con cui lo indica.
 */
public enum NotificationRefusalReason {

    /** Indirizzo fisico di un destinatario non valido (es. comune o stato inesistente). */
    INVALID_ADDRESS("NOT_VALID_ADDRESS");

    private final String errorCode;

    NotificationRefusalReason(String errorCode) {
        this.errorCode = errorCode;
    }

    public String errorCode() {
        return errorCode;
    }
}
