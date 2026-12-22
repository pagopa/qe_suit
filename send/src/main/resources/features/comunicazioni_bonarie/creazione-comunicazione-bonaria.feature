@bff @informal @comunicazioniBonarie @channel:Given=BFF,When=BFF,Then=BFF
Feature: Creazione di una campagna e invio di una comunicazione bonaria via API
  Verifica la creazione e la gestione di una campagna e l'invio di una comunicazione bonaria informale.

  Scenario: [COMBO_CREAZIONE_COMUNICAZIONE_BONARIA] Creazione di una comunicazione bonaria per la campagna FattOrd
    Given la PA Comune_1 predispone una nuova comunicazione bonaria con i seguenti dati:
      | subject    | Test notifica bonaria Cucumber |
      | campaignId | FattOrd                        |
    And viene aggiunto User_1 come destinatario della comunicazione bonaria con i seguenti dati:
      | email                        | complaint@simulator.amazonses.com |
      | phoneNumber                  | +390000032181                     |
      | physicalAddress_address      | Via @OK_RIS                       |
      | physicalAddress_zip          | 00133                             |
      | physicalAddress_municipality | Roma                              |
      | physicalAddress_province     | RM                                |
      | pagoPA_number                | 1                                 |
    When la comunicazione bonaria viene inviata dalla PA Comune_1

  @work-item:QA-20158
  Scenario: [PN_CAMPAIGN_E2E_CREATE_ACTIVATE_SEND] La PA usa una nuova campagna per inviare una comunicazione bonaria
    Given per la PA Comune_1 sono disponibili l'ID di un template di workflow caricato nell'ambiente e un codice della Tassonomia SEND da associare alla campagna
    When la PA Comune_1 crea una nuova campagna di test
    And la PA Comune_1 attiva la campagna appena creata
    Given la PA Comune_1 predispone una nuova comunicazione bonaria con i seguenti dati:
      | subject    | Test notifica bonaria Cucumber |
      | campaignId | FattOrd                        |
    And viene aggiunto User_1 come destinatario della comunicazione bonaria con i seguenti dati:
      | email                        | complaint@simulator.amazonses.com |
      | phoneNumber                  | +390000032181                     |
      | physicalAddress_address      | Via @OK_RIS                       |
      | physicalAddress_zip          | 00133                             |
      | physicalAddress_municipality | Roma                              |
      | physicalAddress_province     | RM                                |
      | pagoPA_number                | 1                                 |
    And la comunicazione bonaria viene inviata dalla PA Comune_1
    Then la campagna risulta in stato "IN_PROGRESS"
    And la campagna è presente nell'elenco e il dettaglio riporta i dati attesi
    And la comunicazione bonaria viene accettata per l'invio

  @work-item:QA-20158
  Scenario: [PN_CAMPAIGN_UPDATE_OPEN] La PA modifica una campagna in bozza
    Given per la PA Comune_1 è predisposta una campagna di test in stato "DRAFT"
    When la PA Comune_1 aggiorna i dati della campagna
    Then il dettaglio della campagna contiene i dati aggiornati

  @work-item:QA-20158
  Scenario: [PN_CAMPAIGN_UPDATE_OPEN] La PA chiude una campagna in bozza
    Given per la PA Comune_1 è predisposta una campagna di test in stato "DRAFT"
    When la PA Comune_1 chiude la campagna
    Then l'operazione non è consentita e viene restituito un errore

  @work-item:QA-20158
  Scenario: [PN_CAMPAIGN_CLOSE] La PA modifica una campagna in corso
    Given per la PA Comune_1 è predisposta una campagna di test in stato "IN_PROGRESS"
    When la PA Comune_1 aggiorna i dati della campagna
    Then l'operazione non è consentita e viene restituito un errore

  @work-item:QA-20158
  Scenario: [PN_CAMPAIGN_CLOSE] La PA chiude una campagna in corso
    Given per la PA Comune_1 è predisposta una campagna di test in stato "IN_PROGRESS"
    When la PA Comune_1 chiude la campagna
    Then la campagna risulta in stato "CONCLUDED"

  @work-item:QA-20158
  Scenario: [PN_CAMPAIGN_PRIVATE_DETAIL] Il servizio client recupera il dettaglio della campagna
    Given è predisposta una campagna di test per la PA Comune_1
    When il servizio client recupera il dettaglio usando l'identificativo della campagna e quello del mittente
    Then il dettaglio restituisce la campagna richiesta

  @work-item:QA-20158
  Scenario: [PN_CAMPAIGN_INTERNAL_STATISTICS] Il servizio interno consulta le statistiche della campagna
    Given per la PA Comune_1 è predisposta una campagna di test con almeno una comunicazione bonaria accettata
    When il servizio interno richiede le statistiche della campagna
    Then la risposta contiene l'identificativo della campagna e i contatori aggregati
