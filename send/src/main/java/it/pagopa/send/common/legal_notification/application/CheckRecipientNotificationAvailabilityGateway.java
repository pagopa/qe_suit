package it.pagopa.send.common.legal_notification.application;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.domain.RecipientNotificationAvailability;
import org.springframework.plugin.core.Plugin;

/** Verifica, per il destinatario della sessione, se gli atti della notifica indicata sono ancora scaricabili e se la si può pagare. */
public interface CheckRecipientNotificationAvailabilityGateway extends Plugin<Channel> {
    RecipientNotificationAvailability checkRecipientNotificationAvailability(String iun);
}
