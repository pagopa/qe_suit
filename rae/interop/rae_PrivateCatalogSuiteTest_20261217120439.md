# 20261217 Report Analisi Esiti (RAE) PrivateCatalogSuiteTest QA

| Campo | Valore |
| --- | --- |
| Release | [INTEROP]-2.26.0 |
| Scope | PROMO |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-19657 |
| Data e ora | 2026-12-17T11:55:01Z |
| Durata | 00:08:56 |
| Numero KO | 22 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/50046627888/attempts/1 |
| Suite | PrivateCatalogSuiteTest |
| Ambiente | qa |
| Executor | igorcortese-apprendo |
| Source branch | feature/QA-19657 |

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

## 22 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 22 KO</summary>

### 1. WebEServiceDetailAgreementRequestDialogContractTest::activeAgreementsViewRequestDialog::Verifica etichetta del campo ente fruitore nel dialog Visualizza richiesta

**RESULT**

Il portale etichetta il campo di selezione dell'ente come Seleziona ente. Il prodotto deve usare l'etichetta Ente fruitore per il campo di selezione dell'ente nel dialog.

**PROCEDURE**

Confrontato con Figma di riferimento. Nel dialog l'etichetta del campo di selezione dell'ente è Seleziona ente *, mentre il test si aspetta che inizi con Ente fruitore.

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

### 2. WebEServiceDetailLifecycleContractTest::archivingDeprecatedVersionNotConsumer::Verifica etichetta in archiviazione della versione

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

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

### 3. WebEServiceDetailAgreementRequestDialogContractTest::archivingDeprecatedVersionUpgradeDialog::Verifica etichetta in archiviazione della versione per il fruitore

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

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

### 4. WebEServiceDetailAgreementRequestDialogContractTest::archivingEServiceDeprecatedVersionViewRequestDialog::Verifica etichetta in archiviazione sulla versione obsoleta di e-service in archiviazione

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione (attiva o obsoleta) quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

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

### 5. WebEServiceDetailAgreementRequestDialogContractTest::archivingEServiceDeprecatedVersionViewRequestDialog::Verifica avviso sulla versione obsoleta di e-service in archiviazione per il fruitore con più richieste

**RESULT**

Il test fallisce poichè non trova la chip su cui verificare il tooltip. Attualmente in luogo della chip testuale è presente un'icona.

**PROCEDURE**

Confrontato con FIGMA di riferimento e costatata impossibilità di ricerca della chip data assenza

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Avvisi della pagina] 
Expecting any elements of:
  ["Questo e-service è in fase di archiviazione e sarà archiviato il giorno 17/01/2027."]
to match given predicate but none did.
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$archivingEServiceDeprecatedVersionViewRequestDialog$155(WebEServiceDetailAgreementRequestDialogContractTest.java:626)

````


---

### 6. WebEServiceDetailAgreementRequestDialogContractTest::archivingEServiceViewRequestDialog::Verifica etichetta in archiviazione sull’e-service in archiviazione

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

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

### 7. WebEServiceDetailLifecycleContractTest::archivingEServiceWithAgreement::Verifica etichetta in archiviazione della versione attiva per il fruitore

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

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

### 8. WebEServiceDetailLifecycleContractTest::archivingEServiceWithoutAgreement::Verifica etichetta in archiviazione della versione attiva per un non fruitore

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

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

### 9. WebEServiceDetailAgreementRequestContractTest::checkCertifiedRequirementMissingOnCatalog::Verifica messaggio nessun attributo posseduto (rosso)

**RESULT**

Il portale usa un testo diverso da quello previsto per il requisito non soddisfatto. Il prodotto deve mostrare nella card del requisito il messaggio Per ora non possiedi nessuno di questi attributi.

**PROCEDURE**

Confrontato con FIGMA di riferimento e costatata discrepanza tra i campi.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11890

**ERROR LOG**

````text
java.lang.AssertionError: [Card dei requisiti] 
Expecting any elements of:
  ["Requisito 1 | Attributi Certificati
Per ora non possiedi nessuno degli attributi indicati
attribute-6bfa56a1-39d3-4803-bff1-9d085805669e-CERTIFIED
OPPURE
attribute-e79bdf7b-7728-4438-b554-bd888cb8b08a-CERTIFIED"]
to match given predicate but none did.
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestContractTest.assertRequirementHint(WebEServiceDetailAgreementRequestContractTest.java:237)
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestContractTest.lambda$checkCertifiedRequirementMissingOnCatalog$16(WebEServiceDetailAgreementRequestContractTest.java:207)

````


---

### 10. WebEServiceDetailAgreementRequestContractTest::checkCertifiedRequirementOwnedOnCatalog::Verifica messaggio attributo posseduto (verde)

**RESULT**

Il portale usa un testo diverso da quello previsto per il requisito soddisfatto. Il prodotto deve mostrare nella card del requisito il messaggio Possiedi almeno uno di questi attributi.

**PROCEDURE**

Confrontato con FIGMA di riferimento e costatata discrepanza tra i campi.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11891

**ERROR LOG**

````text
java.lang.AssertionError: [Card dei requisiti] 
Expecting any elements of:
  ["Requisito 1 | Attributi Certificati
Possiedi almeno uno dei seguenti attributi
attribute-38c7142d-91a3-495f-b475-f77ec4c74ef3-CERTIFIED
OPPURE
attribute-4a7f9198-b8e9-4b67-90ad-092abb4cb6e6-CERTIFIED"]
to match given predicate but none did.
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestContractTest.assertRequirementHint(WebEServiceDetailAgreementRequestContractTest.java:237)
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestContractTest.lambda$checkCertifiedRequirementOwnedOnCatalog$14(WebEServiceDetailAgreementRequestContractTest.java:185)

````


---

### 11. WebEServiceDetailTabsContractTest::checkGeneralInfoTabOnCatalog::Verifica intestazione della versione con numero e stato

**RESULT**

Il portale visualizza il titolo della sezione versione tutto in maiuscolo (VERSIONE). Il prodotto deve mostrare il titolo come Versione, con la sola iniziale maiuscola.

**PROCEDURE**

Confrontato con FIGMA di riferimento e costatata discrepanza tra i campi; versione viene letto come VERSIONE, mentre il test si aspetta Versione.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11793

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Titolo della versione] 
expected: "Versione"
 but was: "VERSIONE"
	at it.pagopa.interop.suite.contract.WebEServiceDetailTabsContractTest.lambda$checkGeneralInfoTabOnCatalog$1(WebEServiceDetailTabsContractTest.java:78)

````


---

### 12. WebEServiceDetailTabsContractTest::checkGeneralInfoTabOnCatalog::Verifica impostazioni di delega

**RESULT**

Nella tab Informazioni generali il portale non mostra il campo Consenti la fruizione con delega con il relativo valore. Il prodotto deve visualizzare la voce Consenti la fruizione con delega con il suo valore nelle impostazioni di delega dell'e-service.

**PROCEDURE**

Confrontato con FIGMA di riferimento e costata differenza nelle due sezioni.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11764

**ERROR LOG**

````text
java.lang.AssertionError: [Consenti la fruizione con delega] 
Expecting not blank but was: null
	at it.pagopa.interop.suite.contract.WebEServiceDetailTabsContractTest.lambda$checkGeneralInfoTabOnCatalog$7(WebEServiceDetailTabsContractTest.java:107)

````


---

### 13. WebEServiceDetailTabsContractTest::checkPurposeTemplatesTabWithLinkedTemplateOnCatalog::Verifica apertura del drawer Filtri avanzati dei template finalità

**RESULT**

Il portale etichetta il filtro come Destinatario. Il prodotto deve usare l'etichetta Ente destinatario nel drawer Filtri avanzati dei template finalità.

**PROCEDURE**

Confrontato con FIGMA di riferimento e costatata discrepanza: il filtro è etichettato Destinatario, mentre il test si aspetta Ente destinatario.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11780

**ERROR LOG**

````text
java.lang.AssertionError: Expected Ente destinatario found Destinatario
	at it.frontend.e2e.framework.web.capability.impl.ReadableImpl.readAndAssert(ReadableImpl.java:35)
	at java.base/java.lang.invoke.MethodHandle.invokeWithArguments(MethodHandle.java:732)
	at it.frontend.e2e.framework.core.capability.handler.AbstractCapabilityHandler.handle(AbstractCapabilityHandler.java:73)
	at it.frontend.e2e.framework.core.capability.dispatcher.DefaultCapabilityDispatcher.dispatch(DefaultCapabilityDispatcher.java:33)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.resolveCapabilityMethod(DefaultBinderInvocationHandler.java:82)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:62)
	at jdk.proxy2/jdk.proxy2.$Proxy280.readAndAssert(Unknown Source)
	at it.pagopa.interop.suite.contract.WebEServiceDetailTabsContractTest.lambda$checkPurposeTemplatesTabWithLinkedTemplateOnCatalog$25(WebEServiceDetailTabsContractTest.java:292)

````


---

### 14. WebEServiceDetailLifecycleContractTest::deprecatedVersionOfArchivingEServiceWithAgreement::Verifica etichetta in archiviazione sulla versione obsoleta per il fruitore

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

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

### 15. WebEServiceDetailLifecycleContractTest::deprecatedVersionOfArchivingEServiceWithAgreement::Verifica testo completo dell’avviso sulla versione obsoleta di e-service in archiviazione per il fruitore

**RESULT**

Il test fallisce poichè non trova la chip su cui verificare il tooltip. Attualmente in luogo della chip testuale è presente un'icona.

**PROCEDURE**

Confrontato con FIGMA di riferimento e costatata impossibilità di ricerca della chip data assenza

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11889

**ERROR LOG**

````text
java.lang.AssertionError: [Avvisi della pagina] 
Expecting any elements of:
  ["Questo e-service è in fase di archiviazione e sarà archiviato il giorno 17/01/2027."]
to match given predicate but none did.
	at it.pagopa.interop.suite.contract.WebEServiceDetailLifecycleContractTest.lambda$deprecatedVersionOfArchivingEServiceWithAgreement$45(WebEServiceDetailLifecycleContractTest.java:227)

````


---

### 16. WebEServiceDetailLifecycleContractTest::deprecatedVersionOfArchivingEServiceWithoutAgreement::Verifica etichetta in archiviazione sulla versione obsoleta per un non fruitore

**RESULT**

Il portale, per una versione di un e-service in fase di archiviazione, mostra solo l'etichetta di stato e non aggiunge l'etichetta in archiviazione che è stata sostituita da un'icona. Il prodotto deve visualizzare l'etichetta testuale in archiviazione accanto allo stato della versione quando l'e-service o la versione è in fase di archiviazione.

**PROCEDURE**

Confrontato con Figma di riferimento. Sull'e-service in fase di archiviazione la versione mostra solo l'etichetta di stato: l'etichetta in archiviazione attesa non è presente, al suo posto è presente un'icona di archiviazione.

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

### 17. WebEServiceDetailAgreementRequestDialogContractTest::deprecatedVersionUpgradeDialogWithoutAttributes::Verifica etichetta del campo ente fruitore nel dialog Aggiorna richiesta

**RESULT**

Il portale etichetta il campo di selezione dell'ente come Seleziona ente. Il prodotto deve usare l'etichetta Ente fruitore per il campo di selezione dell'ente nel dialog.

**PROCEDURE**

Confrontato con FIGMA di riferimento. Nel dialog l'etichetta del campo di selezione dell'ente è Seleziona ente *, mentre il test si aspetta che inizi con Ente fruitore.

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

### 18. WebEServiceDetailAgreementRequestDialogContractTest::draftRequestDialogDelegateWithDrafts::Verifica etichetta del campo ente fruitore nel dialog Completa richiesta

**RESULT**

Il portale etichetta il campo di selezione dell'ente come Seleziona ente. Il prodotto deve usare l'etichetta Ente fruitore per il campo di selezione dell'ente nel dialog.

**PROCEDURE**

Confrontato con FIGMA di riferimento. Nel dialog l'etichetta del campo di selezione dell'ente è Seleziona ente *, mentre il test si aspetta che inizi con Ente fruitore.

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

### 19. WebEServiceDetailAgreementRequestDialogContractTest::draftRequestDialogDelegateWithDrafts::Verifica titolo del dialog Completa richiesta

**RESULT**

Il portale tronca il titolo del dialog a Completa richiesta di fruizione. Il prodotto deve mostrare il titolo completo Completa richiesta di fruizione dell’e-service.

**PROCEDURE**

Confrontato con FIGMA di riferimento e costata discrepanza tra le due label

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11894

**ERROR LOG**

````text
java.lang.AssertionError: Expected Completa richiesta di fruizione dell’e-service found Completa richiesta di fruizione
	at it.frontend.e2e.framework.web.capability.impl.ReadableImpl.readAndAssert(ReadableImpl.java:35)
	at java.base/java.lang.invoke.MethodHandle.invokeWithArguments(MethodHandle.java:732)
	at it.frontend.e2e.framework.core.capability.handler.AbstractCapabilityHandler.handle(AbstractCapabilityHandler.java:73)
	at it.frontend.e2e.framework.core.capability.dispatcher.DefaultCapabilityDispatcher.dispatch(DefaultCapabilityDispatcher.java:33)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.resolveCapabilityMethod(DefaultBinderInvocationHandler.java:82)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:62)
	at jdk.proxy2/jdk.proxy2.$Proxy280.readAndAssert(Unknown Source)
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$draftRequestDialogDelegateWithDrafts$185(WebEServiceDetailAgreementRequestDialogContractTest.java:754)

````


---

### 20. WebEServiceDetailAgreementRequestDialogContractTest::draftRequestDialogDelegateWithOneDraft::Verifica descrizione per il delegato con una richiesta in bozza

**RESULT**

Il portale mostra la descrizione generica anche quando l'utente ha ricevuto deleghe in fruizione, senza distinguere il caso del delegato. Il prodotto deve mostrare al delegato la descrizione Seleziona il tuo ente o un ente da cui hai ricevuto una delega. L’ente deve possedere gli attributi certificati richiesti dall’e-service.

**PROCEDURE**

Per un utente delegato il dialog mostra la descrizione Seleziona per chi vuoi creare la richiesta di fruizione dell’e-service &lt;nome&gt;., mentre il test si aspetta Seleziona il tuo ente o un ente da cui hai ricevuto una delega. L’ente deve possedere gli attributi certificati richiesti dall’e-service.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11895

**ERROR LOG**

````text
java.lang.AssertionError: Expected Seleziona il tuo ente o un ente da cui hai ricevuto una delega. L’ente deve possedere gli attributi certificati richiesti dall’e-service. found Seleziona per chi vuoi creare la richiesta di fruizione dell’e-service eservice-1b4oTCXmD6WYJAG.
	at it.frontend.e2e.framework.web.capability.impl.ReadableImpl.readAndAssert(ReadableImpl.java:35)
	at java.base/java.lang.invoke.MethodHandle.invokeWithArguments(MethodHandle.java:732)
	at it.frontend.e2e.framework.core.capability.handler.AbstractCapabilityHandler.handle(AbstractCapabilityHandler.java:73)
	at it.frontend.e2e.framework.core.capability.dispatcher.DefaultCapabilityDispatcher.dispatch(DefaultCapabilityDispatcher.java:33)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.resolveCapabilityMethod(DefaultBinderInvocationHandler.java:82)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:62)
	at jdk.proxy2/jdk.proxy2.$Proxy280.readAndAssert(Unknown Source)
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$draftRequestDialogDelegateWithOneDraft$179(WebEServiceDetailAgreementRequestDialogContractTest.java:729)

````


---

### 21. WebEServiceDetailAgreementRequestDialogContractTest::ownEServiceRequestDialogDelegateWithoutAttributes::Verifica avviso delegante privo degli attributi del proprio e-service

**RESULT**

Il portale usa lo stesso avviso previsto per gli e-service di altri enti e non distingue il caso dell'e-service proprio. Quando l'e-service appartiene all'ente dell'utente, il prodotto deve mostrare l'avviso L’ente selezionato non possiede gli attributi certificati richiesti dal tuo e-service, seleziona un altro ente.

**PROCEDURE**

Selezionando un delegante privo degli attributi su un e-service proprio, l'avviso del dialog è L’ente selezionato non possiede gli attributi certificati richiesti dall’e-service, seleziona un altro ente., mentre il test si aspetta ... richiesti dal tuo e-service, seleziona un altro ente.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11836

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Alert del dialog] 
expected: "L’ente selezionato non possiede gli attributi certificati richiesti dal tuo e-service, seleziona un altro ente."
 but was: "L’ente selezionato non possiede gli attributi certificati richiesti dall’e-service, seleziona un altro ente."
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.assertAlert(WebEServiceDetailAgreementRequestDialogContractTest.java:803)
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$ownEServiceRequestDialogDelegateWithoutAttributes$43(WebEServiceDetailAgreementRequestDialogContractTest.java:266)

````


---

### 22. WebEServiceDetailAgreementRequestDialogContractTest::requestDialogDelegateDescription::Verifica descrizione per il delegato

**RESULT**

Il portale mostra la descrizione generica anche quando l'utente ha ricevuto deleghe in fruizione, senza distinguere il caso del delegato. Il prodotto deve mostrare al delegato la descrizione Seleziona il tuo ente o un ente da cui hai ricevuto una delega. L’ente deve possedere gli attributi certificati richiesti dall’e-service.

**PROCEDURE**

Per un utente delegato il dialog mostra la descrizione Seleziona per chi vuoi creare la richiesta di fruizione dell’e-service &lt;nome&gt;., mentre il test si aspetta Seleziona il tuo ente o un ente da cui hai ricevuto una delega. L’ente deve possedere gli attributi certificati richiesti dall’e-service.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11895

**ERROR LOG**

````text
java.lang.AssertionError: Expected Seleziona il tuo ente o un ente da cui hai ricevuto una delega. L’ente deve possedere gli attributi certificati richiesti dall’e-service. found Seleziona per chi vuoi creare la richiesta di fruizione dell’e-service eservice-9IRAOloG5vOxfcg.
	at it.frontend.e2e.framework.web.capability.impl.ReadableImpl.readAndAssert(ReadableImpl.java:35)
	at java.base/java.lang.invoke.MethodHandle.invokeWithArguments(MethodHandle.java:732)
	at it.frontend.e2e.framework.core.capability.handler.AbstractCapabilityHandler.handle(AbstractCapabilityHandler.java:73)
	at it.frontend.e2e.framework.core.capability.dispatcher.DefaultCapabilityDispatcher.dispatch(DefaultCapabilityDispatcher.java:33)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.resolveCapabilityMethod(DefaultBinderInvocationHandler.java:82)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:62)
	at jdk.proxy2/jdk.proxy2.$Proxy280.readAndAssert(Unknown Source)
	at it.pagopa.interop.suite.contract.WebEServiceDetailAgreementRequestDialogContractTest.lambda$requestDialogDelegateDescription$11(WebEServiceDetailAgreementRequestDialogContractTest.java:125)

````

</details>
