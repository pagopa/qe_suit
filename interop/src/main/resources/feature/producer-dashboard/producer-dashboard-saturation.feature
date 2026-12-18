@producer-dashboard
@clean-up
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione della saturazione per versione degli e-service

  Come ente erogatore
  Voglio consultare il carico approvato e da approvare per ciascuna versione
  Per monitorare la mia erogazione.

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_SATURATION_PURPOSES_1] Conteggio delle finalità con fruizioni attive o sospese

  Come ente erogatore
  Voglio conteggiare le finalità attive o in attesa dei fruitori con agreement attivo o sospeso sulla versione
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                         | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Conteggio Finalità | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-1      | 1        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato   | chiamate giornaliere |
      | F-1   | AGR-1     | attiva  | 100                  |
      | F-2   | AGR-2     | attiva  | 200                  |
      | F-3   | AGR-1     | sospesa | 50                   |
    And la richiesta di fruizione "AGR-2" sospesa
    And la finalità "F-2" ancora attiva
    When Comune di Milano consulta la saturazione delle versioni dei propri e-service
    And applica i seguenti criteri alla consultazione:
      | criterio                    | valore |
      | nome e-service da ricercare | ES-1   |
    Then le seguenti righe di saturazione per versione corrispondono alle attese:
      | e-service | versione | numero finalità conteggiate |
      | ES-1      | 1        | 2                           |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_SATURATION_LOAD_1] Carico approvato e in attesa separato per versione

  Come ente erogatore
  Voglio calcolare separatamente carico approvato, in attesa e percentuale di ciascuna versione
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                      | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Carico Versioni | 1000                        | 500                               | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-1   | AGR-1     | attiva                    | 200                  |
      | F-2   | AGR-1     | in attesa di approvazione | 600                  |
      | F-3   | AGR-1     | sospesa                   | 40                   |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 500                               |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-2 | ES-1      | 2        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato  | chiamate giornaliere |
      | F-4   | AGR-2     | attiva | 300                  |
    And la richiesta di cambio stima della finalità "F-4" a 800 chiamate giornaliere in attesa di approvazione
    When Comune di Milano consulta la saturazione delle versioni dei propri e-service
    And applica i seguenti criteri alla consultazione:
      | criterio                    | valore |
      | nome e-service da ricercare | ES-1   |
    Then le seguenti righe di saturazione per versione corrispondono alle attese:
      | e-service | versione | numero finalità conteggiate | chiamate approvate | chiamate disponibili | percentuale | chiamate da approvare |
      | ES-1      | 1        | 2                           | 200                | 1000                 | 20          | 600                   |
      | ES-1      | 2        | 1                           | 300                | 1000                 | 30          | 800                   |

  @producer-delegation-settings
  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_SATURATION_SCOPE_1] Perimetro delle versioni di competenza

  Come ente erogatore
  Voglio includere le versioni ammesse dei propri e-service non ceduti e di quelli ricevuti in delega attiva
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente                   |
      | Ministero dell'Interno |
      | Comune di Comun Nuovo  |
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                                |
      | ES-1  | Ministero dell'Interno | Dashboard Scope Saturazione Uno     |
      | ES-2  | Comune di Milano       | Dashboard Scope Saturazione Due     |
      | ES-3  | Comune di Milano       | Dashboard Scope Saturazione Tre     |
      | ES-4  | Ministero dell'Interno | Dashboard Scope Saturazione Quattro |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And la versione 2 dell'e-service "ES-1" di Ministero dell'Interno pubblicata
    And la versione 3 dell'e-service "ES-1" di Ministero dell'Interno in bozza
    And l'e-service "ES-2" delegato in erogazione dal Comune di Milano a Ministero dell'Interno con delega attiva
    And l'e-service "ES-4" delegato in erogazione da Ministero dell'Interno al Comune di Comun Nuovo con delega attiva
    When Ministero dell'Interno consulta la saturazione delle versioni dei propri e-service
    Then le seguenti righe di saturazione per versione corrispondono alle attese:
      | e-service | versione | presente |
      | ES-1      | 1        | sì       |
      | ES-1      | 2        | sì       |
      | ES-1      | 3        | no       |
      | ES-2      | 1        | sì       |
      | ES-3      | 1        | no       |
      | ES-4      | 1        | no       |

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_SATURATION_SUMMARY_1] Riepilogo delle soglie indipendente dalla ricerca

  Come ente erogatore
  Voglio conteggiare le versioni sopra soglia e vicine alla soglia sull'intero perimetro, indipendentemente dalla ricerca
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given il riepilogo iniziale della saturazione di Ministero dell'Interno rilevato
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                        | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Riepilogo Sopra   | 1000                        | 1000                              | automatica                          |
      | ES-2  | Ministero dell'Interno | Dashboard Riepilogo Vicino  | 1000                        | 1000                              | automatica                          |
      | ES-3  | Ministero dell'Interno | Dashboard Riepilogo Lontano | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-2      | 1        | PagoPA   | attiva |
      | AGR-3 | ES-3      | 1        | PagoPA   | attiva |
      | AGR-4 | ES-1      | 1        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato  | chiamate giornaliere |
      | F-1   | AGR-1     | attiva | 600                  |
      | F-2   | AGR-2     | attiva | 1000                 |
      | F-3   | AGR-3     | attiva | 600                  |
      | F-4   | AGR-4     | attiva | 500                  |
    When Ministero dell'Interno consulta la saturazione delle versioni dei propri e-service
    And applica i seguenti criteri alla consultazione:
      | criterio                    | valore |
      | nome e-service da ricercare | ES-2   |
    Then il riepilogo della saturazione presenta le seguenti variazioni:
      | indicatore                  | variazione |
      | versioni sopra soglia       | 1          |
      | versioni vicine alla soglia | 1          |
      | versioni totali             | 3          |
    And le righe di saturazione per versione sono esattamente le seguenti:
      | e-service | versione |
      | ES-2      | 1        |

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_SATURATION_LIST_1] Ricerca e paginazione dell'elenco per saturazione

  Come ente erogatore
  Voglio consultare le versioni ricercate con un numero di risultati coerente anche oltre l'ultima pagina
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore              | nome                             | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Lista Saturazione Alfa | 1000                        | 1000                              | automatica                          |
      | ES-2  | Ministero dell'Interno | Dashboard Lista Saturazione Beta | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-2      | 1        | PagoPA   | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato  | chiamate giornaliere |
      | F-1   | AGR-1     | attiva | 200                  |
      | F-2   | AGR-2     | attiva | 700                  |
    When Ministero dell'Interno consulta la saturazione delle versioni dei propri e-service
    And applica i seguenti criteri alla consultazione:
      | criterio                    | valore                  |
      | nome e-service da ricercare | ES-2                    |
      | ordinamento                 | percentuale decrescente |
      | risultati per pagina        | 1                       |
      | pagina                      | 1                       |
    Then le righe di saturazione per versione sono esattamente le seguenti:
      | e-service | versione |
      | ES-2      | 1        |
    And il numero di risultati della ricerca è 1
    When applica i seguenti criteri alla consultazione:
      | criterio | valore |
      | pagina   | 2      |
    Then l'elenco consultato è vuoto
    And il numero di risultati della ricerca è 1
