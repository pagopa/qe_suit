package it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.common.agreement.domain.*;
import it.pagopa.interop.common.eservice.application.*;
import it.pagopa.interop.common.eservice.domain.*;
import it.pagopa.interop.common.eservice.infrastructure.cucumber.dto.SelectedEServiceDescriptor;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.*;
import it.pagopa.interop.common.producer_dashboard.application.DashboardFixtureUseCase;
import it.pagopa.interop.common.producer_dashboard.domain.TimeWindow;
import it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.dto.mapper.*;
import it.pagopa.interop.common.purpose.domain.Purpose;
import lombok.RequiredArgsConstructor;
import java.time.Instant;

@RequiredArgsConstructor
public class DashboardSetupSteps {
    private final DashboardFixtureUseCase fixtures;
    private final DashboardFixtureEvidence evidence;
    private final EntityStore entities;
    private final AuthSession session;
    private final EServiceDescriptorUseCase descriptors;
    private final EServiceDescriptorLifecycleUseCase lifecycle;

    @Given("le seguenti richieste di fruizione predisposte:")
    public void agreements(DataTable table) {
        for (var row : table.asMaps()) {
            EService service = entities.getByAliasOrThrow(row.get("e-service"), EService.class);
            var descriptor = service.getDescriptorOrThrow(Integer.parseInt(row.get("versione")));
            var result = fixtures.agreement(service, descriptor, Tenant.fromAlias(row.get("fruitore")), DashboardExpectationMapper.agreementState(row.get("stato")));
            entities.upsert(row.get("alias"), result.agreement());
            if (result.submission() != null) evidence.submitted(result.agreement().getId(), result.submission());
        }
    }

    @Given("le seguenti finalità predisposte:")
    public void purposes(DataTable table) {
        for (var row : table.asMaps()) {
            Agreement agreement = entities.getByAliasOrThrow(row.get("fruizione"), Agreement.class);
            EService service = entities.getByIdOrThrow(agreement.getEserviceId(), EService.class);
            Instant from = Instant.now();
            var purpose = fixtures.purpose(service, agreement, Integer.parseInt(row.get("chiamate giornaliere")), DashboardCriteriaMapper.purposeState(row.get("stato")));
            evidence.initialPurposeVersionCreated(purpose.getId(), new TimeWindow(from.minusSeconds(1), Instant.now().plusSeconds(1)));
            entities.upsert(row.get("alias"), purpose);
        }
    }

    @Given("{eServiceDescriptorByVersionAndAlias} del/di {tenant} pubblicata con le seguenti soglie:")
    public void publishVersion(SelectedEServiceDescriptor selected, Tenant producer, DataTable table) {
        var rows = table.asMaps();
        if (rows.size() != 1) throw new IllegalArgumentException("Exactly one quota configuration expected");
        var row = rows.get(0);
        session.set(producer);
        EService service = selected.getEService();
        var descriptor = descriptors.getOrCreateDescriptor(service, selected.getVersion());
        var command = descriptors.getUpdateEServiceDescriptorCommand(Integer.parseInt(row.get("chiamate giornaliere per fruitore")), Integer.parseInt(row.get("chiamate giornaliere totali")));
        if (row.containsKey("approvazione richieste di fruizione")) command.agreementApprovalPolicy(switch (row.get("approvazione richieste di fruizione")) {
            case "manuale" -> AgreementApprovalPolicy.MANUAL;
            case "automatica" -> AgreementApprovalPolicy.AUTOMATIC;
            default -> throw new IllegalArgumentException("Unknown approval policy");
        });
        lifecycle.bringToState(service, descriptor, EServiceDescriptorState.PUBLISHED, command);
    }

    @Given("la richiesta di fruizione {dashboardAgreement} sospesa")
    public void suspend(Agreement agreement) { fixtures.suspend(agreement); }

    @Given("la richiesta di fruizione {dashboardAgreement} aggiornata alla versione {int} dell'e-service {dashboardEService}")
    public void upgrade(Agreement agreement, int version, EService service) {
        fixtures.upgrade(agreement, service.getDescriptorOrThrow(version));
        evidence.upgraded(agreement.getId(), Instant.now());
    }

    @Given("la richiesta di cambio stima della finalità {dashboardPurpose} a {int} chiamate giornaliere in attesa di approvazione")
    public void quotaChange(Purpose purpose, int calls) { fixtures.quotaChange(purpose, calls); }

    @Given("la versione approvata della finalità {dashboardPurpose} sospesa mantenendo il cambio stima in attesa")
    public void suspendApproved(Purpose purpose) { fixtures.suspendApproved(purpose); }

    @Given("la finalità {dashboardPurpose} ancora attiva")
    public void remainsActive(Purpose purpose) { fixtures.remainsActive(purpose); }
}
