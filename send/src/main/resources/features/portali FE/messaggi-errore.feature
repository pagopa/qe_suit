Feature: Verifica messaggi di errore

@manual @work-item:/QA-20238
Scenario: [TOAST_1] Visualizzazione toast di errore su specifiche risoluzioni schermo
        Given l'accesso al portale PA come ente mittente
        And la risoluzione dello schermo è 1024x786
        When l'ente mittente apre il form di inserimento notifica e scatena un messaggio di errore su uno dei campi
        Then il toast di errore si visualizza correttamente
