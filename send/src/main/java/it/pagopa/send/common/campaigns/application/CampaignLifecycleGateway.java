package it.pagopa.send.common.campaigns.application;

public interface CampaignLifecycleGateway {
    record CampaignSnapshot(
            String campaignId,
            String title,
            String workflowId,
            String taxonomyCode,
            String status
    ) {
    }

    record PrivateCampaignSnapshot(String senderId, String campaignId) {
    }

    record CampaignStatisticsSnapshot(
            String campaignId,
            Integer totalCount,
            Integer totalRefusedCount,
            Integer sentOnChannelCount,
            Integer deliveredCount,
            Integer undeliverableCount,
            Integer workflowDoneCount,
            Integer viewedCount,
            Integer paidCount
    ) {
    }

    record CampaignOperationOutcome(CampaignSnapshot campaign, String rejectionReason) {
        public CampaignOperationOutcome {
            if ((campaign == null) == (rejectionReason == null)) {
                throw new IllegalArgumentException(
                        "Un esito campagna deve contenere una campagna accettata oppure un motivo di rifiuto");
            }
        }

        public boolean succeeded() {
            return campaign != null;
        }

        public boolean rejected() {
            return rejectionReason != null;
        }
    }

    CampaignSnapshot create(CreateCampaignCommand command);

    CampaignSnapshot activate(String campaignId);

    CampaignOperationOutcome updateOpenCampaign(String campaignId, String title);

    CampaignOperationOutcome close(String campaignId);

    CampaignSnapshot findById(String campaignId);

    boolean isListed(String campaignId);

    PrivateCampaignSnapshot findPrivateCampaign(String senderId, String campaignId);

    CampaignStatisticsSnapshot findStatistics(String senderId, String campaignId);
}
