@aoo-uo-attributes
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Ereditarietà attributi IPA per AOO-UO

  Quando il feature flag per Attributi IPA AOO-UO è attivo, gli attributi IPA vengono ereditati: quelli assegnati
  all'ente principale vengono assegnati alle sotto unità AOO e UO, sia figli diretti che indiretti.

  Assunzioni:
  - la data preparation esegue un job che propaga gli attributi certificati IPA da un ente principale
    alle sue sotto unità;
  - quindi le AOO ed UO utilizzate in questi test avranno già ricevuto gli attributi certificati IPA
    al momento della loro esecuzione e si verifica questa aspettativa.

  @work-item:QA-19843
  Scenario Outline: [INHERITED_IPA_ATTRIBUTE_1] L'ente principale riceve un attributo certificato IPA e la UO lo eredita
  L'ente principale riceve un attributo certificato IPA, una sotto unità UO (direttamente sotto l'ente senza
  AOO frapposte) lo eredita e può richiedere la fruizione di un e-service con quell'attributo certificato.

    Given un e-service pubblicato, creato dal Comune di Milano, con l'attributo certificato "Ministero dell'Interno"
    When <UO> invia una richiesta di fruizione verso l'e-service
    Then la richiesta di fruizione risulta attiva

    Examples:
      | UO |
      | Ufficio III Staff Relazioni Internazionali |

  @work-item:QA-19843
  Scenario Outline: [INHERITED_IPA_ATTRIBUTE_2] L'ente principale riceve un attributo certificato IPA e la AOO e la sua UO lo ereditano
  L'ente principale riceve un attributo certificato IPA, una sotto unità AOO e la sua sotto unità UO lo ereditano
  e possono richiedere la fruizione di un e-service con quell'attributo certificato.

    Given un e-service pubblicato, creato dal Comune di Milano, con l'attributo certificato "Ministero dell'Interno"
    When <AOO> invia una richiesta di fruizione verso l'e-service
    Then la richiesta di fruizione risulta attiva

    When <UO> invia una richiesta di fruizione verso l'e-service
    Then la richiesta di fruizione risulta attiva

    Examples:
      | AOO                  | UO |
      | Comando VVF di Rieti | Comando VVF di Rieti - Coordinamento Aree Amministrativo-Contabili |

  @work-item:QA-19843
  Scenario Outline: [INHERITED_IPA_ATTRIBUTE_3] Una sub unità ha assegnato un certificato IPA non ereditato, inoltre ne eredita uno dall'ente principale, quello non ereditato resta presente
  Una sub unità (AOO e UO) di un ente principale ha un attributo certificato IPA direttamente assegnato, inoltre
  riceve per propagazione un attributo certificato IPA dall'ente principale, ma questo non altera le assegnazioni
  dirette esistenti. La sub unità può fare richieste di fruizione con il suo attributo certificato IPA dedicato.

    Given un e-service pubblicato, creato dal Comune di Milano, con l'attributo certificato "<attributo_ipa_dedicato>"
    When <sub_unita> invia una richiesta di fruizione verso l'e-service
    Then la richiesta di fruizione risulta attiva

    Examples:
    | sub_unita                                  | attributo_ipa_dedicato |
    | Comando VVF di Rieti                       | COMANDO VVF di RIETI di Ministero dell'Interno |
    | Ufficio III Staff Relazioni Internazionali | Ufficio III Staff Relazioni Internazionali di Ministero dell'Interno |

  @work-item:QA-19843
  Scenario Outline: [SUB_UNIT_ATTRIBUTE_1] La AOO riceve un attributo certificato IPA e la sua UO non lo eredita
  La AOO riceve un attributo certificato IPA, la sua sotto unità UO non lo eredita, così la AOO può fare
  richieste di fruizione tramite il suo attributo certificato dedicato e la UO non può.

    Given un e-service pubblicato, creato dal Comune di Milano, con l'attributo certificato "COMANDO VVF di RIETI di Ministero dell'Interno"
    When <AOO> invia una richiesta di fruizione verso l'e-service
    Then la richiesta di fruizione risulta attiva

    When <UO> tenta di creare una richiesta di fruizione verso l'e-service
    Then la richiesta di creazione fallisce come operazione errata

    When <ente_principale> tenta di creare una richiesta di fruizione verso l'e-service
    Then la richiesta di creazione fallisce come operazione errata

    Examples:
      | AOO                  | UO                                                                 | ente_principale |
      | Comando VVF di Rieti | Comando VVF di Rieti - Coordinamento Aree Amministrativo-Contabili | Ministero dell'Interno |

  @work-item:QA-19843
  Scenario Outline: [SUB_UNIT_ATTRIBUTE_2] La UO riceve un attributo certificato IPA che resta esclusivo della UO
  Una UO riceve un attributo certificato IPA dedicato (che non appartiene all'ente principale).
  Un e-service richiede quell'attributo e solo quella UO può farne richiesta di fruizione.
  L'ente principale, la sua AOO o una diversa UO dello stesso ente non possono fare richieste di fruizione.

    Given un e-service pubblicato, creato dal Comune di Milano, con l'attributo certificato "UFFICIO DEL COMMISSARIO ANTIRACKET ED USURA di Ufficio del Commissario straordinario del Governo per il coordinamento delle iniziative antiracket e antiusura di Ministero dell'Interno"
    When <UO> invia una richiesta di fruizione verso l'e-service
    Then la richiesta di fruizione risulta attiva

    When <AOO> tenta di creare una richiesta di fruizione verso l'e-service
    Then la richiesta di creazione fallisce come operazione errata

    When <ente_principale> tenta di creare una richiesta di fruizione verso l'e-service
    Then la richiesta di creazione fallisce come operazione errata

    When <altra_UO> tenta di creare una richiesta di fruizione verso l'e-service
    Then la richiesta di creazione fallisce come operazione errata

    Examples:
      | AOO | UO | ente_principale | altra_UO |
      | Ufficio Commissario Straordinario del Governo Coordinamento iniziative antiracket e antiusura | Ufficio del Commissario Antiracket ed Usura | Ministero dell'Interno | DLCI Ufficio Commissario Governo antiracket antiusura |
