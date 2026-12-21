package it.pagopa.send.web.legal_notification.infrastructure;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.CheckRecipientNotificationAvailabilityGateway;
import it.pagopa.send.common.legal_notification.domain.RecipientNotificationAvailability;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationDetailsPFPage;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationTimelinePFPage;
import it.pagopa.send.web.infrastructure.WebBrowserLocation;
import it.pagopa.send.web.login.infrastructure.page.component.OneTrustBanner;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Verifica dal portale del cittadino se il destinatario può scaricare gli atti della notifica e pagarla.
 * Nel dettaglio della notifica: un pulsante per ogni documento scaricabile e il pulsante "Paga"; prima di leggerli
 * attende che la pagina mostri l'avviso di notifica annullata o un documento scaricabile, così l'assenza di un pulsante
 * non dipende da un caricamento ancora in corso.
 * Nella pagina "Stato della notifica": prova a scaricare le attestazioni degli eventi, che per una notifica annullata il
 * portale rifiuta con l'avviso "Documento non disponibile"; resta esclusa la dichiarazione di annullamento.
 */
@Service
@RequiredArgsConstructor
public class WebCheckRecipientNotificationAvailabilityGateway implements CheckRecipientNotificationAvailabilityGateway {

    private static final Duration PAGE_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration DOWNLOAD_TIMEOUT = Duration.ofSeconds(15);
    private static final Duration INTERVAL = Duration.ofSeconds(1);

    private final NotificationDetailsPFPage notificationDetailsPage;
    private final WebBrowserLocation browserLocation;

    @Override
    public RecipientNotificationAvailability checkRecipientNotificationAvailability(String iun) {
        notificationDetailsPage.navigateTo(iun);
        notificationDetailsPage.assertLoaded();
        PollingUtils.pollUntil(
                this::isPageFullyLoaded,
                Boolean::booleanValue,
                PAGE_TIMEOUT,
                INTERVAL,
                "Il dettaglio della notifica " + iun + " non mostra né l'annullamento né documenti scaricabili");
        boolean payable = notificationDetailsPage.payButton().exists(FindPolicy.PRESENT);
        boolean documentsDownloadable = documentsDownloadable() || legalFactsDownloadable(iun);
        return new RecipientNotificationAvailability(documentsDownloadable, payable);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }

    // la pagina ha finito di caricare quando mostra l'avviso di notifica annullata o un documento scaricabile
    private boolean isPageFullyLoaded() {
        return notificationDetailsPage.notificationCancelledMessage().exists(FindPolicy.PRESENT) || documentsDownloadable();
    }

    private boolean documentsDownloadable() {
        return notificationDetailsPage.documentButtons().exists(FindPolicy.PRESENT);
    }

    /** Vero se almeno un'attestazione si scarica invece di mostrare l'avviso "Documento non disponibile". */
    private boolean legalFactsDownloadable(String iun) {
        NotificationTimelinePFPage timeline = openTimeline(iun);
        for (Button legalFact : timeline.legalFactDownloadButtons()) {
            if (isDownloaded(timeline, legalFact, iun)) {
                return true;
            }
            timeline.documentUnavailableAlertCloseButton().click();
        }
        return false;
    }

    // dal dettaglio della notifica, con "Vai al dettaglio", fino alle attestazioni della cronologia
    private NotificationTimelinePFPage openTimeline(String iun) {
        // il banner dei cookie copre "Vai al dettaglio"
        notificationDetailsPage.oneTrustBanner().ifPresent(OneTrustBanner::acceptIfShown);
        notificationDetailsPage.timelineDetailsButton().click();
        NotificationTimelinePFPage timeline = notificationDetailsPage.notificationTimeline();
        PollingUtils.pollUntil(
                () -> timeline.anyLegalFactDownloadButton().exists(FindPolicy.PRESENT),
                Boolean::booleanValue,
                PAGE_TIMEOUT,
                INTERVAL,
                "Nessuna attestazione nella cronologia della notifica " + iun);
        return timeline;
    }

    // dopo il click il portale apre il documento (cambia l'indirizzo) oppure mostra l'avviso
    private boolean isDownloaded(NotificationTimelinePFPage timeline, Button legalFact, String iun) {
        String timelineUrl = browserLocation.currentUrl();
        legalFact.click();
        PollingUtils.pollUntil(
                () -> timeline.documentUnavailableAlert().exists(FindPolicy.PRESENT)
                        || !browserLocation.currentUrl().equals(timelineUrl),
                Boolean::booleanValue,
                DOWNLOAD_TIMEOUT,
                INTERVAL,
                "Il download di un'attestazione della notifica " + iun + " non apre il documento né mostra l'avviso");
        return !timeline.documentUnavailableAlert().exists(FindPolicy.PRESENT);
    }
}
