Feature: Verifica template di comunicazioni bonarie

@manual @work-item:/QA-20241
Scenario: [TEMPLATE_COMBO_3] Verifica forma impersonale su mail a PG
    Given l'invio di una comunicazione bonaria da parte di un ente mittente, la cui campagna prevede l'invio della mail a persone giuridiche
    And l'utilizzo della campagna "CampEMAIL"
    When il destinatario della comunicazione apre la mail ricevuta
    Then è presente la forma impersonale nelle frasi relative agli allegati
    And è presente la forma impersonale nelle frasi relative ai pagamenti 
    And è presente la forma impersonale nelle frasi relative all'assistenza
    And nella frase relativa agliallegati è presente la rafforzatura "è necessario prendere visione degli allegati"
    And non è presente il banner relativo all'appIO