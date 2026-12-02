@aoo-uo-attributes-off
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Non ereditarietà attributi AOO-UO

  Quando il feature flag per Attributi AOO-UO è spento, gli attributi non vengono ereditati e se erano stati già
  propagati avviene un rollback funzionale, ma questo non può essere automatizzato perché dipende da un'azione lato
  prodotto.

  @work-item:QA-19843
  Scenario: [NON_INHERITED_TENANT_ATTRIBUTE_1] L'ente principale riceve un attributo certificato e la UO non lo eredita
  L'ente principale riceve un attributo certificato, una sotto unità UO (direttamente sotto l'ente senza AOO frapposte)
  non lo eredita e non può richiedere la fruizione di un e-service con quell'attributo certificato.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    When l'ente principale riceve quell'attributo certificato
    And una UO dell'ente fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta vietata

  @work-item:QA-19843
  Scenario: [NON_INHERITED_TENANT_ATTRIBUTE_2] L'ente principale riceve un attributo certificato e la AOO e la sua UO non lo ereditano
  L'ente principale riceve un attributo certificato, una sotto unità AOO e la sua sotto unità UO non lo ereditano e
  non possono richiedere la fruizione di un e-service con quell'attributo certificato.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    When l'ente principale riceve quell'attributo certificato
    And una AOO dell'ente fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta vietata

    When una UO di una AOO dell'ente fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta vietata

  @work-item:QA-19843
  Scenario: [NON_INHERITED_AOO_ATTRIBUTE_1] La AOO riceve un attributo certificato e la sua UO non lo eredita
  La AOO riceve un attributo certificato, la sua sotto unità UO non lo eredita e non può richiedere
  la fruizione di un e-service con quell'attributo certificato.

    Given un attributo certificato creato da un ente principale
    And un e-service che richiede quell'attributo certificato
    When la AOO riceve quell'attributo certificato
    And la AOO dell'ente fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta attiva

    When una UO di quella AOO fa richiesta di fruizione per quell'e-service
    Then la richiesta di fruizione risulta vietata
