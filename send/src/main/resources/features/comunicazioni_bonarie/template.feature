Feature: Verifica template comunicazioni bonarie

@manual @work-item:QA-20205
Scenario: [TEMPLATE_COMBO_1] Verifica titolo allegato su MAIL
    Given l'invio di una comunicazione bonaria da parte di un ente mittente, la cui campagna prevede l'invio della mail
    And aver specificato nella richiesta un allegato e il suo titolo nel campo “title“
    When il destinatario della comunicazione apre la mail ricevuta e visualizza il titolo dell'allegato presente nella mail
    Then l'allegato riporta il valore del campo "title" specificato in fase di inserimento richiesta

@manual @work-item:QA-20205
Scenario: [TEMPLATE_COMBO_2] Verifica titolo allegato su PEC
    Given l'invio di una comunicazione bonaria da parte di un ente mittente, la cui campagna prevede l'invio della pec
    And aver specificato nella richiesta un allegato e il suo titolo nel campo “title“
    When il destinatario della comunicazione apre la mail ricevuta e visualizza il titolo dell'allegato presente nella mail
    Then l'allegato riporta il valore del campo "title" specificato in fase di inserimento richiesta

