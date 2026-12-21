package it.pagopa.interop.suite.contract.mock;

import it.pagopa.interop.generated.openapi.clients.bff.model.AgreementState;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactAgreement;
import it.pagopa.interop.common.kernel.domain.Tenant;

/** Reusable, directly configurable defaults for the generated CompactAgreement DTO. */
public class CompactAgreementMock extends CompactAgreement {

    public CompactAgreementMock() {
        id(MockIds.AGREEMENT_ID);
        state(AgreementState.ACTIVE);
        consumerId(Tenant.COMUNE_DI_MILANO.getOrganizationId());
    }
}
