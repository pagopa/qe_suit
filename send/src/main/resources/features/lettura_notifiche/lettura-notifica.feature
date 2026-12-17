@readNotification
Feature: Lettura di una notifica da parte del destinatario
  In qualità di destinatario di una notifica, persona fisica o giuridica
  voglio accedere alla notifica ricevuta e ai suoi atti
  così da prenderne visione e disporre dell'attestazione di avvenuto accesso

  # Per SEND il destinatario accede alla notifica aprendone il dettaglio: la presa visione è registrata già
  # all'apertura, prima del download degli atti.
  @channel:Given=BFF,When=WEB,Then=WEB
  @channel:Given=BFF,When=BFF,Then=BFF
  Scenario Outline: [PRESA_VISIONE_NOTIFICA] Il destinatario che accede alla notifica la perfeziona per presa visione
    Given una notifica creata dalla PA Comune_1 di tipo AR per il destinatario <destinatario>
    And la notifica raggiunge lo stato "Invio in corso"
    When l'utente <destinatario> consulta il dettaglio della notifica
    Then l'utente <destinatario> può scaricare gli atti della notifica
    And l'utente <destinatario> può scaricare l'attestazione di avvenuto accesso della notifica
    And la PA Comune_1 vede la notifica in stato "Avvenuto accesso"
    And la cronologia della notifica riporta lo stato "Avvenuto accesso"

    Examples:
      | destinatario |
      | User_1       |
      | Impresa_1    |
