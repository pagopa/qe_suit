package it.pagopa.interop.bff.tenant.infrastructure;

import it.pagopa.application.context.LastApiResponseStore;
import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.interop.bff.tenant.application.*;
import it.pagopa.interop.common.attribute.domain.AttributeKind;
import it.pagopa.interop.common.kernel.domain.AgreementRef;
import it.pagopa.interop.common.kernel.domain.AttributeRef;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.common.tenant.application.TenantGateway;
import it.pagopa.interop.generated.openapi.clients.bff.model.Tenant;
import it.pagopa.interop.generated.openapi.clients.bff.model.TenantContactSeed;
import it.pagopa.interop.generated.openapi.clients.bff.model.TenantDelegatedFeaturesFlagsUpdateSeed;
import it.pagopa.interop.generated.openapi.clients.bff.model.UpdateVerifiedTenantAttributeSeed;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@Service
@RequiredArgsConstructor
public class BffTenantGateway implements TenantGateway {

    private static final int CONTACT_NOT_IMPLEMENTED_STATUS = 501;

    private final BffTenantRestClient restClient;
    private final BffTenantRequestFactory requestFactory;
    private final LastApiResponseStore lastApiResponseStore;

    @Override
    public void trySetTenantContact(@NonNull TenantRef tenantRef, @NonNull String address) {
        restClient.setTenantContact(tenantRef.id(), new TenantContactSeed().address(address))
                .withoutPolling();
    }

    @Override
    public void tryDeleteTenantContact(@NonNull TenantRef tenantRef) {
        restClient.deleteTenantContact(tenantRef.id()).withoutPolling();
    }

    @Override
    public void shouldFailBecauseContactOperationIsNotImplemented() {
        assertThat(lastApiResponseStore.getLastResponse())
                .as("Risposta al tentativo sul contatto del tenant")
                .isNotNull()
                .extracting(ApiResponse::getStatusCode)
                .as("Status HTTP del tentativo sul contatto del tenant")
                .isEqualTo(CONTACT_NOT_IMPLEMENTED_STATUS);
    }

    @Override
    public Set<UUID> getActiveCertifiedAttributeIds(@NonNull TenantRef tenantRef) {
        return restClient.getTenant(tenantRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(tenant -> tenant.getAttributes().getCertified().stream()
                        .filter(attribute -> attribute.getRevocationTimestamp() == null)
                        .map(it.pagopa.interop.generated.openapi.clients.bff.model.CertifiedTenantAttribute::getId)
                        .collect(Collectors.toUnmodifiableSet()))
                .get();
    }

    @Override
    public Set<UUID> getActiveAttributeIds(@NonNull TenantRef tenantRef, @NonNull AttributeKind kind) {
        Tenant tenant = restClient.getTenant(tenantRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
        return BffTenantAttributeMapper.activeIds(tenant.getAttributes(), kind);
    }

    @Override
    public void enableProducerDelegationAvailability(@NonNull TenantRef tenantRef) {
        configureDelegationAvailability(tenantRef, true, true);
    }

    @Override
    public void enableConsumerDelegationAvailability(@NonNull TenantRef tenantRef) {
        configureDelegationAvailability(tenantRef, false, true);
    }

    @Override
    public void disableProducerDelegationAvailability(@NonNull TenantRef tenantRef) {
        configureDelegationAvailability(tenantRef, true, false);
    }

    @Override
    public void disableConsumerDelegationAvailability(@NonNull TenantRef tenantRef) {
        configureDelegationAvailability(tenantRef, false, false);
    }

    private void configureDelegationAvailability(TenantRef tenantRef, boolean producer, boolean enabled) {
        Tenant tenant = restClient.getTenant(tenantRef.id()).withoutPolling().assertStatusCode(200).get();
        if (isDelegationEnabled(tenant, tenantRef, producer) == enabled) return;
        var payload = requestFactory.delegationAvailabilityPayload(
                producer ? enabled : isDelegationEnabled(tenant, tenantRef, true),
                producer ? isDelegationEnabled(tenant, tenantRef, false) : enabled);
        var response = restClient.updateTenantDelegatedFeatures(payload).withoutPolling();
        if (!response.getRaw().isSuccess()) {
            throw new IllegalStateException("Impossibile configurare la disponibilità alle deleghe per " + tenantRef.id());
        }
        restClient.getTenant(tenantRef.id()).withPolling(raw -> {
            if (!raw.isSuccess()) {
                throw new IllegalStateException("Impossibile verificare la disponibilità alle deleghe per " + tenantRef.id());
            }
            return isDelegationEnabled(raw.as(Tenant.class), tenantRef, producer) == enabled;
        }).get();
    }

    private static boolean isDelegationEnabled(Tenant tenant, TenantRef tenantRef, boolean producer) {
        if (tenant == null || !tenantRef.id().equals(tenant.getId()) || tenant.getFeatures() == null) {
            throw new IllegalStateException("Configurazione ente non valida per " + tenantRef.id());
        }
        return tenant.getFeatures().stream().anyMatch(feature ->
                producer ? feature.getDelegatedProducer() != null : feature.getDelegatedConsumer() != null);
    }

    @Override
    public void assignCertifiedAttribute(@NonNull TenantRef tenantRef, @NonNull AttributeRef attributeRef) {
        var command = bffCommand(requestFactory.assignCertifiedAttributeCommand(attributeRef), BffAssignCertifiedAttributeCommand.class);
        executeWithPolling(restClient.addCertifiedAttribute(tenantRef.id(), command.getBffPayload()));
        restClient.getTenant(tenantRef.id()).withPolling(raw -> {
            if (!raw.isSuccess()) {
                throw new IllegalStateException("Impossibile verificare l'attributo " + attributeRef.id()
                        + " assegnato all'ente " + tenantRef.id());
            }
            return BffTenantAttributeMapper.activeIds(raw.as(Tenant.class).getAttributes(), AttributeKind.CERTIFIED)
                    .contains(attributeRef.id());
        }).get();
    }

    @Override
    public void assignCertifiedDiscreteAttribute(@NonNull TenantRef tenantRef, @NonNull AttributeRef attributeRef, int value) {
        var command = bffCommand(requestFactory.assignCertifiedDiscreteAttributeCommand(attributeRef, value), BffAssignCertifiedDiscreteAttributeCommand.class);
        executeWithPolling(restClient.addCertifiedDiscreteAttribute(tenantRef.id(), command.getBffPayload()));
        restClient.getTenant(tenantRef.id()).withPolling(raw -> {
            if (!raw.isSuccess()) {
                throw new IllegalStateException("Impossibile verificare l'attributo certificato discreto "
                        + attributeRef.id() + " assegnato all'ente " + tenantRef.id());
            }
            return BffTenantAttributeMapper.activeIds(raw.as(Tenant.class).getAttributes(), AttributeKind.CERTIFIED_DISCRETE)
                    .contains(attributeRef.id());
        }).get();
    }

    @Override
    public void assignDeclaredAttribute(@NonNull AttributeRef attributeRef) {
        var command = bffCommand(requestFactory.assignDeclaredAttributeCommand(attributeRef), BffAssignDeclaredAttributeCommand.class);
        executeWithPolling(restClient.addDeclaredAttribute(command.getBffPayload()));
    }

    @Override
    public void assignVerifiedAttribute(@NonNull TenantRef tenantRef, @NonNull AttributeRef attributeRef, @NonNull AgreementRef agreementRef) {
        var command = bffCommand(requestFactory.assignVerifiedAttributeCommand(attributeRef, agreementRef), BffAssignVerifiedAttributeCommand.class);
        executeWithPolling(restClient.verifyVerifiedAttribute(tenantRef.id(), command.getBffPayload()));
    }

    @Override
    public void revokeDeclaredAttribute(@NonNull AttributeRef attributeRef) {
        executeWithPolling(restClient.revokeDeclaredAttribute(attributeRef.id()));
    }

    @Override
    public void revokeCertifiedAttribute(@NonNull TenantRef tenantRef, @NonNull AttributeRef attributeRef) {
        restClient.revokeCertifiedAttribute(tenantRef.id(), attributeRef.id()).withoutPolling().assertStatusCode(204);
        restClient.getTenant(tenantRef.id()).withPolling(raw -> {
            if (!raw.isSuccess()) {
                throw new IllegalStateException("Impossibile verificare la revoca dell'attributo "
                        + attributeRef.id() + " dall'ente " + tenantRef.id());
            }
            Tenant tenant = raw.as(Tenant.class);
            return tenant.getAttributes().getCertified().stream().anyMatch(attribute ->
                    attributeRef.id().equals(attribute.getId()) && attribute.getRevocationTimestamp() != null);
        }).get();
    }

    @Override
    public void revokeCertifiedDiscreteAttribute(@NonNull TenantRef tenantRef, @NonNull AttributeRef attributeRef) {
        executeWithPolling(restClient.revokeCertifiedDiscreteAttribute(tenantRef.id(), attributeRef.id()));
    }

    @Override
    public void revokeVerifiedAttribute(@NonNull TenantRef tenantRef, @NonNull AttributeRef attributeRef, @NonNull AgreementRef agreementRef) {
        var command = bffCommand(requestFactory.revokeVerifiedAttributeCommand(agreementRef), BffRevokeVerifiedAttributeCommand.class);
        executeWithPolling(restClient.revokeVerifiedAttribute(tenantRef.id(), attributeRef.id(), command.getAgreement().id()));
    }

    @Override
    public boolean supports(Channel delimiter) {
        return delimiter == Channel.BFF;
    }

    @Override
    public void attemptVerifiedAttributeExpirationUpdate(TenantRef tenantRef, AttributeRef attributeRef, OffsetDateTime expirationDate) {
        var payload = new UpdateVerifiedTenantAttributeSeed().expirationDate(expirationDate.toString());
        restClient.updateVerifiedAttribute(tenantRef.id(), attributeRef.id(), payload).withoutPolling();
    }

    @Override
    public void attemptProducerDelegationAvailability(@NonNull TenantRef tenantRef) {
        Tenant tenant = restClient.getTenant(tenantRef.id()).withoutPolling().assertStatusCode(200).get();
        var payload = requestFactory.enableProducerDelegationPayload(
                isDelegationEnabled(tenant, tenantRef, false));
        restClient.updateTenantDelegatedFeatures(payload).withoutPolling();
    }

    private static <T> T bffCommand(Object command, Class<T> type) {
        if (!type.isInstance(command)) {
            throw new IllegalArgumentException("Command must be an instance of " + type.getSimpleName());
        }
        return type.cast(command);
    }

    private static void executeWithPolling(TestChain<Void> chain) {
        chain.withPolling(PollingStrategy.UNTIL_SUCCESS).get();
    }

    @Override
    public void attemptCertifiedAttributeAssignment(@NonNull TenantRef tenantRef, @NonNull AttributeRef attributeRef) {
        var command = bffCommand(requestFactory.assignCertifiedAttributeCommand(attributeRef), BffAssignCertifiedAttributeCommand.class);
        restClient.addCertifiedAttribute(tenantRef.id(), command.getBffPayload()).withoutPolling();
    }

    @Override
    public void attemptCertifiedDiscreteAttributeAssignment(
            @NonNull TenantRef tenantRef, @NonNull AttributeRef attributeRef, int value
    ) {
        var command = bffCommand(requestFactory.assignCertifiedDiscreteAttributeCommand(attributeRef, value),
                BffAssignCertifiedDiscreteAttributeCommand.class);
        restClient.addCertifiedDiscreteAttribute(tenantRef.id(), command.getBffPayload()).withoutPolling();
    }

    @Override
    public void attemptContactEmailSaveWithHyperlinkInNotes(@NonNull TenantRef tenantRef) {
        restClient.addTenantMail(tenantRef.id(), requestFactory.contactEmailWithHyperlinkInNotes()).withoutPolling();
    }

    @Override
    public void attemptVerifiedAttributeAssignment(
            @NonNull TenantRef tenantRef, @NonNull AttributeRef attributeRef,
            @NonNull AgreementRef agreementRef, @NonNull OffsetDateTime expirationDate
    ) {
        var command = bffCommand(requestFactory.assignVerifiedAttributeCommand(attributeRef, agreementRef)
                .expirationDate(expirationDate.toString()), BffAssignVerifiedAttributeCommand.class);
        restClient.verifyVerifiedAttribute(tenantRef.id(), command.getBffPayload()).withoutPolling();
    }

    private static boolean isProducerDelegationEnabled(Tenant tenant) {
        return tenant.getFeatures().stream().anyMatch(feature -> feature.getDelegatedProducer() != null);
    }

    private static boolean isConsumerDelegationEnabled(Tenant tenant) {
        return tenant.getFeatures().stream().anyMatch(feature -> feature.getDelegatedConsumer() != null);
    }

    @Override
    public void ensureConsumerDelegationEnabled(TenantRef tenantRef) {
        Tenant tenant = restClient.getTenant(tenantRef.id()).withoutPolling().assertStatusCode(200).get();
        if (isConsumerDelegationEnabled(tenant)) return;
        executeWithPolling(restClient.updateDelegatedFeatures(new TenantDelegatedFeaturesFlagsUpdateSeed()
                .isDelegatedProducerFeatureEnabled(isProducerDelegationEnabled(tenant))
                .isDelegatedConsumerFeatureEnabled(true)));
        restClient.getTenant(tenantRef.id()).withPolling(response -> response.isSuccess()
                && isConsumerDelegationEnabled(response.as(Tenant.class))).get();
    }
}
