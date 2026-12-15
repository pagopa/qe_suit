@producer-dashboard
@clean-up
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione dei fruitori degli e-service

  Come ente erogatore
  Voglio conoscere gli enti distinti che fruiscono degli e-service di mia competenza
  Per monitorare la mia erogazione.

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_CONSUMERS_DISTINCT_1] Una riga per ente con conteggi distinti

  Come ente erogatore
  Voglio raggruppare le fruizioni attive e sospese e le finalità attive o in attesa per ente fruitore, senza duplicare i cambi stima
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i conteggi iniziali dei fruitori di Ministero dell'Interno per PagoPA e AgID rilevati
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome               | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Enti Uno | 1000                        | 500                               | manuale                             |
      | ES-2  | Ministero dell'Interno | Dashboard Enti Due | 1000                        | 500                               | manuale                             |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato                     |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva                    |
      | AGR-2 | ES-2      | 1        | PagoPA   | attiva                    |
      | AGR-3 | ES-1      | 1        | AgID     | in attesa di approvazione |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-1   | AGR-1     | attiva                    | 100                  |
      | F-2   | AGR-1     | attiva                    | 50                   |
      | F-3   | AGR-2     | sospesa                   | 30                   |
      | F-4   | AGR-1     | in attesa di approvazione | 600                  |
      | F-5   | AGR-2     | attiva                    | 80                   |
    And la richiesta di cambio stima della finalità "F-1" a 700 chiamate giornaliere in attesa di approvazione
    And la richiesta di fruizione "AGR-2" sospesa
    And la finalità "F-5" ancora attiva
    When Ministero dell'Interno consulta i fruitori dei propri e-service
    Then i conteggi per fruitore presentano le seguenti variazioni:
      | fruitore | e-service fruiti | finalità conteggiate |
      | PagoPA   | 2                | 4                    |
      | AgID     | 0                | 0                    |
    And PagoPA compare una sola volta nell'elenco dei fruitori

  @producer-delegation-settings
  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_CONSUMERS_SCOPE_1] Fruitori degli e-service di competenza

  Come ente erogatore
  Voglio includere fruizioni dei propri e-service non ceduti e di quelli ricevuti in delega attiva
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente                   |
      | Ministero dell'Interno |
      | Comune di Comun Nuovo  |
    And i conteggi iniziali dei fruitori di Ministero dell'Interno per PagoPA e AgID rilevati
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                    |
      | ES-1  | Ministero dell'Interno | Dashboard Enti Ceduto   |
      | ES-2  | Comune di Milano       | Dashboard Enti Ricevuto |
      | ES-3  | Comune di Milano       | Dashboard Enti Estraneo |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-2      | 1        | PagoPA   | attiva |
      | AGR-3 | ES-3      | 1        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato  | chiamate giornaliere |
      | F-1   | AGR-1     | attiva | 10                   |
      | F-2   | AGR-2     | attiva | 20                   |
      | F-3   | AGR-3     | attiva | 30                   |
    And l'e-service "ES-1" delegato in erogazione da Ministero dell'Interno al Comune di Comun Nuovo con delega attiva
    And l'e-service "ES-2" delegato in erogazione dal Comune di Milano a Ministero dell'Interno con delega attiva
    When Ministero dell'Interno consulta i fruitori dei propri e-service
    Then i conteggi per fruitore presentano le seguenti variazioni:
      | fruitore | e-service fruiti | finalità conteggiate |
      | PagoPA   | 1                | 1                    |
      | AgID     | 0                | 0                    |

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_CONSUMERS_TOTAL_1] Totale di enti distinti indipendente dalla ricerca

  Come ente erogatore
  Voglio conteggiare gli enti distinti senza ridurre il totale quando si ricerca un singolo fruitore
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i fruitori iniziali di Ministero dell'Interno rilevati
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                  | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Enti Totale | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-1      | 1        | AgID     | attiva |
    When Ministero dell'Interno consulta i fruitori dei propri e-service
    And applica i seguenti criteri alla consultazione:
      | criterio                   | valore |
      | nome fruitore da ricercare | PagoPA |
    Then il totale dei fruitori è pari al numero di enti distinti tra i fruitori iniziali e PagoPA e AgID
    And l'elenco contiene soltanto il fruitore PagoPA
    And il numero di risultati della ricerca è 1
