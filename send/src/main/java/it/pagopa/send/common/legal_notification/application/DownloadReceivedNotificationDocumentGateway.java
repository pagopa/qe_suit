package it.pagopa.send.common.legal_notification.application;

import it.pagopa.send.common.kernel.domain.Channel;
import org.springframework.plugin.core.Plugin;

/** Scarica, per il destinatario della sessione, l'atto della notifica ricevuta indicata. */
public interface DownloadReceivedNotificationDocumentGateway extends Plugin<Channel> {
    /** @return il nome del file PDF scaricato */
    String downloadReceivedNotificationDocument(String iun);
}
