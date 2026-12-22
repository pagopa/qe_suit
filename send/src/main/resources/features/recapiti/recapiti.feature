Feature: Inserimento dei recapiti

@manual @work-item:/QA-20248
Scenario: [CODEINPUT_1] Copia e incolla dopo inserimento OTP errato
    Given l'accesso al portale destinatari come cittadino
    And l'avvio del recapito di cortesia EMAIL
    When l'utente inserisce un codice OTP errato
    And prova a incollare un nuovo codice OTP
    Then il nuovo codice OTP incollato viene sovrascritto a quello errato precedentemente inserito

@manual @work-item:/QA-20248
Scenario: [CODEINPUT_2] Copia e incolla dopo inserimento OTP errato
    Given l'accesso al portale destinatari come cittadino
    And l'avvio del recapito di cortesia SMS
    When l'utente inserisce un codice OTP errato
    And prova a incollare un nuovo codice OTP
    Then il nuovo codice OTP incollato viene sovrascritto a quello errato precedentemente inserito

@manual @work-item:/QA-20248
Scenario: [CODEINPUT_3] Copia e incolla dopo inserimento OTP errato
    Given l'accesso al portale destinatari come cittadino
    And l'avvio del recapito legale PEC
    When l'utente inserisce un codice OTP errato
    And prova a incollare un nuovo codice OTP
    Then il nuovo codice OTP incollato viene sovrascritto a quello errato precedentemente inserito

@manual @work-item:/QA-20248
Scenario: [CODEINPUT_4] Copia e incolla dopo inserimento OTP errato
    Given l'accesso al portale destinatari come impresa
    And l'avvio del recapito di cortesia EMAIL
    When l'utente inserisce un codice OTP errato
    And prova a incollare un nuovo codice OTP
    Then il nuovo codice OTP incollato viene sovrascritto a quello errato precedentemente inserito

@manual @work-item:/QA-20248
Scenario: [CODEINPUT_5] Copia e incolla dopo inserimento OTP errato
    Given l'accesso al portale destinatari come impresa
    And l'avvio del recapito di cortesia SMS
    When l'utente inserisce un codice OTP errato
    And prova a incollare un nuovo codice OTP
    Then il nuovo codice OTP incollato viene sovrascritto a quello errato precedentemente inserito

@manual @work-item:/QA-20248
Scenario: [CODEINPUT_6] Copia e incolla dopo inserimento OTP errato
    Given l'accesso al portale destinatari come impresa
    And l'avvio del recapito legale PEC
    When l'utente inserisce un codice OTP errato
    And prova a incollare un nuovo codice OTP
    Then il nuovo codice OTP incollato viene sovrascritto a quello errato precedentemente inserito