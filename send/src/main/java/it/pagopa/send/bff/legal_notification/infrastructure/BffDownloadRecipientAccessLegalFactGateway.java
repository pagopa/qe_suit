package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadRecipientAccessLegalFactGateway;
import it.pagopa.send.generated.openapi.clients.bff.model.BffFullNotificationV1;
import it.pagopa.send.generated.openapi.clients.bff.model.BffLegalFactId;
import it.pagopa.send.generated.openapi.clients.bff.model.BffLegalFactType;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

/**
 * Scarica dal BFF, con la sessione del destinatario, l'attestazione di avvenuto accesso: la si trova tra quelle della
 * cronologia del dettaglio ricevuto, sull'evento di presa visione.
 */
@Service
@RequiredArgsConstructor
public class BffDownloadRecipientAccessLegalFactGateway implements DownloadRecipientAccessLegalFactGateway {

    // la chiave è il nome del file sul server documentale, preceduto da questo schema
    private static final String KEY_SCHEME = "safestorage://";
    private static final Duration LEGAL_FACT_TIMEOUT = Duration.ofSeconds(60);
    private static final Duration LEGAL_FACT_INTERVAL = Duration.ofSeconds(5);

    private final ReceivedNotificationRestClient restClient;
    private final BffDocumentDownloader documentDownloader;

    @Override
    public String downloadRecipientAccessLegalFact(String iun) {
        // l'evento di presa visione entra in cronologia pochi secondi dopo l'apertura della notifica
        String key = PollingUtils.pollUntil(
                        () -> findRecipientAccessKey(iun),
                        Optional::isPresent,
                        LEGAL_FACT_TIMEOUT,
                        LEGAL_FACT_INTERVAL,
                        "Nessuna attestazione di avvenuto accesso nella cronologia della notifica " + iun)
                .orElseThrow();
        return documentDownloader.downloadPdf(() -> restClient.downloadLegalFact(iun, key), key.replace(KEY_SCHEME, ""),
                "L'attestazione di avvenuto accesso della notifica " + iun);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }

    private Optional<String> findRecipientAccessKey(String iun) {
        BffFullNotificationV1 notification = restClient.read(iun).withPolling(PollingStrategy.UNTIL_SUCCESS).get();
        return notification.getTimeline().stream()
                .filter(element -> element.getLegalFactsIds() != null)
                .flatMap(element -> element.getLegalFactsIds().stream())
                .filter(legalFact -> legalFact.getCategory() == BffLegalFactType.RECIPIENT_ACCESS)
                .map(BffLegalFactId::getKey)
                .filter(Objects::nonNull)
                .findFirst();
    }
}
