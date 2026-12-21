# 20261221 Report Analisi Esiti (RAE) ProducerDashboardFrontendSuiteTest QA

| Campo | Valore |
| --- | --- |
| Release | [INTEROP]-2.26-0 RC-2 |
| Scope | NIGHTLY |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-19755 |
| Data e ora | 2026-12-21T16:44:22Z |
| Durata | 00:08:08 |
| Numero KO | 9 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/50849168990/attempts/1 |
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

## 9 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 9 KO</summary>

### 1. WebProducerDashboardDetailNavigationContractTest::changeMonitoringVersion::Aggiornamento del monitoraggio al cambio versione

**RESULT**

Il precedente blocco sul selettore del cambio versione è superato. Nella run QA il controllo «Il cambio versione deve preservare la tab Monitoraggio» restituisce false (riga 480); le richieste del descrittore 2 sono osservate. Il comportamento non conserva la tab come richiesto. PIN-11847 permane; la verifica successiva del contatore D7 non è raggiunta e non può essere dichiarata fallita.

**PROCEDURE**

È stato confrontato il KO del cambio versione con la run DEV dell’11/12 e con il retest QA. Sono stati verificati il punto di arresto nello stack trace, le richieste del descrittore 2 e la condizione sulla tab selezionata, separando il caricamento dei dati dal mantenimento del contesto.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11847

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Il cambio versione deve preservare la tab Monitoraggio] 
Expecting value to be true but was false
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$changeMonitoringVersion$56(WebProducerDashboardDetailNavigationContractTest.java:480)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$changeMonitoringVersion$57(WebProducerDashboardDetailNavigationContractTest.java:473)

````


---

### 2. WebProducerMonitoringSaturationContractTest::changePageAndSize::Paginazione della lista dei consumi per fruitore

**RESULT**

La lista iniziale viene caricata, ma Pagination.goNext non trova i controlli previsti. Le richieste con offset=10 e limit=24 non vengono eseguite; le assenze dei mock sono conseguenze del blocco. Difetto di prodotto PIN-11906, già riprodotto manualmente; non è una violazione OpenAPI.

**PROCEDURE**

Confrontati lo stack trace e i mock attesi con il caso di riproduzione manuale QA di PIN-11906: lista D9 con oltre dieci fruitori e tentativo di avanzamento pagina. Verificata la causa primaria prima delle asserzioni di chiusura del mocking.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11906

**ERROR LOG**

````text
java.util.NoSuchElementException: Paginazione incompleta: attesi i pulsanti precedente, pagina e successivo.
	at it.pagopa.infrastructure.suit.component.Pagination.requirePaginationButtons(Pagination.java:99)
	at it.pagopa.infrastructure.suit.component.Pagination.nextBtn(Pagination.java:22)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy245.nextBtn(Unknown Source)
	at it.pagopa.infrastructure.suit.component.Pagination.goNext(Pagination.java:39)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy245.goNext(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringSaturationContractTest.lambda$changePageAndSize$14(WebProducerMonitoringSaturationContractTest.java:164)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=2}; omitted entries=0; violations=0; missing required mocks=[list-monitoring_saturation-3-10-10-PERCENTAGE_ASC, list-monitoring_saturation-3-0-24-PERCENTAGE_ASC]; first violations=[]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:697)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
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
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=2}; omitted entries=0; violations=0; missing required mocks=[list-monitoring_saturation-3-10-10-PERCENTAGE_ASC, list-monitoring_saturation-3-0-24-PERCENTAGE_ASC]; first violations=[]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:697)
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

````


---

### 3. WebProducerDashboardDetailNavigationContractTest::navigateToArchivingConsumers::Accesso ai fruitori della versione in archiviazione

**RESULT**

La lista dei fruitori viene raggiunta; il timeout avviene al ritorno (assertLoaded, riga 343). Le richieste monitoring-metrics-2 e monitoring-saturation-2 non risultano eseguite. Evidenza coerente con PIN-11842, esteso al percorso D10; il log non attesta direttamente la tab selezionata e il percorso specifico resta da confermare manualmente. Non è attribuito a PIN-11839 o PIN-11859.

**PROCEDURE**

Ricostruito il flusso D10 nel codice del test: apertura della lista, verifica del path e delle righe, click sul breadcrumb Gestisci e-service diretto al descriptor precedente e verifica del monitoraggio. Confrontato con PIN-11842 e i mock del descriptor 2.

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
	at jdk.proxy2/jdk.proxy2.$Proxy222.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToArchivingConsumers$32(WebProducerDashboardDetailNavigationContractTest.java:343)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToArchivingConsumers$33(WebProducerDashboardDetailNavigationContractTest.java:331)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=8}; omitted entries=0; violations=0; missing required mocks=[monitoring-metrics-2, monitoring-saturation-2-0-5-PERCENTAGE_DESC]; first violations=[]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:697)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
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
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:697)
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

### 4. WebProducerDashboardDetailNavigationContractTest::navigateToFullConsumerSaturation::Accesso a tutti i consumi previsti per fruitore

**RESULT**

Le verifiche della lista sono raggiunte. Il KO avviene al ritorno: ProducerEServiceMonitoringPage.assertLoaded va in timeout dopo 20 secondi (riga 219), coerentemente con la perdita della tab Monitoraggio riprodotta manualmente in DEV. Il log QA non mostra direttamente quale tab sia selezionata; l’evidenza manuale supporta PIN-11842. Non alterare l’asserzione di ritorno.

**PROCEDURE**

È stato ricostruito il percorso dal monitoraggio alla lista completa e il punto di arresto dopo il click sul breadcrumb Gestisci e-service. Sono stati confrontati il retest successivo alla correzione degli XPath e la riproduzione manuale DEV dell’11/12 documentata in PIN-11842, distinguendo la navigazione di andata dal ritorno.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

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
	at jdk.proxy2/jdk.proxy2.$Proxy222.assertLoaded(Unknown Source)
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

### 5. WebProducerDashboardDetailNavigationContractTest::navigateToPurposesFromPreview::Accesso alle finalità del fruitore dalla anteprima

**RESULT**

Il dettaglio viene raggiunto; il timeout di 20 secondi riguarda ProducerEServiceMonitoringPage.assertLoaded dopo il breadcrumb (riga 254), non la data delle finalità. Il KO è coerente con PIN-11842, già riprodotto manualmente sulla lista completa; la tab effettiva di questo specifico percorso non è direttamente attestata dal log né da una riproduzione manuale separata. Il precedente PIN-11838 non è la causa di questo KO.

**PROCEDURE**

È stato ricostruito il percorso dall’anteprima al dettaglio delle finalità e il ritorno con breadcrumb, confrontando il nuovo stack trace con il precedente errore di rendering PIN-11838. È stata confrontata la perdita del contesto con il percorso della lista completa riprodotto manualmente in DEV per PIN-11842.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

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
	at jdk.proxy2/jdk.proxy2.$Proxy222.assertLoaded(Unknown Source)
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


---

### 6. WebProducerEServiceMonitoringContractTest::paginateCompleteConsumerListFromPreview::Paginazione nella lista completa raggiunta dall'anteprima

**RESULT**

Dopo l’accesso alla lista completa non sono disponibili i controlli di paginazione attesi. Non si raggiungono le richieste della seconda pagina e del cambio dimensione; stesso difetto di prodotto PIN-11906, non un secondo bug né una violazione contrattuale.

**PROCEDURE**

Confrontato il KO del percorso dall’anteprima D4 alla lista completa D9 con il test diretto changePageAndSize e la riproduzione manuale riportata in PIN-11906. Verificato il punto di arresto su Pagination.goNext.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11906

**ERROR LOG**

````text
java.util.NoSuchElementException: Paginazione incompleta: attesi i pulsanti precedente, pagina e successivo.
	at it.pagopa.infrastructure.suit.component.Pagination.requirePaginationButtons(Pagination.java:99)
	at it.pagopa.infrastructure.suit.component.Pagination.nextBtn(Pagination.java:22)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy245.nextBtn(Unknown Source)
	at it.pagopa.infrastructure.suit.component.Pagination.goNext(Pagination.java:39)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy245.goNext(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerEServiceMonitoringContractTest.lambda$paginateCompleteConsumerListFromPreview$37(WebProducerEServiceMonitoringContractTest.java:371)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=6}; omitted entries=0; violations=0; missing required mocks=[monitoring-saturation-3-10-10-PERCENTAGE_ASC, monitoring-saturation-3-0-24-PERCENTAGE_ASC]; first violations=[]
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
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=6}; omitted entries=0; violations=0; missing required mocks=[monitoring-saturation-3-10-10-PERCENTAGE_ASC, monitoring-saturation-3-0-24-PERCENTAGE_ASC]; first violations=[]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:697)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)

````


---

### 7. WebProducerDashboardContractTest::producerDashboardContract::La panoramica rappresenta le sezioni e le metriche restituite dal BFF

**RESULT**

Il frontend mostra «Versione 2» e «Versione 1», mentre il test attende «2» e «1». Le righe di intero e-service riportano correttamente «Tutte le versioni» e la descrizione non presenta errori: PIN-11849 validato nel proprio perimetro. Il prefisso «Versione» è in attesa di conferma sul copy atteso; non viene associato a un nuovo bug né classificato come errore suite finché tale conferma non è disponibile. Le altre soft assertion della panoramica non risultano fallite.

**PROCEDURE**

Analizzato il report AssertJ e confrontata l’unica asserzione fallita (assertArchivingEServices, riga 349) con il contratto della panoramica e il perimetro di PIN-11849. Verificata separatamente la descrizione della sezione e la dicitura per l’archiviazione dell’intero e-service.

**ERROR LOG**

````text
org.assertj.core.error.AssertJMultipleFailuresError: 
Multiple Failures (1 failure)
-- failure 1 --
[Archiving rows distinguish whole e-services and versions, with dates and countdowns] 
Expecting actual:
  [["Catasto", "Tutte le versioni", "6", "30/12/2026 tra 9 giorni"],
    ["Tributi", "Versione 2", "5", "05/01/2027 tra 15 giorni"],
    ["Toponomastica", "Versione 1", "2", "20/01/2027 tra 30 giorni"],
    ["Edilizia", "Tutte le versioni", "3", "04/02/2027 tra 45 giorni"],
    ["Archivio", "Versione 2", "4", "21/02/2027 tra 62 giorni"]]
to contain exactly (and in same order):
  [["Catasto", "Tutte le versioni", "6", "30/12/2026 tra 9 giorni"],
    ["Tributi", "2", "5", "05/01/2027 tra 15 giorni"],
    ["Toponomastica", "1", "2", "20/01/2027 tra 30 giorni"],
    ["Edilizia", "Tutte le versioni", "3", "04/02/2027 tra 45 giorni"],
    ["Archivio", "2", "4", "21/02/2027 tra 62 giorni"]]
but some elements were not found:
  [["Tributi", "2", "5", "05/01/2027 tra 15 giorni"],
    ["Toponomastica", "1", "2", "20/01/2027 tra 30 giorni"],
    ["Archivio", "2", "4", "21/02/2027 tra 62 giorni"]]
and others were not expected:
  [["Tributi", "Versione 2", "5", "05/01/2027 tra 15 giorni"],
    ["Toponomastica", "Versione 1", "2", "20/01/2027 tra 30 giorni"],
    ["Archivio", "Versione 2", "4", "21/02/2027 tra 62 giorni"]]
at WebProducerDashboardContractTest.assertArchivingEServices(WebProducerDashboardContractTest.java:349)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardContractTest.lambda$contractScenarios$5(WebProducerDashboardContractTest.java:104)

````


---

### 8. WebProducerMonitoringArchivingContractTest::renderSingleArchivingConsumerResultCount::D10 - Contatore con un solo risultato (PIN-11908)

**RESULT**

Il contatore visualizza «1 risultati» invece di «1 risultato». Difetto di prodotto PIN-11908 noto e rinviato a dopo la 2.26; il test rimane attivo e mantiene l’aspettativa corretta. PIN-11859 è indipendente e i test di presentazione sono PASS.

**PROCEDURE**

Eseguito il test dedicato D10 su una lista con un solo fruitore, separato dalle verifiche di intestazione e paginazione PIN-11859. Confrontato l’esito dell’asserzione del contatore con PIN-11908 e la decisione Jira di rinviare la correzione a dopo la 2.26.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11908

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [PIN-11908 - singular count] 
expected: "1 risultato"
 but was: "1 risultati"
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$renderSingleArchivingConsumerResultCount$1(WebProducerMonitoringArchivingContractTest.java:82)

````


---

### 9. WebProducerEServiceMonitoringContractTest::renderSinglePendingRequests::D3/D7 - Concordanza richiesta

**RESULT**

La card D3 di cambio stima usa il singolare corretto, ma la card D7 di richiesta di fruizione riporta «richieste» anziché «richiesta». Fix parziale: PIN-11855 non validato, in review. Il test non va modificato né escluso.

**PROCEDURE**

Analizzato il test di concordanza D3/D7 con una sola richiesta e confrontato l’unico errore AssertJ con il retest manuale del 21 dicembre documentato in PIN-11855. Distinte le due card e confrontato lo scenario al plurale, superato.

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
