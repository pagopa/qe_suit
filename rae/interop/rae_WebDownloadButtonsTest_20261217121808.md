# 20261217 Report Analisi Esiti (RAE) WebDownloadButtonsTest QA

| Campo | Valore |
| --- | --- |
| Release | 2.26.0 |
| Scope | PROMO |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-19846 |
| Data e ora | 2026-12-17T12:06:06Z |
| Durata | 00:11:26 |
| Numero KO | 5 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/50048682614/attempts/1 |
| Suite | WebDownloadButtonsTest |
| Ambiente | qa |
| Executor | speratimatteo |
| Source branch | hotfix/QA-19846_Validation_PIN-11549 |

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

## 5 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 5 KO</summary>

### 1. WebDelegationDetailsPageContractTest::ProducerDelegationDetailsPageContract::Delegation details page shows the expected content and filters

**RESULT**

Il test è fallito per ragioni di polling, che ha tempistiche abbastanza aleatorie. Solitamente, come dimostrano alcune run concluse con successo in ambiente locale, 5 minuti sono un tempo sufficiente alla produzione del file di cui il button dovrebbe andare a verificare il download. Verificando in un secondo momento dal portale, il pulsante risultava regolarmente abilitato

**PROCEDURE**

Recupero dai log del link visitato, e successiva verifica della presenza ed effettiva abilitazione del pulsante, visitando da portale la pagina https://selfcare.qa.interop.pagopa.it/ui/it/aderente/deleghe/f91fe413-9f4f-4d89-ac67-37e6540050f2

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 300 secondi.
Button is still disabled after 5 minutes
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.infrastructure.suit.component.mui.DownloadButton.testDownload(DownloadButton.java:13)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy252.testDownload(Unknown Source)
	at it.pagopa.interop.suite.contract.WebDelegationDetailsPageContractTest.lambda$contractScenarios$1(WebDelegationDetailsPageContractTest.java:137)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.WebDelegationDetailsPageContractTest.lambda$contractScenarios$2(WebDelegationDetailsPageContractTest.java:85)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <true> within 5 minutes.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 10 more

````


---

### 2. WebConsumerAgreementDetailsPageContractTest::consumerAgreementDetailsPageContract::Consumer agreement details page shows the expected content and filters

**RESULT**

Il test è fallito per ragioni di polling, che ha tempistiche abbastanza aleatorie. Solitamente, come dimostrano alcune run concluse con successo in ambiente locale, 5 minuti sono un tempo sufficiente alla produzione del file di cui il button dovrebbe andare a verificare il download. Verificando in un secondo momento dal portale, il pulsante risultava regolarmente abilitato

**PROCEDURE**

Recupero dai log del link visitato, e successiva verifica della presenza ed effettiva abilitazione del pulsante, visitando da portale la pagina https://selfcare.qa.interop.pagopa.it/ui/it/fruizione/richieste/3b738a05-33da-4a00-9484-0cfe877f42a2

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 300 secondi.
Button is still disabled after 5 minutes
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.infrastructure.suit.component.mui.DownloadButton.testDownload(DownloadButton.java:13)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy252.testDownload(Unknown Source)
	at it.pagopa.interop.suite.contract.WebConsumerAgreementDetailsPageContractTest.lambda$contractScenarios$1(WebConsumerAgreementDetailsPageContractTest.java:123)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.WebConsumerAgreementDetailsPageContractTest.lambda$contractScenarios$2(WebConsumerAgreementDetailsPageContractTest.java:78)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <true> within 5 minutes.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 10 more

````


---

### 3. WebConsumerPurposeDetailsPageContractTest::consumerPurposeDetailsPageContract::Consumer purpose details page shows the expected content and filters

**RESULT**

Il test è fallito per ragioni di polling, che ha tempistiche abbastanza aleatorie. Solitamente, come dimostrano alcune run concluse con successo in ambiente locale, 5 minuti sono un tempo sufficiente alla produzione del file di cui il button dovrebbe andare a verificare il download. Verificando in un secondo momento dal portale, il pulsante risultava regolarmente abilitato

**PROCEDURE**

Recupero dai log del link visitato, e successiva verifica della presenza ed effettiva abilitazione del pulsante, visitando da portale la pagina https://selfcare.qa.interop.pagopa.it/ui/it/fruizione/finalita/322d61aa-e01a-4d92-9dbb-b312810e003c

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 300 secondi.
Button is still disabled after 5 minutes
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.infrastructure.suit.component.mui.DownloadButton.testDownload(DownloadButton.java:13)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy252.testDownload(Unknown Source)
	at it.pagopa.interop.suite.contract.WebConsumerPurposeDetailsPageContractTest.lambda$contractScenarios$1(WebConsumerPurposeDetailsPageContractTest.java:148)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.WebConsumerPurposeDetailsPageContractTest.lambda$contractScenarios$2(WebConsumerPurposeDetailsPageContractTest.java:79)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <true> within 5 minutes.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 10 more

````


---

### 4. WebProducerAgreementDetailsPageContractTest::producerAgreementDetailsPageContract::Producer agreement details page shows the expected content

**RESULT**

Il test è fallito per ragioni di polling, che ha tempistiche abbastanza aleatorie. Solitamente, come dimostrano alcune run concluse con successo in ambiente locale, 5 minuti sono un tempo sufficiente alla produzione del file di cui il button dovrebbe andare a verificare il download. Verificando in un secondo momento dal portale, il pulsante risultava regolarmente abilitato

**PROCEDURE**

Recupero dai log del link visitato, e successiva verifica della presenza ed effettiva abilitazione del pulsante, visitando da portale la pagina https://selfcare.qa.interop.pagopa.it/ui/it/erogazione/richieste/c833c889-bbb8-42a4-86db-5464dc7fb46e

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 300 secondi.
Button is still disabled after 5 minutes
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.infrastructure.suit.component.mui.DownloadButton.testDownload(DownloadButton.java:13)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy252.testDownload(Unknown Source)
	at it.pagopa.interop.suite.contract.WebProducerAgreementDetailsPageContractTest.lambda$contractScenarios$1(WebProducerAgreementDetailsPageContractTest.java:113)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.WebProducerAgreementDetailsPageContractTest.lambda$contractScenarios$2(WebProducerAgreementDetailsPageContractTest.java:79)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <true> within 5 minutes.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 10 more

````


---

### 5. WebProducerPurposeDetailsPageContractTest::purposeProducerDetailsPageContract::Producer purpose details page shows the expected content

**RESULT**

Il test è fallito per ragioni di polling, che ha tempistiche abbastanza aleatorie. Solitamente, come dimostrano alcune run concluse con successo in ambiente locale, 5 minuti sono un tempo sufficiente alla produzione del file di cui il button dovrebbe andare a verificare il download. Verificando in un secondo momento dal portale, il pulsante risultava regolarmente abilitato

**PROCEDURE**

Recupero dai log del link visitato, e successiva verifica della presenza ed effettiva abilitazione del pulsante, visitando da portale la pagina https://selfcare.qa.interop.pagopa.it/ui/it/erogazione/finalita/44e4678c-cd20-490b-aa00-f21905647f64

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 300 secondi.
Button is still disabled after 5 minutes
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.infrastructure.suit.component.mui.DownloadButton.testDownload(DownloadButton.java:13)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy252.testDownload(Unknown Source)
	at it.pagopa.interop.suite.contract.WebProducerPurposeDetailsPageContractTest.lambda$contractScenarios$1(WebProducerPurposeDetailsPageContractTest.java:143)
	at org.assertj.core.api.SoftAssertionsProvider.assertSoftly(SoftAssertionsProvider.java:122)
	at org.assertj.core.api.SoftAssertions.assertSoftly(SoftAssertions.java:165)
	at it.pagopa.interop.suite.contract.WebProducerPurposeDetailsPageContractTest.lambda$contractScenarios$2(WebProducerPurposeDetailsPageContractTest.java:89)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <true> within 5 minutes.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 10 more

````

</details>
