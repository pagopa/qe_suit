Feature: Verifica raggiungibilità pagina TOS e Data Privacy 

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_1] Verifica raggiungibilità pagina TOS portale SEND PA
    Given l'accesso al portale SEND PA 
    And l'utente si trovi all'interno del portale SEND PA
    When l'utente clicca sul link "Termini e Condizioni" presente nel footer della pagina
    Then la pagina "Termini e Condizioni" deve essere visualizzata correttamente
    And la pagina risulta correttamente navigabile

@manual @work-item:QA-20155
Scenario: [TOS_DATAPRIVACY_2] Verifica raggiungibilità pagina Data Privacy portale SEND PA
    Given l'accesso al portale SEND PA 
    And l'utente si trovi all'interno del portale SEND PA
    When l'utente clicca sul link "Informativa sulla Privacy" presente nel footer della pagina
    Then la pagina "Informativa sulla Privacy" deve essere visualizzata correttamente
    And la pagina risulta correttamente navigabile