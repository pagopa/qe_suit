package it.pagopa.interop.common.agreement.application;

import it.pagopa.interop.common.agreement.domain.Agreement;
import it.pagopa.interop.common.agreement.domain.AgreementCreationFailureReason;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptor;
import it.pagopa.interop.common.kernel.domain.AgreementRef;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Delegation;
import it.pagopa.interop.common.kernel.domain.Document;
import jakarta.annotation.Nullable;

import java.util.UUID;

import org.springframework.plugin.core.Plugin;

import java.util.Set;

public interface AgreementGateway extends Plugin<Channel> {
    default Agreement upgradeAgreement(Agreement agreement) {
        throw new UnsupportedOperationException("Agreement upgrade is not supported by this channel");
    }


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

    void attemptAgreementSubmission(Agreement agreement);

    Agreement activateAgreement(Agreement agreement, @Nullable Delegation delegation);

    void attemptAgreementActivation(Agreement agreement);

    Agreement suspendAgreement(Agreement agreement, @Nullable Delegation delegation);

    Agreement rejectAgreement(Agreement agreement);

    Agreement archiveAgreement(Agreement agreement);

    Agreement awaitState(Agreement agreement, Set<AgreementState> expectedStates);

    Agreement addConsumerDocument(Agreement agreement, @Nullable String fileName);

    Agreement removeConsumerDocument(Agreement agreement, Document document);

    void attemptAgreementSuspension(Agreement agreement);

    void attemptAgreementReactivation(Agreement agreement);

    void attemptAgreementArchiving(Agreement agreement);

    void attemptConsumerDocumentUpload(Agreement agreement);

    void attemptAgreementCreation(EService eService, EServiceDescriptor descriptor);

    void attemptAgreementCloning(Agreement agreement);

    void attemptAgreementRejection(Agreement agreement);

    void attemptAgreementSignedDocumentDownload(Agreement agreement);

    void attemptInvalidFormatConsumerDocumentUpload(Agreement agreement);

    void attemptAgreementDocumentDownload(Agreement agreement, @Nullable UUID documentId);

    void attemptAgreementDocumentDeletion(Agreement agreement, @Nullable UUID documentId);
}
