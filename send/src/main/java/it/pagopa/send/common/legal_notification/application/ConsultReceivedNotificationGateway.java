package it.pagopa.send.common.legal_notification.application;

import it.pagopa.send.common.kernel.domain.Channel;
import org.springframework.plugin.core.Plugin;

/**
 * Apre, per il destinatario della sessione, il dettaglio della notifica ricevuta indicata. Per SEND è l'accesso alla
 * notifica: se non è annullata né già perfezionata, la notifica si perfeziona per presa visione.
 */
public interface ConsultReceivedNotificationGateway extends Plugin<Channel> {
    void consultReceivedNotification(String iun);
}
