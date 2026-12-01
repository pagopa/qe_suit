package it.pagopa.send.bff.delegation.infrastructure;

import it.pagopa.application.context.EntityStore;
import it.pagopa.send.generated.openapi.clients.mandate.model.BffSearchMandateResponse;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.send.common.delegation.application.DelegationCreationCommand;
import it.pagopa.send.common.delegation.application.DelegationGateway;
import it.pagopa.send.common.delegation.domain.Delegation;
import it.pagopa.send.common.delegation.domain.DelegationStatus;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.web.login.infrastructure.DynamicUserTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Implementazione BFF di {@link DelegationGateway}: le chiamate usano il session token dell'utente che fa l'operazione.
 * Solo questa classe (e il co-locato {@link BffDelegationMapper}) conosce i DTO OpenAPI del BFF.
 */
@Service
@RequiredArgsConstructor
public class BffDelegationGateway implements DelegationGateway {

    private static final int CREATED = 201;
    private static final int NO_CONTENT = 204;

    private final BffDelegationRestClient restClient;
    private final BffDelegationMapper mapper;
    private final DynamicUserTokenProvider tokenProvider;
    private final EntityStore entityStore;

    @Override
    public boolean hasDelegation(User delegator, User delegate) {
        return search(delegator, delegate, PollingStrategy.UNTIL_SUCCESS).isPresent();
    }

    // appena creata la delega può non essere ancora restituita: la ricerca si ripete finché non compare
    @Override
    public Delegation findDelegation(User delegator, User delegate) {
        Delegation delegation = search(delegator, delegate, response -> response.isSuccess()
                && !response.as(BffSearchMandateResponse.class).getResultsPage().isEmpty())
                .orElseThrow(() -> new IllegalStateException("Nessuna delega di " + delegator.getUsername()
                        + " tra quelle di " + delegate.getUsername()));
        entityStore.upsert(delegation);
        return delegation;
    }

    // la risposta è vuota: l'id della delega si legge poi con findDelegation
    @Override
    public void createDelegation(User delegator, User delegate, DelegationCreationCommand command) {
        restClient.create(sessionToken(delegator), mapper.toNewMandateRequest(delegate, command))
                .withoutPolling()
                .assertStatusCode(CREATED);
    }

    @Override
    public void acceptDelegation(User delegate, Delegation delegation, String verificationCode) {
        restClient.accept(sessionToken(delegate), delegation.getMandateId(), mapper.toAcceptRequest(verificationCode))
                .withoutPolling()
                .assertStatusCode(NO_CONTENT);
        entityStore.upsert(delegation.toBuilder().status(DelegationStatus.ACTIVE).build());
    }

    @Override
    public void revokeDelegation(User delegator, Delegation delegation) {
        restClient.revoke(sessionToken(delegator), delegation.getMandateId())
                .withoutPolling()
                .assertStatusCode(NO_CONTENT);
        entityStore.upsert(delegation.toBuilder().status(DelegationStatus.REVOKED).build());
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.BFF;
    }

    // deleghe attive o in attesa del delegante, tra quelle del delegato
    private Optional<Delegation> search(User delegator, User delegate, PollingStrategy strategy) {
        return restClient.searchByDelegate(
                        sessionToken(delegate),
                        mapper.toSearchRequest(delegator, List.of(DelegationStatus.ACTIVE, DelegationStatus.PENDING)))
                .withPolling(strategy)
                .get()
                .getResultsPage().stream()
                .map(mapper::toDomain)
                .findFirst();
    }

    private String sessionToken(User user) {
        return tokenProvider.requireToken(user.getUsername());
    }
}
