package it.pagopa.send.pncampaigns.infrastructure;

import it.pagopa.infrastructure.template.RestClient;
import it.pagopa.infrastructure.template.action.TestChainFactory;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignStatisticsSnapshot;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.PrivateCampaignSnapshot;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.generated.openapi.clients.pncampaignsprivate.ApiClient;
import it.pagopa.send.generated.openapi.clients.pncampaignsprivate.model.CampaignStatisticsResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

@Service
public class PncampaignsCampaignPrivateGateway extends RestClient {
    private static final String SENDER_ID_HEADER = "senderId";

    private final ApiClient apiClient;
    private final CurrentUserSession currentUserSession;

    public PncampaignsCampaignPrivateGateway(
            TestChainFactory chainFactory,
            @Qualifier("pnCampaignsApiClient") ApiClient apiClient,
            CurrentUserSession currentUserSession
    ) {
        super(chainFactory);
        this.apiClient = apiClient;
        this.currentUserSession = currentUserSession;
    }

    public PrivateCampaignSnapshot findPrivateCampaign(String senderId, String campaignId) {
        var response = execute(
                () -> apiClient.campaigns()
                        .getCampaign()
                        .senderIdPath(UUID.fromString(senderId))
                        .campaignIdPath(campaignId)
                        .stronglyQuery(true)
                        .execute(Function.identity()),
                it.pagopa.send.generated.openapi.clients.pncampaignsprivate.model.Campaign.class)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
        var campaign = Objects.requireNonNull(response, "Il servizio client non ha restituito il dettaglio campagna");
        return new PrivateCampaignSnapshot(
                campaign.getSenderId().toString(),
                campaign.getCampaignId());
    }

    public CampaignStatisticsSnapshot findStatistics(String senderId, String campaignId) {
        var currentSender = currentUserSession.getUser();
        CampaignStatisticsResponse response = execute(
                () -> apiClient.campaignStatistics()
                        .getCampaignStatistics()
                        .xPagopaPnCxIdHeader(currentSender.getOrganizationId())
                        .campaignIdPath(campaignId)
                        .reqSpec(request -> request.addHeader(SENDER_ID_HEADER, senderId))
                        .execute(Function.identity()),
                CampaignStatisticsResponse.class)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
        var stats = Objects.requireNonNull(
                Objects.requireNonNull(response, "Il servizio interno non ha restituito le statistiche")
                        .getStats(),
                "La risposta statistiche non contiene i contatori aggregati");
        return new CampaignStatisticsSnapshot(
                response.getCampaignId(),
                stats.getTotalCount(),
                stats.getTotalRefusedCount(),
                stats.getSentOnChannelCount(),
                stats.getDeliveredCount(),
                stats.getUndeliverableCount(),
                stats.getWorkflowDoneCount(),
                stats.getViewedCount(),
                stats.getPaidCount());
    }
}
