package it.pagopa.send.common.legal_notification.application;

import it.pagopa.send.common.kernel.domain.Channel;
import org.springframework.plugin.core.Plugin;

/**
 * Scarica, per il destinatario della sessione, l'attestazione opponibile a terzi di avvenuto accesso dalla cronologia
 * della notifica ricevuta indicata: c'è solo se l'accesso del destinatario è stato registrato.
 */
public interface DownloadRecipientAccessLegalFactGateway extends Plugin<Channel> {
    /** @return il nome del file PDF scaricato */
    String downloadRecipientAccessLegalFact(String iun);
}
