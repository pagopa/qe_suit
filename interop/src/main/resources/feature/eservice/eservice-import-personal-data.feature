@channel:Given=BFF,When=BFF,Then=BFF
Feature: Rifiuto dell'importazione di un e-service con dati personali

  Background:
    Given un admin appartenente all'erogatore Comune di Milano

  @work-item:QA-19839 @clean-up @wait_for_qa
  Scenario Outline: [ESERVICE_IMPORT_DPIA_01] Rifiuto dell'importazione per dati personali nel campo <campo>
    Un erogatore prova a importare un e-service con dati personali nel nome o nella descrizione, un campo alla volta.
    Il sistema segnala il tipo di dato e il campo da correggere, senza aggiungere il servizio al catalogo.

    When l'erogatore tenta di importare un e-service con dati personali di categoria <categoria> nel campo "<campo>"
    Then l'importazione viene rifiutata per dati personali di categoria <categoria> nel campo "<campo>"
    And l'e-service importato non è presente tra gli e-service dell'erogatore

    Examples:
      | campo       | categoria         |
      | name        | IT_FISCAL_CODE    |
      | description | IT_FISCAL_CODE    |
      | name        | EMAIL_ADDRESS     |
      | description | EMAIL_ADDRESS     |
      | name        | IT_IBAN_CODE      |
      | description | IT_IBAN_CODE      |
      | name        | IT_VAT_CODE       |
      | description | IT_VAT_CODE       |
      | name        | CREDIT_CARD       |
      | description | CREDIT_CARD       |
      | name        | IT_PHONE_NUMBER   |
      | description | IT_PHONE_NUMBER   |
      | name        | IT_CIE            |
      | description | IT_CIE            |
      | name        | IT_DRIVER_LICENSE |
      | description | IT_DRIVER_LICENSE |
