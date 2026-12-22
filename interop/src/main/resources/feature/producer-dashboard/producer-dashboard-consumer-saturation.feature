@producer-dashboard
@clean-up
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione dei fruitori per saturazione

  Come ente erogatore
  Voglio conoscere la saturazione e la soglia effettiva di ogni fruitore attivo della versione
  Per monitorare la mia erogazione.

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_SATURATION_1] Carico per fruitore attivo e per versione

  Come ente erogatore
  Voglio mostrare solo i fruitori attivi della versione con i loro consumi e le stime in attesa
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                           | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Saturazione Fruitore | 1000                        | 500                               | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore           | stato  |
      | AGR-1 | ES-1      | 1        | Comune di Pozzallo | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato  | chiamate giornaliere |
      | F-1   | AGR-1     | attiva | 100                  |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 500                               |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-2 | ES-1      | 2        | PagoPA   | attiva |
      | AGR-3 | ES-1      | 2        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-2   | AGR-2     | attiva                    | 100                  |
      | F-3   | AGR-2     | attiva                    | 50                   |
      | F-4   | AGR-2     | sospesa                   | 30                   |
      | F-5   | AGR-2     | in attesa di approvazione | 600                  |
      | F-6   | AGR-3     | attiva                    | 200                  |
    And la richiesta di fruizione "AGR-3" sospesa
    When Comune di Milano consulta i fruitori per saturazione della versione 2 dell'e-service "ES-1"
    Then le righe di saturazione per fruitore sono esattamente le seguenti:
      | fruitore | numero finalità conteggiate | chiamate approvate | limite effettivo | percentuale | chiamate da approvare |
      | PagoPA   | 3                           | 150                | 500              | 30          | 600                   |
    And gli indicatori della saturazione per fruitore assumono i seguenti valori:
      | indicatore          | valore |
      | fruitori attivi     | 1      |
      | versione consultata | 2      |
    And le altre versioni selezionabili sono esattamente le seguenti:
      | versione |
      | 1        |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_QUOTA_1] Soglia effettiva massima con fallback alla soglia base

  Come ente erogatore
  Voglio applicare la soglia personalizzata massima tra gli attributi certificati posseduti, oppure quella di default
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti attributi certificati predisposti:
      | alias     | nome                     |
      | ATTR-1    | Dashboard Quota A        |
      | ATTR-2    | Dashboard Quota B        |
      | ATTR-BASE | Dashboard Quota Standard |
    And i seguenti attributi certificati assegnati agli enti:
      | attributo | ente   |
      | ATTR-1    | PagoPA |
      | ATTR-2    | PagoPA |
      | ATTR-BASE | AgID   |
    And i seguenti e-service in bozza:
      | alias | erogatore        | nome                     | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Quota Fruitore | 5000                        | 1000                              | automatica                          |
    And la versione 1 dell'e-service "ES-1" configurata con le seguenti soglie personalizzate per attributo certificato:
      | attributo | chiamate giornaliere per fruitore |
      | ATTR-1    | 1500                              |
      | ATTR-2    | 2000                              |
      | ATTR-BASE | non personalizzata                |
    And la versione 1 dell'e-service "ES-1" del Comune di Milano pubblicata
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-1      | 1        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato  | chiamate giornaliere |
      | F-1   | AGR-1     | attiva | 600                  |
      | F-2   | AGR-2     | attiva | 600                  |
    When Comune di Milano consulta i fruitori per saturazione della versione 1 dell'e-service "ES-1"
    Then le righe di saturazione per fruitore sono esattamente le seguenti:
      | fruitore | numero finalità conteggiate | chiamate approvate | limite effettivo | percentuale | chiamate da approvare |
      | PagoPA   | 1                           | 600                | 2000             | 30          | 0                     |
      | AgID     | 1                           | 600                | 1000             | 60          | 0                     |
    And gli indicatori della saturazione per fruitore assumono i seguenti valori:
      | indicatore                         | valore |
      | soglia totale                      | 5000   |
      | soglia per fruitore                | 1000   |
      | fruitori attivi                    | 2      |
      | fruitori con soglia personalizzata | 1      |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_SATURATION_LIST_1] Riepilogo per versione indipendente dalla ricerca

  Come ente erogatore
  Voglio mantenere le soglie e il numero di fruitori attivi anche quando l'elenco è filtrato
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                          | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Saturazione Ricerca | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-1      | 1        | AgID     | attiva |
    When Comune di Milano consulta i fruitori per saturazione della versione 1 dell'e-service "ES-1"
    And applica i seguenti criteri alla consultazione:
      | criterio                   | valore                  |
      | nome fruitore da ricercare | PagoPA                  |
      | ordinamento                | percentuale decrescente |
      | risultati per pagina       | 1                       |
      | pagina                     | 1                       |
    Then gli indicatori della saturazione per fruitore assumono i seguenti valori:
      | indicatore                         | valore |
      | soglia totale                      | 1000   |
      | soglia per fruitore                | 1000   |
      | fruitori attivi                    | 2      |
      | fruitori con soglia personalizzata | 0      |
    And le righe di saturazione per fruitore sono esattamente le seguenti:
      | fruitore |
      | PagoPA   |
    And il numero di risultati della ricerca è 1
