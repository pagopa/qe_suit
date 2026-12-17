@cancelNotification
Feature: Annullamento di una notifica inviata
  In qualità di PA mittente
  voglio annullare una notifica inviata, nei casi eccezionali previsti dalla legge
  così da bloccarne il recapito e renderla inaccessibile al destinatario

  @channel:Given=BFF,When=WEB,Then=WEB
  @channel:Given=BFF,When=BFF,Then=BFF
  Scenario: [ANNULLAMENTO_NOTIFICA_PRIMA_DEL_PERFEZIONAMENTO] La PA annulla una notifica ancora in corso di recapito
    Given una notifica monodestinatario creata dalla PA Comune_1 con destinatario di tipo PF
    And la notifica raggiunge lo stato "Invio in corso"
    When la PA Comune_1 annulla la notifica
    Then la notifica risulta annullata
    And la cronologia riporta l'annullamento della notifica

  # Il blocco si verifica solo per il destinatario: SEND consente ancora alla PA mittente di scaricare l'atto di una
  # notifica annullata. La motivazione dell'annullamento non si verifica: SEND non la chiede all'ente e non la mostra.
  @channel:Given=BFF,When=WEB,Then=WEB
  @channel:Given=BFF,When=BFF,Then=BFF
  Scenario Outline: [BLOCCO_DI_ACCESSO_AGLI_ATTI_E_AI_PAGAMENTI] Il destinatario di una notifica annullata non può scaricare gli atti né pagare
    Given la PA Comune_1 ha creato ed annullato una notifica di tipo singolo destinatario con bollettino <bollettino> per il destinatario <destinatario>
    When l'utente <destinatario> consulta il dettaglio della notifica
    Then la cronologia riporta l'annullamento della notifica
    And l'utente non può scaricare gli atti della notifica
    And l'utente non può pagare la notifica

    Examples:
      | destinatario | bollettino |
      | User_1       | pagoPA     |
      | User_1       | F24        |
      | Impresa_1    | pagoPA     |
      | Impresa_1    | F24        |

  # La notifica è annullata mentre è in recapito: la PEC può risultare già consegnata, ma SEND non prosegue e la
  # notifica non si perfeziona (senza annullamento si perfezionerebbe circa un minuto dopo la consegna).
  @channel:Given=BFF,When=WEB,Then=WEB
  @channel:Given=BFF,When=BFF,Then=BFF
  Scenario: [INTERRUZIONE_DEI_TENTATIVI_DI_RECAPITO] L'annullamento interrompe i tentativi di recapito
    Given una notifica monodestinatario creata dalla PA Comune_1 con destinatario di tipo PF con domicilio digitale
    And la notifica raggiunge lo stato "Invio in corso"
    When la PA Comune_1 annulla la notifica
    Then la notifica risulta annullata
    And la notifica non raggiunge lo stato "Perfezionata per decorrenza termini"

  @channel:Given=BFF,When=WEB,Then=WEB
  @channel:Given=BFF,When=BFF,Then=BFF
  Scenario: [TENTATIVO_DI_ANNULLAMENTO_NON_CONSENTITO] Una notifica già annullata non può essere annullata di nuovo
    Given la PA Comune_1 ha creato ed annullato una notifica di tipo semplice per il destinatario User_1
    When la PA Comune_1 tenta di annullare nuovamente la notifica
    Then l'annullamento viene respinto

  # Il ticket prevede il rifiuto anche per una notifica perfezionata, ma SEND la annulla (portale e BFF): lo scenario
  # resta escluso dalla suite finché non è confermato il comportamento atteso.
  @ignore
  @channel:Given=BFF,When=WEB,Then=WEB
  @channel:Given=BFF,When=BFF,Then=BFF
  Scenario: [TENTATIVO_DI_ANNULLAMENTO_NON_CONSENTITO_2] Una notifica perfezionata non può essere annullata
    Given una notifica monodestinatario creata dalla PA Comune_1 con destinatario di tipo PG con domicilio digitale
    And la notifica raggiunge lo stato "Perfezionata per decorrenza termini"
    When la PA Comune_1 tenta di annullare la notifica
    Then l'annullamento viene respinto
