package it.pagopa.send.common.legal_notification.domain;

/**
 * Cosa resta disponibile al destinatario di una notifica che ha ricevuto: i suoi atti da scaricare e il pagamento.
 */
public record RecipientNotificationAvailability(boolean documentsDownloadable, boolean payable) {
}
