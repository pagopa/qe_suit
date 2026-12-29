Feature: Verifica recapiti di piattaforma

@manual @work-item:/QA-20250
Scenario: [VERIFICA_RECAPITI_1] Verifica recapiti di piattaforma
    Given l'accesso al portale cittadini
    And l'accesso alla sezione "Recapiti di piattaforma"
    When si abilita SERCQ come domicilio digitale
    And con il back del browser si torna alla pagina di attivazione del domicilio digitale
    Then si visualizzalo step di attivazione PEC
    When si clicca sul pulsante “Indietro” del wizard  
    And si tornaalla pagina iniziale in cui è possibile riattivare il SERCQ
    Then sulla tabella DynamoDB pn-userAttributes si visualizza il relativo record AB# non modificato