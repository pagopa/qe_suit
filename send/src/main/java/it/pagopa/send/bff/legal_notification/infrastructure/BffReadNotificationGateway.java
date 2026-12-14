package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.ReadNotificationGateway;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationDomain;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Legge la notifica dal BFF e la registra come ultima notifica dello scenario. */
@Slf4j
@Service
@RequiredArgsConstructor
public class BffReadNotificationGateway implements ReadNotificationGateway {

    private final LegalNotificationRestClient restClient;
    private final BffLegalNotificationMapper mapper;

    @Override
    public LegalNotificationDomain readNotification(String iun) {
        return restClient.read(iun)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(mapper::toDomain)
                .updateContext()
                .get();
    }

    /**
     * Come {@link #readNotification(String)}, ma un errore di lettura del BFF dà una notifica assente invece di
     * un'eccezione: chi attende uno stato per minuti continua ad attendere oltre un disservizio di qualche secondo.
     */
    Optional<LegalNotificationDomain> tryReadNotification(String iun) {
        try {
            return Optional.of(readNotification(iun));
        } catch (RuntimeException e) {
            log.warn("Lettura della notifica {} non riuscita, si riprova: {}", iun, e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }
}
