Feature: Verifica campo codice fiscale in Avviso Avvenuta Ricezione NORADD non visibile attraverso la finestrella della busta 
    Questa feature prevede la verifica, in tutte le Avviso Avvenuta Ricezione NORADD PF/PG Italiano e Bilignue, 
    che il campo codice fiscale non sia visibile attraverso la finestrella della busta.

@manual @work-item:QA-20155
Scenario: [Avviso Avvenuta Ricezione_NORADD_01] Verifica campo codice fiscale in Avviso Avvenuta Ricezione NORADD PF Italiano non visibile attraverso la finestrella della busta
    Given l'invio di una notifica digitale/analogica con CAP NORADD, la quale genera una Avviso Avvenuta Ricezione NORADD PF Italiano
    When l'utente apre l'Avviso Avvenuta Ricezione NORADD PF Italiano generata
    Then il campo codice fiscale non deve essere attraversato dalla linea della DIMA
    And il documento deve essere coerente al FIGMA "https://www.figma.com/design/zu6pdJk7FpR34GqgTKBARZ/Avviso Avvenuta Ricezione-Avviso-di-Avvenuta-Ricezione?node-id=5428-2050&t=YR1v583l6Ik13cC4-4"

@manual @work-item:QA-20155
Scenario: [Avviso Avvenuta Ricezione_NORADD_02] Verifica campo codice fiscale in Avviso Avvenuta Ricezione NORADD PF Francese non visibile attraverso la finestrella della busta
    Given l'invio di una notifica digitale/analogica con CAP NORADD, la quale genera una Avviso Avvenuta Ricezione NORADD PF Francese
    When l'utente apre l'Avviso Avvenuta Ricezione NORADD PF Francese generata
    Then il campo codice fiscale non deve essere attraversato dalla linea della DIMA
    And il documento deve essere coerente al FIGMA "https://www.figma.com/design/zu6pdJk7FpR34GqgTKBARZ/Avviso Avvenuta Ricezione-Avviso-di-Avvenuta-Ricezione?node-id=5428-2233&t=YR1v583l6Ik13cC4-4"

@manual @work-item:QA-20155
Scenario: [Avviso Avvenuta Ricezione_NORADD_03] Verifica campo codice fiscale in Avviso Avvenuta Ricezione NORADD PF Tedesco non visibile attraverso la finestrella della busta
    Given l'invio di una notifica digitale/analogica con CAP NORADD, la quale genera una Avviso Avvenuta Ricezione NORADD PF Tedesco
    When l'utente apre l'Avviso Avvenuta Ricezione NORADD PF Tedesco generata
    Then il campo codice fiscale non deve essere attraversato dalla linea della DIMA
    And il documento deve essere coerente al FIGMA "https://www.figma.com/design/zu6pdJk7FpR34GqgTKBARZ/Avviso Avvenuta Ricezione-Avviso-di-Avvenuta-Ricezione?node-id=5428-2233&t=YR1v583l6Ik13cC4-4"

@manual @work-item:QA-20155
Scenario: [Avviso Avvenuta Ricezione_NORADD_04] Verifica campo codice fiscale in Avviso Avvenuta Ricezione NORADD PF Sloveno non visibile attraverso la finestrella della busta
    Given l'invio di una notifica digitale/analogica con CAP NORADD, la quale genera una Avviso Avvenuta Ricezione NORADD PF Sloveno
    When l'utente apre l'Avviso Avvenuta Ricezione NORADD PF Sloveno generata
    Then il campo codice fiscale non deve essere attraversato dalla linea della DIMA
    And il documento deve essere coerente al FIGMA "https://www.figma.com/design/zu6pdJk7FpR34GqgTKBARZ/Avviso Avvenuta Ricezione-Avviso-di-Avvenuta-Ricezione?node-id=5428-2233&t=YR1v583l6Ik13cC4-4"

@manual @work-item:QA-20155
Scenario: [Avviso Avvenuta Ricezione_NORADD_05] Verifica campo codice fiscale in Avviso Avvenuta Ricezione NORADD PG Italiano non visibile attraverso la finestrella della busta
    Given l'invio di una notifica digitale/analogica con CAP NORADD, la quale genera una Avviso Avvenuta Ricezione NORADD PG Italiano
    When l'utente apre l'Avviso Avvenuta Ricezione NORADD PG Italiano generata
    Then il campo codice fiscale non deve essere attraversato dalla linea della DIMA
    And il documento deve essere coerente al FIGMA "https://www.figma.com/design/zu6pdJk7FpR34GqgTKBARZ/Avviso Avvenuta Ricezione-Avviso-di-Avvenuta-Ricezione?node-id=5428-2572&t=YR1v583l6Ik13cC4-4"

@manual @work-item:QA-20155
Scenario: [Avviso Avvenuta Ricezione_NORADD_06] Verifica campo codice fiscale in Avviso Avvenuta Ricezione NORADD PG Francese non visibile attraverso la finestrella della busta
    Given l'invio di una notifica digitale/analogica con CAP NORADD, la quale genera una Avviso Avvenuta Ricezione NORADD PG Francese
    When l'utente apre l'Avviso Avvenuta Ricezione NORADD PG Francese generata
    Then il campo codice fiscale non deve essere attraversato dalla linea della DIMA
    And il documento deve essere coerente al FIGMA "https://www.figma.com/design/zu6pdJk7FpR34GqgTKBARZ/Avviso Avvenuta Ricezione-Avviso-di-Avvenuta-Ricezione?node-id=5428-2757&t=YR1v583l6Ik13cC4-4"

@manual @work-item:QA-20155
Scenario: [Avviso Avvenuta Ricezione_NORADD_07] Verifica campo codice fiscale in Avviso Avvenuta Ricezione NORADD PG Tedesco non visibile attraverso la finestrella della busta
    Given l'invio di una notifica digitale/analogica con CAP NORADD, la quale genera una Avviso Avvenuta Ricezione NORADD PG Tedesco
    When l'utente apre l'Avviso Avvenuta Ricezione NORADD PG Tedesco generata
    Then il campo codice fiscale non deve essere attraversato dalla linea della DIMA
    And il documento deve essere coerente al FIGMA "https://www.figma.com/design/zu6pdJk7FpR34GqgTKBARZ/Avviso Avvenuta Ricezione-Avviso-di-Avvenuta-Ricezione?node-id=5428-2757&t=YR1v583l6Ik13cC4-4"

@manual @work-item:QA-20155
Scenario: [Avviso Avvenuta Ricezione_NORADD_08] Verifica campo codice fiscale in Avviso Avvenuta Ricezione NORADD PG Sloveno non visibile attraverso la finestrella della busta
    Given l'invio di una notifica digitale/analogica con CAP NORADD, la quale genera una Avviso Avvenuta Ricezione NORADD PG Sloveno
    When l'utente apre l'Avviso Avvenuta Ricezione NORADD PG Sloveno generata
    Then il campo codice fiscale non deve essere attraversato dalla linea della DIMA
    And il documento deve essere coerente al FIGMA "https://www.figma.com/design/zu6pdJk7FpR34GqgTKBARZ/Avviso Avvenuta Ricezione-Avviso-di-Avvenuta-Ricezione?node-id=5428-2757&t=YR1v583l6Ik13cC4-4"
