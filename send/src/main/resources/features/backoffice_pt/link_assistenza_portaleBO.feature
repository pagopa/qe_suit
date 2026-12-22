Feature: Redirect portale Assistenza partendo da portale BO-PT
  Come utente di tipo partner tecnologico voglio accedere al portale Assistenza 
  partendo dal portale BackOffice PT, tramite apposito link

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_01] Verifica raggiungibilità portale Assistenza con utente PT con ruolo Admin
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Admin
    When si clicca sul link "Assistenza" presente nell'header del portale BO sulla destra della pagina
    Then la pagina "Assistenza" si visualizza correttamente
    And si viene reindirizzati al link "https://uat.selfcare.pagopa.it/assistenza?productId=prod-pn-env"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_02] Verifica corretta traduzione pagina Assistenza con utente PT con ruolo Admin
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Admin
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si seleziona una lingua straniera "Inglese" dal footer 
    Then la pagina "Assistenza" si visualizza tradotta correttamente in lingua inglese
    When si seleziona una lingua straniera "Francese" dal footer 
    Then la pagina "Assistenza" si visualizza tradotta correttamente in lingua francese
    When si seleziona una lingua straniera "Tedesco" dal footer 
    Then la pagina "Assistenza" si visualizza tradotta correttamente in lingua tedesca
    When si seleziona una lingua straniera "Sloveno" dal footer 
    Then la pagina "Assistenza" si visualizza tradotta correttamente in lingua slovena

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_03] Verifica link Privacy Policy Assistenza raggiunigibile con utente PT con ruolo Admin
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Admin
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si clicca sul link "Privacy Policy Assistenza" presente nella pagina di Assistenza
    Then la pagina "Privacy Policy Assistenza" si visualizza correttamente
    And si viene reindirizzati al link "https://www.pagopa.it/it/privacy-policy-assistenza/"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_04] Verifica funzione Esci da portale Assistenza con utente PT con ruolo Admin
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Admin
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si clicca sul pulsante "Esci" presente nell'header della pagina di Assistenza sulla destra della pagina
    Then si viene reindirizzati alla pagina di login del portale selfcare
    And si viene reindirizzati al link "https://uat.oneid.pagopa.it/login"

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_05] Verifica funzione Indietro da portale Assistenza con utente PT con ruolo Admin
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Admin
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si clicca sul pulsante "Indietro" presente nella pagina di Assistenza
    Then si viene reindirizzati al portale BO-PT al link "https://partner.env.notifichedigitali.it/enti"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_06] Verifica reindirizzamento portale Zendesk con utente PT con ruolo Admin
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Admin
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si inserisce un indirizzo email corretto nel campo "Indirzzo Email" e "Conferma Indirizzo Email" e si clicca sul pulsante "Avanti"
    Then la pagina di apertura ticket zendesk si visualizza correttamente in un altro tab del browser
    And si viene reindirizzati al link "https://selfcare.assistenza.pagopa.it/hc/it/requests/new?product=prod-pn-env"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_07] Verifica apertura ticket tramite portale zendesk con utente PT con ruolo Admin
    Given la pagina "zendesk" è visualizzata correttamente dall'utente PT
    When si compilano tutti i campi obbligatori e si clicca sul pulsante "Invia"
    Then il ticket viene creato correttamente

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_08] Verifica messaggio errore su campo indirizzo email non corretto con utente PT con ruolo Admin
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Admin
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si inserisce un indirizzo email non corretto nel campo "Indirzzo Email"
    Then si visualizza un messaggio di errore in corrispondenza del campo "Indirizzo Email" relativo all'indirizzo email inserito
    And Il pulsante "Avanti" risulta disabilitato

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_09] Verifica messaggio errore su campo conferma indirizzo email non corretto con utente PT con ruolo Admin
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Admin
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si inserisce un indirizzo email differente nel campo "Conferma Indirizzo Email" rispetto al campo "Indirzzo Email"
    Then si visualizza un messaggio di errore in corrispondenza del campo "Conferma Indirizzo Email" relativo all'indirizzo email inserito
	And Il pulsante "Avanti" risulta disabilitato

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_10] Verifica pulsante "Avanti" disabilitato se i campi sono vuoti con utente PT con ruolo Admin
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Admin
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When non si inserisce un indirizzo email nel campo "Indirzzo Email" e nel campo "Conferma Indirizzo Email"
    Then Il pulsante "Avanti" risulta disabilitato

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_11] Verifica raggiungibilità portale Assistenza con utente PT con ruolo Operator
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Operator
    When si clicca sul link "Assistenza" presente nell'header del portale BO sulla destra della pagina
    Then la pagina "Assistenza" si visualizza correttamente
    And si viene reindirizzati al link "https://uat.selfcare.pagopa.it/assistenza?productId=prod-pn-env"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_12] Verifica corretta traduzione pagina Assistenza con utente PT con ruolo Operator
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Operator
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si seleziona una lingua straniera "Inglese" dal footer 
    Then la pagina "Assistenza" si visualizza tradotta correttamente in lingua inglese
    When si seleziona una lingua straniera "Francese" dal footer 
    Then la pagina "Assistenza" si visualizza tradotta correttamente in lingua francese
    When si seleziona una lingua straniera "Tedesco" dal footer 
    Then la pagina "Assistenza" si visualizza tradotta correttamente in lingua tedesca
    When si seleziona una lingua straniera "Sloveno" dal footer 
    Then la pagina "Assistenza" si visualizza tradotta correttamente in lingua slovena

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_13] Verifica link Privacy Policy Assistenza raggiunigibile con utente PT con ruolo Operator
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Operator
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si clicca sul link "Privacy Policy Assistenza" presente nella pagina di Assistenza
    Then la pagina "Privacy Policy Assistenza" si visualizza correttamente
    And si viene reindirizzati al link "https://www.pagopa.it/it/privacy-policy-assistenza/"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_14] Verifica funzione Esci da portale Assistenza con utente PT con ruolo Operator
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Operator
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si clicca sul pulsante "Esci" presente nell'header della pagina di Assistenza sulla destra della pagina
    Then si viene reindirizzati alla pagina di login del portale selfcare
    And si viene reindirizzati al link "https://uat.oneid.pagopa.it/login"

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_15] Verifica funzione Indietro da portale Assistenza con utente PT con ruolo Operator
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Operator
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si clicca sul pulsante "Indietro" presente nella pagina di Assistenza
    Then si viene reindirizzati al portale BO-PT al link "https://partner.env.notifichedigitali.it/enti"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_16] Verifica reindirizzamento portale Zendesk con utente PT con ruolo Operator
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Operator
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si inserisce un indirizzo email corretto nel campo "Indirzzo Email" e "Conferma Indirizzo Email" e si clicca sul pulsante "Avanti"
    Then la pagina di apertura ticket zendesk si visualizza correttamente in un altro tab del browser
    And si viene reindirizzati al link "https://selfcare.assistenza.pagopa.it/hc/it/requests/new?product=prod-pn-env"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_17] Verifica apertura ticket tramite portale zendesk con utente PT con ruolo Operator
    Given la pagina "zendesk" è visualizzata correttamente dall'utente PT
    When si compilano tutti i campi obbligatori e si clicca sul pulsante "Invia"
    Then il ticket viene creato correttamente

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_18] Verifica messaggio errore su campo indirizzo email non corretto con utente PT con ruolo Operator
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Operator
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si inserisce un indirizzo email non corretto nel campo "Indirzzo Email"
    Then si visualizza un messaggio di errore in corrispondenza del campo "Indirizzo Email" relativo all'indirizzo email inserito
    And Il pulsante "Avanti" risulta disabilitato

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_19] Verifica messaggio errore su campo conferma indirizzo email non corretto con utente PT con ruolo Operator
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Operator
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When si inserisce un indirizzo email differente nel campo "Conferma Indirizzo Email" rispetto al campo "Indirzzo Email"
    Then si visualizza un messaggio di errore in corrispondenza del campo "Conferma Indirizzo Email" relativo all'indirizzo email inserito
	And Il pulsante "Avanti" risulta disabilitato

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_20] Verifica pulsante "Avanti" disabilitato se i campi sono vuoti con utente PT con ruolo Operator
    Given l'accesso al portale SEND BO da parte dell'utente PT con ruolo Operator
    And la pagina "Assistenza" è visualizzata correttamente dall'utente PT
    When non si inserisce un indirizzo email nel campo "Indirzzo Email" e nel campo "Conferma Indirizzo Email"
    Then Il pulsante "Avanti" risulta disabilitato

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_21] NRT - Verifica raggiungibilità portale Assistenza con utente PA
    Given l'accesso al portale SEND PA da parte dell'utente PA
    When si clicca sul link "Assistenza" presente nell'header del portale PA sulla destra della pagina
    Then la pagina "Assistenza" si visualizza correttamente
    And si viene reindirizzati al link "https://uat.selfcare.pagopa.it/assistenza?productId=prod-pn-env"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_22] NRT - Verifica raggiungibilità portale Assistenza con utente PF
    Given l'accesso al portale SEND PA da parte dell'utente PF
    When si clicca sul link "Assistenza" presente nell'header del portale PF sulla destra della pagina
    Then la pagina "Assistenza" si visualizza correttamente
    And si viene reindirizzati al link "https://cittadini.env.notifichedigitali.it/assistenza"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20169
Scenario: [BACKOFFICE_PT_LINK_ASSISTENZA_23] NRT - Verifica raggiungibilità portale Assistenza con utente PG
    Given l'accesso al portale SEND PA da parte dell'utente PG
    When si clicca sul link "Assistenza" presente nell'header del portale PG sulla destra della pagina
    Then la pagina "Assistenza" si visualizza correttamente
    And si viene reindirizzati al link "https://imprese.uat.notifichedigitali.it/assistenza"
    And la pagina risulta correttamente navigabile
    