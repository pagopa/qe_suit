package it.pagopa.send.common.campaigns.application;

import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignSnapshot;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignOperationOutcome;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.CampaignStatisticsSnapshot;
import it.pagopa.send.common.campaigns.application.CampaignLifecycleGateway.PrivateCampaignSnapshot;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CampaignLifecycleUseCaseTest {
    private static final CampaignSnapshot IN_PROGRESS_CAMPAIGN =
            new CampaignSnapshot("qe-e2e-id", "QE Campaign", "workflow-id", "taxonomy-code", "IN_PROGRESS");

    @Test
    void acceptsCampaignWhenStatusAndDetailsMatchAndItIsListed() {
        CampaignLifecycleUseCase useCase = new CampaignLifecycleUseCase(
                new StubGateway(IN_PROGRESS_CAMPAIGN, true));

        assertThatCode(() -> useCase.assertCampaignInProgress(IN_PROGRESS_CAMPAIGN.campaignId()))
                .doesNotThrowAnyException();
        assertThatCode(() -> useCase.assertCampaignListedWithExpectedDetails(IN_PROGRESS_CAMPAIGN))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsCampaignThatIsNotInProgress() {
        CampaignSnapshot draft = new CampaignSnapshot("qe-e2e-id", "QE Campaign", "workflow-id", "taxonomy-code", "DRAFT");
        CampaignLifecycleUseCase useCase = new CampaignLifecycleUseCase(new StubGateway(draft, true));

        assertThatThrownBy(() -> useCase.assertCampaignInProgress(draft.campaignId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("anziché IN_PROGRESS");
    }

    @Test
    void rejectsCampaignMissingFromList() {
        CampaignLifecycleUseCase useCase = new CampaignLifecycleUseCase(
                new StubGateway(IN_PROGRESS_CAMPAIGN, false));

        assertThatThrownBy(() -> useCase.assertCampaignListedWithExpectedDetails(IN_PROGRESS_CAMPAIGN))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("non è presente nell'elenco");
    }

    @Test
    void acceptsRejectedCampaignMutationOutcome() {
        CampaignLifecycleUseCase useCase = new CampaignLifecycleUseCase(new StubGateway(IN_PROGRESS_CAMPAIGN, true));
        CampaignOperationOutcome rejected = new CampaignOperationOutcome(null, "HTTP 409");

        assertThatCode(() -> useCase.assertCampaignOperationRejected(rejected))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsSuccessfulCampaignMutationWhenErrorWasExpected() {
        CampaignLifecycleUseCase useCase = new CampaignLifecycleUseCase(new StubGateway(IN_PROGRESS_CAMPAIGN, true));
        CampaignOperationOutcome succeeded = new CampaignOperationOutcome(IN_PROGRESS_CAMPAIGN, null);

        assertThatThrownBy(() -> useCase.assertCampaignOperationRejected(succeeded))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("non è stata rifiutata");
    }

    @Test
    void rejectsStatisticsWithoutAcceptedCommunications() {
        CampaignStatisticsSnapshot statistics = new CampaignStatisticsSnapshot(
                "qe-e2e-id", 0, 0, 0, 0, 0, 0, 0, 0);
        CampaignLifecycleUseCase useCase = new CampaignLifecycleUseCase(new StubGateway(IN_PROGRESS_CAMPAIGN, true));

        assertThatThrownBy(() -> useCase.assertStatisticsForCampaign(statistics, "qe-e2e-id"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("non ha comunicazioni accettate");
    }

    @Test
    void rejectsPrivateCampaignDetailForDifferentFixture() {
        CampaignLifecycleUseCase useCase = new CampaignLifecycleUseCase(new StubGateway(IN_PROGRESS_CAMPAIGN, true));

        assertThatThrownBy(() -> useCase.assertPrivateCampaignMatches(
                new PrivateCampaignSnapshot("sender-2", "campaign-2"),
                "sender-1",
                "campaign-1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("dettaglio privato");
    }

    private record StubGateway(CampaignSnapshot campaign, boolean listed) implements CampaignLifecycleGateway {
        @Override
        public CampaignSnapshot create(CreateCampaignCommand command) {
            return campaign;
        }

        @Override
        public CampaignSnapshot activate(String campaignId) {
            return campaign;
        }

        @Override
        public CampaignOperationOutcome updateOpenCampaign(String campaignId, String title) {
            return new CampaignOperationOutcome(
                    new CampaignSnapshot(
                            campaignId, title, campaign.workflowId(), campaign.taxonomyCode(), campaign.status()),
                    null);
        }

        @Override
        public CampaignOperationOutcome close(String campaignId) {
            return new CampaignOperationOutcome(campaign, null);
        }

        @Override
        public CampaignSnapshot findById(String campaignId) {
            return campaign;
        }

        @Override
        public boolean isListed(String campaignId) {
            return listed && campaign.campaignId().equals(campaignId);
        }

        @Override
        public PrivateCampaignSnapshot findPrivateCampaign(String senderId, String campaignId) {
            return new PrivateCampaignSnapshot(senderId, campaignId);
        }

        @Override
        public CampaignStatisticsSnapshot findStatistics(String senderId, String campaignId) {
            return new CampaignStatisticsSnapshot(campaignId, 1, 0, 0, 0, 0, 0, 0, 0);
        }
    }
}
