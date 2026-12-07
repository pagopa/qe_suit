package it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber;

import io.cucumber.java.ParameterType;
import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.agreement.domain.Agreement;
import it.pagopa.interop.common.purpose.domain.Purpose;
import it.pagopa.interop.common.producer_dashboard.domain.DashboardSection;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DashboardParameterTypes {
    private final EntityStore entities;

    @ParameterType(value = "\"([^\"]+)\"", useForSnippets = false)
    public EService dashboardEService(String alias) { return entities.getByAliasOrThrow(alias, EService.class); }

    @ParameterType(value = "\"([^\"]+)\"", useForSnippets = false)
    public Agreement dashboardAgreement(String alias) { return entities.getByAliasOrThrow(alias, Agreement.class); }

    @ParameterType(value = "\"([^\"]+)\"", useForSnippets = false)
    public Purpose dashboardPurpose(String alias) { return entities.getByAliasOrThrow(alias, Purpose.class); }

    @ParameterType("della panoramica di erogazione|del monitoraggio dell'e-service|del dettaglio del fruitore sull'e-service|della saturazione per fruitore|del dettaglio del fruitore nella panoramica|della versione in archiviazione")
    public DashboardSection dashboardSection(String label) {
        return switch (label) {
            case "della panoramica di erogazione" -> DashboardSection.OVERVIEW;
            case "del monitoraggio dell'e-service" -> DashboardSection.MONITORING;
            case "del dettaglio del fruitore sull'e-service" -> DashboardSection.CONSUMER_PURPOSES;
            case "della saturazione per fruitore" -> DashboardSection.CONSUMER_SATURATION;
            case "del dettaglio del fruitore nella panoramica" -> DashboardSection.CONSUMER_DETAIL;
            case "della versione in archiviazione" -> DashboardSection.ARCHIVING_AGREEMENTS;
            default -> throw new IllegalArgumentException(label);
        };
    }

    @ParameterType("le righe di saturazione per versione|le righe di saturazione per fruitore|le finalità in elenco|le fruizioni in elenco|le righe del dettaglio del fruitore")
    public DashboardSection dashboardRowCollection(String label) {
        return switch (label) {
            case "le righe di saturazione per versione" -> DashboardSection.SATURATION;
            case "le righe di saturazione per fruitore" -> DashboardSection.CONSUMER_SATURATION;
            case "le finalità in elenco" -> DashboardSection.CONSUMER_PURPOSES;
            case "le fruizioni in elenco" -> DashboardSection.ARCHIVING_AGREEMENTS;
            case "le righe del dettaglio del fruitore" -> DashboardSection.CONSUMER_DETAIL;
            default -> throw new IllegalArgumentException(label);
        };
    }

    @ParameterType("righe di saturazione per versione|righe del dettaglio del fruitore")
    public DashboardSection dashboardPartialCollection(String label) {
        return label.equals("righe di saturazione per versione") ? DashboardSection.SATURATION : DashboardSection.CONSUMER_DETAIL;
    }
}
