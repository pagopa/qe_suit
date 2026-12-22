package it.pagopa.send.common.informal_notification.application;

import it.pagopa.send.generated.openapi.clients.informal.model.FullSentInformalNotificationV1;
import it.pagopa.send.generated.openapi.clients.informal.model.InformalNotificationStatusV1;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class InformalNotificationUseCaseTest {
    private final InformalNotificationGateway gateway = mock(InformalNotificationGateway.class);
    private final InformalNotificationUseCase useCase = new InformalNotificationUseCase(gateway);

    @Test
    void acceptsNotificationThatHasPassedValidation() {
        when(gateway.getInformalNotification()).thenReturn(
                notificationWithStatus(InformalNotificationStatusV1.PROCESSING));

        assertThatCode(useCase::assertLastNotificationAcceptedForProcessing)
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsNotificationThatWasRefused() {
        when(gateway.getInformalNotification()).thenReturn(
                notificationWithStatus(InformalNotificationStatusV1.REFUSED));

        assertThatThrownBy(useCase::assertLastNotificationAcceptedForProcessing)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("REFUSED");
    }

    @Test
    void rejectsNotificationStillUnderValidation() {
        when(gateway.getInformalNotification()).thenReturn(
                notificationWithStatus(InformalNotificationStatusV1.IN_VALIDATION));

        assertThatThrownBy(useCase::assertLastNotificationAcceptedForProcessing)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("IN_VALIDATION");
    }

    private static FullSentInformalNotificationV1 notificationWithStatus(
            InformalNotificationStatusV1 status
    ) {
        return new FullSentInformalNotificationV1().notificationStatus(status);
    }
}
