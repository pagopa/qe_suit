package it.pagopa.send.common.legal_notification.infrastructure.cucumber;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.legal_notification.application.LegalNotificationUseCase;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationDomain;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.send.common.legal_notification.domain.NotificationTimeline;
import it.pagopa.send.common.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;

/**
 * Annullamento, da parte della PA mittente, dell'ultima notifica creata nello scenario e verifica dei suoi effetti.
 */
@RequiredArgsConstructor
public class LegalNotificationCancellationSteps {

    private final LegalNotificationUseCase legalNotificationUseCase;
    private final CurrentUserSession currentUserSession;

    /** L'annullamento si considera concluso quando la notifica risulta annullata. */
    @When("la PA {user} annulla {legalNotification}")
    public void cancelNotification(User sender, LegalNotificationDomain notification) {
        currentUserSession.setUser(sender);
        legalNotificationUseCase.deleteNotification(notification.getIun());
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
}
