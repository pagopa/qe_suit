package it.pagopa.interop.suite.contract.mock;

import it.pagopa.interop.generated.openapi.clients.bff.model.ExternalId;
import it.pagopa.interop.generated.openapi.clients.bff.model.Tenant;
import it.pagopa.interop.generated.openapi.clients.bff.model.TenantAttributes;

import java.util.ArrayList;

/** Reusable, directly configurable defaults for the generated Tenant DTO. */
public class TenantMock extends Tenant {

    public TenantMock() {
        var consumer = it.pagopa.interop.common.kernel.domain.Tenant.COMUNE_DI_MILANO;
        id(consumer.getOrganizationId());
        selfcareId(consumer.getSelfcareId());
        externalId(new ExternalId().origin("IPA").value("c_f205"));
        name("Comune di Milano");
        features(new ArrayList<>());
        attributes(new TenantAttributes().certified(new ArrayList<>())
                .declared(new ArrayList<>()).verified(new ArrayList<>()));
        createdAt("2026-10-01T10:00:00Z");
    }
}
