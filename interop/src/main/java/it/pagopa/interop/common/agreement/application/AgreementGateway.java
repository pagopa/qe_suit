package it.pagopa.interop.common.agreement.application;

import it.pagopa.interop.common.agreement.domain.Agreement;
import it.pagopa.interop.common.agreement.domain.AgreementCreationFailureReason;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptor;
import it.pagopa.interop.common.kernel.domain.AgreementRef;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Delegation;
import jakarta.annotation.Nullable;
import org.springframework.plugin.core.Plugin;

import java.util.Set;

public interface AgreementGateway extends Plugin<Channel> {

    void viewConsumerAgreementDetails(Agreement agreement);

    void viewProducerAgreementDetails(Agreement agreement);

    void verifyConsumerAgreementDownloadAvailability(Agreement agreement);

    void verifyProducerAgreementDownloadAvailability(Agreement agreement);

    void ensureActiveAgreement(EService eService, EServiceDescriptor descriptor);

    Agreement createAgreement(EService eService, EServiceDescriptor descriptor, @Nullable Delegation delegation);

    void tryToCreateAgreement(EService eService, EServiceDescriptor descriptor);

    default Agreement createAgreement(EService eService, EServiceDescriptor descriptor) {
        return createAgreement(eService, descriptor, null);
    }

    void shouldFailToCreateAgreement(EService eService, EServiceDescriptor descriptor, @Nullable Delegation delegation, AgreementCreationFailureReason reason);

    default void shouldFailToCreateAgreement(EService eService, EServiceDescriptor descriptor, AgreementCreationFailureReason reason) {
        shouldFailToCreateAgreement(eService, descriptor, null, reason);
    }

    Agreement getAgreement(AgreementRef ref);

    Agreement submitAgreement(Agreement agreement);

    void shouldFailToCreateAgreementAsMalformed();

    Agreement activateAgreement(Agreement agreement, @Nullable Delegation delegation);

    Agreement suspendAgreement(Agreement agreement, @Nullable Delegation delegation);

    Agreement archiveAgreement(Agreement agreement);

    Agreement awaitState(Agreement agreement, Set<AgreementState> expectedStates);
}
