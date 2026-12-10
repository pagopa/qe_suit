package it.pagopa.interop.suite.contract.mock;

import it.pagopa.interop.generated.openapi.clients.bff.model.Agreement;
import it.pagopa.interop.generated.openapi.clients.bff.model.AgreementState;

import java.util.ArrayList;

/** Reusable, directly configurable defaults for the generated Agreement DTO. */
public class AgreementMock extends Agreement {

    public AgreementMock() {
        id(MockIds.AGREEMENT_ID);
        producer(new CompactOrganizationMock());
        consumer(new TenantMock());
        state(AgreementState.ACTIVE);
        verifiedAttributes(new ArrayList<>());
        certifiedAttributes(new ArrayList<>());
        certifiedDiscreteAttributes(new ArrayList<>());
        declaredAttributes(new ArrayList<>());
        suspendedByConsumer(false);
        suspendedByProducer(false);
        suspendedByPlatform(false);
        isContractPresent(false);
        consumerDocuments(new ArrayList<>());
        createdAt("2026-10-02T10:00:00Z");
        updatedAt("2026-12-01T11:00:00Z");
        isDocumentReady(false);
    }
}
