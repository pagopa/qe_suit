# 20261201 Report Analisi Esiti (RAE) MessErroreBilingualSuiteTest QA

| Campo | Valore |
| --- | --- |
| Release | [INTEROP-2.25.0-RC2] |
| Scope | PROMO |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-18430 |
| Data e ora | 2026-12-01T15:38:01Z |
| Durata | 00:39:30 |
| Numero KO | 28 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/46681159525/attempts/1 |
| Suite | MessErroreBilingualSuiteTest |
| Ambiente | qa |
| Executor | 99niccoloCacace |
| Source branch | feature/QA-18434-error-messages |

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

## 28 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 28 KO</summary>

### 1. [ERROR_168] - Impossibilità di scaricare un documento firmato non ancora disponibile [Given=BFF,When=BFF,Then=BFF]

**RESULT**

KO dovuto al mancato completamento della data preparation: dopo l'attivazione della richiesta di fruizione', il contratto della richiesta di fruizione non risulta disponibile e causa il fallimento del processo di polling

**PROCEDURE**

Dall’analisi dei log di esecuzione è emerso che il test è fallito durante la data preparation, che non è stata completata correttamente. Il test è stato successivamente rieseguito con successo in locale, dopo il corretto completamento della data preparation.

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.interop.bff.agreement.infrastructure.BffAgreementGateway.awaitContractAvailable(BffAgreementGateway.java:177)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy152.awaitContractAvailable(Unknown Source)
	at it.pagopa.interop.common.agreement.application.AgreementUseCase.awaitContractAvailable(AgreementUseCase.java:127)
	at it.pagopa.interop.common.agreement.infrastructure.cucumber.AgreementSteps.agreementContractAvailable(AgreementSteps.java:157)
	at ✽.il contratto della richiesta di fruizione è disponibile(classpath:feature-expanded/agreement/contratto-e-allegati-messaggi-errore.feature:29)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <Agreement(id=0dd7fd07-376a-411a-b58c-bbf0f726b412, eserviceId=36edeb7a-5ccb-4673-aa41-45804eed0088, descriptorId=0a6ae00c-ab2c-434b-9b2c-1d7e53c9eda8, producerId=e79a24cd-8edc-441e-ae8d-e87c3aea0059, consumerId=69e2865e-65ab-4e48-a638-2037a9ee2ee7, state=ACTIVE, delegationId=null, suspendedByConsumer=null, suspendedByProducer=null, rejectionReason=null, isContractPresent=false, isDocumentReady=false, consumerDocuments=[])> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 14 more

````


---

### 2. [ERROR_168] - Impossibilità di scaricare un documento firmato non ancora disponibile [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

KO dovuto al mancato completamento della data preparation: dopo l'attivazione della richiesta di fruizione', il contratto della richiesta di fruizione non risulta disponibile e causa il fallimento del processo di polling

**PROCEDURE**

Dall’analisi dei log di esecuzione è emerso che il test è fallito durante la data preparation, che non è stata completata correttamente. Il test è stato successivamente rieseguito con successo in locale, dopo il corretto completamento della data preparation.

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.interop.bff.agreement.infrastructure.BffAgreementGateway.awaitContractAvailable(BffAgreementGateway.java:177)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy152.awaitContractAvailable(Unknown Source)
	at it.pagopa.interop.common.agreement.application.AgreementUseCase.awaitContractAvailable(AgreementUseCase.java:127)
	at it.pagopa.interop.common.agreement.infrastructure.cucumber.AgreementSteps.agreementContractAvailable(AgreementSteps.java:157)
	at ✽.il contratto della richiesta di fruizione è disponibile(classpath:feature-expanded/agreement/contratto-e-allegati-messaggi-errore.feature:51)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <Agreement(id=382e53ec-85c3-4a37-a2c5-5abef24301e5, eserviceId=472466f0-1b8d-4c27-8e4d-13b7ed6060a2, descriptorId=d85ef12e-a6f2-41d5-96be-f72d0960dc12, producerId=e79a24cd-8edc-441e-ae8d-e87c3aea0059, consumerId=69e2865e-65ab-4e48-a638-2037a9ee2ee7, state=ACTIVE, delegationId=null, suspendedByConsumer=null, suspendedByProducer=null, rejectionReason=null, isContractPresent=false, isDocumentReady=false, consumerDocuments=[])> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 14 more

````


---

### 3. [ERROR_153] - Impossibilità di riattivare una richiesta di fruizione per una versione archiviata [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il fallimento della data preparation ha impedito la corretta archiviazione della versione dell’e-service necessaria per il test.

**PROCEDURE**

Dall’analisi dei log di esecuzione è emerso che il test è fallito a causa del mancato completamento della data preparation. Il test è stato successivamente rieseguito con successo in locale, dopo che la data preparation è stata completata correttamente.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Status HTTP di errore per AGREEMENT_DESCRIPTOR_NOT_IN_EXPECTED_STATE__POST_AGREEMENTS_AGREEMENT_ID_UNSUSPEND] 
Expecting value to be false but was true
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:62)
	at ✽.il messaggio di errore corrisponde al caso "AGREEMENT_DESCRIPTOR_NOT_IN_EXPECTED_STATE__POST_AGREEMENTS_AGREEMENT_ID_UNSUSPEND"(classpath:feature-expanded/agreement/operazioni-messaggi-errore.feature:193)

````


---

### 4. [ERROR_153] - Impossibilità di riattivare una richiesta di fruizione per una versione archiviata [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Il fallimento della data preparation ha impedito la corretta archiviazione della versione dell’e-service necessaria per il test.

**PROCEDURE**

Dall’analisi dei log di esecuzione è emerso che il test è fallito a causa del mancato completamento della data preparation. Il test è stato successivamente rieseguito con successo in locale, dopo che la data preparation è stata completata correttamente.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Status HTTP di errore per AGREEMENT_DESCRIPTOR_NOT_IN_EXPECTED_STATE__POST_AGREEMENTS_AGREEMENT_ID_UNSUSPEND] 
Expecting value to be false but was true
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:62)
	at ✽.il messaggio di errore corrisponde al caso "AGREEMENT_DESCRIPTOR_NOT_IN_EXPECTED_STATE__POST_AGREEMENTS_AGREEMENT_ID_UNSUSPEND"(classpath:feature-expanded/agreement/operazioni-messaggi-errore.feature:205)

````


---

### 5. [ERROR_165] - Impossibilità di duplicare una richiesta dopo la perdita di un attributo certificato [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Esecuzione in locale del test con debugger attivo; individuazione del frammento di codice problematico; replica della casistica in modalità manuale. Il test è stato rieseguito manualmente con successo

**PROCEDURE**

Il ko è dovuto a una errata configurazione del test automatico lato QA. La creazione dell eservice avviene nell'arco di 3 step distinti. Nel primo l'attributo certificato viene impostato, ma già nel secondo, nell'atto di effettuare un'update, l'attributo certificato viene rimosso.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Status HTTP di errore per AGREEMENT_MISSING_CERTIFIED_ATTRIBUTES_ERROR__POST_AGREEMENTS_AGREEMENT_ID_CLONE] 
Expecting value to be false but was true
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:62)
	at ✽.il messaggio di errore corrisponde al caso "AGREEMENT_MISSING_CERTIFIED_ATTRIBUTES_ERROR__POST_AGREEMENTS_AGREEMENT_ID_CLONE"(classpath:feature-expanded/agreement/operazioni-messaggi-errore.feature:654)

````


---

### 6. [ERROR_165] - Impossibilità di duplicare una richiesta dopo la perdita di un attributo certificato [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Esecuzione in locale del test con debugger attivo; individuazione del frammento di codice problematico; replica della casistica in modalità manuale. Il test è stato rieseguito manualmente con successo

**PROCEDURE**

Il ko è dovuto a una errata configurazione del test automatico lato QA. La creazione dell eservice avviene nell'arco di 3 step distinti. Nel primo l'attributo certificato viene impostato, ma già nel secondo, nell'atto di effettuare un'update, l'attributo certificato viene rimosso.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Status HTTP di errore per AGREEMENT_MISSING_CERTIFIED_ATTRIBUTES_ERROR__POST_AGREEMENTS_AGREEMENT_ID_CLONE] 
Expecting value to be false but was true
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:62)
	at ✽.il messaggio di errore corrisponde al caso "AGREEMENT_MISSING_CERTIFIED_ATTRIBUTES_ERROR__POST_AGREEMENTS_AGREEMENT_ID_CLONE"(classpath:feature-expanded/agreement/operazioni-messaggi-errore.feature:687)

````


---

### 7. [ERROR_204] - Impossibilità di associare un portachiavi a un e-service archiviato [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il fallimento della data preparation ha impedito la corretta archiviazione dell’e-service, condizione necessaria per l’esecuzione del test.

**PROCEDURE**

Dall’analisi dei log di esecuzione è emerso che il test è fallito a causa del mancato completamento della data preparation. Il test è stato successivamente rieseguito con successo in locale, dopo il corretto completamento della data preparation.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Status HTTP di errore per AUTHORIZATION_ESERVICE_IN_ARCHIVED_STATE__POST_PRODUCER_KEYCHAINS_PRODUCER_KEYCHAIN_ID_ESERVICES] 
Expecting value to be false but was true
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:62)
	at ✽.il messaggio di errore corrisponde al caso "AUTHORIZATION_ESERVICE_IN_ARCHIVED_STATE__POST_PRODUCER_KEYCHAINS_PRODUCER_KEYCHAIN_ID_ESERVICES"(classpath:feature-expanded/authorization/operazioni-messaggi-errore.feature:70)

````


---

### 8. [ERROR_204] - Impossibilità di associare un portachiavi a un e-service archiviato [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Il fallimento della data preparation ha impedito la corretta archiviazione dell’e-service, condizione necessaria per l’esecuzione del test.

**PROCEDURE**

Dall’analisi dei log di esecuzione è emerso che il test è fallito a causa del mancato completamento della data preparation. Il test è stato successivamente rieseguito con successo in locale, dopo il corretto completamento della data preparation.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Status HTTP di errore per AUTHORIZATION_ESERVICE_IN_ARCHIVED_STATE__POST_PRODUCER_KEYCHAINS_PRODUCER_KEYCHAIN_ID_ESERVICES] 
Expecting value to be false but was true
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:62)
	at ✽.il messaggio di errore corrisponde al caso "AUTHORIZATION_ESERVICE_IN_ARCHIVED_STATE__POST_PRODUCER_KEYCHAINS_PRODUCER_KEYCHAIN_ID_ESERVICES"(classpath:feature-expanded/authorization/operazioni-messaggi-errore.feature:88)

````


---

### 9. [ERROR_004] - Impossibilità di proporre una delega in erogazione a un ente non pubblico [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per DELEGATION_DELEGATION_NOT_ALLOWED_FOR_TENANT__POST_PRODUCERS_DELEGATIONS in lingua it] 
expected: "Non puoi scegliere questo ente per la delega perché non è una Pubblica Amministrazione. Scegli un altro ente."
 but was: "Non puoi scegliere questo ente per la delega all’erogazione perché non è più disponibile a riceverla. Scegli un altro ente."
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "DELEGATION_DELEGATION_NOT_ALLOWED_FOR_TENANT__POST_PRODUCERS_DELEGATIONS"(classpath:feature-expanded/delegation/operazioni-messaggi-errore.feature:83)

````


---

### 10. [ERROR_004] - Impossibilità di proporre una delega in erogazione a un ente non pubblico [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per DELEGATION_DELEGATION_NOT_ALLOWED_FOR_TENANT__POST_PRODUCERS_DELEGATIONS in lingua en] 
expected: "You can't select this party for the delegation because it isn't a Public Administration. Select another party."
 but was: "You can't select this party for the production delegation because it is no longer available to receive it. Select another party."
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "DELEGATION_DELEGATION_NOT_ALLOWED_FOR_TENANT__POST_PRODUCERS_DELEGATIONS"(classpath:feature-expanded/delegation/operazioni-messaggi-errore.feature:94)

````


---

### 11. [ERROR_007] - Impossibilità di proporre una delega in fruizione a un ente non pubblico [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per DELEGATION_DELEGATION_NOT_ALLOWED_FOR_TENANT__POST_CONSUMERS_DELEGATIONS in lingua it] 
expected: "Non puoi scegliere questo ente per la delega perché non è una Pubblica Amministrazione. Scegli un altro ente."
 but was: "Non puoi scegliere questo ente per la delega alla fruizione perché non è più disponibile a riceverla. Scegli un altro ente."
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "DELEGATION_DELEGATION_NOT_ALLOWED_FOR_TENANT__POST_CONSUMERS_DELEGATIONS"(classpath:feature-expanded/delegation/operazioni-messaggi-errore.feature:194)

````


---

### 12. [ERROR_007] - Impossibilità di proporre una delega in fruizione a un ente non pubblico [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per DELEGATION_DELEGATION_NOT_ALLOWED_FOR_TENANT__POST_CONSUMERS_DELEGATIONS in lingua en] 
expected: "You can't select this party for the delegation because it isn't a Public Administration. Select another party."
 but was: "You can't select this party for the consumption delegation because it is no longer available to receive it. Select another party."
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "DELEGATION_DELEGATION_NOT_ALLOWED_FOR_TENANT__POST_CONSUMERS_DELEGATIONS"(classpath:feature-expanded/delegation/operazioni-messaggi-errore.feature:206)

````


---

### 13. [ERROR_056] - Impossibilità per un ente diverso dal delegato di annullare l'archiviazione di una versione [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:32)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:23)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorGateway.submitDelegatedArchivingRequest(BffEServiceDescriptorGateway.java:272)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy161.submitDelegatedArchivingRequest(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase.submitDelegatedArchivingRequest(EServiceDescriptorUseCase.java:255)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceSteps.submitDelegatedDescriptorArchivingRequest(EServiceSteps.java:231)
	at ✽.una richiesta di archiviazione della versione 1 dell'e-service inoltrata al delegante con 60 giorni di preavviso e una motivazione valida(classpath:feature-expanded/eservice/operazioni-messaggi-errore.feature:746)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@56db6d6a> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 16 more

````


---

### 14. [ERROR_056] - Impossibilità per un ente diverso dal delegato di annullare l'archiviazione di una versione [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:32)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:23)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorGateway.submitDelegatedArchivingRequest(BffEServiceDescriptorGateway.java:272)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy161.submitDelegatedArchivingRequest(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase.submitDelegatedArchivingRequest(EServiceDescriptorUseCase.java:255)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceSteps.submitDelegatedDescriptorArchivingRequest(EServiceSteps.java:231)
	at ✽.una richiesta di archiviazione della versione 1 dell'e-service inoltrata al delegante con 60 giorni di preavviso e una motivazione valida(classpath:feature-expanded/eservice/operazioni-messaggi-errore.feature:767)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@25e09933> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 16 more

````


---

### 15. [ERROR_057] - Impossibilità di allegare un documento dopo la revoca della delega [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per CATALOG_OPERATION_FORBIDDEN__POST_ESERVICES_E_SERVICE_ID_DESCRIPTORS_DESCRIPTOR_ID_DOCUMENTS in lingua it] 
expected: "Non puoi caricare il file perché la tua delega per l’erogazione di questo e-service non è più attiva. Torna ai tuoi e-service per vedere quelli che puoi gestire."
 but was: null
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "CATALOG_OPERATION_FORBIDDEN__POST_ESERVICES_E_SERVICE_ID_DESCRIPTORS_DESCRIPTOR_ID_DOCUMENTS"(classpath:feature-expanded/eservice/operazioni-messaggi-errore.feature:787)

````


---

### 16. [ERROR_057] - Impossibilità di allegare un documento dopo la revoca della delega [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per CATALOG_OPERATION_FORBIDDEN__POST_ESERVICES_E_SERVICE_ID_DESCRIPTORS_DESCRIPTOR_ID_DOCUMENTS in lingua en] 
expected: "You can't upload the file because your delegation for producing this e-service is no longer active. Go back to your e-services to see which ones you can manage."
 but was: null
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "CATALOG_OPERATION_FORBIDDEN__POST_ESERVICES_E_SERVICE_ID_DESCRIPTORS_DESCRIPTOR_ID_DOCUMENTS"(classpath:feature-expanded/eservice/operazioni-messaggi-errore.feature:804)

````


---

### 17. [ERROR_066] - Impossibilità di modificare la configurazione di una versione dopo la revoca della delega [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per CATALOG_OPERATION_FORBIDDEN__POST_ESERVICES_E_SERVICE_ID_DESCRIPTORS_DESCRIPTOR_ID_UPDATE in lingua it] 
expected: "Non puoi salvare le modifiche di questa versione: la tua delega per l’erogazione di questo e-service non è più attiva. Torna ai tuoi e-service per vedere quelli che puoi gestire."
 but was: null
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "CATALOG_OPERATION_FORBIDDEN__POST_ESERVICES_E_SERVICE_ID_DESCRIPTORS_DESCRIPTOR_ID_UPDATE"(classpath:feature-expanded/eservice/operazioni-messaggi-errore.feature:1130)

````


---

### 18. [ERROR_066] - Impossibilità di modificare la configurazione di una versione dopo la revoca della delega [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per CATALOG_OPERATION_FORBIDDEN__POST_ESERVICES_E_SERVICE_ID_DESCRIPTORS_DESCRIPTOR_ID_UPDATE in lingua en] 
expected: "You can’t save changes to this e-service version: your delegation for producing this e-service is no longer active. Go back to your e-services to see which ones you can manage."
 but was: null
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "CATALOG_OPERATION_FORBIDDEN__POST_ESERVICES_E_SERVICE_ID_DESCRIPTORS_DESCRIPTOR_ID_UPDATE"(classpath:feature-expanded/eservice/operazioni-messaggi-errore.feature:1149)

````


---

### 19. [ERROR_195] - Rifiuto di un allegato all'annotazione in un formato diverso da PDF [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il campo userMessage non è valorizzato; di conseguenza, l’interfaccia mostra un errore generico anziché il messaggio specifico atteso.

**PROCEDURE**

L’analisi dei log e la riesecuzione del test in locale hanno evidenziato la restituzione di un errore generico anziché di quello specifico atteso.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per PURPOSE_TEMPLATE_INVALID_CONTENT_TYPE_DETECTED in lingua it] 
expected: "Non è stato possibile caricare il file. Puoi caricare solo file in formato PDF."
 but was: null
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "PURPOSE_TEMPLATE_INVALID_CONTENT_TYPE_DETECTED"(classpath:feature-expanded/purpose-template/caricamento-annotazioni-messaggi-errore.feature:27)

````


---

### 20. [ERROR_195] - Rifiuto di un allegato all'annotazione in un formato diverso da PDF [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Il campo userMessage non è valorizzato; di conseguenza, l’interfaccia mostra un errore generico anziché il messaggio specifico atteso.

**PROCEDURE**

L’analisi dei log e la riesecuzione del test in locale hanno evidenziato la restituzione di un errore generico anziché di quello specifico atteso.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11559

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per PURPOSE_TEMPLATE_INVALID_CONTENT_TYPE_DETECTED in lingua en] 
expected: "The file could not be uploaded. You can only upload PDF files."
 but was: null
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "PURPOSE_TEMPLATE_INVALID_CONTENT_TYPE_DETECTED"(classpath:feature-expanded/purpose-template/caricamento-annotazioni-messaggi-errore.feature:42)

````


---

### 21. [ERROR_145] - Impossibilità per un operatore di sicurezza di scaricare l'analisi del rischio firmata [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il fallimento della data preparation nel processo di firma e pubblicazione dell’analisi del rischio comporta che, dopo la pubblicazione del template finalità, il documento firmato non risulti disponibile entro il tempo di attesa previsto.

**PROCEDURE**

Dall’analisi dei log di esecuzione è emerso che il test è fallito durante la data preparation, che non è stata completata correttamente.Il test è stato rieseguito con successo in locale a seguito della riesecuzione andata a buon fine della data preparation.

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 90 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:80)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:37)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:28)
	at it.pagopa.interop.bff.purpose_template.infrastructure.BffPurposeTemplateGateway.awaitSignedRiskAnalysisDocumentAvailable(BffPurposeTemplateGateway.java:312)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy172.awaitSignedRiskAnalysisDocumentAvailable(Unknown Source)
	at it.pagopa.interop.common.purpose_template.application.PurposeTemplateUseCase.awaitSignedRiskAnalysisDocumentAvailable(PurposeTemplateUseCase.java:171)
	at it.pagopa.interop.common.purpose_template.infrastructure.cucumber.PurposeTemplateSteps.signedRiskAnalysisDocumentForPurposeTemplateAvailable(PurposeTemplateSteps.java:357)
	at ✽.il documento firmato di analisi del rischio del template finalità disponibile(classpath:feature-expanded/purpose-template/operazioni-messaggi-errore.feature:390)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@19beaa96> within 1 minutes  30 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 16 more

````


---

### 22. [ERROR_145] - Impossibilità per un operatore di sicurezza di scaricare l'analisi del rischio firmata [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Il fallimento della data preparation nel processo di firma e pubblicazione dell’analisi del rischio comporta che, dopo la pubblicazione del template finalità, il documento firmato non risulti disponibile entro il tempo di attesa previsto.

**PROCEDURE**

Dall’analisi dei log di esecuzione è emerso che il test è fallito durante la data preparation, che non è stata completata correttamente.Il test è stato rieseguito con successo in locale a seguito della riesecuzione andata a buon fine della data preparation.

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 90 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:80)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:37)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:28)
	at it.pagopa.interop.bff.purpose_template.infrastructure.BffPurposeTemplateGateway.awaitSignedRiskAnalysisDocumentAvailable(BffPurposeTemplateGateway.java:312)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy172.awaitSignedRiskAnalysisDocumentAvailable(Unknown Source)
	at it.pagopa.interop.common.purpose_template.application.PurposeTemplateUseCase.awaitSignedRiskAnalysisDocumentAvailable(PurposeTemplateUseCase.java:171)
	at it.pagopa.interop.common.purpose_template.infrastructure.cucumber.PurposeTemplateSteps.signedRiskAnalysisDocumentForPurposeTemplateAvailable(PurposeTemplateSteps.java:357)
	at ✽.il documento firmato di analisi del rischio del template finalità disponibile(classpath:feature-expanded/purpose-template/operazioni-messaggi-errore.feature:409)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@3dcf9d24> within 1 minutes  30 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 16 more

````


---

### 23. [ERROR_013] - Impossibilità di assegnare un attributo certificato già posseduto dall'ente [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Errore relativo ad una mancanza lato test poichè il nome dell'attributo viene generato casualmente e non corrisponde a quello usato per il confronto.Escluso ciò , il messaggio appare corretto

**PROCEDURE**

Analisi dei log e riesecuzione locale ha dimostrato che l'errore è dovuto ad una mancanza lato test poichè il nome dell'attributo viene generato casualmente e non corrisponde a quello usato per il confronto.Escluso ciò , il messaggio appare corretto. Il test è stato fixato e rieseguito correttamente.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per TENANT_CERTIFIED_ATTRIBUTE_ALREADY_ASSIGNED__POST_TENANTS_TENANT_ID_ATTRIBUTES_CERTIFIED in lingua it] 
expected: "L’ente possiede già l'attributo certificato CERT-1. Aggiorna la pagina."
 but was: "L’ente possiede già l'attributo certificato attribute-CERT-1-d68b9299-0482-4416-b65f-c41728d21957-CERTIFIED. Aggiorna la pagina."
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessageWithValues(BffErrorMessageSteps.java:37)
	at ✽.il messaggio di errore corrisponde al caso "TENANT_CERTIFIED_ATTRIBUTE_ALREADY_ASSIGNED__POST_TENANTS_TENANT_ID_ATTRIBUTES_CERTIFIED" con i valori:(classpath:feature-expanded/tenant/operazioni-messaggi-errore.feature:54)

````


---

### 24. [ERROR_013] - Impossibilità di assegnare un attributo certificato già posseduto dall'ente [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Errore relativo ad una mancanza lato test poichè il nome dell'attributo viene generato casualmente e non corrisponde a quello usato per il confronto.Escluso ciò , il messaggio appare corretto

**PROCEDURE**

Analisi dei log e riesecuzione locale ha dimostrato che l'errore è dovuto ad una mancanza lato test poichè il nome dell'attributo viene generato casualmente e non corrisponde a quello usato per il confronto.Escluso ciò , il messaggio appare corretto. Il test è stato fixato e rieseguito correttamente.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per TENANT_CERTIFIED_ATTRIBUTE_ALREADY_ASSIGNED__POST_TENANTS_TENANT_ID_ATTRIBUTES_CERTIFIED in lingua en] 
expected: "The party already has the certified attribute CERT-1. Refresh the page."
 but was: "The party already has the certified attribute attribute-CERT-1-678db1d5-a2f3-4f09-a247-2fe73ce628f0-CERTIFIED. Refresh the page."
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessageWithValues(BffErrorMessageSteps.java:37)
	at ✽.il messaggio di errore corrisponde al caso "TENANT_CERTIFIED_ATTRIBUTE_ALREADY_ASSIGNED__POST_TENANTS_TENANT_ID_ATTRIBUTES_CERTIFIED" con i valori:(classpath:feature-expanded/tenant/operazioni-messaggi-errore.feature:73)

````


---

### 25. [ERROR_014] - Impossibilità di assegnare un attributo certificato discreto già posseduto dall'ente [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
java.lang.IllegalArgumentException: Missing copy placeholder value: attributeName
	at it.pagopa.interop.common.infrastructure.copy.CopyTemplateResolver.render(CopyTemplateResolver.java:44)
	at it.pagopa.interop.common.infrastructure.copy.ExpectedErrorMessages.render(ExpectedErrorMessages.java:116)
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:57)
	at ✽.il messaggio di errore corrisponde al caso "TENANT_CERTIFIED_ATTRIBUTE_ALREADY_ASSIGNED__POST_TENANTS_TENANT_ID_ATTRIBUTES_CERTIFIED_DISCRETE"(classpath:feature-expanded/tenant/operazioni-messaggi-errore.feature:91)

````


---

### 26. [ERROR_014] - Impossibilità di assegnare un attributo certificato discreto già posseduto dall'ente [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
java.lang.IllegalArgumentException: Missing copy placeholder value: attributeName
	at it.pagopa.interop.common.infrastructure.copy.CopyTemplateResolver.render(CopyTemplateResolver.java:44)
	at it.pagopa.interop.common.infrastructure.copy.ExpectedErrorMessages.render(ExpectedErrorMessages.java:116)
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:57)
	at ✽.il messaggio di errore corrisponde al caso "TENANT_CERTIFIED_ATTRIBUTE_ALREADY_ASSIGNED__POST_TENANTS_TENANT_ID_ATTRIBUTES_CERTIFIED_DISCRETE"(classpath:feature-expanded/tenant/operazioni-messaggi-errore.feature:108)

````


---

### 27. [ERROR_016] - Impossibilità per un ente non pubblico di abilitarsi alle deleghe [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per TENANT_OPERATION_FORBIDDEN in lingua it] 
expected: "Non puoi aggiornare la disponibilità alle deleghe perché il tuo ente non è una Pubblica Amministrazione e quindi non è abilitato a usarle."
 but was: null
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "TENANT_OPERATION_FORBIDDEN"(classpath:feature-expanded/tenant/operazioni-messaggi-errore.feature:166)

````


---

### 28. [ERROR_016] - Impossibilità per un ente non pubblico di abilitarsi alle deleghe [Given=BFF:en,When=BFF:en,Then=BFF:en]

**RESULT**

Il test fallito non risulta riproducibile a FE, pertanto non si ritiene il KO impattante ai fini del rilascio della feature

**PROCEDURE**

A seguito di un’analisi svolta prima dell’implementazione dei test, il test è stato annotato come non riproducibile sul frontend.

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [userMessage per TENANT_OPERATION_FORBIDDEN in lingua en] 
expected: "You can't update your delegation availability because your party is not a Public Administration and therefore isn't eligible to use delegations."
 but was: null
	at it.pagopa.interop.bff.infrastructure.cucumber.BffErrorMessageSteps.assertErrorMessage(BffErrorMessageSteps.java:66)
	at ✽.il messaggio di errore corrisponde al caso "TENANT_OPERATION_FORBIDDEN"(classpath:feature-expanded/tenant/operazioni-messaggi-errore.feature:178)

````

</details>
