package it.pagopa.interop.common.eservice.application;

import it.pagopa.interop.common.eservice.application.command.EServiceCreationCommand;
import it.pagopa.interop.common.eservice.application.command.EServiceUpdateCommand;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceArchivingFailureReason;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataCategory;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataField;
import it.pagopa.interop.common.eservice.domain.EServiceUpdateFailureReason;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.eservice.domain.SoapInterfaceUploadFailureReason;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.EServiceDescriptorRef;
import it.pagopa.interop.common.kernel.domain.EServiceRef;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import org.springframework.plugin.core.Plugin;

public interface EServiceGateway extends Plugin<Channel> {
    EService createEService(EServiceCreationCommand command);

    void tryUpdateEServiceMetadata(EServiceRef eServiceRef, EServiceUpdateCommand command);

    void updateEServiceMetadata(EServiceRef eServiceRef, EServiceUpdateCommand command);

    void shouldFailToUpdateEServiceMetadata(EServiceUpdateFailureReason reason);

    void deleteEService(EService eService);

    EService getEService(EServiceRef eServiceRef);

    void archiveEService(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays);

    void cloneEService(EServiceRef eServiceRef, EServiceDescriptorRef descriptorRef);

    void shouldFailToArchiveEService(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays, EServiceArchivingFailureReason reason);

    void shouldFailToRequestEServiceArchiving(EServiceRef eServiceRef, GracePeriodDays gracePeriodDays, EServiceArchivingFailureReason reason);

    void shouldFailToImportSOAPEService(
            String eserviceName,
            String wsdlResourcePath,
            SoapInterfaceUploadFailureReason reason
    );

    void assertEServiceNotPresentInProducerCatalog(String eserviceName);

    default void shouldRejectLastOperationForPersonalData(EServicePersonalDataField field, EServicePersonalDataCategory category) {
        throw new UnsupportedOperationException("Personal-data rejection of e-service operations is not supported on this channel");
    }

    default String tryImportEServiceWithPersonalData(TenantRef producer, EServicePersonalDataField field,
                                                     EServicePersonalDataCategory category) {
        throw new UnsupportedOperationException("Personal-data import is not supported on this channel");
    }

}
