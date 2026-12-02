@producer-dashboard
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Consultazione degli indicatori della panoramica di erogazione

  Come ente erogatore
  Voglio consultare gli indicatori degli e-service di mia competenza
  Per conoscere lo stato dei servizi, delle fruizioni e delle finalità ricevute.

  @producer-delegation-settings
  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_SCOPE_1] Corretta determinazione del perimetro di erogazione

    Come ente erogatore
    Voglio consultare gli indicatori della panoramica di erogazione
    relativi esclusivamente agli e-service di mia competenza,
    comprendendo:
      - gli e-service di cui sono proprietario, anche se delegati
        in erogazione ad altri enti;
      - gli e-service per i quali ho ricevuto una delega attiva
        all'erogazione.

    Voglio che siano esclusi:
      - gli e-service di altri erogatori non delegati al mio ente;
      - gli e-service con deleghe all'erogazione revocate,
        rifiutate o in attesa di accettazione;
      - gli e-service ricevuti in delega alla fruizione;
      - gli e-service di altri erogatori delegati in erogazione
        ad enti diversi dal mio.

    Affinché gli indicatori relativi agli e-service, alle richieste
    di fruizione, alle finalità e al loro stato di allineamento
    rappresentino correttamente il mio perimetro di erogazione.

    Given PA Dashboard 01 priva di e-service propri e di deleghe attive ricevute in erogazione
    And i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente                  |
      | PA Dashboard 01       |
      | Comune di Comun Nuovo |
    And i seguenti enti abilitati a ricevere deleghe di fruizione:
      | ente            |
      | PA Dashboard 01 |
    And i seguenti e-service pubblicati:
      | alias | erogatore        | nome                         | approvazione richieste di fruizione |
      | ES-1  | PA Dashboard 01  | Dashboard Proprio            | manuale                             |
      | ES-2  | Comune di Milano | Dashboard Estraneo           | manuale                             |
      | ES-3  | Comune di Milano | Dashboard Delegato Attivo    | manuale                             |
      | ES-4  | Comune di Milano | Dashboard Delegato Revocato  | manuale                             |
      | ES-5  | Comune di Milano | Dashboard Delegato In Attesa | manuale                             |
      | ES-6  | Comune di Milano | Dashboard Delega Fruizione   | manuale                             |
      | ES-7  | Comune di Milano | Dashboard Altro Delegato     | manuale                             |
      | ES-8  | PA Dashboard 01  | Dashboard Proprio Delegato   | manuale                             |
      | ES-9  | Comune di Milano | Dashboard Delegato Rifiutato | manuale                             |
    And l'e-service "ES-3" delegato in erogazione dal Comune di Milano a PA Dashboard 01 con delega attiva
    And l'e-service "ES-4" delegato in erogazione dal Comune di Milano a PA Dashboard 01 con delega revocata
    And l'e-service "ES-5" delegato in erogazione dal Comune di Milano a PA Dashboard 01 con delega in attesa di accettazione
    And l'e-service "ES-7" delegato in erogazione dal Comune di Milano al Comune di Comun Nuovo con delega attiva
    And l'e-service "ES-8" delegato in erogazione da PA Dashboard 01 al Comune di Comun Nuovo con delega attiva
    And l'e-service "ES-9" delegato in erogazione dal Comune di Milano a PA Dashboard 01 con delega rifiutata
    And l'e-service "ES-6" delegato in fruizione da AgID a PA Dashboard 01 con delega attiva
    And le seguenti richieste di fruizione predisposte:
      | alias  | e-service | versione | fruitore | stato                     |
      | AGR-1  | ES-1      | 1        | PagoPA   | attiva                    |
      | AGR-2  | ES-2      | 1        | PagoPA   | attiva                    |
      | AGR-3  | ES-3      | 1        | PagoPA   | attiva                    |
      | AGR-4  | ES-4      | 1        | PagoPA   | attiva                    |
      | AGR-5  | ES-5      | 1        | PagoPA   | attiva                    |
      | AGR-6  | ES-6      | 1        | PagoPA   | attiva                    |
      | AGR-7  | ES-7      | 1        | PagoPA   | attiva                    |
      | AGR-8  | ES-8      | 1        | PagoPA   | attiva                    |
      | AGR-9  | ES-9      | 1        | PagoPA   | attiva                    |
      | AGR-10 | ES-1      | 1        | AgID     | in attesa di approvazione |
      | AGR-11 | ES-2      | 1        | AgID     | in attesa di approvazione |
      | AGR-12 | ES-3      | 1        | AgID     | in attesa di approvazione |
      | AGR-13 | ES-4      | 1        | AgID     | in attesa di approvazione |
      | AGR-14 | ES-5      | 1        | AgID     | in attesa di approvazione |
      | AGR-15 | ES-6      | 1        | AgID     | in attesa di approvazione |
      | AGR-16 | ES-7      | 1        | AgID     | in attesa di approvazione |
      | AGR-17 | ES-8      | 1        | AgID     | in attesa di approvazione |
      | AGR-18 | ES-9      | 1        | AgID     | in attesa di approvazione |
    And le seguenti finalità predisposte:
      | alias | e-service | fruitore | stato                     |
      | F-1   | ES-1      | PagoPA   | attiva                    |
      | F-2   | ES-2      | PagoPA   | attiva                    |
      | F-3   | ES-3      | PagoPA   | attiva                    |
      | F-4   | ES-4      | PagoPA   | attiva                    |
      | F-5   | ES-5      | PagoPA   | attiva                    |
      | F-6   | ES-6      | PagoPA   | attiva                    |
      | F-7   | ES-7      | PagoPA   | attiva                    |
      | F-8   | ES-8      | PagoPA   | attiva                    |
      | F-9   | ES-9      | PagoPA   | attiva                    |
      | F-10  | ES-1      | PagoPA   | in attesa di approvazione |
      | F-11  | ES-2      | PagoPA   | in attesa di approvazione |
      | F-12  | ES-3      | PagoPA   | in attesa di approvazione |
      | F-13  | ES-4      | PagoPA   | in attesa di approvazione |
      | F-14  | ES-5      | PagoPA   | in attesa di approvazione |
      | F-15  | ES-6      | PagoPA   | in attesa di approvazione |
      | F-16  | ES-7      | PagoPA   | in attesa di approvazione |
      | F-17  | ES-8      | PagoPA   | in attesa di approvazione |
      | F-18  | ES-9      | PagoPA   | in attesa di approvazione |
    When PA Dashboard 01 consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione assumono i seguenti valori:
      | indicatore                          | valore |
      | e-service totali                    | 3      |
      | e-service attivi                    | 3      |
      | e-service sospesi                   | 0      |
      | e-service in archiviazione          | 0      |
      | e-service sospesi in archiviazione  | 0      |
      | richieste di fruizione in attesa    | 3      |
      | finalità in attesa                  | 3      |
      | fruizioni attive                    | 3      |
      | fruizioni allineate                 | 3      |
      | fruizioni senza finalità attive     | 0      |
      | finalità senza fruizione attiva     | 0      |
      | media finalità attive per e-service | 1,0    |

  @work-item:QA-19755
  @producer-delegation-settings
  Scenario: [PRODUCER_DASHBOARD_ESERVICE_STATE_1] Classificazione univoca degli e-service secondo l'ultima versione rilevante

    Come ente erogatore
    Voglio consultare il numero dei miei e-service suddivisi per stato,
    assicurandomi che:
      - ogni e-service sia conteggiato una sola volta, indipendentemente
        dal numero delle sue versioni;
      - lo stato sia determinato dall'ultima versione non in bozza
        o in attesa di approvazione, anche quando il numero di versione
        supera 9;
      - gli e-service archiviati o mai pubblicati siano esclusi dal totale;
      - ogni e-service conteggiato appartenga a una sola categoria:
        attivo, sospeso, in archiviazione o sospeso in archiviazione;
      - il totale coincida con la somma delle quattro categorie.

    Affinché possa conoscere lo stato effettivo dei servizi di mia competenza
    senza duplicazioni o classificazioni non aggiornate.

    Given PA Dashboard 02 priva di e-service propri e di deleghe attive ricevute in erogazione
    And i seguenti e-service in bozza:
      | alias | erogatore       | nome                      |
      | ES-1  | PA Dashboard 02 | Servizio attivo           |
      | ES-2  | PA Dashboard 02 | Servizio sospeso          |
      | ES-3  | PA Dashboard 02 | Servizio in archiviazione |
      | ES-4  | PA Dashboard 02 | Archiviazione sospesa     |
      | ES-5  | PA Dashboard 02 | Nuova bozza               |
      | ES-6  | PA Dashboard 02 | Nuova versione in attesa  |
      | ES-7  | PA Dashboard 02 | Solo bozza                |
      | ES-8  | PA Dashboard 02 | Prima versione in attesa  |
      | ES-9  | PA Dashboard 02 | Servizio archiviato       |
      | ES-10 | PA Dashboard 02 | Servizio multiversione    |
    And i seguenti enti abilitati a ricevere deleghe di erogazione:
      | ente                  |
      | Comune di Comun Nuovo |
    And l'e-service "ES-6" delegato in erogazione da PA Dashboard 02 al Comune di Comun Nuovo con delega attiva
    And l'e-service "ES-8" delegato in erogazione da PA Dashboard 02 al Comune di Comun Nuovo con delega attiva
    And le seguenti versioni degli e-service predisposte:
      | e-service | versione | stato                     |
      | ES-1      | 1        | pubblicata                |
      | ES-2      | 1        | sospesa                   |
      | ES-3      | 1        | in archiviazione          |
      | ES-4      | 1        | sospesa in archiviazione  |
      | ES-5      | 1        | pubblicata                |
      | ES-5      | 2        | in bozza                  |
      | ES-6      | 1        | sospesa                   |
      | ES-6      | 2        | in attesa di approvazione |
      | ES-7      | 1        | in bozza                  |
      | ES-8      | 1        | in attesa di approvazione |
      | ES-9      | 1        | archiviata                |
      | ES-10     | 1        | deprecata                 |
      | ES-10     | 2        | deprecata                 |
      | ES-10     | 3        | deprecata                 |
      | ES-10     | 4        | deprecata                 |
      | ES-10     | 5        | deprecata                 |
      | ES-10     | 6        | deprecata                 |
      | ES-10     | 7        | deprecata                 |
      | ES-10     | 8        | deprecata                 |
      | ES-10     | 9        | deprecata                 |
      | ES-10     | 10       | pubblicata                |
    When PA Dashboard 02 consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione assumono i seguenti valori:
      | indicatore                         | valore |
      | e-service totali                   | 7      |
      | e-service attivi                   | 3      |
      | e-service sospesi                  | 2      |
      | e-service in archiviazione         | 1      |
      | e-service sospesi in archiviazione | 1      |
    And il totale degli e-service coincide con la somma degli e-service delle quattro categorie di stato

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_ALIGNMENT_1] Coerenza degli indicatori delle fruizioni e delle finalità

    Come ente erogatore
    Voglio consultare gli indicatori delle richieste di fruizione e delle finalità
    secondo il loro stato, assicurandomi che:
      - siano conteggiate le richieste di fruizione attive e, separatamente,
        quelle in attesa di approvazione;
      - ogni fruizione sia identificata dalla coppia fruitore ed e-service
        e conteggiata una sola volta, anche in presenza di più finalità;
      - le fruizioni dello stesso ente verso e-service differenti
        siano conteggiate separatamente;
      - le finalità di altri fruitori o di altri e-service non alterino
        la classificazione della singola fruizione.

    Voglio conoscere lo stato di allineamento delle fruizioni,
    assicurandomi che:
      - le fruizioni attive con almeno una finalità attiva siano allineate;
      - le fruizioni attive senza alcuna finalità o con sole finalità
        non attive siano classificate come fruizioni senza finalità attive;
      - le fruizioni sospese con almeno una finalità attiva siano classificate
        come finalità senza fruizione attiva;
      - le fruizioni sospese senza finalità attive e le richieste in bozza,
        archiviate o in attesa siano escluse dall'allineamento;
      - il totale delle fruizioni attive coincida con la somma delle fruizioni
        allineate e di quelle senza finalità attive.

    Voglio conoscere il numero di finalità in attesa di approvazione
    e la media delle finalità attive per e-service, assicurandomi che:
      - siano conteggiate sia le nuove finalità in attesa sia quelle
        con una richiesta di cambio stima in attesa di approvazione;
      - una finalità attiva con un cambio stima in attesa contribuisca
        a entrambi gli indicatori pertinenti;
      - la media consideri tutte le finalità attive, anche quelle associate
        a fruizioni sospese, escludendo le finalità non attive;
      - la media consideri tutti gli e-service conteggiabili, compresi quelli
        non fruiti, e sia arrotondata a una cifra decimale.

    Affinché possa valutare correttamente le fruizioni dei miei servizi,
    individuare i disallineamenti e conoscere le finalità da approvare.

    Given PA Dashboard 03 priva di e-service propri e di deleghe attive ricevute in erogazione
    And i seguenti e-service pubblicati:
      | alias | erogatore       | nome                | approvazione richieste di fruizione |
      | ES-1  | PA Dashboard 03 | Servizio anagrafe   | manuale                             |
      | ES-2  | PA Dashboard 03 | Servizio tributi    | manuale                             |
      | ES-3  | PA Dashboard 03 | Servizio non fruito | manuale                             |
    And le seguenti richieste di fruizione predisposte:
      | alias | e-service | versione | fruitore              | stato                     |
      | A-1   | ES-1      | 1        | PagoPA                | attiva                    |
      | A-2   | ES-1      | 1        | Comune di Milano      | attiva                    |
      | A-3   | ES-2      | 1        | PagoPA                | attiva                    |
      | A-4   | ES-1      | 1        | Comune di Pozzallo    | sospesa                   |
      | A-5   | ES-1      | 1        | Comune di Comun Nuovo | sospesa                   |
      | A-6   | ES-1      | 1        | AgID                  | attiva                    |
      | A-7   | ES-1      | 1        | Kyma                  | in attesa di approvazione |
      | A-8   | ES-1      | 1        | Sogecap               | archiviata                |
      | A-9   | ES-2      | 1        | Kyma                  | in bozza                  |
    And le seguenti finalità predisposte:
      | alias | e-service | fruitore           | stato                     |
      | F-1   | ES-1      | PagoPA             | attiva                    |
      | F-2   | ES-1      | PagoPA             | attiva                    |
      | F-3   | ES-1      | PagoPA             | attiva                    |
      | F-4   | ES-1      | Comune di Milano   | in attesa di approvazione |
      | F-5   | ES-1      | Comune di Milano   | in bozza                  |
      | F-6   | ES-1      | Comune di Milano   | sospesa                   |
      | F-7   | ES-1      | Comune di Pozzallo | attiva                    |
      | F-8   | ES-1      | Sogecap            | archiviata                |
    And le seguenti richieste di cambio stima delle finalità in attesa di approvazione:
      | finalità |
      | F-1      |
      | F-6      |
    When PA Dashboard 03 consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione assumono i seguenti valori:
      | indicatore                          | valore |
      | e-service totali                    | 3      |
      | richieste di fruizione in attesa    | 1      |
      | finalità in attesa                  | 3      |
      | fruizioni attive                    | 4      |
      | fruizioni allineate                 | 1      |
      | fruizioni senza finalità attive     | 3      |
      | finalità senza fruizione attiva     | 1      |
      | media finalità attive per e-service | 1,3    |
    And il totale delle fruizioni attive coincide con la somma delle fruizioni allineate e di quelle senza finalità attive

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_EMPTY_1] Indicatori a zero per un ente senza e-service di competenza

    Come ente erogatore privo di e-service di mia competenza
    Voglio consultare la panoramica di erogazione e trovare:
      - tutti gli indicatori disponibili e valorizzati a zero;
      - la media delle finalità attive per e-service pari a zero.

    Affinché possa distinguere l'assenza di servizi da un'indisponibilità
    delle informazioni della panoramica.

    Given PA Dashboard 04 priva di e-service propri e di deleghe attive ricevute in erogazione
    When PA Dashboard 04 consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione assumono i seguenti valori:
      | indicatore                          | valore |
      | e-service totali                    | 0      |
      | e-service attivi                    | 0      |
      | e-service sospesi                   | 0      |
      | e-service in archiviazione          | 0      |
      | e-service sospesi in archiviazione  | 0      |
      | richieste di fruizione in attesa    | 0      |
      | finalità in attesa                  | 0      |
      | fruizioni attive                    | 0      |
      | fruizioni allineate                 | 0      |
      | fruizioni senza finalità attive     | 0      |
      | finalità senza fruizione attiva     | 0      |
      | media finalità attive per e-service | 0,0    |

  @work-item:QA-19755
  Scenario: [PRODUCER_DASHBOARD_EMPTY_2] Indicatori disponibili per e-service privi di fruizioni e finalità

    Come ente erogatore con e-service pubblicati ma privi di fruizioni e finalità
    Voglio consultare gli indicatori della panoramica, assicurandomi che:
      - gli e-service siano conteggiati anche in assenza di richieste
        di fruizione e finalità;
      - gli indicatori relativi alle fruizioni, alle finalità e al loro
        allineamento siano disponibili e valorizzati a zero;
      - la media delle finalità attive per e-service sia pari a zero.

    Affinché possa conoscere lo stato dei miei servizi anche quando
    non sono ancora fruiti da altri enti.

    Given PA Dashboard 05 priva di e-service propri e di deleghe attive ricevute in erogazione
    And i seguenti e-service pubblicati:
      | alias | erogatore       | nome              |
      | ES-1  | PA Dashboard 05 | Servizio anagrafe |
      | ES-2  | PA Dashboard 05 | Servizio tributi  |
    When PA Dashboard 05 consulta la panoramica di erogazione
    Then gli indicatori della panoramica di erogazione assumono i seguenti valori:
      | indicatore                          | valore |
      | e-service totali                    | 2      |
      | e-service attivi                    | 2      |
      | e-service sospesi                   | 0      |
      | e-service in archiviazione          | 0      |
      | e-service sospesi in archiviazione  | 0      |
      | richieste di fruizione in attesa    | 0      |
      | finalità in attesa                  | 0      |
      | fruizioni attive                    | 0      |
      | fruizioni allineate                 | 0      |
      | fruizioni senza finalità attive     | 0      |
      | finalità senza fruizione attiva     | 0      |
      | media finalità attive per e-service | 0,0    |
