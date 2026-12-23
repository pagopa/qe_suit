package it.pagopa.interop.common.eservice.application;

import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptor;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.Delegation;
import it.pagopa.interop.common.kernel.domain.Tenant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static it.pagopa.interop.common.eservice.domain.EServiceDescriptorState.*;

@Service
@RequiredArgsConstructor
public class EServiceArchivingUseCase {
    private final EServiceUseCase services;
    private final EServiceDescriptorUseCase descriptors;
    private final AuthSession session;

    public void archiveEntireEService(EService eService) {
        List<EServiceDescriptor> current = eService.getDescriptors().stream()
                .map(descriptor -> descriptors.getDescriptor(eService, descriptor))
                .toList();
        if (current.isEmpty()) {
            throw new IllegalStateException("Cannot archive an e-service without descriptors: " + eService.getId());
        }
        // Reject inactive versions rather than silently deleting them as a side effect of this setup.
        current.forEach(descriptor -> archivingState(descriptor.getState()));
        EServiceDescriptor latest = current.stream()
                .max(java.util.Comparator.comparingInt(descriptor -> Integer.parseInt(descriptor.getVersion())))
                .orElseThrow();
        if (latest.getState() != PUBLISHED && latest.getState() != SUSPENDED) {
            throw new IllegalStateException(
                    "Whole e-service archiving requires the latest version to be PUBLISHED or SUSPENDED, but was "
                            + latest.getState());
        }

        Delegation delegation = latest.getDelegation();
        if (delegation == null) {
            services.archiveEService(eService, GracePeriodDays.NUMBER_60);
        } else {
            archiveDelegatedEService(eService, delegation);
        }
        for (EServiceDescriptor descriptor : current) {
            EServiceDescriptorState expected = archivingState(descriptor.getState());
            EServiceDescriptor actual = descriptors.awaitState(eService, descriptor, expected);
            if (actual.getState() != expected) {
                throw new IllegalStateException("Expected descriptor " + descriptor.getId()
                        + " in state " + expected + " but was " + actual.getState());
            }
        }
    }

    public void requestEntireEServiceArchiving(EService eService) {
        services.requestEServiceArchiving(eService, GracePeriodDays.NUMBER_60);
    }

    private void archiveDelegatedEService(EService eService, Delegation delegation) {
        Tenant delegate = Tenant.fromOrganizationId(delegation.getDelegate().getId());
        Tenant delegator = Tenant.fromOrganizationId(delegation.getDelegator().getId());
        // The descriptor is freshly read from the owner perspective. Keep the original
        // session for the subsequent descriptor checks, including on failure.
        try (var ignored = session.snapshot()) {
            session.set(delegate);
            services.submitDelegatedEServiceArchiving(eService, GracePeriodDays.NUMBER_60);
            session.set(delegator);
            services.approveDelegatedEServiceArchiving(eService);
        }
    }

    private static EServiceDescriptorState archivingState(EServiceDescriptorState state) {
        return switch (state) {
            case PUBLISHED, DEPRECATED -> ARCHIVING;
            case SUSPENDED -> ARCHIVING_SUSPENDED;
            case ARCHIVING, ARCHIVING_SUSPENDED, ARCHIVED -> state;
            default -> throw new IllegalStateException(
                    "Whole e-service archiving setup requires published versions; unsupported state " + state);
        };
    }
}
