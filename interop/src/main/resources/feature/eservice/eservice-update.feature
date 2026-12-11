Feature: Modifica della descrizione di un e-service in bozza

  @work-item:QA-19839 @clean-up @wait_for_qa
  @channel:Given=BFF,When=BFF,Then=BFF
  Scenario Outline: [ESERVICE_DPIA_01] I dati personali di categoria <categoria> non vengono salvati nella descrizione
    Un erogatore prova a inserire dati personali nella descrizione di una bozza.
    Il sistema gli segnala la categoria rilevata e lascia intatta la descrizione già salvata.

    Given i seguenti e-service in bozza:
      | alias | erogatore        | nome                 | descrizione                             |
      | ES-1  | Comune di Milano | Servizio di collaudo | Descrizione iniziale senza dati privati |
    When un admin del Comune di Milano tenta la modifica dei metadati dell'e-service "ES-1":
      | campo       | valore   |
      | descrizione | <valore> |
    Then la modifica della descrizione dell'e-service viene rifiutata per dati personali di categoria <categoria>
    And la descrizione persistita dell'e-service "ES-1" è ancora "Descrizione iniziale senza dati privati"

    Examples:
      | categoria         | valore                                     |
      | IT_FISCAL_CODE    | Codice fiscale di prova: RSSMRA80A01H501U  |
      | EMAIL_ADDRESS     | Indirizzo di prova: pii@example.test       |
      | IT_IBAN_CODE      | IBAN di prova: IT30L0000000000000000000000 |
      | IT_VAT_CODE       | Partita IVA di prova: 00000000018          |
      | CREDIT_CARD       | Riferimento di prova: 4242424242424242     |
      | IT_PHONE_NUMBER   | Telefono di prova: +393123456789           |
      | IT_CIE            | CIE di prova: CA00001AA                    |
      | IT_DRIVER_LICENSE | Patente di prova: U1QA00001X               |

  # FIXME 10/12/2026: work in progress
  @work-item:QA-19839 @clean-up @wait_for_qa
  @channel:Given=BFF,When=WEB,Then=WEB
  Scenario: [ESERVICE_DPIA_01_FE] Il portale segnala il codice fiscale nella descrizione della bozza
    Given i seguenti e-service in bozza:
      | alias | erogatore        | nome                 | descrizione                             |
      | ES-1  | Comune di Milano | Servizio di collaudo | Descrizione iniziale senza dati privati |
    When un admin del Comune di Milano tenta di salvare la descrizione "Codice fiscale di prova: RSSMRA80A01H501U" per la bozza dell'e-service "ES-1"
    Then la modifica della descrizione dell'e-service viene rifiutata per dati personali di categoria IT_FISCAL_CODE

  @work-item:QA-19839 @clean-up @wait_for_qa
  @channel:Given=BFF,When=BFF,Then=BFF
  Scenario: [ESERVICE_DPIA_02] Un riferimento di 16 cifre non viene scambiato per un numero di carta di credito
    Un riferimento numerico della stessa lunghezza di un numero di carta di credito
    non deve essere bloccato solo per il numero di cifre: la descrizione aggiornata deve poter essere salvata e riletta.

    Given i seguenti e-service in bozza:
      | alias | erogatore        | nome                 | descrizione                             |
      | ES-1  | Comune di Milano | Servizio di collaudo | Descrizione iniziale senza dati privati |
    When un admin del Comune di Milano richiede la modifica dei metadati dell'e-service "ES-1":
      | campo       | valore                                   |
      | descrizione | Riferimento di prova: 0000000000000001    |
    Then la descrizione persistita dell'e-service "ES-1" è "Riferimento di prova: 0000000000000001"
