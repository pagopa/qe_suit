package it.pagopa.send.pncampaigns.infrastructure;

import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignSnapshot;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignOperationOutcome;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleUseCase;
import it.pagopa.send.common.campaigns.application.CreateCampaignCommand;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignStatisticsSnapshot;
import it.pagopa.send.common.journey.application.CampaignLifecycleJourney;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.pncampaigns.infrastructure.cucumber.CampaignScenarioContext;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("cucumber")
@RequiredArgsConstructor
public class PncampaignsCampaignLifecycleJourneyImpl
        implements CampaignLifecycleJourney<PncampaignsCampaignLifecycleJourneyImpl> {

    private final CampaignLifecycleUseCase campaignUseCase;
    private final CampaignScenarioContext scenarioContext;
    private final CurrentUserSession currentUserSession;

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl withCampaignSender(User sender) {
        currentUserSession.setUser(sender);
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl withCampaignPrerequisites(
            String workflowId,
            String taxonomyCode
    ) {
        scenarioContext.setPrerequisites(workflowId, taxonomyCode);
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl createCampaign(String title) {
        CampaignSnapshot campaign = campaignUseCase.createCampaign(
                new CreateCampaignCommand(
                        title,
                        scenarioContext.getWorkflowId(),
                        scenarioContext.getTaxonomyCode()));
        scenarioContext.setCampaign(campaign);
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl activateCreatedCampaign() {
        CampaignSnapshot created = scenarioContext.getCampaign();
        scenarioContext.setCampaign(campaignUseCase.activateCampaign(created.campaignId()));
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl assertCampaignStatus(String expectedStatus) {
        if (scenarioContext.hasCampaignOperationOutcome()) {
            campaignUseCase.assertCampaignOperationSucceeded(scenarioContext.getCampaignOperationOutcome());
        }
        campaignUseCase.assertCampaignStatus(
                scenarioContext.getCampaign().campaignId(),
                expectedStatus);
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl assertCampaignListedWithExpectedDetails() {
        campaignUseCase.assertCampaignListedWithExpectedDetails(scenarioContext.getCampaign());
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl loadCampaignFixture(String campaignId, String expectedStatus) {
        CampaignSnapshot campaign = campaignUseCase.findCampaign(campaignId);
        campaignUseCase.assertCampaignStatus(campaignId, expectedStatus);
        scenarioContext.setCampaign(campaign);
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl updateOpenCampaign(String title) {
        CampaignOperationOutcome outcome = campaignUseCase.updateOpenCampaign(
                scenarioContext.getCampaignId(),
                title);
        scenarioContext.setCampaignOperationOutcome(outcome);
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl closeCampaign() {
        CampaignOperationOutcome outcome = campaignUseCase.closeCampaign(scenarioContext.getCampaignId());
        scenarioContext.setCampaignOperationOutcome(outcome);
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl assertCampaignTitle(String expectedTitle) {
        campaignUseCase.assertCampaignOperationSucceeded(scenarioContext.getCampaignOperationOutcome());
        campaignUseCase.assertCampaignTitle(scenarioContext.getCampaignId(), expectedTitle);
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl assertCampaignOperationRejected() {
        campaignUseCase.assertCampaignOperationRejected(scenarioContext.getCampaignOperationOutcome());
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl withPrivateCampaignFixture(String senderId, String campaignId) {
        scenarioContext.setFixtureSenderId(senderId);
        scenarioContext.setCampaignId(campaignId);
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl retrievePrivateCampaign() {
        scenarioContext.setPrivateCampaign(campaignUseCase.findPrivateCampaign(
                scenarioContext.getFixtureSenderId(),
                scenarioContext.getCampaignId()));
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl assertPrivateCampaignMatchesFixture() {
        campaignUseCase.assertPrivateCampaignMatches(
                scenarioContext.getPrivateCampaign(),
                scenarioContext.getFixtureSenderId(),
                scenarioContext.getCampaignId());
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl withStatisticsCampaignFixture(
            String senderId,
            String campaignId
    ) {
        scenarioContext.setFixtureSenderId(senderId);
        scenarioContext.setCampaignId(campaignId);
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl retrieveCampaignStatistics() {
        CampaignStatisticsSnapshot statistics = campaignUseCase.findStatistics(
                scenarioContext.getFixtureSenderId(),
                scenarioContext.getCampaignId());
        scenarioContext.setCampaignStatistics(statistics);
        return this;
    }

    @Override
    public PncampaignsCampaignLifecycleJourneyImpl assertCampaignStatistics() {
        campaignUseCase.assertStatisticsForCampaign(
                scenarioContext.getCampaignStatistics(),
                scenarioContext.getCampaignId());
        return this;
    }
}
