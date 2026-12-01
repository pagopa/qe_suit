@cancelNotification
@channel:Given=BFF,When=WEB,Then=WEB
Feature: Annullamento di una notifica inviata
  In qualità di PA mittente
  voglio annullare una notifica inviata, nei casi eccezionali previsti dalla legge
  così da bloccarne il recapito e renderla inaccessibile al destinatario

  Scenario: [ANNULLAMENTO_NOTIFICA_PRIMA_DEL_PERFEZIONAMENTO] La PA annulla una notifica ancora in corso di recapito
    Given una notifica monodestinatario creata dalla PA Comune_1 con destinatario di tipo PF
    And la notifica raggiunge lo stato "Invio in corso"
    When la PA Comune_1 annulla la notifica
    Then la notifica risulta annullata
    And la cronologia riporta l'annullamento della notifica

  # Il blocco si verifica solo per il destinatario: SEND consente ancora alla PA mittente di scaricare l'atto di una
  # notifica annullata.
  Scenario: [BLOCCO_DI_ACCESSO_AGLI_ATTI_E_AI_PAGAMENTI] Il destinatario di una notifica annullata non può scaricare gli atti né pagare
    Given la PA Comune_1 ha creato ed annullato una notifica di tipo singolo destinatario con bollettino pagoPA per il destinatario User_1
    When l'utente User_1 consulta il dettaglio della notifica
    Then l'utente non può scaricare gli atti della notifica
    And l'utente non può pagare la notifica

  # Un invio già partito può ancora riportare il suo esito, ma non ne partono di nuovi e la notifica non si perfeziona.
  Scenario: [INTERRUZIONE_DEI_TENTATIVI_DI_RECAPITO] L'annullamento interrompe i tentativi di recapito
    Given una notifica monodestinatario creata dalla PA Comune_1 con destinatario di tipo PF con domicilio digitale
    And la notifica raggiunge lo stato "Invio in corso"
    When la PA Comune_1 annulla la notifica
    Then la notifica risulta annullata
    And dopo l'annullamento la cronologia non riporta nuovi tentativi di recapito

  # Una notifica già perfezionata può ancora essere annullata: il rifiuto riguarda solo quella già annullata.
  Scenario: [TENTATIVO_DI_ANNULLAMENTO_NON_CONSENTITO] Una notifica già annullata non può essere annullata di nuovo
    Given la PA Comune_1 ha creato ed annullato una notifica di tipo semplice per il destinatario User_1
    When la PA Comune_1 consulta il dettaglio della notifica
    Then la PA non può annullare nuovamente la notifica
