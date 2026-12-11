package it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.dto.mapper;

import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.purpose.domain.PurposeVersionState;
import it.pagopa.interop.common.producer_dashboard.domain.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
@RequiredArgsConstructor
public class DashboardCriteriaMapper {
    private final EntityStore entities;

    public DashboardQuery apply(DashboardQuery query, List<Map<String, String>> criteria) {
        String keyword = query.keyword();
        String sort = query.sortBy();
        int limit = query.limit();
        int offset = 0;
        Integer page = null;
        List<PurposeVersionState> states = query.states();
        Boolean archived = query.includeArchived();
        Set<String> seen = new HashSet<>();
        if (!query.section().paginated()) throw new IllegalArgumentException("Criteria require a paginated dashboard");
        for (var row : criteria) {
            String key = row.get("criterio"), value = row.get("valore");
            if (key == null || value == null || !seen.add(key)) throw new IllegalArgumentException("Invalid or duplicated criterion: " + row);
            switch (key) {
                case "nome e-service da ricercare" -> {
                    requireSection(query, DashboardSection.SATURATION, DashboardSection.CONSUMER_DETAIL);
                    keyword = entities.getByAlias(value, EService.class).map(EService::getName).orElse(value);
                }
                case "nome fruitore da ricercare" -> {
                    requireSection(query, DashboardSection.CONSUMERS, DashboardSection.CONSUMER_SATURATION, DashboardSection.ARCHIVING_AGREEMENTS);
                    keyword = value;
                }
                case "ordinamento" -> {
                    sort = switch (value) {
                        case "nome crescente" -> "NAME_ASC";
                        case "nome decrescente" -> "NAME_DESC";
                        case "percentuale decrescente" -> "PERCENTAGE_DESC";
                        case "percentuale crescente" -> "PERCENTAGE_ASC";
                        case "più recente" -> "DATE_DESC";
                        case "meno recente" -> "DATE_ASC";
                        default -> throw new IllegalArgumentException("Unknown dashboard sort: " + value);
                    };
                    if (sort.startsWith("PERCENTAGE")) requireSection(query, DashboardSection.SATURATION, DashboardSection.CONSUMER_SATURATION);
                    if (sort.startsWith("DATE")) requireSection(query, DashboardSection.CONSUMER_PURPOSES, DashboardSection.ARCHIVING_AGREEMENTS);
                }
                case "risultati per pagina" -> limit = Integer.parseInt(value);
                case "pagina" -> page = Integer.parseInt(value);
                case "stato finalità" -> {
                    requireSection(query, DashboardSection.CONSUMER_PURPOSES);
                    states = Arrays.stream(value.split("\\s*,\\s*")).map(DashboardCriteriaMapper::purposeState).toList();
                }
                case "includi archiviate" -> {
                    requireSection(query, DashboardSection.CONSUMER_PURPOSES);
                    archived = yesNo(value);
                }
                default -> throw new IllegalArgumentException("Unknown dashboard criterion: " + key);
            }
        }
        if (page != null) {
            if (page < 1) throw new IllegalArgumentException("Pages are one-based");
            offset = Math.multiplyExact(page - 1, limit);
        }
        return query.withCriteria(offset, limit, keyword, sort, states, archived);
    }

    private static void requireSection(DashboardQuery query, DashboardSection... sections) {
        if (!Arrays.asList(sections).contains(query.section())) throw new IllegalArgumentException("Criterion not supported by " + query.section());
    }

    public static boolean yesNo(String value) {
        return switch (value) {
            case "sì" -> true;
            case "no" -> false;
            default -> throw new IllegalArgumentException("Expected sì/no: " + value);
        };
    }

    public static PurposeVersionState purposeState(String value) {
        return switch (value) {
            case "attiva" -> PurposeVersionState.ACTIVE;
            case "sospesa" -> PurposeVersionState.SUSPENDED;
            case "in bozza", "bozza" -> PurposeVersionState.DRAFT;
            case "in attesa di approvazione" -> PurposeVersionState.WAITING_FOR_APPROVAL;
            case "archiviata" -> PurposeVersionState.ARCHIVED;
            case "rifiutata" -> PurposeVersionState.REJECTED;
            default -> throw new IllegalArgumentException("Unknown purpose state: " + value);
        };
    }
}
