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

  # Aprendo una notifica già perfezionata per decorrenza termini, lo stato passa ad "Avvenuto accesso", ma il
  # perfezionamento resta in cronologia con la sua data, che è quella legale. La data si confronta solo dopo che
  # l'accesso è stato registrato: prima il confronto non proverebbe nulla.
  @channel:Given=BFF,When=WEB,Then=WEB
  @channel:Given=BFF,When=BFF,Then=BFF
  Scenario Outline: [NOTIFICA_GIA_PERFEZIONATA] L'apertura di una notifica già perfezionata non ne cambia la data di perfezionamento
    Given una notifica monodestinatario creata dalla PA Comune_1 con destinatario di tipo <tipo> con domicilio digitale
    And la notifica raggiunge lo stato "Perfezionata per decorrenza termini"
    When la PA Comune_1 consulta la cronologia della notifica
    And l'utente <destinatario> consulta il dettaglio della notifica
    Then l'utente <destinatario> può scaricare gli atti della notifica
    And la PA Comune_1 vede la notifica in stato "Avvenuto accesso"
    And la data di perfezionamento vista dalla PA Comune_1 non è cambiata
    And l'utente <destinatario> vede la notifica perfezionata per decorrenza termini

    # il destinatario è quello a cui è inviata la notifica del tipo indicato
    Examples:
      | tipo | destinatario |
      | PF   | User_1       |
      | PG   | Impresa_1    |

  # SEND non ha un download unico del fascicolo: è l'insieme dei documenti che il destinatario scarica uno per uno. Le
  # ricevute PEC non ne fanno parte, perché sono del gestore e non attestazioni di SEND.
  @channel:Given=BFF,When=WEB,Then=WEB
  @channel:Given=BFF,When=BFF,Then=BFF
  Scenario Outline: [FASCICOLO_PROBATORIO] Il destinatario scarica tutti i documenti di una notifica perfezionata
    Given una notifica monodestinatario creata dalla PA Comune_1 con destinatario di tipo <tipo> con domicilio digitale
    And la notifica raggiunge lo stato "Perfezionata per decorrenza termini"
    When l'utente <destinatario> scarica il fascicolo della notifica
    Then il fascicolo contiene esattamente i seguenti documenti:
      | atto notificato                          |
      | avviso di avvenuta ricezione             |
      | attestazione di notifica presa in carico |
      | attestazione di notifica digitale        |
      | attestazione di avvenuto accesso         |
    And l'atto del fascicolo è identico a quello inviato dalla PA

    # il destinatario è quello a cui è inviata la notifica del tipo indicato
    Examples:
      | tipo | destinatario |
      | PF   | User_1       |
      | PG   | Impresa_1    |
