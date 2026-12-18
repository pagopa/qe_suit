Feature: Attività di debito tecnico relative al FE - GA27Q1.A
    Questa feature prevede diversi interventi di debito tecnico relativi al FE, nel dettaglio:
        Verifica raggiungibilità pagina TOS e Data Privacy su tutte le webapp
        Spostamento codice fiscale nell'AAR in modo che sia coerente alle DIMA aggiornate
        Redirect al sito vetrina sul paragfrafo relativo all'irreperibilità assoluta partendo dalla timeline PF nella casistica di perfezionamento con irreperibilità assoluta  

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_1] Verifica raggiungibilità pagina TOS post login sul portale SEND PA
    Given l'accesso al portale SEND PA da parte dell'ente mittente
    When si clicca sul link "Termini e Condizioni" presente nel footer della pagina
    Then la pagina "Termini e Condizioni" si visualizza correttamente
    And si viene reindirizzati al link "inserire link"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_2] Verifica raggiungibilità pagina Data Privacy post login sul portale SEND PA
    Given l'accesso al portale SEND PA da parte dell'ente mittente
    When si clicca sul link "Informativa Privacy" presente nel footer della pagina
    Then la pagina "Informativa Privacy" si visualizza correttamente
    And si viene reindirizzati al link "inserire link"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_3] Verifica banner cookie post login su portale SEND PA
    Given l'accesso al portale SEND PA da parte dell'ente mittente 
    When l'utente visualizza il banner relativo ai cookie
    And Il banner contiene il link "Privacy Policy"
    Then la pagina "Privacy Policy" si visualizza correttamente
    And si viene reindirizzati al link "inserire link"
    And la pagina risulta correttamente navigabile
    When l'utente clicca su "Accetta tutti" presente nel banner
    Then i cookie risultano correttamente accettati e il banner non è più visualizzato

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_4] Verifica raggiungibilità pagina TOS pre login sul portale SEND PF
    Given l'accesso al portale SEND PF da parte di utente privo di TOS e Data Privacy accettati
    When l'utente clicca sul link "Termini e condizioni d’uso" presente nella pagina di atterraggio
    Then la pagina "Termini e condizioni d’uso" deve essere visualizzata correttamente
    And si viene reindirizzati al link "inserire link"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_5] Verifica raggiungibilità pagina Data Privacy pre login sul portale SEND PF
    Given l'accesso al portale SEND PF da parte di utente privo di TOS e Data Privacy accettati
    When l'utente clicca sul link "Informativa Privacy" presente nella pagina di atterraggio
    Then la pagina "Informativa Privacy" deve essere visualizzata correttamente
    And si viene reindirizzati al link "inserire link"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_6] Verifica raggiungibilità pagina TOS post login sul portale SEND PF
    Given l'accesso al portale SEND PF da parte di utente con TOS e Data Privacy accettati
    When l'utente clicca sul link "Termini e Condizioni" presente nel footer della pagina
    Then la pagina "Termini e Condizioni" deve essere visualizzata correttamente
    And si viene reindirizzati al link "inserire link"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_7] Verifica raggiungibilità pagina Data Privacy post login sul portale SEND PF
    Given l'accesso al portale SEND PF da parte di utente con TOS e Data Privacy accettati
    When l'utente clicca sul link "Informativa Privacy" presente nel footer della pagina
    Then la pagina "Informativa Privacy" deve essere visualizzata correttamente
    And si viene reindirizzati al link "inserire link"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_8] Verifica presenza banner cookie pre login su portale SEND PF
    Given l'utente con TOS e Data Privacy accettati
    When l'utente effettua l'accesso al portale SEND PF prima della login
    Then il banner relativo ai cookie deve essere visualizzato correttamente
    And l'utente procede con l'accettazione dei cookie

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_9] Verifica raggiungibilità pagina TOS pre login sul portale SEND PG
    Given l'accesso al portale SEND PG da parte di utente privo di TOS e Data Privacy accettati
    When l'utente clicca sul link "Termini e condizioni d’uso" presente nel footer della pagina
    Then la pagina "Termini e condizioni d’uso" deve essere visualizzata correttamente
    And si viene reindirizzati al link "inserire link"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_10] Verifica raggiungibilità pagina Data Privacy pre login sul portale SEND PG
    Given l'accesso al portale SEND PG da parte di utente privo di TOS e Data Privacy accettati
    When l'utente clicca sul link "Informativa Privacy" presente nel footer della pagina
    Then la pagina "Informativa Privacy" deve essere visualizzata correttamente
    And si viene reindirizzati al link "inserire link"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_11] Verifica raggiungibilità pagina TOS post login sul portale SEND PG
    Given l'accesso al portale SEND PG da parte di utente con TOS e Data Privacy accettati
    When l'utente clicca sul link "Informativa Privacy" presente nel footer della pagina
    Then la pagina "Informativa Privacy" deve essere visualizzata correttamente
    And si viene reindirizzati al link "inserire link"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_12] Verifica raggiungibilità pagina Data Privacy post login sul portale SEND PG
    Given l'accesso al portale SEND PG da parte di utente con TOS e Data Privacy accettati
    When l'utente clicca sul link "Informativa Privacy" presente nel footer della pagina
    Then la pagina "Informativa Privacy" deve essere visualizzata correttamente
    And si viene reindirizzati al link "inserire link"
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_13] Verifica presenza banner cookie pre login su portale SEND PG
    Given l'utente con TOS e Data Privacy accettati
    When l'utente effettua l'accesso al portale SEND PG prima della login
    Then il banner relativo ai cookie deve essere visualizzato correttamente
    And l'utente procede con l'accettazione dei cookie