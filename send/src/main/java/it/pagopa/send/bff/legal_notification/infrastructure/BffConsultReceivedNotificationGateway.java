package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.ConsultReceivedNotificationGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Apre dal BFF il dettaglio della notifica ricevuta, con la sessione del destinatario. */
@Service
@RequiredArgsConstructor
public class BffConsultReceivedNotificationGateway implements ConsultReceivedNotificationGateway {

    private final ReceivedNotificationRestClient restClient;

    @Override
    public void consultReceivedNotification(String iun) {
        restClient.read(iun).withPolling(PollingStrategy.UNTIL_SUCCESS).get();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }
}
