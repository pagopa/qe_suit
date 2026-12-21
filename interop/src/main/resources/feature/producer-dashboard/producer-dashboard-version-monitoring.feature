@producer-dashboard
@clean-up
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione delle versioni e delle richieste di fruizione

  Come ente erogatore
  Voglio conoscere la distribuzione dei fruitori per versione e tipologia e le richieste in attesa
  Per monitorare la mia erogazione.

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_VERSION_CONSUMERS_1] Distribuzione dei fruitori attivi per versione

    Come ente erogatore
    Voglio conteggiare solo gli agreement attivi e raggruppare le versioni precedenti quando le versioni sono più di tre
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                             | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Distribuzione Versioni | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-2 | ES-1      | 2        | AgID     | attiva |
    And la versione 3 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore           | stato  |
      | AGR-3 | ES-1      | 3        | Comune di Pozzallo | attiva |
    And la versione 4 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore              | stato   |
      | AGR-4 | ES-1      | 4        | Sogecap               | attiva  |
      | AGR-5 | ES-1      | 4        | Comune di Comun Nuovo | sospesa |
    When Comune di Milano consulta il monitoraggio della versione 4 dell'e-service "ES-1"
    Then la distribuzione dei fruitori per versione è la seguente:
      | versione            | fruitori |
      | 4                   | 1        |
      | 3                   | 1        |
      | versioni precedenti | 2        |
    And gli indicatori del monitoraggio dell'e-service assumono i seguenti valori:
      | indicatore             | valore |
      | totale fruitori attivi | 4      |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_VERSION_KINDS_1] Classificazione dei fruitori attivi per tipo di ente

    Come ente erogatore
    Voglio classificare tutti i fruitori attivi dell'e-service per tipologia indipendentemente dalla versione selezionata
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Tipologie | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | AgID     | attiva |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore           | stato   |
      | AGR-2 | ES-1      | 2        | PagoPA             | attiva  |
      | AGR-3 | ES-1      | 2        | Sogecap            | attiva  |
      | AGR-4 | ES-1      | 2        | Comune di Pozzallo | sospesa |
    When Comune di Milano consulta il monitoraggio della versione 2 dell'e-service "ES-1"
    Then gli indicatori del monitoraggio dell'e-service assumono i seguenti valori:
      | indicatore                             | valore |
      | fruitori per tipologia totale          | 3      |
      | fruitori per tipologia PA              | 1      |
      | fruitori per tipologia GSP/SCP         | 1      |
      | fruitori per tipologia aziende private | 1      |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_VERSION_PENDING_1] Richieste di fruizione in attesa dell'intero e-service

    Come ente erogatore
    Voglio conteggiare solo le richieste in attesa dell'e-service, senza dipendere dalla versione selezionata
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                           | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Pending Monitoraggio | 1000                        | 1000                              | manuale                             |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | 1000                        | 1000                              | manuale                             |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore           | stato                     |
      | AGR-2 | ES-1      | 2        | AgID               | in attesa di approvazione |
      | AGR-3 | ES-1      | 2        | Comune di Pozzallo | in bozza                  |
    And i seguenti e-service pubblicati:
      | alias | erogatore        | nome                    | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-2  | Comune di Milano | Dashboard Pending Altro | 1000                        | 1000                              | manuale                             |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato                     |
      | AGR-4 | ES-2      | 1        | AgID     | in attesa di approvazione |
    When Comune di Milano consulta il monitoraggio della versione 1 dell'e-service "ES-1"
    Then gli indicatori del monitoraggio dell'e-service assumono i seguenti valori:
      | indicatore                       | valore |
      | richieste di fruizione in attesa | 1      |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_VERSION_UPGRADE_1] Tempo di aggiornamento all'ultima versione assente senza upgrade

    Come ente erogatore
    Voglio non mostrare un tempo di aggiornamento quando nessun fruitore è arrivato all'ultima versione tramite upgrade
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                     | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Nessun Upgrade | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-2 | ES-1      | 2        | AgID     | attiva |
    When Comune di Milano consulta il monitoraggio della versione 2 dell'e-service "ES-1"
    Then gli indicatori del monitoraggio dell'e-service assumono i seguenti valori:
      | indicatore                     | valore          |
      | tempo mediano di aggiornamento | non disponibile |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_VERSION_UPGRADE_2] Tempo di aggiornamento basato sulle sole fruizioni aggiornate

    Come ente erogatore
    Voglio misurare il tempo di aggiornamento all'ultima versione considerando gli upgrade e non le nuove adesioni
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                             | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Aggiornamento Versione | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And la richiesta di fruizione "AGR-1" aggiornata alla versione 2 dell'e-service "ES-1"
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-2 | ES-1      | 2        | AgID     | attiva |
    When Comune di Milano consulta il monitoraggio della versione 2 dell'e-service "ES-1"
    Then il tempo mediano di aggiornamento all'ultima versione corrisponde ai giorni tra la pubblicazione della versione 2 e l'aggiornamento della richiesta di fruizione "AGR-1"
