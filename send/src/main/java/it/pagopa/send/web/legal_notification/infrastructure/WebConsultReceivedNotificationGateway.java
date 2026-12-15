package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.ConsultReceivedNotificationGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Apre il dettaglio della notifica ricevuta nel portale del destinatario. */
@Service
@RequiredArgsConstructor
public class WebConsultReceivedNotificationGateway implements ConsultReceivedNotificationGateway {

    private final WebReceivedNotificationPages pages;

    @Override
    public void consultReceivedNotification(String iun) {
        pages.openDetail(iun);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }
}
