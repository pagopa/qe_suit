# 20261210 Report Analisi Esiti (RAE) NrtStandardSuiteTest QA

| Campo | Valore |
| --- | --- |
| Release | [RELEASE 2.26.0] |
| Scope | NIGHTLY |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-20084 |
| Data e ora | 2026-12-10T08:42:44Z |
| Durata | 00:37:48 |
| Numero KO | 116 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/48506968629/attempts/1 |
| Suite | NrtStandardSuiteTest |
| Ambiente | qa |
| Executor | emanuele-scozzafava |
| Source branch | develop |

### Guida alla compilazione dei campi

- **Result** *(obbligatorio)*: descrivere il motivo del KO e l’esito dell’analisi in modo chiaro e sintetico, senza ripercorrere i singoli passaggi dell’indagine.
- **Procedure** *(obbligatorio)*: documentare passo per passo le verifiche svolte per arrivare al risultato. Se è già stato effettuato un intervento, includere il link alla PR o al ticket relativo.
- **BUG SUITE**: indicare il ticket Jira relativo a un difetto della suite di test. Obbligatorio se non è presente un BUG PRODOTTO, salvo i casi motivati nella nota.
- **BUG PRODOTTO**: indicare il ticket Jira relativo a un difetto del prodotto. Se il problema riguarda componenti esterni (ad esempio SelfCare) e non esiste un ticket, spiegare il motivo nel campo Result. Obbligatorio se non è presente un BUG SUITE, salvo i casi motivati nella nota.

> **Nota:** in assenza di ticket specifici, l’analisi si basa esclusivamente sulle informazioni riportate in **Result** e **Procedure**.

## 8 - KO DOVUTI A BUG DI PRODOTTO NOTI

<details>
<summary>Mostra/nascondi 8 KO</summary>

### 1. [PRIVATE_CATALOG_ORDERING_PAGINATION_2] Ordinamenti richiesti esplicitamente [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #4 | line: 54]

**RESULT**

Nel KO analizzato sono presenti tutti e tre gli e-service attesi, ma il loro ordine relativo è diverso da quello previsto. La ri-esecuzione ha restituito una sequenza diversa da quella del KO iniziale. In QA il disallineamento è stato osservato per tutti e quattro i criteri espliciti di ordinamento per nome e data di creazione, sia crescente sia decrescente. L'ordine relativo deve rispettare il criterio selezionato sull'insieme dei risultati paginati e restare stabile a parità di dati, filtri e criterio. La causa tecnica resta da accertare.

**PROCEDURE**

Rieseguire in locale PRIVATE_CATALOG_ORDERING_PAGINATION_2 per l'esempio in KO, con un breakpoint all'inizio dell'hook After, prima che il teardown archivi o elimini gli e-service. Con l'esecuzione in pausa, consultare i log della riesecuzione e risalire ai nomi dei tre e-service a partire dagli ID riportati nell'asserzione. Confrontare il loro ordine relativo con quello atteso per il criterio selezionato. Mantenere l'esecuzione in pausa e ripetere da frontend la ricerca del Gherkin nel catalogo autenticato come PagoPA. Cercare «Sorte», filtrare per erogatore «Comune di Milano» e selezionare lo stesso ordinamento dell'esempio in KO. Scorrere tutte le pagine e verificare l'ordine relativo dei tre e-service identificati nei log. Ripetere la ricerca con gli stessi dati, filtri e ordinamento per verificare se la sequenza resta stabile.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11313

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Relative e-service order across catalog pages] 
Expecting actual:
  [1e2e0509-a2b5-43e9-af60-6dd6f1373b75,
    1fe93c36-3073-45df-88ae-d77bb2c19696,
    c792de85-31ca-4c27-88f6-6c494e7bff25]
to contain exactly (and in same order):
  [1e2e0509-a2b5-43e9-af60-6dd6f1373b75,
    c792de85-31ca-4c27-88f6-6c494e7bff25,
    1fe93c36-3073-45df-88ae-d77bb2c19696]
but there were differences at these indexes:
  - element at index 1: expected "c792de85-31ca-4c27-88f6-6c494e7bff25" but was "1fe93c36-3073-45df-88ae-d77bb2c19696"
  - element at index 2: expected "1fe93c36-3073-45df-88ae-d77bb2c19696" but was "c792de85-31ca-4c27-88f6-6c494e7bff25"

	at it.pagopa.interop.common.eservice.application.EServiceCatalogPaginationUseCase.scanRelativeOrder(EServiceCatalogPaginationUseCase.java:162)
	at it.pagopa.interop.common.eservice.application.EServiceCatalogPaginationUseCase.shouldContainInRelativeOrder(EServiceCatalogPaginationUseCase.java:82)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceCatalogAssertionSteps.shouldContainEServicesInRelativeOrder(EServiceCatalogAssertionSteps.java:63)
	at ✽.tra i risultati della ricerca, considerando tutte le pagine, i seguenti e-service compaiono in quest'ordine relativo:(classpath:feature-expanded/catalog/private-catalog-ordering-pagination.feature:43)

````


---

### 2. [CLIENT_UPDATE_METADATA_2B] - L'amministratore aggiorna i metadati del client interop ma la modifica risulta vietata [Given=BFF,When=M2M,Then=M2M]

**RESULT**

La richiesta viene rifiutata con HTTP 404, ma il codice di errore atteso per questo scenario è 403.

**PROCEDURE**

Eseguire nello scenario CLIENT_UPDATE_METADATA_2B la PATCH /v3/clients/{clientId}. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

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
	at jdk.proxy2/jdk.proxy2.$Proxy158.shouldFailToUpdateMetadataAsForbidden(Unknown Source)
	at it.pagopa.interop.common.client.application.ClientUseCase.shouldFailToUpdateMetadataAsForbidden(ClientUseCase.java:75)
	at it.pagopa.interop.common.client.infrastructure.cucumber.ClientSteps.shouldFailToUpdateMetadataAsForbidden(ClientSteps.java:168)
	at ✽.la richiesta di modifica fallisce come operazione vietata(classpath:feature-expanded/client/client-update-metadata.feature:116)

````


---

### 3. [ESERVICE_TEMPLATE_INTERFACE_6] Rifiuto di valori non ammessi come indirizzi SOAP [Given=BFF,When=BFF,Then=BFF] [Examples: markup-e-virgolette | Example #1]

**RESULT**

Dopo la creazione di un e-service da template SOAP pubblicato, il BFF ha ricevuto indirizzi contenenti markup o virgolette.

Per tutti e quattro gli esempi la richiesta di configurazione ha ricevuto HTTP 200 con l'ID del descrittore, anziché il rifiuto atteso. La run riportava un'attesa di HTTP 409.

**PROCEDURE**

Confrontare i valori inviati nel campo serverUrls e le risposte del BFF con il rifiuto atteso dalla feature.

Verificare dallo stack trace se il test raggiunge anche i controlli sull'interfaccia del descrittore e su quella del template.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11710

**ERROR LOG**

````text
java.lang.AssertionError: Expected status code 409 but was 200
	at it.pagopa.infrastructure.template.action.ResponseFinalizer.assertStatusCode(ResponseFinalizer.java:46)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorInterfaceGateway.shouldFailToConfigureSOAP(BffEServiceDescriptorInterfaceGateway.java:70)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorGateway.shouldFailToConfigureSOAPInterface(BffEServiceDescriptorGateway.java:168)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy165.shouldFailToConfigureSOAPInterface(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase.shouldFailToConfigureSOAPInterface(EServiceDescriptorUseCase.java:173)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateInstanceSteps.rejectSoapInterface(EServiceTemplateInstanceSteps.java:73)
	at ✽.l'erogatore tenta di configurare l'interfaccia SOAP del descrittore dell'e-service appena istanziato ottenendo un rifiuto per "URL non ammesso" con i seguenti indirizzi:(classpath:feature-expanded/eservice-template/eservice-template-instance-interface.feature:140)

````


---

### 4. [ESERVICE_TEMPLATE_INTERFACE_6] Rifiuto di valori non ammessi come indirizzi SOAP [Given=BFF,When=BFF,Then=BFF] [Examples: markup-e-virgolette | Example #2]

**RESULT**

Dopo la creazione di un e-service da template SOAP pubblicato, il BFF ha ricevuto indirizzi contenenti markup o virgolette.

Per tutti e quattro gli esempi la richiesta di configurazione ha ricevuto HTTP 200 con l'ID del descrittore, anziché il rifiuto atteso. La run riportava un'attesa di HTTP 409.

**PROCEDURE**

Confrontare i valori inviati nel campo serverUrls e le risposte del BFF con il rifiuto atteso dalla feature.

Verificare dallo stack trace se il test raggiunge anche i controlli sull'interfaccia del descrittore e su quella del template.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11710

**ERROR LOG**

````text
java.lang.AssertionError: Expected status code 409 but was 200
	at it.pagopa.infrastructure.template.action.ResponseFinalizer.assertStatusCode(ResponseFinalizer.java:46)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorInterfaceGateway.shouldFailToConfigureSOAP(BffEServiceDescriptorInterfaceGateway.java:70)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorGateway.shouldFailToConfigureSOAPInterface(BffEServiceDescriptorGateway.java:168)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy165.shouldFailToConfigureSOAPInterface(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase.shouldFailToConfigureSOAPInterface(EServiceDescriptorUseCase.java:173)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateInstanceSteps.rejectSoapInterface(EServiceTemplateInstanceSteps.java:73)
	at ✽.l'erogatore tenta di configurare l'interfaccia SOAP del descrittore dell'e-service appena istanziato ottenendo un rifiuto per "URL non ammesso" con i seguenti indirizzi:(classpath:feature-expanded/eservice-template/eservice-template-instance-interface.feature:140)

````


---

### 5. [ESERVICE_TEMPLATE_INTERFACE_6] Rifiuto di valori non ammessi come indirizzi SOAP [Given=BFF,When=BFF,Then=BFF] [Examples: markup-e-virgolette | Example #3]

**RESULT**

Dopo la creazione di un e-service da template SOAP pubblicato, il BFF ha ricevuto indirizzi contenenti markup o virgolette.

Per tutti e quattro gli esempi la richiesta di configurazione ha ricevuto HTTP 200 con l'ID del descrittore, anziché il rifiuto atteso. La run riportava un'attesa di HTTP 409.

**PROCEDURE**

Confrontare i valori inviati nel campo serverUrls e le risposte del BFF con il rifiuto atteso dalla feature.

Verificare dallo stack trace se il test raggiunge anche i controlli sull'interfaccia del descrittore e su quella del template.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11710

**ERROR LOG**

````text
java.lang.AssertionError: Expected status code 409 but was 200
	at it.pagopa.infrastructure.template.action.ResponseFinalizer.assertStatusCode(ResponseFinalizer.java:46)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorInterfaceGateway.shouldFailToConfigureSOAP(BffEServiceDescriptorInterfaceGateway.java:70)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorGateway.shouldFailToConfigureSOAPInterface(BffEServiceDescriptorGateway.java:168)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy165.shouldFailToConfigureSOAPInterface(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase.shouldFailToConfigureSOAPInterface(EServiceDescriptorUseCase.java:173)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateInstanceSteps.rejectSoapInterface(EServiceTemplateInstanceSteps.java:73)
	at ✽.l'erogatore tenta di configurare l'interfaccia SOAP del descrittore dell'e-service appena istanziato ottenendo un rifiuto per "URL non ammesso" con i seguenti indirizzi:(classpath:feature-expanded/eservice-template/eservice-template-instance-interface.feature:140)

````


---

### 6. [ESERVICE_TEMPLATE_INTERFACE_6] Rifiuto di valori non ammessi come indirizzi SOAP [Given=BFF,When=BFF,Then=BFF] [Examples: markup-e-virgolette | Example #4]

**RESULT**

Dopo la creazione di un e-service da template SOAP pubblicato, il BFF ha ricevuto indirizzi contenenti markup o virgolette.

Per tutti e quattro gli esempi la richiesta di configurazione ha ricevuto HTTP 200 con l'ID del descrittore, anziché il rifiuto atteso. La run riportava un'attesa di HTTP 409.

**PROCEDURE**

Confrontare i valori inviati nel campo serverUrls e le risposte del BFF con il rifiuto atteso dalla feature.

Verificare dallo stack trace se il test raggiunge anche i controlli sull'interfaccia del descrittore e su quella del template.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11710

**ERROR LOG**

````text
java.lang.AssertionError: Expected status code 409 but was 200
	at it.pagopa.infrastructure.template.action.ResponseFinalizer.assertStatusCode(ResponseFinalizer.java:46)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorInterfaceGateway.shouldFailToConfigureSOAP(BffEServiceDescriptorInterfaceGateway.java:70)
	at it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorGateway.shouldFailToConfigureSOAPInterface(BffEServiceDescriptorGateway.java:168)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy165.shouldFailToConfigureSOAPInterface(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase.shouldFailToConfigureSOAPInterface(EServiceDescriptorUseCase.java:173)
	at it.pagopa.interop.common.eservice_template.infrastructure.cucumber.EServiceTemplateInstanceSteps.rejectSoapInterface(EServiceTemplateInstanceSteps.java:73)
	at ✽.l'erogatore tenta di configurare l'interfaccia SOAP del descrittore dell'e-service appena istanziato ottenendo un rifiuto per "URL non ammesso" con i seguenti indirizzi:(classpath:feature-expanded/eservice-template/eservice-template-instance-interface.feature:140)

````


---

### 7. [ESERVICE_ARCHIVING_GRACE_PERIOD_1.1] - Impossibilità di archiviare un e-service prima di una sua versione [Given=BFF,When=WEB,Then=WEB]

**RESULT**

Il rifiuto dell'archiviazione è corretto. L'e-service non può essere archiviato con 60 giorni di preavviso perché una sua versione è già in fase di archiviazione con 120 giorni di preavviso. Atteso da Figma: la snackbar mostra solo il messaggio «Non puoi archiviare l’e-service prima di una versione già in fase di archiviazione. Seleziona una durata più lunga.» Osservato nella UI: la snackbar mostra il messaggio atteso, seguito dalle istruzioni per contattare l'assistenza e da un identificativo copiabile. Il test confronta il testo rilevato nella snackbar con il messaggio atteso tramite un'asserzione di uguaglianza. Il testo aggiuntivo rende le due stringhe diverse e fa fallire il test.

**PROCEDURE**

Rieseguire in locale ESERVICE_ARCHIVING_GRACE_PERIOD_1.1. Consultare lo stack trace e confrontare il testo atteso con quello rilevato da WebEServiceGateway.assertArchivingRejection per il caso ARCHIVING_BEFORE_DESCRIPTOR. Durante la riesecuzione, verificare che l'archiviazione venga rifiutata e confrontare il contenuto della snackbar mostrata a video con il design Figma di riferimento. Individuare le parti del messaggio visualizzato che differiscono dal design.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11178

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [EService archiving rejection: ARCHIVING_BEFORE_DESCRIPTOR] 
expected: 
  "Non puoi archiviare l’e-service prima di una versione già in fase di archiviazione. Seleziona una durata più lunga."
 but was: 
  "Non puoi archiviare l’e-service prima di una versione già in fase di archiviazione. Seleziona una durata più lunga.
  Se il problema non si risolve, contatta l’assistenza e indica il codice qui sotto."
	at it.pagopa.interop.web.eservice.infrastructure.WebEServiceGateway.assertArchivingRejection(WebEServiceGateway.java:156)
	at it.pagopa.interop.web.eservice.infrastructure.WebEServiceGateway.shouldFailToArchiveEService(WebEServiceGateway.java:100)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy163.shouldFailToArchiveEService(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToArchiveEService(EServiceUseCase.java:61)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceSteps.rejectEServiceArchiving(EServiceSteps.java:71)
	at ✽.il sistema rifiuta l'archiviazione dell'e-service da parte dell'erogatore con un periodo di preavviso di 60 giorni e una motivazione valida(classpath:feature-expanded/eservice/archive-eservice.feature:20)

````


---

### 8. [ESERVICE_ARCHIVING_GRACE_PERIOD_1.2] - Impossibilità per il delegato di richiedere l'archiviazione di un e-service prima di una sua versione [Given=BFF,When=WEB,Then=WEB]

**RESULT**

Il sistema rifiuta correttamente la richiesta del delegato con 60 giorni di preavviso, perché l'archiviazione dell'e-service precederebbe quella di una versione già pianificata con 120 giorni di preavviso. Da Figma ci si aspetta il messaggio «Non puoi archiviare l’e-service prima di una versione già in fase di archiviazione. Seleziona una durata più lunga.» La snackbar mostra invece «Non è stato possibile richiedere l’archiviazione di questo e-service. Riprova più tardi.», seguito dalle istruzioni per contattare l'assistenza e da un identificativo. Al delegato viene quindi suggerito di riprovare più tardi, mentre per procedere deve selezionare un preavviso più lungo. Il test confronta il testo rilevato nella snackbar con quello atteso tramite un'asserzione di uguaglianza. Il confronto fallisce già sul messaggio principale, che è diverso da quello previsto.

**PROCEDURE**

Rieseguire in locale ESERVICE_ARCHIVING_GRACE_PERIOD_1.2 e consultare lo stack trace. Confrontare il testo atteso per ARCHIVING_BEFORE_DESCRIPTOR con quello rilevato da WebEServiceGateway.assertArchivingRejection. Durante la riesecuzione, verificare che la richiesta di archiviazione del delegato venga rifiutata. Confrontare la snackbar mostrata a video con il design Figma e verificare se il messaggio indica il motivo del rifiuto e l'azione da intraprendere.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11179

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [EService archiving rejection: ARCHIVING_BEFORE_DESCRIPTOR] 
expected: 
  "Non puoi archiviare l’e-service prima di una versione già in fase di archiviazione. Seleziona una durata più lunga."
 but was: 
  "Non puoi archiviare l’e-service prima di una versione già in fase di archiviazione. Seleziona una durata più lunga.
  Se il problema non si risolve, contatta l’assistenza e indica il codice qui sotto."
	at it.pagopa.interop.web.eservice.infrastructure.WebEServiceGateway.assertArchivingRejection(WebEServiceGateway.java:156)
	at it.pagopa.interop.web.eservice.infrastructure.WebEServiceGateway.shouldFailToRequestEServiceArchiving(WebEServiceGateway.java:112)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy163.shouldFailToRequestEServiceArchiving(Unknown Source)
	at it.pagopa.interop.common.eservice.application.EServiceUseCase.shouldFailToRequestEServiceArchiving(EServiceUseCase.java:65)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceSteps.rejectEServiceArchivingRequest(EServiceSteps.java:78)
	at ✽.il sistema rifiuta la richiesta di archiviazione dell'e-service da parte del delegato con un periodo di preavviso di 60 giorni e una motivazione valida(classpath:feature-expanded/eservice/archive-eservice.feature:36)

````

</details>

## 1 - KO DOVUTI A BUG DI SUITE NOTI

<details>
<summary>Mostra/nascondi 1 KO</summary>

### 1. WebConsumerPurposeDetailsPageContractTest::consumerPurposeDetailsPageContract::Consumer purpose details page shows the expected content and filters

**RESULT**

Errore restituito dopo aggiornamento del FE che ha portato alla rimozione della description della purpose che era originariamente riportata in due luoghi distinti prima della modifica più recente.

**PROCEDURE**

Log analizzato. Test ripetuto in locale e il problema si riscontra anche in locale org.assertj.core.error.AssertJMultipleFailuresError: Multiple Failures (1 failure) -- failure 1 -- [Purpose description] expected: "description-PCqzYWfN6Hn7oTs" but was: null at WebConsumerPurposeDetailsPageContractTest.lambda$contractScenarios$1(WebConsumerPurposeDetailsPageContractTest.java:81) Dopo confronto con tester che ha lavorato sul test in questione, è emerso che la struttura della pagina è cambiata. Nella versione precedente la descrizione era riportata in due parti : una vicina al titolo (h1) della pagina ed una ulteriore riportata tra i dettagli della purpose. Analizzando la versione più recente del FE si riscontra che la descrizione è presente solo tra i dettagli della purpose, ma non più vicina al titolo della pagina.

**MATCH AUTOMATICO CON PRECEDENTE CONFERMATO**

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19689

**ERROR LOG**

````text
org.assertj.core.error.AssertJMultipleFailuresError: 
Multiple Failures (1 failure)
-- failure 1 --
[Purpose description] 
expected: "description-AXDiKIADBVACVhz"
 but was: null
at WebConsumerPurposeDetailsPageContractTest.lambda$contractScenarios$1(WebConsumerPurposeDetailsPageContractTest.java:81)
	at it.pagopa.interop.suite.contract.WebConsumerPurposeDetailsPageContractTest.lambda$contractScenarios$2(WebConsumerPurposeDetailsPageContractTest.java:71)

````

</details>

## 107 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 107 KO</summary>

### 1. [CONSUMER_AGREEMENT_DOWNLOAD_1] Il link per scaricare il documento della richiesta di fruizione si abilita quando pronto per il fruitore [Given=BFF,When=WEB,Then=WEB]

**RESULT**

Il test CONSUMER_AGREEMENT_DOWNLOAD_1 è fallito durante la verifica iniziale del pulsante "Scarica richiesta di fruizione" nella pagina di dettaglio del fruitore.

Dopo le azioni "Attiva" e "Conferma" eseguite dall’erogatore, il selettore non ha individuato il pulsante nella sezione "Informazioni generali", neanche dopo circa 20 secondi di tentativi.

Il test non ha raggiunto la successiva verifica di abilitazione del pulsante.

I log non confermano però lo stato ACTIVE né lo stato del documento al momento del KO.

**PROCEDURE**

Ricostruire la sequenza fino al fallimento, verificando le azioni di approvazione dell’erogatore e la successiva navigazione al dettaglio della richiesta come fruitore. Esaminare quindi il selettore cercato, i tentativi effettuati e lo stack trace, per stabilire se il KO avviene sulla presenza del pulsante o sulla sua abilitazione dopo l’attesa.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11528

**ERROR LOG**

````text
java.util.NoSuchElementException: Impossibile verificare lo stato del button: l'elemento UI non è presente nella pagina.
	at it.pagopa.infrastructure.suit.component.Button.lambda$isDisabled$1(Button.java:17)
	at java.base/java.util.Optional.orElseThrow(Optional.java:403)
	at it.pagopa.infrastructure.suit.component.Button.isDisabled(Button.java:17)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy278.isDisabled(Unknown Source)
	at it.pagopa.interop.web.agreement.infrastructure.WebAgreementGateway.verifyAgreementDownloadAvailability(WebAgreementGateway.java:132)
	at it.pagopa.interop.web.agreement.infrastructure.WebAgreementGateway.verifyConsumerAgreementDownloadAvailability(WebAgreementGateway.java:51)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy156.verifyConsumerAgreementDownloadAvailability(Unknown Source)
	at it.pagopa.interop.common.agreement.application.AgreementUseCase.verifyConsumerAgreementDownloadAvailability(AgreementUseCase.java:30)
	at it.pagopa.interop.common.agreement.infrastructure.cucumber.AgreementSteps.verifyAgreementDownloadAvailabilityForConsumer(AgreementSteps.java:61)
	at ✽.il fruitore può scaricare il documento della richiesta di fruizione solo quanto è pronto(classpath:feature-expanded/agreement/download-agreement.feature:10)

````


---

### 2. [PRODUCER_AGREEMENT_DOWNLOAD_1] Il link per scaricare il documento della richiesta di fruizione si abilita quando pronto per l'erogatore [Given=BFF,When=WEB,Then=WEB]

**RESULT**

Il test PRODUCER_AGREEMENT_DOWNLOAD_1 è fallito durante la verifica iniziale del pulsante "Scarica richiesta di fruizione" nella pagina di dettaglio dell'erogatore.

Dopo le azioni "Attiva" e "Conferma", il selettore non ha individuato il pulsante nella sezione "Informazioni generali", neanche dopo circa 20 secondi di tentativi.

Il test non ha raggiunto la successiva verifica di abilitazione.

I log non confermano lo stato ACTIVE né lo stato del documento al momento del KO.

**PROCEDURE**

Ricostruire la sequenza fino al fallimento, verificando le azioni di approvazione dell’erogatore e la successiva navigazione al dettaglio della richiesta come fruitore. Esaminare quindi il selettore cercato, i tentativi effettuati e lo stack trace, per stabilire se il KO avviene sulla presenza del pulsante o sulla sua abilitazione dopo l’attesa.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11528

**ERROR LOG**

````text
java.util.NoSuchElementException: Impossibile verificare lo stato del button: l'elemento UI non è presente nella pagina.
	at it.pagopa.infrastructure.suit.component.Button.lambda$isDisabled$1(Button.java:17)
	at java.base/java.util.Optional.orElseThrow(Optional.java:403)
	at it.pagopa.infrastructure.suit.component.Button.isDisabled(Button.java:17)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy278.isDisabled(Unknown Source)
	at it.pagopa.interop.web.agreement.infrastructure.WebAgreementGateway.verifyAgreementDownloadAvailability(WebAgreementGateway.java:132)
	at it.pagopa.interop.web.agreement.infrastructure.WebAgreementGateway.verifyProducerAgreementDownloadAvailability(WebAgreementGateway.java:59)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy156.verifyProducerAgreementDownloadAvailability(Unknown Source)
	at it.pagopa.interop.common.agreement.application.AgreementUseCase.verifyProducerAgreementDownloadAvailability(AgreementUseCase.java:34)
	at it.pagopa.interop.common.agreement.infrastructure.cucumber.AgreementSteps.verifyAgreementDownloadAvailabilityForProducer(AgreementSteps.java:55)
	at ✽.l'erogatore può scaricare il documento della richiesta di fruizione solo quanto è pronto(classpath:feature-expanded/agreement/download-agreement.feature:17)

````


---

### 3. [PRIVATE_CATALOG_ORDERING_PAGINATION_2] Ordinamenti richiesti esplicitamente [Given=BFF,When=BFF,Then=BFF] [Examples: (senza nome) | Example #2 | line: 52]

**RESULT**

Nel KO analizzato sono presenti tutti e tre gli e-service attesi, ma il loro ordine relativo è diverso da quello previsto. La ri-esecuzione ha restituito una sequenza diversa da quella del KO iniziale. In QA il disallineamento è stato osservato per tutti e quattro i criteri espliciti di ordinamento per nome e data di creazione, sia crescente sia decrescente. L'ordine relativo deve rispettare il criterio selezionato sull'insieme dei risultati paginati e restare stabile a parità di dati, filtri e criterio. La causa tecnica resta da accertare.

**PROCEDURE**

Rieseguire in locale PRIVATE_CATALOG_ORDERING_PAGINATION_2 per l'esempio in KO, con un breakpoint all'inizio dell'hook After, prima che il teardown archivi o elimini gli e-service. Con l'esecuzione in pausa, consultare i log della riesecuzione e risalire ai nomi dei tre e-service a partire dagli ID riportati nell'asserzione. Confrontare il loro ordine relativo con quello atteso per il criterio selezionato. Mantenere l'esecuzione in pausa e ripetere da frontend la ricerca del Gherkin nel catalogo autenticato come PagoPA. Cercare «Sorte», filtrare per erogatore «Comune di Milano» e selezionare lo stesso ordinamento dell'esempio in KO. Scorrere tutte le pagine e verificare l'ordine relativo dei tre e-service identificati nei log. Ripetere la ricerca con gli stessi dati, filtri e ordinamento per verificare se la sequenza resta stabile.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11313

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Relative e-service order across catalog pages] 
Expecting actual:
  [4f3aa984-7045-4fb7-b3d0-46f8c6d7de9a,
    b4d8c7dc-2d13-4b53-a020-d1513320d2c3,
    56c76b4b-6d72-4983-afe2-ff3164a4b9f8]
to contain exactly (and in same order):
  [56c76b4b-6d72-4983-afe2-ff3164a4b9f8,
    4f3aa984-7045-4fb7-b3d0-46f8c6d7de9a,
    b4d8c7dc-2d13-4b53-a020-d1513320d2c3]
but there were differences at these indexes:
  - element at index 0: expected "56c76b4b-6d72-4983-afe2-ff3164a4b9f8" but was "4f3aa984-7045-4fb7-b3d0-46f8c6d7de9a"
  - element at index 1: expected "4f3aa984-7045-4fb7-b3d0-46f8c6d7de9a" but was "b4d8c7dc-2d13-4b53-a020-d1513320d2c3"
  - element at index 2: expected "b4d8c7dc-2d13-4b53-a020-d1513320d2c3" but was "56c76b4b-6d72-4983-afe2-ff3164a4b9f8"

	at it.pagopa.interop.common.eservice.application.EServiceCatalogPaginationUseCase.scanRelativeOrder(EServiceCatalogPaginationUseCase.java:162)
	at it.pagopa.interop.common.eservice.application.EServiceCatalogPaginationUseCase.shouldContainInRelativeOrder(EServiceCatalogPaginationUseCase.java:82)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceCatalogAssertionSteps.shouldContainEServicesInRelativeOrder(EServiceCatalogAssertionSteps.java:63)
	at ✽.tra i risultati della ricerca, considerando tutte le pagine, i seguenti e-service compaiono in quest'ordine relativo:(classpath:feature-expanded/catalog/private-catalog-ordering-pagination.feature:43)

````


---

### 4. BffPurposeTemplateContractTest::addPurposeTemplateRiskAnalysisAnswer::[payload] REPLACED_WITH_NULL @ /answerData/annotation

**RESULT**

La suite legge @Nullable sul campo annotation della classe Java autogenerata e deduce che anche "annotation": null sia valido nel JSON. Per questo classifica la mutazione come INFERRED_VALID e attende HTTP 200. Nel modello Java, null può rappresentare un campo omesso. Il contratto OpenAPI consente di omettere annotation, ma se il campo è presente richiede un oggetto. Il BFF riceve un null esplicito e restituisce correttamente HTTP 400. Il test fallisce perché attende 200. Per questa mutazione, la suite deve ricavare l'aspettativa dallo schema OpenAPI e attendere HTTP 400.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeTemplateContractTest::addPurposeTemplateRiskAnalysisAnswer su POST /purposeTemplates/{purposeTemplateId}/riskAnalysis/answers. Inviare un null JSON esplicito in /answerData/annotation, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /answerData/annotation
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"f3d7a5d0-6ff9-4842-aa25-eed8c7aafeb7","errors":[{"code":"008-9999","detail":"Validation error: Expected object, received null at \"answerData.annotation\""}]}
- payload: {"answerKey":"institutionalPurpose","answerData":{"values":[],"editable":false,"annotation":null,"suggestedValues":["answer-value-ctzbLU0pTgQBJiV"]}}
- pathParams: {"purposeTemplateId":"44d18767-602e-41b3-a411-4cd47bd75fe7"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 5. BffPurposeTemplateContractTest::addPurposeTemplateRiskAnalysisAnswer::[payload] REPLACED_WITH_BLANK_STRING @ /answerData/annotation/text

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200.La richiesta viene accettata con text vuoto da soli spazi. Il valore deve essere rifiutato.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffPurposeTemplateContractTest::addPurposeTemplateRiskAnalysisAnswer su POST /purposeTemplates/{purposeTemplateId}/riskAnalysis/answers. Sostituire text con una stringa composta da spazi vuoti, mantenendo la proprietà presente. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11767

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /answerData/annotation/text
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"8c9f1bf7-f4d5-4fde-8103-7f96ce402273","values":[],"editable":false,"annotation":{"id":"c34c2b5c-10de-402c-b541-3ae278e8479e","text":"   ","docs":[]},"suggestedValues":["answer-value-OuyHZLDDoK25XTS"]}
- payload: {"answerKey":"institutionalPurpose","answerData":{"values":[],"editable":false,"annotation":{"text":"   "},"suggestedValues":["answer-value-OuyHZLDDoK25XTS"]}}
- pathParams: {"purposeTemplateId":"26d05324-1de8-48c7-8c66-4080d80bf593"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 6. BffPurposeTemplateContractTest::addPurposeTemplateRiskAnalysisAnswer::[payload] REPLACED_WITH_BLANK_STRING @ /answerData/suggestedValues/0

**RESULT**

La suite attende HTTP 400. Il BFF restituisce HTTP 200 e riporta il valore suggerito con tutti e tre gli spazi. L'asserzione fallisce per la differenza tra lo status atteso e quello effettivo. Il 200 è coerente con il contratto OpenAPI attuale, che impone una lunghezza da 1 a 250 caratteri per valore suggerito. Il problema di prodotto è che si può configurare un suggerimento privo di contenuto utile. L'atteso proposto è rifiutare con HTTP 400 i valori composti solo da spazi e aggiornare il contratto OpenAPI. La resa nel portale resta da verificare.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffPurposeTemplateContractTest::addPurposeTemplateRiskAnalysisAnswer su POST /purposeTemplates/{purposeTemplateId}/riskAnalysis/answers. Sostituire /answerData/suggestedValues/0 con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11599

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /answerData/suggestedValues/0
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"bb10bd65-2c49-41df-b245-770940ac17ac","values":[],"editable":false,"annotation":{"id":"835abcea-d880-4037-84a1-0a22c567935f","text":"annotation-F3iK9ILK2QrhbqpGCmzm","docs":[]},"suggestedValues":["   "]}
- payload: {"answerKey":"institutionalPurpose","answerData":{"values":[],"editable":false,"annotation":{"text":"annotation-F3iK9ILK2QrhbqpGCmzm"},"suggestedValues":["   "]}}
- pathParams: {"purposeTemplateId":"d6770eec-1fa8-403e-bada-6c4196f2d3dc"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 7. BffPurposeTemplateContractTest::addPurposeTemplateRiskAnalysisAnswerAnnotation::[payload] REPLACED_WITH_BLANK_STRING @ /text

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200.La richiesta viene accettata con text vuoto da soli spazi. Il valore deve essere rifiutato.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffPurposeTemplateContractTest::addPurposeTemplateRiskAnalysisAnswerAnnotation su PUT /purposeTemplates/{purposeTemplateId}/riskAnalysis/answers/{answerId}/annotation. Sostituire text con una stringa composta da spazi vuoti, mantenendo la proprietà presente. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11766

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /text
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"acca88b1-0e46-451f-ae0f-bd7e80b1b1d9","text":"   ","docs":[]}
- payload: {"text":"   "}
- pathParams: {"answerId":"89449b05-dd95-4487-ad89-4375639cb125","purposeTemplateId":"4c503414-c3d7-42a9-a7df-9982b190d7ea"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 8. BffAgreementContractTest::createAgreement::[payload] REPLACED_WITH_NULL @ /delegationId

**RESULT**

OpenAPI consente di omettere delegationId. Se presente, il campo deve contenere una stringa in formato UUID. Il BFF riceve un null esplicito e restituisce HTTP 400, come previsto dal contratto. La suite classifica la mutazione come INFERRED_VALID e attende HTTP 200. Il test fallisce perché la suite tratta il null esplicito come valido per un campo opzionale. Per questa mutazione deve attendersi HTTP 400.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffAgreementContractTest::createAgreement su POST /agreements. Inviare un null JSON esplicito in /delegationId, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /delegationId
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"12958f7e-a137-46d2-b102-f92128fe66b3","errors":[{"code":"008-9999","detail":"Validation error: Expected string, received null at \"delegationId\""}]}
- payload: {"eserviceId":"387f0c9e-7f94-4628-8ebe-b672f6cb43af","descriptorId":"fc8f8254-ae24-45df-a721-2415a2c12262","delegationId":null}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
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
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 14 more

````


---

### 9. BffAgreementContractTest::createAgreement::[payload] REPLACED_WITH_NIL_UUID @ /eserviceId

**RESULT**

Il BFF restituisce HTTP 400 con codice 002-0005 e dettaglio "EService not found". La suite attende HTTP 404 e l'asserzione fallisce per la differenza di status.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NIL_UUID di BffAgreementContractTest::createAgreement su POST /agreements. Sostituire /eserviceId con l'UUID nil e mantenere validi gli altri riferimenti. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11351

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NIL_UUID
- targetPath: /eserviceId
- mutationKind: REPLACE
- mutationValue: 00000000-0000-0000-0000-000000000000
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"EService not found","status":400,"detail":"EService 00000000-0000-0000-0000-000000000000 not found","correlationId":"448dfcc5-0f06-47e6-acee-d6c77af72351","errors":[{"code":"002-0005","detail":"EService 00000000-0000-0000-0000-000000000000 not found"}]}
- payload: {"eserviceId":"00000000-0000-0000-0000-000000000000","descriptorId":"01f17b30-46f3-4240-8b16-3ad81e967abb"}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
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
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <404> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$1(DefaultHttpContractPolicy.java:89)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 14 more

````


---

### 10. BffAgreementContractTest::createAgreement::[payload] REPLACED_WITH_NIL_UUID @ /descriptorId

**RESULT**

Per il descriptorId inesistente, la suite attende HTTP 404. Il BFF restituisce HTTP 400 con codice 002-0021 e il messaggio "Descriptor provided is not the latest descriptor". Il messaggio presenta il descrittore come una versione non aggiornata, mentre l'ID inviato non corrisponde a un descrittore esistente. L'asserzione fallisce perché la suite attende 404 e riceve 400.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NIL_UUID di BffAgreementContractTest::createAgreement su POST /agreements. Sostituire /descriptorId con l'UUID nil e mantenere validi gli altri riferimenti. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11352

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NIL_UUID
- targetPath: /descriptorId
- mutationKind: REPLACE
- mutationValue: 00000000-0000-0000-0000-000000000000
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Descriptor provided is not the latest descriptor","status":400,"detail":"Descriptor with descriptorId: 00000000-0000-0000-0000-000000000000 is not the latest descriptor","correlationId":"eba26973-1d4b-4b4b-a9f1-18bf15fa9788","errors":[{"code":"002-0021","detail":"Descriptor with descriptorId: 00000000-0000-0000-0000-000000000000 is not the latest descriptor"}],"userMessage":"Non puoi richiedere la fruizione di questa versione perché non è la più recente. Aggiorna la pagina e, se disponibile, crea una richiesta per l'ultima versione."}
- payload: {"eserviceId":"2b348bd9-20fb-4e6e-8aed-28750d405263","descriptorId":"00000000-0000-0000-0000-000000000000"}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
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
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <404> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$1(DefaultHttpContractPolicy.java:89)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 14 more

````


---

### 11. BffAgreementContractTest::createAgreement::[payload] REPLACED_WITH_NIL_UUID @ /delegationId

**RESULT**

Per la delega inesistente indicata nel body, la suite attende HTTP 404. Il BFF restituisce HTTP 400 con codice 002-0026 e messaggio "Delegation not found". Il BFF identifica correttamente la delega come inesistente. L'asserzione fallisce perché la suite attende 404 e riceve 400.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NIL_UUID di BffAgreementContractTest::createAgreement su POST /agreements. Sostituire /delegationId con l'UUID nil e mantenere validi gli altri riferimenti. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11350

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NIL_UUID
- targetPath: /delegationId
- mutationKind: REPLACE
- mutationValue: 00000000-0000-0000-0000-000000000000
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Delegation not found","status":400,"detail":"Delegation 00000000-0000-0000-0000-000000000000 not found","correlationId":"e6e997dc-c903-4be4-ba23-19cd088a7d82","errors":[{"code":"002-0026","detail":"Delegation 00000000-0000-0000-0000-000000000000 not found"}]}
- payload: {"eserviceId":"1c008c3d-001c-4b19-af82-af523f3bebda","descriptorId":"63991903-d6a8-482e-a55d-16fa6162dac6","delegationId":"00000000-0000-0000-0000-000000000000"}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <404> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$1(DefaultHttpContractPolicy.java:89)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 12. BffClientContractTest::createApiClient::[payload] REPLACED_WITH_NULL @ /description

**RESULT**

In ClientSeed, description è opzionale e, se presente, deve contenere una stringa. Il JSON inviato contiene un null esplicito. Il BFF restituisce HTTP 400 con l'errore "Expected string, received null at description", in linea con lo schema OpenAPI. La suite classifica la mutazione come INFERRED_VALID e si aspetta HTTP 200. L'asserzione fallisce perché l'aspettativa non distingue tra omissione del campo e invio di null. Per questa mutazione, la suite deve attendersi HTTP 400.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffClientContractTest::createApiClient su POST /clientsApi. Inviare un null JSON esplicito in /description, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /description
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"48dd2769-ac8e-42e7-a51b-b26e7eedf229","errors":[{"code":"008-9999","detail":"Validation error: Expected string, received null at \"description\""}]}
- payload: {"name":"client-XIGr1IpaJEJhW00vf5H9ERKu","description":null,"members":["5d717b97-5308-49a5-8682-187663278f24"]}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 13. BffClientContractTest::createApiClient::[payload] REMOVED @ /members/0

**RESULT**

La mutazione lascia members presente con valore []. Lo schema ClientSeed richiede la presenza di members e consente un array vuoto perché non specifica minItems. Il BFF restituisce HTTP 200 con l'ID del client creato, in linea con il contratto. La suite classifica il payload come POLICY_INVALID e attende HTTP 400. L'asserzione fallisce per questa aspettativa. Per il caso REMOVED su /members/0, la suite deve attendersi HTTP 200.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffClientContractTest::createApiClient su POST /clientsApi. Rimuovere esclusivamente /members/0 dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19650

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /members/0
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_INVALID
- responseStatus: 200
- responseBody: {"id":"b97cc39f-5e34-41b3-9e1b-f0adce4357b3"}
- payload: {"name":"client-6VH4xCTvfsTvgdpvkOWm70xD","description":"description-T70jJamDS3euoJUoaRtedfRxI9sNTuet","members":[]}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 14. BffCertifiedAttributeContractTest::createCertifiedAttribute::[payload] REPLACED_WITH_BLANK_STRING @ /description

**RESULT**

Il BFF accetta una descrizione composta da tre spazi, restituisce HTTP 200 e riporta la descrizione invariata nell'attributo creato. Il test fallisce perché la suite attende HTTP 400. Il 200 è coerente con CertifiedAttributeSeed: description è obbligatoria e lo schema attuale ammette una stringa di soli spazi. Il problema da segnalare è la possibilità di creare un attributo certificato con una descrizione priva di contenuto visibile. L'atteso da confermare con Interop è il rifiuto con HTTP 400 e l'allineamento dello schema OpenAPI.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffCertifiedAttributeContractTest::createCertifiedAttribute su POST /certifiedAttributes. Sostituire /description con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-10918

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /description
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"683e1491-0c24-465a-89f1-cac8fead555a","code":"b641d6d78bfb5e6c5a5374935ca547703630e73cbc07883284c9c0d327bc9e63","kind":"CERTIFIED","description":"   ","origin":"e79a24cd-8edc-441e-ae8d-e87c3aea0059","name":"name-MjSQdpxUVvApxs6gJ8UeUc3C","creationTime":"2026-12-10T09:05:49.687Z"}
- payload: {"description":"   ","name":"name-MjSQdpxUVvApxs6gJ8UeUc3C"}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 15. BffCertifiedAttributeContractTest::createCertifiedAttribute::[payload] REPLACED_WITH_BLANK_STRING @ /name

**RESULT**

Il BFF consente la creazione di un attributo certificato con un nome composto solo da spazi e restituisce HTTP 200 in assenza di conflitti. Nella verifica restituisce HTTP 409 con codice 003-0002 ("Duplicate attribute name or code") perché esiste già, per la stessa origine, un attributo con lo stesso nome o codice. La suite attende HTTP 400 per il nome privo di contenuto visibile. Il KO osservato è dovuto al 409 per duplicato. Il difetto di prodotto consiste nella possibilità di creare l'attributo con un nome di soli spazi, consentita dallo schema OpenAPI attuale.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffCertifiedAttributeContractTest::createCertifiedAttribute su POST /certifiedAttributes. Sostituire /name con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-10918

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /name
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 409
- responseBody: {"type":"about:blank","title":"Duplicate attribute name or code","status":409,"detail":"An attribute with name     or code 0aad7da77d2ed59c396c99a74e49f3a4524dcdbcb5163251b1433d640247aeb4 and origin e79a24cd-8edc-441e-ae8d-e87c3aea0059 already exists","correlationId":"e495ac6f-f880-4847-8958-da2df5e37242","errors":[{"code":"003-0002","detail":"An attribute with name     or code 0aad7da77d2ed59c396c99a74e49f3a4524dcdbcb5163251b1433d640247aeb4 and origin e79a24cd-8edc-441e-ae8d-e87c3aea0059 already exists"}],"userMessage":"Esiste già un attributo certificato con lo stesso nome. Scegli un altro nome."}
- payload: {"description":"description-fIBxQnVheRF5yqMldSFZlmftqjWfsPFw","name":"   "}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <409>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 16. BffCertifiedDiscreteAttributeContractTest::createCertifiedDiscreteAttribute::[payload] REPLACED_WITH_BLANK_STRING @ /description

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200.Il campo composto da soli spazi viene accettato e restituito nella risorsa creata. Il contenuto è privo di testo visibile. PIN-10918 raccoglie la segnalazione storica ed è indicato come Rejected nell'analisi disponibile. Il requisito di rifiuto deve essere confermato prima di attribuire il KO a una nuova regressione.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffCertifiedDiscreteAttributeContractTest::createCertifiedDiscreteAttribute su POST /certifiedDiscreteAttributes. Sostituire /description con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-10918

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /description
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"263bc364-8922-44c1-80c0-c6b08ea991cc","code":"a02a1b6891132620f23ea12697e55593e8a44b4fd9c5ae1e93302b5c903127a5","kind":"CERTIFIED_DISCRETE","description":"   ","origin":"e79a24cd-8edc-441e-ae8d-e87c3aea0059","name":"name-wKH2TSow9VivN5h47EKJFGTI","creationTime":"2026-12-10T09:07:11.830Z"}
- payload: {"description":"   ","name":"name-wKH2TSow9VivN5h47EKJFGTI"}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 17. BffCertifiedDiscreteAttributeContractTest::createCertifiedDiscreteAttribute::[payload] REPLACED_WITH_BLANK_STRING @ /name

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 409. Il conflitto di unicità impedisce di verificare un nuovo inserimento con il nome di soli spazi. Ripetere il caso su dati privi di collisioni. PIN-10918 raccoglie la segnalazione storica ed è indicato come Rejected nell'analisi disponibile. Il requisito di rifiuto deve essere confermato prima di attribuire il KO a una nuova regressione.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffCertifiedDiscreteAttributeContractTest::createCertifiedDiscreteAttribute su POST /certifiedDiscreteAttributes. Sostituire /name con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-10918

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /name
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 409
- responseBody: {"type":"about:blank","title":"Duplicate attribute name or code","status":409,"detail":"An attribute with name     or code 0aad7da77d2ed59c396c99a74e49f3a4524dcdbcb5163251b1433d640247aeb4 and origin e79a24cd-8edc-441e-ae8d-e87c3aea0059 already exists","correlationId":"58e5faaf-8679-4cdc-879d-42a26172842e","errors":[{"code":"003-0002","detail":"An attribute with name     or code 0aad7da77d2ed59c396c99a74e49f3a4524dcdbcb5163251b1433d640247aeb4 and origin e79a24cd-8edc-441e-ae8d-e87c3aea0059 already exists"}],"userMessage":"Esiste già un attributo certificato con lo stesso nome. Scegli un altro nome."}
- payload: {"description":"description-GH5dtCxw3f0kKfFT1fXpxuFe9Fs3pg7w","name":"   "}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <409>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 18. BffClientContractTest::createConsumerClient::[payload] REPLACED_WITH_NULL @ /description

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /description. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffClientContractTest::createConsumerClient su POST /clientsConsumer. Inviare un null JSON esplicito in /description, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /description
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"ddf40cba-e242-4b6d-af67-7bff786166df","errors":[{"code":"008-9999","detail":"Validation error: Expected string, received null at \"description\""}]}
- payload: {"name":"client-W654UYGlv6VaAxtKXxT66ntY","description":null,"members":["5d717b97-5308-49a5-8682-187663278f24"]}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 19. BffClientContractTest::createConsumerClient::[payload] REMOVED @ /members/0

**RESULT**

La suite pretende 400 per l’assenza dell’elemento, ma il BFF accetta members: [] con HTTP 200. La policy deve distinguere la rimozione di un membro dall’omissione della proprietà. Il caso è analogo a createApiClient, già ricondotto a QA-19650.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffClientContractTest::createConsumerClient su POST /clientsConsumer. Rimuovere esclusivamente /members/0 dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19650

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /members/0
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_INVALID
- responseStatus: 200
- responseBody: {"id":"cb86110c-f936-4a54-bf41-2701e84a23bd"}
- payload: {"name":"client-W654UYGlv6VaAxtKXxT66ntY","description":"description-dzc4RfUtGtT07VdjYCFJFI19bLSS3XDa","members":[]}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 20. BffDeclaredAttributeContractTest::createDeclaredAttribute::[payload] REPLACED_WITH_BLANK_STRING @ /description

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200.Il campo composto da soli spazi viene accettato e restituito nella risorsa creata. Il contenuto è privo di testo visibile. PIN-10918 raccoglie la segnalazione storica ed è indicato come Rejected nell'analisi disponibile. Il requisito di rifiuto deve essere confermato prima di attribuire il KO a una nuova regressione.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffDeclaredAttributeContractTest::createDeclaredAttribute su POST /declaredAttributes. Sostituire /description con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-10918

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /description
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"2c2cbf3e-c30a-44f2-9f00-a939a5097922","kind":"DECLARED","description":"   ","name":"name-wfuWx8MkXWXNOeX5S1sqpASl","creationTime":"2026-12-10T09:05:19.244Z"}
- payload: {"description":"   ","name":"name-wfuWx8MkXWXNOeX5S1sqpASl"}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 21. BffDeclaredAttributeContractTest::createDeclaredAttribute::[payload] REPLACED_WITH_BLANK_STRING @ /name

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 409. Il conflitto di unicità impedisce di verificare un nuovo inserimento con il nome di soli spazi. Ripetere il caso su dati privi di collisioni. PIN-10918 raccoglie la segnalazione storica ed è indicato come Rejected nell'analisi disponibile. Il requisito di rifiuto deve essere confermato prima di attribuire il KO a una nuova regressione.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffDeclaredAttributeContractTest::createDeclaredAttribute su POST /declaredAttributes. Sostituire /name con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-10918

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /name
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"ff77b087-d8f1-43a5-827b-40bbf1ccc28a","kind":"DECLARED","description":"description-Pwd8ifpFpY4LqMIAS9Sqmb8tM4HIfJEr","name":"   ","creationTime":"2026-12-10T09:05:22.129Z"}
- payload: {"description":"description-Pwd8ifpFpY4LqMIAS9Sqmb8tM4HIfJEr","name":"   "}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 22. BffEServiceContractTest::createEService::[payload] REPLACED_WITH_NULL @ /isSignalHubEnabled

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /isSignalHubEnabled. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::createEService su POST /eservices. Inviare un null JSON esplicito in /isSignalHubEnabled, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /isSignalHubEnabled
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"957c7cf0-ffe6-4368-bdf3-3e192f558082","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"isSignalHubEnabled\""}]}
- payload: {"name":"eservice-UdPP7dTFMGXuslR","description":"description-IUAeEuiPd73mDmUKyDB2","technology":"REST","mode":"DELIVER","isSignalHubEnabled":null,"isConsumerDelegable":true,"isClientAccessDelegable":true,"personalData":false,"asyncExchange":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 23. BffEServiceContractTest::createEService::[payload] REPLACED_WITH_NULL @ /isConsumerDelegable

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /isConsumerDelegable. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::createEService su POST /eservices. Inviare un null JSON esplicito in /isConsumerDelegable, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /isConsumerDelegable
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"b5e75aa2-20b0-4805-9c85-a36993a214aa","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"isConsumerDelegable\""}]}
- payload: {"name":"eservice-ijf9S2M67bvZmv3","description":"description-VGWThz1PbksWd8E7hWeL","technology":"REST","mode":"DELIVER","isSignalHubEnabled":false,"isConsumerDelegable":null,"isClientAccessDelegable":true,"personalData":false,"asyncExchange":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 24. BffEServiceContractTest::createEService::[payload] REPLACED_WITH_NULL @ /isClientAccessDelegable

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /isClientAccessDelegable. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::createEService su POST /eservices. Inviare un null JSON esplicito in /isClientAccessDelegable, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /isClientAccessDelegable
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"d7f322ef-b872-4b0b-abc8-8bc4cb49749c","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"isClientAccessDelegable\""}]}
- payload: {"name":"eservice-oXaijLDYLwlqvEx","description":"description-4J8rFbhXCpSRdhj7mmJb","technology":"REST","mode":"DELIVER","isSignalHubEnabled":false,"isConsumerDelegable":true,"isClientAccessDelegable":null,"personalData":false,"asyncExchange":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 25. BffEServiceContractTest::createEService::[payload] REPLACED_WITH_NULL @ /personalData

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /personalData. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::createEService su POST /eservices. Inviare un null JSON esplicito in /personalData, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /personalData
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"21969ea3-42c5-45dc-a872-3c148242187d","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"personalData\""}]}
- payload: {"name":"eservice-JJa77M3zyPhz6ze","description":"description-J18sT3nhtlunFHYNJWeg","technology":"REST","mode":"DELIVER","isSignalHubEnabled":false,"isConsumerDelegable":true,"isClientAccessDelegable":true,"personalData":null,"asyncExchange":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 26. BffEServiceContractTest::createEService::[payload] REPLACED_WITH_NULL @ /asyncExchange

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /asyncExchange. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::createEService su POST /eservices. Inviare un null JSON esplicito in /asyncExchange, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /asyncExchange
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"935f0a97-7bd9-4bde-8337-eabcd4fb300b","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"asyncExchange\""}]}
- payload: {"name":"eservice-6SVwI4c42tBvV4Y","description":"description-T3P5zYFEVLfstfBw3JFL","technology":"REST","mode":"DELIVER","isSignalHubEnabled":false,"isConsumerDelegable":true,"isClientAccessDelegable":true,"personalData":false,"asyncExchange":null}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 27. BffEServiceTemplateContractTest::createEServiceTemplate::[payload] REPLACED_WITH_NULL @ /version

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /version. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceTemplateContractTest::createEServiceTemplate su POST /eservices/templates. Inviare un null JSON esplicito in /version, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /version
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"de0fc567-16c0-4829-8f4d-e1bf8db16058","errors":[{"code":"008-9999","detail":"Validation error: Expected object, received null at \"version\""}]}
- payload: {"name":"eservice-template-CHMOm1fdq3tDT5Z","intendedTarget":"target-jVfi3NNW5ycjRJYeEGFNLrk1bAq6LU","description":"description-3lP0rTblvSdMw9jix4uk0aBTO992Y6qBb19xHjKV9ENl1sFfgy","technology":"REST","mode":"DELIVER","version":null,"isSignalHubEnabled":false,"personalData":false,"asyncExchange":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 28. BffEServiceTemplateContractTest::createEServiceTemplate::[payload] REPLACED_WITH_NULL @ /version/dailyCallsPerConsumer

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /version/dailyCallsPerConsumer. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceTemplateContractTest::createEServiceTemplate su POST /eservices/templates. Inviare un null JSON esplicito in /version/dailyCallsPerConsumer, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /version/dailyCallsPerConsumer
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"9407f9c2-3a25-40dd-9a80-7cf2015fae36","errors":[{"code":"008-9999","detail":"Validation error: Expected number, received null at \"version.dailyCallsPerConsumer\""}]}
- payload: {"name":"eservice-template-PMf00tax8zDbDPz","intendedTarget":"target-Dmn1BWagrXTJXGDtlOodrOpYYD0n2F","description":"description-RvtpZE9LVrldvQ3JFINThfPRLOO2s8PkbMaZ06fWE3FIZPF7Cz","technology":"REST","mode":"DELIVER","version":{"description":"version-description-TBbeuVn1U4DvkmVYY3FXCyPJQVa1Kosxih2","voucherLifespan":60,"dailyCallsPerConsumer":null,"dailyCallsTotal":10,"agreementApprovalPolicy":"AUTOMATIC"},"isSignalHubEnabled":false,"personalData":false,"asyncExchange":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 29. BffEServiceTemplateContractTest::createEServiceTemplate::[payload] REPLACED_WITH_NULL @ /version/dailyCallsTotal

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /version/dailyCallsTotal. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceTemplateContractTest::createEServiceTemplate su POST /eservices/templates. Inviare un null JSON esplicito in /version/dailyCallsTotal, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /version/dailyCallsTotal
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"99bf4c60-4209-4452-b05b-8eb1544065ff","errors":[{"code":"008-9999","detail":"Validation error: Expected number, received null at \"version.dailyCallsTotal\""}]}
- payload: {"name":"eservice-template-tFiJ1ooSvAYxe0j","intendedTarget":"target-RU5GETEx5jsv5vp0Tf33X4YGlrOU36","description":"description-WOcAxRUpK1E7oXybILhfa9losBxd95KdUcq4q5BgQ4vysxhXRy","technology":"REST","mode":"DELIVER","version":{"description":"version-description-pW6uTElS9LX5adUJX6aImIylgKc7azhOO90","voucherLifespan":60,"dailyCallsPerConsumer":1,"dailyCallsTotal":null,"agreementApprovalPolicy":"AUTOMATIC"},"isSignalHubEnabled":false,"personalData":false,"asyncExchange":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 30. BffEServiceTemplateContractTest::createEServiceTemplate::[payload] REPLACED_WITH_NULL @ /version/agreementApprovalPolicy

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /version/agreementApprovalPolicy. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceTemplateContractTest::createEServiceTemplate su POST /eservices/templates. Inviare un null JSON esplicito in /version/agreementApprovalPolicy, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /version/agreementApprovalPolicy
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"3e9ed536-2156-460c-b8be-1b72bd7544c7","errors":[{"code":"008-9999","detail":"Validation error: Expected 'AUTOMATIC' | 'MANUAL', received null at \"version.agreementApprovalPolicy\""}]}
- payload: {"name":"eservice-template-MiSD5dnY1S35Ara","intendedTarget":"target-dyHtrNs4lwHPsvA1JDsitnpUx7uCtk","description":"description-jLdA4rg0QJZQ3wrflvPYEj8hnyqQosFK1YK0FWNRM9r763YD4u","technology":"REST","mode":"DELIVER","version":{"description":"version-description-RyXVSaxqDAq9I7qE5W4FOPzf0oYOwLO2YOB","voucherLifespan":60,"dailyCallsPerConsumer":1,"dailyCallsTotal":10,"agreementApprovalPolicy":null},"isSignalHubEnabled":false,"personalData":false,"asyncExchange":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 31. BffEServiceTemplateContractTest::createEServiceTemplate::[payload] REPLACED_WITH_NULL @ /isSignalHubEnabled

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /isSignalHubEnabled. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceTemplateContractTest::createEServiceTemplate su POST /eservices/templates. Inviare un null JSON esplicito in /isSignalHubEnabled, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /isSignalHubEnabled
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"b3f9217c-39ef-4ace-9f19-fb9dd70b3431","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"isSignalHubEnabled\""}]}
- payload: {"name":"eservice-template-NKDXbYjt9JXO0ya","intendedTarget":"target-yOb3kyYiHAPI7elOVhkkBkjqZgotRI","description":"description-oPeLZnsV9aEOJ392FzL3mqjMoZEQmxZMUUaKMJGSJ4NzVpzsMY","technology":"REST","mode":"DELIVER","version":{"description":"version-description-oZLjHPDVIfpGVuhRNUlkT9Ex7WITHEJn4mY","voucherLifespan":60,"dailyCallsPerConsumer":1,"dailyCallsTotal":10,"agreementApprovalPolicy":"AUTOMATIC"},"isSignalHubEnabled":null,"personalData":false,"asyncExchange":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 32. BffEServiceTemplateContractTest::createEServiceTemplate::[payload] REPLACED_WITH_NULL @ /personalData

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /personalData. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceTemplateContractTest::createEServiceTemplate su POST /eservices/templates. Inviare un null JSON esplicito in /personalData, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /personalData
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"605a28ad-a8dd-4a1c-bced-eeaad888b3b8","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"personalData\""}]}
- payload: {"name":"eservice-template-Iq8ilRu64wfEMff","intendedTarget":"target-4JMljbc01Iy5BG4FpXq5H2GPsu352l","description":"description-fC5Cxj3kt8rwZ5oFsK15c9fP1R1dSzC76HMJkIAqUAL6ks4f6e","technology":"REST","mode":"DELIVER","version":{"description":"version-description-A54Yl51uSm8YmCjkDOhq2DAqnzVPiRsjKzr","voucherLifespan":60,"dailyCallsPerConsumer":1,"dailyCallsTotal":10,"agreementApprovalPolicy":"AUTOMATIC"},"isSignalHubEnabled":false,"personalData":null,"asyncExchange":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 33. BffEServiceTemplateContractTest::createEServiceTemplate::[payload] REPLACED_WITH_NULL @ /asyncExchange

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /asyncExchange. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceTemplateContractTest::createEServiceTemplate su POST /eservices/templates. Inviare un null JSON esplicito in /asyncExchange, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11056

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /asyncExchange
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"aa4de408-e334-457a-ae71-456f95d38e89","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"asyncExchange\""}]}
- payload: {"name":"eservice-template-n7WAX55klPdiOok","intendedTarget":"target-eGh8k7Q0HJNB4p2iiPNjHlhS4eEMe9","description":"description-6WQ1HPRLwqkNNCAxMrPM1eKoCYCl4Iquk8MSkf7ODfkIbn6uft","technology":"REST","mode":"DELIVER","version":{"description":"version-description-Mlf4hWhtASMhH4gy0Vgtkyly64BYzhgqjxf","voucherLifespan":60,"dailyCallsPerConsumer":1,"dailyCallsTotal":10,"agreementApprovalPolicy":"AUTOMATIC"},"isSignalHubEnabled":false,"personalData":false,"asyncExchange":null}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 34. BffClientContractTest::createKey::[payload] REPLACED_WITH_EMPTY_STRING @ /alg

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 204. Viene impostato dunque un algoritmo vuoto, che funzionalmente è inammissibile.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_EMPTY_STRING di BffClientContractTest::createKey su POST /clients/{clientId}/keys. Sostituire /alg con una stringa vuota, mantenendo la proprietà presente. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11354

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18851

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_EMPTY_STRING
- targetPath: /alg
- mutationKind: REPLACE
- mutationValue: 
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 204
- responseBody: 
- payload: {"key":"LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUF0NmNlb0dIOTFQTVJ1M3lVUkg5cApjaUU5VG0zR3ozdXM2VCt6K1VWMWFCMjZHRUFybTY0WWtLQTR6RFlrNUdFZW1FT0I2cVd0SXhGQkluM2xrejhxCktLZkNuOVUwc3dmdDgwR1NZblllb2swYlZ6SUhKYVM0c3RZeVAyWGhIWXVzd3ZxcGxwWUFEbzBaQ0dHaGh5SnkKdjVYOU1VNXZ2UmQvR2h0YmRDRmV0TVNJTUZuZEZXUkl4S1hBZFcxY0pYU2ljRkxIMXZDeFpxd0hndlVBTzNocwoyV0lXdVRESUltaVZPVlFDWUtDQkcxZUU0Ym5uT1ZIeXpJSkNLZzdVU3NnZHlKTERFNW1VRmR4K2hqK2g0eEdNCmZ0eit0Tkc4Q2h4OE5GVDc2WDFNUFBFc1dRUFJzKzhvYzJMajRUdkxWdmVuNUpwMFZna2toVXl4bkJzejVJQ00KdFFJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0tCg==","use":"SIG","alg":"","name":"key-Li2L64Ra6XRULdU"}
- pathParams: {"clientId":"07d984e9-fcd1-4df5-ab84-67d4a96e2559"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <204>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 35. BffClientContractTest::createKey::[payload] REPLACED_WITH_BLANK_STRING @ /alg

**RESULT**

Il problema è legato al fatto che per un atto di creazione della chiave, questa risulta già essere stata creata prima, facendo scaturire un errore 409 di CONFLICT per "Key with kid X already exists"

**PROCEDURE**

Log analizzato. Test ripetuto in locale e il problema si riscontra anche in locale nella medesima forma ottenendo un responseBody: {"type":"about:blank","title":"Key already exists","status":409,"detail":"Key with kid vKsqTFUc3iYp033uYUYMLDJW8fecdV5ZGZUvYVsCxXI already exists","correlationId":"30f14697-2a8b-4b93-940d-1f4af85c42fb","errors":[{"code":"006-0017","detail":"Key with kid vKsqTFUc3iYp033uYUYMLDJW8fecdV5ZGZUvYVsCxXI already exists"}],"userMessage":"Hai inserito una chiave già registrata su PDND. Se te ne serve una nuova, genera una coppia RSA da almeno 2048 bit e inserisci la chiave pubblica in formato PEM."}.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19681

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /alg
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 409
- responseBody: {"type":"about:blank","title":"Key already exists","status":409,"detail":"Key with kid 5mZW4EaASHK_nSN6M8rvcHpOOp8oTIjiOjYonDUQFrw already exists","correlationId":"42fad46e-042a-4d04-bc72-78793a5ce35a","errors":[{"code":"006-0017","detail":"Key with kid 5mZW4EaASHK_nSN6M8rvcHpOOp8oTIjiOjYonDUQFrw already exists"}],"userMessage":"Hai inserito una chiave già registrata su PDND. Se te ne serve una nuova, genera una coppia RSA da almeno 2048 bit e inserisci la chiave pubblica in formato PEM."}
- payload: {"key":"LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUF0NmNlb0dIOTFQTVJ1M3lVUkg5cApjaUU5VG0zR3ozdXM2VCt6K1VWMWFCMjZHRUFybTY0WWtLQTR6RFlrNUdFZW1FT0I2cVd0SXhGQkluM2xrejhxCktLZkNuOVUwc3dmdDgwR1NZblllb2swYlZ6SUhKYVM0c3RZeVAyWGhIWXVzd3ZxcGxwWUFEbzBaQ0dHaGh5SnkKdjVYOU1VNXZ2UmQvR2h0YmRDRmV0TVNJTUZuZEZXUkl4S1hBZFcxY0pYU2ljRkxIMXZDeFpxd0hndlVBTzNocwoyV0lXdVRESUltaVZPVlFDWUtDQkcxZUU0Ym5uT1ZIeXpJSkNLZzdVU3NnZHlKTERFNW1VRmR4K2hqK2g0eEdNCmZ0eit0Tkc4Q2h4OE5GVDc2WDFNUFBFc1dRUFJzKzhvYzJMajRUdkxWdmVuNUpwMFZna2toVXl4bkJzejVJQ00KdFFJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0tCg==","use":"SIG","alg":"   ","name":"key-Li2L64Ra6XRULdU"}
- pathParams: {"clientId":"7edd0d37-83b3-4be8-9169-01a918436bfb"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <409>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 36. BffProducerKeychainContractTest::createProducerKey::[payload] REPLACED_WITH_EMPTY_STRING @ /alg

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 204.La chiave viene accettata con alg vuoto o composto da soli spazi. Il valore non identifica un algoritmo e deve essere rifiutato. Il difetto di prodotto è tracciato in PIN-11354.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_EMPTY_STRING di BffProducerKeychainContractTest::createProducerKey su POST /producerKeychains/{producerKeychainId}/keys. Sostituire /alg con una stringa vuota, mantenendo la proprietà presente. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11354

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_EMPTY_STRING
- targetPath: /alg
- mutationKind: REPLACE
- mutationValue: 
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 204
- responseBody: 
- payload: {"key":"LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUFtQ2VYZlBQV1V0dFkwYXhWY1dNMgpzVUZRZmtoT1d4bThQTVh5Z2hVTy9qV040NVRKaFJpK25sRnlkL1E0Zkw5YXlFbjJiWU1ZajN4d09CSm13OHpjClROOEZ0WTJlUHBGOXBVQVBEVkFKb3pGMzZ5dEtxd3FILy9PaWdQVHNkSDRBRytNU1V5a2tXczd3cEhQWktCaFgKb3NzOGM4VTZoYmduNW5QT0lMbThzMDMrU2xnbXRSb29IZ21CNGdoL0UvNU44T3JLY2s5QjR6M3JrR1lSMDF5YgpBdmJONEJBQlFtdktwdFl0d0pGVVpJR2tLdndHMk4zZjQ4ZXI3cytHTTczNDdLUXR1dGU1ODhvakQwTDFSM3JrCk52SXZ3WVNlYTBWaHgwVDZQUlRWRGtkYWYrN3lFMXFxY1lCeHI1eURQUkdaU0x0OGZvbmZMN2I0VG9qUWw5bXIKRXdJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0tCg==","use":"SIG","alg":"","name":"producer-key-IHjvLKSvtB1VN3C"}
- pathParams: {"producerKeychainId":"e7d29033-354c-4c7a-8ab8-cfd5ab450f94"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <204>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 37. BffProducerKeychainContractTest::createProducerKey::[payload] REPLACED_WITH_BLANK_STRING @ /alg

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 204.La chiave viene accettata con alg vuoto o composto da soli spazi. Il valore non identifica un algoritmo e deve essere rifiutato. Il difetto di prodotto è tracciato in PIN-11354.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffProducerKeychainContractTest::createProducerKey su POST /producerKeychains/{producerKeychainId}/keys. Sostituire /alg con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11354

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /alg
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 204
- responseBody: 
- payload: {"key":"LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUEwYXJNWmIyUUZBYXNsTWxOdmJ6KwpHN2JJY0UzUHZTNHRYRFIxRVVhek96cTh1c0p4MXlaV2hRN3BlUmR0T3Y4aFA5UG9YQVNRSnlocDUvbENyRmYxCm0wdEwzMUZZeWUyWElLRG1mVUVuc1RTaHoxOHNDVlBvSkVQUDVVbHZVdGl4dVVXK3dmYXlkbFZ4MVNyVDhLQlIKUzBPL2o3TjdXTHRRSFBDT05reTBJZTB5MUVETElJWG1ZUW4xa2VzV00zeG43U1gxKytYd21WY0tleFFtMjhCRwprTzg4NDZTVHFJc2tpQytUaFY2S0hueXl5ZW0vUFhFTHJDMkhnalZ2a2Mrd05wYjA0bE92QnlGTm9LaTZlSFMwCnRhT2laamF0OXlSSUI2VDJDdXZ3WlFHQm9DUGJyNVYrNVU4dTZweCs4Wk1ycXh1SG15UUZnOTU4ZVg4M3FQbHgKeXdJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0tCg==","use":"SIG","alg":"   ","name":"producer-key-0oXcOJdzoePIJje"}
- pathParams: {"producerKeychainId":"19494f06-9633-495c-8e8c-9655ac1cb4cd"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool.helpJoin(ForkJoinPool.java:1883)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:440)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <204>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 38. BffPurposeContractTest::createPurpose::[payload] REPLACED_WITH_NULL @ /riskAnalysisForm

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /riskAnalysisForm. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeContractTest::createPurpose su POST /purposes. Inviare un null JSON esplicito in /riskAnalysisForm, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /riskAnalysisForm
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"4152bfa3-e7b2-4c2c-a1ff-1fa893ad7725","errors":[{"code":"008-9999","detail":"Validation error: Expected object, received null at \"riskAnalysisForm\""}]}
- payload: {"eserviceId":"03b3b88f-91df-4221-80bb-bd702f6a10c6","consumerId":"80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20","riskAnalysisForm":null,"title":"purpose-EN8LRAiQx99RuJY","description":"description-VcqQNuNFfdoUeYY","isFreeOfCharge":true,"freeOfChargeReason":"reason-A8uBPhGMnGU158G","dailyCalls":1}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 39. BffPurposeContractTest::createPurpose::[payload] REPLACED_WITH_NULL @ /freeOfChargeReason

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /freeOfChargeReason. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeContractTest::createPurpose su POST /purposes. Inviare un null JSON esplicito in /freeOfChargeReason, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /freeOfChargeReason
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"9b0aa54d-4674-49a7-b00b-66386c1b564a","errors":[{"code":"008-9999","detail":"Validation error: Expected string, received null at \"freeOfChargeReason\""}]}
- payload: {"eserviceId":"1c56dc24-2b2a-4c5a-974b-c6daccebdb64","consumerId":"80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20","riskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":["prova prova prova"],"isRequestOnBehalfOfThirdParties":["NO"],"purpose":["INSTITUTIONAL"],"usesPersonalData":["NO"],"usesThirdPartyPersonalData":["NO"]}},"title":"purpose-XXtqeFIkkadIeEB","description":"description-NiMsNJqFBx1CySd","isFreeOfCharge":true,"freeOfChargeReason":null,"dailyCalls":1}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 40. BffPurposeContractTest::createPurpose::[payload] REPLACED_WITH_BLANK_STRING @ /riskAnalysisForm/answers/institutionalPurpose/0

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. Il valore di soli spazi in /riskAnalysisForm/answers/institutionalPurpose/0 viene accettato, ma non fornisce il contenuto richiesto dalla domanda o dalla motivazione di gratuità. Il difetto di prodotto è tracciato in PIN-11356.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffPurposeContractTest::createPurpose su POST /purposes. Sostituire /riskAnalysisForm/answers/institutionalPurpose/0 con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11356

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /riskAnalysisForm/answers/institutionalPurpose/0
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"bfc5a576-e93d-402e-abc9-0f46d780fd1e"}
- payload: {"eserviceId":"ac55920a-8df1-4c4c-93bf-4191783abe5e","consumerId":"80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20","riskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":["   "],"isRequestOnBehalfOfThirdParties":["NO"],"purpose":["INSTITUTIONAL"],"usesPersonalData":["NO"],"usesThirdPartyPersonalData":["NO"]}},"title":"purpose-mc6hFkW3Rlt1P8y","description":"description-UjZ8WfoyAtpVtvx","isFreeOfCharge":true,"freeOfChargeReason":"reason-9l2KciaGOpVpPQU","dailyCalls":1}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 41. BffPurposeContractTest::createPurpose::[payload] REPLACED_WITH_BLANK_STRING @ /freeOfChargeReason

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. Il valore di soli spazi in /freeOfChargeReason viene accettato, ma non fornisce il contenuto richiesto dalla domanda o dalla motivazione di gratuità. Il difetto di prodotto è tracciato in PIN-11359.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffPurposeContractTest::createPurpose su POST /purposes. Sostituire /freeOfChargeReason con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11359

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /freeOfChargeReason
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"3d91ffb2-1898-4605-92f3-67e5950479cb"}
- payload: {"eserviceId":"09fe5938-5e75-469b-bed4-5774a5c7794b","consumerId":"80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20","riskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":["prova prova prova"],"isRequestOnBehalfOfThirdParties":["NO"],"purpose":["INSTITUTIONAL"],"usesPersonalData":["NO"],"usesThirdPartyPersonalData":["NO"]}},"title":"purpose-VTl3oAG61tq607E","description":"description-8rnXlk0xozne8y2","isFreeOfCharge":true,"freeOfChargeReason":"   ","dailyCalls":1}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 42. BffPurposeContractTest::createPurpose::[payload] REPLACED_WITH_LONG_STRING @ /freeOfChargeReason

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. L'operazione accetta /freeOfChargeReason di 5.000 caratteri. Il campo non dispone di un limite massimo nello schema fornito. Il difetto di prodotto consiste nella mancata limitazione della lunghezza; occorre definire il limite funzionale e applicarlo nel contratto e nella validazione. Il caso è tracciato in PIN-11447.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_LONG_STRING di BffPurposeContractTest::createPurpose su POST /purposes. Sostituire /freeOfChargeReason con una stringa di 5.000 caratteri, mantenendo validi gli altri dati. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11447

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_LONG_STRING
- targetPath: /freeOfChargeReason
- mutationKind: REPLACE
- mutationValue: AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"d764db65-3996-4df3-b8da-be308e0493ef"}
- payload: {"eserviceId":"76db5c5e-aba3-4fd1-8f88-62da1bd819e5","consumerId":"80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20","riskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":["prova prova prova"],"isRequestOnBehalfOfThirdParties":["NO"],"purpose":["INSTITUTIONAL"],"usesPersonalData":["NO"],"usesThirdPartyPersonalData":["NO"]}},"title":"purpose-0oXPGXY9IqiPQ6A","description":"description-PaPimtqpb0DBtXr","isFreeOfCharge":true,"freeOfChargeReason":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA","dailyCalls":1}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 43. BffPurposeContractTest::createPurposeForReceiveEservice::[payload] REPLACED_WITH_NULL @ /freeOfChargeReason

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /freeOfChargeReason. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeContractTest::createPurposeForReceiveEservice su POST /reverse/purposes. Inviare un null JSON esplicito in /freeOfChargeReason, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /freeOfChargeReason
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"ffc52f26-587f-4a65-b2d0-70a5e6041ce7","errors":[{"code":"008-9999","detail":"Validation error: Expected string, received null at \"freeOfChargeReason\""}]}
- payload: {"eserviceId":"f00442b0-4df2-4c6f-b322-f2bdb96dc902","consumerId":"80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20","riskAnalysisId":"e8ca8273-2822-43d2-8dc4-b135405e0e5d","title":"purpose-3Jq12MpwucYlenR","description":"description-yraxpeatZF1Kplc","isFreeOfCharge":true,"freeOfChargeReason":null,"dailyCalls":1}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 44. BffPurposeContractTest::createPurposeForReceiveEservice::[payload] REPLACED_WITH_NIL_UUID @ /eserviceId

**RESULT**

La suite attende HTTP 404; il BFF restituisce HTTP 400. Il dettaglio applicativo identifica correttamente l'assenza dell'e-service. L'operazione deve restituire HTTP 404. Il mapping a 400 è un difetto di prodotto tracciato in PIN-11376.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NIL_UUID di BffPurposeContractTest::createPurposeForReceiveEservice su POST /reverse/purposes. Sostituire /eserviceId con l'UUID nil e mantenere validi gli altri riferimenti. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11376

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NIL_UUID
- targetPath: /eserviceId
- mutationKind: REPLACE
- mutationValue: 00000000-0000-0000-0000-000000000000
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"EService not found","status":400,"detail":"EService 00000000-0000-0000-0000-000000000000 not found","correlationId":"6f7eb2a0-1ed5-4324-b62f-b9d8c68e0fde","errors":[{"code":"004-0002","detail":"EService 00000000-0000-0000-0000-000000000000 not found"}]}
- payload: {"eserviceId":"00000000-0000-0000-0000-000000000000","consumerId":"80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20","riskAnalysisId":"8935eeb8-fade-44c0-a9b4-fccb417be8ac","title":"purpose-XENcGxAhkesKXAO","description":"description-smdBwxnorfhx3Pk","isFreeOfCharge":true,"freeOfChargeReason":"reason-sKb0ALcNm95lkyQ","dailyCalls":1}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <404> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$1(DefaultHttpContractPolicy.java:89)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 45. BffPurposeContractTest::createPurposeForReceiveEservice::[payload] REPLACED_WITH_NIL_UUID @ /riskAnalysisId

**RESULT**

La suite attende HTTP 404; il BFF restituisce HTTP 400. Il dettaglio applicativo identifica correttamente l'assenza dell'analisi del rischio. L'operazione deve restituire HTTP 404. Il mapping a 400 è un difetto di prodotto tracciato in PIN-11454.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NIL_UUID di BffPurposeContractTest::createPurposeForReceiveEservice su POST /reverse/purposes. Sostituire /riskAnalysisId con l'UUID nil e mantenere validi gli altri riferimenti. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11454

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NIL_UUID
- targetPath: /riskAnalysisId
- mutationKind: REPLACE
- mutationValue: 00000000-0000-0000-0000-000000000000
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Risk analysis not found","status":400,"detail":"Risk Analysis 00000000-0000-0000-0000-000000000000 not found for EService edb6d80b-26e4-46f1-a53d-14c2d0f3a626","correlationId":"21d2ca1a-c83d-462b-9bbe-f37567aa2b78","errors":[{"code":"004-0019","detail":"Risk Analysis 00000000-0000-0000-0000-000000000000 not found for EService edb6d80b-26e4-46f1-a53d-14c2d0f3a626"}]}
- payload: {"eserviceId":"edb6d80b-26e4-46f1-a53d-14c2d0f3a626","consumerId":"80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20","riskAnalysisId":"00000000-0000-0000-0000-000000000000","title":"purpose-CdQBWrOF7flp9hM","description":"description-hHq3eDViPtCNASE","isFreeOfCharge":true,"freeOfChargeReason":"reason-fmCXFhUkTnZObBJ","dailyCalls":1}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <404> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$1(DefaultHttpContractPolicy.java:89)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 46. BffPurposeContractTest::createPurposeForReceiveEservice::[payload] REPLACED_WITH_BLANK_STRING @ /freeOfChargeReason

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. Il valore di soli spazi in /freeOfChargeReason viene accettato, ma non fornisce il contenuto richiesto dalla domanda o dalla motivazione di gratuità. Il difetto di prodotto è tracciato in PIN-11359.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffPurposeContractTest::createPurposeForReceiveEservice su POST /reverse/purposes. Sostituire /freeOfChargeReason con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11359

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /freeOfChargeReason
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"3cfb2212-417b-44ae-8033-1fad5c51d6db"}
- payload: {"eserviceId":"e2fa0462-568c-4217-980c-25857b9e44b5","consumerId":"80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20","riskAnalysisId":"5d6e81cb-4e51-4437-bedb-8fcbe3ce93c9","title":"purpose-EuhQkw8MpBOBPou","description":"description-83VxJvDjto9SVhm","isFreeOfCharge":true,"freeOfChargeReason":"   ","dailyCalls":1}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 47. BffPurposeContractTest::createPurposeForReceiveEservice::[payload] REPLACED_WITH_LONG_STRING @ /freeOfChargeReason

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. L'operazione accetta /freeOfChargeReason di 5.000 caratteri. Il campo non dispone di un limite massimo nello schema fornito. Il difetto di prodotto consiste nella mancata limitazione della lunghezza; occorre definire il limite funzionale e applicarlo nel contratto e nella validazione. Il caso è tracciato in PIN-11448.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_LONG_STRING di BffPurposeContractTest::createPurposeForReceiveEservice su POST /reverse/purposes. Sostituire /freeOfChargeReason con una stringa di 5.000 caratteri, mantenendo validi gli altri dati. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11448

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_LONG_STRING
- targetPath: /freeOfChargeReason
- mutationKind: REPLACE
- mutationValue: AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"259330ae-c0af-4834-8894-22e7cf60b8f9"}
- payload: {"eserviceId":"6306c2ba-2cca-4e34-a94c-8b1b22c90a26","consumerId":"80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20","riskAnalysisId":"c0ff0e90-7e5c-419f-bcf7-e42ebf906c2e","title":"purpose-U0qnGx1NTLC8LQC","description":"description-g4fEjFwYX6P9N5c","isFreeOfCharge":true,"freeOfChargeReason":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA","dailyCalls":1}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 48. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REPLACED_WITH_NULL @ /purposeRiskAnalysisForm

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /purposeRiskAnalysisForm. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Inviare un null JSON esplicito in /purposeRiskAnalysisForm, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /purposeRiskAnalysisForm
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"fa2918cf-3e13-4b41-8d7f-347732ebeb1b","errors":[{"code":"008-9999","detail":"Validation error: Expected object, received null at \"purposeRiskAnalysisForm\""}]}
- payload: {"targetDescription":"target-description-DLfUfUHcu1VaDd1M8NGI","targetTenantKind":"PA","purposeTitle":"purpose-template-GP3DbDf1STWP2Wu","purposeDescription":"purpose-description-JTjQScEviu9F5mCo58OM","purposeRiskAnalysisForm":null,"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-UvvZO586XUb84WByupbK","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 49. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REMOVED @ /purposeRiskAnalysisForm

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 201. La proprietà rimossa è facoltativa e la creazione del template riesce con 201 Created, come previsto dal contratto. Il KO deriva dal default 200 applicato dalla suite e va corretto nella policy di successo dell'endpoint.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Rimuovere esclusivamente /purposeRiskAnalysisForm dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18965

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeRiskAnalysisForm
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 201
- responseBody: {"id":"3965cc65-dba4-4e18-8230-a65f6a6aee43"}
- payload: {"targetDescription":"target-description-tKptnuaikzjKeZPJCHbW","targetTenantKind":"PA","purposeTitle":"purpose-template-2RMENFljWC5qUA7","purposeDescription":"purpose-description-0OPJPbqsxecXBRB9n1R2","purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-1Vo2QXbTmP74PzcZ3BRQ","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <201>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 50. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REMOVED @ /purposeRiskAnalysisForm/answers/institutionalPurpose/annotation

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 201. annotation è una proprietà facoltativa della risposta nel questionario. La suite non risolve correttamente lo schema del valore all'interno della mappa e applica POLICY_UNKNOWN, imponendo 400. Il salvataggio è compatibile con il contratto. Occorre correggere la risoluzione dello schema e l'aspettativa del test.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Rimuovere esclusivamente /purposeRiskAnalysisForm/answers/institutionalPurpose/annotation dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18966

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeRiskAnalysisForm/answers/institutionalPurpose/annotation
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 201
- responseBody: {"id":"e27c99c1-080e-40ea-850c-ad8f9f9b8cdf"}
- payload: {"targetDescription":"target-description-mJAdPOxZHZgflrUHTcle","targetTenantKind":"PA","purposeTitle":"purpose-template-DQhxSO9QdaIQ8vC","purposeDescription":"purpose-description-ueyKHp1OOvGH4Vrgj6sa","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-KgDq3xSWFuKmhuy4oegl","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <201>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 51. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REMOVED @ /purposeRiskAnalysisForm/answers/isRequestOnBehalfOfThirdParties/annotation

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 201. annotation è una proprietà facoltativa della risposta nel questionario. La suite non risolve correttamente lo schema del valore all'interno della mappa e applica POLICY_UNKNOWN, imponendo 400. Il salvataggio è compatibile con il contratto. Occorre correggere la risoluzione dello schema e l'aspettativa del test.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Rimuovere esclusivamente /purposeRiskAnalysisForm/answers/isRequestOnBehalfOfThirdParties/annotation dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18900

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeRiskAnalysisForm/answers/isRequestOnBehalfOfThirdParties/annotation
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 201
- responseBody: {"id":"732a2e90-d413-4ffe-b2ec-3d6a8caf12c5"}
- payload: {"targetDescription":"target-description-pX97dsQxxYkCDZX7EeFR","targetTenantKind":"PA","purposeTitle":"purpose-template-F6IKJvqJeAm7pCl","purposeDescription":"purpose-description-sRh2kTv96APmzSMI9Gu3","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-v1qtXwffK22xxm5swGEM","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <201>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 52. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REMOVED @ /purposeRiskAnalysisForm/answers/purpose/annotation

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 201. annotation è una proprietà facoltativa della risposta nel questionario. La suite non risolve correttamente lo schema del valore all'interno della mappa e applica POLICY_UNKNOWN, imponendo 400. Il salvataggio è compatibile con il contratto. Occorre correggere la risoluzione dello schema e l'aspettativa del test.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Rimuovere esclusivamente /purposeRiskAnalysisForm/answers/purpose/annotation dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18966

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeRiskAnalysisForm/answers/purpose/annotation
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 201
- responseBody: {"id":"47f0805c-e88a-4f25-b5a8-8c62ad98552a"}
- payload: {"targetDescription":"target-description-iDkbm6941es92QXone8r","targetTenantKind":"PA","purposeTitle":"purpose-template-G4CbJCee6drj8Q7","purposeDescription":"purpose-description-0fBQ6vVSetDT09NpZfOn","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-jnraVqpe7kEzN0W0KyYA","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <201>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 53. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REMOVED @ /purposeRiskAnalysisForm/answers/usesPersonalData/annotation

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 201. annotation è una proprietà facoltativa della risposta nel questionario. La suite non risolve correttamente lo schema del valore all'interno della mappa e applica POLICY_UNKNOWN, imponendo 400. Il salvataggio è compatibile con il contratto. Occorre correggere la risoluzione dello schema e l'aspettativa del test.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Rimuovere esclusivamente /purposeRiskAnalysisForm/answers/usesPersonalData/annotation dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18966

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeRiskAnalysisForm/answers/usesPersonalData/annotation
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 201
- responseBody: {"id":"5764565d-4f24-4fa3-8aae-f45d4442b0e4"}
- payload: {"targetDescription":"target-description-XLQZqemnYWv6sUeUQgr9","targetTenantKind":"PA","purposeTitle":"purpose-template-RAMKTdpGRaF3fLW","purposeDescription":"purpose-description-Ac7zppnZ5MeHVR6PLEuX","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-aHfnB8QJRoH9FwR7Tm59","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <201>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 54. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REMOVED @ /purposeRiskAnalysisForm/answers/usesThirdPartyPersonalData/annotation

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 201. annotation è una proprietà facoltativa della risposta nel questionario. La suite non risolve correttamente lo schema del valore all'interno della mappa e applica POLICY_UNKNOWN, imponendo 400. Il salvataggio è compatibile con il contratto. Occorre correggere la risoluzione dello schema e l'aspettativa del test.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Rimuovere esclusivamente /purposeRiskAnalysisForm/answers/usesThirdPartyPersonalData/annotation dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18966

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeRiskAnalysisForm/answers/usesThirdPartyPersonalData/annotation
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 201
- responseBody: {"id":"65598f30-028b-46d7-8d85-9d58768f3976"}
- payload: {"targetDescription":"target-description-DAL6Mt5uvB4HEgSlN6G4","targetTenantKind":"PA","purposeTitle":"purpose-template-4ftN8qOmuLixyTR","purposeDescription":"purpose-description-fUW0uzJFxwTDXYtejElv","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-4UKGLITlSiQQkHylhyJo","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <201>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 55. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REPLACED_WITH_NULL @ /purposeDailyCalls

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /purposeDailyCalls. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Inviare un null JSON esplicito in /purposeDailyCalls, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /purposeDailyCalls
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"80c5e6ef-16be-4eca-a0fc-6ac170e3a330","errors":[{"code":"008-9999","detail":"Validation error: Expected number, received null at \"purposeDailyCalls\""}]}
- payload: {"targetDescription":"target-description-89ClWxfXK8eGiiLhXL4r","targetTenantKind":"PA","purposeTitle":"purpose-template-lLS8ctdqhN9N07u","purposeDescription":"purpose-description-tJ4MXreg4OqHeq6gsdXk","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-d6fpIjXc6KxxU5Yk2RfU","purposeDailyCalls":null,"handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 56. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REMOVED @ /purposeDailyCalls

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 201. La proprietà rimossa è facoltativa e la creazione del template riesce con 201 Created, come previsto dal contratto. Il KO deriva dal default 200 applicato dalla suite e va corretto nella policy di successo dell'endpoint.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Rimuovere esclusivamente /purposeDailyCalls dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18965

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeDailyCalls
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 201
- responseBody: {"id":"972b64e2-dd9b-480e-b4bd-f400f9b421d4"}
- payload: {"targetDescription":"target-description-IdC3fOwDtmjJhwMa7Wo0","targetTenantKind":"PA","purposeTitle":"purpose-template-LICbloDFQYzeHcW","purposeDescription":"purpose-description-fN8Gtf1PVhTRzMWTYkKs","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-4OZHLy0JIGsqS7OJe0uQ","handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <201>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 57. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REPLACED_WITH_BLANK_STRING @ /purposeRiskAnalysisForm/answers/institutionalPurpose/suggestedValues/0

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 201. Il template accetta e restituisce un valore suggerito composto da soli spazi. Il vincolo di lunghezza minima è soddisfatto, ma il suggerimento resta privo di contenuto visibile. Occorre rifiutare il valore con HTTP 400. Il difetto di prodotto è tracciato in PIN-11599.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Sostituire /purposeRiskAnalysisForm/answers/institutionalPurpose/suggestedValues/0 con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11599

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /purposeRiskAnalysisForm/answers/institutionalPurpose/suggestedValues/0
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 201
- responseBody: {"id":"f943e725-0cff-43e0-8036-fa42a5c47d14"}
- payload: {"targetDescription":"target-description-ppd2OM9h0dCliUGr0oCW","targetTenantKind":"PA","purposeTitle":"purpose-template-gQlbacAdx94pPzw","purposeDescription":"purpose-description-vROexqgSO6h5SetcTXT0","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["   "]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-aOkz7TraZsFpfZi6pENq","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <201>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 58. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REPLACED_WITH_LONG_STRING @ /purposeFreeOfChargeReason

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 201. L'operazione accetta /purposeFreeOfChargeReason di 5.000 caratteri. Il campo non dispone di un limite massimo nello schema fornito. Il difetto di prodotto consiste nella mancata limitazione della lunghezza; occorre definire il limite funzionale e applicarlo nel contratto e nella validazione. Il caso è tracciato in PIN-11410.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_LONG_STRING di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Sostituire /purposeFreeOfChargeReason con una stringa di 5.000 caratteri, mantenendo validi gli altri dati. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11410

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_LONG_STRING
- targetPath: /purposeFreeOfChargeReason
- mutationKind: REPLACE
- mutationValue: AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 201
- responseBody: {"id":"1882eb6c-be48-4123-871b-efd098ef1836"}
- payload: {"targetDescription":"target-description-RRuJY8THIoeCvd1iZrQ3","targetTenantKind":"PA","purposeTitle":"purpose-template-z8jJxewX7YWtlIz","purposeDescription":"purpose-description-h4SJB83KP1whJcdw4VXV","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <201>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 59. BffPurposeTemplateContractTest::createPurposeTemplate::[payload] REPLACED_WITH_BLANK_STRING @ /purposeFreeOfChargeReason

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 201. Il template gratuito viene creato con una motivazione composta da soli spazi. La presenza della proprietà non soddisfa il requisito funzionale di fornire una motivazione effettiva. Occorre rifiutare il valore con HTTP 400. Il caso è coperto da PIN-11359.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffPurposeTemplateContractTest::createPurposeTemplate su POST /purposeTemplates. Sostituire /purposeFreeOfChargeReason con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11359

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /purposeFreeOfChargeReason
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 201
- responseBody: {"id":"8993501e-93f7-44a9-adab-f2770b8d5e5b"}
- payload: {"targetDescription":"target-description-Ba2VLIPiATptr1Zez3bC","targetTenantKind":"PA","purposeTitle":"purpose-template-OjE05WoyknV5zQ5","purposeDescription":"purpose-description-7zbQP5AT5mTo0KriP172","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"   ","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <201>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 60. BffVerifiedAttributeContractTest::createVerifiedAttribute::[payload] REPLACED_WITH_BLANK_STRING @ /description

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200.Il campo composto da soli spazi viene accettato e restituito nella risorsa creata. Il contenuto è privo di testo visibile. PIN-10918 raccoglie la segnalazione storica ed è indicato come Rejected nell'analisi disponibile. Il requisito di rifiuto deve essere confermato prima di attribuire il KO a una nuova regressione.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffVerifiedAttributeContractTest::createVerifiedAttribute su POST /verifiedAttributes. Sostituire /description con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-10918

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /description
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"6700b254-4d6a-4776-b39c-5ad23ec17b60","kind":"VERIFIED","description":"   ","name":"name-0BeW47i9slew4ThLoKmiVXRa","creationTime":"2026-12-10T09:05:32.458Z"}
- payload: {"description":"   ","name":"name-0BeW47i9slew4ThLoKmiVXRa"}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 61. BffVerifiedAttributeContractTest::createVerifiedAttribute::[payload] REPLACED_WITH_BLANK_STRING @ /name

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 409. Il conflitto di unicità impedisce di verificare un nuovo inserimento con il nome di soli spazi. Ripetere il caso su dati privi di collisioni. PIN-10918 raccoglie la segnalazione storica ed è indicato come Rejected nell'analisi disponibile. Il requisito di rifiuto deve essere confermato prima di attribuire il KO a una nuova regressione.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffVerifiedAttributeContractTest::createVerifiedAttribute su POST /verifiedAttributes. Sostituire /name con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-10918

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /name
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 409
- responseBody: {"type":"about:blank","title":"Duplicate attribute name","status":409,"detail":"An attribute with name     already exists","correlationId":"313e47a7-e625-4cad-92ee-660220e41bae","errors":[{"code":"003-0002","detail":"An attribute with name     already exists"}],"userMessage":"Esiste già un attributo con questo nome. Scegli un altro nome."}
- payload: {"description":"description-BHRdPncoUV856sgL7BiIzcMNlBJE3Evp","name":"   "}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <409>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 62. BffEServiceContractTest::queryEServicesCatalog::[payload] REPLACED_WITH_LONG_STRING @ /keyword

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. L'operazione accetta /keyword di 5.000 caratteri. Il campo non dispone di un limite massimo nello schema fornito. Il difetto di prodotto consiste nella mancata limitazione della lunghezza; occorre definire il limite funzionale e applicarlo nel contratto e nella validazione. Il caso è tracciato in PIN-11526.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_LONG_STRING di BffEServiceContractTest::queryEServicesCatalog su POST /catalog. Sostituire /keyword con una stringa di 5.000 caratteri, mantenendo validi gli altri dati. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11526

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_LONG_STRING
- targetPath: /keyword
- mutationKind: REPLACE
- mutationValue: AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"results":[],"pagination":{"offset":0,"limit":200,"totalCount":0}}
- payload: {"offset":0,"limit":200,"keyword":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA","sortBy":"NAME_ASC","onlyActiveEservices":false,"availableForRequester":false,"subscribedByRequester":false,"onlyTemplateInstances":false,"hasLinkedPurposeTemplates":false,"producerCategories":["COMUNI"],"asyncExchange":false,"mode":"DELIVER","onlySignalHubEnabled":false,"producersIds":[]}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 63. BffDelegationContractTest::rejectConsumerDelegation::Precondition failed

**RESULT**

KO dovuto alla precondizione del test, non alla chiamata di reject. La creazione della delega consumer riceve sempre 403 (codice 010-0007): il tenant delegato 80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20 non è abilitato a ricevere deleghe di tipo DelegatedConsumer. Il polling ritenta il 403 per 20 secondi e poi va in timeout, nascondendo l'errore reale.

Una possibile causa del KO è il parallelismo tra scenari che modificano la disponibilità a ricevere deleghe di uno stesso ente condiviso. Una modifica concorrente può alterare la precondizione del test e produrre un falso KO. I log disponibili non identificano la modifica responsabile di questa specifica esecuzione.

**PROCEDURE**

Eseguire in locale lo scenario e se funziona: 1. Aprire il log del test e filtrare per "rejectConsumerDelegation". L'errore "pathParams supplier failed during discovery" indica che è fallita la precondizione, non la chiamata sotto test. 2. Seguire la causa annidata: createPendingConsumerDelegationId -&gt; createConsumerDelegation -&gt; polling UNTIL_SUCCESS scaduto dopo 20 secondi. Il timeout è solo l'effetto finale. 3. Nel log cercare la richiesta POST /1.0/backend-for-frontend/consumers/delegations e leggere lo status delle risposte. Risultano 14 tentativi, tutti 403. 4. Leggere il body della risposta: codice 010-0007, "Tenant 80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20 not allowed to receive delegations of kind: DelegatedConsumer". Annotare il correlationId. 5. Controllare che l'e-service fosse pubblicato e delegabile (state PUBLISHED, isConsumerDelegable true). 6. Verificare la configurazione del tenant DELEGATE_CONSUMER (80bc8c2a-...) rispetto alla possibilità di ricevere deleghe consumer.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19759

**ERROR LOG**

````text
it.pagopa.infrastructure.contract.http.ContractHttpException: pathParams supplier failed during discovery
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.materializeSource(HttpContractRuntimeCaseExecutor.java:92)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.planScope(HttpContractInvocationBuilder.java:112)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.tests(HttpContractInvocationBuilder.java:80)
	at it.pagopa.infrastructure.contract.http.HttpContractPayloadStage.tests(HttpContractPayloadStage.java:55)
	at it.pagopa.interop.suite.contract.BffDelegationContractTest.rejectConsumerDelegation(BffDelegationContractTest.java:86)
Caused by: java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:32)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:23)
	at it.pagopa.interop.bff.delegation.infrastructure.BffDelegationGateway.createConsumerDelegation(BffDelegationGateway.java:33)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy161.createConsumerDelegation(Unknown Source)
	at it.pagopa.interop.common.delegation.application.DelegationUseCase.createConsumerDelegation(DelegationUseCase.java:33)
	at it.pagopa.interop.common.journey.infrastructure.DelegationJourneyImpl.createConsumerDelegation(DelegationJourneyImpl.java:31)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy177.createConsumerDelegation(Unknown Source)
	at it.pagopa.interop.suite.contract.BffDelegationContractTest.createPendingConsumerDelegationId(BffDelegationContractTest.java:94)
	at it.pagopa.interop.suite.contract.BffDelegationContractTest.lambda$rejectConsumerDelegation$3(BffDelegationContractTest.java:84)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.materializeSource(HttpContractRuntimeCaseExecutor.java:81)
	... 4 more
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@749f5651> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 28 more

````


---

### 64. BffDelegationContractTest::rejectProducerDelegation::[payload] REPLACED_WITH_BLANK_STRING @ /rejectionReason

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 404. La motivazione composta da soli spazi non fornisce un contenuto effettivo. La risposta di delega assente impedisce di osservare la validazione della motivazione. Occorre ripetere il caso con una delega rifiutabile. Il difetto di prodotto è tracciato in PIN-11444.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffDelegationContractTest::rejectProducerDelegation su POST /producers/delegations/{delegationId}/reject. Sostituire /rejectionReason con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Predisporre per ogni scenario una delega distinta, esistente e in stato rifiutabile, con un chiamante autorizzato al rifiuto.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11444

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /rejectionReason
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 204
- responseBody: 
- payload: {"rejectionReason":"   "}
- pathParams: {"delegationId":"0be61573-6acf-424a-bc51-4467ef2e8007"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <204>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 65. BffDelegationContractTest::rejectProducerDelegation::[payload] REPLACED_WITH_LONG_STRING @ /rejectionReason

**RESULT**

Il setup iniziale utilizzava una delega assente e riceveva HTTP 404, impedendo la verifica della motivazione. Con una delega esistente e rifiutabile, la richiesta con rejectionReason di 5.000 caratteri restituisce HTTP 204 anziché 400. Il difetto di prodotto consiste nell'accettazione di una motivazione eccessivamente lunga e nella mancanza di un limite dichiarato e applicato. Il caso è tracciato in PIN-11603.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_LONG_STRING di BffDelegationContractTest::rejectProducerDelegation su POST /producers/delegations/{delegationId}/reject. Sostituire /rejectionReason con una stringa di 5.000 caratteri, mantenendo validi gli altri dati. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Predisporre per ogni scenario una delega distinta, esistente e in stato rifiutabile, con un chiamante autorizzato al rifiuto.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11603

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_LONG_STRING
- targetPath: /rejectionReason
- mutationKind: REPLACE
- mutationValue: AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 204
- responseBody: 
- payload: {"rejectionReason":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"}
- pathParams: {"delegationId":"4eedc7c9-285b-4909-ae09-761f62d2e6cd"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <204>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 66. BffEServiceContractTest::updateDraftDescriptorTemplateInstance::[payload] REMOVED @ /audience/0

**RESULT**

La mutazione lascia audience presente con valore []. Lo schema consente un array vuoto perché non impone un vincolo minItems sul campo audience. Il BFF restituisce HTTP 200, mentre la suite classifica invece il payload come POLICY_INVALID e attende HTTP 400. Per il caso REMOVED su /audience/0, la suite deve attendersi HTTP 200. Il difetto è tracciato in QA-19652.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffEServiceContractTest::updateDraftDescriptorTemplateInstance su POST /templates/eservices/{eServiceId}/descriptors/{descriptorId} per un descrittore in bozza di un'istanza di template. Rimuovere esclusivamente /audience/0 dal payload di partenza e verificare lo status atteso con la risposta restituita dal BFF.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19652

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /audience/0
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_INVALID
- responseStatus: 200
- responseBody: {"id":"f72d9d12-6e42-4c26-ad4f-1be2444c61b2"}
- payload: {"audience":[],"dailyCallsPerConsumer":100,"dailyCallsTotal":1000,"agreementApprovalPolicy":"AUTOMATIC","attributes":{"certified":[],"declared":[],"verified":[]},"asyncExchangeProperties":{"responseTime":5565,"resourceAvailableTime":3050,"maxResultSet":5681}}
- pathParams: {"descriptorId":"ebba2ef0-cfd2-4936-aa2a-87c5ea2d2e2e","eServiceId":"f72d9d12-6e42-4c26-ad4f-1be2444c61b2"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool.helpJoin(ForkJoinPool.java:1883)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:440)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 12 more

````


---

### 67. BffEServiceContractTest::updateDraftDescriptorTemplateInstance::[payload] REPLACED_WITH_NULL @ /attributes

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il valore null in /attributes con il dettaglio "Expected object, received null". Il campo è opzionale nello schema e può essere omesso, ma non ammette esplicitamente il tipo null. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::updateDraftDescriptorTemplateInstance su POST /templates/eservices/{eServiceId}/descriptors/{descriptorId} Sostituire esclusivamente /attributes con un null JSON esplicito, mantenendo presenti e validi gli altri campi del payload. Confrontare lo status atteso con la risposta restituita dal BFF e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11720

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /attributes
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"e31035f9-5383-4f5d-880b-6d107e6063d0","errors":[{"code":"008-9999","detail":"Validation error: Expected object, received null at \"attributes\""}]}
- payload: {"audience":["QA"],"dailyCallsPerConsumer":100,"dailyCallsTotal":1000,"agreementApprovalPolicy":"AUTOMATIC","attributes":null,"asyncExchangeProperties":{"responseTime":2608,"resourceAvailableTime":3069,"maxResultSet":4463}}
- pathParams: {"descriptorId":"ebba2ef0-cfd2-4936-aa2a-87c5ea2d2e2e","eServiceId":"f72d9d12-6e42-4c26-ad4f-1be2444c61b2"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 68. BffEServiceContractTest::updateDraftDescriptorTemplateInstance::[payload] REPLACED_WITH_NULL @ /asyncExchangeProperties/responseTime

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400 con il dettaglio "Expected number, received null at asyncExchangeProperties.responseTime". Il campo può essere omesso secondo l'inferenza della suite, ma non ammette un valore null esplicito. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::updateDraftDescriptorTemplateInstance su POST /templates/eservices/{eServiceId}/descriptors/{descriptorId}. Sostituire esclusivamente /asyncExchangeProperties/responseTime con un null JSON esplicito, mantenendo presenti e validi gli altri campi del payload. Confrontare lo status atteso con la risposta restituita dal BFF e leggere il codice e il dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11720

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /asyncExchangeProperties/responseTime
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"d6a91455-d9fb-4f03-979d-344fb9a04c0e","errors":[{"code":"008-9999","detail":"Validation error: Expected number, received null at \"asyncExchangeProperties.responseTime\""}]}
- payload: {"audience":["QA"],"dailyCallsPerConsumer":100,"dailyCallsTotal":1000,"agreementApprovalPolicy":"AUTOMATIC","attributes":{"certified":[],"declared":[],"verified":[]},"asyncExchangeProperties":{"responseTime":null,"resourceAvailableTime":5579,"maxResultSet":6258}}
- pathParams: {"descriptorId":"ebba2ef0-cfd2-4936-aa2a-87c5ea2d2e2e","eServiceId":"f72d9d12-6e42-4c26-ad4f-1be2444c61b2"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool.helpJoin(ForkJoinPool.java:1883)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:440)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 12 more

````


---

### 69. BffEServiceContractTest::updateDraftDescriptorTemplateInstance::[payload] REPLACED_WITH_NULL @ /asyncExchangeProperties

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400 con il dettaglio "Expected object, received null at asyncExchangeProperties". Il campo può essere omesso. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::updateDraftDescriptorTemplateInstance su POST /templates/eservices/{eServiceId}/descriptors/{descriptorId}. Sostituire esclusivamente /asyncExchangeProperties con un null JSON esplicito, mantenendo presenti e validi gli altri campi del payload. Confrontare lo status atteso con la risposta restituita dal BFF e leggere il codice e il dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11720

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /asyncExchangeProperties
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"93bc7b42-69da-47fe-8c16-1eb20b78de9b","errors":[{"code":"008-9999","detail":"Validation error: Expected object, received null at \"asyncExchangeProperties\""}]}
- payload: {"audience":["QA"],"dailyCallsPerConsumer":100,"dailyCallsTotal":1000,"agreementApprovalPolicy":"AUTOMATIC","attributes":{"certified":[],"declared":[],"verified":[]},"asyncExchangeProperties":null}
- pathParams: {"descriptorId":"ebba2ef0-cfd2-4936-aa2a-87c5ea2d2e2e","eServiceId":"f72d9d12-6e42-4c26-ad4f-1be2444c61b2"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 70. BffEServiceContractTest::updateDraftDescriptorTemplateInstance::[payload] REPLACED_WITH_NULL @ /asyncExchangeProperties/resourceAvailableTime

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400 con il dettaglio "Expected number, received null at asyncExchangeProperties.resourceAvailableTime". Il campo può essere omesso secondo l'inferenza della suite, ma non ammette un valore null esplicito. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::updateDraftDescriptorTemplateInstance su POST /templates/eservices/{eServiceId}/descriptors/{descriptorId}. Sostituire esclusivamente /asyncExchangeProperties/resourceAvailableTime con un null JSON esplicito, mantenendo presenti e validi gli altri campi del payload. Confrontare lo status atteso con la risposta restituita dal BFF e leggere il codice e il dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11720

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /asyncExchangeProperties/resourceAvailableTime
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"2f4eec93-e586-45ef-912b-a4cf4c01c8dc","errors":[{"code":"008-9999","detail":"Validation error: Expected number, received null at \"asyncExchangeProperties.resourceAvailableTime\""}]}
- payload: {"audience":["QA"],"dailyCallsPerConsumer":100,"dailyCallsTotal":1000,"agreementApprovalPolicy":"AUTOMATIC","attributes":{"certified":[],"declared":[],"verified":[]},"asyncExchangeProperties":{"responseTime":1164,"resourceAvailableTime":null,"maxResultSet":3202}}
- pathParams: {"descriptorId":"ebba2ef0-cfd2-4936-aa2a-87c5ea2d2e2e","eServiceId":"f72d9d12-6e42-4c26-ad4f-1be2444c61b2"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 71. BffEServiceContractTest::updateDraftDescriptorTemplateInstance::[payload] REPLACED_WITH_URL_INJECTION @ /audience/0

**RESULT**

Il BFF accetta il valore audience contenente l'URL e restituisce HTTP 200, mentre la suite si aspetta HTTP 400. Il contratto non chiarisce se audience debba rifiutare stringhe contenenti URL. Il difetto di prodotto è tracciato in PIN-11723.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_URL_INJECTION di BffEServiceContractTest::updateDraftDescriptorTemplateInstance. Sostituire esclusivamente /audience/0 con una stringa contenente l'indirizzo URL indicato nello scenario, mantenendo presenti e validi gli altri campi del payload. Confrontare lo status atteso con la risposta del BFF e verificare il valore audience accettato.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11723

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_URL_INJECTION
- targetPath: /audience/0
- mutationKind: REPLACE
- mutationValue: A URL injected http://injected.example.test with id URL-tEEkj
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"f72d9d12-6e42-4c26-ad4f-1be2444c61b2"}
- payload: {"audience":["A URL injected http://injected.example.test with id URL-IBCq8"],"dailyCallsPerConsumer":100,"dailyCallsTotal":1000,"agreementApprovalPolicy":"AUTOMATIC","attributes":{"certified":[],"declared":[],"verified":[]},"asyncExchangeProperties":{"responseTime":3302,"resourceAvailableTime":2948,"maxResultSet":1000}}
- pathParams: {"descriptorId":"ebba2ef0-cfd2-4936-aa2a-87c5ea2d2e2e","eServiceId":"f72d9d12-6e42-4c26-ad4f-1be2444c61b2"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool.helpJoin(ForkJoinPool.java:1883)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:440)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 12 more

````


---

### 72. BffEServiceContractTest::updateDraftDescriptorTemplateInstance::[payload] REPLACED_WITH_NULL @ /asyncExchangeProperties/maxResultSet

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400 con il dettaglio "Expected number, received null at asyncExchangeProperties.maxResultSet". Il campo può essere omesso secondo l'inferenza della suite, ma non ammette un valore null esplicito. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::updateDraftDescriptorTemplateInstance su POST /templates/eservices/{eServiceId}/descriptors/{descriptorId}. Sostituire esclusivamente /asyncExchangeProperties/maxResultSet con un null JSON esplicito, mantenendo presenti e validi gli altri campi del payload. Confrontare lo status atteso con la risposta restituita dal BFF e leggere il codice e il dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11720

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /asyncExchangeProperties/maxResultSet
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"cbbdb4b7-3b82-4512-a1b4-ca341bd96698","errors":[{"code":"008-9999","detail":"Validation error: Expected number, received null at \"asyncExchangeProperties.maxResultSet\""}]}
- payload: {"audience":["QA"],"dailyCallsPerConsumer":100,"dailyCallsTotal":1000,"agreementApprovalPolicy":"AUTOMATIC","attributes":{"certified":[],"declared":[],"verified":[]},"asyncExchangeProperties":{"responseTime":3129,"resourceAvailableTime":4534,"maxResultSet":null}}
- pathParams: {"descriptorId":"ebba2ef0-cfd2-4936-aa2a-87c5ea2d2e2e","eServiceId":"f72d9d12-6e42-4c26-ad4f-1be2444c61b2"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 73. BffEServiceContractTest::updateDraftDescriptorTemplateInstance::[payload] REPLACED_WITH_BLANK_STRING @ /audience/0

**RESULT**

Il BFF accetta audience con un elemento composto da soli spazi e restituisce HTTP 200. Il test si aspetta HTTP 400, il contratto non chiarisce se audience debba rifiutare stringhe vuote o contenenti solo spazi. Il difetto di prodotto è tracciato in PIN-11721.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffEServiceContractTest::updateDraftDescriptorTemplateInstance. Sostituire esclusivamente /audience/0 con una stringa composta da tre spazi, mantenendo presenti e validi gli altri campi del payload. Confrontare lo status atteso con la risposta restituita dal BFF e verificare il valore audience accettato.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11721

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /audience/0
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"f72d9d12-6e42-4c26-ad4f-1be2444c61b2"}
- payload: {"audience":["   "],"dailyCallsPerConsumer":100,"dailyCallsTotal":1000,"agreementApprovalPolicy":"AUTOMATIC","attributes":{"certified":[],"declared":[],"verified":[]},"asyncExchangeProperties":{"responseTime":4504,"resourceAvailableTime":3019,"maxResultSet":8056}}
- pathParams: {"descriptorId":"ebba2ef0-cfd2-4936-aa2a-87c5ea2d2e2e","eServiceId":"f72d9d12-6e42-4c26-ad4f-1be2444c61b2"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 74. BffEServiceContractTest::updateEServiceById::[payload] REPLACED_WITH_NULL @ /isSignalHubEnabled

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /isSignalHubEnabled. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::updateEServiceById su PUT /eservices/{eServiceId}. Inviare un null JSON esplicito in /isSignalHubEnabled, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /isSignalHubEnabled
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"4e675922-a140-41dc-b7b3-9cfd219dc269","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"isSignalHubEnabled\""}]}
- payload: {"name":"eservice-dLBeCaAh4Lz134e","description":"description-A9QIM7wH894Bpn4mYjNe","technology":"REST","mode":"DELIVER","isSignalHubEnabled":null,"isConsumerDelegable":true,"isClientAccessDelegable":true,"personalData":false,"asyncExchange":false}
- pathParams: {"eServiceId":"d883c9e3-4a89-4f91-a45f-b5b7deed4319"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 75. BffEServiceContractTest::updateEServiceById::[payload] REPLACED_WITH_NULL @ /isConsumerDelegable

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /isConsumerDelegable. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::updateEServiceById su PUT /eservices/{eServiceId}. Inviare un null JSON esplicito in /isConsumerDelegable, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /isConsumerDelegable
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"3950abaf-f9b5-49cc-9aa4-88822b939e1e","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"isConsumerDelegable\""}]}
- payload: {"name":"eservice-nyry6ZJ9sqsvabH","description":"description-mhOlARtRfrtCo2U06oFi","technology":"REST","mode":"DELIVER","isSignalHubEnabled":false,"isConsumerDelegable":null,"isClientAccessDelegable":true,"personalData":false,"asyncExchange":false}
- pathParams: {"eServiceId":"1a342eb0-377d-4115-8a18-0a0e3ed9f0de"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 76. BffEServiceContractTest::updateEServiceById::[payload] REPLACED_WITH_NULL @ /isClientAccessDelegable

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /isClientAccessDelegable. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::updateEServiceById su PUT /eservices/{eServiceId}. Inviare un null JSON esplicito in /isClientAccessDelegable, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /isClientAccessDelegable
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"c789947e-c4f7-4aaf-af7e-13af9200e3d2","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"isClientAccessDelegable\""}]}
- payload: {"name":"eservice-oRecJpEFhQhQZ6t","description":"description-bQw0DVciiNASP39KlVe7","technology":"REST","mode":"DELIVER","isSignalHubEnabled":false,"isConsumerDelegable":true,"isClientAccessDelegable":null,"personalData":false,"asyncExchange":false}
- pathParams: {"eServiceId":"a8a738f4-cd77-49ea-adcc-6ea924103280"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 77. BffEServiceContractTest::updateEServiceById::[payload] REPLACED_WITH_NULL @ /personalData

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /personalData. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::updateEServiceById su PUT /eservices/{eServiceId}. Inviare un null JSON esplicito in /personalData, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /personalData
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"4cba01e9-46fd-4406-a1f7-ee719a2a3f8e","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"personalData\""}]}
- payload: {"name":"eservice-g0Ucby6kIkzu229","description":"description-BKKdp9jfyj025cM0x63x","technology":"REST","mode":"DELIVER","isSignalHubEnabled":false,"isConsumerDelegable":true,"isClientAccessDelegable":true,"personalData":null,"asyncExchange":false}
- pathParams: {"eServiceId":"a8e3c036-19ec-4de0-990f-ec83acd678c1"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 78. BffEServiceContractTest::updateEServiceById::[payload] REPLACED_WITH_NULL @ /asyncExchange

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /asyncExchange. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffEServiceContractTest::updateEServiceById su PUT /eservices/{eServiceId}. Inviare un null JSON esplicito in /asyncExchange, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /asyncExchange
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"42888841-8bb6-4f3c-9b3c-a16a8f46b6c8","errors":[{"code":"008-9999","detail":"Validation error: Expected boolean, received null at \"asyncExchange\""}]}
- payload: {"name":"eservice-nEn1Dmr0Chyb3XP","description":"description-E6vxS7bxuz2QSFTjyfqI","technology":"REST","mode":"DELIVER","isSignalHubEnabled":false,"isConsumerDelegable":true,"isClientAccessDelegable":true,"personalData":false,"asyncExchange":null}
- pathParams: {"eServiceId":"56969a07-fdbd-4747-aff9-74c3b1e2f14a"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 79. BffPurposeContractTest::updatePurpose::[payload] REPLACED_WITH_NULL @ /riskAnalysisForm

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /riskAnalysisForm. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeContractTest::updatePurpose su POST /purposes/{purposeId}. Inviare un null JSON esplicito in /riskAnalysisForm, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /riskAnalysisForm
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"646985a7-94ec-4781-80a7-b51646238303","errors":[{"code":"008-9999","detail":"Validation error: Expected object, received null at \"riskAnalysisForm\""}]}
- payload: {"title":"purpose-IotblmTShIOhVd0","description":"description-sZL548PgJqzSZLE","isFreeOfCharge":true,"freeOfChargeReason":"reason-XmvfB0t2bnSbQxP","riskAnalysisForm":null,"dailyCalls":1}
- pathParams: {"purposeId":"0229077f-be99-4104-b3a7-ea76a0bb1923"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 80. BffPurposeContractTest::updatePurpose::[payload] REPLACED_WITH_NULL @ /freeOfChargeReason

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /freeOfChargeReason. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeContractTest::updatePurpose su POST /purposes/{purposeId}. Inviare un null JSON esplicito in /freeOfChargeReason, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /freeOfChargeReason
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"156d270f-16cd-45df-b127-8a33e8cdaa8f","errors":[{"code":"008-9999","detail":"Validation error: Expected string, received null at \"freeOfChargeReason\""}]}
- payload: {"title":"purpose-egESVXeRFk8Q3St","description":"description-sKSNfVRE0u9vnWB","isFreeOfCharge":true,"freeOfChargeReason":null,"riskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":["prova prova prova"],"isRequestOnBehalfOfThirdParties":["NO"],"purpose":["INSTITUTIONAL"],"usesPersonalData":["NO"],"usesThirdPartyPersonalData":["NO"]}},"dailyCalls":1}
- pathParams: {"purposeId":"fc2d9eb4-1013-4aa7-b3c6-c1bc4f0b21a6"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 81. BffPurposeContractTest::updatePurpose::[payload] REMOVED @ /riskAnalysisForm/answers/institutionalPurpose

**RESULT**

Il salvataggio della bozza restituisce HTTP 200, compatibile con lo schema della mappa answers e con l'assenza di minItems negli array. L'attivazione viene bloccata con HTTP 400 e codice 004-0014 per risposta mancante o vuota. La validazione funzionale interviene all'attivazione. Il KO deriva dal 400 atteso dalla suite durante l'aggiornamento e richiede un'attesa di 200 per il salvataggio. Il difetto di suite è in corso di analisi sulla codebase.

**PROCEDURE**

Eseguire REMOVED su /riskAnalysisForm/answers/institutionalPurpose in una finalità in bozza con questionario inizialmente completo. Rileggere la finalità per verificare la risposta rimossa o l'array svuotato. Tentare l'attivazione mantenendo valide le altre precondizioni e leggere il motivo del rifiuto.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19652

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /riskAnalysisForm/answers/institutionalPurpose
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"purposeId":"51ff38dc-5555-4b74-a045-edc56aa9e5a8","versionId":"9882fad7-052d-44ec-b153-9b311460a749"}
- payload: {"title":"purpose-4gUVtnH3HmO4Ex3","description":"description-ai9dozxRgv8ewnH","isFreeOfCharge":true,"freeOfChargeReason":"reason-U6yd1TdR3Dfg872","riskAnalysisForm":{"version":"3.2","answers":{"isRequestOnBehalfOfThirdParties":["NO"],"purpose":["INSTITUTIONAL"],"usesPersonalData":["NO"],"usesThirdPartyPersonalData":["NO"]}},"dailyCalls":1}
- pathParams: {"purposeId":"51ff38dc-5555-4b74-a045-edc56aa9e5a8"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 82. BffPurposeContractTest::updatePurpose::[payload] REPLACED_WITH_LONG_STRING @ /freeOfChargeReason

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. L'operazione accetta /freeOfChargeReason di 5.000 caratteri. Il campo non dispone di un limite massimo nello schema fornito. Il difetto di prodotto consiste nella mancata limitazione della lunghezza; occorre definire il limite funzionale e applicarlo nel contratto e nella validazione. Il caso è tracciato in PIN-11449.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_LONG_STRING di BffPurposeContractTest::updatePurpose su POST /purposes/{purposeId}. Sostituire /freeOfChargeReason con una stringa di 5.000 caratteri, mantenendo validi gli altri dati. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11449

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_LONG_STRING
- targetPath: /freeOfChargeReason
- mutationKind: REPLACE
- mutationValue: AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"purposeId":"5e5fc809-eb42-4b23-9875-3d81d86ed236","versionId":"1fca5439-5942-48c0-8573-ee0795d1a392"}
- payload: {"title":"purpose-hVfIFMM2EWTjXWR","description":"description-8urevoQLXgepX6r","isFreeOfCharge":true,"freeOfChargeReason":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA","riskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":["prova prova prova"],"isRequestOnBehalfOfThirdParties":["NO"],"purpose":["INSTITUTIONAL"],"usesPersonalData":["NO"],"usesThirdPartyPersonalData":["NO"]}},"dailyCalls":1}
- pathParams: {"purposeId":"5e5fc809-eb42-4b23-9875-3d81d86ed236"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 83. BffPurposeContractTest::updatePurpose::[payload] REPLACED_WITH_BLANK_STRING @ /riskAnalysisForm/answers/institutionalPurpose/0

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. Il valore di soli spazi in /riskAnalysisForm/answers/institutionalPurpose/0 viene accettato, ma non fornisce il contenuto richiesto dalla domanda o dalla motivazione di gratuità. Il difetto di prodotto è tracciato in PIN-11356.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffPurposeContractTest::updatePurpose su POST /purposes/{purposeId}. Sostituire /riskAnalysisForm/answers/institutionalPurpose/0 con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11356

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /riskAnalysisForm/answers/institutionalPurpose/0
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"purposeId":"e627c07f-fa81-49fc-b7e7-14821bee7c71","versionId":"273db48d-cda1-495c-9497-a6594904c5e3"}
- payload: {"title":"purpose-FrFVRBbeDFOPROg","description":"description-ID6c8DrXJcvIyXE","isFreeOfCharge":true,"freeOfChargeReason":"reason-PXgCf5Phm61eDsn","riskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":["   "],"isRequestOnBehalfOfThirdParties":["NO"],"purpose":["INSTITUTIONAL"],"usesPersonalData":["NO"],"usesThirdPartyPersonalData":["NO"]}},"dailyCalls":1}
- pathParams: {"purposeId":"e627c07f-fa81-49fc-b7e7-14821bee7c71"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 84. BffPurposeTemplateContractTest::updatePurposeTemplate::[payload] REPLACED_WITH_NULL @ /purposeRiskAnalysisForm

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /purposeRiskAnalysisForm. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeTemplateContractTest::updatePurposeTemplate su PUT /purposeTemplates/{purposeTemplateId}. Inviare un null JSON esplicito in /purposeRiskAnalysisForm, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /purposeRiskAnalysisForm
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"54516d38-bdab-4553-bf90-61108d8f2918","errors":[{"code":"008-9999","detail":"Validation error: Expected object, received null at \"purposeRiskAnalysisForm\""}]}
- payload: {"targetDescription":"target-description-jp0MSNw95vpTdZBngkCV","targetTenantKind":"PA","purposeTitle":"purpose-template-NjSeokep9IDn07S","purposeDescription":"purpose-description-y3S0OTnwCNtdEWFtibzX","purposeRiskAnalysisForm":null,"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-PQDfCskXJ3hyuQ70Qf6N","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: {"purposeTemplateId":"6c3da5a1-be82-48a0-b95c-bae77818dd95"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 85. BffPurposeTemplateContractTest::updatePurposeTemplate::[payload] REMOVED @ /purposeRiskAnalysisForm/answers/institutionalPurpose/annotation

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. annotation è una proprietà facoltativa della risposta nel questionario. La suite non risolve correttamente lo schema del valore all'interno della mappa e applica POLICY_UNKNOWN, imponendo 400. Il salvataggio è compatibile con il contratto. Occorre correggere la risoluzione dello schema e l'aspettativa del test.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::updatePurposeTemplate su PUT /purposeTemplates/{purposeTemplateId}. Rimuovere esclusivamente /purposeRiskAnalysisForm/answers/institutionalPurpose/annotation dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18966

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeRiskAnalysisForm/answers/institutionalPurpose/annotation
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"13414e86-2770-48a1-a994-6eae37056945","targetDescription":"target-description-v2ugiAn7NGGpK566gqdF","targetTenantKind":"PA","creatorId":"e79a24cd-8edc-441e-ae8d-e87c3aea0059","state":"DRAFT","createdAt":"2026-12-10T09:12:30.188Z","updatedAt":"2026-12-10T09:12:32.587Z","purposeTitle":"purpose-template-3B56Jx3ywkmu3gs","purposeDescription":"purpose-description-J7yG8ZOPKLqiwkYEAi9G","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"id":"29f28194-9dc0-47d8-bc97-58dc5c568a2e","values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"id":"9c19c2da-556a-4ce8-99f3-aff1cfe4f870","values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"id":"48521d0a-1cbc-4d65-8c73-51ee543327b8","values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"id":"77d3b2fe-6740-45c9-b9d4-6e8a2c4fc639","values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"id":"754c16df-48f2-47fc-8f9b-183bcdd5e767","values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-DGrc60QL1FJ1Z444zgX5","purposeDailyCalls":1,"handlesPersonalData":false}
- payload: {"targetDescription":"target-description-v2ugiAn7NGGpK566gqdF","targetTenantKind":"PA","purposeTitle":"purpose-template-3B56Jx3ywkmu3gs","purposeDescription":"purpose-description-J7yG8ZOPKLqiwkYEAi9G","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-DGrc60QL1FJ1Z444zgX5","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: {"purposeTemplateId":"13414e86-2770-48a1-a994-6eae37056945"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 86. BffPurposeTemplateContractTest::updatePurposeTemplate::[payload] REMOVED @ /purposeRiskAnalysisForm/answers/isRequestOnBehalfOfThirdParties/annotation

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. annotation è una proprietà facoltativa della risposta nel questionario. La suite non risolve correttamente lo schema del valore all'interno della mappa e applica POLICY_UNKNOWN, imponendo 400. Il salvataggio è compatibile con il contratto. Occorre correggere la risoluzione dello schema e l'aspettativa del test.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::updatePurposeTemplate su PUT /purposeTemplates/{purposeTemplateId}. Rimuovere esclusivamente /purposeRiskAnalysisForm/answers/isRequestOnBehalfOfThirdParties/annotation dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18966

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeRiskAnalysisForm/answers/isRequestOnBehalfOfThirdParties/annotation
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"cfd699a9-5acc-4152-85e7-485ab0257f2f","targetDescription":"target-description-53SF9MJ0xWHm4mDusagM","targetTenantKind":"PA","creatorId":"e79a24cd-8edc-441e-ae8d-e87c3aea0059","state":"DRAFT","createdAt":"2026-12-10T09:13:20.406Z","updatedAt":"2026-12-10T09:13:22.788Z","purposeTitle":"purpose-template-zEI8Hn2kklMjufS","purposeDescription":"purpose-description-YlTVPlanuaut79jsFwaU","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"id":"778f6bd7-8494-42ed-855f-c5659b9c8fec","values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"id":"260ee13b-2166-4926-8344-da6531f6d170","values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"id":"00163afe-007c-42b8-a0f4-1a4d9b30add4","values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"id":"f6b1bfb7-12e1-4b65-8ed6-658b6c36f417","values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"id":"b9af18e1-1277-43cb-bab4-ed35b9346e30","values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-0QvVMOEcV7fZsOo8fvJn","purposeDailyCalls":1,"handlesPersonalData":false}
- payload: {"targetDescription":"target-description-53SF9MJ0xWHm4mDusagM","targetTenantKind":"PA","purposeTitle":"purpose-template-zEI8Hn2kklMjufS","purposeDescription":"purpose-description-YlTVPlanuaut79jsFwaU","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-0QvVMOEcV7fZsOo8fvJn","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: {"purposeTemplateId":"cfd699a9-5acc-4152-85e7-485ab0257f2f"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 87. BffPurposeTemplateContractTest::updatePurposeTemplate::[payload] REMOVED @ /purposeRiskAnalysisForm/answers/purpose/annotation

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. annotation è una proprietà facoltativa della risposta nel questionario. La suite non risolve correttamente lo schema del valore all'interno della mappa e applica POLICY_UNKNOWN, imponendo 400. Il salvataggio è compatibile con il contratto. Occorre correggere la risoluzione dello schema e l'aspettativa del test.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::updatePurposeTemplate su PUT /purposeTemplates/{purposeTemplateId}. Rimuovere esclusivamente /purposeRiskAnalysisForm/answers/purpose/annotation dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18966

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeRiskAnalysisForm/answers/purpose/annotation
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"74f431a2-cfe5-4b17-a94f-31c0f8452fe0","targetDescription":"target-description-pwmplPZLtvXcatqYIOq6","targetTenantKind":"PA","creatorId":"e79a24cd-8edc-441e-ae8d-e87c3aea0059","state":"DRAFT","createdAt":"2026-12-10T09:14:06.183Z","updatedAt":"2026-12-10T09:14:08.590Z","purposeTitle":"purpose-template-bU6RTSjQZHA3UZp","purposeDescription":"purpose-description-NYDScy9fWVda7PWPUQS0","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"id":"78130021-719d-4678-9fe4-987aa4bd5189","values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"id":"7dcdcbbc-2bec-435d-b171-a22db81a77a2","values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"id":"07e6c345-a2aa-422e-aa23-fef9f4f66df0","values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"id":"ba13b174-2a2b-4baa-9bba-51c34f76a7d7","values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"id":"d175546a-80ba-42f9-ba4f-b7ce823b9fb6","values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-wFh1OfTlioSgtLhPO43O","purposeDailyCalls":1,"handlesPersonalData":false}
- payload: {"targetDescription":"target-description-pwmplPZLtvXcatqYIOq6","targetTenantKind":"PA","purposeTitle":"purpose-template-bU6RTSjQZHA3UZp","purposeDescription":"purpose-description-NYDScy9fWVda7PWPUQS0","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-wFh1OfTlioSgtLhPO43O","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: {"purposeTemplateId":"74f431a2-cfe5-4b17-a94f-31c0f8452fe0"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 88. BffPurposeTemplateContractTest::updatePurposeTemplate::[payload] REMOVED @ /purposeRiskAnalysisForm/answers/usesPersonalData/annotation

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. annotation è una proprietà facoltativa della risposta nel questionario. La suite non risolve correttamente lo schema del valore all'interno della mappa e applica POLICY_UNKNOWN, imponendo 400. Il salvataggio è compatibile con il contratto. Occorre correggere la risoluzione dello schema e l'aspettativa del test.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::updatePurposeTemplate su PUT /purposeTemplates/{purposeTemplateId}. Rimuovere esclusivamente /purposeRiskAnalysisForm/answers/usesPersonalData/annotation dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18966

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeRiskAnalysisForm/answers/usesPersonalData/annotation
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"7646a99d-1963-4ffe-85b3-377036846bdb","targetDescription":"target-description-DCbAo9qnIqPY8oM9PMFY","targetTenantKind":"PA","creatorId":"e79a24cd-8edc-441e-ae8d-e87c3aea0059","state":"DRAFT","createdAt":"2026-12-10T09:14:46.309Z","updatedAt":"2026-12-10T09:14:48.708Z","purposeTitle":"purpose-template-d5ztRG0NrP53abi","purposeDescription":"purpose-description-PXxzWPTptTzPBTbsywPR","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"id":"8eccd92d-5153-4c80-a989-4aa60a8256e1","values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"id":"68058b98-2c36-489c-ad4b-fef5b0b98ba4","values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"id":"8cc5c555-cf78-4ef7-8e29-d1b10e85ce7d","values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"id":"c80a76ba-792e-4e51-bf45-4de13474ec00","values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"id":"ee9f8ccf-32a9-41ad-93d7-226372cc359a","values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-9vcxz6GJmdQ8YI3cfT58","purposeDailyCalls":1,"handlesPersonalData":false}
- payload: {"targetDescription":"target-description-DCbAo9qnIqPY8oM9PMFY","targetTenantKind":"PA","purposeTitle":"purpose-template-d5ztRG0NrP53abi","purposeDescription":"purpose-description-PXxzWPTptTzPBTbsywPR","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-9vcxz6GJmdQ8YI3cfT58","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: {"purposeTemplateId":"7646a99d-1963-4ffe-85b3-377036846bdb"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 89. BffPurposeTemplateContractTest::updatePurposeTemplate::[payload] REMOVED @ /purposeRiskAnalysisForm/answers/usesThirdPartyPersonalData/annotation

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. annotation è una proprietà facoltativa della risposta nel questionario. La suite non risolve correttamente lo schema del valore all'interno della mappa e applica POLICY_UNKNOWN, imponendo 400. Il salvataggio è compatibile con il contratto. Occorre correggere la risoluzione dello schema e l'aspettativa del test.

**PROCEDURE**

Eseguire il solo scenario REMOVED di BffPurposeTemplateContractTest::updatePurposeTemplate su PUT /purposeTemplates/{purposeTemplateId}. Rimuovere esclusivamente /purposeRiskAnalysisForm/answers/usesThirdPartyPersonalData/annotation dal payload di partenza. Se il percorso identifica un elemento, verificare il contenuto del contenitore dopo la rimozione. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-18966

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REMOVED
- targetPath: /purposeRiskAnalysisForm/answers/usesThirdPartyPersonalData/annotation
- mutationKind: REMOVE
- mutationValue: null
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"370dc22d-b689-485e-a1db-0c2e79df09e6","targetDescription":"target-description-u8qGZTKhvkt1UgTiCn8U","targetTenantKind":"PA","creatorId":"e79a24cd-8edc-441e-ae8d-e87c3aea0059","state":"DRAFT","createdAt":"2026-12-10T09:15:26.722Z","updatedAt":"2026-12-10T09:15:27.668Z","purposeTitle":"purpose-template-mexeXaciUGPFaHc","purposeDescription":"purpose-description-C6iwxz7sc66mQzvtedo3","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"id":"a7980048-d4f1-46a1-8013-6a70904422d6","values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"id":"a995f6d5-607e-4d42-82c5-28597dba750e","values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"id":"f4f00355-6d87-45ae-a62f-4274f328f41d","values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"id":"57581da7-6d54-4151-93f2-ff6c09bcb445","values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"id":"9cea426c-7ccd-4f86-8e4f-c626766dc4b1","values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-7LdZdL77mWLrZgGatYE8","purposeDailyCalls":1,"handlesPersonalData":false}
- payload: {"targetDescription":"target-description-u8qGZTKhvkt1UgTiCn8U","targetTenantKind":"PA","purposeTitle":"purpose-template-mexeXaciUGPFaHc","purposeDescription":"purpose-description-C6iwxz7sc66mQzvtedo3","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-7LdZdL77mWLrZgGatYE8","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: {"purposeTemplateId":"370dc22d-b689-485e-a1db-0c2e79df09e6"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 90. BffPurposeTemplateContractTest::updatePurposeTemplate::[payload] REPLACED_WITH_NULL @ /purposeFreeOfChargeReason

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /purposeFreeOfChargeReason. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeTemplateContractTest::updatePurposeTemplate su PUT /purposeTemplates/{purposeTemplateId}. Inviare un null JSON esplicito in /purposeFreeOfChargeReason, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /purposeFreeOfChargeReason
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"5dd905cc-2239-49cb-b540-493a6bfdbae8","errors":[{"code":"008-9999","detail":"Validation error: Expected string, received null at \"purposeFreeOfChargeReason\""}]}
- payload: {"targetDescription":"target-description-H5FHwz7m8mIZA85HYIXh","targetTenantKind":"PA","purposeTitle":"purpose-template-lhIZRxcyPsPNln2","purposeDescription":"purpose-description-RP0YTGG4NMpg5YEU3tB5","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":null,"purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: {"purposeTemplateId":"2df7c2d5-f8f5-46be-be14-c03a11eb2260"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 91. BffPurposeTemplateContractTest::updatePurposeTemplate::[payload] REPLACED_WITH_NULL @ /purposeDailyCalls

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /purposeDailyCalls. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeTemplateContractTest::updatePurposeTemplate su PUT /purposeTemplates/{purposeTemplateId}. Inviare un null JSON esplicito in /purposeDailyCalls, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /purposeDailyCalls
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"3f4a47b3-cddf-409d-b6c8-9e7edfcd19bc","errors":[{"code":"008-9999","detail":"Validation error: Expected number, received null at \"purposeDailyCalls\""}]}
- payload: {"targetDescription":"target-description-My1qTpdSBaNbwC0QVMhz","targetTenantKind":"PA","purposeTitle":"purpose-template-6zknv4CJbOTxILY","purposeDescription":"purpose-description-2QPYx5ymgHRq36lXhv58","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-fekuXI57kdvrS5O3YyeD","purposeDailyCalls":null,"handlesPersonalData":false}
- pathParams: {"purposeTemplateId":"de2f91b2-849b-4ab6-9fad-5db7a9f01319"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 92. BffPurposeTemplateContractTest::updatePurposeTemplate::[payload] REPLACED_WITH_BLANK_STRING @ /purposeRiskAnalysisForm/answers/institutionalPurpose/suggestedValues/0

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. Il template accetta e restituisce un valore suggerito composto da soli spazi. Il vincolo di lunghezza minima è soddisfatto, ma il suggerimento resta privo di contenuto visibile. Occorre rifiutare il valore con HTTP 400. Il difetto di prodotto è tracciato in PIN-11606.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_BLANK_STRING di BffPurposeTemplateContractTest::updatePurposeTemplate su PUT /purposeTemplates/{purposeTemplateId}. Sostituire /purposeRiskAnalysisForm/answers/institutionalPurpose/suggestedValues/0 con tre spazi e controllare che il valore venga trasmesso senza normalizzazioni. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11606

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_BLANK_STRING
- targetPath: /purposeRiskAnalysisForm/answers/institutionalPurpose/suggestedValues/0
- mutationKind: REPLACE
- mutationValue:    
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"50cd0ab2-a5db-44f8-800a-06299aeeb046","targetDescription":"target-description-4NSzyWEe7VMDke9E2u1F","targetTenantKind":"PA","creatorId":"e79a24cd-8edc-441e-ae8d-e87c3aea0059","state":"DRAFT","createdAt":"2026-12-10T09:17:08.848Z","updatedAt":"2026-12-10T09:17:11.252Z","purposeTitle":"purpose-template-sMKqfPIX44KVN7m","purposeDescription":"purpose-description-oABAj0IMgoA4OXrszLmX","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"id":"76aede99-c2fc-43f5-9e75-9fcf631ec1df","values":[],"editable":false,"suggestedValues":["   "]},"isRequestOnBehalfOfThirdParties":{"id":"722ba8b8-35e3-4b9c-8f9f-8109a75abd66","values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"id":"ddf6ba29-d196-4e29-a8fe-b349f4a08c1b","values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"id":"83287a14-aa67-4f3c-908d-5b82dcb5ebfc","values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"id":"10b2e8f4-b9aa-4a67-b7eb-29f670c2b852","values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-HWqktg0Siggc0Ex8DwWV","purposeDailyCalls":1,"handlesPersonalData":false}
- payload: {"targetDescription":"target-description-4NSzyWEe7VMDke9E2u1F","targetTenantKind":"PA","purposeTitle":"purpose-template-sMKqfPIX44KVN7m","purposeDescription":"purpose-description-oABAj0IMgoA4OXrszLmX","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["   "]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"free-of-charge-reason-HWqktg0Siggc0Ex8DwWV","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: {"purposeTemplateId":"50cd0ab2-a5db-44f8-800a-06299aeeb046"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 93. BffPurposeTemplateContractTest::updatePurposeTemplate::[payload] REPLACED_WITH_LONG_STRING @ /purposeFreeOfChargeReason

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. L'operazione accetta /purposeFreeOfChargeReason di 5.000 caratteri. Il campo non dispone di un limite massimo nello schema fornito. Il difetto di prodotto consiste nella mancata limitazione della lunghezza; occorre definire il limite funzionale e applicarlo nel contratto e nella validazione. Il caso è tracciato in PIN-11450.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_LONG_STRING di BffPurposeTemplateContractTest::updatePurposeTemplate su PUT /purposeTemplates/{purposeTemplateId}. Sostituire /purposeFreeOfChargeReason con una stringa di 5.000 caratteri, mantenendo validi gli altri dati. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11450

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_LONG_STRING
- targetPath: /purposeFreeOfChargeReason
- mutationKind: REPLACE
- mutationValue: AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"id":"568edf4d-471e-4ecf-83c2-c95e23dacc80","targetDescription":"target-description-VeScjEkufxuzpTrcK4KE","targetTenantKind":"PA","creatorId":"e79a24cd-8edc-441e-ae8d-e87c3aea0059","state":"DRAFT","createdAt":"2026-12-10T09:18:15.239Z","updatedAt":"2026-12-10T09:18:17.882Z","purposeTitle":"purpose-template-MZqeQ0vYCUSu6FP","purposeDescription":"purpose-description-o30nsJWqRYSiLFm9X7VC","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"id":"9f96a55a-f320-4eb5-8ddd-cc60b0817c90","values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"id":"c5cf25b3-67a5-4253-8fe8-a3b9e03da6f9","values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"id":"838c41fd-b66b-4ab6-81d4-02864d5c3616","values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"id":"28a62163-9ce7-44a1-88e6-79731bebd724","values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"id":"8f237677-61f3-4c35-bb09-ae50a578c8ff","values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA","purposeDailyCalls":1,"handlesPersonalData":false}
- payload: {"targetDescription":"target-description-VeScjEkufxuzpTrcK4KE","targetTenantKind":"PA","purposeTitle":"purpose-template-MZqeQ0vYCUSu6FP","purposeDescription":"purpose-description-o30nsJWqRYSiLFm9X7VC","purposeRiskAnalysisForm":{"version":"3.2","answers":{"institutionalPurpose":{"values":[],"editable":false,"suggestedValues":["prova prova prova"]},"isRequestOnBehalfOfThirdParties":{"values":["NO"],"editable":false,"suggestedValues":[]},"purpose":{"values":["INSTITUTIONAL"],"editable":false,"suggestedValues":[]},"usesPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]},"usesThirdPartyPersonalData":{"values":["NO"],"editable":false,"suggestedValues":[]}}},"purposeIsFreeOfCharge":true,"purposeFreeOfChargeReason":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA","purposeDailyCalls":1,"handlesPersonalData":false}
- pathParams: {"purposeTemplateId":"568edf4d-471e-4ecf-83c2-c95e23dacc80"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool.helpJoin(ForkJoinPool.java:1883)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:440)
	at java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 11 more

````


---

### 94. BffPurposeContractTest::updateReversePurpose::[payload] REPLACED_WITH_NULL @ /freeOfChargeReason

**RESULT**

La suite attende HTTP 200; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /freeOfChargeReason. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di BffPurposeContractTest::updateReversePurpose su POST /reverse/purposes/{purposeId}. Inviare un null JSON esplicito in /freeOfChargeReason, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /freeOfChargeReason
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"99bb7ab5-0526-4122-9f49-a6e9e87d85de","errors":[{"code":"008-9999","detail":"Validation error: Expected string, received null at \"freeOfChargeReason\""}]}
- payload: {"title":"purpose-QQOVxXB75aEYyRQ","description":"description-PeWboQYtSeCJps1","isFreeOfCharge":true,"freeOfChargeReason":null,"dailyCalls":1}
- pathParams: {"purposeId":"6e228dec-7de7-458f-8757-d1c70a32f5b7"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <200> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 7 more

````


---

### 95. BffPurposeContractTest::updateReversePurpose::[payload] REPLACED_WITH_LONG_STRING @ /freeOfChargeReason

**RESULT**

La suite attende HTTP 400; il BFF restituisce HTTP 200. L'operazione accetta /freeOfChargeReason di 5.000 caratteri. Il campo non dispone di un limite massimo nello schema fornito. Il difetto di prodotto consiste nella mancata limitazione della lunghezza; occorre definire il limite funzionale e applicarlo nel contratto e nella validazione. Il caso è tracciato in PIN-11451.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_LONG_STRING di BffPurposeContractTest::updateReversePurpose su POST /reverse/purposes/{purposeId}. Sostituire /freeOfChargeReason con una stringa di 5.000 caratteri, mantenendo validi gli altri dati. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore. Verificare che la risorsa di partenza sia nello stato richiesto dall'operazione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11451

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_LONG_STRING
- targetPath: /freeOfChargeReason
- mutationKind: REPLACE
- mutationValue: AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 200
- responseBody: {"purposeId":"c8f70b26-7420-4a66-8249-204a11ec3897","versionId":"961af276-439d-4a5a-8506-2980324a7d5e"}
- payload: {"title":"purpose-ONBUFJobqJSn2nT","description":"description-2pduc7Dd0ApWu30","isFreeOfCharge":true,"freeOfChargeReason":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA","dailyCalls":1}
- pathParams: {"purposeId":"c8f70b26-7420-4a66-8249-204a11ec3897"}
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <400> but was <200>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$2(DefaultHttpContractPolicy.java:94)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 96. M2Mv3AgreementContractTest::createAgreement::[payload] REPLACED_WITH_NULL @ /delegationId

**RESULT**

La suite attende HTTP 201; il BFF restituisce HTTP 400. La risposta rifiuta il null esplicito in /delegationId. La proprietà può essere omessa, ma lo schema non ammette il tipo null. La suite deduce invece INFERRED_VALID dall'opzionalità del modello. Il difetto riguarda l'inferenza dell'aspettativa e richiede di distinguere omissione e null esplicito.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NULL di M2Mv3AgreementContractTest::createAgreement su POST /agreements. Inviare un null JSON esplicito in /delegationId, mantenendo presenti e validi gli altri campi. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19649

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NULL
- targetPath: /delegationId
- mutationKind: REPLACE
- mutationValue: null
- expectationOrigin: INFERRED_VALID
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Bad request","status":400,"detail":"Incorrect value for body","correlationId":"645997a0-9565-45df-a247-42426cd0f3f4","errors":[{"code":"017-9999","detail":"Validation error: Expected string, received null at \"delegationId\""}]}
- payload: {"eserviceId":"80d2c412-532e-4468-9439-1cadc58462bd","descriptorId":"30ada0b1-8be3-4f88-94ac-e36797cd6b87","delegationId":null}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <201> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 97. M2Mv3AgreementContractTest::createAgreement::[payload] REPLACED_WITH_NIL_UUID @ /eserviceId

**RESULT**

La suite attende HTTP 404; il BFF restituisce HTTP 400. Il dettaglio segnala un e-service inesistente. Il caso richiede la gestione della risorsa assente con HTTP 404 ed è tracciato in PIN-11351.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NIL_UUID di M2Mv3AgreementContractTest::createAgreement su POST /agreements. Sostituire /eserviceId con l'UUID nil e mantenere validi gli altri riferimenti. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11351

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NIL_UUID
- targetPath: /eserviceId
- mutationKind: REPLACE
- mutationValue: 00000000-0000-0000-0000-000000000000
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"EService not found","status":400,"detail":"EService 00000000-0000-0000-0000-000000000000 not found","correlationId":"c0d846fa-180c-491a-a735-019762d8e142","errors":[{"code":"002-0005","detail":"EService 00000000-0000-0000-0000-000000000000 not found"}]}
- payload: {"eserviceId":"00000000-0000-0000-0000-000000000000","descriptorId":"08f7ae29-1a03-40e6-a932-bcdad73f87de"}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <404> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$1(DefaultHttpContractPolicy.java:89)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 98. M2Mv3AgreementContractTest::createAgreement::[payload] REPLACED_WITH_NIL_UUID @ /delegationId

**RESULT**

La suite attende HTTP 404; il BFF restituisce HTTP 400. Il dettaglio segnala una delega inesistente. Il caso richiede la gestione della risorsa assente con HTTP 404 ed è tracciato in PIN-11350.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NIL_UUID di M2Mv3AgreementContractTest::createAgreement su POST /agreements. Sostituire /delegationId con l'UUID nil e mantenere validi gli altri riferimenti. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11350

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NIL_UUID
- targetPath: /delegationId
- mutationKind: REPLACE
- mutationValue: 00000000-0000-0000-0000-000000000000
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Delegation not found","status":400,"detail":"Delegation 00000000-0000-0000-0000-000000000000 not found","correlationId":"e70dc41e-876e-4cf7-9eb1-0f5601882c44","errors":[{"code":"002-0026","detail":"Delegation 00000000-0000-0000-0000-000000000000 not found"}]}
- payload: {"eserviceId":"4239a6c8-4e6d-4a4c-a963-4a2e904ad439","descriptorId":"b166d39b-b254-4017-a955-5d4f1089c076","delegationId":"00000000-0000-0000-0000-000000000000"}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <404> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$1(DefaultHttpContractPolicy.java:89)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 8 more

````


---

### 99. M2Mv3AgreementContractTest::createAgreement::[payload] REPLACED_WITH_NIL_UUID @ /descriptorId

**RESULT**

La suite attende HTTP 404; il BFF restituisce HTTP 400. Il descriptorId inesistente viene descritto come versione non più recente. Il caso richiede la gestione della risorsa assente con HTTP 404 ed è tracciato in PIN-11352.

**PROCEDURE**

Eseguire il solo scenario REPLACED_WITH_NIL_UUID di M2Mv3AgreementContractTest::createAgreement su POST /agreements. Sostituire /descriptorId con l'UUID nil e mantenere validi gli altri riferimenti. Confrontare lo status atteso con la risposta e leggere codice e dettaglio dell'eventuale errore.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11352

**ERROR LOG**

````text
java.lang.AssertionError: HTTP contract expectation failed
- scope: PAYLOAD
- scenario: REPLACED_WITH_NIL_UUID
- targetPath: /descriptorId
- mutationKind: REPLACE
- mutationValue: 00000000-0000-0000-0000-000000000000
- expectationOrigin: POLICY_UNKNOWN
- responseStatus: 400
- responseBody: {"type":"about:blank","title":"Descriptor provided is not the latest descriptor","status":400,"detail":"Descriptor with descriptorId: 00000000-0000-0000-0000-000000000000 is not the latest descriptor","correlationId":"8dc9d165-49c3-4dcb-bed2-049c69124436","errors":[{"code":"002-0021","detail":"Descriptor with descriptorId: 00000000-0000-0000-0000-000000000000 is not the latest descriptor"}]}
- payload: {"eserviceId":"63f4a9c3-c165-481c-9bde-e1b83b943448","descriptorId":"00000000-0000-0000-0000-000000000000"}
- pathParams: null
	at it.pagopa.infrastructure.contract.http.HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)
	at it.pagopa.infrastructure.contract.http.HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:96)
	at it.pagopa.infrastructure.contract.http.ScenarioExecutable.execute(ScenarioExecutable.java:23)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1182)
	at java.base/java.util.concurrent.ForkJoinPool.scan(ForkJoinPool.java:1655)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:1622)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)
Caused by: java.lang.AssertionError: 1 expectation failed.
Expected status code <404> but was <400>.

	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.validateResponseIfRequired(ResponseSpecificationImpl.groovy:714)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)
	at org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)
	at io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:147)
	at io.restassured.internal.ValidatableResponseOptionsImpl.statusCode(ValidatableResponseOptionsImpl.java:89)
	at it.pagopa.infrastructure.contract.http.DefaultHttpContractPolicy$BuilderImpl.lambda$scenarioStatus$1(DefaultHttpContractPolicy.java:89)
	at it.pagopa.infrastructure.contract.http.HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)
	... 10 more

````


---

### 100. WebEServiceDetailsCatalogPageContractTest::checkCustomThresholdsOnCatalog10::Precondition failed

**RESULT**

KO dovuto alla precondizione del test, non alla chiamata di reject. La creazione della delega riceve sempre 403 (codice 010-0007): il tenant ... non è abilitato a ricevere deleghe.. . Il polling ritenta il 403 per 20 secondi e poi va in timeout, nascondendo l'errore reale.

Una possibile causa del KO è il parallelismo tra scenari che modificano la disponibilità a ricevere deleghe di uno stesso ente condiviso. Una modifica concorrente può alterare la precondizione del test e produrre un falso KO. I log disponibili non identificano la modifica responsabile di questa specifica esecuzione.

**PROCEDURE**

Eseguire in locale lo scenario e se funziona: 1. Aprire il log del test. "Precondition failed" indica che il KO avviene nella preparazione. 2. Seguire la causa annidata, polling UNTIL_SUCCESS scaduto dopo 20 secondi è solo l'effetto finale. 3. Cercare nel log le POST relative alle deleghe e leggere lo status delle risposte: tutte 403. 4. Leggere il body: codice 010-0007, "Tenant ... not allowed to receive delegations...". Annotare i correlationId.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19759

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:32)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:23)
	at it.pagopa.interop.bff.delegation.infrastructure.BffDelegationGateway.createConsumerDelegation(BffDelegationGateway.java:33)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy161.createConsumerDelegation(Unknown Source)
	at it.pagopa.interop.common.delegation.application.DelegationUseCase.createConsumerDelegation(DelegationUseCase.java:33)
	at it.pagopa.interop.common.journey.infrastructure.DelegationJourneyImpl.createConsumerDelegation(DelegationJourneyImpl.java:31)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy177.createConsumerDelegation(Unknown Source)
	at it.pagopa.interop.suite.contract.WebEServiceDetailsCatalogPageContractTest.prepareCustomThresholdsForOtherTenant(WebEServiceDetailsCatalogPageContractTest.java:438)
	at it.pagopa.interop.suite.contract.WebEServiceDetailsCatalogPageContractTest.checkCustomThresholdsOnCatalog10(WebEServiceDetailsCatalogPageContractTest.java:278)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@762001e2> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 23 more

````


---

### 101. WebEServiceDetailsCatalogPageContractTest::checkCustomThresholdsOnCatalog7::Precondition failed

**RESULT**

KO dovuto alla precondizione del test, non alla chiamata di reject. La creazione della delega riceve sempre 403 (codice 010-0007): il tenant ... non è abilitato a ricevere deleghe.. . Il polling ritenta il 403 per 20 secondi e poi va in timeout, nascondendo l'errore reale.

Una possibile causa del KO è il parallelismo tra scenari che modificano la disponibilità a ricevere deleghe di uno stesso ente condiviso. Una modifica concorrente può alterare la precondizione del test e produrre un falso KO. I log disponibili non identificano la modifica responsabile di questa specifica esecuzione.

**PROCEDURE**

Eseguire in locale lo scenario e se funziona: 1. Aprire il log del test. "Precondition failed" indica che il KO avviene nella preparazione. 2. Seguire la causa annidata, polling UNTIL_SUCCESS scaduto dopo 20 secondi è solo l'effetto finale. 3. Cercare nel log le POST relative alle deleghe e leggere lo status delle risposte: tutte 403. 4. Leggere il body: codice 010-0007, "Tenant ... not allowed to receive delegations...". Annotare i correlationId.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19759

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:32)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:23)
	at it.pagopa.interop.bff.delegation.infrastructure.BffDelegationGateway.createConsumerDelegation(BffDelegationGateway.java:33)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy161.createConsumerDelegation(Unknown Source)
	at it.pagopa.interop.common.delegation.application.DelegationUseCase.createConsumerDelegation(DelegationUseCase.java:33)
	at it.pagopa.interop.common.journey.infrastructure.DelegationJourneyImpl.createConsumerDelegation(DelegationJourneyImpl.java:31)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy177.createConsumerDelegation(Unknown Source)
	at it.pagopa.interop.suite.contract.WebEServiceDetailsCatalogPageContractTest.prepareCustomThresholdsForOtherTenant(WebEServiceDetailsCatalogPageContractTest.java:438)
	at it.pagopa.interop.suite.contract.WebEServiceDetailsCatalogPageContractTest.checkCustomThresholdsOnCatalog7(WebEServiceDetailsCatalogPageContractTest.java:212)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@1c370c53> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 23 more

````


---

### 102. WebEServiceDetailsCatalogPageContractTest::checkCustomThresholdsOnCatalog8::Precondition failed

**RESULT**

KO dovuto alla precondizione del test, non alla chiamata di reject. La creazione della delega riceve sempre 403 (codice 010-0007): il tenant ... non è abilitato a ricevere deleghe.. . Il polling ritenta il 403 per 20 secondi e poi va in timeout, nascondendo l'errore reale.

Una possibile causa del KO è il parallelismo tra scenari che modificano la disponibilità a ricevere deleghe di uno stesso ente condiviso. Una modifica concorrente può alterare la precondizione del test e produrre un falso KO. I log disponibili non identificano la modifica responsabile di questa specifica esecuzione.

**PROCEDURE**

Eseguire in locale lo scenario e se funziona: 1. Aprire il log del test. "Precondition failed" indica che il KO avviene nella preparazione. 2. Seguire la causa annidata, polling UNTIL_SUCCESS scaduto dopo 20 secondi è solo l'effetto finale. 3. Cercare nel log le POST relative alle deleghe e leggere lo status delle risposte: tutte 403. 4. Leggere il body: codice 010-0007, "Tenant ... not allowed to receive delegations...". Annotare i correlationId.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19759

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:32)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:23)
	at it.pagopa.interop.bff.delegation.infrastructure.BffDelegationGateway.createConsumerDelegation(BffDelegationGateway.java:33)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy161.createConsumerDelegation(Unknown Source)
	at it.pagopa.interop.common.delegation.application.DelegationUseCase.createConsumerDelegation(DelegationUseCase.java:33)
	at it.pagopa.interop.common.journey.infrastructure.DelegationJourneyImpl.createConsumerDelegation(DelegationJourneyImpl.java:31)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy177.createConsumerDelegation(Unknown Source)
	at it.pagopa.interop.suite.contract.WebEServiceDetailsCatalogPageContractTest.prepareCustomThresholdsForOtherTenant(WebEServiceDetailsCatalogPageContractTest.java:438)
	at it.pagopa.interop.suite.contract.WebEServiceDetailsCatalogPageContractTest.checkCustomThresholdsOnCatalog8(WebEServiceDetailsCatalogPageContractTest.java:234)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@74233406> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 23 more

````


---

### 103. WebEServiceDetailsCatalogPageContractTest::checkCustomThresholdsOnCatalog9::Precondition failed

**RESULT**

KO dovuto alla precondizione del test, non alla chiamata di reject. La creazione della delega riceve sempre 403 (codice 010-0007): il tenant ... non è abilitato a ricevere deleghe.. . Il polling ritenta il 403 per 20 secondi e poi va in timeout, nascondendo l'errore reale.

Una possibile causa del KO è il parallelismo tra scenari che modificano la disponibilità a ricevere deleghe di uno stesso ente condiviso. Una modifica concorrente può alterare la precondizione del test e produrre un falso KO. I log disponibili non identificano la modifica responsabile di questa specifica esecuzione.

**PROCEDURE**

Eseguire in locale lo scenario e se funziona: 1. Aprire il log del test. "Precondition failed" indica che il KO avviene nella preparazione. 2. Seguire la causa annidata, polling UNTIL_SUCCESS scaduto dopo 20 secondi è solo l'effetto finale. 3. Cercare nel log le POST relative alle deleghe e leggere lo status delle risposte: tutte 403. 4. Leggere il body: codice 010-0007, "Tenant ... not allowed to receive delegations...". Annotare i correlationId.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19759

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.

	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:93)
	at it.pagopa.infrastructure.template.action.PollingAction.handle(PollingAction.java:32)
	at it.pagopa.infrastructure.template.action.TestChain.withPolling(TestChain.java:23)
	at it.pagopa.interop.bff.delegation.infrastructure.BffDelegationGateway.createConsumerDelegation(BffDelegationGateway.java:33)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.infrastructure.channel.ChannelRouter.invoke(ChannelRouter.java:43)
	at it.pagopa.interop.common.infrastructure.ChannelRoutingInterceptor.invoke(ChannelRoutingInterceptor.java:40)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179)
	at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:222)
	at jdk.proxy2/jdk.proxy2.$Proxy161.createConsumerDelegation(Unknown Source)
	at it.pagopa.interop.common.delegation.application.DelegationUseCase.createConsumerDelegation(DelegationUseCase.java:33)
	at it.pagopa.interop.common.journey.infrastructure.DelegationJourneyImpl.createConsumerDelegation(DelegationJourneyImpl.java:31)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at it.pagopa.interop.common.journey.infrastructure.config.JourneyInvocationHandler.invoke(JourneyInvocationHandler.java:25)
	at jdk.proxy2/jdk.proxy2.$Proxy177.createConsumerDelegation(Unknown Source)
	at it.pagopa.interop.suite.contract.WebEServiceDetailsCatalogPageContractTest.prepareCustomThresholdsForOtherTenant(WebEServiceDetailsCatalogPageContractTest.java:438)
	at it.pagopa.interop.suite.contract.WebEServiceDetailsCatalogPageContractTest.checkCustomThresholdsOnCatalog9(WebEServiceDetailsCatalogPageContractTest.java:256)
Caused by: org.awaitility.core.ConditionTimeoutException: Lambda expression in it.pagopa.utils.async.PollingUtils expected the predicate to return <true> but it returned <false> for input of <it.pagopa.infrastructure.response.ApiResponse@1ebff366> within 20 seconds.
	at org.awaitility.core.ConditionAwaiter.await(ConditionAwaiter.java:167)
	at org.awaitility.core.AbstractHamcrestCondition.await(AbstractHamcrestCondition.java:86)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:1160)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:712)
	at org.awaitility.core.ConditionFactory.until(ConditionFactory.java:729)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:48)
	... 23 more

````


---

### 104. WebProducerEServiceTemplateDetailsPageContractTest::producerEServiceTemplateDetailsPageContract::Producer e-service template details page shows expected content in Details tab

**RESULT**

Il test falliva inizialmente per il titolo "Informazioni template" invece di "Informazioni generali", che causava l'errato match di tenantsTabPanel() e 34 null a cascata. Corretto il titolo della sezione (che fa passare lo scenario sul tab Enti aderenti), permangono ulteriori disallineamenti strutturali e di testo nella sotto-sezione "Nome, descrizione e destinatari" e sul prettyName del link della specifica API, per i quali è stato necessario aprire un bug dedicato di riallineamento della codebase di test.

**PROCEDURE**

Abbiamo analizzato le 35 failure nel log di WebProducerEServiceTemplateDetailsPageContractTest confrontando i selettori di ProducerEServiceTemplateDetailsPage, ProducerEServiceTemplateDetailsTab, ProducerEServiceTemplateGeneralInfoSection e ProducerEServiceTemplateTechnicalInfoSection con il codice frontend su pagopa/pdnd-interop-frontend. Dopo aver corretto il titolo della sezione in "Informazioni generali" e rieseguito il test, abbiamo individuato i restanti disallineamenti di layout e copy nella sezione generale e li abbiamo documentati per la correzione.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/PIN-19955

**ERROR LOG**

````text
org.assertj.core.error.AssertJMultipleFailuresError: 
Multiple Failures (35 failures)
-- failure 1 --
[Tenants tab panel should not be visible] 
Expecting value to be false but was true
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:110)
-- failure 2 --
[General info section title] 
expected: "Informazioni template"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:116)
-- failure 3 --
[Version label] 
expected: "Stai vedendo la versione"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:119)
-- failure 4 --
[Version value] 
expected: "1"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:122)
-- failure 5 --
[Personal data label] 
expected: "Eroga dati personali"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:125)
-- failure 6 --
[Personal data value] 
expected: "No"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:128)
-- failure 7 --
[Template name heading] 
expected: "Nome del template di e-service"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:131)
-- failure 8 --
[Template name value] 
expected: "eservice-template-2gzxsc6owdomK4R"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:134)
-- failure 9 --
[Edit name button] 
expected: "Modifica"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:137)
-- failure 10 --
[Intended target heading] 
expected: "A chi è rivolto il template"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:140)
-- failure 11 --
[Intended target value] 
expected: "target-WhJtaT5zjjovHAueHbPImPq85s3bqP"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:143)
-- failure 12 --
[Edit intended target button] 
expected: "Modifica"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:146)
-- failure 13 --
[Description heading] 
expected: "Descrizione dell’e-service"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:149)
-- failure 14 --
[Description value] 
expected: "description-1ahFtVFDei57SB3FikSwnvGqE8xORsyvaCahqMPOHngTlM4Kdi"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:152)
-- failure 15 --
[Edit description button] 
expected: "Modifica"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:155)
-- failure 16 --
[Version description heading] 
expected: "Descrizione della versione"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:158)
-- failure 17 --
[Version description value] 
Expecting not blank but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:161)
-- failure 18 --
[Technical info section title] 
expected: "Specifiche tecniche e-service"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:167)
-- failure 19 --
[Technical info section description] 
expected: "In questa sezione potrai verificare le specifiche dell’e-service ed apportare modifiche."
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:170)
-- failure 20 --
[Technology label] 
expected: "Tecnologia"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:173)
-- failure 21 --
[Technology value] 
expected: "REST"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:176)
-- failure 22 --
[Mode label] 
expected: "Tipologia e-service"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:179)
-- failure 23 --
[Mode value] 
expected: "Eroga"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:182)
-- failure 24 --
[Voucher heading] 
expected: "Voucher"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:185)
-- failure 25 --
[Edit voucher button] 
expected: "Modifica"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:188)
-- failure 26 --
[Voucher lifespan label] 
expected: "Durata del voucher"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:191)
-- failure 27 --
[Voucher lifespan value in minutes] 
expected: "1"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:194)
-- failure 28 --
[Documentation heading] 
expected: "Documentazione"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:197)
-- failure 29 --
[Edit documentation button] 
expected: "Modifica"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:200)
-- failure 30 --
[Documents list label] 
expected: "Elenco documenti"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:203)
-- failure 31 --
[API specification link] 
expected: "Specifica API"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:207)
-- failure 32 --
[Useful links heading] 
expected: "Link utili"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:210)
-- failure 33 --
[Thresholds and attributes section title] 
expected: "Soglie e attributi"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:234)
-- failure 34 --
[Thresholds and attributes section description] 
expected: "Qui trovi le soglie e gli attributi che sono richiesti per la fruizione di questo e-service."
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:237)
-- failure 35 --
[Thresholds heading] 
expected: "Soglie di chiamate API"
 but was: null
at WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$2(WebProducerEServiceTemplateDetailsPageContractTest.java:240)
	at it.pagopa.interop.suite.contract.WebProducerEServiceTemplateDetailsPageContractTest.lambda$contractScenarios$3(WebProducerEServiceTemplateDetailsPageContractTest.java:79)

````


---

### 105. WebProducerKeychainUserDetailsPageContractTest::producerKeychainUserDetailsPageContract::Producer keychain user details page shows header, actions, general info and confirmation dialogs

**RESULT**

Il test falliva perché in ambiente QA l'ultimo segmento della breadcrumb della pagina di dettaglio utente del portachiavi erogatore è "Gestisci utente del portachiavi", mentre ProducerKeychainUserDetailsPage.assertLoaded() e EXPECTED_BREADCRUMBS in WebProducerKeychainUserDetailsPageContractTest si aspettavano "Gestisci utente". Di conseguenza il confronto di caricamento restituiva sempre false fino allo scadere dei 20 secondi di timeout; aggiornata la label attesa in entrambi i file, il test è stato rieseguito e superato con successo.

**PROCEDURE**

Abbiamo analizzato lo stack trace e il log di esecuzione individuando che il timeout in ProducerKeychainUserDetailsPage.assertLoaded() si verificava durante il polling ripetuto su .//nav[contains(@class, MuiBreadcrumbs-root)], senza che venissero mai raggiunti i controlli successivi della pagina. Dopo aver verificato la configurazione delle route e delle label sul repository frontend, abbiamo eseguito il test in debug fermandoci in Breadcrumbs.getPath() per ispezionare la stringa effettivamente letta dal browser in ambiente QA e l'abbiamo confrontata con quella attesa dal test e dalla Page Object, aggiornando entrambi i punti e rieseguendo il test per verificarne il superamento.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-20083

**ERROR LOG**

````text
java.lang.IllegalStateException: Polling in timeout dopo 20 secondi.
ProducerKeychainUserDetailsPage not loaded
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:68)
	at it.pagopa.utils.async.PollingUtils.pollUntil(PollingUtils.java:107)
	at it.pagopa.interop.web.eservice.infrastructure.page.ProducerKeychainUserDetailsPage.assertLoaded(ProducerKeychainUserDetailsPage.java:42)
	at java.base/java.lang.reflect.Proxy.invokeDefault(Proxy.java:1348)
	at java.base/java.lang.reflect.InvocationHandler.invokeDefault(InvocationHandler.java:264)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.handleDefaultMethod(DefaultBinderInvocationHandler.java:73)
	at it.frontend.e2e.framework.core.binder.DefaultBinderInvocationHandler.invoke(DefaultBinderInvocationHandler.java:55)
	at jdk.proxy2/jdk.proxy2.$Proxy345.assertLoaded(Unknown Source)
	at it.pagopa.infrastructure.contract.browser.WebContractRuntimeCaseExecutor.execute(WebContractRuntimeCaseExecutor.java:45)
	at it.pagopa.infrastructure.contract.browser.WebContractInvocationBuilder$PageStageImpl.lambda$tests$0(WebContractInvocationBuilder.java:62)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)
	at java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)
	at java.base/java.util.concurrent.ForkJoinTask.get(ForkJoinTask.java:979)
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
	... 17 more

````


---

### 106. WebTOSContractTest::shouldDisplayTermsOfService::Visuale TOS: 11 sezioni ordinate, titoli esatti e paragrafi non vuoti

**RESULT**

La sezione Proprietà intellettuale viene visualizzata con il numero 8, mentre la sequenza attesa prevede il numero 9. Il difetto riguarda la numerazione dei termini di servizio ed è tracciato come prodotto in PIN-11378. Mantenere l'aspettativa coerente con la numerazione prevista.

**PROCEDURE**

Confrontare indice e intestazioni visibili dei termini di servizio con la revisione pubblicata e con le costanti usate da assertSections.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11378

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Titolo: Proprietà intellettuale] 
expected: "9. Proprietà intellettuale"
 but was: "8. Proprietà intellettuale"
	at it.pagopa.interop.suite.contract.WebTOSContractTest.assertSections(WebTOSContractTest.java:130)

````


---

### 107. WebAgreementRequestPaginationContractTest::shouldShowPaginationNavbarRegardlessOfOffset::offset elevato mantiene la navbar visibile a fine pagina

**RESULT**

La verifica della barra viene eseguita subito dopo la navigazione con offset elevato, mentre il caricamento della lista non è ancora confermato. Il precedente controllo del titolo riguarda la navigazione iniziale. Occorre attendere il caricamento successivo e ripetere la verifica della presenza della paginazione prima di controllarne l'usabilità. Il difetto di suite è in corso di analisi sulla codebase.

**PROCEDURE**

Aprire la lista delle richieste, quindi navigare nuovamente con offset superiore ai risultati disponibili. Attendere il completamento del caricamento della lista e verificare, tramite polling, che la barra di paginazione sia presente. Controllarne quindi l'usabilità e la possibilità di tornare a una pagina valida.

> **ℹ️ Validazione finale prima dell’automazione**
>
> L’analisi di questo KO è stata precompilata automaticamente sulla base di un fallimento precedentemente analizzato e confermata dall’analista QA nell’ambito della presente RAE.
>
> Questa validazione rappresenta il passaggio conclusivo prima dell’automazione: **nelle prossime esecuzioni, il KO potrà essere riconosciuto e classificato automaticamente**, qualora si ripresenti con le medesime caratteristiche.

**LINK SUITE BUG:** https://pagopa.atlassian.net/browse/QA-19652

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Pagination navbar is present] 
Expecting value to be true but was false
	at it.pagopa.interop.suite.contract.WebAgreementRequestPaginationContractTest.lambda$highOffsetScenario$3(WebAgreementRequestPaginationContractTest.java:105)

````

</details>
