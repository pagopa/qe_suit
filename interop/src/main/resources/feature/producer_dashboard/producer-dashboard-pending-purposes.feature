@producer-dashboard
@clean-up
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione delle finalità e dei cambi stima in attesa

  Come ente erogatore
  Voglio distinguere le nuove finalità dalle richieste di cambio stima sulla versione selezionata
  Per monitorare la mia erogazione.

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_PENDING_NEW_1] Nuove finalità in attesa sulla versione selezionata

    Come ente erogatore
    Voglio conteggiare le nuove finalità in attesa senza includere quelle di altre versioni o già approvate
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                     | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Nuove Finalità | 1000                        | 500                               | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-1   | AGR-1     | in attesa di approvazione | 600                  |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 500                               |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-2 | ES-1      | 2        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-2   | AGR-2     | in attesa di approvazione | 600                  |
      | F-3   | AGR-2     | attiva                    | 100                  |
      | F-4   | AGR-2     | in bozza                  | 40                   |
    When Comune di Milano consulta il monitoraggio della versione 2 dell'e-service "ES-1"
    Then gli indicatori del monitoraggio dell'e-service assumono i seguenti valori:
      | indicatore     | valore |
      | nuove finalità | 1      |
      | cambi stima    | 0      |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_PENDING_CHANGE_1] Separazione delle richieste di cambio stima dalle nuove finalità

    Come ente erogatore
    Voglio classificare come cambio stima la finalità con una versione approvata e una nuova versione in attesa
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                  | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Cambi Stima | 1000                        | 500                               | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-1      | 1        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-1   | AGR-1     | attiva                    | 100                  |
      | F-2   | AGR-2     | attiva                    | 150                  |
      | F-3   | AGR-1     | in attesa di approvazione | 600                  |
    And la richiesta di cambio stima della finalità "F-1" a 700 chiamate giornaliere in attesa di approvazione
    And la richiesta di cambio stima della finalità "F-2" a 800 chiamate giornaliere in attesa di approvazione
    And la versione approvata della finalità "F-2" sospesa mantenendo il cambio stima in attesa
    When Comune di Milano consulta il monitoraggio della versione 1 dell'e-service "ES-1"
    Then gli indicatori del monitoraggio dell'e-service assumono i seguenti valori:
      | indicatore     | valore |
      | nuove finalità | 1      |
      | cambi stima    | 2      |
