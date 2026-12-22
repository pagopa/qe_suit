package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.CheckRecipientNotificationAvailabilityGateway;
import it.pagopa.send.common.legal_notification.domain.RecipientNotificationAvailability;
import it.pagopa.send.generated.openapi.clients.bff.model.BffFullNotificationV1;
import it.pagopa.send.generated.openapi.clients.bff.model.BffLegalFactId;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationPaymentItem;
import it.pagopa.send.generated.openapi.clients.bff.model.TimelineElementCategoryV28;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Verifica dal BFF, con la sessione del destinatario, se può scaricare gli atti della notifica e pagarla: prova a
 * scaricare gli allegati, le attestazioni (esclusa la dichiarazione di annullamento), i bollettini pagoPA e gli F24. Per una
 * notifica annullata il BFF rifiuta i download; le informazioni di pagamento non servono a distinguerla, perché negli
 * ambienti di test rispondono con un errore anche per una notifica attiva.
 */
@Service
@RequiredArgsConstructor
public class BffCheckRecipientNotificationAvailabilityGateway implements CheckRecipientNotificationAvailabilityGateway {

    private static final int OK = 200;
    private static final int NOT_FOUND = 404;
    // codici d'errore con cui il BFF rifiuta i download di una notifica annullata (atti e bollettini, attestazioni)
    private static final List<String> CANCELLATION_REFUSALS =
            List.of("PN_DELIVERY_NOTIFICATIONNOTFOUND", "PN_DELIVERYPUSH_NOTIFICATION_CANCELLED");
    private static final String PAGOPA_ATTACHMENT = "PAGOPA";
    private static final String F24_ATTACHMENT = "F24";

    private final ReceivedNotificationRestClient restClient;

    @Override
    public RecipientNotificationAvailability checkRecipientNotificationAvailability(String iun) {
        BffFullNotificationV1 notification = restClient.read(iun).withPolling(PollingStrategy.UNTIL_SUCCESS).get();
        boolean documentsDownloadable = anyAttachmentDownloadable(iun, notification)
                || anyLegalFactDownloadable(iun, notification);
        return new RecipientNotificationAvailability(documentsDownloadable, anyPaymentDocumentDownloadable(iun, notification));
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }

    // gli allegati si scaricano per indice
    private boolean anyAttachmentDownloadable(String iun, BffFullNotificationV1 notification) {
        return IntStream.range(0, notification.getDocuments().size())
                .anyMatch(index -> succeeds(restClient.downloadAttachment(iun, index)));
    }

    // attestazioni degli eventi, esclusa la dichiarazione di annullamento che documenta la revoca
    private boolean anyLegalFactDownloadable(String iun, BffFullNotificationV1 notification) {
        return notification.getTimeline().stream()
                .filter(element -> element.getCategory() != TimelineElementCategoryV28.NOTIFICATION_CANCELLED)
                // non tutti gli eventi hanno attestazioni
                .filter(element -> element.getLegalFactsIds() != null)
                .flatMap(element -> element.getLegalFactsIds().stream())
                .map(BffLegalFactId::getKey)
                .anyMatch(key -> succeeds(restClient.downloadLegalFact(iun, key)));
    }

    // bollettino e F24 si scaricano con l'indice del pagamento tra quelli del destinatario, che nel dettaglio vede solo sé
    // stesso; l'F24 si genera alla richiesta, e finché non è pronto il BFF risponde comunque 200
    private boolean anyPaymentDocumentDownloadable(String iun, BffFullNotificationV1 notification) {
        // senza pagamenti il BFF può non restituire l'elenco
        List<NotificationPaymentItem> payments =
                Optional.ofNullable(notification.getRecipients().get(0).getPayments()).orElse(List.of());
        return IntStream.range(0, payments.size())
                .anyMatch(index -> payments.get(index).getPagoPa() != null && isPaymentDownloadable(iun, PAGOPA_ATTACHMENT, index)
                        || payments.get(index).getF24() != null && isPaymentDownloadable(iun, F24_ATTACHMENT, index));
    }

    private boolean isPaymentDownloadable(String iun, String attachmentName, int paymentIndex) {
        return succeeds(restClient.downloadPaymentAttachment(iun, attachmentName, paymentIndex));
    }

    /**
     * Vero se il download riesce, falso se il BFF lo rifiuta come previsto per una notifica annullata (404 con il codice
     * di notifica non trovata o annullata); ogni altra risposta è un errore, che non deve passare per un rifiuto.
     */
    private static boolean succeeds(TestChain<?> download) {
        ApiResponse response = (ApiResponse) download.withoutPolling().getRaw();
        if (response.getStatusCode() == OK) {
            return true;
        }
        String body = new String(response.asByteArray(), StandardCharsets.UTF_8);
        if (response.getStatusCode() == NOT_FOUND && CANCELLATION_REFUSALS.stream().anyMatch(body::contains)) {
            return false;
        }
        throw new IllegalStateException("Risposta inattesa a un download del destinatario: HTTP "
                + response.getStatusCode() + " " + body);
    }
}
