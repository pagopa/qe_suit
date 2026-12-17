package it.pagopa.send.web.legal_notification.infrastructure;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.CheckRecipientNotificationAvailabilityGateway;
import it.pagopa.send.common.legal_notification.domain.RecipientNotificationAvailability;
import it.pagopa.send.web.infrastructure.WebBrowserLocation;
import it.pagopa.send.web.notification_details.infrastructure.page.RecipientNotificationDetailsPage;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.RecipientNotificationTimelinePage;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Verifica dal portale del destinatario, cittadino o impresa, se può scaricare gli atti della notifica e pagarla.
 * Nel dettaglio della notifica: un pulsante per ogni documento scaricabile, "Paga", "Scarica l'avviso pagoPA" e
 * "Scarica F24"; prima di leggerli
 * attende che la pagina mostri l'avviso di notifica annullata o un documento scaricabile, così l'assenza di un pulsante
 * non dipende da un caricamento ancora in corso.
 * Nella pagina "Stato della notifica": prova a scaricare le attestazioni degli eventi. Per una notifica annullata il
 * portale del cittadino le rifiuta con l'avviso "Documento non disponibile", quello dell'impresa ne disabilita il
 * pulsante; resta esclusa la dichiarazione di annullamento.
 */
@Service
@RequiredArgsConstructor
public class WebCheckRecipientNotificationAvailabilityGateway implements CheckRecipientNotificationAvailabilityGateway {

    private static final Duration PAGE_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration DOWNLOAD_TIMEOUT = Duration.ofSeconds(15);
    private static final Duration INTERVAL = Duration.ofSeconds(1);

    private final WebReceivedNotificationNavigator navigator;
    private final WebBrowserLocation browserLocation;

    @Override
    public RecipientNotificationAvailability checkRecipientNotificationAvailability(String iun) {
        navigator.openDetail(iun);
        RecipientNotificationDetailsPage detail = navigator.detail();
        PollingUtils.pollUntil(
                () -> isPageFullyLoaded(detail),
                Boolean::booleanValue,
                PAGE_TIMEOUT,
                INTERVAL,
                "Il dettaglio della notifica " + iun + " non mostra né l'annullamento né documenti scaricabili");
        boolean payable = detail.payButton().exists(FindPolicy.PRESENT)
                || detail.downloadPagoPaNoticeButton().exists(FindPolicy.PRESENT)
                || detail.downloadF24Buttons().exists(FindPolicy.PRESENT);
        boolean documentsDownloadable = documentsDownloadable(detail) || legalFactsDownloadable(detail, iun);
        return new RecipientNotificationAvailability(documentsDownloadable, payable);
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }

    // la pagina ha finito di caricare quando mostra l'avviso di notifica annullata o un documento scaricabile
    private static boolean isPageFullyLoaded(RecipientNotificationDetailsPage detail) {
        return detail.notificationCancelledMessage().exists(FindPolicy.PRESENT) || documentsDownloadable(detail);
    }

    private static boolean documentsDownloadable(RecipientNotificationDetailsPage detail) {
        return detail.documentButtons().exists(FindPolicy.PRESENT);
    }

    /** Vero se almeno un'attestazione si scarica: non è disabilitata e non mostra l'avviso "Documento non disponibile". */
    private boolean legalFactsDownloadable(RecipientNotificationDetailsPage detail, String iun) {
        RecipientNotificationTimelinePage timeline = openTimeline(detail, iun);
        return timeline.legalFactDownloadButtons().stream()
                .filter(legalFact -> !legalFact.isDisabled())
                .anyMatch(legalFact -> {
                    boolean downloaded = isDownloaded(timeline, legalFact, iun);
                    if (!downloaded) {
                        timeline.documentUnavailableAlertCloseButton().click();
                    }
                    return downloaded;
                });
    }

    // dal dettaglio della notifica, con "Vai al dettaglio", fino alle attestazioni della cronologia
    private RecipientNotificationTimelinePage openTimeline(RecipientNotificationDetailsPage detail, String iun) {
        detail.timelineDetailsButton().click();
        RecipientNotificationTimelinePage timeline = navigator.timelinePage();
        PollingUtils.pollUntil(
                () -> timeline.anyLegalFactDownloadButton().exists(FindPolicy.PRESENT),
                Boolean::booleanValue,
                PAGE_TIMEOUT,
                INTERVAL,
                "Nessuna attestazione nella cronologia della notifica " + iun);
        return timeline;
    }

    // dopo il click il portale apre il documento (cambia l'indirizzo) oppure mostra l'avviso
    private boolean isDownloaded(RecipientNotificationTimelinePage timeline, Button legalFact, String iun) {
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
