package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.RecipientReadNotificationGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Apre il dettaglio della notifica ricevuta nel portale del destinatario. */
@Service
@RequiredArgsConstructor
public class WebRecipientReadNotificationGateway implements RecipientReadNotificationGateway {

    private final WebReceivedNotificationPages pages;

    @Override
    public void readNotificationAsRecipient(String iun) {
        pages.openDetail(iun);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }
}
