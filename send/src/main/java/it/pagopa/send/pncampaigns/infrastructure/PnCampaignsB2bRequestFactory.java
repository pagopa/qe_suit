package it.pagopa.send.pncampaigns.infrastructure;

import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.NewCampaignRequestV1;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.UpdateOpenCampaignRequestV1;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class PnCampaignsB2bRequestFactory {

    public String newCampaignId() {
        return "qe-contract-" + UUID.randomUUID();
    }

    public NewCampaignRequestV1 newCampaignRequest(
            String campaignId,
            String title,
            String workflowId,
            String taxonomyCode
    ) {
        return new NewCampaignRequestV1()
                .campaignId(requireText(campaignId, "campaignId"))
                .title(requireText(title, "title"))
                .workflowId(requireText(workflowId, "workflowId"))
                .taxonomyCode(requireText(taxonomyCode, "taxonomyCode"));
    }

    public UpdateOpenCampaignRequestV1 updateOpenCampaignRequest(String title) {
        return new UpdateOpenCampaignRequestV1()
                .title(requireText(title, "title"))
                .contacts(null);
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
