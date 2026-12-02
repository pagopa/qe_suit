package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.SearchNotificationGateway;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationDomain;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Cerca tra le notifiche della PA tramite il BFF, con i filtri del portale ({@code iun}, {@code startDate} e
 * {@code endDate} come giorni, {@code recipientId}, ...). Il BFF vuole sempre l'intervallo di date, come istanti, e la
 * dimensione della pagina: i giorni diventano l'intervallo dall'inizio del primo all'inizio del giorno dopo l'ultimo,
 * nell'ora italiana; senza date si cercano le notifiche degli ultimi {@value #DEFAULT_DAYS} giorni.
 */
@Service
@RequiredArgsConstructor
public class BffSearchNotificationGateway implements SearchNotificationGateway {

    private static final ZoneId PORTAL_ZONE = ZoneId.of("Europe/Rome");
    private static final int DEFAULT_DAYS = 30;
    private static final String PAGE_SIZE = "50";

    private final LegalNotificationRestClient restClient;
    private final BffLegalNotificationMapper mapper;

    @Override
    public List<LegalNotificationDomain> searchNotification(Map<String, String> filters) {
        return restClient.search(toBffFilters(filters))
                .withoutPolling()
                .map(response -> mapper.toDomainList(response.getResultsPage()))
                .get();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }

    private static Map<String, String> toBffFilters(Map<String, String> filters) {
        Map<String, String> bffFilters = new HashMap<>(filters);
        String iun = bffFilters.remove("iun");
        if (iun != null) {
            bffFilters.put("iunMatch", iun);
        }
        LocalDate today = LocalDate.now(PORTAL_ZONE);
        LocalDate startDate = bffFilters.containsKey("startDate")
                ? LocalDate.parse(bffFilters.get("startDate")) : today.minusDays(DEFAULT_DAYS);
        LocalDate endDate = bffFilters.containsKey("endDate") ? LocalDate.parse(bffFilters.get("endDate")) : today;
        bffFilters.put("startDate", startOf(startDate));
        bffFilters.put("endDate", startOf(endDate.plusDays(1)));
        bffFilters.put("size", PAGE_SIZE);
        return bffFilters;
    }

    // es. "2026-12-01T23:00:00Z" per il 2 dicembre
    private static String startOf(LocalDate day) {
        return day.atStartOfDay(PORTAL_ZONE).toInstant().toString();
    }
}
