package it.pagopa.send.common.legal_notification.application;

import it.pagopa.send.common.legal_notification.domain.CaseFileDocument;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationCreationCommand;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationDomain;
import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.send.common.legal_notification.domain.NotificationTimeline;
import it.pagopa.send.common.legal_notification.domain.RecipientNotificationAvailability;
import it.pagopa.send.common.legal_notification.domain.RecipientSpec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Casi d'uso per la creazione/gestione di una notifica legale: prepararla con i dati base,
 * aggiungerle destinatari (entrambi ripetibili/richiamabili da step Cucumber separati), inviarla e
 * attendere lo stato, eliminarla, leggerla, leggerne la cronologia, cercarla, ritrovarla tra quelle della PA scaricarne i documenti e le attestazioni, elencarne gli avvisi di avvenuta ricezione, verificare cosa resta disponibile al destinatario; per il destinatario, aprirne il dettaglio e scaricarne l'attestazione di avvenuto accesso o l'intero fascicolo. Puro pass-through verso un gateway per
 * ciascuna operazione: non ha logica né stato propri, sono le implementazioni dei gateway (una per
 * canale) a sapere come procedere.
 */
@Service
@RequiredArgsConstructor
public class LegalNotificationUseCase {

    private final PrepareNotificationGateway prepareNotificationGateway;
    private final AddRecipientGateway addRecipientGateway;
    private final SendNotificationGateway sendNotificationGateway;
    private final WaitForNotificationStatusGateway waitForNotificationStatusGateway;
    private final ObserveNotificationStatusGateway observeNotificationStatusGateway;
    private final DeleteNotificationGateway deleteNotificationGateway;
    private final ReadNotificationGateway readNotificationGateway;
    private final ReadNotificationTimelineGateway readNotificationTimelineGateway;
    private final SearchNotificationGateway searchNotificationGateway;
    private final FindNotificationGateway findNotificationGateway;
    private final DownloadNotificationDocumentGateway downloadNotificationDocumentGateway;
    private final DownloadLegalFactsGateway downloadLegalFactsGateway;
    private final ReadReceiptNoticesGateway readReceiptNoticesGateway;
    private final CheckRecipientNotificationAvailabilityGateway checkRecipientNotificationAvailabilityGateway;
    private final RecipientReadNotificationGateway recipientReadNotificationGateway;
    private final DownloadRecipientAccessLegalFactGateway downloadRecipientAccessLegalFactGateway;
    private final DownloadCaseFileDocumentsGateway downloadCaseFileDocumentsGateway;

    public void prepareNotification(LegalNotificationCreationCommand command) {
        prepareNotificationGateway.prepareNotification(command);
    }

    public void addRecipient(RecipientSpec recipient) {
        addRecipientGateway.addRecipient(recipient);
    }

    public void sendNotification(User sender, NotificationStatus targetStatus) {
        sendNotificationGateway.sendNotification(sender, targetStatus);
    }

    public void waitForNotificationStatus(NotificationStatus targetStatus) {
        waitForNotificationStatusGateway.waitForNotificationStatus(targetStatus);
    }

    public boolean reachesNotificationStatus(NotificationStatus targetStatus) {
        return observeNotificationStatusGateway.reachesNotificationStatus(targetStatus);
    }

    public boolean deleteNotification(String iun) {
        return deleteNotificationGateway.deleteNotification(iun);
    }

    public LegalNotificationDomain readNotification(String iun) {
        return readNotificationGateway.readNotification(iun);
    }

    public NotificationTimeline readNotificationTimeline(String iun) {
        return readNotificationTimelineGateway.readNotificationTimeline(iun);
    }

    public List<LegalNotificationDomain> searchNotification(Map<String, String> filters) {
        return searchNotificationGateway.searchNotification(filters);
    }

    public LegalNotificationDomain findNotification(String iun, Map<String, String> filters) {
        return findNotificationGateway.findNotification(iun, filters);
    }

    public String downloadDocument(String iun, NotificationDocumentType type) {
        return downloadNotificationDocumentGateway.downloadDocument(iun, type);
    }

    public List<String> downloadLegalFacts(String iun) {
        return downloadLegalFactsGateway.downloadLegalFacts(iun);
    }

    public List<String> readReceiptNotices(String iun) {
        return readReceiptNoticesGateway.readReceiptNotices(iun);
    }

    public RecipientNotificationAvailability checkRecipientNotificationAvailability(String iun) {
        return checkRecipientNotificationAvailabilityGateway.checkRecipientNotificationAvailability(iun);
    }

    public void readNotificationAsRecipient(String iun) {
        recipientReadNotificationGateway.readNotificationAsRecipient(iun);
    }

    public String downloadRecipientAccessLegalFact(String iun) {
        return downloadRecipientAccessLegalFactGateway.downloadRecipientAccessLegalFact(iun);
    }

    public List<CaseFileDocument> downloadCaseFileDocuments(String iun) {
        return downloadCaseFileDocumentsGateway.downloadCaseFileDocuments(iun);
    }
}
