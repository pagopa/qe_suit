package it.pagopa.send.web.legal_notification.infrastructure;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadCaseFileDocumentsGateway;
import it.pagopa.send.common.legal_notification.domain.CaseFileDocument;
import it.pagopa.send.common.legal_notification.domain.CaseFileDocumentType;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.send.common.legal_notification.infrastructure.StoredFilePrefix;
import it.pagopa.send.web.notification_details.infrastructure.page.RecipientNotificationDetailsPage;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.TimelineItemComponent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Scarica i documenti della notifica dal portale del destinatario: atti e avviso di avvenuta ricezione dal dettaglio, le
 * attestazioni dalla pagina "Stato della notifica". Per ogni documento la pagina si riapre, perché il portale apre il PDF
 * nella stessa scheda.
 */
@Service
@RequiredArgsConstructor
public class WebDownloadCaseFileDocumentsGateway implements DownloadCaseFileDocumentsGateway {

    private final WebReceivedNotificationNavigator navigator;
    private final WebPdfDownloader pdfDownloader;

    @Override
    public List<CaseFileDocument> downloadCaseFileDocuments(String iun) {
        return Stream.of(
                        downloadFromDetail(iun, CaseFileDocumentType.ATTACHMENT, StoredFilePrefix.ATTACHMENT,
                                RecipientNotificationDetailsPage::attachmentButtons),
                        downloadFromDetail(iun, CaseFileDocumentType.RECEIPT_NOTICE, StoredFilePrefix.AAR,
                                RecipientNotificationDetailsPage::receiptNoticeButtons),
                        downloadLegalFacts(iun))
                .flatMap(List::stream)
                .toList();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }

    private List<CaseFileDocument> downloadFromDetail(String iun, CaseFileDocumentType type, StoredFilePrefix filePrefix,
                                                      Function<RecipientNotificationDetailsPage, List<Button>> buttons) {
        navigator.openDetail(iun);
        int documents = buttons.apply(navigator.detail()).size();
        return IntStream.range(0, documents)
                .mapToObj(index -> {
                    navigator.openDetail(iun);
                    buttons.apply(navigator.detail()).get(index).click();
                    return CaseFileDocument.of(type, pdfDownloader.readPdfFromCurrentUrl(filePrefix.getValue()));
                })
                .toList();
    }

    private List<CaseFileDocument> downloadLegalFacts(String iun) {
        navigator.openTimelineWithRecipientAccess(iun);
        navigator.timeline().expandGroups();
        List<TimelineItemComponent> items = navigator.timeline().items();
        // le posizioni si raccolgono tutte prima dei download, che fanno uscire dalla cronologia
        List<LegalFactPosition> positions = IntStream.range(0, items.size())
                .boxed()
                .flatMap(index -> legalFactPositions(index, items.get(index)))
                .toList();
        return positions.stream()
                .map(position -> downloadLegalFact(iun, position))
                .toList();
    }

    private static Stream<LegalFactPosition> legalFactPositions(int itemIndex, TimelineItemComponent item) {
        if (!item.anyLegalFactButton().exists(FindPolicy.PRESENT)) {
            return Stream.empty();
        }
        CaseFileDocumentType type = toDocumentType(item.statusLabel());
        return IntStream.range(0, item.legalFactButtons().size())
                .mapToObj(buttonIndex -> new LegalFactPosition(itemIndex, buttonIndex, type));
    }

    private CaseFileDocument downloadLegalFact(String iun, LegalFactPosition position) {
        navigator.openTimeline(iun);
        navigator.timeline().expandGroups();
        navigator.timeline().items().get(position.itemIndex()).legalFactButtons().get(position.buttonIndex()).click();
        return CaseFileDocument.of(position.type(),
                pdfDownloader.readPdfFromCurrentUrl(StoredFilePrefix.LEGAL_FACT.getValue()));
    }

    // il portale del cittadino non dice di che attestazione si tratta: lo dice lo stato sotto cui la mostra
    private static CaseFileDocumentType toDocumentType(String statusLabel) {
        NotificationStatus status = NotificationStatus.fromLabel(statusLabel).orElseThrow(() ->
                new IllegalStateException("Stato non riconosciuto nella cronologia: " + statusLabel));
        return switch (status) {
            case ACCEPTED -> CaseFileDocumentType.SENDER_ACK;
            // con più destinatari l'attestazione del primo recapito è nel gruppo dell'invio ancora in corso
            case DELIVERING, DELIVERED -> CaseFileDocumentType.DIGITAL_DELIVERY;
            case VIEWED -> CaseFileDocumentType.RECIPIENT_ACCESS;
            default -> throw new IllegalStateException("Attestazione non prevista nello stato: " + statusLabel);
        };
    }

    private record LegalFactPosition(int itemIndex, int buttonIndex, CaseFileDocumentType type) {
    }
}
