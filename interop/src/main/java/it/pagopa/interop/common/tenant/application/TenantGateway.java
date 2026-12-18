package it.pagopa.interop.common.tenant.application;

import it.pagopa.interop.common.kernel.domain.AgreementRef;
import it.pagopa.interop.common.kernel.domain.AttributeRef;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.common.attribute.domain.AttributeKind;
import org.springframework.plugin.core.Plugin;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

public interface TenantGateway extends Plugin<Channel> {

    void trySetTenantContact(TenantRef tenantRef, String address);

    void tryDeleteTenantContact(TenantRef tenantRef);

    void shouldFailBecauseContactOperationIsNotImplemented();

    void enableProducerDelegationAvailability(TenantRef tenantRef);

    void enableConsumerDelegationAvailability(TenantRef tenantRef);

    void disableProducerDelegationAvailability(TenantRef tenantRef);

    void disableConsumerDelegationAvailability(TenantRef tenantRef);

    default void ensureProducerDelegationEnabled(TenantRef tenantRef) {
        enableProducerDelegationAvailability(tenantRef);
    }

    default void ensureConsumerDelegationEnabled(TenantRef tenantRef) {
        throw new UnsupportedOperationException("Consumer delegation configuration is not supported by this channel");
    }

    Set<UUID> getActiveCertifiedAttributeIds(TenantRef tenantRef);

    Set<UUID> getActiveAttributeIds(TenantRef tenantRef, AttributeKind kind);

    void assignCertifiedAttribute(TenantRef tenantRef, AttributeRef attributeRef);

    void assignCertifiedDiscreteAttribute(TenantRef tenantRef, AttributeRef attributeRef, int value);

    void assignDeclaredAttribute(AttributeRef attributeRef);

    void assignVerifiedAttribute(TenantRef tenantRef, AttributeRef attributeRef, AgreementRef agreementRef);

    void revokeDeclaredAttribute(AttributeRef attributeRef);

    void revokeCertifiedAttribute(TenantRef tenantRef, AttributeRef attributeRef);

    void revokeCertifiedDiscreteAttribute(TenantRef tenantRef, AttributeRef attributeRef);

    void revokeVerifiedAttribute(TenantRef tenantRef, AttributeRef attributeRef, AgreementRef agreementRef);

    void attemptVerifiedAttributeExpirationUpdate(TenantRef tenantRef, AttributeRef attributeRef, OffsetDateTime expirationDate);

    void attemptProducerDelegationAvailability(TenantRef tenantRef);

    void attemptCertifiedAttributeAssignment(TenantRef tenantRef, AttributeRef attributeRef);

    void attemptCertifiedDiscreteAttributeAssignment(TenantRef tenantRef, AttributeRef attributeRef, int value);

    void attemptContactEmailSaveWithHyperlinkInNotes(TenantRef tenantRef);

    void attemptVerifiedAttributeAssignment(
            TenantRef tenantRef, AttributeRef attributeRef, AgreementRef agreementRef, OffsetDateTime expirationDate
    );
}
