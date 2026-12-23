package it.pagopa.send.common.legal_notification.application;

import it.pagopa.send.common.kernel.domain.Channel;
import org.springframework.plugin.core.Plugin;

/**
 * Chiede l'annullamento della notifica legale indicata: vero se è accettato, e allora attende che la notifica risulti
 * annullata; falso se è respinto.
 */
public interface DeleteNotificationGateway extends Plugin<Channel> {
    boolean deleteNotification(String iun);
}
