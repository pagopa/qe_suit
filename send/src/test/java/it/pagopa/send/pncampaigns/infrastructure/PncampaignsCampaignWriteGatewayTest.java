package it.pagopa.send.pncampaigns.infrastructure;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PncampaignsCampaignWriteGatewayTest {
    @Test
    void acceptsOnlyBadRequestAndConflictAsStateRejections() {
        assertThat(PncampaignsCampaignWriteGateway.isExpectedStateRejection(400)).isTrue();
        assertThat(PncampaignsCampaignWriteGateway.isExpectedStateRejection(409)).isTrue();
        assertThat(PncampaignsCampaignWriteGateway.isExpectedStateRejection(401)).isFalse();
        assertThat(PncampaignsCampaignWriteGateway.isExpectedStateRejection(403)).isFalse();
        assertThat(PncampaignsCampaignWriteGateway.isExpectedStateRejection(404)).isFalse();
        assertThat(PncampaignsCampaignWriteGateway.isExpectedStateRejection(500)).isFalse();
    }
}
