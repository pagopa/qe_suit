package it.pagopa.interop.common.tenant.infrastructure.cucumber;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.common.tenant.application.TenantUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TenantContactSteps {
    private final TenantUseCase tenantUseCase;
    private final AuthSession session;

    @When("l'utente tenta di impostare il contatto {string} del tenant {tenant}")
    public void trySetTenantContact(String address, Tenant tenant) {
        tenantUseCase.trySetTenantContact(TenantRef.of(tenant.getOrganizationId()), address);
    }

    @When("l'utente tenta di rimuovere il contatto del tenant {tenant}")
    public void tryDeleteTenantContact(Tenant tenant) {
        tenantUseCase.tryDeleteTenantContact(TenantRef.of(tenant.getOrganizationId()));
    }

    @Then("il tentativo sul contatto fallisce perché l'operazione non è ancora implementata")
    public void shouldFailBecauseContactOperationIsNotImplemented() {
        tenantUseCase.shouldFailBecauseContactOperationIsNotImplemented();
    }

    @When("l'utente tenta di salvare un contatto email dell'ente inserendo un link nelle note")
    public void attemptContactEmailSaveWithHyperlinkInNotes() {
        tenantUseCase.attemptContactEmailSaveWithHyperlinkInNotes(
                TenantRef.of(session.getTenant().getOrganizationId()));
    }
}
