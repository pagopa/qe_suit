@channel:Given=WEB,When=WEB,Then=WEB
Feature: Login pagoPA demo

Scenario: Login pagoPA mittente
  Given la PA Comune_1 effettua l'accesso a SelfCare con autenticazione SPID
  Then la pagina Dashboard è caricata con successo
  When richiede la disconnessione dal portale
  Then la sessione risulta terminata sul portale ente mittente

Scenario: Login pagoPA destinatario persona fisica
  Given l'utente User_2 effettua l'accesso a SelfCare con autenticazione SPID
  And se presente, viene saltata la configurazione del prodotto SEND
  Then la pagina NotificationPF è caricata con successo

Scenario: Login pagoPA destinatario persona giuridica
  Given la PG Impresa_1 effettua l'accesso a SelfCare con autenticazione SPID
  And se presente, viene saltata la configurazione del prodotto SEND
  Then la pagina Notifications è caricata con successo
  When richiede la disconnessione dal portale
  Then la sessione risulta terminata sul portale imprese

@backofficePt
Scenario: Login pagoPA partner tecnologico
  Given il partner tecnologico: PT_1 effettua l'accesso a SelfCare con autenticazione SPID
  Then ha accesso alle funzionalità del BackOffice PT
  And cerca gli enti per "ente"
  When richiede la disconnessione dal portale
  Then la sessione risulta terminata sul BackOffice PT
  When il partner tecnologico: PT_1 effettua nuovamente l'accesso a SelfCare con autenticazione SPID
  Then ha accesso alle funzionalità del BackOffice PT
  And il filtro degli enti è vuoto
