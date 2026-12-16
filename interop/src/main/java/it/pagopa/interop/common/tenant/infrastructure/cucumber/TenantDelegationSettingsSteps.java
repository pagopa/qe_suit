package it.pagopa.interop.common.tenant.infrastructure.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.common.tenant.application.TenantUseCase;
import it.pagopa.interop.common.tenant.infrastructure.cucumber.dto.ProducerDelegationRecipient;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class TenantDelegationSettingsSteps {
    private final InteropJourney journey;
    private final TenantUseCase tenantUseCase;

    @Given("il {tenant} non è disponibile a ricevere deleghe di erogazione")
    public void disableProducerDelegationRecipient(Tenant tenant) {
        journey.ensureProducerDelegationDisabled(tenant);
    }

    @Given("il {tenant} non è disponibile a ricevere deleghe di fruizione")
    public void disableConsumerDelegationRecipient(Tenant tenant) {
        journey.ensureConsumerDelegationDisabled(tenant);
    }

    @Given("i seguenti enti abilitati a ricevere deleghe di erogazione:")
    public void enableProducerDelegationRecipients(List<ProducerDelegationRecipient> recipients) {
        var tenants = recipients.stream().map(ProducerDelegationRecipient::getTenant).toList();
        if (tenants.isEmpty() || tenants.contains(null) || tenants.stream().distinct().count() != tenants.size()) {
            throw new IllegalArgumentException("Specificare almeno un ente, senza duplicati, per ricevere deleghe");
        }
        tenants.forEach(tenant ->
                journey
                        .withProducer(tenant)
                        .ensureProducerDelegationEnabled(tenant)
        );
    }

    @When("{tenant} tenta di abilitarsi a ricevere deleghe di erogazione")
    public void attemptProducerDelegationAvailability(Tenant tenant) {
        tenantUseCase.attemptProducerDelegationAvailability(TenantRef.of(tenant.getOrganizationId()));
    }
}
