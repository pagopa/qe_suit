package it.pagopa.send.common.legal_notification.domain;

/**
 * Cosa può fare il destinatario con una notifica che ha ricevuto: scaricarne gli atti e pagarla.
 */
public record RecipientNotificationAccess(boolean documentsDownloadable, boolean payable) {
}
