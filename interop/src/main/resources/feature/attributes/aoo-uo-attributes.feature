@aoo-uo-attributes
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Ereditarietà attributi AOO-UO

  Quando il feature flag per Attributi AOO-UO è attivo, gli attributi vengono ereditati: quelli assegnati
  all'ente principale vengono assegnati alle sotto unità AOO e UO, sia figli diretti che indiretti.

  @work-item:QA-19843
  Scenario: [INHERITED_TENANT_ATTRIBUTE_1] L'ente principale riceve un attributo certificato e la UO lo eredita
  L'ente principale riceve un attributo certificato, una sotto unità UO (direttamente sotto l'ente senza AOO frapposte)
  lo eredita e può richiedere la fruizione di un e-service con quell'attributo certificato.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    When l'ente principale riceve quell'attributo certificato
    And una UO dell'ente fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta attiva

  @work-item:QA-19843
  Scenario: [INHERITED_TENANT_ATTRIBUTE_2] L'ente principale riceve un attributo certificato e la AOO e la sua UO lo ereditano
  L'ente principale riceve un attributo certificato, una sotto unità AOO e la sua sotto unità UO lo ereditano e
  possono richiedere la fruizione di un e-service con quell'attributo certificato.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    When l'ente principale riceve quell'attributo certificato
    And una AOO dell'ente fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta attiva

    When una UO di una AOO dell'ente fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta attiva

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

    When una UO di un altra AOO fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta vietata

  @work-item:QA-19843
  Scenario: [LOST_TENANT_ATTRIBUTE_1] L'ente principale perde un attributo certificato e la AOO e la sua UO lo perdono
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
  Scenario: [LOST_TENANT_ATTRIBUTE_2] L'ente principale perde un attributo certificato e la UO lo perde
  Una UO (figlia diretta di un ente principale) ha una richiesta di fruizione attiva per un e-service che richiede
  un attributo certificato che ha ereditato dall'ente principale. L'ente principale perde quell'attributo certificato,
  la UO avrà la richiesta di fruizione sospesa.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    And l'ente principale ha ricevuto quell'attributo certificato
    And una UO dell'ente ha una richiesta di fruizione attiva per quell'e-service
    When l'ente principale perde quell'attributo certificato
    Then la richiesta di fruizione è in stato sospeso
