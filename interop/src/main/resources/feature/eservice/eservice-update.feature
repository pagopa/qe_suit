@channel:Given=BFF,When=BFF,Then=BFF
Feature: Modifica della descrizione di un e-service in bozza

  @work-item:QA-19839 @clean-up @wait_for_qa
  Scenario: [ESERVICE_DPIA_01] I dati personali non vengono salvati nella descrizione
    Given i seguenti e-service in bozza:
      | alias | erogatore        | nome                 | descrizione                             |
      | ES-1  | Comune di Milano | Servizio di collaudo | Descrizione iniziale senza dati privati |

    When un admin del Comune di Milano tenta la modifica dei metadati dell'e-service "ES-1":
      | campo       | valore                                   |
      | descrizione | Codice fiscale di prova: RSSMRA80A01H501U |
    Then la modifica della descrizione dell'e-service viene rifiutata per dati personali di categoria IT_FISCAL_CODE
    When un admin del Comune di Milano tenta la modifica dei metadati dell'e-service "ES-1":
      | campo       | valore                            |
      | descrizione | Indirizzo di prova: pii@example.test |
    Then la modifica della descrizione dell'e-service viene rifiutata per dati personali di categoria EMAIL_ADDRESS
    When un admin del Comune di Milano tenta la modifica dei metadati dell'e-service "ES-1":
      | campo       | valore                                         |
      | descrizione | IBAN di prova: IT30L0000000000000000000000        |
    Then la modifica della descrizione dell'e-service viene rifiutata per dati personali di categoria IT_IBAN_CODE
    When un admin del Comune di Milano tenta la modifica dei metadati dell'e-service "ES-1":
      | campo       | valore                         |
      | descrizione | Partita IVA di prova: 00000000018 |
    Then la modifica della descrizione dell'e-service viene rifiutata per dati personali di categoria IT_VAT_CODE
    When un admin del Comune di Milano tenta la modifica dei metadati dell'e-service "ES-1":
      | campo       | valore                               |
      | descrizione | Carta di prova: 4242424242424242       |
    Then la modifica della descrizione dell'e-service viene rifiutata per dati personali di categoria CREDIT_CARD
    When un admin del Comune di Milano tenta la modifica dei metadati dell'e-service "ES-1":
      | campo       | valore                             |
      | descrizione | Telefono di prova: +39 06 0000 0000 |
    Then la modifica della descrizione dell'e-service viene rifiutata per dati personali di categoria IT_PHONE_NUMBER
    When un admin del Comune di Milano tenta la modifica dei metadati dell'e-service "ES-1":
      | campo       | valore                    |
      | descrizione | CIE di prova: CA00000AA    |
    Then la modifica della descrizione dell'e-service viene rifiutata per dati personali di categoria IT_CIE
    When un admin del Comune di Milano tenta la modifica dei metadati dell'e-service "ES-1":
      | campo       | valore                       |
      | descrizione | Patente di prova: XX0000000X |
    Then la modifica della descrizione dell'e-service viene rifiutata per dati personali di categoria IT_DRIVER_LICENSE
    And la descrizione persistita dell'e-service "ES-1" è ancora "Descrizione iniziale senza dati privati"
