package it.pagopa.send.common.campaigns.application;

import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignSnapshot;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignOperationOutcome;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignStatisticsSnapshot;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.PrivateCampaignSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CampaignLifecycleUseCase {
    private final CampaignLifecycleGateway gateway;

    public CampaignSnapshot createCampaign(CreateCampaignCommand command) {
        return gateway.create(command);
    }

    public CampaignSnapshot activateCampaign(String campaignId) {
        return gateway.activate(campaignId);
    }

    public CampaignSnapshot findCampaign(String campaignId) {
        return requireCampaign(campaignId);
    }

    public CampaignOperationOutcome updateOpenCampaign(String campaignId, String title) {
        return gateway.updateOpenCampaign(campaignId, title);
    }

    public CampaignOperationOutcome closeCampaign(String campaignId) {
        return gateway.close(campaignId);
    }

    public void assertCampaignOperationRejected(CampaignOperationOutcome outcome) {
        if (outcome == null || !outcome.rejected()) {
            throw new IllegalStateException("L'operazione sulla campagna non è stata rifiutata dal servizio");
        }
    }

    public void assertCampaignOperationSucceeded(CampaignOperationOutcome outcome) {
        if (outcome == null || !outcome.succeeded()) {
            throw new IllegalStateException(
                    "L'operazione sulla campagna è stata rifiutata: "
                            + (outcome == null ? "esito non disponibile" : outcome.rejectionReason()));
        }
    }

    public void assertCampaignTitle(String campaignId, String expectedTitle) {
        CampaignSnapshot actual = requireCampaign(campaignId);
        if (!Objects.equals(expectedTitle, actual.title())) {
            throw new IllegalStateException(
                    "Il titolo della campagna %s è %s anziché %s"
                            .formatted(campaignId, actual.title(), expectedTitle));
        }
    }

    public void assertCampaignInProgress(String campaignId) {
        assertCampaignStatus(campaignId, "IN_PROGRESS");
    }

    public void assertCampaignStatus(String campaignId, String expectedStatus) {
        if (expectedStatus == null || expectedStatus.isBlank()) {
            throw new IllegalArgumentException("Lo stato atteso della campagna è obbligatorio");
        }
        CampaignSnapshot campaign = requireCampaign(campaignId);
        if (!expectedStatus.equals(campaign.status())) {
            throw new IllegalStateException(
                    "La campagna %s risulta in stato %s anziché %s"
                            .formatted(campaignId, campaign.status(), expectedStatus));
        }
    }

    public void assertCampaignListedWithExpectedDetails(CampaignSnapshot expected) {
        CampaignSnapshot actual = requireCampaign(expected.campaignId());
        if (!expected.equals(actual)) {
            throw new IllegalStateException(
                    "Il dettaglio della campagna %s non corrisponde ai dati attesi: %s"
                            .formatted(expected.campaignId(), actual));
        }
        if (!gateway.isListed(expected.campaignId())) {
            throw new IllegalStateException(
                    "La campagna %s non è presente nell'elenco"
                            .formatted(expected.campaignId()));
        }
    }

    public PrivateCampaignSnapshot findPrivateCampaign(String senderId, String campaignId) {
        return gateway.findPrivateCampaign(senderId, campaignId);
    }

    public void assertPrivateCampaignMatches(
            PrivateCampaignSnapshot actual,
            String expectedSenderId,
            String expectedCampaignId
    ) {
        if (!Objects.equals(expectedSenderId, actual.senderId())
                || !Objects.equals(expectedCampaignId, actual.campaignId())) {
            throw new IllegalStateException(
                            "Il dettaglio privato restituisce senderId=%s e campaignId=%s anziché senderId=%s e campaignId=%s"
                                    .formatted(
                                            actual.senderId(),
                                            actual.campaignId(),
                                            expectedSenderId,
                                            expectedCampaignId));
        }
    }

    public CampaignStatisticsSnapshot findStatistics(String senderId, String campaignId) {
        return gateway.findStatistics(senderId, campaignId);
    }

    public void assertStatisticsForCampaign(CampaignStatisticsSnapshot statistics, String expectedCampaignId) {
        if (!expectedCampaignId.equals(statistics.campaignId())) {
            throw new IllegalStateException(
                            "Le statistiche restituiscono la campagna %s anziché %s"
                                    .formatted(statistics.campaignId(), expectedCampaignId));
        }
        if (statistics.totalCount() == null
                || statistics.totalRefusedCount() == null
                || statistics.sentOnChannelCount() == null
                || statistics.deliveredCount() == null
                || statistics.undeliverableCount() == null
                || statistics.workflowDoneCount() == null
                || statistics.viewedCount() == null
                || statistics.paidCount() == null) {
            throw new IllegalStateException(
                            "Le statistiche della campagna %s non contengono tutti i contatori aggregati"
                                    .formatted(expectedCampaignId));
        }
        if (statistics.totalCount() < 1) {
            throw new IllegalStateException(
                            "La campagna %s non ha comunicazioni accettate"
                                    .formatted(expectedCampaignId));
        }
    }

    private CampaignSnapshot requireCampaign(String campaignId) {
        return gateway.findById(campaignId);
    }
}
