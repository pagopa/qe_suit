Feature: Verifica funzionalità di logout

@manual @work-item:/QA-20237
Scenario: [LOGOUT_1] Traduzione modale logout
    Given l'accesso al portale PA come ente mittente
    And la navigazione del portale in lingua inglese
    When l'ente mittente seleziona la voce "Logout"
    Then si apre la modale di conferma operazione
    And la modale è tradotta correttamente nella lingua di navigazione

@manual @work-item:/QA-20237
Scenario: [LOGOUT_2] Traduzione modale logout
    Given l'accesso al portale PA come ente mittente
    And la navigazione del portale in lingua francese
    When l'ente mittente seleziona la voce "Logout"
    Then si apre la modale di conferma operazione
    And la modale è tradotta correttamente nella lingua di navigazione

@manual @work-item:/QA-20237
Scenario: [LOGOUT_3] Traduzione modale logout
    Given l'accesso al portale PA come ente mittente
    And la navigazione del portale in lingua tedesco
    When l'ente mittente seleziona la voce "Logout"
    Then si apre la modale di conferma operazione
    And la modale è tradotta correttamente nella lingua di navigazione

@manual @work-item:/QA-20237
Scenario: [LOGOUT_4] Traduzione modale logout
    Given l'accesso al portale PA come ente mittente
    And la navigazione del portale in lingua sloveno
    When l'ente mittente seleziona la voce "Logout"
    Then si apre la modale di conferma operazione
    And la modale è tradotta correttamente nella lingua di navigazione
