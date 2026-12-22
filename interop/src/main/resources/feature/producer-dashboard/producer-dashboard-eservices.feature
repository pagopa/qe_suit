@producer-dashboard
@clean-up
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione degli indicatori della panoramica di erogazione

  Come ente erogatore
  Voglio consultare gli indicatori degli e-service, delle fruizioni e delle finalità
  Per monitorare la mia erogazione.

  @producer-delegation-settings
  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_SCOPE_1] Corretta determinazione del perimetro di erogazione

  Come ente erogatore
  Voglio conteggiare gli e-service propri non ceduti in delega attiva e quelli ricevuti con delega attiva di erogazione, escludendo gli altri
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente                   |
      | Ministero dell'Interno |
      | Comune di Comun Nuovo  |
    And i seguenti enti abilitati a ricevere deleghe di fruizione:
      | ente                   |
      | Ministero dell'Interno |
    And gli indicatori iniziali della panoramica di erogazione di Ministero dell'Interno rilevati
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                  |
      | ES-1  | Ministero dell'Interno | Dashboard Perimetro 1 |
      | ES-2  | Comune di Milano       | Dashboard Perimetro 2 |
      | ES-3  | Comune di Milano       | Dashboard Perimetro 3 |
      | ES-4  | Comune di Milano       | Dashboard Perimetro 4 |
      | ES-5  | Comune di Milano       | Dashboard Perimetro 5 |
      | ES-6  | Comune di Milano       | Dashboard Perimetro 6 |
      | ES-7  | Ministero dell'Interno | Dashboard Perimetro 7 |
    And l'e-service "ES-3" delegato in erogazione dal Comune di Milano a Ministero dell'Interno con delega attiva
    And l'e-service "ES-4" delegato in erogazione dal Comune di Milano a Ministero dell'Interno con delega revocata
    And l'e-service "ES-5" delegato in fruizione da AgID a Ministero dell'Interno con delega attiva
    And l'e-service "ES-6" delegato in erogazione dal Comune di Milano al Comune di Comun Nuovo con delega attiva
    And l'e-service "ES-7" delegato in erogazione da Ministero dell'Interno al Comune di Comun Nuovo con delega attiva
    When Ministero dell'Interno consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione presentano le seguenti variazioni:
      | indicatore                         | variazione |
      | e-service totali                   | 2          |
      | e-service attivi                   | 2          |
      | e-service sospesi                  | 0          |
      | e-service in archiviazione         | 0          |
      | e-service sospesi in archiviazione | 0          |

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_ESERVICE_STATE_1] Classificazione secondo l'ultima versione non in bozza

  Come ente erogatore
  Voglio classificare ciascun e-service una sola volta secondo l'ultima versione non in bozza
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given gli indicatori iniziali della panoramica di erogazione di Ministero dell'Interno rilevati
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome              |
      | ES-1  | Ministero dell'Interno | Dashboard Stato 1 |
      | ES-2  | Ministero dell'Interno | Dashboard Stato 2 |
      | ES-3  | Ministero dell'Interno | Dashboard Stato 3 |
      | ES-4  | Ministero dell'Interno | Dashboard Stato 4 |
      | ES-5  | Ministero dell'Interno | Dashboard Stato 5 |
    And la versione 1 dell'e-service "ES-2" di Ministero dell'Interno sospesa
    And l'e-service "ES-3" di Ministero dell'Interno interamente in archiviazione
    And la versione 1 dell'e-service "ES-4" di Ministero dell'Interno sospesa
    And l'e-service "ES-4" di Ministero dell'Interno interamente in archiviazione
    And la versione 2 dell'e-service "ES-1" di Ministero dell'Interno in bozza
    And la versione 2 dell'e-service "ES-5" di Ministero dell'Interno pubblicata
    And i seguenti e-service in bozza:
      | alias | erogatore              | nome                 |
      | ES-6  | Ministero dell'Interno | Dashboard Solo Bozza |
    When Ministero dell'Interno consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione presentano le seguenti variazioni:
      | indicatore                         | variazione |
      | e-service totali                   | 5          |
      | e-service attivi                   | 2          |
      | e-service sospesi                  | 1          |
      | e-service in archiviazione         | 1          |
      | e-service sospesi in archiviazione | 1          |

  @producer-delegation-settings
  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_PENDING_AGREEMENTS_1] Conteggio delle sole richieste in attesa nel perimetro

  Come ente erogatore
  Voglio conteggiare le richieste in attesa di approvazione relative agli e-service di mia competenza,
  inclusi quelli ricevuti in delega attiva ed esclusi quelli ceduti in delega attiva
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente                   |
      | Ministero dell'Interno |
      | Comune di Comun Nuovo  |
    And gli indicatori iniziali della panoramica di erogazione di Ministero dell'Interno rilevati
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                                | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Pending Proprio           | 1000                        | 1000                              | manuale                             |
      | ES-2  | Comune di Milano       | Dashboard Pending Estraneo          | 1000                        | 1000                              | manuale                             |
      | ES-3  | Comune di Milano       | Dashboard Pending Ricevuto          | 1000                        | 1000                              | manuale                             |
      | ES-4  | Ministero dell'Interno | Dashboard Pending Ceduto            | 1000                        | 1000                              | manuale                             |
      | ES-5  | Comune di Milano       | Dashboard Pending Ricevuto Revocato | 1000                        | 1000                              | manuale                             |
      | ES-6  | Ministero dell'Interno | Dashboard Pending Ceduto Revocato   | 1000                        | 1000                              | manuale                             |
      | ES-7  | Comune di Milano       | Dashboard Pending Delegato a Terzi  | 1000                        | 1000                              | manuale                             |
    And le seguenti richieste di fruizione predisposte:
      | alias  | e-service | versione | fruitore           | stato                     |
      | AGR-1  | ES-1      | 1        | PagoPA             | in attesa di approvazione |
      | AGR-2  | ES-1      | 1        | AgID               | attiva                    |
      | AGR-3  | ES-2      | 1        | PagoPA             | in attesa di approvazione |
      | AGR-4  | ES-1      | 1        | Comune di Pozzallo | in bozza                  |
      | AGR-5  | ES-3      | 1        | PagoPA             | in attesa di approvazione |
      | AGR-6  | ES-3      | 1        | AgID               | in attesa di approvazione |
      | AGR-7  | ES-4      | 1        | PagoPA             | in attesa di approvazione |
      | AGR-8  | ES-5      | 1        | PagoPA             | in attesa di approvazione |
      | AGR-9  | ES-6      | 1        | PagoPA             | in attesa di approvazione |
      | AGR-10 | ES-7      | 1        | PagoPA             | in attesa di approvazione |
      | AGR-11 | ES-1      | 1        | Comune di Milano   | sospesa                   |
    And l'e-service "ES-3" delegato in erogazione dal Comune di Milano a Ministero dell'Interno con delega attiva
    And l'e-service "ES-4" delegato in erogazione da Ministero dell'Interno al Comune di Comun Nuovo con delega attiva
    And l'e-service "ES-5" delegato in erogazione dal Comune di Milano a Ministero dell'Interno con delega revocata
    And l'e-service "ES-6" delegato in erogazione da Ministero dell'Interno al Comune di Comun Nuovo con delega revocata
    And l'e-service "ES-7" delegato in erogazione dal Comune di Milano al Comune di Comun Nuovo con delega attiva
    When Ministero dell'Interno consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione presentano le seguenti variazioni:
      | indicatore                       | variazione |
      | richieste di fruizione in attesa | 4          |

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_PENDING_PURPOSES_1] Conteggio delle finalità con approvazione pendente

  Come ente erogatore
  Voglio conteggiare ogni finalità con una versione in attesa, anche in caso di cambio stima
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given gli indicatori iniziali della panoramica di erogazione di Ministero dell'Interno rilevati
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                        | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Finalità          | 1000                        | 500                               | automatica                          |
      | ES-2  | Comune di Milano       | Dashboard Finalità Estranea | 1000                        | 500                               | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-2      | 1        | PagoPA   | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-1   | AGR-1     | in attesa di approvazione | 600                  |
      | F-2   | AGR-1     | attiva                    | 100                  |
      | F-3   | AGR-1     | in bozza                  | 20                   |
      | F-4   | AGR-2     | in attesa di approvazione | 600                  |
    And la richiesta di cambio stima della finalità "F-2" a 700 chiamate giornaliere in attesa di approvazione
    When Ministero dell'Interno consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione presentano le seguenti variazioni:
      | indicatore                         | variazione |
      | finalità in attesa di approvazione | 2          |

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_ACTIVE_AGREEMENTS_1] Conteggio dei fruitori distinti con fruizioni attive o sospese

  Come ente erogatore
  Voglio conteggiare una sola volta ogni ente fruitore con almeno una fruizione attiva o sospesa
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i fruitori iniziali di Ministero dell'Interno rilevati
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                         |
      | ES-1  | Ministero dell'Interno | Dashboard Fruizioni Uno      |
      | ES-2  | Ministero dell'Interno | Dashboard Fruizioni Due      |
      | ES-3  | Comune di Milano       | Dashboard Fruizioni Estranee |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore           | stato   |
      | AGR-1 | ES-1      | 1        | PagoPA             | attiva  |
      | AGR-2 | ES-2      | 1        | PagoPA             | attiva  |
      | AGR-3 | ES-1      | 1        | AgID               | sospesa |
      | AGR-4 | ES-3      | 1        | Comune di Pozzallo | attiva  |
    When Ministero dell'Interno consulta la panoramica di erogazione
    Then il contatore dei fruitori della panoramica è pari al numero di enti distinti tra i fruitori iniziali e PagoPA e AgID

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_ALIGNMENT_1] Classificazione disgiunta delle fruizioni per allineamento

  Come ente erogatore
  Voglio classificare le fruizioni in base allo stato della richiesta e alla presenza di almeno una finalità attiva
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given gli indicatori iniziali della panoramica di erogazione di Ministero dell'Interno rilevati
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                       | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Allineamento Uno | 1000                        | 500                               | automatica                          |
      | ES-2  | Ministero dell'Interno | Dashboard Allineamento Due | 1000                        | 500                               | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore           | stato   |
      | AGR-1 | ES-1      | 1        | PagoPA             | attiva  |
      | AGR-2 | ES-2      | 1        | PagoPA             | attiva  |
      | AGR-3 | ES-1      | 1        | AgID               | attiva  |
      | AGR-4 | ES-1      | 1        | Comune di Pozzallo | attiva  |
      | AGR-5 | ES-2      | 1        | AgID               | sospesa |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-1   | AGR-1     | attiva                    | 100                  |
      | F-2   | AGR-1     | attiva                    | 120                  |
      | F-3   | AGR-2     | sospesa                   | 50                   |
      | F-4   | AGR-3     | attiva                    | 100                  |
      | F-5   | AGR-4     | in attesa di approvazione | 600                  |
    And la richiesta di fruizione "AGR-3" sospesa
    And la finalità "F-4" ancora attiva
    When Ministero dell'Interno consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione presentano le seguenti variazioni:
      | indicatore                      | variazione |
      | allineati                       | 1          |
      | fruizioni senza finalità attive | 2          |
      | finalità senza fruizione        | 1          |

  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_AVERAGE_1] Media delle finalità attive per e-service

  Come ente erogatore
  Voglio calcolare la media delle finalità attive considerando anche gli e-service senza finalità e arrotondando a una cifra decimale
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given il numero di e-service e di finalità attive nel perimetro di Ministero dell'Interno rilevato indipendentemente dagli indicatori della panoramica
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Media Uno | 1000                        | 500                               | automatica                          |
      | ES-2  | Ministero dell'Interno | Dashboard Media Due | 1000                        | 500                               | automatica                          |
      | ES-3  | Ministero dell'Interno | Dashboard Media Tre | 1000                        | 500                               | automatica                          |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato  |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva |
      | AGR-2 | ES-2      | 1        | PagoPA   | attiva |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato   | chiamate giornaliere |
      | F-1   | AGR-1     | attiva  | 20                   |
      | F-2   | AGR-1     | attiva  | 30                   |
      | F-3   | AGR-2     | sospesa | 40                   |
    When Ministero dell'Interno consulta la panoramica di erogazione
    Then la media delle finalità attive per e-service corrisponde al rapporto arrotondato a una cifra decimale tra i conteggi iniziali con 2 finalità attive e 3 e-service aggiuntivi

  @work-item:QA-19755
  @ignore
  # Questo scenario non è riproducibile in NRT, se non dopo una data preparation
  Scenario: [PRODUCER_DASHBOARD_EMPTY_1] Panoramica di un ente senza e-service

  Come ente erogatore
  Voglio visualizzare indicatori a zero in assenza di e-service di mia competenza
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    # Solo lancio manuale: configurare un tenant valido e verificare che sia effettivamente vuoto in ambiente.
    Given PA Dashboard Vuota priva di e-service propri e di deleghe attive ricevute in erogazione
    When PA Dashboard Vuota consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione assumono i seguenti valori:
      | indicatore                          | valore |
      | e-service totali                    | 0      |
      | e-service attivi                    | 0      |
      | e-service sospesi                   | 0      |
      | e-service in archiviazione          | 0      |
      | e-service sospesi in archiviazione  | 0      |
      | richieste di fruizione in attesa    | 0      |
      | finalità in attesa di approvazione  | 0      |
      | fruitori con fruizioni attive o sospese | 0      |
      | allineati                           | 0      |
      | fruizioni senza finalità attive     | 0      |
      | finalità senza fruizione            | 0      |
      | media finalità attive per e-service | 0      |

  @producer-delegation-settings
  @work-item:QA-19755
  @producer-dashboard-tenant
  Scenario: [PRODUCER_DASHBOARD_SCOPE_INDICATORS_1] Perimetro delle fruizioni e finalità della panoramica

  Come ente erogatore
  Voglio limitare al perimetro di erogazione tutti i contatori relativi a fruizioni e finalità
  Per consultare informazioni coerenti con il mio perimetro di erogazione.

    Given i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente                   |
      | Ministero dell'Interno |
      | Comune di Comun Nuovo  |
    And gli indicatori iniziali della panoramica di erogazione di Ministero dell'Interno rilevati
    And il numero di e-service e di finalità attive nel perimetro di Ministero dell'Interno rilevato indipendentemente dagli indicatori della panoramica
    And i seguenti e-service pubblicati:
      | alias | erogatore              | nome                                    | chiamate giornaliere totali | chiamate giornaliere per fruitore | approvazione richieste di fruizione |
      | ES-1  | Ministero dell'Interno | Dashboard Perimetro Indicatori Ceduto   | 1000                        | 500                               | manuale                             |
      | ES-2  | Comune di Milano       | Dashboard Perimetro Indicatori Ricevuto | 1000                        | 500                               | manuale                             |
      | ES-3  | Comune di Milano       | Dashboard Perimetro Indicatori Estraneo | 1000                        | 500                               | manuale                             |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore | stato                     |
      | AGR-1 | ES-1      | 1        | PagoPA   | attiva                    |
      | AGR-2 | ES-2      | 1        | PagoPA   | attiva                    |
      | AGR-3 | ES-3      | 1        | PagoPA   | attiva                    |
      | AGR-4 | ES-1      | 1        | AgID     | in attesa di approvazione |
      | AGR-5 | ES-2      | 1        | AgID     | in attesa di approvazione |
      | AGR-6 | ES-3      | 1        | AgID     | in attesa di approvazione |
    And le seguenti finalità predisposte:
      | alias | fruizione | stato                     | chiamate giornaliere |
      | F-1   | AGR-1     | attiva                    | 50                   |
      | F-2   | AGR-2     | attiva                    | 100                  |
      | F-3   | AGR-3     | attiva                    | 150                  |
      | F-4   | AGR-1     | in attesa di approvazione | 600                  |
      | F-5   | AGR-2     | in attesa di approvazione | 700                  |
      | F-6   | AGR-3     | in attesa di approvazione | 800                  |
    And l'e-service "ES-1" delegato in erogazione da Ministero dell'Interno al Comune di Comun Nuovo con delega attiva
    And l'e-service "ES-2" delegato in erogazione dal Comune di Milano a Ministero dell'Interno con delega attiva
    When Ministero dell'Interno consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione presentano le seguenti variazioni:
      | indicatore                         | variazione |
      | richieste di fruizione in attesa   | 1          |
      | finalità in attesa di approvazione | 1          |
      | allineati                          | 1          |
      | fruizioni senza finalità attive    | 0          |
      | finalità senza fruizione           | 0          |
    And la media delle finalità attive per e-service corrisponde al rapporto arrotondato a una cifra decimale tra i conteggi iniziali con 1 finalità attive e 1 e-service aggiuntivi
