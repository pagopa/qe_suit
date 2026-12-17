@tenant-contact-unavailable
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Operazioni sul contatto del tenant non ancora disponibili (feature flag OFF)

  Background:
    Given un utente autenticato con ruolo admin del tenant Comune di Pozzallo

  @work-item:QA-19839
  Scenario: [TENANT_CONTACT_01] Impostazione del contatto non ancora disponibile
    Con la funzionalità disabilitata, un amministratore non deve poter modificare
    il contatto del proprio tenant attraverso l'operazione di impostazione.
    When l'utente tenta di impostare il contatto "contatto-qa@example.com" del tenant Comune di Pozzallo
    Then il tentativo sul contatto fallisce perché l'operazione non è ancora implementata

  @work-item:QA-19839
  Scenario: [TENANT_CONTACT_02] Rimozione del contatto non ancora disponibile
    Con la funzionalità disabilitata, un amministratore non deve poter eliminare
    il contatto del proprio tenant; il test non richiede un contatto preesistente.
    When l'utente tenta di rimuovere il contatto del tenant Comune di Pozzallo
    Then il tentativo sul contatto fallisce perché l'operazione non è ancora implementata
