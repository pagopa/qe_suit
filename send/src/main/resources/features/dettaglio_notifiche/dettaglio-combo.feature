Feature: Verifica dettaglio comunicazioni bonarie

@manual @work-item:/QA-20244
Scenario: [DETTAGLIO_COMBO_1] Verifica dimensioni dot su dettaglio comunicazione bonaria
    Given l'invio di una comunicazione bonaria da parte di un ente mittente
    When il destinatario accede al dettaglio della comunicazione bonaria quando questa si trova in stato "Depositata"
    And visualizza la timeline
    Then le dimensioni del dot presente nella timeline sono coerenti con le specifiche di progetto (https://www.figma.com/design/ZFpWJMFvzFpAmCLG66nREW/Comunicazioni-Bonarie?t=D3r4lDng3HEhBVZs-0#1951210476)