package it.pagopa.send.bff.delegation.infrastructure;

import it.pagopa.send.common.delegation.application.DelegationCreationCommand;
import it.pagopa.send.common.delegation.domain.DelegationStatus;
import it.pagopa.send.common.delegation.infrastructure.factory.DelegationRequestFactory;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.generated.openapi.clients.mandate.model.BffAcceptRequest;
import it.pagopa.send.generated.openapi.clients.mandate.model.BffNewMandateRequest;
import it.pagopa.send.generated.openapi.clients.mandate.model.BffSearchMandateRequest;
import it.pagopa.send.generated.openapi.clients.mandate.model.BffUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Payload validi per le API delle deleghe del BFF, punto di partenza delle mutazioni dei contract test. Riusa i dati
 * di default di {@link DelegationRequestFactory} (stesso codice di verifica per creazione e accettazione) e le
 * conversioni di {@link BffDelegationMapper}.
 */
@Component
@RequiredArgsConstructor
public class BffMandateRequestFactory {

    private final DelegationRequestFactory delegationRequestFactory;
    private final BffDelegationMapper mapper;

    public BffNewMandateRequest creationRequest(User delegate) {
        return mapper.toNewMandateRequest(delegate, delegationRequestFactory.defaultCreation());
    }

    public BffAcceptRequest acceptRequest() {
        DelegationCreationCommand command = delegationRequestFactory.defaultCreation();
        return mapper.toAcceptRequest(command.verificationCode()).groups(new ArrayList<>());
    }

    public BffUpdateRequest updateRequest() {
        return new BffUpdateRequest().groups(new ArrayList<>());
    }

    public BffSearchMandateRequest searchRequest(User delegator) {
        return mapper.toSearchRequest(delegator, List.of(DelegationStatus.ACTIVE, DelegationStatus.PENDING));
    }
}
