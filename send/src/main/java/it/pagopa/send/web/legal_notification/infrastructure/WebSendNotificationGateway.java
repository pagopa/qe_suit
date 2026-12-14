package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.SendNotificationGateway;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationCreationRequest;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationDomain;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.web.mittente.infrastructure.page.NotificationSuccessPage;
import it.pagopa.send.web.notification_creation.infrastructure.page.CreateNotificationPage;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

/**
 * Completa la procedura guidata (pagamenti dei destinatari, documento di test) e invia la notifica; la notifica si
 * ritrova tra quelle della PA dal numero di protocollo, poi si attende lo stato richiesto.
 * REFUSED non è osservabile dal portale: una notifica rifiutata non ha IUN e non compare tra le notifiche della PA.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebSendNotificationGateway implements SendNotificationGateway {

    // in collaudo la validazione può restare in corso oltre 10 minuti
    private static final Duration IUN_TIMEOUT = Duration.ofMinutes(20);
    private static final Duration IUN_INTERVAL = Duration.ofSeconds(15);

    private final CreateNotificationPage createNotificationPage;
    private final WebNotificationPaymentsFiller paymentsFiller;
    private final NotificationSuccessPage notificationSuccessPage;
    private final LegalNotificationCreationRequest request;
    private final WebSearchNotificationGateway searchNotificationGateway;
    private final WebReadNotificationGateway readNotificationGateway;
    private final WebWaitForNotificationStatusGateway waitForNotificationStatusGateway;

    @Override
    public void sendNotification(User sender, NotificationStatus targetStatus) {
        if (targetStatus == NotificationStatus.REFUSED) {
            throw new UnsupportedOperationException("Lo stato REFUSED non è osservabile dal portale della PA");
        }
        createNotificationPage.continueToNextStep();
        paymentsFiller.fill(request);
        createNotificationPage.attachmentsStep().fillFields(request.getSubject(), WebTestDocuments.document());
        createNotificationPage.continueToNextStep();
        notificationSuccessPage.assertLoaded();

        // la notifica compare tra quelle della PA solo dopo l'accettazione, quando ha lo IUN
        String iun = PollingUtils.pollUntil(
                this::findSentNotificationIun,
                Optional::isPresent,
                IUN_TIMEOUT,
                IUN_INTERVAL,
                "Notifica con numero di protocollo " + request.getPaProtocolNumber() + " non trovata tra quelle della PA")
                .orElseThrow();
        readNotificationGateway.readNotification(iun);
        waitForNotificationStatusGateway.waitForNotificationStatus(targetStatus);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }

    /**
     * Tra le notifiche del primo destinatario con lo stesso oggetto, quella con il numero di protocollo della request
     * (che si legge solo nel dettaglio); vuoto se non compare ancora tra le notifiche della PA.
     */
    private Optional<String> findSentNotificationIun() {
        try {
            return searchNotificationGateway.searchNotification(Map.of("recipientId", request.getRecipients().get(0).taxId()))
                    .stream()
                    .filter(notification -> request.getSubject().equals(notification.getSubject()))
                    .map(LegalNotificationDomain::getIun)
                    .filter(iun -> request.getPaProtocolNumber().equals(readNotificationGateway.readFromPortal(iun).getPaProtocolNumber()))
                    .findFirst();
        } catch (RuntimeException e) {
            // un errore del portale (elenco o dettaglio non caricati) conta come notifica non ancora trovata
            log.warn("Ricerca della notifica con numero di protocollo {} non riuscita, si riprova: {}",
                    request.getPaProtocolNumber(), e.getMessage());
            return Optional.empty();
        }
    }
}
