package it.pagopa.send.common.legal_notification.infrastructure.cucumber;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.legal_notification.application.LegalNotificationUseCase;
import it.pagopa.send.common.legal_notification.domain.CaseFileDocument;
import it.pagopa.send.common.legal_notification.domain.CaseFileDocumentType;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationDomain;
import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.send.common.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.List;

/**
 * Lettura, da parte del destinatario, dell'ultima notifica creata nello scenario: consultazione del dettaglio, download
 * dell'atto, dell'attestazione di avvenuto accesso e dell'intero fascicolo, perfezionamento in cronologia; più lo stato e la cronologia della notifica visti dalla PA mittente.
 */
@RequiredArgsConstructor
public class RecipientNotificationSteps {

    // l'atto che la PA allega a ogni notifica creata dai test
    private static final ClassPathResource ORIGINAL_ATTACHMENT = new ClassPathResource("documents/test-attachment.pdf");

    private final LegalNotificationUseCase legalNotificationUseCase;
    private final CurrentUserSession currentUserSession;

    private List<CaseFileDocument> caseFileDocuments;

    /** Per SEND è l'accesso del destinatario alla notifica: se non è annullata né perfezionata, ne determina la presa visione. */
    @When("l'utente {user} consulta il dettaglio {legalNotification}")
    public void consultNotification(User recipient, LegalNotificationDomain notification) {
        currentUserSession.setUser(recipient);
        legalNotificationUseCase.readNotificationAsRecipient(notification.getIun());
    }

    @When("l'utente {user} scarica il fascicolo {legalNotification}")
    public void downloadCaseFileDocuments(User recipient, LegalNotificationDomain notification) {
        currentUserSession.setUser(recipient);
        caseFileDocuments = legalNotificationUseCase.downloadCaseFileDocuments(notification.getIun());
    }

    /** Né un documento in meno né uno in più di quelli della tabella. */
    @Then("il fascicolo contiene esattamente i seguenti documenti:")
    public void assertCaseFileDocuments(DataTable expectedDocuments) {
        Assertions.assertThat(caseFileDocuments)
                .as("Documenti del fascicolo scaricato dal destinatario")
                .extracting(CaseFileDocument::type)
                .containsExactlyInAnyOrderElementsOf(
                        expectedDocuments.asList().stream().map(CaseFileDocumentType::fromLabel).toList());
    }

    @Then("l'atto del fascicolo è identico a quello inviato dalla PA")
    public void assertOriginalAttachment() throws IOException {
        Assertions.assertThat(caseFileDocuments)
                .as("Atto del fascicolo con lo stesso contenuto di quello inviato dalla PA")
                .contains(CaseFileDocument.of(CaseFileDocumentType.ATTACHMENT, ORIGINAL_ATTACHMENT.getContentAsByteArray()));
    }

    @Then("l'utente {user} può scaricare gli atti {legalNotification}")
    public void assertDocumentDownloadable(User recipient, LegalNotificationDomain notification) {
        currentUserSession.setUser(recipient);
        Assertions.assertThat(legalNotificationUseCase.downloadDocument(
                        notification.getIun(), NotificationDocumentType.ATTACHMENT))
                .as("File dell'atto della notifica %s scaricato dal destinatario", notification.getIun())
                .endsWithIgnoringCase(".pdf");
    }

    @Then("l'utente {user} può scaricare l'attestazione di avvenuto accesso {legalNotification}")
    public void assertRecipientAccessLegalFactDownloadable(User recipient, LegalNotificationDomain notification) {
        currentUserSession.setUser(recipient);
        Assertions.assertThat(legalNotificationUseCase.downloadRecipientAccessLegalFact(notification.getIun()))
                .as("File dell'attestazione di avvenuto accesso della notifica %s", notification.getIun())
                .endsWithIgnoringCase(".pdf");
    }

    /** Il perfezionamento per legge è uno stato a sé della cronologia, distinto dall'avvenuto accesso del destinatario. */
    @Then("l'utente {user} vede {legalNotification} perfezionata per decorrenza termini")
    public void assertRecipientSeesRefinement(User recipient, LegalNotificationDomain notification) {
        currentUserSession.setUser(recipient);
        Assertions.assertThat(legalNotificationUseCase.readNotificationTimeline(notification.getIun()).statuses())
                .as("Stati nella cronologia della notifica %s vista dal destinatario", notification.getIun())
                .contains(NotificationStatus.EFFECTIVE_DATE);
    }

    /** Lo stato si aggiorna per la PA poco dopo l'evento che lo determina: lo si attende prima di verificarlo. */
    @Then("la PA {user} vede {legalNotification} in stato {notificationStatus}")
    public void assertSenderSeesStatus(User sender, LegalNotificationDomain notification, NotificationStatus status) {
        currentUserSession.setUser(sender);
        legalNotificationUseCase.waitForNotificationStatus(status);
        Assertions.assertThat(legalNotificationUseCase.readNotification(notification.getIun()).getStatus())
                .as("Stato della notifica %s visto dalla PA", notification.getIun())
                .isEqualTo(status);
    }

    /** La cronologia è quella vista dalla PA, utente della sessione dopo lo step sullo stato. */
    @Then("la cronologia {legalNotification} riporta lo stato {notificationStatus}")
    public void assertTimelineContainsStatus(LegalNotificationDomain notification, NotificationStatus status) {
        Assertions.assertThat(legalNotificationUseCase.readNotificationTimeline(notification.getIun()).statuses())
                .as("Stati nella cronologia della notifica %s", notification.getIun())
                .contains(status);
    }
}
