package it.pagopa.interop.suite.contract.mock;

import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceDoc;

/** Reusable, directly configurable defaults for the generated EServiceDoc DTO. */
public class EServiceDocMock extends EServiceDoc {

    public EServiceDocMock() {
        id(MockIds.INTERFACE_V1_ID);
        name("openapi.yaml");
        prettyName("Specifica API");
        contentType("application/yaml");
        checksum("a".repeat(64));
    }
}
