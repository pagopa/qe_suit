package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DeleteNotificationGateway;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationDomain;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.send.generated.openapi.clients.bff.model.RequestStatus;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

/**
 * Chiede l'annullamento della notifica al BFF: se lo accetta (risposta 2xx senza avvisi di notifica già annullata),
 * attende che la notifica risulti annullata.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BffDeleteNotificationGateway implements DeleteNotificationGateway {

    private static final Duration STATUS_TIMEOUT = Duration.ofMinutes(10);
    private static final Duration STATUS_INTERVAL = Duration.ofSeconds(10);
    private static final String ALREADY_CANCELLED = "NOTIFICATION_ALREADY_CANCELLED";

    private final LegalNotificationRestClient restClient;
    private final BffReadNotificationGateway readNotificationGateway;

    @Override
    public boolean deleteNotification(String iun) {
        ApiResponse response = (ApiResponse) restClient.delete(iun).withoutPolling().getRaw();
        // solo il rifiuto previsto da SEND conta come annullamento respinto: ogni altro errore è un problema del test
        if (!response.is2xxSuccessful()) {
            throw new IllegalStateException("Risposta inattesa all'annullamento della notifica " + iun
                    + ": HTTP " + response.getStatusCode());
        }
        if (alreadyCancelled(response.as(RequestStatus.class))) {
            return false;
        }
        PollingUtils.pollUntil(
                () -> readNotification(iun),
                notification -> notification.filter(n -> n.getStatus().equals(NotificationStatus.CANCELLED)).isPresent(),
                STATUS_TIMEOUT,
                STATUS_INTERVAL
        );
        return true;
    }

    // un errore di lettura conta come annullamento non ancora avvenuto: l'attesa continua oltre un disservizio di qualche secondo
    private Optional<LegalNotificationDomain> readNotification(String iun) {
        try {
            return Optional.of(readNotificationGateway.readNotification(iun));
        } catch (RuntimeException e) {
            log.warn("Lettura della notifica {} non riuscita, si riprova: {}", iun, e.getMessage());
            return Optional.empty();
        }
    }

    // per una notifica già annullata il BFF risponde 202 ma non annulla di nuovo: lo segnala con un avviso nei dettagli
    private static boolean alreadyCancelled(RequestStatus status) {
        return status.getDetails() != null && status.getDetails().stream()
                .anyMatch(detail -> ALREADY_CANCELLED.equals(detail.getCode()));
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }
}
