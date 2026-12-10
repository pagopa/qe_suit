@producer-dashboard
@clean-up
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione dei fruitori di una versione in archiviazione

  Come ente erogatore
  Voglio conoscere le fruizioni della versione in archiviazione
  Per monitorare la mia erogazione.

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_ARCHIVING_AGREEMENTS_1] Fruizioni attive e sospese della versione in archiviazione

    Come ente erogatore
    Voglio elencare solo le fruizioni attive e sospese della versione selezionata con la relativa data di ricezione
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                              | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Fruizioni Archiviazione | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore           | stato    |
      | AGR-1 | ES-1      | 1        | PagoPA             | attiva   |
      | AGR-2 | ES-1      | 1        | AgID               | sospesa  |
      | AGR-3 | ES-1      | 1        | Comune di Pozzallo | in bozza |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore              | stato  |
      | AGR-4 | ES-1      | 2        | Comune di Comun Nuovo | attiva |
    And la versione 1 dell'e-service "ES-1" del Comune di Milano in archiviazione
    When Comune di Milano consulta i fruitori della versione 1 in archiviazione dell'e-service "ES-1"
    Then le fruizioni in elenco sono esattamente le seguenti:
      | fruizione | fruitore | stato richiesta | data ricezione |
      | AGR-1     | PagoPA   | attiva          | data di invio  |
      | AGR-2     | AgID     | sospesa         | data di invio  |
    And gli indicatori della versione in archiviazione assumono i seguenti valori:
      | indicatore         | valore           |
      | data archiviazione | data programmata |

  @work-item:QA-19755
  @ignore
  # Il seguente scenario è riproducibile ad-hoc solo a seguito di una data-preparation
  Scenario: [PRODUCER_DASHBOARD_ARCHIVING_AGREEMENTS_EMPTY_1] Versione in archiviazione senza fruitori

    Come ente erogatore
    Voglio visualizzare un elenco vuoto per una versione in archiviazione senza fruizioni attive o sospese
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                          | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Archiviazione Vuota | 1000                        | 1000                              | automatica                          |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 2        | PagoPA   | attiva |
    And la versione 1 dell'e-service "ES-1" del Comune di Milano in archiviazione
    When Comune di Milano consulta i fruitori della versione 1 in archiviazione dell'e-service "ES-1"
    Then l'elenco consultato è vuoto
    And il numero di risultati della ricerca è 0
    And gli indicatori della versione in archiviazione assumono i seguenti valori:
      | indicatore                             | valore |
      | numero altre versioni in archiviazione | 0      |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_ARCHIVING_AGREEMENTS_LIST_1] Ricerca e paginazione dei fruitori in archiviazione

    Come ente erogatore
    Voglio ricercare le fruizioni per nome del fruitore senza modificare il contesto della versione in archiviazione
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                            | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Archiviazione Ricerca | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato   |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva  |
      | AGR-2 | ES-1      | 1        | AgID     | sospesa |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And l'e-service "ES-1" del Comune di Milano interamente in archiviazione
    When Comune di Milano consulta i fruitori della versione 1 in archiviazione dell'e-service "ES-1"
    And applica i seguenti criteri alla consultazione:
      | criterio                   | valore         |
      | nome fruitore da ricercare | PagoPA         |
      | ordinamento                | nome crescente |
      | risultati per pagina       | 1              |
      | pagina                     | 1              |
    Then le fruizioni in elenco sono esattamente le seguenti:
      | fruizione | fruitore | stato richiesta |
      | AGR-1     | PagoPA   | attiva          |
    And il numero di risultati della ricerca è 1
    And le altre versioni selezionabili sono esattamente le seguenti:
      | versione |
      | 2        |
