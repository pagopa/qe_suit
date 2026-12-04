package it.pagopa.send.web.legal_notification.infrastructure;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DeleteNotificationGateway;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.send.web.login.infrastructure.page.component.OneTrustBanner;
import it.pagopa.send.web.notification_details.infrastructure.page.MittenteNotificationDetailsPage;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/** Annulla la notifica dal suo dettaglio nel portale della PA e attende che risulti annullata, come il canale BFF. */
@Service
@RequiredArgsConstructor
public class WebDeleteNotificationGateway implements DeleteNotificationGateway {

    private static final Duration STATUS_TIMEOUT = Duration.ofMinutes(10);
    private static final Duration STATUS_INTERVAL = Duration.ofSeconds(15);
    private static final Duration BUTTON_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration BUTTON_INTERVAL = Duration.ofSeconds(1);

    private final MittenteNotificationDetailsPage notificationDetailsPage;
    private final WebReadNotificationGateway readNotificationGateway;

    @Override
    public boolean deleteNotification(String iun) {
        notificationDetailsPage.navigateTo(iun);
        notificationDetailsPage.assertLoaded();
        // il banner dei cookie può comparire dopo il caricamento e coprire "Annulla notifica"
        notificationDetailsPage.oneTrustBanner().ifPresent(OneTrustBanner::acceptIfShown);
        if (!isCancellationOffered()) {
            return false;
        }
        notificationDetailsPage.cancelNotificationButton().click();
        notificationDetailsPage.confirmCancelNotificationButton().click();
        PollingUtils.pollUntil(
                () -> readNotificationGateway.readNotification(iun).getStatus(),
                status -> status == NotificationStatus.CANCELLED,
                STATUS_TIMEOUT,
                STATUS_INTERVAL,
                String.format("La notifica %s non risulta annullata", iun));
        return true;
    }

    /**
     * Il portale offre "Annulla notifica" solo per le notifiche che si possono annullare (non per quelle già annullate):
     * il pulsante si attende per qualche secondo, perché compare dopo il resto della pagina.
     */
    private boolean isCancellationOffered() {
        Instant start = Instant.now();
        return PollingUtils.pollUntil(
                () -> notificationDetailsPage.cancelNotificationButton().exists(FindPolicy.PRESENT),
                offered -> offered || Duration.between(start, Instant.now()).compareTo(BUTTON_TIMEOUT) >= 0,
                BUTTON_TIMEOUT.plus(BUTTON_INTERVAL),
                BUTTON_INTERVAL);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }
}
