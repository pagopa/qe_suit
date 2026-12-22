package it.pagopa.send.common.informal_notification.application;

import it.pagopa.send.common.informal_notification.domain.InformalNotificationDomain;
import it.pagopa.send.common.informal_notification.domain.InformalNotificationTimeline;
import it.pagopa.send.common.informal_notification.domain.InformalRecipientSpec;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.generated.openapi.clients.informal.model.FullSentInformalNotificationV1;
import it.pagopa.send.generated.openapi.clients.informal.model.InformalNotificationStatusV1;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class InformalNotificationUseCase {

    private final InformalNotificationGateway informalNotificationGateway;

    public void prepareNotification(Map<String, String> data) {
        informalNotificationGateway.prepareNotification(data);
    }

    public void addRecipient(User user, InformalRecipientSpec recipient) {
        informalNotificationGateway.addRecipient(user, recipient);
    }

    public InformalNotificationDomain sendNotification(User sender) {
        return informalNotificationGateway.sendNotification(sender);
    }

    public FullSentInformalNotificationV1 getInformalNotification(String iun) {
        return informalNotificationGateway.getInformalNotification(iun);
    }

    public FullSentInformalNotificationV1 getInformalNotification(String iun,int interval) {
        return informalNotificationGateway.getInformalNotification(iun,interval);
    }

    public FullSentInformalNotificationV1 getLastInformalNotification() {
        return informalNotificationGateway.getInformalNotification();
    }

    public void assertLastNotificationAcceptedForProcessing() {
        FullSentInformalNotificationV1 notification = Objects.requireNonNull(
                getLastInformalNotification(),
                "Il dettaglio della comunicazione bonaria non è disponibile");
        InformalNotificationStatusV1 status = notification.getNotificationStatus();
        if (status == null
                || status == InformalNotificationStatusV1.IN_VALIDATION
                || status == InformalNotificationStatusV1.REFUSED) {
            throw new IllegalStateException(
                    "La comunicazione bonaria non risulta accettata per l'invio; stato: " + status);
        }
    }

    public int getSenderDetailStatus(String iun) {
        return informalNotificationGateway.getSenderDetailStatus(iun);
    }

    public InformalNotificationTimeline getLastSenderTimeline() {
        return informalNotificationGateway.getSenderTimeline();
    }
}
