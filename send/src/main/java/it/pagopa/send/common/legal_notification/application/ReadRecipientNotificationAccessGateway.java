package it.pagopa.send.common.legal_notification.application;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.domain.RecipientNotificationAccess;
import org.springframework.plugin.core.Plugin;

/** Legge, per il destinatario della sessione, se può scaricare gli atti della notifica indicata e pagarla. */
public interface ReadRecipientNotificationAccessGateway extends Plugin<Channel> {
    RecipientNotificationAccess readRecipientNotificationAccess(String iun);
}
