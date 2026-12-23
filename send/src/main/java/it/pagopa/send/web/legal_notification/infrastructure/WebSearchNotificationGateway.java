package it.pagopa.send.web.legal_notification.infrastructure;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.mui.TableCell;
import it.pagopa.infrastructure.suit.component.mui.TableRow;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.SearchNotificationGateway;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationDomain;
import it.pagopa.send.common.legal_notification.domain.NotificationStatus;
import it.pagopa.send.web.mittente.infrastructure.page.DashboardPage;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Cerca tra le notifiche della PA con i filtri del portale ({@code iun}, {@code startDate}, ...): una notifica per
 * riga, con IUN, oggetto e stato; lo stato resta vuoto se il portale lo mostra con un'etichetta non ancora riconosciuta.
 */
@Service
@RequiredArgsConstructor
public class WebSearchNotificationGateway implements SearchNotificationGateway {

    // le colonne si cercano per intestazione: "Gruppi" compare solo in alcuni casi e sposta le successive
    private static final String SUBJECT_HEADER = "Oggetto";
    private static final String IUN_HEADER = "Codice IUN";
    private static final String STATUS_HEADER = "Stato";
    private static final Duration RESULTS_TIMEOUT = Duration.ofSeconds(20);
    private static final Duration RESULTS_INTERVAL = Duration.ofSeconds(1);
    private static final int DEFAULT_ROWS_PER_PAGE = 10;

    private final DashboardPage dashboardPage;
    private final WebPortalDateMapper dateMapper;

    @Override
    public List<LegalNotificationDomain> searchNotification(Map<String, String> filters) {
        if (!openResults(filters)) {
            return List.of();
        }
        Table table = dashboardPage.notificationsTable();
        List<String> headers = table.getColumnHeaders();
        return table.tBody().rows().stream()
                .map(TableRow::cellComponents)
                .filter(cells -> cells.size() == headers.size())
                .map(cells -> toNotification(headers, cells))
                .toList();
    }

    /**
     * La notifica con lo IUN dato tra i risultati della ricerca, con 50 righe per pagina perché resti in prima pagina
     * anche se nel frattempo l'ente ne invia altre. Ogni riga si legge cella per cella: le righe si scorrono solo se lo
     * IUN compare nel testo della tabella, letto in una volta, e ci si ferma a quella della notifica.
     */
    public Optional<LegalNotificationDomain> findInResults(Map<String, String> filters, String iun) {
        if (!openResults(filters)) {
            return Optional.empty();
        }
        showMaxRowsPerPage();
        Table table = dashboardPage.notificationsTable();
        boolean shown = table.get(FindPolicy.PRESENT).map(element -> element.getText().contains(iun)).orElse(false);
        if (!shown) {
            return Optional.empty();
        }
        List<String> headers = table.getColumnHeaders();
        int iunColumn = column(headers, IUN_HEADER);
        return table.tBody().rows().stream()
                .map(TableRow::cellComponents)
                .filter(cells -> cells.size() == headers.size() && iun.equals(cells.get(iunColumn).read()))
                .findFirst()
                .map(cells -> toNotification(headers, cells));
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }

    /**
     * Attende la tabella o lo stato di lista vuota: durante il caricamento non c'è nessuno dei due, e non va scambiato
     * per una ricerca senza risultati. {@code exists} legge il DOM senza attendere l'elemento assente, così l'attesa
     * la governa il polling.
     */
    private static boolean hasNotifications(DashboardPage dashboard) {
        return PollingUtils.pollUntil(
                        () -> dashboard.notificationsTable().exists(FindPolicy.PRESENT)
                                ? Optional.of(true)
                                : dashboard.emptyState().exists(FindPolicy.PRESENT)
                                ? Optional.of(false)
                                : Optional.<Boolean>empty(),
                        Optional::isPresent,
                        RESULTS_TIMEOUT,
                        RESULTS_INTERVAL,
                        "Né la tabella né lo stato di lista vuota compaiono tra le notifiche della PA")
                .orElseThrow();
    }

    // con più pagine di risultati mostra 50 righe invece di 10, così le notifiche più recenti restano in prima pagina
    private void showMaxRowsPerPage() {
        if (!dashboardPage.secondPageButton().exists(FindPolicy.PRESENT)) {
            return;
        }
        dashboardPage.rowsPerPageButton().click();
        dashboardPage.maxRowsPerPageOption().click();
        PollingUtils.pollUntil(
                () -> dashboardPage.notificationsTable().tBody().rows().size(),
                rows -> rows > DEFAULT_ROWS_PER_PAGE,
                RESULTS_TIMEOUT,
                RESULTS_INTERVAL,
                "La tabella delle notifiche non mostra più di " + DEFAULT_ROWS_PER_PAGE
                        + " righe dopo la scelta di 50 righe per pagina");
    }

    // apre l'elenco delle notifiche con i filtri: false se non ci sono notifiche da leggere
    private boolean openResults(Map<String, String> filters) {
        dashboardPage.navigateTo();
        dashboardPage.assertLoaded();
        // ente senza notifiche: niente filtri né tabella
        if (!hasNotifications(dashboardPage)) {
            return false;
        }
        // "Filtra" senza filtri è disabilitato
        if (filters.isEmpty()) {
            return true;
        }
        dashboardPage.searchNotification(dateMapper.toSearchFilters(filters));
        // false se la ricerca non ha risultati
        return hasNotifications(dashboardPage);
    }

    private static LegalNotificationDomain toNotification(List<String> headers, List<TableCell> cells) {
        return LegalNotificationDomain.builder()
                .iun(cells.get(column(headers, IUN_HEADER)).read())
                .subject(cells.get(column(headers, SUBJECT_HEADER)).read())
                .status(NotificationStatus.fromLabel(cells.get(column(headers, STATUS_HEADER)).read()).orElse(null))
                .build();
    }

    private static int column(List<String> headers, String header) {
        int index = headers.indexOf(header);
        if (index < 0) {
            throw new IllegalStateException("Colonna " + header + " non presente tra le notifiche della PA: " + headers);
        }
        return index;
    }
}
