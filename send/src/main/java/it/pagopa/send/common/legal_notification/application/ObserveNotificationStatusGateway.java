package it.pagopa.send.common.legal_notification.application;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import org.springframework.plugin.core.Plugin;

/**
 * Osserva l'ultima notifica legale creata per il tempo previsto dal canale: vero appena lo stato compare tra quelli
 * attraversati, falso se non compare entro quel tempo. Si guarda la storia degli stati e non lo stato attuale, che dopo
 * un annullamento resta "Annullata" anche se la notifica prosegue.
 */
public interface ObserveNotificationStatusGateway extends Plugin<Channel> {
    boolean reachesNotificationStatus(NotificationStatus targetStatus);
}
