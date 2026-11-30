@error-copy
@channel:Given=BFF,When=BFF,Then=BFF
@channel:Given=BFF:en,When=BFF:en,Then=BFF:en
Feature: Messaggi di errore durante la gestione delle deleghe in erogazione e in fruizione

  Come amministratore di un ente delegante o delegato
  Voglio sapere perché la proposta, l'approvazione, la revoca o il rifiuto di una delega non sono consentiti
  Per scegliere un ente ammesso, verificare lo stato della delega o correggere la motivazione del rifiuto.

  Background:
    Given i seguenti e-service pubblicati:
      | alias | erogatore        |
      | ES-1  | Comune di Milano |
    And un admin appartenente all'erogatore Comune di Milano

  # Endpoint: POST /consumer/delegations/:delegationId/reject
  Scenario: [ERROR_200] - Impossibilità di rifiutare una delega in fruizione già attiva
  Data una delega in fruizione già approvata dal delegato
  Quando il delegato tenta di rifiutarla con una motivazione valida
  Allora il sistema rifiuta l'operazione e segnala che la delega non è più in attesa di approvazione.

    Given l'e-service è delegato in fruizione dal Comune di Milano al Comune di Pozzallo con una delega in stato ACTIVE
    And un admin appartenente al delegato Comune di Pozzallo
    When l'utente tenta di rifiutare la delega in fruizione
    Then il messaggio di errore corrisponde al caso "DELEGATION_INCORRECT_STATE__POST_CONSUMER_DELEGATIONS_DELEGATION_ID_REJECT"

  # Endpoint: POST /producers/delegations/:delegationId/reject
  Scenario: [ERROR_201] - Impossibilità di rifiutare una delega in erogazione già attiva
  Data una delega in erogazione già approvata dal delegato
  Quando il delegato tenta di rifiutarla con una motivazione valida
  Allora il sistema rifiuta l'operazione e segnala che la delega non è più in attesa di approvazione.

    Given i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente               |
      | Comune di Pozzallo |
    And l'e-service "ES-1" delegato in erogazione dal Comune di Milano al Comune di Pozzallo con delega attiva
    And un admin appartenente al delegato Comune di Pozzallo
    When l'utente tenta di rifiutare la delega in erogazione
    Then il messaggio di errore corrisponde al caso "DELEGATION_INCORRECT_STATE__POST_PRODUCERS_DELEGATIONS_DELEGATION_ID_REJECT"

  # Endpoint: POST /producers/delegations
  Scenario: [ERROR_004] - Impossibilità di proporre una delega in erogazione a un ente non pubblico
  Dato un e-service pubblicato dall'erogatore
  Quando l'erogatore tenta di conferire a un ente non pubblico una delega in erogazione per l'e-service
  Allora il sistema rifiuta la proposta e segnala che l'ente scelto non può ricevere la delega.

    When il Comune di Milano tenta di proporre la delega in erogazione a Sogecap per l'e-service
    Then il messaggio di errore corrisponde al caso "DELEGATION_DELEGATION_NOT_ALLOWED_FOR_TENANT__POST_PRODUCERS_DELEGATIONS"

  # Endpoint: POST /producers/delegations
  Scenario: [ERROR_208] - Impossibilità di proporre una delega in erogazione a un ente non disponibile a riceverla
  Dato un e-service pubblicato e un ente pubblico non disponibile a ricevere deleghe di erogazione
  Quando l'erogatore tenta di conferire a tale ente una delega in erogazione per l'e-service
  Allora il sistema rifiuta la proposta e invita a scegliere un altro ente.

    # Binding di setup mancante: garantire la disponibilità disabilitata, senza assumere lo stato iniziale dell'ente.
    Given il Comune di Pozzallo non è disponibile a ricevere deleghe di erogazione
    And un admin appartenente all'erogatore Comune di Milano
    When il Comune di Milano tenta di proporre la delega in erogazione a Comune di Pozzallo per l'e-service
    Then il messaggio di errore corrisponde al caso "DELEGATION_TENANT_NOT_ALLOWED_TO_DELEGATION__POST_PRODUCERS_DELEGATIONS"

  # Endpoint: POST /producers/delegations/:delegationId/approve
  Scenario: [ERROR_005] - Impossibilità di approvare una delega in erogazione già attiva
  Dato un e-service dell'erogatore con una delega in erogazione a un ente delegato già approvata
  Quando il delegato tenta di approvare nuovamente la delega
  Allora il sistema rifiuta l'approvazione e segnala che lo stato della delega non consente l'operazione.

    Given i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente               |
      | Comune di Pozzallo |
    And l'e-service "ES-1" delegato in erogazione dal Comune di Milano al Comune di Pozzallo con delega attiva
    And un admin appartenente al delegato Comune di Pozzallo
    When l'utente tenta di approvare la delega in erogazione
    Then il messaggio di errore corrisponde al caso "DELEGATION_INCORRECT_STATE__POST_PRODUCERS_DELEGATIONS_DELEGATION_ID_APPROVE"

  # Endpoint: DELETE /producers/delegations/:delegationId
  Scenario: [ERROR_006] - Impossibilità di revocare una delega in erogazione già revocata
  Dato un e-service con una delega in erogazione già revocata
  Quando il delegante tenta di revocare nuovamente la delega
  Allora il sistema rifiuta la revoca e segnala che lo stato della delega non consente l'operazione.

    Given i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente               |
      | Comune di Pozzallo |
    And l'e-service "ES-1" delegato in erogazione dal Comune di Milano al Comune di Pozzallo con delega revocata
    And un admin appartenente all'erogatore Comune di Milano
    When l'utente tenta di revocare la delega in erogazione
    Then il messaggio di errore corrisponde al caso "DELEGATION_INCORRECT_STATE__DELETE_PRODUCERS_DELEGATIONS_DELEGATION_ID"

  # Endpoint: POST /consumers/delegations
  Scenario: [ERROR_007] - Impossibilità di proporre una delega in fruizione a un ente non pubblico
  Dato un e-service pubblicato dall'erogatore
  Quando il fruitore tenta di conferire a un ente non pubblico una delega in fruizione per l'e-service
  Allora il sistema rifiuta la proposta e segnala che l'ente scelto non può ricevere la delega.

    Given un admin appartenente al fruitore PagoPA
    When PagoPA tenta di proporre la delega in fruizione a Sogecap per l'e-service
    Then il messaggio di errore corrisponde al caso "DELEGATION_DELEGATION_NOT_ALLOWED_FOR_TENANT__POST_CONSUMERS_DELEGATIONS"

  # Endpoint: POST /consumers/delegations
  Scenario: [ERROR_209] - Impossibilità di proporre una delega in fruizione a un ente non disponibile a riceverla
  Dato un e-service pubblicato e un ente pubblico non disponibile a ricevere deleghe di fruizione
  Quando il fruitore tenta di conferire a tale ente una delega in fruizione per l'e-service
  Allora il sistema rifiuta la proposta e invita a scegliere un altro ente.

    # Binding di setup mancante: garantire la disponibilità disabilitata, senza assumere lo stato iniziale dell'ente.
    Given il Comune di Pozzallo non è disponibile a ricevere deleghe di fruizione
    And un admin appartenente al fruitore PagoPA
    When PagoPA tenta di proporre la delega in fruizione a Comune di Pozzallo per l'e-service
    Then il messaggio di errore corrisponde al caso "DELEGATION_TENANT_NOT_ALLOWED_TO_DELEGATION__POST_CONSUMERS_DELEGATIONS"

  # Endpoint: POST /consumers/delegations/:delegationId/approve
  Scenario: [ERROR_008] - Impossibilità di approvare una delega in fruizione già attiva
  Dato un e-service pubblicato dall'erogatore e una delega in fruizione dal fruitore a un ente delegato già approvata
  Quando il delegato tenta di approvare nuovamente la delega
  Allora il sistema rifiuta l'approvazione e segnala che lo stato della delega non consente l'operazione.

    Given l'e-service è delegato in fruizione dal Comune di Milano al Comune di Pozzallo con una delega in stato ACTIVE
    And un admin appartenente al delegato Comune di Pozzallo
    When l'utente tenta di approvare la delega in fruizione
    Then il messaggio di errore corrisponde al caso "DELEGATION_INCORRECT_STATE__POST_CONSUMERS_DELEGATIONS_DELEGATION_ID_APPROVE"

  # Endpoint: DELETE /consumers/delegations/:delegationId
  Scenario: [ERROR_009] - Impossibilità di revocare una delega in fruizione già revocata
  Dato un e-service pubblicato e una delega in fruizione già revocata
  Quando il delegante tenta di revocare nuovamente la delega
  Allora il sistema rifiuta la revoca e segnala che lo stato della delega non consente l'operazione.

    Given l'e-service è delegato in fruizione da Comune di Milano al Comune di Pozzallo con una delega in stato ACTIVE
    And la delega in fruizione viene revocata da Comune di Milano
    And un admin appartenente al fruitore Comune di Milano
    When l'utente tenta di revocare la delega in fruizione
    Then il messaggio di errore corrisponde al caso "DELEGATION_INCORRECT_STATE__DELETE_CONSUMERS_DELEGATIONS_DELEGATION_ID"

  # Endpoint: POST /producers/delegations/:delegationId/reject
  Scenario: [ERROR_010] - Rifiuto di una delega in erogazione con un link nella motivazione
  Dato un e-service dell'erogatore con una delega in erogazione a un ente delegato in attesa di accettazione
  Quando il delegato tenta di rifiutare la delega inserendo un collegamento nella motivazione
  Allora il sistema rifiuta l'operazione e invita il delegato a rimuovere il collegamento dalla motivazione.

    Given i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente               |
      | Comune di Pozzallo |
    And l'e-service "ES-1" delegato in erogazione dal Comune di Milano al Comune di Pozzallo con delega in attesa di accettazione
    And un admin appartenente al delegato Comune di Pozzallo
    When l'utente tenta di rifiutare la delega in erogazione inserendo la motivazione "Rifiuto https://example.org"
    Then il messaggio di errore corrisponde al caso "DELEGATION_HYPERLINK_DETECTION_ERROR__POST_PRODUCERS_DELEGATIONS_DELEGATION_ID_REJECT"

  # Endpoint: POST /consumers/delegations/:delegationId/reject
  Scenario: [ERROR_011] - Rifiuto di una delega in fruizione con un link nella motivazione
  Dato un e-service pubblicato dall'erogatore e una delega in fruizione dal fruitore a un ente delegato in attesa di accettazione
  Quando il delegato tenta di rifiutare la delega inserendo un collegamento nella motivazione
  Allora il sistema rifiuta l'operazione e invita il delegato a rimuovere il collegamento dalla motivazione.

    Given l'e-service è delegato in fruizione da Comune di Milano al Comune di Pozzallo con una delega in stato WAITING_FOR_APPROVAL
    And un admin appartenente al delegato Comune di Pozzallo
    When l'utente tenta di rifiutare la delega in fruizione inserendo la motivazione "Rifiuto https://example.org"
    Then il messaggio di errore corrisponde al caso "DELEGATION_HYPERLINK_DETECTION_ERROR__POST_CONSUMERS_DELEGATIONS_DELEGATION_ID_REJECT"
