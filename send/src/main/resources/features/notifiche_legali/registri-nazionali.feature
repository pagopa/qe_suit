Feature: ricerca indirizzi sui registri nazionali

  @manual @work-item:/QA-20206
    Scenario: [REGISTRI_NAZIONALI_1] Tentativi di retry su errore nella ricerca della sede legale sui registri nazionali
        Given l'invio di una notifica da parte di un ente mittente a un destinatario PG
        And il destinatario PG non ha un domicilio digitale
        When viene effettuata la chiamata ai registri nazionali per la ricerca della sede legale
        And la chiamata restituisce errore
        Then sui log di CloudWatch vengono registrati massimo 3 tentativi aggiuntivi di ricerca della sede legale

    Scenario: [REGISTRI_NAZIONALI_2] Tentativi di retry su errore nella verifica del rappresentante legale sui registri nazionali
        Given destinatario PG
        When viene effettuata la chiamata API ai registri nazionali per la verifica del rappresentante legale
        And la chiamata restituisce errore
        Then sui log di CloudWatch vengono registrati massimo 3 tentativi aggiuntivi di ricerca della sede legale

     Scenario: [REGISTRI_NAZIONALI_3] Tentativi di retry su errore nella verifica elenco imprese dato un legale rappresentante sui registri nazionali
        Given destinatario PG
        When viene effettuata la chiamata API ai registri nazionali per la verifica dell'elenco imprese dato un legale rappresentante
        And la chiamata restituisce errore
        Then sui log di CloudWatch vengono registrati massimo 3 tentativi aggiuntivi di ricerca della sede legale