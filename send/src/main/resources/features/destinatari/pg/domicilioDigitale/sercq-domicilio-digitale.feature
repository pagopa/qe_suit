@channel:Given=WEB,When=WEB,Then=WEB
Feature: Abilitazione Domicilio Digitale (SERCQ) per persone giuridiche
   In qualità di un utente di una PG
   voglio ricevere le notifiche al mio domicilio digitale
   così posso visualizzarle direttamente sulla piattaforma senza doverle scaricare

  # Escluso dalla NRT: l'impresa di Impresa_2 (LuAnSe SpA) ha una PEC personalizzata per un ente (Comune di Casali del
  # Manco), non creata da questa suite, e finché c'è il portale non permette di disattivare SERCQ per riattivarlo.
  # Da riattivare quando la PEC è tolta o lo scenario ha un'impresa dedicata
  @ignore @sercqDomicilioDigitale @removeCourtesyAddress
  Scenario: [SERCQ_PG_DOMICILIO_DIGITALE_1] Abilitazione Domicilio Digitale per SERCQ
    Given la PG Impresa_2 forza l'accesso a SelfCare tramite sessionStorage
    And se presente, viene saltata la configurazione del prodotto SEND
    Then la pagina Notifications è caricata con successo
    When naviga alla pagina Address
    Then la pagina deve caricarsi correttamente
    And se presente viene disabilitato il domicilio digitale SERCQ
    And se presente viene rimosso l'indirizzo di cortesia
    And viene abilitato il domicilio digitale SERCQ utilizzando la seguente email: "provaemail@test.it"
