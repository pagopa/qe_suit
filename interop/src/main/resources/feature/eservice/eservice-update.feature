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
      | IT_DRIVER_LICENSE | Patente di prova: U1YE00001X               |
      | IT_DRIVER_LICENSE | Patente di prova: U12345678X               |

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
  Scenario Outline: [ESERVICE_DPIA_02] Un valore simile a un dato di categoria <categoria> ma non conforme alla sua struttura viene salvato nella descrizione
    Un erogatore inserisce nella descrizione di una bozza un valore che somiglia a un dato personale
    ma non ne rispetta la struttura prevista (lunghezza, composizione, carattere o cifra di controllo),
    oppure un identificativo amministrativo di forma simile: la descrizione aggiornata deve poter essere salvata e riletta.

    Given i seguenti e-service in bozza:
      | alias | erogatore        | nome                 | descrizione                             |
      | ES-1  | Comune di Milano | Servizio di collaudo | Descrizione iniziale senza dati privati |
    When un admin del Comune di Milano richiede la modifica dei metadati dell'e-service "ES-1":
      | campo       | valore   |
      | descrizione | <valore> |
    Then la descrizione persistita dell'e-service "ES-1" è "<valore>"

    Examples:
      | categoria         | valore                                              |
      # Carattere di controllo errato: per i primi 15 caratteri il valore corretto è U (DM 23/12/1976)
      | IT_FISCAL_CODE    | Codice fiscale di prova: RSSMRA80A01H501X           |
      # Mese non valido: F non è tra le lettere ammesse per il mese (A B C D E H L M P R S T)
      | IT_FISCAL_CODE    | Codice fiscale di prova: RSSMRA80F01H501G           |
      # Giorno non valido: ammessi 01-31 (uomini) o 41-71 (donne)
      | IT_FISCAL_CODE    | Codice fiscale di prova: RSSMRA80A32H501C           |
      # 15 caratteri: il codice fiscale delle persone fisiche ne ha 16
      | IT_FISCAL_CODE    | Codice fiscale di prova: RSSMRA80A01H501            |
      # CUP reale pubblicato su OpenCUP: 15 caratteri (il codice fiscale ne ha 16), cifre nelle posizioni 2-3 e 5-6 (il codice fiscale ha solo lettere in 1-6) e cifra in 9 (dove il codice fiscale ha la lettera del mese)
      | IT_FISCAL_CODE    | CUP di prova: I19I23000410006                       |
      # Manca il dominio dopo la chiocciola
      | EMAIL_ADDRESS     | Indirizzo di prova: pii@                            |
      # Nome di pacchetto npm con scope: manca la parte locale e "/" non è ammesso nel dominio
      | EMAIL_ADDRESS     | Pacchetto di prova: @pagopa/interop-commons         |
      # Due chiocciole: un indirizzo ne ha una sola
      | EMAIL_ADDRESS     | Indirizzo di prova: pii@@example.test               |
      # Punti consecutivi nel dominio: non ammessi (RFC 5321)
      | EMAIL_ADDRESS     | Indirizzo di prova: pii@example..test               |
      # Cifre di controllo errate: la verifica mod 97 fallisce (ISO 13616)
      | IT_IBAN_CODE      | IBAN di prova: IT31L0000000000000000000000          |
      # 26 caratteri: l'IBAN italiano ne ha 27
      | IT_IBAN_CODE      | IBAN di prova: IT30L000000000000000000000           |
      # CIN numerico: nel IBAN italiano il CIN è una lettera (cifre di controllo mod 97 coerenti)
      | IT_IBAN_CODE      | IBAN di prova: IT4300000000000000000000000          |

      # Cifra di controllo errata: per le prime 10 cifre il valore corretto è 8
      # TODO 11/12/2026 - al momento questo caso è in dubbio: dagli esami fatti su P.IVA reale
      # risulta che ci sia sempre questo carattere di controllo, calcolato come si calcola
      # quello del codice fiscale (https://www.gazzettaufficiale.it/eli/gu/1976/12/29/345/so/0/sg/pdf pag. 6 Art. 9);
      # tuttavia non sono state trovate basi legali che asseriscano che il carattere di controllo
      # si calcoli esattamente in questo modo anche per le P.IVA.
      # Aperta discussione con prod https://pagopaspa.slack.com/archives/C0C5AHR7PT2/p1796988735730149
      | IT_VAT_CODE       | Partita IVA di prova: 00000000019                   |

      # 10 cifre: la partita IVA ne ha 11
      | IT_VAT_CODE       | Partita IVA di prova: 0000000001                    |
      # 16 cifre che non superano il controllo di Luhn (ISO/IEC 7812)
      | CREDIT_CARD       | Riferimento di prova: 0000000000000001              |
      # Numero di carta di prova con l'ultima cifra alterata: non supera il controllo di Luhn
      | CREDIT_CARD       | Riferimento di prova: 4242424242424241              |
      # Codice avviso pagoPA a 18 cifre: identifica un avviso di pagamento, non una carta (non supera Luhn)
      | CREDIT_CARD       | Codice avviso pagoPA di prova: 302000000000012345   |
      # Solo 6 cifre dopo +39: un numero mobile italiano ne ha 9-10
      | IT_PHONE_NUMBER   | Telefono di prova: +39312345                        |
      # 12 cifre: un numero mobile italiano ne ha 9-10
      | IT_PHONE_NUMBER   | Telefono di prova: 312345678901                     |
      # 8 caratteri: il numero CIE ne ha 9 (2 lettere, 5 cifre, 2 lettere)
      | IT_CIE            | CIE di prova: CA00001A                              |
      # 6 cifre centrali invece di 5: non rispetta la struttura del numero CIE
      | IT_CIE            | CIE di prova: CA000001AA                            |
      # 3 lettere iniziali e 4 cifre: non rispetta la struttura del numero CIE
      | IT_CIE            | CIE di prova: CAA0001AA                             |
      # Né 2 lettere + 7 cifre + 1 lettera né U1 + 7 caratteri + 1 lettera
      | IT_DRIVER_LICENSE | Riferimento di prova: ABCDE12345                    |
      # Non inizia con 2 lettere né con U1
      | IT_DRIVER_LICENSE | Riferimento di prova: V9YE00001X                    |
      # 9 caratteri: il numero di patente ne ha 10
      | IT_DRIVER_LICENSE | Patente di prova: MI1234567                         |
      # 11 caratteri: il numero di patente ne ha 10
      | IT_DRIVER_LICENSE | Patente di prova: MI12345678A                       |
      # Termina con una cifra: il numero di patente termina con una lettera
      | IT_DRIVER_LICENSE | Patente di prova: MI12345678                        |
      # CIG (L. 136/2010): identifica una procedura di affidamento, non una persona
      | IT_DRIVER_LICENSE | CIG di prova: Z1A2B3C4D5                            |
