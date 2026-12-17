package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadCaseFileDocumentsGateway;
import it.pagopa.send.common.legal_notification.domain.CaseFileDocument;
import it.pagopa.send.common.legal_notification.domain.CaseFileDocumentType;
import it.pagopa.send.common.legal_notification.infrastructure.StoredFilePrefix;
import it.pagopa.send.generated.openapi.clients.bff.model.BffFullNotificationV1;
import it.pagopa.send.generated.openapi.clients.bff.model.BffLegalFactId;
import it.pagopa.send.generated.openapi.clients.bff.model.BffLegalFactType;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Scarica dal BFF, con la sessione del destinatario, i documenti elencati nel dettaglio della notifica ricevuta: gli atti
 * per indice, l'avviso di avvenuta ricezione per id, le attestazioni degli eventi della cronologia per chiave.
 */
@Service
@RequiredArgsConstructor
public class BffDownloadCaseFileDocumentsGateway implements DownloadCaseFileDocumentsGateway {

    private static final String RECEIPT_NOTICE = "AAR";
    private static final Duration RECIPIENT_ACCESS_TIMEOUT = Duration.ofMinutes(2);
    private static final Duration RECIPIENT_ACCESS_INTERVAL = Duration.ofSeconds(5);

    private final ReceivedNotificationRestClient restClient;
    private final BffDocumentDownloader documentDownloader;

    @Override
    public List<CaseFileDocument> downloadCaseFileDocuments(String iun) {
        BffFullNotificationV1 notification = readWithRecipientAccess(iun);
        return Stream.of(attachments(iun, notification), receiptNotices(iun, notification), legalFacts(iun, notification))
                .flatMap(documents -> documents)
                .toList();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }

    // la lettura del dettaglio registra l'accesso del destinatario, la cui attestazione entra in cronologia poco dopo
    private BffFullNotificationV1 readWithRecipientAccess(String iun) {
        return PollingUtils.pollUntil(
                () -> restClient.read(iun).withPolling(PollingStrategy.UNTIL_SUCCESS).get(),
                notification -> legalFactIds(notification)
                        .anyMatch(legalFact -> legalFact.getCategory() == BffLegalFactType.RECIPIENT_ACCESS),
                RECIPIENT_ACCESS_TIMEOUT,
                RECIPIENT_ACCESS_INTERVAL,
                "Nessuna attestazione di avvenuto accesso nella cronologia della notifica " + iun);
    }

    private Stream<CaseFileDocument> attachments(String iun, BffFullNotificationV1 notification) {
        return IntStream.range(0, notification.getDocuments().size())
                .mapToObj(index -> CaseFileDocument.of(CaseFileDocumentType.ATTACHMENT, documentDownloader.readPdf(
                        () -> restClient.downloadAttachment(iun, index), StoredFilePrefix.ATTACHMENT.getValue(),
                        "L'atto " + index + " della notifica " + iun)));
    }

    private Stream<CaseFileDocument> receiptNotices(String iun, BffFullNotificationV1 notification) {
        return notification.getOtherDocuments().stream()
                .filter(document -> RECEIPT_NOTICE.equals(document.getDocumentType()))
                .map(document -> CaseFileDocument.of(CaseFileDocumentType.RECEIPT_NOTICE, documentDownloader.readPdf(
                        () -> restClient.downloadReceiptNotice(iun, document.getDocumentId()),
                        StoredFilePrefix.AAR.getValue(), "L'avviso di avvenuta ricezione della notifica " + iun)));
    }

    private Stream<CaseFileDocument> legalFacts(String iun, BffFullNotificationV1 notification) {
        return legalFactIds(notification)
                .filter(legalFact -> legalFact.getCategory() != BffLegalFactType.PEC_RECEIPT)
                .distinct()
                .map(legalFact -> CaseFileDocument.of(toDocumentType(legalFact.getCategory()), documentDownloader.readPdf(
                        () -> restClient.downloadLegalFact(iun, legalFact.getKey()), StoredFilePrefix.LEGAL_FACT.getValue(),
                        "L'attestazione " + legalFact.getCategory() + " della notifica " + iun)));
    }

    // non tutti gli eventi hanno attestazioni
    private static Stream<BffLegalFactId> legalFactIds(BffFullNotificationV1 notification) {
        return notification.getTimeline().stream()
                .filter(element -> element.getLegalFactsIds() != null)
                .flatMap(element -> element.getLegalFactsIds().stream());
    }

    private static CaseFileDocumentType toDocumentType(BffLegalFactType category) {
        return switch (category) {
            case SENDER_ACK -> CaseFileDocumentType.SENDER_ACK;
            case DIGITAL_DELIVERY -> CaseFileDocumentType.DIGITAL_DELIVERY;
            case RECIPIENT_ACCESS -> CaseFileDocumentType.RECIPIENT_ACCESS;
            default -> throw new IllegalStateException("Attestazione non prevista nel fascicolo: " + category);
        };
    }
}
