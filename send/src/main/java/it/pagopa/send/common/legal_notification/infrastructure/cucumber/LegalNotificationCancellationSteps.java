package it.pagopa.send.common.legal_notification.infrastructure.cucumber;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.legal_notification.application.LegalNotificationUseCase;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationDomain;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.send.common.legal_notification.domain.NotificationTimeline;
import it.pagopa.send.common.legal_notification.domain.RecipientNotificationAvailability;
import it.pagopa.send.common.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;

/**
 * Annullamento, da parte della PA mittente, dell'ultima notifica creata nello scenario e verifica dei suoi effetti,
 * anche per il destinatario, che la consulta con lo step di {@link RecipientNotificationSteps}: quanto letto dal suo
 * dettaglio resta nell'istanza degli step, che Cucumber crea per ogni scenario.
 */
@RequiredArgsConstructor
public class LegalNotificationCancellationSteps {

    private final LegalNotificationUseCase legalNotificationUseCase;
    private final CurrentUserSession currentUserSession;

    private RecipientNotificationAvailability recipientAvailability;
    private boolean cancellationAccepted;

    /** L'annullamento si considera concluso quando la notifica risulta annullata. */
    @When("la PA {user} annulla {legalNotification}")
    public void cancelNotification(User sender, LegalNotificationDomain notification) {
        currentUserSession.setUser(sender);
        Assertions.assertThat(legalNotificationUseCase.deleteNotification(notification.getIun()))
                .as("Annullamento della notifica %s accettato", notification.getIun())
                .isTrue();
    }

    /**
     * Annullamento di una notifica che non lo consente (già annullata, perfezionata): l'esito si verifica nel Then, un
     * annullamento respinto è un esito atteso e non un errore.
     */
    @When("la PA {user} tenta di annullare (nuovamente ){legalNotification}")
    public void attemptCancellationAgain(User sender, LegalNotificationDomain notification) {
        currentUserSession.setUser(sender);
        cancellationAccepted = legalNotificationUseCase.deleteNotification(notification.getIun());
    }

    @Then("l'annullamento viene respinto")
    public void assertCancellationRefused() {
        Assertions.assertThat(cancellationAccepted)
                .as("Annullamento accettato per una notifica che non lo consente")
                .isFalse();
    }

    @Then("{legalNotification} risulta annullata")
    public void assertNotificationCancelled(LegalNotificationDomain notification) {
        NotificationStatus status = legalNotificationUseCase.readNotification(notification.getIun()).getStatus();
        Assertions.assertThat(status)
                .as("Stato della notifica %s", notification.getIun())
                .isEqualTo(NotificationStatus.CANCELLED);
    }

    @Then("la cronologia riporta l'annullamento {legalNotification}")
    public void assertTimelineReportsCancellation(LegalNotificationDomain notification) {
        NotificationTimeline timeline = legalNotificationUseCase.readNotificationTimeline(notification.getIun());
        Assertions.assertThat(timeline.statuses())
                .as("Stati della cronologia della notifica %s", notification.getIun())
                .contains(NotificationStatus.CANCELLED);
    }

    /**
     * La notifica non arriva allo stato indicato: senza annullamento ci arriverebbe in pochi minuti, quindi la si osserva
     * per un tempo che lo copre (lo stabilisce il canale).
     */
    @Then("{legalNotification} non raggiunge lo stato {notificationStatus}")
    public void assertStatusNotReached(LegalNotificationDomain notification, NotificationStatus status) {
        Assertions.assertThat(legalNotificationUseCase.reachesNotificationStatus(status))
                .as("La notifica %s ha raggiunto lo stato %s dopo l'annullamento", notification.getIun(), status)
                .isFalse();
    }

    @Then("l'utente non può scaricare gli atti {legalNotification}")
    public void assertDocumentsNotDownloadable(LegalNotificationDomain notification) {
        Assertions.assertThat(recipientAvailability(notification).documentsDownloadable())
                .as("Atti della notifica %s scaricabili dal destinatario", notification.getIun())
                .isFalse();
    }

    @Then("l'utente non può pagare {legalNotification}")
    public void assertNotPayable(LegalNotificationDomain notification) {
        Assertions.assertThat(recipientAvailability(notification).payable())
                .as("Notifica %s pagabile dal destinatario", notification.getIun())
                .isFalse();
    }

    // cosa resta disponibile al destinatario della sessione, che ha consultato la notifica: si verifica una volta sola
    private RecipientNotificationAvailability recipientAvailability(LegalNotificationDomain notification) {
        if (recipientAvailability == null) {
            recipientAvailability = legalNotificationUseCase.checkRecipientNotificationAvailability(notification.getIun());
        }
        return recipientAvailability;
    }
}
