Feature: Pagamenti

  @manual @work-item:/QA-20256
  Scenario: [PAGAMENTI_1] Verifica pagamento
    Given l'invio di una notifica con bollettino PagoPA da parte dell' ente mittente Regione Autonoma Valle d'Aosta a un destinatario PF
    When il destinatario apre il dettaglio della notifica
    And procede al pagamento
    Then l'operazione va a buon fine