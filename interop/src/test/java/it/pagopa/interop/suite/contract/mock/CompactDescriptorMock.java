package it.pagopa.interop.suite.contract.mock;

import it.pagopa.interop.generated.openapi.clients.bff.model.CompactDescriptor;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceDescriptorState;

import java.util.ArrayList;
import java.util.List;

/** Draft descriptor summary; lifecycle data is chosen explicitly by the scenario. */
public class CompactDescriptorMock extends CompactDescriptor {

    public CompactDescriptorMock() {
        id(MockIds.DESCRIPTOR_V1_ID);
        version("1");
        state(EServiceDescriptorState.DRAFT);
        audience(new ArrayList<>(List.of(MockDefaults.AUDIENCE)));
    }
}
