@producer-dashboard
@clean-up
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione del consumo previsto della versione

  Come ente erogatore
  Voglio conoscere il consumo previsto della soglia totale per versione
  Per monitorare la mia erogazione.

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_DESCRIPTOR_LOAD_1] Consumo previsto della singola versione di un e-service

    Come ente erogatore
    Voglio calcolare il carico approvato esclusivamente sulla versione selezionata
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                       | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Consumo Versioni | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato  | chiamate giornaliere |
      | F-1   | AGR-1     | attiva | 300                  |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-2 | ES-1      | 2        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato  | chiamate giornaliere |
      | F-2   | AGR-2     | attiva | 600                  |
    When Comune di Milano consulta il monitoraggio della versione 2 dell'e-service "ES-1"
    Then gli indicatori del monitoraggio dell'e-service assumono i seguenti valori:
      | indicatore           | valore |
      | chiamate approvate   | 600    |
      | chiamate disponibili | 1000   |
      | percentuale          | 60     |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_DESCRIPTOR_LOAD_STATES_1] Carico delle sole versioni attive delle finalità

    Come ente erogatore
    Voglio sommare le stime approvate attive, anche per fruizioni sospese, senza includere le stime in attesa o sospese
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                    | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Consumo Stati | 1000                        | 500                               | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-1      | 1        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-1   | AGR-1     | attiva                    | 100                  |
      | F-2   | AGR-2     | attiva                    | 200                  |
      | F-3   | AGR-1     | sospesa                   | 40                   |
      | F-4   | AGR-1     | in attesa di approvazione | 600                  |
    And la richiesta di fruizione "AGR-2" sospesa
    And la finalità "F-2" ancora attiva
    When Comune di Milano consulta il monitoraggio della versione 1 dell'e-service "ES-1"
    Then gli indicatori del monitoraggio dell'e-service assumono i seguenti valori:
      | indicatore           | valore |
      | chiamate approvate   | 300    |
      | chiamate disponibili | 1000   |
      | percentuale          | 30     |
