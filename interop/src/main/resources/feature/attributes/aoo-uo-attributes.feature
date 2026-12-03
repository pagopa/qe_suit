@aoo-uo-attributes
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Ereditarietà attributi IPA per AOO-UO

  Quando il feature flag per Attributi IPA AOO-UO è attivo, gli attributi IPA vengono ereditati: quelli assegnati
  all'ente principale vengono assegnati alle sotto unità AOO e UO, sia figli diretti che indiretti.

  @work-item:QA-19843
  Scenario: [INHERITED_IPA_ATTRIBUTE_1] L'ente principale riceve un attributo certificato IPA e la UO lo eredita
  L'ente principale riceve un attributo certificato IPA, una sotto unità UO (direttamente sotto l'ente senza AOO frapposte)
  lo eredita e può richiedere la fruizione di un e-service con quell'attributo certificato.

    # Tramite data preparation la UO ha già ereditato gli attributi certificati IPA dell'ente principale
    Given un e-service pubblicato, creato dal Comune di Milano, con l'attributo certificato "IPA-1"
    When una UO di EntePrincipale invia una richiesta di fruizione verso l'e-service
    Then la richiesta di fruizione risulta attiva

  @work-item:QA-19843
  Scenario: [INHERITED_IPA_ATTRIBUTE_2] L'ente principale riceve un attributo certificato IPA e la AOO e la sua UO lo ereditano
  L'ente principale riceve un attributo certificato IPA, una sotto unità AOO e la sua sotto unità UO lo ereditano
  e possono richiedere la fruizione di un e-service con quell'attributo certificato.

    # Tramite data preparation la AOO e la UO hanno già ereditato gli attributi certificati IPA dell'ente principale
    Given un e-service pubblicato, creato dal Comune di Milano, con l'attributo certificato "IPA-2"
    When una AOO di EntePrincipale invia una richiesta di fruizione verso l'e-service
    Then la richiesta di fruizione risulta attiva

    When una UO di una AOO di EntePrincipale invia una richiesta di fruizione per l'e-service
    Then la richiesta di fruizione risulta attiva

  @work-item:QA-19843
  Scenario Outline: [INHERITED_TENANT_ATTRIBUTE_3] La sub unità ha assegnati attributi misti, riceve e perde un attributo certificato per ereditarietà, gli attributi misti iniziali restano invariati
  La sub unità di un ente principale ha un attributo certificato direttamente assegnato ed anche
  un attributo dichiarato e verificato per via di fruizione attive verso e-service.
  L'ente principale riceve un attributo certificato che viene ereditato dalla sub unità. Gli attributi iniziali
  della sub unità risultano invariati. L'ente principale perde l'attributo certificato, così anche la sub unità,
  ma i suoi attributi iniziali risultano invariati.

    Given un attributo certificato creato da un ente principale
    And un altro attributo certificato creato da un ente principale
    And un e-service che richiede l'ultimo attributo certificato e un attributo dichiarato e un attributo verificato
    And la <sub_unita> ha ricevuto l'ultimo attributo certificato
    And la <sub_unita> ha una richiesta di fruizione attiva verso quell'e-service
    When l'ente principale riceve il primo attributo certificato
    Then la richiesta di fruizione risulta attiva

    When l'ente principale perde il primo attributo certificato
    Then la richiesta di fruizione risulta attiva

    Examples:
    | sub_unita     |
    | UO diretta    |
    | UO di una AOO |
    | AOO           |

  @work-item:QA-19843
  Scenario: [INHERITED_AOO_ATTRIBUTE_1] La AOO riceve un attributo certificato e la sua UO lo eredita
  La AOO riceve un attributo certificato, la sua sotto unità UO lo eredita e può richiedere
  la fruizione di un e-service con quell'attributo certificato. Mentre una UO di una AOO diversa,
  sempre dello stesso ente principale, non può richiedere la fruizione di quell'e-service.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    When la AOO riceve quell'attributo certificato
    And la AOO dell'ente fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta attiva

    When una UO di quella AOO fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta attiva

    When un'altra AOO dello stesso ente fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta vietata

    When una UO di un altra AOO fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta vietata

  @work-item:QA-19843
  Scenario: [LOST_TENANT_ATTRIBUTE_1] L'ente principale perde un attributo certificato e la UO lo perde
  Una UO (figlia diretta di un ente principale) ha una richiesta di fruizione attiva per un e-service che richiede
  un attributo certificato che ha ereditato dall'ente principale. L'ente principale perde quell'attributo certificato,
  la UO avrà la richiesta di fruizione sospesa.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    And l'ente principale ha ricevuto quell'attributo certificato
    And una UO dell'ente ha una richiesta di fruizione attiva per quell'e-service
    When l'ente principale perde quell'attributo certificato
    Then la richiesta di fruizione è in stato sospeso

  @work-item:QA-19843
  Scenario: [LOST_TENANT_ATTRIBUTE_2] L'ente principale perde un attributo certificato e la AOO e la sua UO lo perdono
  Una AOO e una sua UO hanno una richiesta di fruizione attiva per un e-service che richiede un attributo certificato
  che hanno ereditato dall'ente principale. L'ente principale perde quell'attributo certificato, la AOO e la sua UO
  avranno le richieste di fruizione sospese.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    And l'ente principale ha ricevuto quell'attributo certificato
    And una AOO dell'ente ha una richiesta di fruizione attiva per quell'e-service
    And una UO di una AOO dell'ente ha una richiesta di fruizione attiva per quell'e-service
    When l'ente principale perde quell'attributo certificato
    Then la prima richiesta di fruizione è in stato sospeso
    And l'ultima richiesta di fruizione è in stato sospeso

  @work-item:QA-19843
  Scenario: [LOST_TENANT_ATTRIBUTE_3] L'ente principale riottiene un attributo certificato perso e la richiesta di fruizione di una UO si riattiva
  Una UO (figlia diretta di un ente principale) ha una richiesta di fruizione sospesa per un e-service che richiede
  un attributo certificato che ha ereditato dall'ente principale, ma l'ente principale ha perso quell'attributo.
  L'ente principale riottiene quell'attributo e così anche la UO, che avrà la richiesta di fruizione riattivata.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    And l'ente principale ha ricevuto quell'attributo certificato
    And una UO dell'ente ha una richiesta di fruizione attiva per quell'e-service
    And l'ente principale ha perso quell'attributo certificato
    And la richiesta di fruizione è in stato sospeso
    When l'ente principale riceve quell'attributo certificato
    Then la richiesta di fruizione è in stato attivo

  @work-item:QA-19843
  Scenario: [LOST_TENANT_ATTRIBUTE_4] L'ente principale riottiene un attributo certificato perso e la richiesta di fruizione di una AOO e della sua UO si riattivano
  Una UO (figlia diretta di un ente principale) ha una richiesta di fruizione sospesa per un e-service che richiede
  un attributo certificato che ha ereditato dall'ente principale, ma l'ente principale ha perso quell'attributo.
  L'ente principale riottiene quell'attributo e così anche la UO, che avrà la richiesta di fruizione riattivata.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    And l'ente principale ha ricevuto quell'attributo certificato
    And una AOO dell'ente ha una richiesta di fruizione attiva per quell'e-service
    And una UO dell'ente ha una richiesta di fruizione attiva per quell'e-service
    And l'ente principale ha perso quell'attributo certificato
    And la prima richiesta di fruizione è in stato sospeso
    And l'ultima richiesta di fruizione è in stato sospeso
    When l'ente principale riceve quell'attributo certificato
    Then la prima richiesta di fruizione è in stato attivo
    And l'ultima richiesta di fruizione è in stato attivo

  @work-item:QA-19843
  Scenario: [SUB_UNIT_ATTRIBUTE_1] La UO riceve un attributo certificato grazie al quale può fare una richiesta di fruizione
  Una UO (figlia diretta di un ente principale) riceve un attributo certificato che non appartiene all'ente principale.
  Un e-service richiede quell'attributo e la UO può farne richiesta di fruizione. Una diversa UO dello stesso ente
  non può farne richiesta di fruizione.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    When la UO riceve quell'attributo certificato
    And la UO fa una richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione è in stato attivo

    When un'altra UO dello stesso ente fa una richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta vietata

  @work-item:QA-19843
  Scenario: [SUB_UNIT_ATTRIBUTE_2] La AOO riceve un attributo certificato grazie al quale può fare una richiesta di fruizione
  # TODO: chiarire che sia vero questo: "Questo viene ereditato dalla sua UO."
  Una AOO riceve un attributo certificato che non appartiene all'ente principale. Questo viene ereditato dalla sua UO.
  Un e-service richiede quell'attributo e la AOO può farne richiesta di fruizione, così come la sua UO.
  Una diversa AOO dello stesso ente non può farne richiesta di fruizione.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    When la AOO riceve quell'attributo certificato
    And la AOO fa una richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione è in stato attivo

    When un UO della AOO fa una richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione è in stato attivo

    When un'altra AOO dello stesso ente fa una richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta vietata

  @work-item:QA-19843
  Scenario: [SUB_UNIT_ATTRIBUTE_3] La UO perde un attributo certificato e una richiesta di fruizione attiva viene sospesa
  Una UO (figlia diretta di un ente principale) riceve un attributo certificato che non appartiene all'ente principale.
  Un e-service richiede quell'attributo e la UO ha una richiesta di fruizione attiva verso quell'e-service.
  La UO perde quell'attributo certificato e la richiesta di fruizione viene sospesa.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    And la UO riceve quell'attributo certificato
    And la UO ha una richiesta di fruizione attiva per quell'e-service
    When la UO perde quell'attributo certificato
    Then la richiesta di fruizione risulta sospesa

  @work-item:QA-19843
  Scenario: [SUB_UNIT_ATTRIBUTE_4] La AOO perde un attributo certificato e una richiesta di fruizione attiva viene sospesa
  Una AOO riceve un attributo certificato che non appartiene all'ente principale. Un e-service richiede quell'attributo
  e la AOO ha una richiesta di fruizione attiva verso quell'e-service. La AOO perde quell'attributo certificato
  e la richiesta di fruizione viene sospesa.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    And la AOO riceve quell'attributo certificato
    And la AOO ha una richiesta di fruizione attiva per quell'e-service
    When la AOO perde quell'attributo certificato
    Then la richiesta di fruizione risulta sospesa
    # TODO: che succede alla UO della AOO? eredita o no l'attributo, con conseguenze sulle richieste di fruizione?

  @work-item:QA-19843
  Scenario Outline: [SUB_UNIT_ATTRIBUTE_5] La sub unità crea 2 attributi certificati con lo stesso nome, ma non si genera omonimia
  Una sub unità (UO, AOO) crea un attributo certificato, poi ne crea un altro con lo stesso nome,
  ma siccome c'è un suffisso automatico (codice IPA) per evitare le omonimie, non sarà possibile
  creare 2 attributi certificati con lo stesso nome.

    Given un attributo certificato creato da <sub_unita> con il nome "test"
    When <ub_unita> teante di creare un attributo certificato con il nome "test"
    Then la richiesta di creazione viene eseguita con successo
    And il nome del primo attributo è diverso dal nome del secondo attributo

    Examples:
      | sub_unita     |
      | UO diretta    |
      | AOO           |
