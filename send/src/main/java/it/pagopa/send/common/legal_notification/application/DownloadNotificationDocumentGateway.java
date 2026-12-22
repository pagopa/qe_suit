package it.pagopa.send.common.legal_notification.application;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import org.springframework.plugin.core.Plugin;

/**
 * Scarica, con l'utente della sessione, un documento della notifica indicata e restituisce il nome del file ottenuto: la
 * PA l'atto o l'avviso di avvenuta ricezione del primo destinatario, il destinatario solo l'atto. Fallisce se il
 * documento non si ottiene entro un tempo massimo o se il file ottenuto non è del tipo richiesto.
 */
public interface DownloadNotificationDocumentGateway extends Plugin<Channel> {
    String downloadDocument(String iun, NotificationDocumentType type);
}
