package it.pagopa.send.common.legal_notification.application;

import it.pagopa.send.common.kernel.domain.Channel;
import org.springframework.plugin.core.Plugin;

/**
 * Cerca la notifica indicata tra quelle ricevute dal destinatario della sessione (persona fisica o giuridica) e ne apre
 * il dettaglio. Fallisce se non compare tra le notifiche ricevute entro un tempo massimo.
 * A differenza della lettura della PA ({@link ReadNotificationGateway}), per SEND è l'accesso alla notifica: se non è
 * annullata né già perfezionata, la notifica si perfeziona per presa visione.
 */
public interface RecipientReadNotificationGateway extends Plugin<Channel> {
    void readNotificationAsRecipient(String iun);
}
