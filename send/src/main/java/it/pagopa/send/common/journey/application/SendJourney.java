package it.pagopa.send.common.journey.application;

public interface SendJourney extends
        LegalNotificationJourney<SendJourney>,
        InformalNotificationJourney<SendJourney>,
        CampaignLifecycleJourney<SendJourney>,
        DelegationJourney<SendJourney>,
        PtDelegationJourney<SendJourney>,
        FinalizerJourney {
}
