# 20261214 Report Analisi Esiti (RAE) ProducerDashboardFrontendSuiteTest QA

| Campo | Valore |
| --- | --- |
| Release | [INTEROP]-2.26-0 RC-1 |
| Scope | PROMO |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-19755 |
| Data e ora | 2026-12-14T21:05:03Z |
| Durata | 00:09:59 |
| Numero KO | 33 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/49392244936/attempts/1 |
| Suite | ProducerDashboardFrontendSuiteTest |
| Ambiente | qa |
| Executor | giuseppe-veldorale |
| Source branch | feature/QA-19755 |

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

## 33 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 33 KO</summary>

### 1. WebProducerDashboardDetailNavigationContractTest::changeMonitoringVersion::Aggiornamento del monitoraggio al cambio versione

**RESULT**

Il precedente blocco sul selettore del cambio versione è superato. Nella run QA il controllo «Il cambio versione deve preservare la tab Monitoraggio» restituisce false (riga 480); le richieste del descrittore 2 sono osservate. Il comportamento non conserva la tab come richiesto. PIN-11847 permane; la verifica successiva del contatore D7 non è raggiunta e non può essere dichiarata fallita.

**PROCEDURE**

È stato confrontato il KO del cambio versione con la run DEV dell’11/12 e con il retest QA. Sono stati verificati il punto di arresto nello stack trace, le richieste del descrittore 2 e la condizione sulla tab selezionata, separando il caricamento dei dati dal mantenimento del contesto.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11847

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Il cambio versione deve preservare la tab Monitoraggio] 
Expecting value to be true but was false
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$changeMonitoringVersion$56(WebProducerDashboardDetailNavigationContractTest.java:480)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$changeMonitoringVersion$57(WebProducerDashboardDetailNavigationContractTest.java:473)

````


---

### 2. WebProducerMonitoringArchivingContractTest::changePageAndSize::Paginazione della fruitori della versione in archiviazione

**RESULT**

Il log QA riporta MOCKED=1, UNEXPECTED=4, violations=4. La GET iniziale contiene eserviceId e descriptorId anche nella query, oltre a limit=10, offset=0 e sortBy=DATE_DESC; gli identificativi sono dichiarati soltanto nel path. Il matching rigoroso rifiuta la richiesta non conforme. La lista iniziale non viene popolata; i mock delle pagine successive e della nuova dimensione non sono raggiunti. Il NoSuchElementException è conseguente al blocco iniziale. Il PIN-11839 permane; il riscontro manuale precedente dimostra la difformità contrattuale, non necessariamente un errore funzionale del BFF reale.

**PROCEDURE**

Sono state esaminate le richieste UNEXPECTED e i mock obbligatori non raggiunti, confrontando i parametri effettivi con il contratto OpenAPI BFF getProducerEServiceMonitoringArchivingAgreements e il codice frontend. È stata confrontata la riproduzione manuale in DEV dell’11/12/2026 documentata nel PIN-11839, nella quale la risposta reale è disponibile nonostante gli ID ridondanti. Sono stati isolati i mock delle pagine offset 10 e limit 24 rispetto alla GET iniziale.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11839

**ERROR LOG**

````text
java.util.NoSuchElementException: Elemento all'indice 4 non risolto con policy PRESENT
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:53)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:38)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:20)
	at it.pagopa.infrastructure.suit.component.mui.Table.readRows(Table.java:43)
	at it.pagopa.infrastructure.suit.component.mui.Table.readCurrentRows(Table.java:34)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy223.readCurrentRows(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.rows(WebProducerMonitoringArchivingContractTest.java:236)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$awaitRows$29(WebProducerMonitoringArchivingContractTest.java:242)
	at it.pagopa.utils.async.PollingUtils.lambda$pollUntil$0(PollingUtils.java:50)
	at org.awaitility.core.AbstractHamcrestCondition.lambda$new$0(AbstractHamcrestCondition.java:48)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.awaitRows(WebProducerMonitoringArchivingContractTest.java:242)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$changePageAndSize$13(WebProducerMonitoringArchivingContractTest.java:161)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-10-10-DATE_DESC, list-archiving-2-0-24-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-24-DATE_DESC, list-archiving-2-10-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-24-DATE_DESC:GET {limit=[24], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-10-10-DATE_DESC:GET {limit=[10], offset=[10], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-24-DATE_DESC, list-archiving-2-10-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-24-DATE_DESC:GET {limit=[24], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-10-10-DATE_DESC:GET {limit=[10], offset=[10], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-24-DATE_DESC, list-archiving-2-10-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-24-DATE_DESC:GET {limit=[24], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-10-10-DATE_DESC:GET {limit=[10], offset=[10], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-24-DATE_DESC, list-archiving-2-10-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-24-DATE_DESC:GET {limit=[24], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-10-10-DATE_DESC:GET {limit=[10], offset=[10], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-10-10-DATE_DESC, list-archiving-2-0-24-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-24-DATE_DESC, list-archiving-2-10-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-24-DATE_DESC:GET {limit=[24], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-10-10-DATE_DESC:GET {limit=[10], offset=[10], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-24-DATE_DESC, list-archiving-2-10-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-24-DATE_DESC:GET {limit=[24], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-10-10-DATE_DESC:GET {limit=[10], offset=[10], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-24-DATE_DESC, list-archiving-2-10-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-24-DATE_DESC:GET {limit=[24], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-10-10-DATE_DESC:GET {limit=[10], offset=[10], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-24-DATE_DESC, list-archiving-2-10-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-24-DATE_DESC:GET {limit=[24], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-10-10-DATE_DESC:GET {limit=[10], offset=[10], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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

### 3. WebProducerMonitoringArchivingContractTest::changeVersion::Cambio della versione selezionata

**RESULT**

Il log QA riporta MOCKED=1, UNEXPECTED=4, violations=4. La GET iniziale contiene eserviceId e descriptorId anche nella query, oltre a limit=10, offset=0 e sortBy=DATE_DESC; gli identificativi sono dichiarati soltanto nel path. Il matching rigoroso rifiuta la richiesta non conforme. Non risultano soddisfatti né il mock della versione 2 né quello della versione 1. Il cambio versione non è verificabile; non si attribuisce un secondo difetto al selettore. Il PIN-11839 permane; il riscontro manuale precedente dimostra la difformità contrattuale, non necessariamente un errore funzionale del BFF reale.

**PROCEDURE**

Sono state esaminate le richieste UNEXPECTED e i mock obbligatori non raggiunti, confrontando i parametri effettivi con il contratto OpenAPI BFF getProducerEServiceMonitoringArchivingAgreements e il codice frontend. È stata confrontata la riproduzione manuale in DEV dell’11/12/2026 documentata nel PIN-11839, nella quale la risposta reale è disponibile nonostante gli ID ridondanti. È stato verificato se il KO precede la selezione della versione 1 e se viene raggiunto il relativo mock.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11839

**ERROR LOG**

````text
java.util.NoSuchElementException: Elemento all'indice 6 non risolto con policy PRESENT
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:53)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:38)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:20)
	at it.pagopa.infrastructure.suit.component.mui.Table.readRows(Table.java:43)
	at it.pagopa.infrastructure.suit.component.mui.Table.readCurrentRows(Table.java:34)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy223.readCurrentRows(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.rows(WebProducerMonitoringArchivingContractTest.java:236)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$awaitRows$29(WebProducerMonitoringArchivingContractTest.java:242)
	at it.pagopa.utils.async.PollingUtils.lambda$pollUntil$0(PollingUtils.java:50)
	at org.awaitility.core.AbstractHamcrestCondition.lambda$new$0(AbstractHamcrestCondition.java:48)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.awaitRows(WebProducerMonitoringArchivingContractTest.java:242)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$changeVersion$21(WebProducerMonitoringArchivingContractTest.java:212)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC, list-archiving-1-0-10-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC, list-archiving-1-0-10-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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

### 4. WebProducerMonitoringPurposesContractTest::changeVersionKeepingConsumer::Cambio versione conservando il fruitore

**RESULT**

Nella run automatizzata la richiesta iniziale è soddisfatta (MOCKED=1, violations=0), ma il link alla versione precedente non è individuato e purpose-version-2 non è raggiunto. Il DTO non espone otherVersions. La riproduzione manuale in QA, senza mocking, conferma l’impatto funzionale: pur essendo disponibili V1 obsoleta e V2 attiva, nella pagina D11 relativa alla V1 manca il collegamento per cambiare versione; la response non contiene otherVersions. La finalità attiva è correttamente visualizzata (1 chiamata/giorno, soglia 1, saturazione 100%). Evidenze allegate al PIN-11864: eserviceId 54249a0a-94d2-424e-b25b-0cd41126739c, descriptorId V1 d162384a-53b0-439b-acde-392537c45853, consumerId 69e2865e-65ab-4e48-a638-2037a9ee2ee7, correlationId de4b717d-7b1f-4123-a1a4-42d16ffbb4aa. Bug di prodotto FE/BE con disallineamento SRS/OpenAPI confermato; non è un difetto della suite né una regressione di PIN-11838. Retest dopo allineamento del contratto e dell’implementazione.

**PROCEDURE**

È stato isolato il NoSuchElementException e confrontato il selettore otherVersionLinks con la fixture PurposesVersionChangeMock, il requisito D11 e lo schema ProducerEServiceMonitoringConsumerPurposes del BFF 2.26.0-RC1 dichiarato nel pom. Dopo una prima verifica su un e-service con una sola versione, non conclusiva sul cambio versione, è stato predisposto in QA il caso ad hoc e-service-d11 con V1 obsoleta, V2 attiva e una finalità attiva di PagoPA S.p.A. sulla V1. Il 14/12/2026 è stata consultata la pagina D11 dal monitoraggio della V1 come admin del Comune di Milano; sono stati acquisiti il dialogo Stato versioni, il PDF della pagina e la response reale della GET purposes in DevTools, confrontandoli con la SRS e l’OpenAPI.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11864

**ERROR LOG**

````text
java.util.NoSuchElementException: No value present
	at java.base/java.util.Optional.orElseThrow(Optional.java:377)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringPurposesContractTest.lambda$changeVersionKeepingConsumer$75(WebProducerMonitoringPurposesContractTest.java:575)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1}; omitted entries=0; violations=0; missing required mocks=[purpose-version-2]; first violations=[]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1}; omitted entries=0; violations=0; missing required mocks=[purpose-version-2]; first violations=[]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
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

### 5. WebProducerDashboardDetailNavigationContractTest::navigateToArchivingAgreement::Accesso alla richiesta di fruizione della versione in archiviazione

**RESULT**

Il log QA riporta MOCKED=1, UNEXPECTED=4, violations=4. La GET iniziale contiene eserviceId e descriptorId anche nella query, oltre a limit=10, offset=0 e sortBy=DATE_DESC; gli identificativi sono dichiarati soltanto nel path. Il matching rigoroso rifiuta la richiesta non conforme. La GET della lista non è accettata, le righe non sono disponibili e selected-archiving-agreement resta non soddisfatto. Il collegamento alla richiesta non è valutabile. Il PIN-11839 permane; il riscontro manuale precedente dimostra la difformità contrattuale, non necessariamente un errore funzionale del BFF reale.

**PROCEDURE**

Sono state esaminate le richieste UNEXPECTED e i mock obbligatori non raggiunti, confrontando i parametri effettivi con il contratto OpenAPI BFF getProducerEServiceMonitoringArchivingAgreements e il codice frontend. È stata confrontata la riproduzione manuale in DEV dell’11/12/2026 documentata nel PIN-11839, nella quale la risposta reale è disponibile nonostante gli ID ridondanti. Sono state ricostruite le azioni fino al dettaglio della richiesta e verificato il mock selected-archiving-agreement.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11839

**ERROR LOG**

````text
java.util.NoSuchElementException: Elemento all'indice 3 non risolto con policy PRESENT
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:53)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:38)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:20)
	at it.pagopa.infrastructure.suit.component.mui.Table.readRows(Table.java:43)
	at it.pagopa.infrastructure.suit.component.mui.Table.readCurrentRows(Table.java:34)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy223.readCurrentRows(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.rows(WebProducerDashboardDetailNavigationContractTest.java:555)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$awaitRows$69(WebProducerDashboardDetailNavigationContractTest.java:561)
	at it.pagopa.utils.async.PollingUtils.lambda$pollUntil$0(PollingUtils.java:50)
	at org.awaitility.core.AbstractHamcrestCondition.lambda$new$0(AbstractHamcrestCondition.java:48)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.awaitRows(WebProducerDashboardDetailNavigationContractTest.java:561)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToArchivingAgreement$34(WebProducerDashboardDetailNavigationContractTest.java:362)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC, selected-archiving-agreement]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC, selected-archiving-agreement]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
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

### 6. WebProducerDashboardDetailNavigationContractTest::navigateToArchivingConsumers::Accesso ai fruitori della versione in archiviazione

**RESULT**

Il log QA riporta MOCKED=5, UNEXPECTED=4, violations=4. La GET iniziale contiene eserviceId e descriptorId anche nella query, oltre a limit=10, offset=0 e sortBy=DATE_DESC; gli identificativi sono dichiarati soltanto nel path. Il matching rigoroso rifiuta la richiesta non conforme. Il mock della lista resta non soddisfatto; anche le successive richieste monitoring-metrics-2 e monitoring-saturation-2 non sono raggiunte. Non si può concludere sulla navigazione successiva. Il PIN-11839 permane; il riscontro manuale precedente dimostra la difformità contrattuale, non necessariamente un errore funzionale del BFF reale.

**PROCEDURE**

Sono state esaminate le richieste UNEXPECTED e i mock obbligatori non raggiunti, confrontando i parametri effettivi con il contratto OpenAPI BFF getProducerEServiceMonitoringArchivingAgreements e il codice frontend. È stata confrontata la riproduzione manuale in DEV dell’11/12/2026 documentata nel PIN-11839, nella quale la risposta reale è disponibile nonostante gli ID ridondanti. Sono stati separati i mock del monitoraggio della versione 2 da quello della lista fruitori e ricostruito il punto di arresto.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11839

**ERROR LOG**

````text
java.util.NoSuchElementException: Elemento all'indice 2 non risolto con policy PRESENT
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:53)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:38)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:20)
	at it.pagopa.infrastructure.suit.component.mui.Table.readRows(Table.java:43)
	at it.pagopa.infrastructure.suit.component.mui.Table.readCurrentRows(Table.java:34)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy223.readCurrentRows(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.rows(WebProducerDashboardDetailNavigationContractTest.java:555)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$awaitRows$69(WebProducerDashboardDetailNavigationContractTest.java:561)
	at it.pagopa.utils.async.PollingUtils.lambda$pollUntil$0(PollingUtils.java:50)
	at org.awaitility.core.AbstractHamcrestCondition.lambda$new$0(AbstractHamcrestCondition.java:48)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.awaitRows(WebProducerDashboardDetailNavigationContractTest.java:561)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToArchivingConsumers$32(WebProducerDashboardDetailNavigationContractTest.java:335)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToArchivingConsumers$33(WebProducerDashboardDetailNavigationContractTest.java:331)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=5, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[monitoring-metrics-2, monitoring-saturation-2-0-5-PERCENTAGE_DESC, list-archiving-2-0-10-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=5, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[monitoring-metrics-2, monitoring-saturation-2-0-5-PERCENTAGE_DESC, list-archiving-2-0-10-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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

### 7. WebProducerDashboardNavigationContractTest::navigateToConsumers::L'erogatore accede alla lista dei fruitori dalla panoramica

**RESULT**

La card mostra 40 invece di 24 fruitori distinti; il conteggio visualizzato coincide con le richieste attive della fixture e non con il totale atteso dei fruitori. La navigazione è raggiunta; il KO riguarda il significato del contatore, non il link. Difformità FE/BFF rispetto al requisito P4, già documentata in PIN-11827.

**PROCEDURE**

È stato confrontato il conteggio della card P4 con il totale della lista P11 e con le fixture che distinguono richieste di fruizione da enti distinti. È stata riesaminata l’evidenza Network della riproduzione DEV nel PIN-11827 (activeAgreements rispetto a totalConsumers) e il requisito SRS/Figma.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11827

**ERROR LOG**

````text
org.assertj.core.error.AssertJMultipleFailuresError: 
Multiple Failures (1 failure)
-- failure 1 --
expected: "24"
 but was: "40"
at WebProducerDashboardNavigationContractTest.lambda$navigateToConsumers$6(WebProducerDashboardNavigationContractTest.java:141)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardNavigationContractTest.lambda$navigateToConsumers$9(WebProducerDashboardNavigationContractTest.java:155)

````


---

### 8. WebProducerDashboardDetailNavigationContractTest::navigateToFullConsumerSaturation::Accesso a tutti i consumi previsti per fruitore

**RESULT**

Le verifiche della lista sono raggiunte. Il KO avviene al ritorno: ProducerEServiceMonitoringPage.assertLoaded va in timeout dopo 20 secondi (riga 219), coerentemente con la perdita della tab Monitoraggio riprodotta manualmente in DEV. Il log QA non mostra direttamente quale tab sia selezionata; l’evidenza manuale supporta PIN-11842. Non alterare l’asserzione di ritorno.

**PROCEDURE**

È stato ricostruito il percorso dal monitoraggio alla lista completa e il punto di arresto dopo il click sul breadcrumb Gestisci e-service. Sono stati confrontati il retest successivo alla correzione degli XPath e la riproduzione manuale DEV dell’11/12 documentata in PIN-11842, distinguendo la navigazione di andata dal ritorno.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11842

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.
ProducerEServiceMonitoringPage not loaded
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerEServiceMonitoringPage.assertLoaded(ProducerEServiceMonitoringPage.java:125)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy220.assertLoaded(Unknown Source)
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

### 9. WebProducerDashboardDetailNavigationContractTest::navigateToNewPurposes::Accesso alle nuove finalità da approvare

**RESULT**

Retest positivo del difetto originario PIN-11841: il pulsante è abilitato e consente la navigazione. Lo scenario resta KO perché l’URL contiene soltanto states=WAITING_FOR_APPROVAL e non l’identificativo dell’e-service; la GET non contiene eservicesIds e include producersIds (MOCKED=4, UNEXPECTED=1), quindi monitoring-pending-purposes non è soddisfatto. Il difetto funzionale del filtro e-service è censito in PIN-11865; permane la difformità contrattuale PIN-11843 (https://pagopa.atlassian.net/browse/PIN-11843). Il contenuto della lista reale non è verificato.

**PROCEDURE**

Sono stati confrontati lo stack trace, la query URL di destinazione e la GET effettiva delle finalità ricevute con il mock e l’OpenAPI BFF. È stato confrontato il retest QA con il precedente blocco dei pulsanti in DEV documentato in PIN-11841 e con la difformità producersIds di PIN-11843.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11865

**ERROR LOG**

````text
java.lang.AssertionError: 
Expecting actual:
  "states=WAITING_FOR_APPROVAL"
to contain:
  ["78d560cf-4416-31cb-a77f-6d39f664f6b3", "WAITING_FOR_APPROVAL"]
but could not find:
  ["78d560cf-4416-31cb-a77f-6d39f664f6b3"]
 
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToNewPurposes$60(WebProducerDashboardDetailNavigationContractTest.java:516)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToNewPurposes$61(WebProducerDashboardDetailNavigationContractTest.java:512)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=4, UNEXPECTED=1}; omitted entries=0; violations=1; missing required mocks=[monitoring-pending-purposes]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[monitoring-pending-purposes]; actual query={limit=[10], offset=[0], producersIds=[<redacted>], states=[WAITING_FOR_APPROVAL]}; expected=[monitoring-pending-purposes:GET {eservicesIds=[<redacted>], limit=[10], offset=[0], states=[WAITING_FOR_APPROVAL]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=4, UNEXPECTED=1}; omitted entries=0; violations=1; missing required mocks=[monitoring-pending-purposes]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[monitoring-pending-purposes]; actual query={limit=[10], offset=[0], producersIds=[<redacted>], states=[WAITING_FOR_APPROVAL]}; expected=[monitoring-pending-purposes:GET {eservicesIds=[<redacted>], limit=[10], offset=[0], states=[WAITING_FOR_APPROVAL]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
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

### 10. WebProducerDashboardNavigationContractTest::navigateToPendingPurposes::L'erogatore consulta le finalità ricevute filtrate per stato in attesa

**RESULT**

MOCKED=4, UNEXPECTED=1, violations=1. limit=10, offset=0 e states=WAITING_FOR_APPROVAL coincidono con l’atteso; la sola difformità è producersIds non previsto dal contratto. Il mock di destinazione non è soddisfatto; il difetto di fixture sul limit è superato, resta il bug prodotto PIN-11843. Non è dimostrato un errore funzionale dei dati reali.

**PROCEDURE**

È stato confrontato il matching di destination-pending-purposes con la query effettiva e con il contratto OpenAPI. È stato verificato l’effetto della correzione della fixture di paginazione (limit 10), mantenendo il matching rigoroso e confrontando il riscontro documentato nel PIN-11843.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11843

**ERROR LOG**

````text
java.lang.AssertionError: Mocking results {MOCKED=4, UNEXPECTED=1}; omitted entries=0; violations=1; missing required mocks=[destination-pending-purposes]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[destination-pending-purposes]; actual query={limit=[10], offset=[0], producersIds=[<redacted>], states=[WAITING_FOR_APPROVAL]}; expected=[destination-pending-purposes:GET {limit=[10], offset=[0], states=[WAITING_FOR_APPROVAL]}]]]
	at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
	at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
	at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
	at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
	at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
	at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
	at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
	at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=4, UNEXPECTED=1}; omitted entries=0; violations=1; missing required mocks=[destination-pending-purposes]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[destination-pending-purposes]; actual query={limit=[10], offset=[0], producersIds=[<redacted>], states=[WAITING_FOR_APPROVAL]}; expected=[destination-pending-purposes:GET {limit=[10], offset=[0], states=[WAITING_FOR_APPROVAL]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		... 9 more

````


---

### 11. WebProducerDashboardDetailNavigationContractTest::navigateToPurposesFromPreview::Accesso alle finalità del fruitore dalla anteprima

**RESULT**

Il dettaglio viene raggiunto; il timeout di 20 secondi riguarda ProducerEServiceMonitoringPage.assertLoaded dopo il breadcrumb (riga 254), non la data delle finalità. Il KO è coerente con PIN-11842, già riprodotto manualmente sulla lista completa; la tab effettiva di questo specifico percorso non è direttamente attestata dal log né da una riproduzione manuale separata. Il precedente PIN-11838 non è la causa di questo KO.

**PROCEDURE**

È stato ricostruito il percorso dall’anteprima al dettaglio delle finalità e il ritorno con breadcrumb, confrontando il nuovo stack trace con il precedente errore di rendering PIN-11838. È stata confrontata la perdita del contesto con il percorso della lista completa riprodotto manualmente in DEV per PIN-11842.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11842

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.
ProducerEServiceMonitoringPage not loaded
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.web.producer_dashboard.infrastructure.page.ProducerEServiceMonitoringPage.assertLoaded(ProducerEServiceMonitoringPage.java:125)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy220.assertLoaded(Unknown Source)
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

### 12. WebProducerDashboardDetailNavigationContractTest::navigateToQuotaChanges::Accesso alle richieste di cambio stima

**RESULT**

Retest positivo del difetto originario PIN-11841: il pulsante è abilitato e consente la navigazione. Lo scenario resta KO perché l’URL contiene soltanto states=WAITING_FOR_APPROVAL, senza filtro e-service; la GET non contiene eservicesIds e include producersIds (MOCKED=4, UNEXPECTED=1), quindi monitoring-pending-purposes non è soddisfatto. Il difetto funzionale del filtro e-service è censito in PIN-11865; permane la difformità contrattuale PIN-11843 (https://pagopa.atlassian.net/browse/PIN-11843). La specifica distinzione dei cambi stima e il contenuto della lista reale non sono verificati; la prova manuale storica riguarda le nuove finalità.

**PROCEDURE**

Sono stati confrontati lo stack trace, la query URL di destinazione e la GET effettiva delle finalità ricevute con il mock e l’OpenAPI BFF. È stato confrontato il retest QA con il precedente blocco dei pulsanti in DEV documentato in PIN-11841 e con la difformità producersIds di PIN-11843. È stato verificato che il percorso dei cambi stima raggiunge la stessa richiesta delle nuove finalità.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11865

**ERROR LOG**

````text
java.lang.AssertionError: 
Expecting actual:
  "states=WAITING_FOR_APPROVAL"
to contain:
  ["78d560cf-4416-31cb-a77f-6d39f664f6b3", "WAITING_FOR_APPROVAL"]
but could not find:
  ["78d560cf-4416-31cb-a77f-6d39f664f6b3"]
 
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToQuotaChanges$64(WebProducerDashboardDetailNavigationContractTest.java:543)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardDetailNavigationContractTest.lambda$navigateToQuotaChanges$65(WebProducerDashboardDetailNavigationContractTest.java:539)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=4, UNEXPECTED=1}; omitted entries=0; violations=1; missing required mocks=[monitoring-pending-purposes]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[monitoring-pending-purposes]; actual query={limit=[10], offset=[0], producersIds=[<redacted>], states=[WAITING_FOR_APPROVAL]}; expected=[monitoring-pending-purposes:GET {eservicesIds=[<redacted>], limit=[10], offset=[0], states=[WAITING_FOR_APPROVAL]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=4, UNEXPECTED=1}; omitted entries=0; violations=1; missing required mocks=[monitoring-pending-purposes]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[monitoring-pending-purposes]; actual query={limit=[10], offset=[0], producersIds=[<redacted>], states=[WAITING_FOR_APPROVAL]}; expected=[monitoring-pending-purposes:GET {eservicesIds=[<redacted>], limit=[10], offset=[0], states=[WAITING_FOR_APPROVAL]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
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

### 13. WebProducerDashboardNavigationContractTest::navigateToReceivedPurposes::L'erogatore consulta tutte le finalità ricevute

**RESULT**

MOCKED=4, UNEXPECTED=1, violations=1. limit=10 e offset=0 sono ora conformi; la GET contiene inoltre producersIds, non previsto dal contratto. Il mock di destinazione non viene soddisfatto. Il precedente disallineamento del limit nella suite è risolto, resta PIN-11843; il contenuto della lista non è valutabile con questo mock.

**PROCEDURE**

È stato confrontato il mock destination-received-purposes con la GET effettiva della lista e il contratto BFF. È stata verificata la correzione del limit della fixture e confrontata la difformità già documentata nel PIN-11843.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11843

**ERROR LOG**

````text
java.lang.AssertionError: Mocking results {MOCKED=4, UNEXPECTED=1}; omitted entries=0; violations=1; missing required mocks=[destination-received-purposes]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[destination-received-purposes]; actual query={limit=[10], offset=[0], producersIds=[<redacted>]}; expected=[destination-received-purposes:GET {limit=[10], offset=[0]}]]]
	at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
	at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
	at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
	at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=4, UNEXPECTED=1}; omitted entries=0; violations=1; missing required mocks=[destination-received-purposes]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[destination-received-purposes]; actual query={limit=[10], offset=[0], producersIds=[<redacted>]}; expected=[destination-received-purposes:GET {limit=[10], offset=[0]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		... 11 more

````


---

### 14. WebProducerDashboardContractTest::producerDashboardContract::La panoramica rappresenta le sezioni e le metriche restituite dal BFF

**RESULT**

P4: 40 «richieste attive» invece di 24 «fruitori», difformità di significato del contatore (PIN-11827). P5: titolo e tre etichette riportano ancora i vecchi testi riferiti agli enti invece delle richieste di fruizione (PIN-11853, https://pagopa.atlassian.net/browse/PIN-11853); i conteggi non sono segnalati come difformi. P8: la descrizione ora viene letta correttamente ma omette gli e-service interi; le righe mostrano «Intero e-service» e «Versione N» invece di «Tutte le versioni» e del numero (PIN-11849, https://pagopa.atlassian.net/browse/PIN-11849). Nomi, conteggi, date e countdown delle righe coincidono. Le sei asserzioni confermano tre difetti prodotto già censiti; il precedente errore di selettore P8 non si riproduce e P7 non è più tra i KO.

**PROCEDURE**

Sono state esaminate le sei soft assertion e correlate le letture ai requisiti P4, P5 e P8 e al Figma. Sono stati confrontati i valori delle fixture, le evidenze Network e le riproduzioni documentate nei ticket PIN-11827, PIN-11853 e PIN-11849. È stato verificato l’effetto della correzione del selettore strutturale P8 e della formattazione P7, senza alterare i valori attesi.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11827

**ERROR LOG**

````text
org.assertj.core.error.AssertJMultipleFailuresError: 
Multiple Failures (6 failures)
-- failure 1 --
[P4 unit] 
expected: "fruitori"
 but was: "richieste attive"
at WebProducerDashboardContractTest.assertConsumers(WebProducerDashboardContractTest.java:187)
-- failure 2 --
[P4 distinct consumers, not agreements] 
expected: "24"
 but was: "40"
at WebProducerDashboardContractTest.assertConsumers(WebProducerDashboardContractTest.java:188)
-- failure 3 --
[Agreement and purpose alignment heading is displayed] 
expected: "Dettaglio richieste di fruizione e finalità"
 but was: "Dettaglio fruitori per stato fruizione e finalità"
at WebProducerDashboardContractTest.assertAgreementPurposeAlignment(WebProducerDashboardContractTest.java:204)
-- failure 4 --
Expecting actual:
  ["enti con richiesta di fruizione attiva e almeno una finalità attiva",
    "enti con richiesta di fruizione attiva ma nessuna finalità o finalità sospesa",
    "enti con almeno una finalità attiva ma richiesta di fruizione sospesa"]
to contain exactly (and in same order):
  ["richieste di fruizione attive con almeno una finalità attiva",
    "richieste di fruizione attive senza finalità o con finalità sospesa",
    "richieste di fruizione sospese con almeno una finalità attiva"]
but some elements were not found:
  ["richieste di fruizione attive con almeno una finalità attiva",
    "richieste di fruizione attive senza finalità o con finalità sospesa",
    "richieste di fruizione sospese con almeno una finalità attiva"]
and others were not expected:
  ["enti con richiesta di fruizione attiva e almeno una finalità attiva",
    "enti con richiesta di fruizione attiva ma nessuna finalità o finalità sospesa",
    "enti con almeno una finalità attiva ma richiesta di fruizione sospesa"]
at WebProducerDashboardContractTest.assertAgreementPurposeAlignment(WebProducerDashboardContractTest.java:207)
-- failure 5 --
[Archiving description explains which e-services and versions are listed] 
expected: "Vedi le versioni o gli e-service che stanno per essere archiviati e quanti fruitori ci sono."
 but was: "Vedi le versioni di e-service che stanno per essere archiviate e quanti fruitori ci sono."
at WebProducerDashboardContractTest.assertArchivingEServices(WebProducerDashboardContractTest.java:298)
-- failure 6 --
[Archiving rows distinguish whole e-services and versions, with dates and countdowns] 
Expecting actual:
  [["Catasto", "Intero e-service", "6", "23/12/2026 tra 9 giorni"],
    ["Tributi", "Versione 2", "5", "29/12/2026 tra 15 giorni"],
    ["Toponomastica", "Versione 1", "2", "13/01/2027 tra 30 giorni"],
    ["Edilizia", "Intero e-service", "3", "28/01/2027 tra 45 giorni"],
    ["Archivio", "Versione 2", "4", "14/02/2027 tra 62 giorni"]]
to contain exactly (and in same order):
  [["Catasto", "Tutte le versioni", "6", "23/12/2026 tra 9 giorni"],
    ["Tributi", "2", "5", "29/12/2026 tra 15 giorni"],
    ["Toponomastica", "1", "2", "13/01/2027 tra 30 giorni"],
    ["Edilizia", "Tutte le versioni", "3", "28/01/2027 tra 45 giorni"],
    ["Archivio", "2", "4", "14/02/2027 tra 62 giorni"]]
but some elements were not found:
  [["Catasto", "Tutte le versioni", "6", "23/12/2026 tra 9 giorni"],
    ["Tributi", "2", "5", "29/12/2026 tra 15 giorni"],
    ["Toponomastica", "1", "2", "13/01/2027 tra 30 giorni"],
    ["Edilizia", "Tutte le versioni", "3", "28/01/2027 tra 45 giorni"],
    ["Archivio", "2", "4", "14/02/2027 tra 62 giorni"]]
and others were not expected:
  [["Catasto", "Intero e-service", "6", "23/12/2026 tra 9 giorni"],
    ["Tributi", "Versione 2", "5", "29/12/2026 tra 15 giorni"],
    ["Toponomastica", "Versione 1", "2", "13/01/2027 tra 30 giorni"],
    ["Edilizia", "Intero e-service", "3", "28/01/2027 tra 45 giorni"],
    ["Archivio", "Versione 2", "4", "14/02/2027 tra 62 giorni"]]
at WebProducerDashboardContractTest.assertArchivingEServices(WebProducerDashboardContractTest.java:316)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardContractTest.lambda$contractScenarios$2(WebProducerDashboardContractTest.java:71)

````


---

### 15. WebProducerDashboardRecoveryContractTest::recoverArchiving::Ripristino elenco Archiving

**RESULT**

Il log QA riporta MOCKED=2, UNEXPECTED=10, violations=10. La GET iniziale contiene eserviceId e descriptorId anche nella query, oltre a limit=10, offset=0 e sortBy=DATE_DESC; gli identificativi sono dichiarati soltanto nel path. Il matching rigoroso rifiuta la richiesta non conforme. La GET iniziale non viene accettata e il mock sequenziale di ricerca risulta delivered 0/2. Non è dimostrato un difetto autonomo del meccanismo di recovery. Il PIN-11839 permane; il riscontro manuale precedente dimostra la difformità contrattuale, non necessariamente un errore funzionale del BFF reale.

**PROCEDURE**

Sono state esaminate le richieste UNEXPECTED e i mock obbligatori non raggiunti, confrontando i parametri effettivi con il contratto OpenAPI BFF getProducerEServiceMonitoringArchivingAgreements e il codice frontend. È stata confrontata la riproduzione manuale in DEV dell’11/12/2026 documentata nel PIN-11839, nella quale la risposta reale è disponibile nonostante gli ID ridondanti. Sono stati distinti i tentativi iniziali dal mock sequenziale di ricerca/recupero dopo errore.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11839

**ERROR LOG**

````text
java.util.NoSuchElementException: Elemento all'indice 2 non risolto con policy PRESENT
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:53)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:38)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:20)
	at it.pagopa.infrastructure.suit.component.mui.Table.readRows(Table.java:43)
	at it.pagopa.infrastructure.suit.component.mui.Table.readCurrentRows(Table.java:34)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy223.readCurrentRows(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardRecoveryContractTest.lambda$recoverArchiving$34(WebProducerDashboardRecoveryContractTest.java:249)
	at it.pagopa.utils.async.PollingUtils.lambda$pollUntil$0(PollingUtils.java:50)
	at org.awaitility.core.AbstractHamcrestCondition.lambda$new$0(AbstractHamcrestCondition.java:48)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardRecoveryContractTest.lambda$recoverArchiving$36(WebProducerDashboardRecoveryContractTest.java:248)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardRecoveryContractTest.lambda$recoverArchiving$37(WebProducerDashboardRecoveryContractTest.java:247)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=2, UNEXPECTED=10}; omitted entries=0; violations=10; missing required mocks=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59 (delivered 0/2)]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=2, UNEXPECTED=10}; omitted entries=0; violations=10; missing required mocks=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59 (delivered 0/2)]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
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

### 16. WebProducerMonitoringPurposesContractTest::renderDefaultList::Rendering iniziale della finalità del fruitore

**RESULT**

Il testo letto è «Filtri avanzati» invece di «Filtri» (riga 91). L’errore è circoscritto al copy; i sei scenari di applicazione e reset dei filtri passano nella run QA dopo la correzione della suite. Non emerge un difetto funzionale dei filtri. PIN-11862 permane.

**PROCEDURE**

È stata isolata l’unica soft assertion residua e confrontato il copy effettivamente letto dal pulsante con il Figma D11 e con l’evidenza documentata in PIN-11862. Sono stati confrontati gli esiti dei retest mirati dei filtri dopo la correzione delle interazioni del drawer.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11862

**ERROR LOG**

````text
org.assertj.core.error.AssertJMultipleFailuresError: 
Multiple Failures (1 failure)
-- failure 1 --
expected: "Filtri"
 but was: "Filtri avanzati"
at WebProducerMonitoringPurposesContractTest.lambda$renderDefaultList$1(WebProducerMonitoringPurposesContractTest.java:91)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringPurposesContractTest.lambda$renderDefaultList$2(WebProducerMonitoringPurposesContractTest.java:64)

````


---

### 17. WebProducerMonitoringArchivingContractTest::renderDefaultList::Rendering iniziale della fruitori della versione in archiviazione

**RESULT**

Il log QA riporta MOCKED=1, UNEXPECTED=4, violations=4. La GET iniziale contiene eserviceId e descriptorId anche nella query, oltre a limit=10, offset=0 e sortBy=DATE_DESC; gli identificativi sono dichiarati soltanto nel path. Il matching rigoroso rifiuta la richiesta non conforme. La lista non è alimentata dal mock; il rendering e le ulteriori verifiche di intestazione non sono conclusivi. PIN-11859 è un difetto UI separato già censito, non verificato da questo KO. Il PIN-11839 permane; il riscontro manuale precedente dimostra la difformità contrattuale, non necessariamente un errore funzionale del BFF reale.

**PROCEDURE**

Sono state esaminate le richieste UNEXPECTED e i mock obbligatori non raggiunti, confrontando i parametri effettivi con il contratto OpenAPI BFF getProducerEServiceMonitoringArchivingAgreements e il codice frontend. È stata confrontata la riproduzione manuale in DEV dell’11/12/2026 documentata nel PIN-11839, nella quale la risposta reale è disponibile nonostante gli ID ridondanti. Sono stati correlati il NoSuchElementException durante la lettura delle righe e il mancato matching della GET iniziale.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11839

**ERROR LOG**

````text
java.util.NoSuchElementException: Elemento all'indice 2 non risolto con policy PRESENT
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:53)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:38)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:20)
	at it.pagopa.infrastructure.suit.component.mui.Table.readRows(Table.java:43)
	at it.pagopa.infrastructure.suit.component.mui.Table.readCurrentRows(Table.java:34)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy223.readCurrentRows(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.rows(WebProducerMonitoringArchivingContractTest.java:236)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$awaitRows$29(WebProducerMonitoringArchivingContractTest.java:242)
	at it.pagopa.utils.async.PollingUtils.lambda$pollUntil$0(PollingUtils.java:50)
	at org.awaitility.core.AbstractHamcrestCondition.lambda$new$0(AbstractHamcrestCondition.java:48)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.awaitRows(WebProducerMonitoringArchivingContractTest.java:242)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$renderDefaultList$1(WebProducerMonitoringArchivingContractTest.java:65)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$renderDefaultList$2(WebProducerMonitoringArchivingContractTest.java:64)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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

### 18. WebProducerDashboardEmptyStateContractTest::renderEmptyDashboard::Panoramica di un erogatore senza e-service

**RESULT**

La CTA «Vai a tutti i consumi previsti» è presente anche senza dati: PIN-11850 confermato. Il titolo P5 rimane «Dettaglio fruitori per stato fruizione e finalità» anziché il nuovo titolo adottato dalla suite. PIN-11853 (https://pagopa.atlassian.net/browse/PIN-11853) prescrive il titolo nuovo; il Figma della vista vuota conserva però il titolo precedente. L’asserzione rimane coerente con il titolo uniforme del ticket, ma il copy della vista vuota va confermato con il referente funzionale. Il KO P7 è indipendente da tale ambiguità.

**PROCEDURE**

Sono state isolate le due soft assertion e confrontate con le viste Figma popolata e vuota, il sorgente frontend e PIN-11850/PIN-11853. È stata distinta la visibilità della CTA P7 dalla divergenza tra i copy delle due viste Figma per la card P5.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11850

**ERROR LOG**

````text
org.assertj.core.error.AssertJMultipleFailuresError: 
Multiple Failures (2 failures)
-- failure 1 --
expected: "Dettaglio richieste di fruizione e finalità"
 but was: "Dettaglio fruitori per stato fruizione e finalità"
at WebProducerDashboardEmptyStateContractTest.lambda$renderEmptyDashboard$7(WebProducerDashboardEmptyStateContractTest.java:69)
-- failure 2 --
Expecting value to be false but was true
at WebProducerDashboardEmptyStateContractTest.lambda$renderEmptyDashboard$7(WebProducerDashboardEmptyStateContractTest.java:85)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardEmptyStateContractTest.lambda$renderEmptyDashboard$8(WebProducerDashboardEmptyStateContractTest.java:64)

````


---

### 19. WebProducerEServiceMonitoringContractTest::renderMonitoringCards::Rappresentazione delle metriche del monitoraggio

**RESULT**

La card mostra «ULTIMA VERSIONE / 25 fruitori» e «VERSIONE 2 / 2 fruitori»; manca «VERSIONE 1 / 1 fruitore», presente nella fixture BFF. Il copy delle due righe presenti è corretto in QA; il difetto residuo è funzionale e distinto dal copy DEV di PIN-11861 (https://pagopa.atlassian.net/browse/PIN-11861). Le due righe rappresentano 27 dei 28 fruitori della fixture; non si deduce un errore del totale della card. Bug di prodotto FE censito in PIN-11863, confermato dal test automatizzato con BFF mockato e coerente con il sorgente analizzato; la riproduzione manuale con dati reali non è attestata dalle evidenze disponibili. Non ridurre l’atteso a due versioni; ripetere il test dopo il fix.

**PROCEDURE**

Sono state esaminate le due soft assertion D5 e confrontata la distribuzione della fixture (tre versioni) con il requisito SRS, che richiede una voce per ciascuna versione fino a tre, e il Figma. È stato confrontato il precedente KO cosmetico DEV, censito in PIN-11861, con la nuova evidenza QA e il sorgente ProviderEServiceMonitoringTab.tsx, nel quale buildVersionsCards estrae soltanto latest e second. È stato verificato il nuovo ticket funzionale PIN-11863 rispetto all’evidenza del contract test.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11863

**ERROR LOG**

````text
org.assertj.core.error.AssertJMultipleFailuresError: 
Multiple Failures (2 failures)
-- failure 1 --
Expecting actual:
  ["ULTIMA VERSIONE", "VERSIONE 2"]
to contain exactly (and in same order):
  ["ULTIMA VERSIONE", "VERSIONE 2", "VERSIONE 1"]
but could not find the following elements:
  ["VERSIONE 1"]
at WebProducerEServiceMonitoringContractTest.lambda$renderMonitoringCards$1(WebProducerEServiceMonitoringContractTest.java:79)
-- failure 2 --
Expecting actual:
  ["25 fruitori", "2 fruitori"]
to contain exactly (and in same order):
  ["25 fruitori", "2 fruitori", "1 fruitore"]
but could not find the following elements:
  ["1 fruitore"]
at WebProducerEServiceMonitoringContractTest.lambda$renderMonitoringCards$1(WebProducerEServiceMonitoringContractTest.java:81)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerEServiceMonitoringContractTest.lambda$renderMonitoringCards$2(WebProducerEServiceMonitoringContractTest.java:65)

````


---

### 20. WebProducerMonitoringArchivingContractTest::renderNoConsumers::Versione in archiviazione senza fruitori

**RESULT**

Il log QA riporta MOCKED=1, UNEXPECTED=4, violations=4. La GET iniziale contiene eserviceId e descriptorId anche nella query, oltre a limit=10, offset=0 e sortBy=DATE_DESC; gli identificativi sono dichiarati soltanto nel path. Il matching rigoroso rifiuta la richiesta non conforme. La GET non è accettata, quindi la response vuota prevista non viene servita. Non è dimostrato un difetto autonomo dell’empty state. Il PIN-11839 permane; il riscontro manuale precedente dimostra la difformità contrattuale, non necessariamente un errore funzionale del BFF reale.

**PROCEDURE**

Sono state esaminate le richieste UNEXPECTED e i mock obbligatori non raggiunti, confrontando i parametri effettivi con il contratto OpenAPI BFF getProducerEServiceMonitoringArchivingAgreements e il codice frontend. È stata confrontata la riproduzione manuale in DEV dell’11/12/2026 documentata nel PIN-11839, nella quale la risposta reale è disponibile nonostante gli ID ridondanti. È stato distinto il timeout del messaggio di stato vuoto dalla risposta vuota attesa nel mock.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11839

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.
Lo stato vuoto dei fruitori non è stato visualizzato
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$renderNoConsumers$18(WebProducerMonitoringArchivingContractTest.java:189)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$renderNoConsumers$19(WebProducerMonitoringArchivingContractTest.java:188)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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
	... 5 more

````


---

### 21. WebProducerMonitoringPurposesContractTest::renderPurposesFromDashboard::D11 dalla panoramica

**RESULT**

Anche da Panoramica il copy è «Filtri avanzati» invece di «Filtri» (riga 657). Il dettaglio è raggiunto; il KO riguarda esclusivamente il copy condiviso, già censito in PIN-11862. I filtri funzionano nei retest dedicati dopo la correzione della suite.

**PROCEDURE**

È stata isolata la soft assertion sul pulsante dalla vista raggiunta tramite Panoramica e confrontata con il percorso da Monitoraggio, il Figma D11 e il ticket PIN-11862. Sono stati confrontati gli esiti delle altre verifiche di navigazione e della correzione della suite.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11862

**ERROR LOG**

````text
org.assertj.core.error.AssertJMultipleFailuresError: 
Multiple Failures (1 failure)
-- failure 1 --
expected: "Filtri"
 but was: "Filtri avanzati"
at WebProducerMonitoringPurposesContractTest.lambda$renderPurposesFromDashboard$89(WebProducerMonitoringPurposesContractTest.java:657)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringPurposesContractTest.lambda$renderPurposesFromDashboard$90(WebProducerMonitoringPurposesContractTest.java:650)

````


---

### 22. WebProducerMonitoringArchivingContractTest::reverseSort::Ordinamento inverso della fruitori della versione in archiviazione

**RESULT**

Il log QA riporta MOCKED=1, UNEXPECTED=4, violations=4. La GET iniziale contiene eserviceId e descriptorId anche nella query, oltre a limit=10, offset=0 e sortBy=DATE_DESC; gli identificativi sono dichiarati soltanto nel path. Il matching rigoroso rifiuta la richiesta non conforme. Non viene servita la lista DATE_DESC iniziale e il mock DATE_ASC non è raggiunto. L’inversione dell’ordinamento non è valutabile. Il PIN-11839 permane; il riscontro manuale precedente dimostra la difformità contrattuale, non necessariamente un errore funzionale del BFF reale.

**PROCEDURE**

Sono state esaminate le richieste UNEXPECTED e i mock obbligatori non raggiunti, confrontando i parametri effettivi con il contratto OpenAPI BFF getProducerEServiceMonitoringArchivingAgreements e il codice frontend. È stata confrontata la riproduzione manuale in DEV dell’11/12/2026 documentata nel PIN-11839, nella quale la risposta reale è disponibile nonostante gli ID ridondanti. È stato verificato se la GET iniziale e il successivo mock DATE_ASC vengono soddisfatti.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11839

**ERROR LOG**

````text
java.util.NoSuchElementException: Elemento all'indice 7 non risolto con policy PRESENT
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:53)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:38)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:20)
	at it.pagopa.infrastructure.suit.component.mui.Table.readRows(Table.java:43)
	at it.pagopa.infrastructure.suit.component.mui.Table.readCurrentRows(Table.java:34)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy223.readCurrentRows(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.rows(WebProducerMonitoringArchivingContractTest.java:236)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$awaitRows$29(WebProducerMonitoringArchivingContractTest.java:242)
	at it.pagopa.utils.async.PollingUtils.lambda$pollUntil$0(PollingUtils.java:50)
	at org.awaitility.core.AbstractHamcrestCondition.lambda$new$0(AbstractHamcrestCondition.java:48)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.awaitRows(WebProducerMonitoringArchivingContractTest.java:242)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$reverseSort$8(WebProducerMonitoringArchivingContractTest.java:135)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_ASC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_ASC, list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_ASC:GET {limit=[10], offset=[0], sortBy=[DATE_ASC]}, list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_ASC, list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_ASC:GET {limit=[10], offset=[0], sortBy=[DATE_ASC]}, list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_ASC, list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_ASC:GET {limit=[10], offset=[0], sortBy=[DATE_ASC]}, list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_ASC, list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_ASC:GET {limit=[10], offset=[0], sortBy=[DATE_ASC]}, list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_ASC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_ASC, list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_ASC:GET {limit=[10], offset=[0], sortBy=[DATE_ASC]}, list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_ASC, list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_ASC:GET {limit=[10], offset=[0], sortBy=[DATE_ASC]}, list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_ASC, list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_ASC:GET {limit=[10], offset=[0], sortBy=[DATE_ASC]}, list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_ASC, list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_ASC:GET {limit=[10], offset=[0], sortBy=[DATE_ASC]}, list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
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

### 23. WebProducerMonitoringArchivingContractTest::searchAndReset::Ricerca e ripristino della fruitori della versione in archiviazione

**RESULT**

Il log QA riporta MOCKED=1, UNEXPECTED=4, violations=4. La GET iniziale contiene eserviceId e descriptorId anche nella query, oltre a limit=10, offset=0 e sortBy=DATE_DESC; gli identificativi sono dichiarati soltanto nel path. Il matching rigoroso rifiuta la richiesta non conforme. I tre mock obbligatori della lista e delle ricerche restano non soddisfatti. Ricerca e reset non sono valutabili. Il PIN-11839 permane; il riscontro manuale precedente dimostra la difformità contrattuale, non necessariamente un errore funzionale del BFF reale.

**PROCEDURE**

Sono state esaminate le richieste UNEXPECTED e i mock obbligatori non raggiunti, confrontando i parametri effettivi con il contratto OpenAPI BFF getProducerEServiceMonitoringArchivingAgreements e il codice frontend. È stata confrontata la riproduzione manuale in DEV dell’11/12/2026 documentata nel PIN-11839, nella quale la risposta reale è disponibile nonostante gli ID ridondanti. Sono state distinte la richiesta iniziale e le richieste di ricerca positiva e senza corrispondenze.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11839

**ERROR LOG**

````text
java.util.NoSuchElementException: Elemento all'indice 3 non risolto con policy PRESENT
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:53)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:38)
	at it.frontend.e2e.framework.core.model.collection.PresentationElementList.get(PresentationElementList.java:20)
	at it.pagopa.infrastructure.suit.component.mui.Table.readRows(Table.java:43)
	at it.pagopa.infrastructure.suit.component.mui.Table.readCurrentRows(Table.java:34)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy223.readCurrentRows(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.rows(WebProducerMonitoringArchivingContractTest.java:236)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$awaitRows$29(WebProducerMonitoringArchivingContractTest.java:242)
	at it.pagopa.utils.async.PollingUtils.lambda$pollUntil$0(PollingUtils.java:50)
	at org.awaitility.core.AbstractHamcrestCondition.lambda$new$0(AbstractHamcrestCondition.java:48)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.awaitRows(WebProducerMonitoringArchivingContractTest.java:242)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerMonitoringArchivingContractTest.lambda$searchAndReset$6(WebProducerMonitoringArchivingContractTest.java:93)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-716943d3-d480-32cc-b18c-5e8c37163b59:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}, list-archiving-2-0-10-DATE_DESC-q-b298d474-b865-38b0-b0a6-69f505ef1bf9:GET {limit=[10], offset=[0], q=[<redacted>], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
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

### 24. WebProducerDashboardAuthorizationContractTest::securityCannotAccessArchiving::Accesso diretto negato: fruitori in archiviazione

**RESULT**

Il titolo «Non autorizzato» non è trovato (null); il mocking registra FORBIDDEN=4, violations=4, per getProducerEServiceMonitoringArchivingAgreements-1. Le richieste violano mustNotBeCalled: il frontend tenta l’accesso agli endpoint che non dovrebbe invocare per SECURITY. PIN-11860 confermato dal test di contratto. Le risposte mock sono bloccate; non è dimostrata un’esposizione di dati da parte del backend reale. La riproduzione manuale documentata riguarda Panoramica, non necessariamente questo URL specifico.

**PROCEDURE**

È stato confrontato il ruolo SECURITY con i ruoli ammessi dal requisito e con gli altri esiti di autorizzazione. Sono stati esaminati lo stack trace di UnauthorizedComponent e le chiamate FORBIDDEN, distinguendo il mancato redirect dalla risposta di un BFF reale. È stata confrontata la riproduzione manuale QA di PIN-11860 per la Panoramica. È stato isolato il caso di accesso diretto alla lista in archiviazione, senza confonderlo con il mismatch di query del viewer.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11860

**ERROR LOG**

````text
java.lang.AssertionError: [Title should be 'Non autorizzato'] 
Expecting not blank but was: null
	at it.pagopa.interop.web.infrastructure.suit.component.UnauthorizedComponent.assertLoaded(UnauthorizedComponent.java:18)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy283.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardAuthorizationContractTest.lambda$securityCannotAccessArchiving$63(WebProducerDashboardAuthorizationContractTest.java:638)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchivingAgreements-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchivingAgreements-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchivingAgreements-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchivingAgreements-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchivingAgreements-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchivingAgreements-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchivingAgreements-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchivingAgreements-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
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

### 25. WebProducerDashboardAuthorizationContractTest::securityCannotAccessConsumerDetail::Accesso diretto negato: dettaglio fruitore

**RESULT**

Il titolo «Non autorizzato» non è trovato (null); il mocking registra FORBIDDEN=4, violations=4, per getProducerDashboardConsumer-1. Le richieste violano mustNotBeCalled: il frontend tenta l’accesso agli endpoint che non dovrebbe invocare per SECURITY. PIN-11860 confermato dal test di contratto. Le risposte mock sono bloccate; non è dimostrata un’esposizione di dati da parte del backend reale. La riproduzione manuale documentata riguarda Panoramica, non necessariamente questo URL specifico.

**PROCEDURE**

È stato confrontato il ruolo SECURITY con i ruoli ammessi dal requisito e con gli altri esiti di autorizzazione. Sono stati esaminati lo stack trace di UnauthorizedComponent e le chiamate FORBIDDEN, distinguendo il mancato redirect dalla risposta di un BFF reale. È stata confrontata la riproduzione manuale QA di PIN-11860 per la Panoramica.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11860

**ERROR LOG**

````text
java.lang.AssertionError: [Title should be 'Non autorizzato'] 
Expecting not blank but was: null
	at it.pagopa.interop.web.infrastructure.suit.component.UnauthorizedComponent.assertLoaded(UnauthorizedComponent.java:18)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy283.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardAuthorizationContractTest.lambda$securityCannotAccessConsumerDetail$57(WebProducerDashboardAuthorizationContractTest.java:575)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumer-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumer-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumer-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumer-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumer-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumer-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumer-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumer-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)

````


---

### 26. WebProducerDashboardAuthorizationContractTest::securityCannotAccessConsumers::Accesso diretto negato: elenco fruitori

**RESULT**

Il titolo «Non autorizzato» non è trovato (null); il mocking registra FORBIDDEN=4, violations=4, per getProducerDashboardConsumers-1. Le richieste violano mustNotBeCalled: il frontend tenta l’accesso agli endpoint che non dovrebbe invocare per SECURITY. PIN-11860 confermato dal test di contratto. Le risposte mock sono bloccate; non è dimostrata un’esposizione di dati da parte del backend reale. La riproduzione manuale documentata riguarda Panoramica, non necessariamente questo URL specifico.

**PROCEDURE**

È stato confrontato il ruolo SECURITY con i ruoli ammessi dal requisito e con gli altri esiti di autorizzazione. Sono stati esaminati lo stack trace di UnauthorizedComponent e le chiamate FORBIDDEN, distinguendo il mancato redirect dalla risposta di un BFF reale. È stata confrontata la riproduzione manuale QA di PIN-11860 per la Panoramica.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11860

**ERROR LOG**

````text
java.lang.AssertionError: [Title should be 'Non autorizzato'] 
Expecting not blank but was: null
	at it.pagopa.interop.web.infrastructure.suit.component.UnauthorizedComponent.assertLoaded(UnauthorizedComponent.java:18)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy283.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardAuthorizationContractTest.lambda$securityCannotAccessConsumers$55(WebProducerDashboardAuthorizationContractTest.java:554)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumers-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumers-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumers-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumers-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool.helpJoin(ForkJoinPool.java:1883)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:440)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumers-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumers-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumers-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardConsumers-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool.helpJoin(ForkJoinPool.java:1883)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:440)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)

````


---

### 27. WebProducerDashboardAuthorizationContractTest::securityCannotAccessDashboardPurposes::Accesso diretto negato: finalità dalla panoramica

**RESULT**

Il titolo «Non autorizzato» non è trovato (null); il mocking registra FORBIDDEN=4, violations=4, per getProducerEServiceMonitoringConsumerPurposes-1. Le richieste violano mustNotBeCalled: il frontend tenta l’accesso agli endpoint che non dovrebbe invocare per SECURITY. PIN-11860 confermato dal test di contratto. Le risposte mock sono bloccate; non è dimostrata un’esposizione di dati da parte del backend reale. La riproduzione manuale documentata riguarda Panoramica, non necessariamente questo URL specifico.

**PROCEDURE**

È stato confrontato il ruolo SECURITY con i ruoli ammessi dal requisito e con gli altri esiti di autorizzazione. Sono stati esaminati lo stack trace di UnauthorizedComponent e le chiamate FORBIDDEN, distinguendo il mancato redirect dalla risposta di un BFF reale. È stata confrontata la riproduzione manuale QA di PIN-11860 per la Panoramica. È stato isolato l’alias del dettaglio finalità raggiungibile da Panoramica.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11860

**ERROR LOG**

````text
java.lang.AssertionError: [Title should be 'Non autorizzato'] 
Expecting not blank but was: null
	at it.pagopa.interop.web.infrastructure.suit.component.UnauthorizedComponent.assertLoaded(UnauthorizedComponent.java:18)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy283.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardAuthorizationContractTest.lambda$securityCannotAccessDashboardPurposes$67(WebProducerDashboardAuthorizationContractTest.java:680)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool.helpJoin(ForkJoinPool.java:1883)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:440)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool.helpJoin(ForkJoinPool.java:1883)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:440)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)

````


---

### 28. WebProducerDashboardAuthorizationContractTest::securityCannotAccessMonitoring::Accesso diretto negato: monitoraggio

**RESULT**

Il titolo «Non autorizzato» non è trovato (null); il mocking registra FORBIDDEN=12, violations=12, per getProducerEServiceMonitoring-1, getProducerEServiceMonitoringSaturation-1 e getProducerEServiceMonitoringArchiving-1. Le richieste violano mustNotBeCalled: il frontend tenta l’accesso agli endpoint che non dovrebbe invocare per SECURITY. PIN-11860 confermato dal test di contratto. Le risposte mock sono bloccate; non è dimostrata un’esposizione di dati da parte del backend reale. La riproduzione manuale documentata riguarda Panoramica, non necessariamente questo URL specifico.

**PROCEDURE**

È stato confrontato il ruolo SECURITY con i ruoli ammessi dal requisito e con gli altri esiti di autorizzazione. Sono stati esaminati lo stack trace di UnauthorizedComponent e le chiamate FORBIDDEN, distinguendo il mancato redirect dalla risposta di un BFF reale. È stata confrontata la riproduzione manuale QA di PIN-11860 per la Panoramica.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11860

**ERROR LOG**

````text
java.lang.AssertionError: [Title should be 'Non autorizzato'] 
Expecting not blank but was: null
	at it.pagopa.interop.web.infrastructure.suit.component.UnauthorizedComponent.assertLoaded(UnauthorizedComponent.java:18)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy283.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardAuthorizationContractTest.lambda$securityCannotAccessMonitoring$53(WebProducerDashboardAuthorizationContractTest.java:533)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=12}; omitted entries=0; violations=12; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoring-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchiving-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoring-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchiving-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoring-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchiving-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringSaturation-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool.helpJoin(ForkJoinPool.java:1883)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:440)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=12}; omitted entries=0; violations=12; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoring-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchiving-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoring-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchiving-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoring-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringArchiving-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringSaturation-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool.helpJoin(ForkJoinPool.java:1883)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:440)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)

````


---

### 29. WebProducerDashboardAuthorizationContractTest::securityCannotAccessMonitoringPurposes::Accesso diretto negato: finalità dal monitoraggio

**RESULT**

Il titolo «Non autorizzato» non è trovato (null); il mocking registra FORBIDDEN=4, violations=4, per getProducerEServiceMonitoringConsumerPurposes-1. Le richieste violano mustNotBeCalled: il frontend tenta l’accesso agli endpoint che non dovrebbe invocare per SECURITY. PIN-11860 confermato dal test di contratto. Le risposte mock sono bloccate; non è dimostrata un’esposizione di dati da parte del backend reale. La riproduzione manuale documentata riguarda Panoramica, non necessariamente questo URL specifico.

**PROCEDURE**

È stato confrontato il ruolo SECURITY con i ruoli ammessi dal requisito e con gli altri esiti di autorizzazione. Sono stati esaminati lo stack trace di UnauthorizedComponent e le chiamate FORBIDDEN, distinguendo il mancato redirect dalla risposta di un BFF reale. È stata confrontata la riproduzione manuale QA di PIN-11860 per la Panoramica. È stato isolato l’alias del dettaglio finalità raggiungibile da Monitoraggio.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11860

**ERROR LOG**

````text
java.lang.AssertionError: [Title should be 'Non autorizzato'] 
Expecting not blank but was: null
	at it.pagopa.interop.web.infrastructure.suit.component.UnauthorizedComponent.assertLoaded(UnauthorizedComponent.java:18)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy283.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardAuthorizationContractTest.lambda$securityCannotAccessMonitoringPurposes$65(WebProducerDashboardAuthorizationContractTest.java:659)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerEServiceMonitoringConsumerPurposes-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)

````


---

### 30. WebProducerDashboardAuthorizationContractTest::securityCannotAccessOverview::Accesso diretto negato: panoramica

**RESULT**

Il titolo «Non autorizzato» non è trovato (null); il mocking registra FORBIDDEN=4, violations=4, per getProducerDashboard-1. Le richieste violano mustNotBeCalled: il frontend tenta l’accesso agli endpoint che non dovrebbe invocare per SECURITY. PIN-11860 confermato dal test di contratto. Le risposte mock sono bloccate; non è dimostrata un’esposizione di dati da parte del backend reale. La riproduzione manuale documentata riguarda Panoramica, non necessariamente questo URL specifico.

**PROCEDURE**

È stato confrontato il ruolo SECURITY con i ruoli ammessi dal requisito e con gli altri esiti di autorizzazione. Sono stati esaminati lo stack trace di UnauthorizedComponent e le chiamate FORBIDDEN, distinguendo il mancato redirect dalla risposta di un BFF reale. È stata confrontata la riproduzione manuale QA di PIN-11860 per la Panoramica. La prova manuale QA del 14/12 per il Comune di Milano è documentata nel ticket e mostra una schermata di errore del server invece del blocco atteso.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11860

**ERROR LOG**

````text
java.lang.AssertionError: [Title should be 'Non autorizzato'] 
Expecting not blank but was: null
	at it.pagopa.interop.web.infrastructure.suit.component.UnauthorizedComponent.assertLoaded(UnauthorizedComponent.java:18)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy283.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardAuthorizationContractTest.lambda$securityCannotAccessOverview$51(WebProducerDashboardAuthorizationContractTest.java:512)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboard-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboard-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboard-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboard-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboard-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboard-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboard-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboard-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.Optional.ifPresent(Optional.java:178)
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

### 31. WebProducerDashboardAuthorizationContractTest::securityCannotAccessSaturation::Accesso diretto negato: saturazione degli e-service

**RESULT**

Il titolo «Non autorizzato» non è trovato (null); il mocking registra FORBIDDEN=4, violations=4, per getProducerDashboardSaturation-1. Le richieste violano mustNotBeCalled: il frontend tenta l’accesso agli endpoint che non dovrebbe invocare per SECURITY. PIN-11860 confermato dal test di contratto. Le risposte mock sono bloccate; non è dimostrata un’esposizione di dati da parte del backend reale. La riproduzione manuale documentata riguarda Panoramica, non necessariamente questo URL specifico.

**PROCEDURE**

È stato confrontato il ruolo SECURITY con i ruoli ammessi dal requisito e con gli altri esiti di autorizzazione. Sono stati esaminati lo stack trace di UnauthorizedComponent e le chiamate FORBIDDEN, distinguendo il mancato redirect dalla risposta di un BFF reale. È stata confrontata la riproduzione manuale QA di PIN-11860 per la Panoramica.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11860

**ERROR LOG**

````text
java.lang.AssertionError: [Title should be 'Non autorizzato'] 
Expecting not blank but was: null
	at it.pagopa.interop.web.infrastructure.suit.component.UnauthorizedComponent.assertLoaded(UnauthorizedComponent.java:18)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy283.assertLoaded(Unknown Source)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardAuthorizationContractTest.lambda$securityCannotAccessSaturation$59(WebProducerDashboardAuthorizationContractTest.java:596)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardSaturation-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.frontend.e2e.framework.web.WebPresentationGateway.close(WebPresentationGateway.java:14)
		at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:55)
		at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:51)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
	Suppressed: java.lang.AssertionError: Mocking results {FORBIDDEN=4}; omitted entries=0; violations=4; missing required mocks=[]; first violations=[Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardSaturation-1, detail=mustNotBeCalled violated], Entry[outcome=FORBIDDEN, method=GET, ruleId=getProducerDashboardSaturation-1, detail=mustNotBeCalled violated]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
		at it.pagopa.infrastructure.suit.mocking.ApiMockTestContext.close(ApiMockTestContext.java:118)
		at it.pagopa.infrastructure.suit.mocking.ApiMockExtension.interceptDynamicTest(ApiMockExtension.java:54)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
		at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
		at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
		at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
		at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
		at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
		at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)

````


---

### 32. WebProducerDashboardAuthorizationContractTest::securityCannotSeeOverviewMenu::Voce Panoramica non disponibile al security

**RESULT**

La voce Panoramica è presente (atteso false, effettivo true), come nell’evidenza manuale QA allegata al PIN-11860. Il precedente falso PASS dell’automazione è stato corretto: il KO attuale è un difetto prodotto, non una regressione della suite. La prova manuale mostra inoltre un errore generico dopo il click, non una divulgazione di dati.

**PROCEDURE**

È stata confrontata la riproduzione manuale QA del 14/12 con ruolo Operatore di sicurezza del Comune di Milano e il precedente falso PASS della suite. È stato verificato l’effetto della correzione che espande effettivamente il menu laterale Erogazione prima di controllare la voce Panoramica.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11860

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
Expecting value to be false but was true
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardAuthorizationContractTest.lambda$securityCannotSeeOverviewMenu$69(WebProducerDashboardAuthorizationContractTest.java:696)

````


---

### 33. WebProducerDashboardAuthorizationContractTest::viewerCanReadArchiving::Consultazione diretta del dettaglio con ruolo viewer

**RESULT**

Il log QA riporta MOCKED=1, UNEXPECTED=4, violations=4. La GET iniziale contiene eserviceId e descriptorId anche nella query, oltre a limit=10, offset=0 e sortBy=DATE_DESC; gli identificativi sono dichiarati soltanto nel path. Il matching rigoroso rifiuta la richiesta non conforme. Il ruolo raggiunge la chiamata della lista, ma la response mock non è servita; il polling restituisce una lista vuota. La consultazione positiva non è conclusiva dopo il mismatch; non è un difetto autonomo di autorizzazione. Il PIN-11839 permane; il riscontro manuale precedente dimostra la difformità contrattuale, non necessariamente un errore funzionale del BFF reale.

**PROCEDURE**

Sono state esaminate le richieste UNEXPECTED e i mock obbligatori non raggiunti, confrontando i parametri effettivi con il contratto OpenAPI BFF getProducerEServiceMonitoringArchivingAgreements e il codice frontend. È stata confrontata la riproduzione manuale in DEV dell’11/12/2026 documentata nel PIN-11839, nella quale la risposta reale è disponibile nonostante gli ID ridondanti. È stato distinto il percorso positivo viewer dai casi SECURITY e confrontata la GET effettiva con la fixture.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11839

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.
La tabella non mostra il numero di risultati e la prima riga attesi: Comune di Milano
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardAuthorizationContractTest.awaitRows(WebProducerDashboardAuthorizationContractTest.java:484)
	at it.pagopa.interop.suite.contract.producer_dashboard.WebProducerDashboardAuthorizationContractTest.lambda$viewerCanReadArchiving$37(WebProducerDashboardAuthorizationContractTest.java:419)
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.closeSession(BiDiNetworkMocking.java:263)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:104)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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
	Suppressed: java.lang.AssertionError: Mocking results {MOCKED=1, UNEXPECTED=4}; omitted entries=0; violations=4; missing required mocks=[list-archiving-2-0-10-DATE_DESC]; first violations=[Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]], Entry[outcome=UNEXPECTED, method=GET, ruleId=null, detail=method or query mismatch; candidate mock IDs=[list-archiving-2-0-10-DATE_DESC]; actual query={descriptorId=[<redacted>], eserviceId=[<redacted>], limit=[10], offset=[0], sortBy=[DATE_DESC]}; expected=[list-archiving-2-0-10-DATE_DESC:GET {limit=[10], offset=[0], sortBy=[DATE_DESC]}]]]
		at it.frontend.e2e.framework.web.mocking.MockingEngine.verify(MockingEngine.java:188)
		at it.frontend.e2e.framework.web.mocking.transport.BiDiNetworkMocking.verifyClosed(BiDiNetworkMocking.java:93)
		at it.frontend.e2e.framework.web.adapter.selenium.operations.BiDiBrowserOperations.close(BiDiBrowserOperations.java:100)
		at it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter.close(SeleniumApiAdapter.java:688)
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
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <[]> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 3 more

````

</details>
