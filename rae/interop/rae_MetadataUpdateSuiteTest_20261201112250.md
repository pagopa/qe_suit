# 20261201 Report Analisi Esiti (RAE) MetadataUpdateSuiteTest QA

| Campo | Valore |
| --- | --- |
| Release | [INTEROP]-2.25.0-RC2 |
| Scope | NIGHTLY |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-19770 |
| Data e ora | 2026-12-01T11:08:09Z |
| Durata | 00:14:06 |
| Numero KO | 32 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/46629598220/attempts/2 |
| Suite | MetadataUpdateSuiteTest |
| Ambiente | qa |
| Executor | manu71 |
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

## 32 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 32 KO</summary>

### 1. [CLIENT_UPDATE_METADATA_2B] - L'amministratore aggiorna i metadati del client interop ma la modifica risulta vietata [Given=BFF,When=M2M,Then=M2M]

**RESULT**

La richiesta viene rifiutata con HTTP 404, ma il codice di errore atteso per questo scenario è 403.

**PROCEDURE**

Eseguire nello scenario CLIENT_UPDATE_METADATA_2B la PATCH /v3/clients/{clientId}. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11643

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Modifica dei metadati del client vietata] 
expected: 403
 but was: 404
	at it.pagopa.interop.m2m.client.infrastructure.M2MClientGateway.shouldFailToUpdateMetadataAsForbidden(M2MClientGateway.java:103)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy154.shouldFailToUpdateMetadataAsForbidden(Unknown Source)
	at it.pagopa.interop.common.client.application.ClientUseCase.shouldFailToUpdateMetadataAsForbidden(ClientUseCase.java:75)
	at it.pagopa.interop.common.client.infrastructure.cucumber.ClientSteps.shouldFailToUpdateMetadataAsForbidden(ClientSteps.java:168)
	at ✽.la richiesta di modifica fallisce come operazione vietata(classpath:feature-expanded/client/client-update-metadata.feature:115)

````


---

### 2. [ESERVICE_TEMPLATE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #2 | line: 98]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_TEMPLATE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati del template e-service in stato pubblicato. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11743

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateGateway.shouldFailToUpdateEServiceTemplateMetadata(BffEServiceTemplateGateway.java:118)
	at jdk.internal.reflect.GeneratedMethodAccessor774.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy168.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.application.EServiceTemplateUseCase.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUseCase.java:54)
	at it.pagopa.interop.common.journey.infrastructure.EServiceTemplateJourneyImpl.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateJourneyImpl.java:88)
	at jdk.internal.reflect.GeneratedMethodAccessor773.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceTemplateMetadataUpdatesSteps.java:166)
	at ✽.la modifica dei metadati del template e-service viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice-template/eservice-template-update-metadata.feature:93)

````


---

### 3. [ESERVICE_TEMPLATE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #3 | line: 99]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_TEMPLATE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati del template e-service in stato pubblicato. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11743

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateGateway.shouldFailToUpdateEServiceTemplateMetadata(BffEServiceTemplateGateway.java:118)
	at jdk.internal.reflect.GeneratedMethodAccessor774.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy168.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.application.EServiceTemplateUseCase.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUseCase.java:54)
	at it.pagopa.interop.common.journey.infrastructure.EServiceTemplateJourneyImpl.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateJourneyImpl.java:88)
	at jdk.internal.reflect.GeneratedMethodAccessor773.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceTemplateMetadataUpdatesSteps.java:166)
	at ✽.la modifica dei metadati del template e-service viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice-template/eservice-template-update-metadata.feature:93)

````


---

### 4. [ESERVICE_TEMPLATE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #4 | line: 100]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_TEMPLATE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati del template e-service in stato pubblicato. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11743

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateGateway.shouldFailToUpdateEServiceTemplateMetadata(BffEServiceTemplateGateway.java:118)
	at jdk.internal.reflect.GeneratedMethodAccessor774.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy168.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.application.EServiceTemplateUseCase.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUseCase.java:54)
	at it.pagopa.interop.common.journey.infrastructure.EServiceTemplateJourneyImpl.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateJourneyImpl.java:88)
	at jdk.internal.reflect.GeneratedMethodAccessor773.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceTemplateMetadataUpdatesSteps.java:166)
	at ✽.la modifica dei metadati del template e-service viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice-template/eservice-template-update-metadata.feature:93)

````


---

### 5. [ESERVICE_TEMPLATE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #5 | line: 101]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_TEMPLATE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati del template e-service in stato pubblicato. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11743

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateGateway.shouldFailToUpdateEServiceTemplateMetadata(BffEServiceTemplateGateway.java:118)
	at jdk.internal.reflect.GeneratedMethodAccessor774.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy168.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.application.EServiceTemplateUseCase.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUseCase.java:54)
	at it.pagopa.interop.common.journey.infrastructure.EServiceTemplateJourneyImpl.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateJourneyImpl.java:88)
	at jdk.internal.reflect.GeneratedMethodAccessor773.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceTemplateMetadataUpdatesSteps.java:166)
	at ✽.la modifica dei metadati del template e-service viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice-template/eservice-template-update-metadata.feature:93)

````


---

### 6. [ESERVICE_TEMPLATE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #6 | line: 102]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

procedure: | Eseguire nello scenario ESERVICE_TEMPLATE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati del template e-service in stato pubblicato. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11743

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateGateway.shouldFailToUpdateEServiceTemplateMetadata(BffEServiceTemplateGateway.java:118)
	at jdk.internal.reflect.GeneratedMethodAccessor774.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy168.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.application.EServiceTemplateUseCase.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUseCase.java:54)
	at it.pagopa.interop.common.journey.infrastructure.EServiceTemplateJourneyImpl.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateJourneyImpl.java:88)
	at jdk.internal.reflect.GeneratedMethodAccessor773.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceTemplateMetadataUpdatesSteps.java:166)
	at ✽.la modifica dei metadati del template e-service viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice-template/eservice-template-update-metadata.feature:93)

````


---

### 7. [ESERVICE_TEMPLATE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #7 | line: 103]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_TEMPLATE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati del template e-service in stato pubblicato. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11743

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateGateway.shouldFailToUpdateEServiceTemplateMetadata(BffEServiceTemplateGateway.java:118)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy168.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.application.EServiceTemplateUseCase.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUseCase.java:54)
	at it.pagopa.interop.common.journey.infrastructure.EServiceTemplateJourneyImpl.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateJourneyImpl.java:88)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceTemplateMetadataUpdatesSteps.java:166)
	at ✽.la modifica dei metadati del template e-service viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice-template/eservice-template-update-metadata.feature:93)

````


---

### 8. [ESERVICE_TEMPLATE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #2 | line: 123]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_TEMPLATE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati del template e-service in stato pubblicato. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11744

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateGateway.shouldFailToUpdateEServiceTemplateMetadata(BffEServiceTemplateGateway.java:118)
	at jdk.internal.reflect.GeneratedMethodAccessor774.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy168.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.application.EServiceTemplateUseCase.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUseCase.java:54)
	at it.pagopa.interop.common.journey.infrastructure.EServiceTemplateJourneyImpl.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateJourneyImpl.java:88)
	at jdk.internal.reflect.GeneratedMethodAccessor773.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceTemplateMetadataUpdatesSteps.java:166)
	at ✽.la modifica dei metadati del template e-service viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice-template/eservice-template-update-metadata.feature:118)

````


---

### 9. [ESERVICE_TEMPLATE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #3 | line: 124]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_TEMPLATE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati del template e-service in stato pubblicato. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11744

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateGateway.shouldFailToUpdateEServiceTemplateMetadata(BffEServiceTemplateGateway.java:118)
	at jdk.internal.reflect.GeneratedMethodAccessor774.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy168.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.application.EServiceTemplateUseCase.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUseCase.java:54)
	at it.pagopa.interop.common.journey.infrastructure.EServiceTemplateJourneyImpl.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateJourneyImpl.java:88)
	at jdk.internal.reflect.GeneratedMethodAccessor773.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceTemplateMetadataUpdatesSteps.java:166)
	at ✽.la modifica dei metadati del template e-service viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice-template/eservice-template-update-metadata.feature:118)

````


---

### 10. [ESERVICE_TEMPLATE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #4 | line: 125]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_TEMPLATE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati del template e-service in stato pubblicato. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11744

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateGateway.shouldFailToUpdateEServiceTemplateMetadata(BffEServiceTemplateGateway.java:118)
	at jdk.internal.reflect.GeneratedMethodAccessor774.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy168.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.application.EServiceTemplateUseCase.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUseCase.java:54)
	at it.pagopa.interop.common.journey.infrastructure.EServiceTemplateJourneyImpl.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateJourneyImpl.java:88)
	at jdk.internal.reflect.GeneratedMethodAccessor773.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceTemplateMetadataUpdatesSteps.java:166)
	at ✽.la modifica dei metadati del template e-service viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice-template/eservice-template-update-metadata.feature:118)

````


---

### 11. [ESERVICE_TEMPLATE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #5 | line: 126]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_TEMPLATE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati del template e-service in stato pubblicato. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11744

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateGateway.shouldFailToUpdateEServiceTemplateMetadata(BffEServiceTemplateGateway.java:118)
	at jdk.internal.reflect.GeneratedMethodAccessor774.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy168.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.application.EServiceTemplateUseCase.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUseCase.java:54)
	at it.pagopa.interop.common.journey.infrastructure.EServiceTemplateJourneyImpl.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateJourneyImpl.java:88)
	at jdk.internal.reflect.GeneratedMethodAccessor773.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceTemplateMetadataUpdatesSteps.java:166)
	at ✽.la modifica dei metadati del template e-service viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice-template/eservice-template-update-metadata.feature:118)

````


---

### 12. [ESERVICE_TEMPLATE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #6 | line: 127]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_TEMPLATE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati del template e-service in stato pubblicato. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11744

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateGateway.shouldFailToUpdateEServiceTemplateMetadata(BffEServiceTemplateGateway.java:118)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy168.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.application.EServiceTemplateUseCase.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUseCase.java:54)
	at it.pagopa.interop.common.journey.infrastructure.EServiceTemplateJourneyImpl.shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateJourneyImpl.java:88)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceTemplateMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceTemplateMetadataUpdatesSteps.java:166)
	at ✽.la modifica dei metadati del template e-service viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice-template/eservice-template-update-metadata.feature:118)

````


---

### 13. [ESERVICE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #2 | line: 354]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11745

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:349)

````


---

### 14. [ESERVICE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #3 | line: 355]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11745

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:349)

````


---

### 15. [ESERVICE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #4 | line: 356]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11745

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:349)

````


---

### 16. [ESERVICE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #5 | line: 357]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11745

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:349)

````


---

### 17. [ESERVICE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #6 | line: 358]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11745

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:349)

````


---

### 18. [ESERVICE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #7 | line: 359]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11745

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:349)

````


---

### 19. [ESERVICE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #8 | line: 360]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11745

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:349)

````


---

### 20. [ESERVICE_METADATA_PROTECTION_1] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #9 | line: 361]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11745

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:349)

````


---

### 21. [ESERVICE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #2 | line: 383]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11746

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:378)

````


---

### 22. [ESERVICE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #3 | line: 384]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11746

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:378)

````


---

### 23. [ESERVICE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #4 | line: 385]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11746

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:378)

````


---

### 24. [ESERVICE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #5 | line: 386]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11746

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:378)

````


---

### 25. [ESERVICE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #6 | line: 387]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11746

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:378)

````


---

### 26. [ESERVICE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #7 | line: 388]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11746

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:378)

````


---

### 27. [ESERVICE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #8 | line: 389]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11746

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:378)

````


---

### 28. [ESERVICE_METADATA_PROTECTION_1_M2M] - Rifiuto della richiesta di modifica in presenza di metadati non ammessi [Given=BFF,When=M2M,Then=BFF] [Examples: (senza nome) | Example #9 | line: 390]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per il metadato non ammesso.

**PROCEDURE**

Eseguire nello scenario ESERVICE_METADATA_PROTECTION_1 la PATCH di modifica dei metadati dell'e-service ES-1. Includere il campo ammesso nome e il campo non ammesso. Confrontare lo status restituito con l'esito atteso e verificare che la risorsa resti invariata.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11746

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceGateway.shouldFailToUpdateEServiceMetadata(BffEServiceGateway.java:114)
	at jdk.internal.reflect.GeneratedMethodAccessor1055.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy159.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToUpdateEServiceMetadata(EServiceUseCase.java:41)
	at it.pagopa.interop.common.journey.infrastructure.EServiceJourneyImpl.shouldFailToUpdateEServiceMetadata(EServiceJourneyImpl.java:90)
	at jdk.internal.reflect.GeneratedMethodAccessor1054.invoke(Unknown Source)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy173.shouldFailToUpdateEServiceMetadata(Unknown Source)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceMetadataUpdatesSteps.shouldFailToUpdateMetadata(EServiceMetadataUpdatesSteps.java:197)
	at ✽.la modifica dei metadati dell'e-service "ES-1" viene rifiutata per OUT_OF_DRAFT_OPERATION_FIELD(classpath:feature-expanded/eservice/eservice-update-metadata.feature:378)

````


---

### 29. [PURPOSE_METADATA_OPERATIONAL_FIELDS_2A] - In stato pubblicato non è possibile aggiornare i metadati con i campi operativi per una finalità [Given=BFF,When=BFF,Then=BFF]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per conflitto di risorsa. I campi operativi non devono essere modificabili dopo la pubblicazione.

**PROCEDURE**

Eseguire nello scenario PURPOSE_METADATA_OPERATIONAL_FIELDS_2A la modifica dei metadati della finalità in stato ACTIVE. Inviare title, description e i campi operativi isFreeOfCharge, freeOfChargeReason e dailyCalls. Confrontare lo status restituito con l'esito atteso e verificare che la finalità conservi stato e dati di riferimento.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11748

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Modifica dei metadati della finalita in conflitto] 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.purpose.infrastructure.BffPurposeGateway.shouldFailToUpdatePurposeMetadataAsConflict(BffPurposeGateway.java:82)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy171.shouldFailToUpdatePurposeMetadataAsConflict(Unknown Source)
	at it.pagopa.interop.common.purpose.application.PurposeUseCase.shouldFailToUpdatePurposeMetadataAsConflict(PurposeUseCase.java:74)
	at it.pagopa.interop.common.purpose.infrastructure.cucumber.PurposeSteps.shouldFailToUpdatePurposeMetadataAsConflict(PurposeSteps.java:179)
	at ✽.la richiesta di modifica dei metadati della finalità fallisce per conflitto di risorsa(classpath:feature-expanded/purpose/purpose-update-metadata.feature:982)

````


---

### 30. [PURPOSE_METADATA_OPERATIONAL_FIELDS_2A] - In stato pubblicato non è possibile aggiornare i metadati con i campi operativi per una finalità [Given=BFF,When=M2M,Then=M2M]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per conflitto di risorsa. I campi operativi non devono essere modificabili dopo la pubblicazione.

**PROCEDURE**

Eseguire nello scenario PURPOSE_METADATA_OPERATIONAL_FIELDS_2A la modifica dei metadati della finalità in stato ACTIVE. Inviare title, description e i campi operativi isFreeOfCharge, freeOfChargeReason e dailyCalls. Confrontare lo status restituito con l'esito atteso e verificare che la finalità conservi stato e dati di riferimento.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11748

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Modifica dei metadati della finalita in conflitto] 
expected: 409
 but was: 400
	at it.pagopa.interop.m2m.purpose.infrastructure.M2MPurposeGateway.shouldFailToUpdatePurposeMetadataAsConflict(M2MPurposeGateway.java:62)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy171.shouldFailToUpdatePurposeMetadataAsConflict(Unknown Source)
	at it.pagopa.interop.common.purpose.application.PurposeUseCase.shouldFailToUpdatePurposeMetadataAsConflict(PurposeUseCase.java:74)
	at it.pagopa.interop.common.purpose.infrastructure.cucumber.PurposeSteps.shouldFailToUpdatePurposeMetadataAsConflict(PurposeSteps.java:179)
	at ✽.la richiesta di modifica dei metadati della finalità fallisce per conflitto di risorsa(classpath:feature-expanded/purpose/purpose-update-metadata.feature:1001)

````


---

### 31. [PURPOSE_METADATA_OPERATIONAL_FIELDS_2B] - In stato pubblicato non è possibile aggiornare i metadati con i campi operativi per una finalità inversa [Given=BFF,When=BFF,Then=BFF]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per conflitto di risorsa. I campi operativi non devono essere modificabili dopo la pubblicazione.

**PROCEDURE**

Eseguire nello scenario PURPOSE_METADATA_OPERATIONAL_FIELDS_2B la modifica dei metadati della finalità inversa in stato ACTIVE. Inviare title, description e i campi operativi isFreeOfCharge, freeOfChargeReason e dailyCalls. Confrontare lo status restituito con l'esito atteso e verificare che la finalità conservi stato e dati di riferimento.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11749

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Modifica dei metadati della finalita in conflitto] 
expected: 409
 but was: 400
	at it.pagopa.interop.bff.purpose.infrastructure.BffPurposeGateway.shouldFailToUpdatePurposeMetadataAsConflict(BffPurposeGateway.java:82)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy171.shouldFailToUpdatePurposeMetadataAsConflict(Unknown Source)
	at it.pagopa.interop.common.purpose.application.PurposeUseCase.shouldFailToUpdatePurposeMetadataAsConflict(PurposeUseCase.java:74)
	at it.pagopa.interop.common.purpose.infrastructure.cucumber.PurposeSteps.shouldFailToUpdatePurposeMetadataAsConflict(PurposeSteps.java:179)
	at ✽.la richiesta di modifica dei metadati della finalità fallisce per conflitto di risorsa(classpath:feature-expanded/purpose/purpose-update-metadata.feature:1024)

````


---

### 32. [PURPOSE_METADATA_OPERATIONAL_FIELDS_2B] - In stato pubblicato non è possibile aggiornare i metadati con i campi operativi per una finalità inversa [Given=BFF,When=M2M,Then=M2M]

**RESULT**

La richiesta viene rifiutata con HTTP 400, ma lo scenario attende HTTP 409 per conflitto di risorsa. I campi operativi non devono essere modificabili dopo la pubblicazione.

**PROCEDURE**

Eseguire nello scenario PURPOSE_METADATA_OPERATIONAL_FIELDS_2B tramite M2M la modifica dei metadati della finalità inversa in stato ACTIVE. Inviare title "primo nome", description "prima descrizione" e i campi operativi isFreeOfCharge, freeOfChargeReason e dailyCalls. Confrontare lo status restituito con l'esito atteso e verificare che la finalità conservi stato e dati di riferimento.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11749

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Modifica dei metadati della finalita in conflitto] 
expected: 409
 but was: 400
	at it.pagopa.interop.m2m.purpose.infrastructure.M2MPurposeGateway.shouldFailToUpdatePurposeMetadataAsConflict(M2MPurposeGateway.java:62)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy171.shouldFailToUpdatePurposeMetadataAsConflict(Unknown Source)
	at it.pagopa.interop.common.purpose.application.PurposeUseCase.shouldFailToUpdatePurposeMetadataAsConflict(PurposeUseCase.java:74)
	at it.pagopa.interop.common.purpose.infrastructure.cucumber.PurposeSteps.shouldFailToUpdatePurposeMetadataAsConflict(PurposeSteps.java:179)
	at ✽.la richiesta di modifica dei metadati della finalità fallisce per conflitto di risorsa(classpath:feature-expanded/purpose/purpose-update-metadata.feature:1047)

````

</details>
