package it.pagopa.interop.suite.contract.mock;

import it.pagopa.interop.generated.openapi.clients.bff.model.AgreementApprovalPolicy;
import it.pagopa.interop.generated.openapi.clients.bff.model.CatalogEServiceDescriptor;
import it.pagopa.interop.generated.openapi.clients.bff.model.DescriptorAttributes;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceDescriptorState;

import java.util.ArrayList;
import java.util.List;

/** Draft descriptor detail; no publication, deprecation or archiving data is inferred. */
public class CatalogEServiceDescriptorMock extends CatalogEServiceDescriptor {

    public CatalogEServiceDescriptorMock() {
        id(MockIds.DESCRIPTOR_V1_ID);
        version("1");
        state(EServiceDescriptorState.DRAFT);
        docs(new ArrayList<>());
        attributes(new DescriptorAttributes().certified(new ArrayList<>())
                .declared(new ArrayList<>()).verified(new ArrayList<>()));
        audience(new ArrayList<>(List.of(MockDefaults.AUDIENCE)));
        voucherLifespan(60);
        dailyCallsPerConsumer(100);
        dailyCallsTotal(1000);
        agreementApprovalPolicy(AgreementApprovalPolicy.AUTOMATIC);
    }
}
