package it.pagopa.send.web.legal_notification.infrastructure;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationDetailsPFPage;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationPFPage;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationTimelinePFPage;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationDetailPGPage;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationPage;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationTimelinePGPage;
import it.pagopa.send.web.login.infrastructure.page.component.OneTrustBanner;
import it.pagopa.send.web.notification_search.infrastructure.suit.RecipientNotificationsPage;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

/**
 * Pagine della notifica ricevuta nel portale del destinatario della sessione: quello dei cittadini per una persona
 * fisica, quello delle imprese per una persona giuridica.
 */
@Component
@RequiredArgsConstructor
class WebReceivedNotificationPages {

    private static final Duration FIND_TIMEOUT = Duration.ofMinutes(3);
    private static final Duration FIND_INTERVAL = Duration.ofSeconds(5);
    private static final Duration RESULTS_TIMEOUT = Duration.ofSeconds(20);
    private static final Duration RESULTS_INTERVAL = Duration.ofSeconds(1);
    private static final Duration LEGAL_FACT_TIMEOUT = Duration.ofSeconds(60);
    private static final Duration LEGAL_FACT_INTERVAL = Duration.ofSeconds(5);

    private final CurrentUserSession currentUserSession;
    private final NotificationPFPage pfNotifications;
    private final NotificationDetailsPFPage pfDetail;
    private final NotificationTimelinePFPage pfTimeline;
    private final NotificationPage pgNotifications;
    private final NotificationDetailPGPage pgDetail;
    private final NotificationTimelinePGPage pgTimeline;

    /**
     * Cerca la notifica per IUN tra quelle ricevute e ne apre il dettaglio con "Apri". La ricerca si ripete finché la
     * notifica compare: può entrare nell'elenco con qualche secondo di ritardo.
     */
    void openDetailFromList(String iun) {
        RecipientNotificationsPage notifications = isLegalPerson() ? pgNotifications : pfNotifications;
        PollingUtils.pollUntil(
                () -> isFound(notifications, iun),
                Boolean::booleanValue,
                FIND_TIMEOUT,
                FIND_INTERVAL,
                "La notifica " + iun + " non compare tra quelle ricevute dal destinatario");
        notifications.firstNotificationDetailButton().click();
        assertDetailLoaded();
    }

    void openDetail(String iun) {
        if (isLegalPerson()) {
            pgDetail.navigateTo(iun);
        } else {
            pfDetail.navigateTo(iun);
        }
        assertDetailLoaded();
    }

    private void assertDetailLoaded() {
        if (isLegalPerson()) {
            pgDetail.assertLoaded();
        } else {
            pfDetail.assertLoaded();
            // il dettaglio PF, a differenza di quello PG, non accetta il banner dei cookie, che copre gli atti
            pfDetail.oneTrustBanner().ifPresent(OneTrustBanner::acceptIfShown);
        }
    }

    // va chiamato con il dettaglio aperto
    Button firstAttachment() {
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

    private static boolean isFound(RecipientNotificationsPage notifications, String iun) {
        notifications.navigateTo();
        notifications.assertLoaded();
        notifications.iunSearchInput().cleanAndWrite(iun);
        notifications.filterButton().click();
        return PollingUtils.pollUntil(
                        () -> searchResult(notifications, iun),
                        Optional::isPresent,
                        RESULTS_TIMEOUT,
                        RESULTS_INTERVAL,
                        "La ricerca della notifica " + iun + " tra quelle ricevute non mostra un risultato")
                .orElseThrow();
    }

    /**
     * Vero se la tabella mostra solo la notifica cercata, falso se la ricerca non ha risultati, vuoto finché il filtro
     * non è applicato: fino ad allora la tabella elenca altre notifiche, che aprendole si perfezionerebbero.
     */
    private static Optional<Boolean> searchResult(RecipientNotificationsPage notifications, String iun) {
        if (notifications.emptyState().exists(FindPolicy.PRESENT)) {
            return Optional.of(false);
        }
        Table table = notifications.notificationsTable();
        boolean onlyRequested = table.get(FindPolicy.PRESENT).map(element -> element.getText().contains(iun)).orElse(false)
                && table.getTotalRows() == 1;
        return onlyRequested ? Optional.of(true) : Optional.empty();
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
