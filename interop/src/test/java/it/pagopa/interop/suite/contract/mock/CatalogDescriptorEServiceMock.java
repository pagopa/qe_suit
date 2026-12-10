package it.pagopa.interop.suite.contract.mock;

import it.pagopa.interop.generated.openapi.clients.bff.model.CatalogDescriptorEService;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceMode;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceTechnology;

import java.util.ArrayList;

/** Reusable, directly configurable defaults for the generated CatalogDescriptorEService DTO. */
public class CatalogDescriptorEServiceMock extends CatalogDescriptorEService {

    public CatalogDescriptorEServiceMock() {
        id(MockIds.ESERVICE_ID);
        name(MockDefaults.ESERVICE_NAME);
        producer(new CompactOrganizationMock());
        description(MockDefaults.ESERVICE_DESCRIPTION);
        technology(EServiceTechnology.REST);
        mode(EServiceMode.DELIVER);
        riskAnalysis(new ArrayList<>());
        isMine(false);
        hasCertifiedAttributes(true);
        hasProducerKeychain(false);
        hasProducerKeychainKeys(false);
        isSignalHubEnabled(false);
        isConsumerDelegable(false);
        isClientAccessDelegable(false);
        personalData(false);
        asyncExchange(false);
    }
}
