# 20261222 Report Analisi Esiti (RAE) PrivateCatalogSuiteTest QA

| Campo | Valore |
| --- | --- |
| Release | [INTEROP]-2.26.0 |
| Scope | PROMO |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-19657 |
| Data e ora | 2026-12-22T09:23:33Z |
| Durata | 00:10:15 |
| Numero KO | 18 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/51021166701/attempts/1 |
| Suite | PrivateCatalogSuiteTest |
| Ambiente | qa |
| Executor | igorcortese-apprendo |
| Source branch | develop |

### Guida alla compilazione dei campi

- **Result** *(obbligatorio)*: descrivere il motivo del KO e l’esito dell’analisi in modo chiaro e sintetico, senza ripercorrere i singoli passaggi dell’indagine.
- **Procedure** *(obbligatorio)*: documentare passo per passo le verifiche svolte per arrivare al risultato. Se è già stato effettuato un intervento, includere il link alla PR o al ticket relativo.
- **BUG SUITE**: indicare il ticket Jira relativo a un difetto della suite di test. Obbligatorio se non è presente un BUG PRODOTTO, salvo i casi motivati nella nota.
- **BUG PRODOTTO**: indicare il ticket Jira relativo a un difetto del prodotto. Se il problema riguarda componenti esterni (ad esempio SelfCare) e non esiste un ticket, spiegare il motivo nel campo Result. Obbligatorio se non è presente un BUG SUITE, salvo i casi motivati nella nota.

> **Nota:** in assenza di ticket specifici, l’analisi si basa esclusivamente sulle informazioni riportate in **Result** e **Procedure**.

## 0 - KO DOVUTI A BUG DI PRODOTTO NOTI

<details>
<summary>Mostra/nascondi 0 KO</summary>

Nessun fallimento.

</details>

## 0 - KO DOVUTI A BUG DI SUITE NOTI

<details>
<summary>Mostra/nascondi 0 KO</summary>

Nessun fallimento.

</details>

## 18 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 18 KO</summary>

### 1. WebEServiceDetailAgreementRequestDialogContractTest::activeAgreementsViewRequestDialog::Verifica etichetta del campo ente fruitore nel dialog Visualizza richiesta

**RESULT**

Il portale etichetta il campo di selezione dell'ente come Seleziona ente. Il prodotto deve usare l'etichetta Ente fruitore per il campo di selezione dell'ente nel dialog.

**PROCEDURE**

Confrontato con Figma di riferimento. Nel dialog l'etichetta del campo di selezione dell'ente è Seleziona ente *, mentre il test si aspetta che inizi con Ente fruitore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11831

**ERROR LOG**

````text
java.lang.AssertionError: [Etichetta campo ente fruitore] 
Expecting actual:
  "Seleziona ente *"
to start with:
  "Ente fruitore"

	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$activeAgreementsViewRequestDialog$66(WebEServiceDetailAgreementRequestDialogContractTest.java:364)

````


---

### 2. WebEServiceDetailAgreementRequestDialogContractTest::activeAndDraftRequestsActionsMenu::Verifica apertura del dialog di richiesta da Richiedi fruizione nel menu

**RESULT**

Risulta introdotta un regressione legata al messaggio visualizzato che adesso risulta diverso

**PROCEDURE**

Verificata la precedente RUN con esito positivo

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11915

**ERROR LOG**

````text
java.lang.AssertionError: Expected Seleziona per chi vuoi creare la richiesta di fruizione dell’e-service eservice-SIguwnxgb4YNSab. found Seleziona il tuo ente o un ente da cui hai ricevuto una delega. L’ente deve possedere gli attributi certificati richiesti dall’e-service.
	at it.frontend.e2e.framework.web.capability.impl.ReadableImpl.readAndAssert(ReadableImpl.java:35)
	at java.base/java.lang.invoke.MethodHandle.invokeWithArguments(MethodHandle.java:732)
	at it.frontend.e2e.framework.core.capability.handler.AbstractCapabilityHandler.handle(AbstractCapabilityHandler.java:73)
	at it.frontend.e2e.framework.core.capability.dispatcher.DefaultCapabilityDispatcher.dispatch(DefaultCapabilityDispatcher.java:33)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.resolveCapabilityMethod(DefaultBinderInvocationHandler.java:82)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:62)
	at jdk.proxy2/jdk.proxy2.$Proxy284.readAndAssert(Unknown Source)
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$activeAndDraftRequestsActionsMenu$173(WebEServiceDetailAgreementRequestDialogContractTest.java:699)

````


---

### 3. WebEServiceDetailLifecycleContractTest::archivingDeprecatedVersionNotConsumer::Verifica etichetta in archiviazione della versione

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Etichette della versione] 
Expecting ListN:
  ["obsoleta"]
to contain:
  ["in archiviazione"]
but could not find the following element(s):
  ["in archiviazione"]

	at it.pagopa.interop.suite.contract.WebEServiceDetailLifecycleContractTest.lambda$archivingDeprecatedVersionNotConsumer$49(WebEServiceDetailLifecycleContractTest.java:253)

````


---

### 4. WebEServiceDetailAgreementRequestDialogContractTest::archivingDeprecatedVersionUpgradeDialog::Verifica etichetta in archiviazione della versione per il fruitore

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Etichette della versione] 
Expecting ListN:
  ["obsoleta"]
to contain:
  ["in archiviazione"]
but could not find the following element(s):
  ["in archiviazione"]

	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$archivingDeprecatedVersionUpgradeDialog$105(WebEServiceDetailAgreementRequestDialogContractTest.java:483)

````


---

### 5. WebEServiceDetailAgreementRequestDialogContractTest::archivingEServiceDeprecatedVersionViewRequestDialog::Verifica etichetta in archiviazione sulla versione obsoleta di e-service in archiviazione

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione (attiva o obsoleta) quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Etichette della versione] 
Expecting ListN:
  ["obsoleta"]
to contain:
  ["in archiviazione"]
but could not find the following element(s):
  ["in archiviazione"]

	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$archivingEServiceDeprecatedVersionViewRequestDialog$152(WebEServiceDetailAgreementRequestDialogContractTest.java:621)

````


---

### 6. WebEServiceDetailAgreementRequestDialogContractTest::archivingEServiceDeprecatedVersionViewRequestDialog::Verifica avviso sulla versione obsoleta di e-service in archiviazione per il fruitore con più richieste

**RESULT**

Il test fallisce poichè non trova la chip su cui verificare il tooltip. Attualmente in luogo della chip testuale è presente un'icona.

**PROCEDURE**

Confrontato con FIGMA di riferimento e costatata impossibilità di ricerca della chip data assenza

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Avvisi della pagina] 
Expecting any elements of:
  ["Questo e-service è in fase di archiviazione e sarà archiviato il giorno 22/01/2027."]
to match given predicate but none did.
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$archivingEServiceDeprecatedVersionViewRequestDialog$155(WebEServiceDetailAgreementRequestDialogContractTest.java:626)

````


---

### 7. WebEServiceDetailAgreementRequestDialogContractTest::archivingEServiceViewRequestDialog::Verifica etichetta in archiviazione sull’e-service in archiviazione

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Etichette della versione] 
Expecting ListN:
  ["attiva"]
to contain:
  ["in archiviazione"]
but could not find the following element(s):
  ["in archiviazione"]

	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$archivingEServiceViewRequestDialog$135(WebEServiceDetailAgreementRequestDialogContractTest.java:571)

````


---

### 8. WebEServiceDetailLifecycleContractTest::archivingEServiceWithAgreement::Verifica etichetta in archiviazione della versione attiva per il fruitore

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Etichette della versione] 
Expecting ListN:
  ["attiva"]
to contain:
  ["in archiviazione"]
but could not find the following element(s):
  ["in archiviazione"]

	at it.pagopa.interop.suite.contract.WebEServiceDetailLifecycleContractTest.lambda$archivingEServiceWithAgreement$27(WebEServiceDetailLifecycleContractTest.java:168)

````


---

### 9. WebEServiceDetailLifecycleContractTest::archivingEServiceWithoutAgreement::Verifica etichetta in archiviazione della versione attiva per un non fruitore

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Etichette della versione] 
Expecting ListN:
  ["attiva"]
to contain:
  ["in archiviazione"]
but could not find the following element(s):
  ["in archiviazione"]

	at it.pagopa.interop.suite.contract.WebEServiceDetailLifecycleContractTest.lambda$archivingEServiceWithoutAgreement$17(WebEServiceDetailLifecycleContractTest.java:134)

````


---

### 10. WebEServiceDetailLifecycleContractTest::deprecatedVersionOfArchivingEServiceWithAgreement::Verifica etichetta in archiviazione sulla versione obsoleta per il fruitore

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Etichette della versione] 
Expecting ListN:
  ["obsoleta"]
to contain:
  ["in archiviazione"]
but could not find the following element(s):
  ["in archiviazione"]

	at it.pagopa.interop.suite.contract.WebEServiceDetailLifecycleContractTest.lambda$deprecatedVersionOfArchivingEServiceWithAgreement$47(WebEServiceDetailLifecycleContractTest.java:231)

````


---

### 11. WebEServiceDetailLifecycleContractTest::deprecatedVersionOfArchivingEServiceWithAgreement::Verifica testo completo dell’avviso sulla versione obsoleta di e-service in archiviazione per il fruitore

**RESULT**

Il test fallisce poichè non trova la chip su cui verificare il tooltip. Attualmente in luogo della chip testuale è presente un'icona.

**PROCEDURE**

Confrontato con FIGMA di riferimento e costatata impossibilità di ricerca della chip data assenza

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Avvisi della pagina] 
Expecting any elements of:
  ["Questo e-service è in fase di archiviazione e sarà archiviato il giorno 22/01/2027."]
to match given predicate but none did.
	at it.pagopa.interop.suite.contract.WebEServiceDetailLifecycleContractTest.lambda$deprecatedVersionOfArchivingEServiceWithAgreement$45(WebEServiceDetailLifecycleContractTest.java:227)

````


---

### 12. WebEServiceDetailLifecycleContractTest::deprecatedVersionOfArchivingEServiceWithoutAgreement::Verifica etichetta in archiviazione sulla versione obsoleta per un non fruitore

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Etichette della versione] 
Expecting ListN:
  ["obsoleta"]
to contain:
  ["in archiviazione"]
but could not find the following element(s):
  ["in archiviazione"]

	at it.pagopa.interop.suite.contract.WebEServiceDetailLifecycleContractTest.lambda$deprecatedVersionOfArchivingEServiceWithoutAgreement$36(WebEServiceDetailLifecycleContractTest.java:198)

````


---

### 13. WebEServiceDetailAgreementRequestDialogContractTest::deprecatedVersionUpgradeDialogWithoutAttributes::Verifica etichetta del campo ente fruitore nel dialog Aggiorna richiesta

**RESULT**

Il portale etichetta il campo di selezione dell'ente come Seleziona ente. Il prodotto deve usare l'etichetta Ente fruitore per il campo di selezione dell'ente nel dialog.

**PROCEDURE**

Confrontato con FIGMA di riferimento. Nel dialog l'etichetta del campo di selezione dell'ente è Seleziona ente *, mentre il test si aspetta che inizi con Ente fruitore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11831

**ERROR LOG**

````text
java.lang.AssertionError: [Etichetta campo ente fruitore] 
Expecting actual:
  "Seleziona ente *"
to start with:
  "Ente fruitore"

	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$deprecatedVersionUpgradeDialogWithoutAttributes$84(WebEServiceDetailAgreementRequestDialogContractTest.java:418)

````


---

### 14. WebEServiceDetailAgreementRequestDialogContractTest::draftRequestDialogDelegateWithDrafts::Verifica etichetta del campo ente fruitore nel dialog Completa richiesta

**RESULT**

Il portale etichetta il campo di selezione dell'ente come Seleziona ente. Il prodotto deve usare l'etichetta Ente fruitore per il campo di selezione dell'ente nel dialog.

**PROCEDURE**

Confrontato con FIGMA di riferimento. Nel dialog l'etichetta del campo di selezione dell'ente è Seleziona ente *, mentre il test si aspetta che inizi con Ente fruitore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11831

**ERROR LOG**

````text
java.lang.AssertionError: [Etichetta campo ente fruitore] 
Expecting actual:
  "Seleziona ente *"
to start with:
  "Ente fruitore"

	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$draftRequestDialogDelegateWithDrafts$189(WebEServiceDetailAgreementRequestDialogContractTest.java:763)

````


---

### 15. WebEServiceCatalogFeaturedContractTest::featuredTabContractTests::Verifica contratto drawer "Caso d'uso" catalogo E-Service

**RESULT**

Nella sezione in evidenza del catalogo e-service, il drawer dei Caso d'uso non viene trovato nella pagina quando dovrebbe essere aperto

**PROCEDURE**

Verificato lato FE andando sul drawer per uno dei casi d'uso

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11916

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Drawer caso d'uso presente nel DOM] 
Expecting value to be true but was false
	at it.pagopa.interop.suite.contract.WebEServiceCatalogFeaturedContractTest.lambda$featuredTabContractTests$1(WebEServiceCatalogFeaturedContractTest.java:60)

````


---

### 16. WebEServiceCatalogMockContractTest::featuredTabWithoutSuggestions::Verifica titolo della card senza suggerimenti

**RESULT**

L'errore sembra legato a delle race condition della suite di test

**PROCEDURE**

Verificato in locale con successo

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-20379

**ERROR LOG**

````text
java.lang.AssertionError: Mocking results {MOCKED=1, TRANSPORT_ERROR=1}; omitted entries=0; violations=1; missing required mocks=[]; first violations=[Entry[outcome=TRANSPORT_ERROR, method=GET, ruleId=null, detail=BiDi command failed or did not complete]]
	at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
	at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
	at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
	at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:697)
	at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
	at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
	at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
	at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, TRANSPORT_ERROR=1}; omitted entries=0; violations=1; missing required mocks=[]; first violations=[Entry[outcome=TRANSPORT_ERROR, method=GET, ruleId=null, detail=BiDi command failed or did not complete]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:697)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		... 6 more

````


---

### 17. WebEServiceCatalogMockContractTest::featuredTabWithoutSuggestions::Verifica assenza di card di e-service in evidenza

**RESULT**

L'errore sembra legato a delle race condition della suite di test

**PROCEDURE**

Verificato in locale con successo

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-20379

**ERROR LOG**

````text
java.lang.AssertionError: Mocking results {MOCKED=1, TRANSPORT_ERROR=1}; omitted entries=0; violations=1; missing required mocks=[]; first violations=[Entry[outcome=TRANSPORT_ERROR, method=GET, ruleId=null, detail=BiDi command failed or did not complete]]
	at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
	at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
	at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
	at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:697)
	at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
	at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
	at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
	at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, TRANSPORT_ERROR=1}; omitted entries=0; violations=1; missing required mocks=[]; first violations=[Entry[outcome=TRANSPORT_ERROR, method=GET, ruleId=null, detail=BiDi command failed or did not complete]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:697)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		... 6 more

````


---

### 18. WebEServiceDetailAgreementRequestDialogContractTest::requestDialogDelegateWithoutAttributes::Verifica avviso delegante privo degli attributi certificati

**RESULT**

Il messaggio risulta cambiato e il test termina con un KO

**PROCEDURE**

Confrontato con precedente RUN in cui il test è passato con esito positivo

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11914

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Alert del dialog] 
expected: "L’ente selezionato non possiede gli attributi certificati richiesti dall’e-service, seleziona un altro ente."
 but was: "L’ente selezionato non possiede gli attributi certificati richiesti dal tuo e-service, seleziona un altro ente."
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.assertAlert(WebEServiceDetailAgreementRequestDialogContractTest.java:803)
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$requestDialogDelegateWithoutAttributes$19(WebEServiceDetailAgreementRequestDialogContractTest.java:159)

````

</details>
