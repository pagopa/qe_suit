@producer-dashboard
@clean-up
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione degli e-service e delle versioni in archiviazione

  Come ente erogatore
  Voglio conoscere gli e-service e le versioni in fase di archiviazione
  Per monitorare la mia erogazione.

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_ARCHIVING_ALL_1] Archiviazione dell'intero e-service in Panoramica

  Come ente erogatore
  Voglio visualizzare una sola riga per un e-service interamente in archiviazione, contando i fruitori attivi o sospesi
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore              | nome                           | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Archiviazione Intera | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And la versione 2 dell'e-service "ES-1" del Ministero dell'Interno pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato   |
      | AGR-2 | ES-1      | 2        | AgID     | sospesa |
    And l'e-service "ES-1" del Ministero dell'Interno interamente in archiviazione
    When Ministero dell'Interno consulta gli e-service in fase di archiviazione
    Then per gli e-service indicati le righe di archiviazione sono esattamente le seguenti:
      | e-service | versione          | fruitori | data di archiviazione |
      | ES-1      | tutte le versioni | 2        | data programmata      |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_ARCHIVING_VERSIONS_1] Archiviazione dell'intero e-service nel Monitoraggio

  Come ente erogatore
  Voglio visualizzare una riga per ogni versione interessata quando l'intero e-service è in archiviazione
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                             | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Versioni Archiviazione | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato   |
      | AGR-2 | ES-1      | 2        | AgID     | sospesa |
    And l'e-service "ES-1" del Comune di Milano interamente in archiviazione
    When Comune di Milano consulta le versioni in fase di archiviazione dell'e-service "ES-1"
    Then per gli e-service indicati le righe di archiviazione sono esattamente le seguenti:
      | e-service | versione | fruitori | data di archiviazione |
      | ES-1      | 1        | 1        | data programmata      |
      | ES-1      | 2        | 1        | data programmata      |

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_ARCHIVING_PARTIAL_1] Archiviazione di una singola versione

  Come ente erogatore
  Voglio mostrare solo le versioni con una data di archiviazione futura
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore              | nome                             | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Archiviazione Parziale | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And la versione 2 dell'e-service "ES-1" del Ministero dell'Interno pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-2 | ES-1      | 2        | AgID     | attiva |
    And la versione 1 dell'e-service "ES-1" del Ministero dell'Interno in archiviazione
    When Ministero dell'Interno consulta gli e-service in fase di archiviazione
    Then per gli e-service indicati le righe di archiviazione sono esattamente le seguenti:
      | e-service | versione | fruitori | data di archiviazione |
      | ES-1      | 1        | 1        | data programmata      |

  @producer-delegation-settings
  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_ARCHIVING_SCOPE_1] Perimetro degli e-service in archiviazione

  Come ente erogatore
  Voglio visualizzare gli e-service in archiviazione di mia competenza, inclusi quelli ricevuti in delega attiva ed esclusi quelli ceduti in delega attiva
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente                  |
      | Comune di Pozzallo    |
      | Comune di Comun Nuovo |
    And i seguenti e-service pubblicati:
      | alias | erogatore          | nome                             |
      | ES-1  | Comune di Pozzallo | Dashboard Archiviazione Ceduto   |
      | ES-2  | Comune di Milano   | Dashboard Archiviazione Ricevuto |
      | ES-3  | Comune di Milano   | Dashboard Archiviazione Estraneo |
    And l'e-service "ES-1" delegato in erogazione da Comune di Pozzallo al Comune di Comun Nuovo con delega attiva
    And l'e-service "ES-2" delegato in erogazione dal Comune di Milano a Comune di Pozzallo con delega attiva
    And l'e-service "ES-1" di Comune di Pozzallo interamente in archiviazione
    And l'e-service "ES-2" del Comune di Milano interamente in archiviazione
    And l'e-service "ES-3" del Comune di Milano interamente in archiviazione
    When Comune di Pozzallo consulta gli e-service in fase di archiviazione
    Then i seguenti e-service sono presenti o assenti nell'elenco di archiviazione:
      | e-service | presente |
      | ES-1      | no       |
      | ES-2      | sì       |
      | ES-3      | no       |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_ARCHIVING_PARTIAL_MONITORING_1] Monitoraggio della sola versione in archiviazione

  Come ente erogatore
  Voglio visualizzare solo le versioni dell'e-service con una data di archiviazione futura
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                             | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Archiviazione Parziale | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-2 | ES-1      | 2        | AgID     | attiva |
    And la versione 1 dell'e-service "ES-1" del Comune di Milano in archiviazione
    When Comune di Milano consulta le versioni in fase di archiviazione dell'e-service "ES-1"
    Then per gli e-service indicati le righe di archiviazione sono esattamente le seguenti:
      | e-service | versione | fruitori | data di archiviazione |
      | ES-1      | 1        | 1        | data programmata      |
