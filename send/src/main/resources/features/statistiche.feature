Feature: Verifica sezione Statistiche mittente

@manual @work-item:/QA-20235
Scenario: [STATISTICHE_1] Mantenimento focus su voce di menù Statistiche
    Given l'accesso al portale PA come ente mittente
    When l'ente mittente seleziona la voce "Statistiche" dal menù laterale
    Then il menù laterale non si collassa 
    And il focus sulla pagina selezionata (statistiche) non si perde