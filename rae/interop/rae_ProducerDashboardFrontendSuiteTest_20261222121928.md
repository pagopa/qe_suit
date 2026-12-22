# 20261222 Report Analisi Esiti (RAE) ProducerDashboardFrontendSuiteTest QA

| Campo | Valore |
| --- | --- |
| Release | [INTEROP]-2.26-0 RC-3 |
| Scope | PROMO |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-19755 |
| Data e ora | 2026-12-22T12:11:05Z |
| Durata | 00:07:43 |
| Numero KO | 7 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/51053849117/attempts/1 |
| Suite | ProducerDashboardFrontendSuiteTest |
| Ambiente | qa |
| Executor | giuseppe-veldorale |
| Source branch | develop |

### Guida alla compilazione dei campi

- **Result** *(obbligatorio)*: descrivere il motivo del KO e l’esito dell’analisi in modo chiaro e sintetico, senza ripercorrere i singoli passaggi dell’indagine.
- **Procedure** *(obbligatorio)*: documentare passo per passo le verifiche svolte per arrivare al risultato. Se è già stato effettuato un intervento, includere il link alla PR o al ticket relativo.
- **BUG SUITE**: indicare il ticket Jira relativo a un difetto della suite di test. Obbligatorio se non è presente un BUG PRODOTTO, salvo i casi motivati nella nota.
- **BUG PRODOTTO**: indicare il ticket Jira relativo a un difetto del prodotto. Se il problema riguarda componenti esterni (ad esempio SelfCare) e non esiste un ticket, spiegare il motivo nel campo Result. Obbligatorio se non è presente un BUG SUITE, salvo i casi motivati nella nota.

> **Nota:** in assenza di ticket specifici, l’analisi si basa esclusivamente sulle informazioni riportate in **Result** e **Procedure**.

## 3 - KO DOVUTI A BUG DI PRODOTTO NOTI

<details>
<summary>Mostra/nascondi 3 KO</summary>

### 1. WebProducerDashboardDetailNavigationContractTest::changeMonitoringVersion::Aggiornamento del monitoraggio al cambio versione

**RESULT**

Il cambio di versione non mantiene attiva la tab Monitoraggio, nonostante la selezione della nuova versione. Il difetto PIN-11847 permane. La verifica successiva del contatore delle richieste di fruizione non è raggiunta e non costituisce un ulteriore KO.

**PROCEDURE**

È stato confront    È stato confrontato il KO del cambio versione con la run DEV dell’11/12 e con il retest QA. Sono stati verificati il punto di arresto nello stack trace, le richieste del descrittore 2 e la condizione sulla tab selezionata, separando il caricamento dei dati dal mantenimento del contesto.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11847

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Il cambio versione deve preservare la tab Monitoraggio] 
Expecting value to be true but was false
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$changeMonitoringVersion$56(WebProducerDashboardDetailNavigationContractTest.java:480)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$changeMonitoringVersion$57(WebProducerDashboardDetailNavigationContractTest.java:473)

````


---

### 2. WebProducerDashboardDetailNavigationContractTest::navigateToFullConsumerSaturation::Accesso a tutti i consumi previsti per fruitore

**RESULT**

La lista completa viene raggiunta, ma al ritorno tramite breadcrumb il monitoraggio atteso non viene ripristinato entro 20 secondi. Il flusso di navigazione non preserva il contesto di provenienza, in coerenza con il difetto noto PIN-11842.

**PROCEDURE**

È stato analizzato il punto di interruzione del flusso di navigazione e confrontato con la run precedente e con PIN-11842. Le evidenze sono state esaminate distinguendo l’accesso alla lista completa dei consumi dal successivo ritorno tramite breadcrumb, per circoscrivere il KO alla conservazione del contesto di monitoraggio.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11842

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.
ProducerEServiceMonitoringPage not loaded
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerEServiceMonitoringPage.assertLoaded(ProducerEServiceMonitoringPage.java:126)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy221.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToFullConsumerSaturation$17(WebProducerDashboardDetailNavigationContractTest.java:219)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToFullConsumerSaturation$18(WebProducerDashboardDetailNavigationContractTest.java:208)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <false> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 11 more

````


---

### 3. WebProducerDashboardDetailNavigationContractTest::navigateToPurposesFromPreview::Accesso alle finalità del fruitore dalla anteprima

**RESULT**

Il dettaglio delle finalità viene raggiunto, ma al ritorno non viene ripristinata la pagina di monitoraggio attesa entro 20 secondi. Il comportamento è coerente con PIN-11842 e interessa anche questo percorso di navigazione. Non si evidenzia un KO relativo alla rappresentazione delle finalità.

**PROCEDURE**

È stato confrontato il KO del 22 dicembre con il precedente RAE e con le evidenze di PIN-11842. L’analisi ha separato la consultazione delle finalità dal ritorno al monitoraggio, escludendo che il fallimento osservato sia riconducibile alla rappresentazione dei dati delle finalità.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11842

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.
ProducerEServiceMonitoringPage not loaded
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerEServiceMonitoringPage.assertLoaded(ProducerEServiceMonitoringPage.java:126)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy221.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToPurposesFromPreview$22(WebProducerDashboardDetailNavigationContractTest.java:254)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToPurposesFromPreview$23(WebProducerDashboardDetailNavigationContractTest.java:241)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <false> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 11 more

````

</details>

## 0 - KO DOVUTI A BUG DI SUITE NOTI

<details>
<summary>Mostra/nascondi 0 KO</summary>

Nessun fallimento.

</details>

## 4 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 4 KO</summary>

### 1. WebProducerDashboardDetailNavigationContractTest::navigateToArchivingConsumers::Accesso ai fruitori della versione in archiviazione

<table>
<tbody><tr><td width="100%">
<details>
<summary><strong>⚠️ Corrispondenza storica da validare · 2 evidenze da verificare</strong></summary>
<p>L’analisi è stata recuperata da una RAE precedente. Verificare le differenze prima di confermarla.</p>
<p><strong>1. Posizione dello stack modificata</strong></p>
<p>Storico QA: <code>697</code> &nbsp; Log corrente: <code>731</code></p>
<p><strong>2. Posizione dello stack modificata</strong></p>
<p>Storico QA: <code>55</code> &nbsp; Log corrente: <code>65</code></p>
</details>
</td></tr></tbody>
</table>

**RESULT**

La lista dei fruitori della versione in archiviazione viene raggiunta, ma il ritorno non ripristina il monitoraggio della versione di provenienza entro 20 secondi. Il comportamento è coerente con PIN-11842 anche nel percorso di archiviazione (D10). Non si rilevano difformità di intestazione o paginazione in questo KO.

**PROCEDURE**

È stato analizzato il fallimento nel percorso di consultazione dei fruitori della versione in archiviazione (D10), confrontandolo con i due KO di navigazione riconducibili a PIN-11842. Le evidenze sono state distinte da quelle relative alla presentazione e alla paginazione della lista, per individuare la fase del flusso interessata dal difetto.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11842

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.
ProducerEServiceMonitoringPage not loaded
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerEServiceMonitoringPage.assertLoaded(ProducerEServiceMonitoringPage.java:126)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy221.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToArchivingConsumers$32(WebProducerDashboardDetailNavigationContractTest.java:343)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToArchivingConsumers$33(WebProducerDashboardDetailNavigationContractTest.java:331)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=8}; omitted entries=0; violations=0; missing required mocks=[monitoring-metrics-2, monitoring-saturation-2-0-5-PERCENTAGE_DESC]; first violations=[]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:731)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:65)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=8}; omitted entries=0; violations=0; missing required mocks=[monitoring-metrics-2, monitoring-saturation-2-0-5-PERCENTAGE_DESC]; first violations=[]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:731)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <false> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 11 more

````


---

### 2. WebProducerDashboardContractTest::producerDashboardContract::La panoramica rappresenta le sezioni e le metriche restituite dal BFF

<table>
<tbody><tr><td width="100%">
<details>
<summary><strong>⚠️ Corrispondenza storica da validare · 5 evidenze da verificare</strong></summary>
<p>L’analisi è stata recuperata da una RAE precedente. Verificare le differenze prima di confermarla.</p>
<p><strong>1. Variazione da verificare</strong></p>
<p>Storico QA: <code>&quot;30/12/2026</code> &nbsp; Log corrente: <code>&quot;31/12/2026</code></p>
<p><strong>2. Variazione da verificare</strong></p>
<p>Storico QA: <code>&quot;05/01/2027</code> &nbsp; Log corrente: <code>&quot;06/01/2027</code></p>
<p><strong>3. Variazione da verificare</strong></p>
<p>Storico QA: <code>&quot;20/01/2027</code> &nbsp; Log corrente: <code>&quot;21/01/2027</code></p>
<p><strong>4. Variazione da verificare</strong></p>
<p>Storico QA: <code>&quot;04/02/2027</code> &nbsp; Log corrente: <code>&quot;05/02/2027</code></p>
<p><strong>5. Variazione da verificare</strong></p>
<p>Storico QA: <code>&quot;21/02/2027</code> &nbsp; Log corrente: <code>&quot;22/02/2027</code></p>
</details>
</td></tr></tbody>
</table>

**RESULT**

Le singole versioni sono indicate come «Versione 1» e «Versione 2» invece del solo numero previsto dal design. La difformità di presentazione PIN-11909 permane. La descrizione della sezione e la dicitura «Tutte le versioni» risultano corrette: PIN-11849 resta validato.

**PROCEDURE**

Sono state confrontate le diciture effettive riportate nell’esito del test con quelle attese dal design Figma e con la conferma del team riportata in PIN-11909. L’analisi ha distinto la rappresentazione delle singole versioni da quella dell’intero e-service, valutando separatamente gli elementi già corretti in PIN-11849.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11909

**ERROR LOG**

````text
org.assertj.core.error.AssertJMultipleFailuresError: 
Multiple Failures (1 failure)
-- failure 1 --
[Archiving rows distinguish whole e-services and versions, with dates and countdowns] 
Expecting actual:
  [["Catasto", "Tutte le versioni", "6", "31/12/2026 tra 9 giorni"],
    ["Tributi", "Versione 2", "5", "06/01/2027 tra 15 giorni"],
    ["Toponomastica", "Versione 1", "2", "21/01/2027 tra 30 giorni"],
    ["Edilizia", "Tutte le versioni", "3", "05/02/2027 tra 45 giorni"],
    ["Archivio", "Versione 2", "4", "22/02/2027 tra 62 giorni"]]
to contain exactly (and in same order):
  [["Catasto", "Tutte le versioni", "6", "31/12/2026 tra 9 giorni"],
    ["Tributi", "2", "5", "06/01/2027 tra 15 giorni"],
    ["Toponomastica", "1", "2", "21/01/2027 tra 30 giorni"],
    ["Edilizia", "Tutte le versioni", "3", "05/02/2027 tra 45 giorni"],
    ["Archivio", "2", "4", "22/02/2027 tra 62 giorni"]]
but some elements were not found:
  [["Tributi", "2", "5", "06/01/2027 tra 15 giorni"],
    ["Toponomastica", "1", "2", "21/01/2027 tra 30 giorni"],
    ["Archivio", "2", "4", "22/02/2027 tra 62 giorni"]]
and others were not expected:
  [["Tributi", "Versione 2", "5", "06/01/2027 tra 15 giorni"],
    ["Toponomastica", "Versione 1", "2", "21/01/2027 tra 30 giorni"],
    ["Archivio", "Versione 2", "4", "22/02/2027 tra 62 giorni"]]
at WebProducerDashboardContractTest.assertArchivingEServices(WebProducerDashboardContractTest.java:349)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardContractTest.lambda$contractScenarios$5(WebProducerDashboardContractTest.java:104)

````


---

### 3. WebProducerMonitoringArchivingContractTest::renderSingleArchivingConsumerResultCount::D10 - Contatore con un solo risultato (PIN-11908)

<table>
<tbody><tr><td width="100%">
<details>
<summary><strong>⚠️ Corrispondenza storica da validare · 1 evidenza da verificare</strong></summary>
<p>L’analisi è stata recuperata da una RAE precedente. Verificare le differenze prima di confermarla.</p>
<p>Le informazioni storiche disponibili non consentono di confermare automaticamente l’equivalenza del KO.</p>
</details>
</td></tr></tbody>
</table>

**RESULT**

Il contatore mostra «1 risultati» anziché «1 risultato». La difformità testuale PIN-11908 permane; la correzione è stata pianificata per una release successiva alla 2.26. Il difetto è distinto da PIN-11859, le cui verifiche di presentazione risultano superate.

**PROCEDURE**

È stato confrontato il valore effettivo del contatore rilevato nella run del 22 dicembre con il valore atteso e con l’evidenza del RAE precedente. L’analisi ha ricondotto la difformità di concordanza grammaticale a PIN-11908, distinguendola dalle verifiche indipendenti di intestazione e paginazione associate a PIN-11859.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11908

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [PIN-11908 - singular count] 
expected: "1 risultato"
 but was: "1 risultati"
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$renderSingleArchivingConsumerResultCount$1(WebProducerMonitoringArchivingContractTest.java:82)

````


---

### 4. WebProducerEServiceMonitoringContractTest::renderSinglePendingRequests::D3/D7 - Concordanza richiesta

<table>
<tbody><tr><td width="100%">
<details>
<summary><strong>⚠️ Corrispondenza storica da validare · 1 evidenza da verificare</strong></summary>
<p>L’analisi è stata recuperata da una RAE precedente. Verificare le differenze prima di confermarla.</p>
<p>Le informazioni storiche disponibili non consentono di confermare automaticamente l’equivalenza del KO.</p>
</details>
</td></tr></tbody>
</table>

**RESULT**

La card di cambio stima (D3) utilizza correttamente il singolare; nella card di richiesta di fruizione (D7) compare ancora «richieste» anziché «richiesta». La correzione di PIN-11855 resta parziale e il difetto non è validato.

**PROCEDURE**

È stato analizzato l’unico scostamento rilevato nello scenario con una sola richiesta, confrontando le evidenze delle due card con il precedente RAE e con PIN-11855. Il confronto ha consentito di distinguere la concordanza corretta nella card di cambio stima da quella ancora difforme nella card di richiesta di fruizione.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11855

**ERROR LOG**

````text
org.assertj.core.error.AssertJMultipleFailuresError: 
Multiple Failures (1 failure)
-- failure 1 --
[D7 request unit] 
expected: "richiesta"
 but was: "richieste"
at WebProducerEServiceMonitoringContractTest.lambda$pendingRequestScenario$1(WebProducerEServiceMonitoringContractTest.java:83)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerEServiceMonitoringContractTest.lambda$pendingRequestScenario$2(WebProducerEServiceMonitoringContractTest.java:77)

````

</details>
