# 20261215 Report Analisi Esiti (RAE) ProducerDashboardBackendSuiteTest QA

| Campo | Valore |
| --- | --- |
| Release | [INTEROP]-2.26-0 RC-1 |
| Scope | PROMO |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-19755 |
| Data e ora | 2026-12-15T14:38:02Z |
| Durata | 00:30:24 |
| Numero KO | 8 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/49565020406/attempts/1 |
| Suite | ProducerDashboardBackendSuiteTest |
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

## 8 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 8 KO</summary>

### 1. [PRODUCER_DASHBOARD_CONSUMER_RELATION_1] Fruizioni del solo fruitore selezionato [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il dettaglio del fruitore restituisce 2 finalità anziché 3: la nuova finalità in attesa di approvazione non viene conteggiata. L'expected della suite è conforme all'SRS e non è stato modificato. Bug prodotto PIN-11876, in To do; fix attesa il 18/12/2026 secondo indicazione QA. Retest da effettuare dopo il rilascio in QA.

**PROCEDURE**

È stato individuato il punto di arresto nello stack trace di BffDashboardGateway. Sono stati confrontati il valore di activePurposesCount restituito dal BFF, gli stati delle finalità predisposte e la regola di conteggio dell'SRS aggiornato. È stato verificato che lo scarto persiste dopo 45 secondi di polling. L'analisi del catalog-process ha evidenziato il filtro sulle sole versioni Active (https://github.com/pagopa/interop-be-monorepo/blob/786958b506f8b5509bcb3a6a3d2f12f56348870a/packages/catalog-process/src/services/readModelServiceSQL.ts#L2014). La difformità è stata confrontata con gli altri KO di conteggio e associata al nuovo PIN-11876.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11876

**ERROR LOG**

````text
org.awaitility.core.ConditionTimeoutException: Assertion condition defined as a Lambda expression in it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway [numero finalità conteggiate] 
expected: 3
 but was: 2 within 45 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AssertionCondition.await(AssertionCondition.java:119)
	at org.awaitility.core.AssertionCondition.await(AssertionCondition.java:31)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.untilAsserted(ConditionFactory.java:790)
	at it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway.verify(BffDashboardGateway.java:22)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardUseCase.verify(DashboardUseCase.java:31)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardConsultationSteps.verifyRows(DashboardConsultationSteps.java:69)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.rows(DashboardAssertionSteps.java:40)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.partial(DashboardAssertionSteps.java:35)
	at ✽.le seguenti righe del dettaglio del fruitore corrispondono alle attese:(classpath:feature-expanded/producer-dashboard/producer-dashboard-consumer-detail.feature:42)
Caused by: org.opentest4j.AssertionFailedError: [numero finalità conteggiate] 
expected: 3
 but was: 2
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.lambda$fields$0(DashboardValidator.java:20)
	at java.base/java.util.LinkedHashMap.forEach(LinkedHashMap.java:721)
	at java.base/java.util.Collections$UnmodifiableMap.forEach(Collections.java:1554)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.fields(DashboardValidator.java:13)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.rows(DashboardValidator.java:36)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.lambda$rows$1(DashboardAssertionSteps.java:40)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardUseCase.lambda$verify$0(DashboardUseCase.java:40)
	at it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway.lambda$verify$0(BffDashboardGateway.java:22)
	at org.awaitility.core.AssertionCondition.lambda$new$0(AssertionCondition.java:53)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	... 10 more

````


---

### 2. [PRODUCER_DASHBOARD_CONSUMER_PURPOSES_QUOTA_1] Soglia personalizzata determinante del singolo fruitore [Given=BFF,When=BFF,Then=BFF]

**RESULT**

KO di configurazione della suite, non di prodotto. Il retest mirato in QA termina PASS alle 17:11:44 , confermando il superamento del setup e le verifiche di soglia effettiva 2000, percentuale 40% e attributo determinante ATTR-2. Correzione gestita in QA-19755; nessun ulteriore intervento prodotto.

**PROCEDURE**

È stato analizzato lo stack trace fino a DashboardAttributeSteps.issuer(), identificando l'assenza della proprietà qa.dashboard.attribute-issuer prima delle chiamate di monitoraggio. È stato verificato nel repository che il Comune di Milano è utilizzato come certificatore nelle fixture del catalogo. È stato introdotto il default mantenendo la proprietà di override (https://github.com/pagopa/qe_suit/commit/04103b0971ccffb098016b1f15dd1b65f54d75c5). Il 15/12/2026 sono stati rieseguiti i due scenari sulle soglie senza valorizzare esplicitamente la proprietà; verificati SCENARIO END e DYNAMIC TEST END.

**ERROR LOG**

````text
java.lang.IllegalStateException: Configure qa.dashboard.attribute-issuer with a real certifier tenant alias
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAttributeSteps.issuer(DashboardAttributeSteps.java:28)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAttributeSteps.certifiedAttributes(DashboardAttributeSteps.java:34)
	at ✽.i seguenti attributi certificati predisposti:(classpath:feature-expanded/producer-dashboard/producer-dashboard-consumer-purposes.feature:52)

````


---

### 3. [PRODUCER_DASHBOARD_CONSUMER_SATURATION_1] Carico per fruitore attivo e per versione [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il BFF restituisce 2 finalità anziché 3 per PagoPA, omettendo la finalità in attesa di approvazione. Bug prodotto PIN-11876, in To do; fix attesa il 18/12/2026 secondo indicazione QA. Expected invariato; retest da effettuare dopo il rilascio in QA.

**PROCEDURE**

È stato analizzato il timeout di BffDashboardGateway e confrontato il conteggio nella risposta della saturazione per fruitore con gli stati delle finalità predisposte. È stato verificato che il valore rimane 2 durante il polling di 45 secondi. Il confronto con l'SRS ha escluso un errore dell'expected; l'ispezione del purpose-process ha evidenziato il filtro sulle sole versioni Active (https://github.com/pagopa/interop-be-monorepo/blob/786958b506f8b5509bcb3a6a3d2f12f56348870a/packages/purpose-process/src/services/readModelServiceSQL.ts#L1495). L'evidenza è stata correlata agli altri tre KO del medesimo conteggio.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11876

**ERROR LOG**

````text
org.awaitility.core.ConditionTimeoutException: Assertion condition defined as a Lambda expression in it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway [numero finalità conteggiate] 
expected: 3
 but was: 2 within 45 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AssertionCondition.await(AssertionCondition.java:119)
	at org.awaitility.core.AssertionCondition.await(AssertionCondition.java:31)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.untilAsserted(ConditionFactory.java:790)
	at it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway.verify(BffDashboardGateway.java:22)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardUseCase.verify(DashboardUseCase.java:31)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardConsultationSteps.verifyRows(DashboardConsultationSteps.java:69)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.rows(DashboardAssertionSteps.java:40)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.exact(DashboardAssertionSteps.java:32)
	at ✽.le righe di saturazione per fruitore sono esattamente le seguenti:(classpath:feature-expanded/producer-dashboard/producer-dashboard-consumer-saturation.feature:43)
Caused by: org.opentest4j.AssertionFailedError: [numero finalità conteggiate] 
expected: 3
 but was: 2
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.lambda$fields$0(DashboardValidator.java:20)
	at java.base/java.util.LinkedHashMap.forEach(LinkedHashMap.java:721)
	at java.base/java.util.Collections$UnmodifiableMap.forEach(Collections.java:1554)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.fields(DashboardValidator.java:13)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.rows(DashboardValidator.java:36)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.lambda$rows$1(DashboardAssertionSteps.java:40)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardUseCase.lambda$verify$0(DashboardUseCase.java:40)
	at it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway.lambda$verify$0(BffDashboardGateway.java:22)
	at org.awaitility.core.AssertionCondition.lambda$new$0(AssertionCondition.java:53)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	... 10 more

````


---

### 4. [PRODUCER_DASHBOARD_CONSUMER_QUOTA_1] Soglia effettiva massima con fallback alla soglia base [Given=BFF,When=BFF,Then=BFF]

**RESULT**

KO di configurazione della suite risolto. Retest mirato PASS alle 17:11:56 : risultano soddisfatte le verifiche sulla soglia massima di PagoPA (2000, 30%), sul fallback di AgID (1000, 60%) e sul numero di fruitori con soglia personalizzata. Correzione gestita in QA-19755; nessun bug prodotto.

**PROCEDURE**

È stato confrontato lo stack trace con quello del KO CONSUMER_PURPOSES_QUOTA_1, riscontrando lo stesso arresto in DashboardAttributeSteps.issuer() per la proprietà non configurata. Verificato l'utilizzo del Comune di Milano come certificatore nelle fixture esistenti, è stato introdotto il default configurabile (https://github.com/pagopa/qe_suit/commit/04103b0971ccffb098016b1f15dd1b65f54d75c5). Il 15/12/2026 è stato eseguito il retest mirato senza la proprietà esplicita, controllando lo stato finale del test e il riepilogo Maven.

**ERROR LOG**

````text
java.lang.IllegalStateException: Configure qa.dashboard.attribute-issuer with a real certifier tenant alias
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAttributeSteps.issuer(DashboardAttributeSteps.java:28)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAttributeSteps.certifiedAttributes(DashboardAttributeSteps.java:34)
	at ✽.i seguenti attributi certificati predisposti:(classpath:feature-expanded/producer-dashboard/producer-dashboard-consumer-saturation.feature:62)

````


---

### 5. [PRODUCER_DASHBOARD_CONSUMERS_DISTINCT_1] Una riga per ente con conteggi distinti [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il delta restituito è +3 anziché +4: la nuova finalità in attesa di approvazione è omessa. La regola attesa include anche WaitingForApproval senza duplicare le finalità con cambio stima. Bug prodotto PIN-11876, in To do; fix attesa il 18/12/2026 secondo indicazione QA. Expected invariato; retest dopo il rilascio in QA.

**PROCEDURE**

È stato isolato il delta del contatore rispetto al baseline del fruitore, distinguendo il valore assoluto dal valore incrementale. Sono stati confrontati il delta osservato, gli stati delle finalità create e l'SRS; lo scarto permane durante il polling di 45 secondi. È stato verificato nel purpose-process che il conteggio distinto applica il filtro sulle sole versioni Active (https://github.com/pagopa/interop-be-monorepo/blob/786958b506f8b5509bcb3a6a3d2f12f56348870a/packages/purpose-process/src/services/readModelServiceSQL.ts#L789). Il KO è stato ricondotto alla stessa difformità rilevata negli altri endpoint.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11876

**ERROR LOG**

````text
org.awaitility.core.ConditionTimeoutException: Assertion condition defined as a Lambda expression in it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway [Variation of finalità conteggiate] 
expected: 4
 but was: 3 within 45 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AssertionCondition.await(AssertionCondition.java:119)
	at org.awaitility.core.AssertionCondition.await(AssertionCondition.java:31)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.untilAsserted(ConditionFactory.java:790)
	at it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway.verify(BffDashboardGateway.java:22)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardUseCase.verify(DashboardUseCase.java:31)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardConsultationSteps.verifyRows(DashboardConsultationSteps.java:69)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardBaselineSteps.consumerDeltas(DashboardBaselineSteps.java:86)
	at ✽.i conteggi per fruitore presentano le seguenti variazioni:(classpath:feature-expanded/producer-dashboard/producer-dashboard-consumers.feature:40)
Caused by: org.opentest4j.AssertionFailedError: [Variation of finalità conteggiate] 
expected: 4
 but was: 3
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.lambda$deltas$3(DashboardValidator.java:52)
	at java.base/java.util.Map.forEach(Map.java:713)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.deltas(DashboardValidator.java:48)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardBaselineSteps.lambda$consumerDeltas$3(DashboardBaselineSteps.java:94)
	at java.base/java.lang.Iterable.forEach(Iterable.java:75)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardBaselineSteps.lambda$consumerDeltas$4(DashboardBaselineSteps.java:86)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardUseCase.lambda$verify$0(DashboardUseCase.java:40)
	at it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway.lambda$verify$0(BffDashboardGateway.java:22)
	at org.awaitility.core.AssertionCondition.lambda$new$0(AssertionCondition.java:53)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	... 9 more

````


---

### 6. [PRODUCER_DASHBOARD_SATURATION_LOAD_1] Carico approvato e in attesa separato per versione [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Per la versione 1 il BFF conteggia 1 finalità anziché 2, omettendo la nuova finalità in attesa di approvazione. Bug prodotto PIN-11876, in To do; fix attesa il 18/12/2026 secondo indicazione QA. L'expected resta invariato; le asserzioni successive non sono raggiunte in questa run. Retest dopo il rilascio in QA.

**PROCEDURE**

È stato individuato il primo controllo fallito nella verifica della saturazione per versione. Confrontati il dato restituito per il descriptor 1, gli stati delle finalità e la regola SRS, è stato verificato che la differenza permane per 45 secondi. L'ispezione del purpose-process ha evidenziato che il COUNT DISTINCT filtra soltanto le versioni Active, mentre il carico approvato e quello in attesa sono aggregati separatamente (https://github.com/pagopa/interop-be-monorepo/blob/786958b506f8b5509bcb3a6a3d2f12f56348870a/packages/purpose-process/src/services/readModelServiceSQL.ts#L666). Il KO è stato correlato agli altri tre scarti di conteggio.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11876

**ERROR LOG**

````text
org.awaitility.core.ConditionTimeoutException: Assertion condition defined as a Lambda expression in it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway [numero finalità conteggiate] 
expected: 2
 but was: 1 within 45 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AssertionCondition.await(AssertionCondition.java:119)
	at org.awaitility.core.AssertionCondition.await(AssertionCondition.java:31)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.untilAsserted(ConditionFactory.java:790)
	at it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway.verify(BffDashboardGateway.java:22)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardUseCase.verify(DashboardUseCase.java:31)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardConsultationSteps.verifyRows(DashboardConsultationSteps.java:69)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.rows(DashboardAssertionSteps.java:40)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.partial(DashboardAssertionSteps.java:35)
	at ✽.le seguenti righe di saturazione per versione corrispondono alle attese:(classpath:feature-expanded/producer-dashboard/producer-dashboard-saturation.feature:73)
Caused by: org.opentest4j.AssertionFailedError: [numero finalità conteggiate] 
expected: 2
 but was: 1
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.lambda$fields$0(DashboardValidator.java:20)
	at java.base/java.util.LinkedHashMap.forEach(LinkedHashMap.java:721)
	at java.base/java.util.Collections$UnmodifiableMap.forEach(Collections.java:1554)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.fields(DashboardValidator.java:13)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.rows(DashboardValidator.java:36)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.lambda$rows$1(DashboardAssertionSteps.java:40)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardUseCase.lambda$verify$0(DashboardUseCase.java:40)
	at it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway.lambda$verify$0(BffDashboardGateway.java:22)
	at org.awaitility.core.AssertionCondition.lambda$new$0(AssertionCondition.java:53)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	... 10 more

````


---

### 7. [PRODUCER_DASHBOARD_SATURATION_SCOPE_1] Perimetro delle versioni di competenza [Given=BFF,When=BFF,Then=BFF]

**RESULT**

KO di fixture della suite: il backend escludeva correttamente la versione archiviata. Retest mirato PASS alle 17:17:03, con le verifiche di inclusione ed esclusione soddisfatte. Correzione gestita in QA-19755; nessun bug prodotto.

**PROCEDURE**

È stata isolata la riga assente utilizzando l'identificativo dell'e-service e la versione indicati nello stack trace. Il confronto tra le response dei descriptor e la risposta della saturazione ha mostrato che la versione 1 era ARCHIVED dopo la pubblicazione della versione 2. È stata verificata la regola SRS di esclusione delle versioni archiviate. Per mantenere la copertura originaria è stata corretta la fixture aggiungendo una fruizione attiva prima della pubblicazione della versione 2 (https://github.com/pagopa/qe_suit/commit/07c3d0acfaede21463c6fb0781529b7711f5b51a). Lo scenario è stato rieseguito in QA il 15/12/2026 senza modificare gli expected.

**ERROR LOG**

````text
org.awaitility.core.ConditionTimeoutException: Assertion condition defined as a Lambda expression in it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway [Unique dashboard row {ESERVICE=d954e01b-4307-4401-8eee-9f4c70435ba8, VERSION=1}] 
Expected size: 1 but was: 0 in:
[] within 45 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AssertionCondition.await(AssertionCondition.java:119)
	at org.awaitility.core.AssertionCondition.await(AssertionCondition.java:31)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.untilAsserted(ConditionFactory.java:790)
	at it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway.verify(BffDashboardGateway.java:22)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardUseCase.verify(DashboardUseCase.java:31)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardConsultationSteps.verifyRows(DashboardConsultationSteps.java:69)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.rows(DashboardAssertionSteps.java:40)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.partial(DashboardAssertionSteps.java:35)
	at ✽.le seguenti righe di saturazione per versione corrispondono alle attese:(classpath:feature-expanded/producer-dashboard/producer-dashboard-saturation.feature:103)
Caused by: java.lang.AssertionError: [Unique dashboard row {ESERVICE=d954e01b-4307-4401-8eee-9f4c70435ba8, VERSION=1}] 
Expected size: 1 but was: 0 in:
[]
	at it.pagopa.interop.common.producer_dashboard.application.DashboardValidator.rows(DashboardValidator.java:35)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardAssertionSteps.lambda$rows$1(DashboardAssertionSteps.java:40)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardUseCase.lambda$verify$0(DashboardUseCase.java:40)
	at it.pagopa.interop.bff.producer_dashboard.infrastructure.BffDashboardGateway.lambda$verify$0(BffDashboardGateway.java:22)
	at org.awaitility.core.AssertionCondition.lambda$new$0(AssertionCondition.java:53)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:248)
	at org.awaitility.core.ConditionAwaiter$ConditionPoller.call(ConditionAwaiter.java:235)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at org.awaitility.core.SameThreadExecutorService.execute(SameThreadExecutorService.java:79)
	at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:145)
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:101)
	... 10 more

````


---

### 8. [PRODUCER_DASHBOARD_VERSION_UPGRADE_2] Tempo di aggiornamento basato sulle sole fruizioni aggiornate [Given=BFF,When=BFF,Then=BFF]

**RESULT**

KO tecnico della suite dovuto al Content-Type della richiesta di upgrade. Il retest riceve HTTP 200 alle 17:20:29 e termina PASS alle 17:20:39, inclusa la verifica del tempo di aggiornamento sulle sole fruizioni aggiornate. Correzione gestita in QA-19755; nessun bug prodotto.

**PROCEDURE**

È stato ricondotto il timeout di 20 secondi alla richiesta HTTP sottostante, riscontrando nella POST /agreements/{agreementId}/upgrade lo status 415 e il codice 000-10035. È stato confrontato il Content-Type application/x-www-form-urlencoded; charset=ISO-8859-1 con le altre POST senza body del client BFF e con l'OpenAPI. È stato impostato application/json in BffAgreementRestClient.upgrade() senza aggiungere un body né modificare i timeout (https://github.com/pagopa/qe_suit/commit/e8d7ce38a5ba2858363cf5a57847f6dac5ff0686). Il 15/12/2026 è stato eseguito il retest mirato, verificando il nuovo header, la response HTTP e l'esito finale.

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:32)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:23)
	at it.pagopa.interop.bff.agreement.infrastructure.BffAgreementGateway.upgradeAgreement(BffAgreementGateway.java:235)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy154.upgradeAgreement(Unknown Source)
	at it.pagopa.interop.common.agreement.application.AgreementUseCase.upgradeAgreement(AgreementUseCase.java:83)
	at it.pagopa.interop.common.producer_dashboard.application.DashboardFixtureUseCase.upgrade(DashboardFixtureUseCase.java:54)
	at it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardSetupSteps.upgrade(DashboardSetupSteps.java:73)
	at ✽.la richiesta di fruizione "AGR-1" aggiornata alla versione 2 dell'e-service "ES-1"(classpath:feature-expanded/producer-dashboard/producer-dashboard-version-monitoring.feature:157)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@833067c> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 17 more

````

</details>
