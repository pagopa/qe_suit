package it.pagopa.send.common.journey.application;

import it.pagopa.send.common.user.domain.User;

public interface CampaignLifecycleJourney<SELF extends CampaignLifecycleJourney<SELF>> extends JourneyModule {
    SELF withCampaignSender(User sender);

    SELF withCampaignPrerequisites(String workflowId, String taxonomyCode);

    SELF createCampaign(String title);

    SELF activateCreatedCampaign();

    SELF assertCampaignStatus(String expectedStatus);

    SELF assertCampaignListedWithExpectedDetails();

    SELF loadCampaignFixture(String campaignId, String expectedStatus);

    SELF updateOpenCampaign(String title);

    SELF closeCampaign();

    SELF assertCampaignTitle(String expectedTitle);

    SELF assertCampaignOperationRejected();

    SELF withPrivateCampaignFixture(String senderId, String campaignId);

    SELF retrievePrivateCampaign();

    SELF assertPrivateCampaignMatchesFixture();

    SELF withStatisticsCampaignFixture(String senderId, String campaignId);

    SELF retrieveCampaignStatistics();

    SELF assertCampaignStatistics();
}
