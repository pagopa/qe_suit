package it.pagopa.send.campaign.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Parametri baseline delle 3 operazioni private di pn-campaign (tutte GET, senza body): sono validi per
 * contratto, cosi' che un fallimento sia attribuibile alla mutazione del fuzzer e non al fixture.
 */
@Component
public class CampaignRequestFactory {

    private static final int PAGE_SIZE = 10;

    // TODO: valorizzare campaign.private.campaign-id con una campagna esistente dell'ente COMUNE_1, per ogni ambiente
    @Value("${campaign.private.campaign-id}")
    private String campaignId;

    public String campaignId() {
        return campaignId;
    }

    public Map<String, ?> campaignIdPathParams() {
        return Map.of("campaignId", campaignId);
    }

    public CampaignsBySenderQuery campaignsBySenderQuery() {
        return new CampaignsBySenderQuery(PAGE_SIZE);
    }

    public CampaignQuery campaignQuery() {
        return new CampaignQuery(true);
    }

    // TODO: aggiungere nextPagesKey quando c'e' un ente con piu' pagine: la chiave valida va letta da una prima chiamata
    public static class CampaignsBySenderQuery {
        private final Integer size;

        public CampaignsBySenderQuery(Integer size) {
            this.size = size;
        }

        public Integer getSize() {
            return size;
        }
    }

    public static class CampaignQuery {
        private final Boolean strongly;

        public CampaignQuery(Boolean strongly) {
            this.strongly = strongly;
        }

        public Boolean getStrongly() {
            return strongly;
        }
    }
}
