package it.pagopa.interop.suite.contract.mock;

import it.pagopa.interop.generated.openapi.clients.bff.model.CompactOrganization;
import it.pagopa.interop.generated.openapi.clients.bff.model.TenantKind;
import it.pagopa.interop.common.kernel.domain.Tenant;

/** Reusable, directly configurable defaults for the generated CompactOrganization DTO. */
public class CompactOrganizationMock extends CompactOrganization {

    public CompactOrganizationMock() {
        id(Tenant.PAGO_PA.getOrganizationId());
        name("PagoPA");
        kind(TenantKind.GSP);
    }
}
