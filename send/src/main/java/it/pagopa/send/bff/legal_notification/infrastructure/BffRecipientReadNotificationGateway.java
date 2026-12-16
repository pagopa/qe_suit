package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.RecipientReadNotificationGateway;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Cerca dal BFF la notifica tra quelle ricevute, con la sessione del destinatario, e ne apre il dettaglio. */
@Service
@RequiredArgsConstructor
public class BffRecipientReadNotificationGateway implements RecipientReadNotificationGateway {

    private static final int SEARCH_DAYS = 30;
    private static final Duration FIND_TIMEOUT = Duration.ofMinutes(3);
    private static final Duration FIND_INTERVAL = Duration.ofSeconds(5);

    private final ReceivedNotificationRestClient restClient;

    @Override
    public void readNotificationAsRecipient(String iun) {
        // può entrare tra le notifiche ricevute con qualche secondo di ritardo
        PollingUtils.pollUntil(
                () -> isReceived(iun),
                Boolean::booleanValue,
                FIND_TIMEOUT,
                FIND_INTERVAL,
                "La notifica " + iun + " non compare tra quelle ricevute dal destinatario");
        restClient.read(iun).withPolling(PollingStrategy.UNTIL_SUCCESS).get();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }

    private boolean isReceived(String iun) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        return restClient.searchByIun(iun, now.minus(SEARCH_DAYS, ChronoUnit.DAYS).toString(),
                        now.plus(1, ChronoUnit.DAYS).toString())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get()
                .getResultsPage().stream()
                .anyMatch(notification -> iun.equals(notification.getIun()));
    }
}
