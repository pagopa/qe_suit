package it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.common.attribute.application.AttributeUseCase;
import it.pagopa.interop.common.attribute.domain.*;
import it.pagopa.interop.common.attribute.infrastructure.cucumber.CertifiedAttributeFixtures;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.infrastructure.cucumber.dto.SelectedEServiceDescriptor;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.*;
import it.pagopa.interop.common.tenant.application.TenantUseCase;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

@RequiredArgsConstructor
public class DashboardAttributeSteps {
    private final AttributeUseCase attributes;
    private final TenantUseCase tenants;
    private final CertifiedAttributeFixtures fixtures;
    private final EntityStore entities;
    private final AuthSession session;
    private final EServiceDescriptorUseCase descriptors;

    private Tenant issuer() {
        String alias = System.getProperty("qa.dashboard.attribute-issuer");
        // Use the same certifier as the existing certified-attribute fixtures.
        // Keep the system property as an explicit override for other environments.
        return alias == null || alias.isBlank()
                ? Tenant.COMUNE_DI_MILANO
                : Tenant.fromAlias(alias);
    }

    @Given("i seguenti attributi certificati predisposti:")
    public void certifiedAttributes(DataTable table) {
        Tenant issuer = issuer();
        session.set(issuer);
        for (var row : table.asMaps()) {
            Attribute attribute = attributes.createCertifiedAttribute(row.get("nome") + "-" + UUID.randomUUID());
            fixtures.registerCreated(attribute, TenantRef.of(issuer.getOrganizationId()));
            entities.upsert(row.get("alias"), attribute);
        }
    }

    @Given("i seguenti attributi certificati assegnati agli enti:")
    public void assignAttributes(DataTable table) {
        Tenant issuer = issuer();
        session.set(issuer);
        TenantRef issuerRef = TenantRef.of(issuer.getOrganizationId());
        for (var row : table.asMaps()) {
            var attribute = entities.getByAliasOrThrow(row.get("attributo"), Attribute.class);
            TenantRef consumer = TenantRef.of(Tenant.fromAlias(row.get("ente")).getOrganizationId());
            fixtures.requireCreated(issuerRef, attribute.getRef());
            tenants.assignCertifiedAttribute(consumer, attribute.getRef());
            fixtures.registerAssignment(issuerRef, consumer, attribute.getRef());
        }
    }

    @Given("{eServiceDescriptorByVersionAndAlias} configurata con le seguenti soglie personalizzate per attributo certificato:")
    public void thresholds(SelectedEServiceDescriptor selected, DataTable table) {
        var service = selected.getEService();
        session.set(Tenant.fromOrganizationId(UUID.fromString(service.getProducerId())));
        var descriptor = service.getDescriptorOrThrow(selected.getVersion());
        var group = Attributes.builder();
        for (var row : table.asMaps()) {
            var attribute = entities.getByAliasOrThrow(row.get("attributo"), Attribute.class);
            String raw = row.get("chiamate giornaliere per fruitore");
            group.certified(attribute.toBuilder().group(1).dailyCallsPerConsumer("non personalizzata".equals(raw) ? null : Integer.valueOf(raw)).build());
        }
        var command = descriptors.getUpdateEServiceDescriptorCommand(descriptor.getDailyCallsPerConsumer(), descriptor.getDailyCallsTotal());
        command.agreementApprovalPolicy(descriptor.getAgreementApprovalPolicy()).attributes(group.build());
        descriptors.updateDescriptor(service, descriptor, command);
    }
}
