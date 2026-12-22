package it.pagopa.interop.common.producer_dashboard.domain;


public enum DashboardField {
    ESERVICES_TOTAL("e-service totali"),
    ESERVICES_ACTIVE("e-service attivi"),
    ESERVICES_SUSPENDED("e-service sospesi"),
    ESERVICES_ARCHIVING("e-service in archiviazione"),
    ESERVICES_ARCHIVING_SUSPENDED("e-service sospesi in archiviazione"),
    PENDING_AGREEMENTS("richieste di fruizione in attesa"),
    PENDING_PURPOSES("finalità in attesa di approvazione"),
    CONSUMERS_WITH_ACTIVE_OR_SUSPENDED_AGREEMENTS("fruitori con fruizioni attive o sospese"),
    ALIGNED("allineati"),
    AGREEMENT_WITHOUT_PURPOSES("fruizioni senza finalità attive"),
    PURPOSES_WITHOUT_AGREEMENT("finalità senza fruizione"),
    AVERAGE_PURPOSES("media finalità attive per e-service"),
    OVER_THRESHOLD("versioni sopra soglia"),
    NEAR_THRESHOLD("versioni vicine alla soglia"),
    TOTAL_VERSIONS("versioni totali"),
    CONSUMERS_TOTAL("totale fruitori"),
    CONSUMED_ESERVICES("totale e-service fruiti"),
    CONSUMER("fruitore"),
    ESERVICE("e-service"),
    VERSION("versione"),
    SELECTED_VERSION("versione consultata"),
    AGREEMENT("fruizione"),
    PURPOSE("finalità"),
    AGREEMENT_STATE("stato richiesta"),
    PURPOSE_STATE("stato"),
    COUNTED_PURPOSES("numero finalità conteggiate"),
    APPROVED_CALLS("chiamate approvate"),
    TOTAL_CALLS("chiamate disponibili"),
    PERCENTAGE("percentuale"),
    PENDING_CALLS("chiamate da approvare"),
    ARCHIVING_DATE("data di archiviazione"),
    CONSUMERS_COUNT("fruitori"),
    NEW_PURPOSES("nuove finalità"),
    QUOTA_CHANGES("cambi stima"),
    ACTIVE_CONSUMERS("fruitori attivi"),
    BY_KIND_TOTAL("fruitori per tipologia totale"),
    BY_KIND_PA("fruitori per tipologia PA"),
    BY_KIND_GSP("fruitori per tipologia GSP/SCP"),
    BY_KIND_PRIVATE("fruitori per tipologia aziende private"),
    MEDIAN_UPGRADE("tempo mediano di aggiornamento"),
    CUSTOM_QUOTA_CONSUMERS("fruitori con soglia personalizzata"),
    CONSUMER_LIMIT("limite effettivo"),
    CONSUMER_THRESHOLD("soglia per fruitore"),
    TOTAL_THRESHOLD("soglia totale"),
    ATTRIBUTE("attributo determinante"),
    APPROVAL_WARNING("finalità da approvare"),
    DAILY_CALLS("chiamate giornaliere"),
    PENDING_QUOTA_CHANGE("cambio stima in attesa"),
    PURPOSE_VERSION_CREATED_AT("data creazione versione"),
    SUBMITTED_AT("data ricezione"),
    OTHER_VERSIONS_COUNT("numero altre versioni in archiviazione"),
    ESERVICES_COUNT("e-service fruiti"),
    COUNTED_PURPOSES_COUNT("finalità conteggiate");

    private final String label;
    DashboardField(String label) { this.label = label; }
    public String label() { return label; }

    public static DashboardField fromLabel(String label) {
        return switch (label) {
            case "totale fruitori attivi" -> ACTIVE_CONSUMERS;
            case "data archiviazione" -> ARCHIVING_DATE;
            default -> java.util.Arrays.stream(values()).filter(field -> field.label.equals(label))
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("Unknown dashboard field: " + label));
        };
    }
}
