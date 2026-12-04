Feature: Modifica e-service

  @work-item:QA-19839
  @channel:Given=BFF,When=BFF,Then=BFF
  Scenario: [ESERVICE_DPIA_01] - [WORK_IN_PROGRESS] Modifica descrizione e-service così da includere dati personali
  Dato un e-service non derivato da template con un descrittore in stato di bozza,
  quando l'erogatore tenta di modificare la sua descrizione includendo dati personali,
  allora il sistema rifiuta l'operazione non permettendo il loro inserimento, restituendo un errore.
  Inoltre, si effettua una doppia verifica controllando che la descrizione dell'e-service effettivamente
  non sia cambiata rispetto a quella specificata in fase di creazione.
    Given esiste un e-service in stato DRAFT

    When si tenta la modifica della descrizione dell'e-service specificando un nome e un cognome
    Then il sistema restituisce errore
    When si tenta la modifica della descrizione dell'e-service specificando un codice fiscale
    Then il sistema restituisce errore
    When si tenta la modifica della descrizione dell'e-service specificando un indirizzo email
    Then il sistema restituisce errore
    When si tenta la modifica della descrizione dell'e-service specificando un codice iban
    Then il sistema restituisce errore
    When si tenta la modifica della descrizione dell'e-service specificando una partita iva
    Then il sistema restituisce errore
    When si tenta la modifica della descrizione dell'e-service specificando un numero di carta di credito
    Then il sistema restituisce errore
    When si tenta la modifica della descrizione dell'e-service specificando un numero di telefono
    Then il sistema restituisce errore
    When si tenta la modifica della descrizione dell'e-service specificando un numero di carta di identità elettronica
    Then il sistema restituisce errore
    When si tenta la modifica della descrizione dell'e-service specificando un numero di patente di guida
    Then il sistema restituisce errore

    And la descrizione dell'e-service è ancora nella sua forma originale