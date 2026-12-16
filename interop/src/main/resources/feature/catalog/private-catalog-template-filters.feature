@private-catalog
@private-catalog-template-filters
@channel:Given=BFF,When=BFF,Then=BFF
Feature: Filtri sui template nel catalogo privato

  Come fruitore
  Voglio distinguere gli e-service creati da un template dagli altri
  Per trovare le istanze di un template specifico.

  Assunzioni:
  - un e-service creato da un template è detto "istanza di template";
  - template, e-service e istanze sono creati dallo scenario stesso dall'erogatore Comune di Milano;
  - l'istanza prende il nome del template: la parola chiave cercata è nel nome del template;
  - gli e-service predisposti sono eliminati o archiviati al termine dello scenario da un hook;
  - le versioni dei template predisposti sono eliminate se in bozza, altrimenti sospese tramite BFF.

  Scenario: [PRIVATE_CATALOG_TEMPLATE_FILTERS_1] Solo istanze di template
    Given i seguenti template e-service pubblicati:
      | alias | nome                  | tecnologia |
      | TPL-1 | Template Modello Alfa | SOAP       |
    And le seguenti istanze di template pubblicate:
      | alias | template | suffisso |
      | ES-2  | TPL-1    | eservice |
    And i seguenti e-service pubblicati:
      | alias | erogatore        | nome                   |
      | ES-1  | Comune di Milano | E-service Modello Beta |
    When PagoPA cerca nel catalogo "Modello" con i seguenti filtri:
      | filtro              | valore |
      | istanze di template | sì     |
    Then l'e-service "ES-2" è presente tra i risultati della ricerca
    And l'e-service "ES-1" non è presente tra i risultati della ricerca

  Scenario: [PRIVATE_CATALOG_TEMPLATE_FILTERS_2] Senza filtro compaiono sia le istanze sia gli altri e-service
    Given i seguenti template e-service pubblicati:
      | alias | nome                | tecnologia |
      | TPL-1 | Template Forma Alfa | SOAP       |
    And le seguenti istanze di template pubblicate:
      | alias | template | suffisso |
      | ES-2  | TPL-1    | eservice |
    And i seguenti e-service pubblicati:
      | alias | erogatore        | nome                 |
      | ES-1  | Comune di Milano | E-service Forma Beta |
    When PagoPA cerca nel catalogo "Forma"
    Then tra i risultati della ricerca sono presenti i seguenti e-service:
      | alias |
      | ES-1  |
      | ES-2  |

  Scenario: [PRIVATE_CATALOG_TEMPLATE_FILTERS_3] Solo istanze di un template specifico
    Given i seguenti template e-service pubblicati:
      | alias | nome                 | tecnologia |
      | TPL-1 | Template Stampo Alfa | SOAP       |
      | TPL-2 | Template Stampo Beta | SOAP       |
    And le seguenti istanze di template pubblicate:
      | alias | template | suffisso |
      | ES-1  | TPL-1    | eservice |
      | ES-2  | TPL-1    | eservice |
      | ES-3  | TPL-2    | eservice |
    When PagoPA cerca nel catalogo "Stampo" con i seguenti filtri:
      | filtro               | valore |
      | istanza del template | TPL-1  |
    Then tra i risultati della ricerca sono presenti i seguenti e-service:
      | alias |
      | ES-1  |
      | ES-2  |
    And l'e-service "ES-3" non è presente tra i risultati della ricerca

  Scenario: [PRIVATE_CATALOG_TEMPLATE_FILTERS_4] Template senza istanze
    Given i seguenti template di e-service pubblicati:
      | alias | nome                | tecnologia |
      | TPL-1 | Template Vuoto Alfa | SOAP       |
      | TPL-2 | Template Vuoto Beta | SOAP       |
    And le seguenti istanze di template pubblicate:
      | alias | template | suffisso |
      | ES-1  | TPL-2    | eservice |
    When PagoPA cerca nel catalogo "Vuoto" con i seguenti filtri:
      | filtro               | valore |
      | istanza del template | TPL-1  |
    Then l'e-service "ES-1" non è presente tra i risultati della ricerca

  # Il gruppo è restituito come un'unica raccolta con il nome del template: le singole istanze non compaiono.
  # La presenza di ES-3 è attesa per prima, così da dare tempo all'indicizzazione delle risorse predisposte.
  @work-item:QA-19657 @private-catalog-2
  Scenario: [PRIVATE_CATALOG_TEMPLATE_FILTERS_5] Le istanze dello stesso template sono raggruppate in un unico risultato
    Given i seguenti template e-service pubblicati:
      | alias | nome                  | tecnologia |
      | TPL-1 | Template Grappolo Alfa | SOAP       |
    And le seguenti istanze di template pubblicate:
      | alias | template | suffisso |
      | ES-1  | TPL-1    | eservice |
      | ES-2  | TPL-1    | eservice |
    And i seguenti e-service pubblicati:
      | alias | erogatore        | nome                    |
      | ES-3  | Comune di Milano | E-service Grappolo Beta |
    When PagoPA cerca nel catalogo "Grappolo" con i seguenti filtri:
      | filtro                      | valore |
      | raggruppamento per template | sì     |
    Then l'e-service "ES-3" è presente tra i risultati della ricerca
    And il template "TPL-1" compare come un'unica raccolta tra i risultati della ricerca
    And l'e-service "ES-1" non è presente tra i risultati della ricerca
    And l'e-service "ES-2" non è presente tra i risultati della ricerca

  @work-item:QA-19657 @private-catalog-2
  Scenario: [PRIVATE_CATALOG_TEMPLATE_FILTERS_6] Senza raggruppamento compaiono tutte le istanze dello stesso template
    Given i seguenti template e-service pubblicati:
      | alias | nome                    | tecnologia |
      | TPL-1 | Template Grappolo Gamma | SOAP       |
    And le seguenti istanze di template pubblicate:
      | alias | template | suffisso |
      | ES-1  | TPL-1    | eservice |
      | ES-2  | TPL-1    | eservice |
    When PagoPA cerca nel catalogo "Grappolo" con i seguenti filtri:
      | filtro                      | valore |
      | raggruppamento per template | no     |
    Then tra i risultati della ricerca sono presenti i seguenti e-service:
      | alias |
      | ES-1  |
      | ES-2  |
