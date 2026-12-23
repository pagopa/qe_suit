@aoo-uo-attributes-off
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Non ereditarietà attributi IPA per AOO-UO

  Quando il feature flag per Attributi IPA AOO-UO è spento, gli attributi IPA non vengono ereditati e se erano stati già
  propagati avviene un rollback funzionale, ma questo non può essere automatizzato perché dipende da un'azione lato
  prodotto.

  Assunzioni:
  - la data preparation esegue un job che propaga gli attributi certificati IPA da un ente principale
    alle sue sotto unità, ma con il feature flag spento è atteso che non sia avvenuta alcuna propagazione;
  - quindi le AOO ed UO utilizzate in questi test avranno già passato la fase in cui non devono aver
    ricevuto gli attributi certificati IPA dall'ente principale e si verifica questa aspettativa.

  @work-item:QA-19843
  Scenario Outline: [NON_INHERITED_IPA_ATTRIBUTE_1] L'ente principale riceve un attributo certificato IPA e la UO non lo eredita
  L'ente principale riceve un attributo certificato IPA, una sotto unità UO (direttamente sotto l'ente senza AOO frapposte)
  non lo eredita e non può richiedere la fruizione di un e-service con quell'attributo certificato.

    Given un e-service pubblicato, creato dal Comune di Milano, con l'attributo certificato "Ministero dell'Interno"
    When <UO> tenta di creare una richiesta di fruizione verso l'e-service
    Then la richiesta di creazione fallisce come operazione errata

    Examples:
      | UO |
      | Ufficio III Staff Relazioni Internazionali |

  @work-item:QA-19843
  Scenario Outline: [NON_INHERITED_IPA_ATTRIBUTE_2] L'ente principale riceve un attributo certificato IPA e la AOO e la sua UO non lo ereditano
  L'ente principale riceve un attributo certificato IPA, una sotto unità AOO e la sua sotto unità UO non lo ereditano
  e non possono richiedere la fruizione di un e-service con quell'attributo certificato.

    Given un e-service pubblicato, creato dal Comune di Milano, con l'attributo certificato "Ministero dell'Interno"
    When <AOO> tenta di creare una richiesta di fruizione verso l'e-service
    Then la richiesta di creazione fallisce come operazione errata

    When <UO> tenta di creare una richiesta di fruizione verso l'e-service
    Then la richiesta di creazione fallisce come operazione errata

    Examples:
      | AOO                  | UO |
      | Comando VVF di Rieti | Comando VVF di Rieti - Coordinamento Aree Amministrativo-Contabili |
