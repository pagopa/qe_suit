package it.pagopa.send.pncampaigns.infrastructure;

import io.restassured.RestAssured;
import it.pagopa.infrastructure.template.RestClient;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.infrastructure.template.action.TestChainFactory;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignOperationOutcome;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignSnapshot;
import it.pagopa.send.common.campaigns.application.CreateCampaignCommand;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.ApiClient;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.Campaign;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.CampaignSearchResponseV1;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.NewCampaignRequestV1;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.NewCampaignResponseV1;
import it.pagopa.send.pncampaigns.infrastructure.config.PnCampaignsB2bRequestSpecFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

@Service
public class PncampaignsCampaignLifecycleGateway extends RestClient implements CampaignLifecycleGateway {
    private static final String ACTIVATE_PATH = "/campaign/v1/campaigns/{campaignId}/activate";
    private static final int PAGE_SIZE = 10;

    private final ApiClient apiClient;
    private final PnCampaignsB2bRequestFactory requestFactory;
    private final PnCampaignsB2bRequestSpecFactory requestSpecFactory;
    private final CurrentUserSession currentUserSession;
    private final PncampaignsCampaignPrivateGateway privateGateway;
    private final PncampaignsCampaignWriteGateway writeGateway;

    public PncampaignsCampaignLifecycleGateway(
            TestChainFactory chainFactory,
            @Qualifier("pnCampaignsB2bApiClient") ApiClient apiClient,
            PnCampaignsB2bRequestFactory requestFactory,
            PnCampaignsB2bRequestSpecFactory requestSpecFactory,
            CurrentUserSession currentUserSession,
            PncampaignsCampaignPrivateGateway privateGateway,
            PncampaignsCampaignWriteGateway writeGateway
    ) {
        super(chainFactory);
        this.apiClient = apiClient;
        this.requestFactory = requestFactory;
        this.requestSpecFactory = requestSpecFactory;
        this.currentUserSession = currentUserSession;
        this.privateGateway = privateGateway;
        this.writeGateway = writeGateway;
    }

    @Override
    public CampaignSnapshot create(CreateCampaignCommand command) {
        String campaignId = "qe-e2e-" + UUID.randomUUID();
        NewCampaignRequestV1 request = requestFactory.newCampaignRequest(
                campaignId,
                command.title(),
                command.workflowId(),
                command.taxonomyCode());
        NewCampaignResponseV1 response = createCampaign(request)
                .withoutPolling()
                .get();
        return snapshot(Objects.requireNonNull(response, "La creazione non ha restituito una campagna"));
    }

    @Override
    public CampaignSnapshot activate(String campaignId) {
        User sender = currentUserSession.getUser();
        NewCampaignResponseV1 response = activateCampaign(campaignId, sender)
                .withoutPolling()
                .get();
        return snapshot(Objects.requireNonNull(response, "L'attivazione non ha restituito una campagna"));
    }

    @Override
    public CampaignOperationOutcome updateOpenCampaign(String campaignId, String title) {
        return writeGateway.updateOpenCampaign(campaignId, title);
    }

    @Override
    public CampaignOperationOutcome close(String campaignId) {
        return writeGateway.close(campaignId);
    }

    @Override
    public CampaignSnapshot findById(String campaignId) {
        User sender = currentUserSession.getUser();
        Campaign response = getCampaign(campaignId, sender)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
        return snapshot(Objects.requireNonNull(response, "Il dettaglio campagna è vuoto"));
    }

    @Override
    public boolean isListed(String campaignId) {
        User sender = currentUserSession.getUser();
        String nextPagesKey = null;
        do {
            var operation = apiClient.campaign()
                    .listCampaignsV1()
                    .xPagopaPnCxIdHeader(sender.getOrganizationId())
                    .sizeQuery(PAGE_SIZE);
            if (nextPagesKey != null) {
                operation.nextPagesKeyQuery(nextPagesKey);
            }
            CampaignSearchResponseV1 page = execute(
                    () -> operation.execute(Function.identity()),
                    CampaignSearchResponseV1.class)
                    .withPolling(PollingStrategy.UNTIL_SUCCESS)
                    .get();
            if (page.getResultsPage().stream().anyMatch(item -> campaignId.equals(item.getCampaignId()))) {
                return true;
            }
            if (!Boolean.TRUE.equals(page.getMoreResult())) {
                return false;
            }
            nextPagesKey = page.getNextPagesKey();
            if (nextPagesKey == null || nextPagesKey.isBlank()) {
                throw new IllegalStateException("La lista campagne segnala altre pagine senza nextPagesKey");
            }
        } while (true);
    }

    @Override
    public CampaignLifecycleGateway.PrivateCampaignSnapshot findPrivateCampaign(
            String senderId,
            String campaignId
    ) {
        return privateGateway.findPrivateCampaign(senderId, campaignId);
    }

    @Override
    public CampaignLifecycleGateway.CampaignStatisticsSnapshot findStatistics(
            String senderId,
            String campaignId
    ) {
        return privateGateway.findStatistics(senderId, campaignId);
    }

    private TestChain<NewCampaignResponseV1> createCampaign(NewCampaignRequestV1 request) {
        return execute(
                () -> apiClient.campaign()
                        .createNewCampaignV1()
                        .xPagopaPnCxIdHeader(currentUserSession.getUser().getOrganizationId())
                        .body(request)
                        .execute(Function.identity()),
                NewCampaignResponseV1.class);
    }

    private TestChain<Campaign> getCampaign(String campaignId, User sender) {
        return execute(
                () -> apiClient.campaign()
                        .getCampaignV1()
                        .xPagopaPnCxIdHeader(sender.getOrganizationId())
                        .campaignIdPath(campaignId)
                        .execute(Function.identity()),
                Campaign.class);
    }

    private TestChain<NewCampaignResponseV1> activateCampaign(String campaignId, User sender) {
        return execute(
                () -> RestAssured.given()
                        .spec(requestSpecFactory.create().build())
                        .header("x-pagopa-pn-cx-id", sender.getOrganizationId())
                        .pathParam("campaignId", campaignId)
                        .when()
                        .post(ACTIVATE_PATH),
                NewCampaignResponseV1.class,
                response -> response.as(NewCampaignResponseV1.class));
    }

    private static CampaignSnapshot snapshot(NewCampaignResponseV1 campaign) {
        return new CampaignSnapshot(
                campaign.getCampaignId(),
                campaign.getTitle(),
                campaign.getWorkflow() == null ? null : campaign.getWorkflow().getWorkflowId(),
                campaign.getTaxonomyCode(),
                campaign.getStatus() == null ? null : campaign.getStatus().getValue());
    }

    private static CampaignSnapshot snapshot(Campaign campaign) {
        return new CampaignSnapshot(
                campaign.getCampaignId(),
                campaign.getTitle(),
                campaign.getWorkflow() == null ? null : campaign.getWorkflow().getWorkflowId(),
                campaign.getTaxonomyCode(),
                campaign.getStatus() == null ? null : campaign.getStatus().getValue());
    }
}
