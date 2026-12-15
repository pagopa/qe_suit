package it.pagopa.send.web.legal_notification.infrastructure;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationDetailsPFPage;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationTimelinePFPage;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationDetailPGPage;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationTimelinePGPage;
import it.pagopa.send.web.login.infrastructure.page.component.OneTrustBanner;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Pagine della notifica ricevuta nel portale del destinatario della sessione: quello dei cittadini per una persona
 * fisica, quello delle imprese per una persona giuridica.
 */
@Component
@RequiredArgsConstructor
class WebReceivedNotificationPages {

    private static final Duration LEGAL_FACT_TIMEOUT = Duration.ofSeconds(60);
    private static final Duration LEGAL_FACT_INTERVAL = Duration.ofSeconds(5);

    private final CurrentUserSession currentUserSession;
    private final NotificationDetailsPFPage pfDetail;
    private final NotificationTimelinePFPage pfTimeline;
    private final NotificationDetailPGPage pgDetail;
    private final NotificationTimelinePGPage pgTimeline;

    void openDetail(String iun) {
        if (isLegalPerson()) {
            pgDetail.navigateTo(iun);
            pgDetail.assertLoaded();
        } else {
            pfDetail.navigateTo(iun);
            pfDetail.assertLoaded();
            // il dettaglio PF, a differenza di quello PG, non accetta il banner dei cookie, che copre gli atti
            pfDetail.oneTrustBanner().ifPresent(OneTrustBanner::acceptIfShown);
        }
    }

    // va chiamato con il dettaglio aperto
    Button firstDocument() {
        return isLegalPerson() ? pgDetail.firstDocument() : pfDetail.firstDocumentButton();
    }

    /**
     * Apre la cronologia della notifica finché non mostra l'attestazione di avvenuto accesso: la pagina la elenca solo se
     * al caricamento l'accesso era già registrato, quindi la si riapre a ogni tentativo.
     */
    Button recipientAccessLegalFact(String iun) {
        PollingUtils.pollUntil(
                () -> {
                    openTimeline(iun);
                    return recipientAccessLegalFactButton().exists(FindPolicy.PRESENT);
                },
                Boolean::booleanValue,
                LEGAL_FACT_TIMEOUT,
                LEGAL_FACT_INTERVAL,
                "La cronologia della notifica " + iun + " non mostra l'attestazione di avvenuto accesso");
        return recipientAccessLegalFactButton();
    }

    private void openTimeline(String iun) {
        if (isLegalPerson()) {
            pgTimeline.navigateTo(iun);
            pgTimeline.assertLoaded();
        } else {
            pfTimeline.navigateTo(iun);
            pfTimeline.assertLoaded();
        }
    }

    private Button recipientAccessLegalFactButton() {
        return isLegalPerson() ? pgTimeline.recipientAccessLegalFact() : pfTimeline.recipientAccessLegalFact();
    }

    private boolean isLegalPerson() {
        return currentUserSession.getUser().getType() == UserType.PG;
    }
}
