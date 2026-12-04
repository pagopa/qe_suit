package it.pagopa.interop.suite.contract.mock;

import it.pagopa.interop.generated.openapi.clients.bff.model.AgreementsEService;

/** Reusable, directly configurable defaults for the generated AgreementsEService DTO. */
public class AgreementsEServiceMock extends AgreementsEService {

    public AgreementsEServiceMock() {
        id(MockIds.ESERVICE_ID);
        name(MockDefaults.ESERVICE_NAME);
    }
}
