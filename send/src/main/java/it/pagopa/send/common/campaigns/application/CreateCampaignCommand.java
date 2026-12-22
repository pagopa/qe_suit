package it.pagopa.send.common.campaigns.application;

public record CreateCampaignCommand(String title, String workflowId, String taxonomyCode) {
}
