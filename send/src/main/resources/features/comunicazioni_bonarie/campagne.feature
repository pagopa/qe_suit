Feature: Campagne di comunicazioni bonarie

@manual @work-item:QA-20210
Scenario: [CENSIMENTO_CAMPAGNE_1] Censimento di una nuova campagna con canali
    Given l'accesso alla tabella pn-Campaigns in DynamoDB
    And il tentativo di censimento di una campagna di comunicazioni bonarie senza specificare alcun timeout per i canali
    Then l'operazione non è consentita

@manual @work-item:QA-20210
Scenario: [CENSIMENTO_CAMPAGNE_2] Censimento di una nuova campagna con canali
    Given l'accesso alla tabella pn-Campaigns in DynamoDB
    And il censimento di una campagna di comunicazioni bonarie con specifica dei timeout per i canali
    Then l'operazione è consentita

@manual @work-item:QA-20210
Scenario: [CENSIMENTO_CAMPAGNE_3] Invio di una comunicazione bonaria utilizzando una campagna con canali
    Given l'invio di una comunicazione bonaria da parte di un ente mittente utilizzando una campagna censita con specifica dei timeout per i canali
    When il workflow di recapito della comunicazione bonaria viene eseguito
    Then la comunicazione bonaria viene recapitata correttamente al destinatario