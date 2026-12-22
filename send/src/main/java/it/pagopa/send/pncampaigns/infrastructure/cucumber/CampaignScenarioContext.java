package it.pagopa.send.pncampaigns.infrastructure.cucumber;

import io.cucumber.spring.ScenarioScope;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignSnapshot;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignOperationOutcome;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignStatisticsSnapshot;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.PrivateCampaignSnapshot;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("cucumber")
@ScenarioScope
public class CampaignScenarioContext {
    private String workflowId;
    private String taxonomyCode;
    private CampaignSnapshot campaign;
    private CampaignOperationOutcome campaignOperationOutcome;
    private String campaignId;
    private String fixtureSenderId;
    private PrivateCampaignSnapshot privateCampaign;
    private CampaignStatisticsSnapshot campaignStatistics;

    public void setPrerequisites(String workflowId, String taxonomyCode) {
        this.workflowId = workflowId;
        this.taxonomyCode = taxonomyCode;
    }

    public String getWorkflowId() {
        return requireConfiguredValue(workflowId, "pn.campaign.contract.workflow-id");
    }

    public String getTaxonomyCode() {
        return requireConfiguredValue(taxonomyCode, "pn.campaign.contract.taxonomy-code");
    }

    public void setCampaign(CampaignSnapshot campaign) {
        this.campaign = campaign;
        this.campaignId = campaign.campaignId();
    }

    public CampaignSnapshot getCampaign() {
        if (campaign == null) {
            throw new IllegalStateException("La campagna dello scenario non è stata creata");
        }
        return campaign;
    }

    public String getCampaignId() {
        return requireConfiguredValue(campaignId, "ID della campagna dello scenario");
    }

    public void setCampaignOperationOutcome(CampaignOperationOutcome campaignOperationOutcome) {
        if (campaignOperationOutcome == null) {
            throw new IllegalArgumentException("L'esito dell'operazione sulla campagna è obbligatorio");
        }
        this.campaignOperationOutcome = campaignOperationOutcome;
        if (campaignOperationOutcome.succeeded()) {
            setCampaign(campaignOperationOutcome.campaign());
        }
    }

    public CampaignOperationOutcome getCampaignOperationOutcome() {
        if (campaignOperationOutcome == null) {
            throw new IllegalStateException("L'operazione sulla campagna non è stata eseguita");
        }
        return campaignOperationOutcome;
    }

    public boolean hasCampaignOperationOutcome() {
        return campaignOperationOutcome != null;
    }

    public void setCampaignId(String campaignId) {
        this.campaignId = requireConfiguredValue(campaignId, "ID della campagna dello scenario");
    }

    public void setFixtureSenderId(String fixtureSenderId) {
        this.fixtureSenderId = requireConfiguredValue(fixtureSenderId, "pn.campaign.senderId");
    }

    public String getFixtureSenderId() {
        return requireConfiguredValue(fixtureSenderId, "pn.campaign.senderId");
    }

    public void setPrivateCampaign(PrivateCampaignSnapshot privateCampaign) {
        this.privateCampaign = privateCampaign;
    }

    public PrivateCampaignSnapshot getPrivateCampaign() {
        if (privateCampaign == null) {
            throw new IllegalStateException("Il dettaglio privato della campagna non è stato recuperato");
        }
        return privateCampaign;
    }

    public void setCampaignStatistics(CampaignStatisticsSnapshot campaignStatistics) {
        this.campaignStatistics = campaignStatistics;
    }

    public CampaignStatisticsSnapshot getCampaignStatistics() {
        if (campaignStatistics == null) {
            throw new IllegalStateException("Le statistiche della campagna non sono state recuperate");
        }
        return campaignStatistics;
    }

    private static String requireConfiguredValue(String value, String propertyName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Configurare la proprietà richiesta: " + propertyName);
        }
        return value;
    }
}
