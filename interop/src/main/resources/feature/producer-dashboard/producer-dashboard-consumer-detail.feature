@producer-dashboard
@clean-up
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione del dettaglio di un fruitore nella panoramica

  Come ente erogatore
  Voglio conoscere le fruizioni e le finalità di un singolo ente
  Per monitorare la mia erogazione.

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_RELATION_1] Fruizioni del solo fruitore selezionato

  Come ente erogatore
  Voglio mostrare le fruizioni attive e sospese del fruitore selezionato con le sue finalità attive o in attesa, senza duplicare i cambi stima
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore              | nome                        | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Dettaglio Uno     | 1000                        | 500                               | manuale                             |
      | ES-2  | Ministero dell'Interno | Dashboard Dettaglio Due     | 1000                        | 500                               | manuale                             |
      | ES-3  | Ministero dell'Interno | Dashboard Dettaglio Pending | 1000                        | 500                               | manuale                             |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato                     |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva                    |
      | AGR-2 | ES-2      | 1        | PagoPA   | attiva                    |
      | AGR-3 | ES-1      | 1        | AgID     | attiva                    |
      | AGR-4 | ES-3      | 1        | PagoPA   | in attesa di approvazione |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-1   | AGR-1     | attiva                    | 100                  |
      | F-2   | AGR-1     | attiva                    | 200                  |
      | F-3   | AGR-1     | sospesa                   | 70                   |
      | F-4   | AGR-2     | attiva                    | 80                   |
      | F-5   | AGR-3     | attiva                    | 90                   |
      | F-6   | AGR-1     | in attesa di approvazione | 600                  |
    And la richiesta di cambio stima della finalità "F-1" a 700 chiamate giornaliere in attesa di approvazione
    And la richiesta di fruizione "AGR-2" sospesa
    And la finalità "F-4" ancora attiva
    When Ministero dell'Interno consulta il dettaglio del fruitore PagoPA nella panoramica di erogazione
    Then le seguenti righe del dettaglio del fruitore corrispondono alle attese:
      | e-service | versione        | stato richiesta | numero finalità conteggiate | chiamate approvate | presente |
      | ES-1      | 1               | attiva          | 3                           | 300                | sì       |
      | ES-2      | 1               | sospesa         | 1                           | 80                 | sì       |
      | ES-3      | non applicabile | non applicabile | non applicabile             | non applicabile    | no       |
    And gli indicatori del dettaglio del fruitore nella panoramica assumono i seguenti valori:
      | indicatore | valore |
      | fruitore   | PagoPA |

  @producer-delegation-settings
  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_SCOPE_1] Perimetro delle fruizioni del fruitore

  Come ente erogatore
  Voglio mostrare al richiedente soltanto le fruizioni dei servizi propri non ceduti e ricevuti in delega attiva
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente                   |
      | Ministero dell'Interno |
      | Comune di Comun Nuovo  |
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                         |
      | ES-1  | Ministero dell'Interno | Dashboard Dettaglio Ceduto   |
      | ES-2  | Comune di Milano       | Dashboard Dettaglio Ricevuto |
      | ES-3  | Comune di Milano       | Dashboard Dettaglio Estraneo |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-2      | 1        | PagoPA   | attiva |
      | AGR-3 | ES-3      | 1        | PagoPA   | attiva |
    And l'e-service "ES-1" delegato in erogazione da Ministero dell'Interno al Comune di Comun Nuovo con delega attiva
    And l'e-service "ES-2" delegato in erogazione dal Comune di Milano a Ministero dell'Interno con delega attiva
    When Ministero dell'Interno consulta il dettaglio del fruitore PagoPA nella panoramica di erogazione
    Then le seguenti righe del dettaglio del fruitore corrispondono alle attese:
      | e-service | versione        | stato richiesta | numero finalità conteggiate | chiamate approvate | presente |
      | ES-1      | non applicabile | non applicabile | non applicabile             | non applicabile    | no       |
      | ES-2      | 1               | attiva          | 0                           | 0                  | sì       |
      | ES-3      | non applicabile | non applicabile | non applicabile             | non applicabile    | no       |

  @work-item:QA-19755
  @ignore
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_EMPTY_1] Fruitore senza relazione con l'erogatore

  Come ente erogatore
  Voglio non esporre dati di un ente senza fruizioni dei miei e-service
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    # Solo lancio manuale: configurare un tenant valido e verificare che sia effettivamente vuoto in ambiente.
    Given PA Dashboard Vuota priva di e-service propri e di deleghe attive ricevute in erogazione
    And i seguenti e-service pubblicati:
      | alias | erogatore        | nome                        | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Fruitore Estraneo | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    When PA Dashboard Vuota consulta il dettaglio del fruitore PagoPA nella panoramica di erogazione
    Then gli indicatori del dettaglio del fruitore nella panoramica assumono i seguenti valori:
      | indicatore              | valore  |
      | fruitore                | assente |
      | totale e-service fruiti | 0       |
    And l'elenco consultato è vuoto

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_LIST_1] Ricerca del dettaglio senza alterare il totale delle fruizioni

  Come ente erogatore
  Voglio ricercare per nome e-service mantenendo il totale delle fruizioni del fruitore
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given il totale iniziale degli e-service fruiti da PagoPA nella panoramica di Ministero dell'Interno rilevato
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                             |
      | ES-1  | Ministero dell'Interno | Dashboard Dettaglio Ricerca Alfa |
      | ES-2  | Ministero dell'Interno | Dashboard Dettaglio Ricerca Beta |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-2      | 1        | PagoPA   | attiva |
    When Ministero dell'Interno consulta il dettaglio del fruitore PagoPA nella panoramica di erogazione
    And applica i seguenti criteri alla consultazione:
      | criterio                    | valore |
      | nome e-service da ricercare | ES-2   |
    Then il totale degli e-service fruiti aumenta di 2 rispetto al valore iniziale
    And le righe del dettaglio del fruitore sono esattamente le seguenti:
      | e-service |
      | ES-2      |
    And il numero di risultati della ricerca è 1
