package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.RecipientReadNotificationGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Cerca la notifica tra quelle ricevute nel portale del destinatario e ne apre il dettaglio. */
@Service
@RequiredArgsConstructor
public class WebRecipientReadNotificationGateway implements RecipientReadNotificationGateway {

    private final WebReceivedNotificationPages pages;

    @Override
    public void readNotificationAsRecipient(String iun) {
        pages.openDetailFromList(iun);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }
}
