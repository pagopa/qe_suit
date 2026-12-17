package it.pagopa.send.web.legal_notification.infrastructure;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.RecipientReadNotificationGateway;
import it.pagopa.send.web.notification_search.infrastructure.suit.RecipientNotificationsPage;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

/**
 * Cerca la notifica per IUN tra quelle ricevute nel portale del destinatario e ne apre il dettaglio con "Apri". La
 * ricerca si ripete finché la notifica compare: può entrare nell'elenco con qualche secondo di ritardo.
 */
@Service
@RequiredArgsConstructor
public class WebRecipientReadNotificationGateway implements RecipientReadNotificationGateway {

    private static final Duration FIND_TIMEOUT = Duration.ofMinutes(3);
    private static final Duration FIND_INTERVAL = Duration.ofSeconds(5);
    private static final Duration RESULTS_TIMEOUT = Duration.ofSeconds(20);
    private static final Duration RESULTS_INTERVAL = Duration.ofSeconds(1);

    private final WebReceivedNotificationNavigator navigator;

    @Override
    public void readNotificationAsRecipient(String iun) {
        RecipientNotificationsPage notifications = navigator.notifications();
        PollingUtils.pollUntil(
                () -> isFound(notifications, iun),
                Boolean::booleanValue,
                FIND_TIMEOUT,
                FIND_INTERVAL,
                "La notifica " + iun + " non compare tra quelle ricevute dal destinatario");
        notifications.firstNotificationDetailButton().click();
        navigator.assertDetailLoaded();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }

    private static boolean isFound(RecipientNotificationsPage notifications, String iun) {
        notifications.navigateTo();
        // i filtri mancano finché il destinatario non ha ricevuto almeno una notifica; get, a differenza di exists,
        // aspetta che la pagina li mostri
        if (notifications.iunSearchInput().get(FindPolicy.PRESENT).isEmpty()) {
            return false;
        }
        notifications.assertLoaded();
        // i filtri compaiono anche a caricamento in corso, quando non si può ancora scrivere
        PollingUtils.pollUntil(
                () -> !notifications.loadingSpinner().exists(FindPolicy.PRESENT),
                Boolean::booleanValue,
                RESULTS_TIMEOUT,
                RESULTS_INTERVAL,
                "L'elenco delle notifiche ricevute non finisce di caricare");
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
}
