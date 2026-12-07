package it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import it.pagopa.interop.common.delegation.application.DelegationUseCase;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.*;
import it.pagopa.interop.common.tenant.application.TenantUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DashboardDelegationSteps {
    private final TenantUseCase tenants;
    private final DelegationUseCase delegations;
    private final AuthSession session;

    @Given("i seguenti enti abilitati a ricevere deleghe di fruizione:")
    public void enableConsumerDelegation(DataTable table) {
        for (var row : table.asMaps()) {
            Tenant tenant = Tenant.fromAlias(row.get("ente"));
            session.set(tenant);
            tenants.ensureConsumerDelegationEnabled(TenantRef.of(tenant.getOrganizationId()));
        }
    }

    @Given("l'e-service {dashboardEService} delegato in fruizione da/dal {tenant} a/al {tenant} con delega attiva")
    public void consumerDelegation(EService service, Tenant delegator, Tenant delegate) {
        session.set(delegator);
        var delegation = delegations.createConsumerDelegation(TenantRef.of(delegate.getOrganizationId()), service.getRef());
        session.set(delegate);
        delegations.approveConsumerDelegation(delegation.getRef());
    }
}
