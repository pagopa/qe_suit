package it.pagopa.send.pncampaigns.infrastructure;

import it.pagopa.infrastructure.template.RestClient;
import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.infrastructure.template.action.TestChainFactory;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignOperationOutcome;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignSnapshot;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.ApiClient;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.NewCampaignResponseV1;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class PncampaignsCampaignWriteGateway extends RestClient {
    private static final int BAD_REQUEST = 400;
    private static final int CONFLICT = 409;

    private final ApiClient apiClient;
    private final PnCampaignsB2bRequestFactory requestFactory;
    private final CurrentUserSession currentUserSession;

    public PncampaignsCampaignWriteGateway(
            TestChainFactory chainFactory,
            @Qualifier("pnCampaignsB2bApiClient") ApiClient apiClient,
            PnCampaignsB2bRequestFactory requestFactory,
            CurrentUserSession currentUserSession
    ) {
        super(chainFactory);
        this.apiClient = apiClient;
        this.requestFactory = requestFactory;
        this.currentUserSession = currentUserSession;
    }

    public CampaignOperationOutcome updateOpenCampaign(String campaignId, String title) {
        TestChain<NewCampaignResponseV1> chain = execute(
                () -> apiClient.campaign()
                        .updateOpenCampaignV1()
                        .xPagopaPnCxIdHeader(currentUserSession.getUser().getOrganizationId())
                        .campaignIdPath(campaignId)
                        .body(requestFactory.updateOpenCampaignRequest(title))
                        .execute(Function.identity()),
                NewCampaignResponseV1.class);
        return outcome(chain, "modifica");
    }

    public CampaignOperationOutcome close(String campaignId) {
        TestChain<NewCampaignResponseV1> chain = execute(
                () -> apiClient.campaign()
                        .closeCampaignV1()
                        .xPagopaPnCxIdHeader(currentUserSession.getUser().getOrganizationId())
                        .campaignIdPath(campaignId)
                        .execute(Function.identity()),
                NewCampaignResponseV1.class);
        return outcome(chain, "chiusura");
    }

    private static CampaignOperationOutcome outcome(TestChain<NewCampaignResponseV1> chain, String operation) {
        ApiResponse response = (ApiResponse) chain.withoutPolling().getRaw();
        int status = response.getStatusCode();
        if (response.is2xxSuccessful()) {
            NewCampaignResponseV1 campaign = response.as(NewCampaignResponseV1.class);
            return new CampaignOperationOutcome(snapshot(campaign), null);
        }
        if (isExpectedStateRejection(status)) {
            return new CampaignOperationOutcome(null, "HTTP " + status);
        }
        throw new IllegalStateException(
                "Errore tecnico inatteso durante la " + operation + " della campagna: HTTP " + status);
    }

    static boolean isExpectedStateRejection(int status) {
        return status == BAD_REQUEST || status == CONFLICT;
    }

    private static CampaignSnapshot snapshot(NewCampaignResponseV1 campaign) {
        return new CampaignSnapshot(
                campaign.getCampaignId(),
                campaign.getTitle(),
                campaign.getWorkflow() == null ? null : campaign.getWorkflow().getWorkflowId(),
                campaign.getTaxonomyCode(),
                campaign.getStatus() == null ? null : campaign.getStatus().getValue());
    }
}
