Feature: Verifica funzionalità login

@manual @work-item:QA-20243
Scenario: [HEADER_ORIGIN_1] Verifica errori di validazione dell'header Origin
Given il richiamo dell'api tokenExchange con header Origin non valido
When il sistema riceve la richiesta
Then il sistema restituisce errore 400 relativo alla validazione dell'header Origin

@manual @work-item:QA-20243
Scenario: [HEADER_ORIGIN_2] Verifica errori di validazione dell'header Origin
Given il richiamo dell'api tokenExchange senza passare Origin nell'header
When il sistema riceve la richiesta
Then il sistema restituisce errore 400 relativo alla validazione dell'header Origin