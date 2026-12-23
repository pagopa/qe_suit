Feature: Verifica raggiungibilità pagina TOS e Data Privacy
    Questa feature prevede la verifica della raggiungibilità pagina TOS e Data Privacy su tutte le webapp 
    e l'accettazione dei cookie da parte dell'utente.

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_01] Verifica raggiungibilità pagina TOS post login sul portale SEND PA
    Given l'accesso al portale SEND PA da parte dell'ente mittente
    When si clicca sul link "Termini e Condizioni" presente nel footer della pagina
    Then la pagina "Termini e Condizioni" si visualizza correttamente
    And si viene reindirizzati al link "https://selfcare.uat.notifichedigitali.it/termini-di-servizio"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_02] Verifica raggiungibilità pagina Data Privacy post login sul portale SEND PA
    Given l'accesso al portale SEND PA da parte dell'ente mittente
    When si clicca sul link "Informativa Privacy" presente nel footer della pagina
    Then la pagina "Informativa Privacy" si visualizza correttamente
    And si viene reindirizzati al link "https://selfcare.uat.notifichedigitali.it/informativa-privacy"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_03] Verifica visualizzazione banner cookie post login su portale SEND PA
    Given l'accesso al portale SEND PA da parte dell'ente mittente 
    And il banner relativo ai cookie visualizzato dall'utente
    And Il banner contenente il link "informativa sul trattamento dei dati personali"
    When si clicca sul link "informativa sul trattamento dei dati personali" presente nel banner
    Then la pagina "informativa sul trattamento dei dati personali" si visualizza correttamente
    And si viene reindirizzati al link "https://selfcare.notifichedigitali.it/informativa-privacy"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_04] Verifica accettazione cookie tramite banner post login su portale SEND PA
    Given l'accesso al portale SEND PA da parte dell'ente mittente 
    And il banner relativo ai cookie è visualizzato dall'utente
    When l'utente clicca su "Accetta tutti" presente nel banner
    Then i cookie risultano correttamente accettati e il banner non è più visualizzato

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_05] Verifica raggiungibilità pagina TOS pre login sul portale SEND PF
    Given l'accesso al portale SEND PF da parte di utente privo di TOS e Data Privacy accettati
    When l'utente clicca sul link "Termini e condizioni d’uso" presente nella pagina di atterraggio
    Then la pagina "Termini e condizioni d’uso" deve essere visualizzata correttamente
    And si viene reindirizzati al link "https://cittadini.env.notifichedigitali.it/termini-di-servizio"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_06] Verifica raggiungibilità pagina Data Privacy pre login sul portale SEND PF
    Given l'accesso al portale SEND PF da parte di utente privo di TOS e Data Privacy accettati
    When l'utente clicca sul link "Informativa Privacy" presente nella pagina di atterraggio
    Then la pagina "Informativa Privacy" deve essere visualizzata correttamente
    And si viene reindirizzati al link "https://cittadini.env.notifichedigitali.it/informativa-privacy"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_07] Verifica raggiungibilità pagina TOS post login sul portale SEND PF
    Given l'accesso al portale SEND PF da parte di utente con TOS e Data Privacy accettati
    When l'utente clicca sul link "Termini e Condizioni" presente nel footer della pagina
    Then la pagina "Termini e Condizioni" deve essere visualizzata correttamente
    And si viene reindirizzati al link "https://cittadini.env.notifichedigitali.it/termini-di-servizio"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_08] Verifica raggiungibilità pagina Data Privacy post login sul portale SEND PF
    Given l'accesso al portale SEND PF da parte di utente con TOS e Data Privacy accettati
    When l'utente clicca sul link "Informativa Privacy" presente nel footer della pagina
    Then la pagina "Informativa Privacy" deve essere visualizzata correttamente
    And si viene reindirizzati al link "https://cittadini.env.notifichedigitali.it/informativa-privacy"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_09] Verifica visualizzazione banner cookie post login su portale SEND PF
    Given l'accesso al portale SEND PF da parte dell'utente con TOS e Data Privacy accettati
    And il banner relativo ai cookie visualizzato dall'utente
    And Il banner contenente il link "informativa sul trattamento dei dati personali"
    When si clicca sul link "informativa sul trattamento dei dati personali" presente nel banner
    Then la pagina "informativa sul trattamento dei dati personali" si visualizza correttamente
    And si viene reindirizzati al link "https://cittadini.notifichedigitali.it/informativa-privacy"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_10] Verifica accettazione cookie tramite banner post login su portale SEND PF
    Given l'accesso al portale SEND PF da parte dell'utente con TOS e Data Privacy accettati
    And il banner relativo ai cookie è visualizzato dall'utente
    When l'utente clicca su "Accetta tutti" presente nel banner
    Then i cookie risultano correttamente accettati e il banner non è più visualizzato

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_11] Verifica raggiungibilità pagina TOS pre login sul portale SEND PG
    Given l'accesso al portale SEND PG da parte di utente privo di TOS e Data Privacy accettati
    When l'utente clicca sul link "Termini e condizioni d’uso" presente nel footer della pagina
    Then la pagina "Termini e condizioni d’uso" deve essere visualizzata correttamente
    And si viene reindirizzati al link "https://imprese.env.notifichedigitali.it/termini-di-servizio"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_12] Verifica raggiungibilità pagina Data Privacy pre login sul portale SEND PG
    Given l'accesso al portale SEND PG da parte di utente privo di TOS e Data Privacy accettati
    When l'utente clicca sul link "Informativa Privacy" presente nel footer della pagina
    Then la pagina "Informativa Privacy" deve essere visualizzata correttamente
    And si viene reindirizzati al link "https://imprese.env.notifichedigitali.it/informativa-privacy"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_13] Verifica raggiungibilità pagina TOS post login sul portale SEND PG
    Given l'accesso al portale SEND PG da parte di utente con TOS e Data Privacy accettati
    When l'utente clicca sul link "Termini e Condizioni" presente nel footer della pagina
    Then la pagina "Termini e Condizioni" deve essere visualizzata correttamente
    And si viene reindirizzati al link "https://imprese.env.notifichedigitali.it/termini-di-servizio"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_14] Verifica raggiungibilità pagina Data Privacy post login sul portale SEND PG
    Given l'accesso al portale SEND PG da parte di utente con TOS e Data Privacy accettati
    When l'utente clicca sul link "Informativa Privacy" presente nel footer della pagina
    Then la pagina "Informativa Privacy" deve essere visualizzata correttamente
    And si viene reindirizzati al link "https://imprese.env.notifichedigitali.it/informativa-privacy"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_15] Verifica visualizzazione banner cookie post login su portale SEND PG
    Given l'accesso al portale SEND PG da parte dell'utente con TOS e Data Privacy accettati
    And il banner relativo ai cookie visualizzato dall'utente
    And Il banner contenente il link "informativa sul trattamento dei dati personali"
    When si clicca sul link "informativa sul trattamento dei dati personali" presente nel banner
    Then la pagina "informativa sul trattamento dei dati personali" si visualizza correttamente
    And si viene reindirizzati al link "https://imprese.notifichedigitali.it/informativa-privacy"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_16] Verifica accettazione cookie tramite banner post login su portale SEND PG
    Given l'accesso al portale SEND PG da parte dell'utente con TOS e Data Privacy accettati
    And il banner relativo ai cookie è visualizzato dall'utente
    When l'utente clicca su "Accetta tutti" presente nel banner
    Then i cookie risultano correttamente accettati e il banner non è più visualizzato