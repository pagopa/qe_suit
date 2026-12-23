# 20261214 Report Analisi Esiti (RAE) PersonalDataSuiteTest QA

| Campo | Valore |
| --- | --- |
| Release | 2.26.0 |
| Scope | PROMO |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-19839 |
| Data e ora | 2026-12-14T15:59:11Z |
| Durata | 00:04:49 |
| Numero KO | 2 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/49328514071/attempts/1 |
| Suite | PersonalDataSuiteTest |
| Ambiente | qa |
| Executor | Vincenzo-Massaro |
| Source branch | feature/QA-19839 |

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

## 2 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 2 KO</summary>

### 1. [ESERVICE_DPIA_02] Un valore simile a un dato di categoria IT_FISCAL_CODE ma non conforme alla sua struttura viene salvato nella descrizione [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #5 | line: 66]

**RESULT**

Il codice CUP passato viene erroneamente interpretato come valore di

**PROCEDURE**

L'analisi dei log ha rilevato immediatamente che il codice CUP passato viene erroneamente interpretato, il messaggio d'errore restituito non lascia spazio ai dubbi.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11826

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:32)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:23)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.updateEServiceMetadata(BffEServiceGateway.java:114)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy165.updateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.updateEServiceMetadata(EServiceUseCase.java:50)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.updateEServiceMetadata(EServiceJourneyImpl.java:82)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy179.updateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.updateMetadata(EServiceMetadataUpdatesSteps.java:75)
	at ✽.un admin del Comune di Milano richiede la modifica dei metadati dell'e-service "ES-1":(classpath:feature-expanded/eservice/eservice-update.feature:50)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@4d5e13ea> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 23 more

````


---

### 2. [ESERVICE_DPIA_02] Un valore simile a un dato di categoria IT_VAT_CODE ma non conforme alla sua struttura viene salvato nella descrizione [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #13 | line: 89]

**RESULT**

Un numero di P.IVA con cifra di controllo errata viene interpretato come valore corretto. Al momento non c'è totale certezza che si tratti di un bug, motivo per cui - eccezionalmente - il ticket indicato non è formalmente un bug, ma ha l'utilità di porre la questione all'attenzione del team di prodotto, che è già comunque informato della questione in https://pagopaspa.slack.com/archives/C0C5AHR7PT2/p1796988735730149

**PROCEDURE**

L'analisi dei log ha rilevato immediatamente che il numero di P.IVA passato viene erroneamente interpretato come corretto, il messaggio d'errore restituito non lascia spazio ai dubbi.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11840

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:32)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:23)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.updateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor493.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy165.updateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.updateEServiceMetadata(EServiceUseCase.java:50)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.updateEServiceMetadata(EServiceJourneyImpl.java:82)
	at jdk.internal.reflect.GeneratedMethodAccessor492.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy179.updateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.updateMetadata(EServiceMetadataUpdatesSteps.java:75)
	at ✽.un admin del Comune di Milano richiede la modifica dei metadati dell'e-service "ES-1":(classpath:feature-expanded/eservice/eservice-update.feature:50)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@4f5d03c2> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 21 more

````

</details>
