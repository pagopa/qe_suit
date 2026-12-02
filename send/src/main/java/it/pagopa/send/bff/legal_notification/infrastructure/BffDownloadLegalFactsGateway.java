package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadLegalFactsGateway;
import it.pagopa.send.generated.openapi.clients.bff.model.BffFullNotificationV1;
import it.pagopa.send.generated.openapi.clients.bff.model.BffLegalFactId;
import it.pagopa.send.generated.openapi.clients.bff.model.BffLegalFactType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Scarica dal BFF le attestazioni opponibili a terzi della notifica, cioè quelle degli eventi della cronologia. Le
 * ricevute PEC (XML del gestore, non attestazioni di SEND) restano escluse, come nel portale della PA.
 */
@Service
@RequiredArgsConstructor
public class BffDownloadLegalFactsGateway implements DownloadLegalFactsGateway {

    private static final String LEGAL_FACT = "LEGAL_FACT";

    private final LegalNotificationRestClient restClient;
    private final BffDocumentDownloader documentDownloader;

    @Override
    public List<String> downloadLegalFacts(String iun) {
        BffFullNotificationV1 notification = restClient.read(iun).withPolling(PollingStrategy.UNTIL_SUCCESS).get();
        return Optional.ofNullable(notification.getTimeline()).orElse(List.of()).stream()
                // non tutti gli eventi hanno attestazioni
                .filter(element -> element.getLegalFactsIds() != null)
                .flatMap(element -> element.getLegalFactsIds().stream())
                .filter(legalFact -> legalFact.getCategory() != BffLegalFactType.PEC_RECEIPT)
                .map(BffLegalFactId::getKey)
                .filter(Objects::nonNull)
                .distinct()
                .map(key -> documentDownloader.downloadPdf(() -> restClient.downloadDocumentById(iun, LEGAL_FACT, key),
                        "L'attestazione " + key + " della notifica " + iun))
                .toList();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }
}
