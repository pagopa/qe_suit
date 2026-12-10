package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.ReadReceiptNoticesGateway;
import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import it.pagopa.send.generated.openapi.clients.bff.model.BffDocumentRecipientData;
import it.pagopa.send.generated.openapi.clients.bff.model.BffFullNotificationV1;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Legge dal dettaglio della notifica nel BFF gli avvisi di avvenuta ricezione, uno per destinatario, con la stessa
 * etichetta del portale della PA ("Avviso di avvenuta ricezione - nome (codice fiscale)").
 */
@Service
@RequiredArgsConstructor
public class BffReadReceiptNoticesGateway implements ReadReceiptNoticesGateway {

    private static final String LABEL = "Avviso di avvenuta ricezione - %s (%s)";

    private final LegalNotificationRestClient restClient;

    @Override
    public List<String> readReceiptNotices(String iun) {
        BffFullNotificationV1 notification = restClient.read(iun).withPolling(PollingStrategy.UNTIL_SUCCESS).get();
        return Optional.ofNullable(notification.getOtherDocuments()).orElse(List.of()).stream()
                .filter(document -> NotificationDocumentType.AAR.name().equals(document.getDocumentType()))
                .map(document -> label(document.getRecipient()))
                .toList();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }

    private static String label(BffDocumentRecipientData recipient) {
        return recipient == null ? "Avviso di avvenuta ricezione" : LABEL.formatted(recipient.getDenomination(), recipient.getTaxId());
    }
}
