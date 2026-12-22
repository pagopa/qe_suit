package it.pagopa.send.pncampaigns.infrastructure;

import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignSnapshot;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignOperationOutcome;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignStatisticsSnapshot;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.PrivateCampaignSnapshot;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleUseCase;
import it.pagopa.send.common.campaigns.application.CreateCampaignCommand;
import it.pagopa.send.common.infrastructure.config.JourneyInvocationHandler;
import it.pagopa.send.common.journey.application.SendJourney;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.pncampaigns.infrastructure.cucumber.CampaignScenarioContext;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PncampaignsCampaignLifecycleJourneyImplTest {
    private final CampaignLifecycleUseCase campaignUseCase = mock(CampaignLifecycleUseCase.class);
    private final CampaignScenarioContext scenarioContext = new CampaignScenarioContext();
    private final CurrentUserSession currentUserSession = mock(CurrentUserSession.class);
    private final PncampaignsCampaignLifecycleJourneyImpl journey =
            new PncampaignsCampaignLifecycleJourneyImpl(
                    campaignUseCase,
                    scenarioContext,
                    currentUserSession);

    @Test
    void createsAndActivatesCampaignAcrossSeparateJourneySteps() {
        User sender = mock(User.class);
        CampaignSnapshot draft = new CampaignSnapshot(
                "qe-e2e-id", "QE Campaign", "workflow-id", "taxonomy-code", "DRAFT");
        CampaignSnapshot active = new CampaignSnapshot(
                "qe-e2e-id", "QE Campaign", "workflow-id", "taxonomy-code", "IN_PROGRESS");
        when(campaignUseCase.createCampaign(
                new CreateCampaignCommand("QE Campaign", "workflow-id", "taxonomy-code")))
                .thenReturn(draft);
        when(campaignUseCase.activateCampaign(draft.campaignId())).thenReturn(active);

        SendJourney sendJourney = (SendJourney) Proxy.newProxyInstance(
                SendJourney.class.getClassLoader(),
                new Class<?>[]{SendJourney.class},
                new JourneyInvocationHandler(List.of(journey)));
        sendJourney.withCampaignSender(sender)
                .withCampaignPrerequisites("workflow-id", "taxonomy-code")
                .createCampaign("QE Campaign")
                .activateCreatedCampaign();

        verify(currentUserSession).setUser(sender);
        verify(campaignUseCase).createCampaign(
                new CreateCampaignCommand("QE Campaign", "workflow-id", "taxonomy-code"));
        verify(campaignUseCase).activateCampaign(draft.campaignId());
        assertThat(scenarioContext.getCampaign()).isEqualTo(active);
    }

    @Test
    void delegatesCampaignAssertionsToUseCase() {
        CampaignSnapshot active = new CampaignSnapshot(
                "qe-e2e-id", "QE Campaign", "workflow-id", "taxonomy-code", "IN_PROGRESS");
        scenarioContext.setCampaign(active);

        journey.assertCampaignStatus("IN_PROGRESS")
                .assertCampaignListedWithExpectedDetails();

        verify(campaignUseCase).assertCampaignStatus(active.campaignId(), "IN_PROGRESS");
        verify(campaignUseCase).assertCampaignListedWithExpectedDetails(active);
    }

    @Test
    void updatesAndClosesCampaignThroughTheJourney() {
        CampaignSnapshot draft = new CampaignSnapshot(
                "qe-e2e-id", "QE Campaign", "workflow-id", "taxonomy-code", "DRAFT");
        CampaignSnapshot updated = new CampaignSnapshot(
                "qe-e2e-id", "QE Campaign updated", "workflow-id", "taxonomy-code", "DRAFT");
        CampaignSnapshot active = new CampaignSnapshot(
                "qe-e2e-id", "QE Campaign", "workflow-id", "taxonomy-code", "IN_PROGRESS");
        scenarioContext.setCampaign(draft);
        when(campaignUseCase.updateOpenCampaign(draft.campaignId(), updated.title()))
                .thenReturn(new CampaignOperationOutcome(updated, null));
        CampaignSnapshot concluded = new CampaignSnapshot(
                active.campaignId(), active.title(), active.workflowId(), active.taxonomyCode(), "CONCLUDED");
        when(campaignUseCase.closeCampaign(active.campaignId()))
                .thenReturn(new CampaignOperationOutcome(concluded, null));

        journey.updateOpenCampaign(updated.title())
                .assertCampaignTitle(updated.title());
        scenarioContext.setCampaign(active);
        journey.closeCampaign()
                .assertCampaignStatus("CONCLUDED");

        verify(campaignUseCase).assertCampaignTitle(updated.campaignId(), updated.title());
        verify(campaignUseCase).assertCampaignStatus(active.campaignId(), "CONCLUDED");
    }

    @Test
    void retrievesPrivateCampaignAndStatisticsThroughTheJourney() {
        String senderId = "17ff3e25-9d77-4f82-ad13-dc67c6b5f7f2";
        String campaignId = "fixture-campaign";
        scenarioContext.setFixtureSenderId(senderId);
        scenarioContext.setCampaignId(campaignId);
        PrivateCampaignSnapshot privateCampaign = new PrivateCampaignSnapshot(senderId, campaignId);
        CampaignStatisticsSnapshot statistics =
                new CampaignStatisticsSnapshot(campaignId, 1, 0, 0, 0, 0, 0, 0, 0);
        when(campaignUseCase.findPrivateCampaign(senderId, campaignId)).thenReturn(privateCampaign);
        when(campaignUseCase.findStatistics(senderId, campaignId)).thenReturn(statistics);

        journey.retrievePrivateCampaign()
                .assertPrivateCampaignMatchesFixture()
                .retrieveCampaignStatistics()
                .assertCampaignStatistics();

        verify(campaignUseCase).assertPrivateCampaignMatches(privateCampaign, senderId, campaignId);
        verify(campaignUseCase).assertStatisticsForCampaign(statistics, campaignId);
    }

    @Test
    void acceptsExpectedCampaignOperationErrorThroughTheJourney() {
        String campaignId = "fixture-campaign";
        scenarioContext.setCampaignId(campaignId);
        CampaignOperationOutcome rejected = new CampaignOperationOutcome(null, "HTTP 409");
        when(campaignUseCase.updateOpenCampaign(campaignId, "QE updated")).thenReturn(rejected);

        journey.updateOpenCampaign("QE updated")
                .assertCampaignOperationRejected();

        verify(campaignUseCase).assertCampaignOperationRejected(rejected);
    }
}
