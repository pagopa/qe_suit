package it.pagopa.interop.common.producer_dashboard.application;

import it.pagopa.interop.common.agreement.application.AgreementUseCase;
import it.pagopa.interop.common.agreement.domain.*;
import it.pagopa.interop.common.eservice.domain.*;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.*;
import it.pagopa.interop.common.purpose.application.PurposeUseCase;
import it.pagopa.interop.common.purpose.domain.*;
import it.pagopa.interop.common.producer_dashboard.domain.TimeWindow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Set;
import static org.assertj.core.api.Assertions.assertThat;

@Service
@RequiredArgsConstructor
public class DashboardFixtureUseCase {
    private final AuthSession session;
    private final AgreementUseCase agreements;
    private final PurposeUseCase purposes;

    public record PreparedAgreement(Agreement agreement, TimeWindow submission) {}

    public PreparedAgreement agreement(EService service, EServiceDescriptor descriptor, Tenant consumer, AgreementState state) {
        session.set(consumer);
        Agreement result = agreements.createAgreement(service, descriptor);
        if (state == AgreementState.DRAFT) return new PreparedAgreement(result, null);
        Instant from = Instant.now();
        result = agreements.submitAgreement(result);
        result = agreements.awaitState(result, Set.of(AgreementState.PENDING, AgreementState.ACTIVE));
        TimeWindow submitted = new TimeWindow(from.minusSeconds(1), Instant.now().plusSeconds(1));
        if (state != AgreementState.PENDING && result.getState() == AgreementState.PENDING) {
            session.set(Tenant.fromOrganizationId(java.util.UUID.fromString(service.getProducerId())));
            result = agreements.activateAgreement(result);
        }
        if (state == AgreementState.SUSPENDED) {
            session.set(consumer);
            result = agreements.suspendAgreement(result, null);
        }
        result = agreements.awaitState(result, Set.of(state));
        assertThat(result.getDescriptorId()).isEqualTo(descriptor.getId());
        return new PreparedAgreement(result, submitted);
    }

    public Agreement suspend(Agreement agreement) {
        session.set(Tenant.fromOrganizationId(agreement.getConsumerId()));
        return agreements.awaitState(agreements.suspendAgreement(agreement, null), Set.of(AgreementState.SUSPENDED));
    }

    public Agreement upgrade(Agreement agreement, EServiceDescriptor target) {
        session.set(Tenant.fromOrganizationId(agreement.getConsumerId()));
        Agreement upgraded = agreements.upgradeAgreement(agreement);
        assertThat(upgraded.getDescriptorId()).isEqualTo(target.getId());
        return agreements.awaitState(upgraded, Set.of(AgreementState.ACTIVE));
    }

    public Purpose purpose(EService service, Agreement agreement, int calls, PurposeVersionState state) {
        session.set(Tenant.fromOrganizationId(agreement.getConsumerId()));
        Purpose result = purposes.createPurpose(service, command -> command.dailyCalls(calls));
        PurposeVersion draft = result.getLastDraftVersion();
        if (state == PurposeVersionState.DRAFT) return result;
        if (state == PurposeVersionState.WAITING_FOR_APPROVAL || state == PurposeVersionState.REJECTED) {
            result = purposes.askForApprovalPurpose(result, draft, null);
            if (state == PurposeVersionState.REJECTED) {
                session.set(Tenant.fromOrganizationId(agreement.getProducerId()));
                result = purposes.rejectPurpose(result, result.getLastWaitingForApprovalVersion(), "Dashboard fixture rejection");
            }
        } else {
            result = purposes.activateOrAwaitApproval(result, draft);
            if (result.getLastWaitingForApprovalVersion() != null) {
                session.set(Tenant.fromOrganizationId(agreement.getProducerId()));
                result = purposes.activatePurpose(result, result.getLastWaitingForApprovalVersion(), null);
                session.set(Tenant.fromOrganizationId(agreement.getConsumerId()));
            }
            if (state == PurposeVersionState.SUSPENDED) result = purposes.suspendPurpose(result, result.getLastActiveVersion(), null);
            if (state == PurposeVersionState.ARCHIVED) result = purposes.archivePurpose(result, result.getLastActiveVersion());
        }
        return awaitVersion(result, draft.getId(), state);
    }

    public Purpose quotaChange(Purpose purpose, int calls) {
        session.set(Tenant.fromOrganizationId(purpose.getConsumerId()));
        Purpose fresh = purposes.getPurpose(purpose);
        PurposeVersion approved = java.util.Objects.requireNonNull(fresh.getLastActiveVersion(), "Missing approved purpose version");
        Purpose updated = purposes.updatePurposeDailyCalls(fresh, calls);
        if (updated.getLastWaitingForApprovalVersion() == null && updated.getLastDraftVersion() != null) {
            updated = purposes.askForApprovalPurpose(updated, updated.getLastDraftVersion(), null);
        }
        assertThat(updated.getLastWaitingForApprovalVersion()).isNotNull();
        assertThat(updated.getLastWaitingForApprovalVersion().getDailyCalls()).isEqualTo(calls);
        assertThat(updated.getLastActiveVersion()).isNotNull();
        assertThat(updated.getLastActiveVersion().getId()).isEqualTo(approved.getId());
        assertThat(updated.getLastActiveVersion().getDailyCalls()).isEqualTo(approved.getDailyCalls());
        return updated;
    }

    public Purpose suspendApproved(Purpose purpose) {
        session.set(Tenant.fromOrganizationId(purpose.getConsumerId()));
        Purpose fresh = purposes.getPurpose(purpose);
        PurposeVersion waiting = java.util.Objects.requireNonNull(fresh.getLastWaitingForApprovalVersion());
        PurposeVersion active = java.util.Objects.requireNonNull(fresh.getLastActiveVersion());
        Purpose suspended = purposes.suspendPurpose(fresh, active, null);
        Purpose result = awaitVersion(suspended, active.getId(), PurposeVersionState.SUSPENDED);
        assertThat(result.getLastWaitingForApprovalVersion().getId()).isEqualTo(waiting.getId());
        return result;
    }

    public void remainsActive(Purpose purpose) {
        session.set(Tenant.fromOrganizationId(purpose.getConsumerId()));
        assertThat(purposes.getPurpose(purpose).getLastActiveVersion()).isNotNull();
    }

    private Purpose awaitVersion(Purpose purpose, java.util.UUID versionId, PurposeVersionState state) {
        return it.pagopa.utils.async.PollingUtils.pollUntil(() -> purposes.getPurpose(purpose), current ->
                current.findVersionById(versionId).map(v -> v.getPurposeVersionState() == state).orElse(false));
    }
}
