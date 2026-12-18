@producer-dashboard
@clean-up
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione delle finalità di un fruitore sulla versione

  Come ente erogatore
  Voglio conoscere consumi, soglie e finalità del fruitore selezionato
  Per monitorare la mia erogazione.

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_PURPOSES_CURRENT_1] Stima corrente e richiesta di cambio stima in attesa

    Come ente erogatore
    Voglio mostrare la versione corrente approvata di una finalità senza sostituirla con il cambio stima in attesa
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                        | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Finalità Correnti | 1000                        | 500                               | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-1      | 1        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-1   | AGR-1     | attiva                    | 100                  |
      | F-2   | AGR-1     | in attesa di approvazione | 600                  |
      | F-3   | AGR-2     | attiva                    | 70                   |
    And la richiesta di cambio stima della finalità "F-1" a 700 chiamate giornaliere in attesa di approvazione
    When Comune di Milano consulta il dettaglio del fruitore PagoPA sulla versione 1 dell'e-service "ES-1"
    Then le finalità in elenco sono esattamente le seguenti:
      | finalità | stato                     | chiamate giornaliere | cambio stima in attesa | data creazione versione          |
      | F-1      | attiva                    | 100                  | sì                     | creazione della versione iniziale |
      | F-2      | in attesa di approvazione | 600                  | no                     | creazione della versione iniziale |
    And gli indicatori del dettaglio del fruitore sull'e-service assumono i seguenti valori:
      | indicatore             | valore  |
      | chiamate approvate     | 100     |
      | limite effettivo       | 500     |
      | percentuale            | 20      |
      | attributo determinante | assente |
      | finalità da approvare  | sì      |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_PURPOSES_QUOTA_1] Soglia personalizzata determinante del singolo fruitore

    Come ente erogatore
    Voglio mostrare il limite massimo e l'attributo certificato che lo determina
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti attributi certificati predisposti:
      | alias  | nome                        |
      | ATTR-1 | Dashboard Dettaglio Quota A |
      | ATTR-2 | Dashboard Dettaglio Quota B |
    And i seguenti attributi certificati assegnati agli enti:
      | attributo | ente   |
      | ATTR-1    | PagoPA |
      | ATTR-2    | PagoPA |
    And i seguenti e-service in bozza:
      | alias | erogatore        | nome                      | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Dettaglio Quota | 5000                        | 1000                              | automatica                          |
    And la versione 1 dell'e-service "ES-1" configurata con le seguenti soglie personalizzate per attributo certificato:
      | attributo | chiamate giornaliere per fruitore |
      | ATTR-1    | 1500                              |
      | ATTR-2    | 2000                              |
    And la versione 1 dell'e-service "ES-1" del Comune di Milano pubblicata
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato  | chiamate giornaliere |
      | F-1   | AGR-1     | attiva | 800                  |
    When Comune di Milano consulta il dettaglio del fruitore PagoPA sulla versione 1 dell'e-service "ES-1"
    Then gli indicatori del dettaglio del fruitore sull'e-service assumono i seguenti valori:
      | indicatore             | valore |
      | chiamate approvate     | 800    |
      | limite effettivo       | 2000   |
      | percentuale            | 40     |
      | attributo determinante | ATTR-2 |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_PURPOSES_FILTER_1] Avviso delle finalità in attesa indipendente dai filtri

    Come ente erogatore
    Voglio mantenere l'avviso delle finalità da approvare quando la ricerca o il filtro le esclude
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                      | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Finalità Filtri | 1000                        | 500                               | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-1   | AGR-1     | attiva                    | 100                  |
      | F-2   | AGR-1     | in attesa di approvazione | 600                  |
      | F-3   | AGR-1     | archiviata                | 30                   |
    When Comune di Milano consulta il dettaglio del fruitore PagoPA sulla versione 1 dell'e-service "ES-1"
    And applica i seguenti criteri alla consultazione:
      | criterio             | valore      |
      | stato finalità       | attiva      |
      | includi archiviate   | no          |
      | ordinamento          | più recente |
      | risultati per pagina | 1           |
      | pagina               | 1           |
    Then le finalità in elenco sono esattamente le seguenti:
      | finalità | stato  | chiamate giornaliere | cambio stima in attesa |
      | F-1      | attiva | 100                  | no                     |
    And il numero di risultati della ricerca è 1
    And gli indicatori del dettaglio del fruitore sull'e-service assumono i seguenti valori:
      | indicatore            | valore |
      | finalità da approvare | sì     |
      | chiamate approvate    | 100    |
      | limite effettivo      | 500    |
      | percentuale           | 20     |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_PURPOSES_UNRELATED_1] Dettaglio di un fruitore senza relazione con l'e-service

    Come ente erogatore
    Voglio non esporre informazioni del fruitore che non ha relazioni con l'e-service selezionato
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                         | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Dettaglio Estraneo | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | AgID     | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato  | chiamate giornaliere |
      | F-1   | AGR-1     | attiva | 100                  |
    When Comune di Milano consulta il dettaglio del fruitore PagoPA sulla versione 1 dell'e-service "ES-1"
    Then gli indicatori del dettaglio del fruitore sull'e-service assumono i seguenti valori:
      | indicatore | valore  |
      | fruitore   | assente |
    And l'elenco consultato è vuoto
    And gli indicatori del dettaglio del fruitore sull'e-service assumono i seguenti valori:
      | indicatore            | valore |
      | finalità da approvare | no     |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_PURPOSES_ARCHIVED_1] Inclusione esplicita delle finalità archiviate

    Come ente erogatore
    Voglio escludere le finalità archiviate per impostazione predefinita e includerle solo su richiesta
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                          | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Finalità Archiviate | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato      | chiamate giornaliere |
      | F-1   | AGR-1     | attiva     | 100                  |
      | F-2   | AGR-1     | archiviata | 30                   |
    When Comune di Milano consulta il dettaglio del fruitore PagoPA sulla versione 1 dell'e-service "ES-1"
    Then le finalità in elenco sono esattamente le seguenti:
      | finalità | stato  | chiamate giornaliere | cambio stima in attesa |
      | F-1      | attiva | 100                  | no                     |
    When applica i seguenti criteri alla consultazione:
      | criterio           | valore |
      | includi archiviate | sì     |
    Then le finalità in elenco sono esattamente le seguenti:
      | finalità | stato      | chiamate giornaliere | cambio stima in attesa |
      | F-1      | attiva     | 100                  | no                     |
      | F-2      | archiviata | 30                   | no                     |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_CONSUMER_PURPOSES_VERSION_1] Dettaglio del fruitore sulla sola versione selezionata

    Come ente erogatore
    Voglio non mostrare dati di un fruitore che fruisce di una versione diversa da quella selezionata
    Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti e-service pubblicati:
      | alias | erogatore        | nome                              | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Comune di Milano | Dashboard Finalità Altra Versione | 1000                        | 1000                              | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato  | chiamate giornaliere |
      | F-1   | AGR-1     | attiva | 100                  |
    And la versione 2 dell'e-service "ES-1" del Comune di Milano pubblicata con le seguenti soglie:
      | chiamate giornaliere totali | chiamate giornaliere per fruitore |
      | 1000                        | 1000                              |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-2 | ES-1      | 2        | AgID     | attiva |
    When Comune di Milano consulta il dettaglio del fruitore PagoPA sulla versione 2 dell'e-service "ES-1"
    Then gli indicatori del dettaglio del fruitore sull'e-service assumono i seguenti valori:
      | indicatore | valore  |
      | fruitore   | assente |
    And l'elenco consultato è vuoto
    And gli indicatori del dettaglio del fruitore sull'e-service assumono i seguenti valori:
      | indicatore            | valore |
      | finalità da approvare | no     |
