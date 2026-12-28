Feature: Verifica catena di trasformazione dei file

Scenario: [CATENA_TRASFORMAZIONE_1] Verifica dell'idempotenza e assenza di duplicati in caso di race condition sul bucket finale
    Given client pn-ss abilitato all'upload, con relativa api key
    And tipologia di documento con trasformazioni multiple configurato
    And il caricamento di un nuovo file su SafeStorage con documentType "PN_CHAIN_TRANSFORMATION_2" e ottengo la relativa <fileKey>
    And è stato eseguito il polling su GET /safe-storage/v1/files/<fileKey> finché il documentStatus non è diventato "SAVED"
    And le versioni della <fileKey> nel bucket finale sono state controllate
    And la <fileKey> non è presente nel bucket di staging
    And la <fileKey> è stata cercata nei log di "pn-safe-storage" per stabilire se si è presentato il caso concorrente
    When si ripete la procedura con un nuovo file 
    Then si presenta il caso di concorrenza
    And compare la riga DEBUG "File <fileKey> already uploaded to final bucket by a concurrent process, removing from staging"
    And una sola putObjectIfAbsent riuscita sul bucket finale
    And è presente una sola versione della fileKey nel bucket finale
    And la <fileKey> è stata rimossa dallo staging e documento in stato SAVED