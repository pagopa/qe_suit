# Piano di implementazione: fuzzing dei dati personali nei contratti Interop

> **Per chi subentra.** Leggere prima la sezione 0: riassume stato, decisioni già prese con l'utente, mappa dei file, comandi di verifica e lavoro residuo. Le sezioni 1–15 contengono il dettaglio tecnico e le motivazioni. In caso di contrasto, prevale la sezione 0, che riflette lo stato più recente del codice.

## 0. Passaggio di consegne

### 0.1 Obiettivo e contesto

Work item: **QA-19839** (tag JUnit/Cucumber `work-item:QA-19839`). Il backend Interop rifiuta nome e descrizione di un e-service che contengono dati personali, con HTTP `400` e codice `001-0079`. La fonte del contratto è [`prevenzione-pii-contratti-bff-m2m.md`](prevenzione-pii-contratti-bff-m2m.md) (file non ancora tracciato in git). Il lavoro aggiunge:

- otto scenari di fuzzing PII ai contract test BFF e M2M (sezioni 1–12);
- test Cucumber BFF di comportamento per la modifica della descrizione e per l'import (sezioni 13–14);
- due scenari Cucumber provvisori sul contatto del tenant, non legati ai PII (sezione 15).

La sezione 0 si concentra sui contract test; per i Cucumber vedere le sezioni 13–15. Il perimetro prevede **otto scenari distinti**, uno per categoria del detector: niente scenario composito e niente categoria nome/cognome. `name` è un **campo da mutare**, non una categoria PII.

### 0.2 Stato

| Ambito | Stato |
| --- | --- |
| Catalogo e regola PII in `common` (`PersonalDataSample`, `PersonalDataRule`, 8 valori in `FuzzScenario`) | Fatto |
| Meccanismo generico del core: scenari pianificati solo sui target dichiarati (`onlyOnDeclaredTargets`) | Fatto |
| Contract test BFF: 5 factory di `BffEServiceContractTest`, 64 casi PII | Fatto, mai eseguito live |
| Contract test M2M v3: nuova `M2Mv3EServiceContractTest`, 4 factory, 48 casi PII | Eseguiti live in DEV il 10/12/2026: 48 fallimenti; correzioni applicate e verificate localmente, non ancora rivalidate live |
| Contract test M2M v2 | **Fuori perimetro**: il framework Interop supporta M2M v3, non v2; non si aggiunge il supporto v2 in questo lavoro |
| Esclusione globale PII, runner `PersonalDataContractSuiteTest`, suite mista `PersonalDataSuiteTest` | Runner presenti; esclusione globale configurata |
| Isolamento SEND (solo skip nella policy StreamLegacy) | Fatto |
| PST set A (status negli YAML) | Fatto; set B rinviato |
| Cucumber sezioni 13–15 | Implementati, marcati `@wait_for_qa`, mai eseguiti live |
| Testi del fallback generico (BFF e M2M) | **Segnaposto**; nessun testo reale di fallback confermato |

**Esecuzione M2M v3 del 10/12/2026.** Dei 48 casi, 12 si sono fermati per il canale BFF sul thread del test, 32 hanno ricevuto HTTP `415` sulle PATCH, 3 hanno ricevuto il `400` PII atteso ma con un dettaglio diverso da quello verificato, e il caso patente su `/description` ha ricevuto `201`. Il mancato riconoscimento della patente è un bug di piattaforma noto e già segnalato: non modificare fixture o aspettativa per far passare il caso.

Sono state applicate tre correzioni: impostazione di `M2M_V3` nel setup di ogni caso, con `try/finally` per il setup BFF; UTF-8 per `application/merge-patch+json` nella request factory M2M v3; dettaglio arricchito M2M aggiornato al suffisso osservato `. Edit the text and try again.`, mantenendo rigorosi status, codice, campo e categoria. I fallback generici restano separati e non verificati. Le regressioni locali coprono autenticazione su un thread diverso, ripristino dopo errore e trasporto UTF-8 con client generato e server locale; la suite live non è stata ripetuta. Dettagli ed effetti sull'ambiente sono in [`interop\REPORT-M2M-V3-PERSONAL-DATA.md`](../../../interop/REPORT-M2M-V3-PERSONAL-DATA.md).

La suite live può creare e-service già in pianificazione, oltre che durante i casi: prima di ripeterla serve una richiesta esplicita e va concordata la gestione delle risorse nell'ambiente condiviso. Non eliminare risorse senza identificarle e verificarne la proprietà.

Il problema del canale dipende dal parallelismo, non dal tipo di worker: JUnit può costruire il test su un thread e far eseguire un `DynamicTest` su un altro. Il costruttore imposta `M2M_V3` nel `ThreadLocal` del primo thread; il secondo, se non ha impostato alcun canale, legge il default `BFF` e il validatore blocca il caso prima dell'autenticazione. Per questo il setup imposta `M2M_V3` sul thread che esegue il caso.

### 0.3 Decisioni prese con l'utente (non rimettere in discussione senza chiedere)

1. **Fuzz PII nella NRT standard.** Per eseguire il fuzz ordinario e quello PII insieme basta `NrtStandardSuiteTest`, purché non erediti filtri fuzz effettivi. `onlyOnDeclaredTargets` limita i PII alle coppie scenario/campo dichiarate. I filtri delle suite dedicate e quelli Cucumber restano indipendenti.
2. **Tag sui metodi, non sulle classi.** `@Tag("work-item:QA-19839")` solo sulle `@TestFactory` della matrice, così il runner non esegue il setup di factory estranee.
3. **Factory M2M come contract test completi (opzione C, da ridiscutere).** In NRT eseguono tutte le mutazioni tranne le PII, nel runner solo le PII. Niente tag `pii-only` né filtri di scenario nella DSL.
4. **Core indipendente dalla semantica.** Nessuna classe del planner HTTP conosce i PII. Le policy Interop BFF e M2M v3 dichiarano `.onlyOnDeclaredTargets(PersonalDataSample.scenarios())`; le factory dichiarano campi e aspettative con `.targets(...)`, ciclando su `PersonalDataSample` e usando le aspettative di `PersonalDataContractSupport`. L'utente ha chiesto esplicitamente di non aggiungere casi particolari al core.
5. **SEND minimamente impattato.** Unica modifica di produzione: lo skip PII in `StreamLegacyApiContractConfig` (obbligatorio per la completezza della policy). Le policy SEND BFF e NationalRegistries restano identiche a `develop`.
6. **Solo copia italiana BFF, senza `Accept-Language`.** Le asserzioni verificano il messaggio italiano di default. Copertura inglese rinviata.
7. **PST solo set A.** Gli YAML contengono gli status PII per la sola completezza; il PST non genera righe PII (`PersonalDataRule` è registrata solo nel planner runtime). Set B rinviato.
8. **Import solo Cucumber.** Nessun contract test né riga PST PII per `POST /import/eservices`.
9. **Fallback generico come segnaposto.** Un fallback reale fa fallire il caso finché il testo osservato non sostituisce il segnaposto. Non allargare il controllo per farlo passare.
10. **Scenari Cucumber indipendenti.** `ESERVICE_DPIA_01` è uno Scenario Outline con un e-service per riga, così l'esito di una categoria non dipende dalle altre.
11. **Lista degli otto scenari prevista in tre punti** (`junit-platform.properties`, `PersonalDataContractSuiteTest.PII_SCENARIOS`, `WithoutStringRelatedRulesContractSuiteTest`), protetta dal test di guardia `PersonalDataSuiteSelectionTest`. Un alias di gruppo nell'estensione è stato scartato per ora.
12. **Unit test non committati, tranne due test di guardia**: `PersonalDataSuiteSelectionTest` (Interop) e `SendFuzzingProfilePersonalDataTest` (SEND). Gli altri unit test elencati in 0.4 restano locali.
13. **M2M v2 fuori perimetro.** Il framework Interop supporta il canale M2M v3, non v2; per questo lavoro non si intendono introdurre il supporto v2 né i relativi contract test PII.

### 0.4 Mappa dei file (contract test)

Produzione, da committare:

| File | Ruolo |
| --- | --- |
| `common\...\fuzzing\FuzzScenario.java` | Otto nuovi valori `REPLACED_WITH_EMAIL` … `REPLACED_WITH_DRIVER_LICENSE`. |
| `common\...\fuzzing\PersonalDataSample.java` | Catalogo: categoria del detector (nome della costante, anche token M2M) → scenario → campione; `uniqueValue()` aggiunge ` PD-` + 15 caratteri. |
| `common\...\fuzzing\PersonalDataRule.java` | Regola opzionale: otto `REPLACE` su ogni nodo `String`. |
| `common\...\fuzzing\FuzzingProfile.java` | Javadoc: il profilo è la base condivisa con il PST; regole solo runtime vanno documentate. |
| `common\...\contract\http\HttpContractPolicy.java`, `DefaultHttpContractPolicy.java` | `onlyOnDeclaredTargets(...)` nel builder e `isOnlyOnDeclaredTargets(...)` (default `false`). |
| `common\...\contract\http\ContractCasePlanner.java` | Pianifica gli scenari chiusi solo su `(scenario, target)` dichiarati con `.targets(...)`; errore se un target dichiarato non genera casi. |
| `interop\...\common\infrastructure\contract\InteropFuzzingProfile.java` | `runtimePayloadPlanner()` = `payloadPlanner()` + `PersonalDataRule`. |
| `interop\...\common\infrastructure\config\FuzzingConfig.java` | Il bean `payloadFuzzCasePlanner` usa `runtimePayloadPlanner()`. |
| `interop\...\common\infrastructure\contract\PersonalDataContractSupport.java` | Aspettative PII: `bffRejectsPersonalData(...)`/`m2mRejectsPersonalData(...)` restituiscono il `Consumer<Response>` da passare a `.targets(...)`; le factory iterano su `PersonalDataSample.values()` e dichiarano esplicitamente scenario, aspettativa e campo. Segnaposto `BFF_GENERIC`, `M2M_GENERIC`. Riusa `PersonalDataProblem` e `BffPersonalDataProblemValidator` (dei Cucumber). |
| `interop\...\bff\infrastructure\config\BffApiContractConfig.java`, `interop\...\m2m\v3\infrastructure\config\M2Mv3ApiContractConfig.java` | Status `400` per i PII e `.onlyOnDeclaredTargets(PersonalDataSample.scenarios())`. |
| `interop\src\test\java\...\suite\contract\BffEServiceContractTest.java` | Cinque factory taggate; ciascuna dichiara le aspettative PII con un ciclo su `PersonalDataSample` e `.targets(...)`. |
| `interop\src\test\java\...\suite\contract\M2Mv3EServiceContractTest.java` | Quattro factory taggate; setup sul canale M2M per ogni caso, con ripristino anche dopo errore BFF; override locali per la PATCH di bozza (`REMOVED` → `200`, `REPLACED_WITH_NULL` → `400`). |
| `interop\...\m2m\v3\infrastructure\auth\M2Mv3AuthenticatedRequestFactory.java` | Configura UTF-8 per il media type `application/merge-patch+json` senza modificare il client generato. |
| `interop\src\test\java\...\suite\PersonalDataContractSuiteTest.java` | Runner contract PII: engine JUnit, tag, `exclude=""`, `include=` otto PII. |
| `interop\src\test\java\...\suite\PersonalDataSuiteTest.java` | Suite mista Cucumber + contract PII. |
| `interop\src\test\java\...\suite\WithoutStringRelatedRulesContractSuiteTest.java` | Ripete gli otto PII nel proprio `exclude`. |
| `interop\src\main\resources\junit-platform.properties` | Esclusione globale PII. |
| `interop\src\test\resources\pst\bff.yaml`, `m2m-v3.yaml`, `pst-maven-plugin\src\it\pst-e2e\...\widget.yaml`, `verify.groovy` | Set A del PST (`m2m-v3.yaml` riceve anche `REPLACED_WITH_URL_INJECTION: 400`). |
| `send\...\stream\infrastructure\config\StreamLegacyApiContractConfig.java` | Skip PII. |

Test di guardia, da committare: `interop\src\test\java\it\pagopa\infrastructure\contract\http\PersonalDataSuiteSelectionTest.java`, `send\src\test\java\it\pagopa\send\common\infrastructure\contract\SendFuzzingProfilePersonalDataTest.java`.

Unit test locali, da **non** committare per scelta dell'utente: `HttpContractDeclaredTargetsTest`, `PersonalDataRuleTest`, modifiche a `PstConfigTest` e `PstPipelineEquivalenceTest` (common); `PersonalDataContractMatrixTest`, `PersonalDataContractSupportTest`, `FuzzingConfigPersonalDataTest`, `InteropPstPersonalDataCompatibilityTest` (interop); `StreamLegacyPolicyPersonalDataTest`, `SendPolicyPersonalDataAssertions` (send). Le modifiche a `PstConfigTest` e `PstPipelineEquivalenceTest` sono solo aggiuntive: le versioni su `develop` iterano su `FuzzScenario.values()` e restano valide con i nuovi valori.

**Non committare** le modifiche locali dell'utente a `interop\pom.xml` (spec BFF da `develop`) e `interop\src\main\resources\application.yaml` (profilo `dev`).

### 0.5 Verifiche locali (PowerShell, nessuna chiamata a QA)

`common` va installato prima di verificare `interop` e `send`. Gli esempi usano `-o` (offline) e, per Interop, i flag di skip del codegen (richiedono sorgenti generati già presenti in `interop\target`).

```powershell
mvn -o -q -f common\pom.xml "-Dtest=HttpContractDeclaredTargetsTest,HttpContractValidator*Test,ContractScenarioSelectionExtensionTest,PersonalDataRuleTest,PstConfigTest,PstPipelineEquivalenceTest" "-Dsurefire.failIfNoSpecifiedTests=false" install
mvn -o -q -f interop\pom.xml "-Dtest=PersonalDataSuiteSelectionTest,PersonalDataContractMatrixTest,PersonalDataContractSupportTest,FuzzingConfigPersonalDataTest,InteropPstPersonalDataCompatibilityTest,EServicePersonalDataFeatureTest,BffEServicePersonalDataTest,InteropHttpContractValidatorTest,ArchitectureRulesTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Dcodegen.skip=true" "-Dexec.skip=true" test
mvn -o -q -f send\pom.xml "-Dtest=SendFuzzingProfilePersonalDataTest,StreamLegacyPolicyPersonalDataTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -o -q -f pst-maven-plugin\pom.xml verify
```

Per le correzioni M2M sono passati localmente `M2Mv3AuthenticatedRequestFactoryTest`, `PersonalDataContractMatrixTest`, `PersonalDataContractSupportTest`, `InteropHttpContractValidatorTest` e `ArchitectureRulesTest`. I tre errori precedenti di `PersonalDataSuiteSelectionTest` erano dovuti all'assenza temporanea dell'esclusione globale nel worktree.

**Non** lanciare `mvn test` senza selettori su Interop, né i runner `PersonalDataContractSuiteTest`/`PersonalDataSuiteTest`/`PersonalDataM2Mv3SuiteTest`/`NrtStandardSuiteTest` senza autorizzazione: chiamano l'ambiente configurato e possono creare e-service. Le esecuzioni live vanno fatte solo su richiesta esplicita dell'utente.

### 0.6 Avvertenze pratiche

- **PowerShell 5.** Niente `&&`/`||`; `Set-Content -Encoding utf8NoBOM` non esiste (usare `[IO.File]::WriteAllText` con `UTF8Encoding($false)`). Maven scrive su stderr: valutare l'esito con `$LASTEXITCODE`, non con l'exit code della shell, e leggere i risultati in `<modulo>\target\surefire-reports\*.txt`, perché `-q` lascia comunque molti log.
- **`ContractHttpException` è package-private** in `common`: i test di altri moduli non possono usarla in `assertThrows`.
- **`ArchitectureRulesTest`** richiede che il nome di ogni `@TestFactory` BFF/M2M coincida con l'operazione invocata in `.apiCall(...)`. Una chiamata concatenata (per esempio `.reqSpec(...)`) viola la regola.
- **Quando è configurato un filtro `ContractScenarioSelectionExtension`**, ogni factory interessata deve restituire `Stream<DynamicTest>`, senza `DynamicContainer`.
- **`.targets(...)` di norma cambia solo l'aspettativa**, non dove si applica la mutazione. Solo per gli scenari chiusi (`onlyOnDeclaredTargets`) decide anche i campi.
- **I supplier creano risorse anche in pianificazione**: generare lo stream di una factory live non è una verifica offline.
- **Nomi univoci nei Cucumber**: la colonna `nome` di `i seguenti e-service in bozza:` è resa univoca a runtime (modalità RANDOM), quindi più righe di uno Scenario Outline possono girare in parallelo.
- **Step Cucumber esistenti**: non modificarne il comportamento; aggiungerne di nuovi o, in mancanza di alternative, chiedere prima all'utente.

### 0.7 Lavoro residuo, in ordine di priorità

1. **Verifica live solo su richiesta esplicita:** dopo aver concordato la gestione delle risorse, ripetere la suite M2M v3 e classificare ogni esito, distinguendo il bug noto della patente dagli altri problemi. La prima esecuzione BFF resta da effettuare. Per ogni caso distinguere rifiuto e classificazione verificata; sostituire i segnaposto dei fallback solo quando i testi reali sono confermati. La matrice M2M ordinaria non PII resta da verificare live.
2. **Rimozione di `@wait_for_qa`** dagli scenari Cucumber, solo dopo la verifica live.
3. **Punti aperti da ridiscutere con l'utente:** opzione C per le factory M2M in NRT; copertura inglese BFF; set B del PST; un eventuale test di guardia che verifichi che le policy Interop dichiarino `onlyOnDeclaredTargets` (oggi, se rimosso, il runner PII proverebbe i PII su tutti i campi testo).
4. **Documentazione** elencata in fondo al piano.

## 1. Scenari e fixture sintetiche

Gli identificatori Java sotto sono proposti, stabili e univoci. Usarli coerentemente nell'enum, nelle policy, negli YAML, nella suite e nei report, senza usare gli ordinali. I codici pubblici M2M e le etichette BFF restano quelli del contratto.

| Categoria del contratto | Nuovo `FuzzScenario` | Candidato, prima del suffisso | Verifica prima dell'uso |
| --- | --- | --- | --- |
| `EMAIL_ADDRESS` | `REPLACED_WITH_EMAIL` | `pii@example.test` | Dominio riservato ai test; confermare che il detector accetti `.test`. |
| `IT_FISCAL_CODE` | `REPLACED_WITH_TAX_CODE` | `RSSMRA80A01H501U` | Candidato con checksum; confermare provenienza sintetica e non attribuzione, che il checksum non prova. |
| `IT_VAT_CODE` | `REPLACED_WITH_VAT_CODE` | `00000000018` | Undici cifre e checksum aritmetico; verificare vincoli ulteriori, provenienza e rilevamento. |
| `IT_IBAN_CODE` | `REPLACED_WITH_IBAN` | `IT30L0000000000000000000000` | Formato italiano da 27 caratteri, controllo MOD-97; le componenti di test non provano il rilevamento. |
| `CREDIT_CARD` | `REPLACED_WITH_CREDIT_CARD` | `4242424242424242` | Numero sandbox, checksum Luhn; non eseguire operazioni di pagamento. |
| `IT_PHONE_NUMBER` | `REPLACED_WITH_PHONE_NUMBER` | `+393123456789` | Esempio di cellulare italiano in formato internazionale compatto; non è documentato come riservato. Non contattare il numero. |
| `IT_CIE` | `REPLACED_WITH_CIE` | `CA00001AA` | Due lettere, cinque cifre e due lettere; allineato alla feature PATCH. La forma non prova la non attribuzione. |
| `IT_DRIVER_LICENSE` | `REPLACED_WITH_DRIVER_LICENSE` | `U1QA00001X` | Candidato costruito sul formato `U1` con progressivo alfanumerico e lettera finale; il carattere di controllo e la non attribuzione non sono verificati. |

Il riconoscimento del **valore completo** nella categoria attesa è l'oggetto dei test, non un prerequisito da qualificare a parte: se un campione non viene rilevato, o viene rilevato in un'altra categoria, il test fallisce e il triage stabilisce se correggere la fixture o segnalare un difetto. Restano invece prerequisiti statici della fixture la provenienza sintetica, la validità formale e il rispetto dei limiti di lunghezza del campo (sezione 3), perché un rifiuto per lunghezza produrrebbe un errore estraneo alla prevenzione. Non usare dati reali, anagrafiche, utenti o tenant come fonte. Se la natura sintetica non è garantita, sostituire il candidato senza cambiare l'ID scenario. Il fallback generico non conferma il riconoscimento della categoria.

## 2. Percorso effettivo nel codice

I percorsi di seguito sono relativi alla root del repository.
Per rendere leggibili i riferimenti alle classi, valgono queste abbreviazioni:

| Sigla | Directory |
| --- | --- |
| `FUZZ` | `common\src\main\java\it\pagopa\infrastructure\fuzzing` |
| `HTTP` | `common\src\main\java\it\pagopa\infrastructure\contract\http` |
| `GRAPH` | `common\src\main\java\it\pagopa\infrastructure\objectgraph` |
| `PST` | `common\src\main\java\it\pagopa\infrastructure\pst` |
| `TEST` | `interop\src\test\java\it\pagopa\interop\suite\contract` |
| `COMMON_TEST` | `common\src\test\java\it\pagopa\infrastructure` |

### Regole e rappresentazione

- `FUZZ\FuzzScenario.java` elenca gli scenari, ma non genera mutazioni.
- `FUZZ\ScalarRule.java`, `mutationsFor()`, seleziona la famiglia dal tipo
  Java del nodo. Soltanto `String.class` entra in `stringMutations()`.
  Le sette mutazioni stringa attuali comprendono URL injection, SQL injection
  e XSS. URL injection aggiunge gia' un identificatore con `RandomUtils`.
- `GRAPH\JacksonObjectDecomposer.java` e `JacksonGraphWalker.java` costruiscono
  il grafo conservando la correlazione con i tipi Java.
  Conta il tipo del nodo, non il fatto che Jackson lo serializzi come testo:
  UUID ed enum hanno famiglie di mutazioni proprie.
- `FUZZ\FuzzCasePlanner.java` produce una voce per ogni coppia nodo/mutazione.
- `FUZZ\DefaultFuzzEngine.java` serializza anche il baseline JSON e applica
  ciascuna mutazione su una copia profonda indipendente.
- `FUZZ\JacksonFuzzMutationApplier.java` gestisce gia' `REPLACE`, anche su root,
  proprieta', mappe ed elementi di array. Non richiede un nuovo tipo di operazione.

### Pianificazione HTTP e precedenza

`HTTP\HttpContractInvocationBuilder.java` materializza i supplier alla chiamata
di `.tests()`, quindi passa i casi a `HTTP\ContractCasePlanner.java`.
I supplier possono creare risorse anche durante questa discovery:
generare lo stream di una suite live non e' una verifica offline innocua.

Il planner scarta prima gli scenari configurati come skipped. Per quelli
inclusi, `HTTP\ExpectationResolver.java` applica:

```text
override target > override scenario > inferenza VALID > policy dello scenario
```

L'inferenza `INVALID` usa la policy con origine `POLICY_INVALID`;
`UNKNOWN` usa la stessa policy con origine `POLICY_UNKNOWN`.
L'inferenza `VALID` usa invece l'aspettativa di successo.
Questa precedenza riguarda i casi inclusi; gli scenari chiusi della sezione 4
vengono scartati prima della risoluzione dell'attesa.

`HTTP\JacksonMutationValidityResolver.java` verifica null/presenza e alcuni
vincoli testuali (`NotBlank`, `NotEmpty`, `Size`).
Per XSS, SQL injection e URL injection evita gia' di dedurre `VALID`
dal solo rispetto dei vincoli testuali e restituisce `UNKNOWN`,
salvo violazioni strutturali rilevate prima.

Ancoraggi operativi: `HttpContractValidator.apiCall()` crea
`HttpContractInvocationBuilder`; `tests()` chiama `planScope()` per gli
scope configurati **prima** di `ContractCasePlanner.planCases()`.
Quest'ultimo, in `planScope()`, applica `isSkipped()` e usa
`resolveExpectation()`. `HttpContractRuntimeCaseExecutor.execute()`
rigenera il caso per il test dinamico: non usare il valore casuale pianificato
come chiave di riconoscimento.

### Esecuzione dei casi

`HTTP\HttpContractRuntimeCaseExecutor.java` richiama i supplier, rigenera
i casi sul baseline fresco e cerca il caso tramite **target + scenario**
nello scope corrente. Richiede esattamente un risultato.
Solo dopo il setup ristabilisce l'autenticazione e materializza l'operazione.

L'aspettativa resta quella selezionata durante la pianificazione.
Il valore casuale della mutazione puo' invece cambiare fra discovery
ed esecuzione: i suffissi delle otto categorie devono rispettare
questa semantica.

`HTTP\OpenApiOperationAdapter.java` invia la richiesta; la DSL e gli adapter
non interpretano i codici di categoria.

### Wiring Interop e PST

- `interop\src\main\java\it\pagopa\interop\common\infrastructure\contract\InteropFuzzingProfile.java`
  possiede mapper e planner condivisi da runtime e PST.
  Il payload usa `NullAndMissingRule` e `ScalarRule`; i path solo `ScalarRule`;
  le query entrambe. Il planner payload runtime (`runtimePayloadPlanner()`)
  aggiunge la nuova `PersonalDataRule` (sezione 3); path, query e il planner
  payload usato dal PST no.
- `send\src\main\java\it\pagopa\send\common\infrastructure\contract\SendFuzzingProfile.java`
  usa la stessa `ScalarRule`: per questo la generazione PII non va in
  `ScalarRule` ma in una regola registrata solo nel profilo Interop.
- `interop\src\main\java\it\pagopa\interop\common\infrastructure\config\FuzzingConfig.java`
  costruisce gli engine usando quei planner.
- `interop\src\main\java\it\pagopa\interop\common\infrastructure\contract\InteropHttpContractValidator.java`
  aggiunge identita' e controllo del canale, non la logica di fuzzing.
- `PST\PstGenerator.java` usa gli stessi planner e resolver di validita',
  ma legge gli status e gli override dal proprio YAML.
  Non legge automaticamente gli override scritti nella DSL dei test.

## 3. Generazione in `common` e isolamento di SEND

Aggiungere gli otto valori in `FUZZ\FuzzScenario.java`. Le mutazioni **non** vanno in `ScalarRule`, che è condivisa con `SendFuzzingProfile`: creare in `FUZZ` una nuova regola `PersonalDataRule`, generica e senza dipendenze da Interop, che produce le otto mutazioni sui soli nodi `String`. Registrarla **solo** nel planner payload runtime di `InteropFuzzingProfile` (`runtimePayloadPlanner()`, usato da `FuzzingConfig`), non in `payloadPlanner()` letto dal PST; path e query non la usano, coerentemente con l'esclusione dei parametri di ricerca. `ScalarRule` e `SendFuzzingProfile` restano invariati. Usare un unico catalogo di campioni e un unico assemblatore, riusabili anche dal glue Cucumber dell'import (sezione 14); non introdurre otto classi `FuzzRule`. La mutazione resta `REPLACE`:

```java
return replace(scenario, sample + " " + RandomUtils.randomAlphanumericName("PD", 15));
```

### Completezza delle policy e isolamento di SEND

Mantenere invariato il controllo di completezza di `DefaultHttpContractPolicy.Builder.build()`: ogni valore di `FuzzScenario` deve avere un'aspettativa oppure uno skip esplicito. Non introdurre skip impliciti o eccezioni opt-in nel controllo condiviso: una policy incompleta deve continuare a fallire. Anche il controllo di completezza degli YAML PST resta invariato; il relativo adeguamento è descritto nella sezione 6.

La regola PII separata non è registrata in `SendFuzzingProfile`, quindi SEND non genera le nuove mutazioni: è questa la barriera che isola SEND, protetta dal test di guardia `SendFuzzingProfilePersonalDataTest`. L'unica policy SEND da adeguare è `send\src\main\java\it\pagopa\send\stream\infrastructure\config\StreamLegacyApiContractConfig.java`: elenca gli scenari singolarmente, quindi senza `.skipScenario(PersonalDataSample.scenarios())` l'aggiunta dei nuovi valori farebbe fallire `build()`. `BffApiContractConfig` e `NationalRegistriesApiContractConfig` di SEND assegnano uno status a `FuzzScenario.values()` e restano complete senza modifiche: per ridurre l'impatto su SEND non ricevono skip difensivi.

Nessuna attesa o comportamento degli scenari SEND preesistenti cambia. Se in futuro la regola venisse registrata per errore nel profilo SEND, il test di guardia fallirebbe.

**Regressioni SEND locali.** `SendFuzzingProfilePersonalDataTest` verifica che nessuno scope del profilo SEND generi scenari PII. `StreamLegacyPolicyPersonalDataTest`, tramite l'helper `SendPolicyPersonalDataAssertions`, verifica che la policy StreamLegacy escluda gli otto scenari senza cambiare le attese esistenti. Non effettuano chiamate HTTP.

### Valore mutato

Il **valore mutato** termina con ` PD-` e 15 caratteri alfanumerici casuali. Generare l'ID a ogni mutazione, inclusa la ricostruzione runtime, senza alterare campione, dominio, punteggiatura o checksum. La lunghezza fissa evita variazioni nei controlli `Size`. La riduzione del rischio di collisione è sufficiente: non si pretende unicità assoluta. Nei test locali **non** confrontare fra loro due valori casuali (per esempio "il valore cambia fra due costruzioni"): l'esito dipenderebbe dal caso e una collisione, per quanto rara, renderebbe il test instabile. Verificare invece il formato (` PD-[A-Za-z0-9]{15}$`) e la diversità da un valore fisso noto. Il suffisso deve rientrare nel limite del campo (anche 60 caratteri per alcuni nomi) e non introdurre nuove rilevazioni né impedire quella attesa. Se il valore completo è invalido, correggere la fixture: un rifiuto di lunghezza non è evidenza PII.

`PersonalDataRule` produce una sola mutazione per coppia scenario/target `String`. Non modificare la generazione su altri tipi o le mutazioni esistenti: `ScalarRule.stringMutations()` resta a 7. L'identità di rebuild è **scope + target + scenario**. Non usare il suffisso nella chiave o nel display name.

`JacksonMutationValidityResolver` non viene modificato: ogni target PII ammesso riceve un'aspettativa esplicita da `PersonalDataContractSupport`, che ha la precedenza sull'inferenza di validità, e il PST non genera casi PII (sezione 6). Se in futuro si abilitassero target PII senza aspettativa esplicita, l'inferenza potrebbe dedurre `VALID` dal solo rispetto dei vincoli testuali: in quel caso estendere agli otto scenari il ramo `UNKNOWN` già usato per XSS, SQL e URL injection.

## 4. Selezione per endpoint e aspettative HTTP

Il core del fuzzing non conosce i dati personali. Espone un meccanismo generico: `HttpContractPolicy.Builder.onlyOnDeclaredTargets(List<FuzzScenario>)` marca alcuni scenari come **chiusi per default**. `ContractCasePlanner.planScope()` pianifica uno scenario chiuso solo sui target per cui l'invocazione dichiara un'aspettativa specifica con il già esistente `.targets(scenario, expectation, targets)`, e lo scarta altrove prima di risolvere l'aspettativa e creare i `DynamicTest`. Gli skip di policy e i casi degli scenari non chiusi restano invariati. Un target dichiarato per uno scenario chiuso, non saltato, su cui il motore non genera alcun caso (per esempio un campo non `String`) fa fallire la factory, così un refuso non produce silenziosamente zero casi. Le policy Interop BFF e M2M v3 dichiarano `.onlyOnDeclaredTargets(PersonalDataSample.scenarios())`; le factory registrano un `.targets(...)` per ciascun campo e categoria, quindi la dichiarazione del target coincide con quella dell'aspettativa. Un futuro caso con le stesse esigenze si aggiunge alla policy, senza modificare il core. Il meccanismo è verificato in `common` da `HttpContractDeclaredTargetsTest` con uno scenario non PII.

Fuori dalla matrice della sezione 5 non devono comparire nuovi `DynamicTest`, richieste di mutazione o righe PST PII. Il motore può generare mutazioni intermedie poi scartate. Restano esclusi ricerche e parametri path/query, l'import (coperto dal Cucumber della sezione 14), flussi da template, descrizione del singolo descriptor/versione, altri campi e altre API. SEND non genera mutazioni PII grazie al proprio profilo (sezione 3). La modalità `authorization()` resta separata.

La chiusura per default resta necessaria anche con l'esclusione globale e i tag JUnit (sezioni 11 e 12): il tag seleziona le factory, il filtro JUnit gli scenari, ma solo i target dichiarati limitano i PII ai campi ammessi **dentro** la stessa factory (per esempio non `/technology` nel payload di `createEService()`).

### Assertion per categoria, campo e canale

Aggiornare `BffApiContractConfig`, `M2Mv3ApiContractConfig` e la policy v2 da introdurre, dichiarando esplicitamente le attese per gli otto scenari (sezione 3). Configurare la verifica specifica solo per gli otto scenari sui target ammessi, tramite override scenario/target dove necessario. Un solo `Consumer<Response>` deve verificare sia HTTP sia body; `scenarioStatus()` e `scenario()` per lo stesso enum non sono cumulabili nel medesimo builder. Lasciare invariate le attese di `REPLACED_WITH_NULL`, `REMOVED` e degli altri scenari, anche per la stessa operazione.

| Evidenza | Controllo ed esito |
| --- | --- |
| Ogni caso | HTTP `400` e almeno un item di `errors[]` con `code` esattamente `001-0079`, senza dipendere dall'indice. Un `400` generico non basta. |
| BFF arricchito | In `userMessage`, associare nella stessa clausola l'etichetta della categoria attesa al campo mutato. Le factory non inviano `Accept-Language` e verificano rigorosamente la copia italiana di default, anche per il template dedicato alla descrizione (stessa forma per un singolo campo). **Copertura inglese rinviata**: verificare la selezione della lingua con casi mirati, senza duplicare la matrice PII, e distinguere il ripiego sulla copia italiana dalla risposta generica. |
| M2M v3 arricchito | Nell'item `001-0079`, verificare campo e token esatto di categoria in `errors[].detail`, non nel `detail` generale. Non assumere l'ordine degli item, né cercare `fieldId`, `detectedCategories` o `userMessage` pubblici. Il testo tecnico non segue `Accept-Language`. |
| Fallback generico documentato | Con status e codice corretti e la forma generica attesa per il canale, il test resta `PASSED` per il rifiuto. Emettere `classificazione non verificata` con operazione, campo e scenario, senza il valore inviato. Non conteggiarlo come evidenza di classificazione. |
| Risposta non conforme | Fallire per status/codice mancanti, Problem pubblico malformato, testo non riconosciuto o arricchimento con campo o categoria errati. Non reinterpretare questi casi come fallback valido. |

**Perché verificare il campo.** HTTP `400` e il codice `001-0079` sono identici per `name` e `description`: confermano il rifiuto, ma non indicano quale campo correggere. Se il campione è nella descrizione e il messaggio arricchito indica il nome, il rifiuto è corretto ma l'indicazione è sbagliata. `EServicePersonalDataField` rappresenta il campo atteso dall'asserzione, non uno stato del tentativo. Nell'import Cucumber lo stesso valore identifica anche la chiave JSON da mutare.

**Forma del fallback generico: segnaposto.** Il testo esatto del fallback non è ancora disponibile: per il BFF serve la copy generica italiana (catalogo `error-messages.csv` di `interop-be-monorepo` o una risposta reale; quella inglese quando verrà coperta), per M2M il `detail` dell'item `001-0079` in fallback. La prima implementazione usa **costanti segnaposto** raccolte in un solo punto per canale, con un commento che dichiari che i valori reali saranno recuperati in fase di esecuzione. Finché restano segnaposto, nessuna risposta reale li soddisfa: un fallback reale farà fallire il caso come "risposta non conforme", e il valore osservato andrà usato per sostituire il segnaposto. Non allargare il controllo (per esempio accettando qualunque testo) per farlo passare.

Si assume che il feature flag sia attivo e il detector disponibile nell'ambiente. In caso di fail-open o flag spento il rifiuto può mancare: il caso fallisce, e la diagnosi deve distinguere un prerequisito ambientale mancante da un difetto dimostrato del contratto. `ContractReportBuilder` e `OpenTestReportParser` hanno un unico esito per test; l'eventuale sottostato strutturato per la classificazione è rinviato.

### Refactor pianificati dopo la revisione Cucumber e contract test

**Stato:** tipo dei campi unificato e controllo locale di coerenza aggiunto. Restano invariati il matcher condiviso, le verifiche specifiche di canale e il perimetro delle suite. La conferma dei testi di fallback resta aperta.

1. **Un solo tipo per i campi e-service.** Sostituire `PersonalDataContractSupport.Field` con `EServicePersonalDataField` e usare `property()` per il nome pubblico del campo. Eliminare la conversione `valueOf(field.name())`: `name` e `description` hanno lo stesso significato nei due percorsi e due enum possono divergere senza un errore di compilazione.
2. **Controllare la coerenza delle categorie e delle fixture.** Estendere `EServicePersonalDataFeatureTest` con una verifica locale che confronti le categorie del catalogo `PersonalDataSample` con `EServicePersonalDataCategory` e i binding Gherkin. Per ciascuna delle otto coppie del PATCH, verificare che il testo letterale della descrizione contenga il campione base della categoria dichiarata nel relativo `Then`; mantenere il controllo delle 16 combinazioni campo/categoria dell'import. Così una modifica al catalogo non lascia una fixture obsoleta nella feature. Tenere i testi del PATCH leggibili e letterali nel Gherkin, senza dipendenze del glue da `FuzzScenario` o dalla DSL e senza aggiungere il suffisso del fuzzing al PATCH Cucumber.
3. **Preservare il riuso già presente e le differenze di canale.** Mantenere `PersonalDataProblem` per la struttura del Problem, lo status e il codice, e un solo matcher BFF (`BffPersonalDataProblemValidator`) per `userMessage`. M2M, incluso `M2Mv3EServiceContractTest`, continua a verificare campo e token di categoria in `errors[].detail`: non deve dipendere dalle label BFF. Il PATCH BFF ha una sovrapposizione voluta sul rifiuto: il contract test verifica la risposta per campo, Cucumber verifica anche che la descrizione persistita resti invariata. L'import resta solo Cucumber; non aggiungere factory né cambiare la selezione delle suite.
4. **Trattare il fallback come decisione separata dal refactor.** Sostituire i segnaposto dei contract test solo dopo aver confermato la forma esatta per il canale e le operazioni interessate. Fino ad allora un fallback reale non passa; dopo la conferma potrà attestare il rifiuto, non la classificazione. Nei due scenari Cucumber resta obbligatorio il messaggio arricchito, come concordato nella sezione 13.

## 5. Operazioni da coprire e interventi in Interop

Un caso per campo e categoria. Quando l'operazione ammette due campi, mutarne uno e mantenere valido l'altro. Usare e-service ordinari e fixture bozza/pubblicate secondo il flusso. Confermare i pointer `/name` e `/description` sul DTO o sul modello dell'archivio, non dedurli dal solo URL.

| Canale | Metodo e path relativo | Campo/i | Punto di intervento |
| --- | --- | --- | --- |
| BFF | `POST /eservices` | `name`, `description` | `TEST\BffEServiceContractTest.java`, `createEService()` |
| BFF | `PUT /eservices/{eServiceId}` | `name`, `description` | `updateEServiceById()` |
| BFF | `PATCH /eservices/{eServiceId}` | `name`, `description` se presenti | `patchUpdateEServiceById()` |
| BFF | `POST /eservices/{eServiceId}/name/update` | `name` | `updateEServiceName()` |
| BFF | `POST /eservices/{eServiceId}/description/update` | `description` | `updateEServiceDescription()` |
| M2M v3 | `POST /eservices` | `name`, `description` | `createEService()` |
| M2M v3 | `PATCH /eservices/{eserviceId}` | `name`, `description` se presenti | `updateDraftEService()` su bozza |
| M2M v3 | `PATCH /eservices/{eserviceId}/name` | `name` | `updatePublishedEServiceName()` |
| M2M v3 | `PATCH /eservices/{eserviceId}/description` | `description` | `updatePublishedEServiceDescription()` |

Con un caso per ciascuna categoria per coppia operazione/campo: BFF 8 coppie (64 casi), M2M v3 6 coppie (48): **112 casi logici**, non un risultato misurato. Varianti aggiuntive di seed o lingua possono aumentare il totale.

**Tag delle factory.** Annotare con `@Tag("work-item:QA-19839")` **solo** i metodi `@TestFactory` della matrice: le cinque factory BFF e le quattro factory M2M v3. Non annotare le classi intere: le altre factory della stessa classe non devono essere selezionate dal runner PII (sezione 12), così non ne viene eseguito nemmeno il setup. Il formato `work-item:<chiave>` segue il precedente di `QA17458SuiteTest`.

**Factory M2M come contract test completi (da ridiscutere).** Come le BFF, le factory M2M eseguono l'intera matrice fuzz: in NRT tutte le mutazioni tranne le PII (esclusione globale), nel runner PII solo le PII. Non si usano tag di esclusione dedicati né filtri di scenario nella DSL. Dove la policy v3 (`201`) non coincide con l'operazione, la factory dichiara override locali, come la PATCH BFF: per `updateDraftEService` (successo `200`) `REMOVED` su `name`/`description` → `200`, `REPLACED_WITH_NULL` → `400`. La scelta va ridiscussa se le factory M2M in NRT risultassero onerose o instabili.

**Import BFF.** `POST /import/eservices` **non** ha contract test PII: è coperto dal test Cucumber della sezione 14. Nessuna nuova factory, nessun tag di factory e nessuna riga PST PII per questa operazione.

**M2M.** `M2Mv3EServiceContractTest` è implementato. Le factory v3 di agreement e download interfaccia template non coprono queste operazioni. Il framework Interop non supporta M2M v2 e l'aggiunta del supporto e dei relativi test è fuori dal perimetro di questo lavoro. Confermare dalle specifiche e dagli adapter i prerequisiti di stato dei flussi dedicati e gli status di successo di ciascuna operazione (in v3 la policy usa `201`, la PATCH di bozza risponde `200`).

## 6. PST e compatibilità YAML

Gli adeguamenti PST sono distinti in due set. **Per questa implementazione si procederà solo con il set A**; il set B è escluso e rinviato. Questa distinzione evita di confondere la compatibilità tecnica della configurazione con la generazione di righe PII semanticamente corrette.

### Set A — irrinunciabile per mantenere caricabili le configurazioni

`PstConfig.fromYaml()` richiede uno status per **ogni** valore di `FuzzScenario`, anche se il profilo non genera quello scenario: lo skip nelle policy HTTP SEND non modifica il PST. Dopo l'aggiunta degli otto scenari all'enum, aggiungere i relativi status sotto `scenarioStatus` a tutti gli YAML PST effettivamente usati con il `common` aggiornato:

- `interop\src\test\resources\pst\bff.yaml`;
- `interop\src\test\resources\pst\m2m-v3.yaml`;
- `pst-maven-plugin\src\it\pst-e2e\src\test\resources\pst\widget.yaml`.

Censire e comunicare l'adeguamento anche ai consumer con YAML esterni; non assumere che siano compatibili senza aggiornamento. Nel repository esaminato non risultano YAML PST di SEND. Non rimuovere le voci precedenti.

```yaml
REPLACED_WITH_EMAIL: 400
REPLACED_WITH_TAX_CODE: 400
REPLACED_WITH_VAT_CODE: 400
REPLACED_WITH_IBAN: 400
REPLACED_WITH_CREDIT_CARD: 400
REPLACED_WITH_PHONE_NUMBER: 400
REPLACED_WITH_CIE: 400
REPLACED_WITH_DRIVER_LICENSE: 400
```

Per Interop, `400` è l'attesa PII concordata; nel set A questo valore soddisfa il requisito di completezza della configurazione e non implica che il generatore crei già righe PII. Nella fixture widget gli stessi status soddisfano soltanto la completezza tecnica: `FixtureFuzzingProfile` non registra le nuove regole e quindi non definiscono un contratto PII per widget.

Correggere inoltre la lacuna preesistente in `m2m-v3.yaml`: manca `REPLACED_WITH_URL_INJECTION`, già presente nell'enum e richiesto da `PstConfig.fromYaml()`. Aggiungere lo status `400`, coerente con la policy runtime M2M. Senza questa correzione, la generazione con `m2m-v3.yaml` è già bloccata oggi, indipendentemente dagli scenari PII.

Aggiornare i test locali di `common` che verificano il parsing delle configurazioni e l'equivalenza della pipeline — in particolare `PstConfigTest` e `PstPipelineEquivalenceTest` se usano mappe complete — alle nuove voci di scenario. Verificare anche la fixture `widget.yaml` tramite il test di integrazione del plugin che la carica.

Questo set non richiede modifiche a `PstGenerator`, `PstScenario`, `PstOverride`, `PstReportView` o al plugin PST: si limita agli YAML e ai test di compatibilità/configurazione. Non modifica il comportamento di SEND.

### Set B — rinviato, per generare PST PII semanticamente corretti

Il set B sarà necessario solo se si vorrà che il PST contenga effettivamente righe per le mutazioni PII. In quel caso occorrerà:

1. generare mutazioni PII nel planner del profilo solo sui campi testuali previsti;
2. introdurre in `PstConfig` un'allowlist esplicita, chiusa per default, per `operationId` reale, scope e pointer, e applicarla in `PST\PstGenerator.java`/`planScope()` prima della risoluzione e della creazione di `PstScenario`;
3. validare operazioni ignote o non selezionate, duplicati e pointer rispetto a schema e seed, distinguendo un campo opzionale omesso da un refuso; preservare il significato degli override esistenti;
4. fare in modo che `JacksonMutationValidityResolver` classifichi le mutazioni PII come `UNKNOWN` quando il valore mutato rispetta i vincoli del campo, mantenendo il comportamento corrente quando li viola;
5. verificare status atteso `400` e confrontare runtime e PST sulle tuple operazione/scope/target/scenario/status, non sui suffissi. La fixture widget non dovrà produrre righe PII finché il suo profilo non le registra esplicitamente.

Il PST non eredita la DSL o i filtri JUnit. L'import resta fuori dai contract test (sezione 14): non occorrono righe PST PII per `importEService`, né sorgenti logiche per il contenuto di `configuration.json`; il PST continua a coprire solo i casi esistenti sul body `FileResource` (`filename`, `url`).

### Esecuzione della generazione

La generazione PST di questi YAML non è eseguita automaticamente dalla normale build: `pst:generate` va invocato esplicitamente, ad esempio dalla directory `interop` con il comando documentato in `docs\guides\contract\pst-generator.md`. Il workflow `dispatch-pst.yml` del repository attiva invece un generatore Python nel repository `pagopa/pn-b2b-client`; non esegue `pst:generate` e non consuma questi YAML. Il test CI del plugin che carica `widget.yaml` resta una verifica di compatibilità, non una generazione dei PST Interop.

### Disallineamenti gia' presenti, da non attribuire alla nuova modifica

- `m2m-v3.yaml` non contiene attualmente `REPLACED_WITH_URL_INJECTION`,
  gia' presente nell'enum. Il caricamento completo e' quindi gia' bloccato:
  il set A lo aggiunge con status 400, coerente con la policy runtime M2M.
- `bff.yaml` assegna 403 a URL injection, mentre la policy BFF runtime
  la assegna a 400. Entrambi gli YAML assegnano 400 a nil UUID,
  mentre le policy runtime corrispondenti usano 404.
- SQL injection e' skipped nel runtime Interop ma compare negli YAML PST.
  Lo schema PST corrente non esprime quello skip.

La coerenza semantica dei PST per tutti gli otto scenari PII appartiene al set B
e resta rinviata. Il set A risolve soltanto la compatibilita' di caricamento;
non dichiara equivalenti le attese PST e runtime. L'eventuale riallineamento
generale delle discrepanze preesistenti e' un'attivita' distinta.

## 7. Componenti da lasciare invariati

Non cambiare `ScalarRule`, `NullAndMissingRule`, `FuzzMutationKind`, l'applier Jackson, gli adattatori generici di trasporto o il frontend. **SEND non deve subire cambiamenti di comportamento**: `SendFuzzingProfile` resta invariato e le sole modifiche previste nel modulo sono lo skip nella policy StreamLegacy e le relative regressioni locali, come nella sezione 3. Generare il client v2 tramite il build del modulo, senza modificare a mano client/DTO. Non introdurre un nuovo renderer PST o una nuova classificazione nel report dei contract test per questo intervento.

**Step Cucumber.** Gli step esistenti mantengono il loro comportamento; quando serve se ne aggiungono di nuovi (come nella sezione 13). Se si ritenesse utile modificare uno step esistente, prima cercare alternative e poi, in mancanza, segnalarlo e farlo approvare prima di intervenire.

## 8. Verifiche da aggiungere

| Livello / classe | Regressioni richieste |
| --- | --- |
| Nuovo `PersonalDataRuleTest`, `ScalarRuleTest`, `DefaultFuzzEngineTest` | Otto `REPLACE` distinti su `String` dalla nuova regola, nessuna su altri tipi; `ScalarRule` invariata (7 mutazioni stringa). Verificare il campione esatto e ` PD-[A-Za-z0-9]{15}$` su root e nodi annidati, liste e mappe, senza alterare il baseline. Nessun confronto fra due valori casuali. |
| `InteropFuzzingProfile` / `SendFuzzingProfile` | Il payload planner Interop include la nuova regola, path e query no; il profilo SEND non genera alcuno scenario PII. |
| `DefaultHttpContractPolicy` / policy SEND | L'assenza di uno scenario qualsiasi, PII compresi, fa ancora fallire `build()`; uno skip esplicito soddisfa la completezza. Costruire localmente la policy StreamLegacy: gli otto PII risultano skipped e le attese e gli skip precedenti restano invariati, inclusi 400/403/404. |
| `HttpContractDeclaredTargetsTest` (nuovo, con uno scenario non PII), `HttpContractValidatorCaseGenerationTest`, `HttpContractValidatorPrecedenceTest`, `HttpContractValidatorPolicyTest` | Fixture locale con engine reale e `RecordingOper`: scenario chiuso assente senza target dichiarati e presente solo sui target dichiarati, anche con campo omonimo in altri scope; errore su target dichiarato senza casi; scenario chiuso e saltato ignorato; override e casi null/rimozione invariati. |
| `HttpContractValidatorSupplierSemanticsTest` | Rebuild con engine reale, baseline fresco, unico match target/scenario, formato del valore effettivamente inviato, autenticazione e isolamento parallelo invariati. |
| Nuovi test locali delle assertion | Tutte le categorie e i due campi; BFF solo copia italiana, incluso il template dedicato, e rifiuto della copia inglese; M2M v3 (v2 quando introdotta) e ordine degli item variato; codice mancante/errato, Problem inatteso, categoria o campo errati, fallback generico valido con diagnostica distinta. Usare una risposta con più campi per escludere match della categoria sul campo sbagliato. |
| `PstConfigTest`, `PstPipelineEquivalenceTest` e test d'integrazione del plugin | Set A: verificare che l'omissione di ciascuno degli otto status renda incompleta la configurazione, che gli YAML aggiornati si carichino e che `m2m-v3.yaml` contenga anche `REPLACED_WITH_URL_INJECTION: 400`; includere `widget.yaml` nel test d'integrazione che lo carica. Mantenere il controllo di assenza di righe PII per widget e `importEService`. Aggiornare le mappe complete e le aspettative di fixture necessarie, compreso lo status esplicito 400 nel test di equivalenza che oggi usa `400 + ordinal()`. Non aggiungere in questo intervento test di allowlist PST, parità runtime/PST o generazione di righe PII: sono set B. |
| Suite / launcher (`PersonalDataSuiteSelectionTest`, test di guardia) | Configurazione reale: esclusione globale, runner contract e suite mista elencano esattamente gli scenari di `PersonalDataSample`; factory taggate attese. Con vere `@Suite` e un fixture locale: run ordinario senza PII; runner dedicato con le sole factory taggate e i soli scenari PII, senza invocare le factory non taggate. |

### Diagnostica con suffisso casuale

`HTTP\HttpContractFailureDiagnostics.java` stampa `mutationValue` dalla
mutazione pianificata, mentre `payload` e `pathParams` derivano dalla richiesta
effettiva. Con un suffisso rigenerato i due valori possono differire.
Inoltre oggi la diagnostica fuzz non stampa `queryParams`.

Non e' un motivo per modificare l'identita' dei casi o rimuovere i supplier.
Se si interviene sulla diagnostica per rendere tracciabili questi scenari,
fare una modifica separata e mirata: riportare il valore runtime effettivo,
distinguendolo da quello pianificato, e includere lo scope query.
Verificarlo con una failure locale intenzionale.
Non affermare che il `mutationValue` attuale sia sempre quello inviato.

Usare esclusivamente i campioni sintetici concordati o proposti:
richieste, risposte, log e report possono contenere il testo della mutazione.
Non ricavare fixture da tenant, utenti o anagrafiche reali.

## 9. Sequenza di implementazione e verifiche operative

1. Censire specifiche, `operationId`, campi e seed; qualificare staticamente i campioni (provenienza sintetica, formato, lunghezza).
2. Aggiungere congiuntamente i valori dell'enum, `PersonalDataRule`, filtro chiuso runtime, attese Interop, skip nella policy SEND StreamLegacy e voci YAML necessarie secondo il set A, inclusa la fixture widget; aggiungere le regressioni locali e installare `common` aggiornato prima di verificare i consumer, SEND incluso.
3. Configurare e taggare le factory BFF esistenti, completare le factory M2M v3/v2 e il wiring mancante. Aggiungere l'esclusione globale, il runner e la verifica con launcher locale.
4. Implementare i test Cucumber delle sezioni 13 e 14, indipendenti dal fuzzing ma basati sul catalogo e sulle assertion BFF dei passi precedenti.
5. Verificare il caricamento delle configurazioni PST e, se si invoca `pst:generate`, trattarne l'output come copertura degli scenari gia' supportati: il set A non aggiunge righe PII. Separatamente, eseguire la sola suite PII con prerequisiti verificati in ambiente autorizzato. Registrare separatamente il rifiuto osservato e l'evidenza della classificazione.

Esempi PowerShell da usare dopo l'implementazione e la creazione dei nuovi test:

```powershell
mvn -o -q -f common\pom.xml "-Dtest=PersonalDataRuleTest,ScalarRuleTest,DefaultFuzzEngineTest,HttpContractDeclaredTargetsTest,HttpContractValidatorCaseGenerationTest,HttpContractValidatorPrecedenceTest,HttpContractValidatorSupplierSemanticsTest,HttpContractValidatorPolicyTest,PstConfigTest,PstPipelineEquivalenceTest,PstReportRendererTest,PstGenerationLauncherTest,ContractScenarioSelectionExtensionTest" test
mvn -o -q -f common\pom.xml -DskipTests install
mvn -o -q -f interop\pom.xml "-Dtest=InteropHttpContractValidatorTest,ArchitectureRulesTest" -Dcodegen.skip=true -Dexec.skip=true test
mvn -o -q -f send\pom.xml "-Dtest=SendFuzzingProfilePersonalDataTest,StreamLegacyPolicyPersonalDataTest" test
mvn -o -q -f pst-maven-plugin\pom.xml verify
```

I comandi aggiornati, con i nomi effettivi delle regressioni, sono nella sezione 0.5. I test SEND costruiscono il profilo e la policy StreamLegacy senza avviare suite live; la sola `test-compile` non rileva un errore di completezza a runtime. I flag di skip del codegen presuppongono sorgenti generati disponibili. Il test di integrazione del plugin usa Maven Invoker e richiede `verify`. Dopo aver installato il plugin, esempio di generazione PST senza eseguire test live:

```powershell
Push-Location interop
try {
    mvn -o -q pst:generate -Dpst.openapiExecution=generate-bff-client -Dpst.config=src\test\resources\pst\bff.yaml
} finally {
    Pop-Location
}
```

Per v3 usare `generate-m2m-v3-client` e `src\test\resources\pst\m2m-v3.yaml`; per v2 l'execution ID e lo YAML introdotti col client. Non lanciare `mvn test` indiscriminatamente su Interop. La sola chiamata a `.tests()` non è una prova offline quando i supplier creano risorse.

## 10. Criteri di accettazione e limiti dell'evidenza

- Tutti gli otto ID sono distinti; una mutazione per categoria e target con ID casuale in coda, nessuna regressione sui casi non PII. Riconciliare la matrice minima di 112 casi con quella effettiva: operazioni mancanti e campi non generati non contano come coperti.
- Runtime e PST non producono casi PII fuori perimetro. Il PST prova la pianificazione, non la risposta. Fixture locali e validità formale non provano il riconoscimento live del detector.
- L'import non produce `DynamicTest` né righe PST PII: è coperto dalle 16 righe dello Scenario Outline Cucumber della sezione 14, ciascuna con uno ZIP distinto.
- Ogni caso live dimostra `400` e `001-0079`; la risposta arricchita deve dimostrare anche campo e categoria. Un fallback generico valido resta `PASSED` per il rifiuto, **non** per la classificazione; dichiarare esplicitamente cosa non è verificato.

## 11. Esclusione globale e override JUnit

**Estensione JUnit.** `ContractScenarioSelectionExtension` è su develop con il contratto parametrico `contract.fuzz.scenarios.include`/`.exclude`, globale o per suite.

La configurazione in `interop\src\main\resources\junit-platform.properties` esclude gli otto scenari per default:

```properties
contract.fuzz.scenarios.exclude=REPLACED_WITH_EMAIL,REPLACED_WITH_TAX_CODE,REPLACED_WITH_VAT_CODE,REPLACED_WITH_IBAN,REPLACED_WITH_CREDIT_CARD,REPLACED_WITH_PHONE_NUMBER,REPLACED_WITH_CIE,REPLACED_WITH_DRIVER_LICENSE
```

`-D` può sovrascrivere il file e `@ConfigurationParameter` su `@Suite` può sovrascrivere il valore ereditato. La precedenza è **per chiave**, senza merge: una suite che ridefinisce `exclude` deve ripetere gli otto scenari se non vuole eseguirli. `NrtStandardSuiteTest` non ridefinisce né `include` né `exclude`: eredita l'esclusione globale solo se questa è configurata. `WithoutStringRelatedRulesContractSuiteTest` ridefinisce `exclude`: è stata adeguata ripetendo gli otto scenari PII, altrimenti li eseguirebbe. `UrlInjectionAndEmptyStringContractSuiteTest` azzera `exclude` ma include solo due scenari non PII, quindi non esegue i PII. `include=""` e `exclude=""` azzerano il rispettivo filtro; anche un valore di soli spazi è vuoto, mentre nomi ignoti o elementi vuoti in una lista non vuota sono errori. Uno scenario in entrambe le liste effettive fa fallire la factory prima dell'invocazione. L'inclusione non vuota rimuove i test non marcati con warning; la sola esclusione li conserva. Con autodetection attiva, la presenza di un parametro, anche vuoto, richiede `Stream<DynamicTest>` e non ammette `DynamicContainer`.

Il filtro è lazy sul risultato di `.tests()`: non evita setup, supplier, generazione intermedia né risoluzione delle attese. Per non eseguire il setup di factory estranee si usa il tag della sezione 12, che seleziona i metodi prima dell'invocazione. Il filtro non può riattivare `skipScenario()` (che elimina anche l'aspettativa), non filtra per target e non influenza il PST. Per questo la selezione per JUnit è indipendente dalla chiusura sui target dichiarati della sezione 4: l'`exclude` decide **se** i PII vengono eseguiti in una suite, la chiusura decide **su quali campi**.

L'uso del risultato trasformato dell'interceptor è stato verificato con Jupiter 6.0.3, ma non è una garanzia esplicita dell'API. Mantenere la regressione via launcher negli aggiornamenti di JUnit/Spring Boot. Il marcatore deve delegare l'esecuzione originale, senza cambiare display name o sorgente del test; evitare stato globale o per thread per trasmettere la selezione.

## 12. Runner per i soli casi PII

Il runner dedicato è `interop\src\test\java\it\pagopa\interop\suite\PersonalDataContractSuiteTest.java`. La selezione combina due filtri indipendenti:

- **tag** `work-item:QA-19839` (sezione 5): sceglie i soli metodi `@TestFactory` della matrice, prima della loro invocazione, quindi senza eseguire setup di factory estranee anche se stanno nella stessa classe;
- **scenari** `include` con gli otto PII ed `exclude` vuoto: dentro le factory scelte tiene solo i casi PII, che la chiusura sui target dichiarati (sezione 4) limita ai campi ammessi.

Forma (la classe reale espone gli otto nomi nella costante `PII_SCENARIOS`, riusata dalla suite mista):

```java
@Suite
@GenerateContractReport
@IncludeEngines("junit-jupiter")
@SelectPackages("it.pagopa.interop.suite.contract")
@IncludeTags("work-item:QA-19839")
@ExcludeTags({"wait_for_qa", "ignore"})
@ConfigurationParameter(key = "junit.jupiter.extensions.autodetection.enabled", value = "true")
@ConfigurationParameter(key = "contract.fuzz.scenarios.exclude", value = "")
@ConfigurationParameter(key = "contract.fuzz.scenarios.include", value =
        "REPLACED_WITH_EMAIL,REPLACED_WITH_TAX_CODE,REPLACED_WITH_VAT_CODE,REPLACED_WITH_IBAN,"
        + "REPLACED_WITH_CREDIT_CARD,REPLACED_WITH_PHONE_NUMBER,REPLACED_WITH_CIE,REPLACED_WITH_DRIVER_LICENSE")
public class PersonalDataContractSuiteTest { }
```

Includere **solo** l'engine `junit-jupiter`: il tag `work-item:QA-19839` è usato anche dai test Cucumber delle sezioni 13 e 14. Per eseguire insieme Cucumber e contract test PII esiste `interop\src\test\java\it\pagopa\interop\suite\PersonalDataSuiteTest.java`: include entrambi gli engine, seleziona le feature espanse e il package dei contract test per lo stesso tag e ripete i parametri `include`/`exclude` di questo runner. Gli scenari Cucumber marcati `@wait_for_qa` restano esclusi finché il tag non viene rimosso. Per eseguire solo il test Cucumber, selezionare l'engine `cucumber` e le feature pertinenti.

`exclude=""` annulla le esclusioni ereditate; l'inclusione esplicita limita comunque il runner ai soli otto scenari. Non introdurre gruppi o duplicare le factory. Verificare localmente l'override tramite vere suite; lanciare `-Dtest=PersonalDataContractSuiteTest` o l'equivalente IDE solo nell'ambiente autorizzato e con `common` aggiornato.

## 13. Piano Cucumber BFF — `ESERVICE_DPIA_01` (QA-19839)

[`ESERVICE_DPIA_01` in `eservice-update.feature`](../../../interop/src/main/resources/feature/eservice/eservice-update.feature#L5) è uno **Scenario Outline con una riga per categoria**: ogni riga crea il proprio e-service ordinario con descrittore in bozza, tenta una sola modifica della descrizione, verifica il rifiuto e rilegge la risorsa BFF confrontando la descrizione con quella iniziale. Così l'esito di ciascuna categoria non dipende dalle altre: un fallimento non nasconde le verifiche successive e non contamina lo stato di partenza. Il `nome` della tabella è reso univoco a runtime, quindi le otto righe possono essere eseguite in parallelo. Nome e cognome non rientrano nel vocabolario concordato. È un test di comportamento BFF separato da `DynamicTest`, filtri JUnit del fuzzing e generazione PST.

**Verifiche locali per le sezioni 13 e 14:** [`EServicePersonalDataFeatureTest`](../../../interop/src/test/java/it/pagopa/interop/common/eservice/infrastructure/cucumber/EServicePersonalDataFeatureTest.java) controlla espansione, binding e coerenza delle fixture; [`BffEServicePersonalDataTest`](../../../interop/src/test/java/it/pagopa/interop/bff/eservice/infrastructure/BffEServicePersonalDataTest.java) verifica il contenuto dello ZIP e le asserzioni BFF su risposte simulate.

**Decisione per le sezioni 13 e 14:** per ora Cucumber richiede il messaggio italiano arricchito, oltre a `400` e `001-0079`. I fallback generici non passano finché non sarà confermata la copia esatta per PATCH e import. Prima della prova live autorizzata va confermata anche la natura sintetica delle fixture candidate della sezione 1.

### 13.1 Step esistenti: cosa riusare

**Controllo negativo per la categoria carta di credito.** Lo scenario separato [`ESERVICE_DPIA_02`](../../../interop/src/main/resources/feature/eservice/eservice-update.feature) usa il riferimento `0000000000000001`, una sequenza di 16 cifre che non supera Luhn. Il contesto testuale (`Riferimento di prova:`) è lo stesso della fixture carta di credito. Il test richiede che il PATCH riesca e che la rilettura dal BFF restituisca esattamente la nuova descrizione, senza controllare l'assenza di `001-0079`. Il confronto verifica che la lunghezza, da sola, non provochi il blocco; non dimostra quale regola interna usi il detector.

I percorsi Java qui sotto sono relativi a `interop/src/main/java/it/pagopa/interop`. La feature [`eservice-update-metadata.feature`](../../../interop/src/main/resources/feature/eservice/eservice-update-metadata.feature) è il riferimento per setup, alias, ruolo e aggiornamento dei metadati.

| Passaggio | Glue esistente e decisione |
| --- | --- |
| Creare la bozza | **Riusare** `Given i seguenti e-service in bozza:` in `common/eservice/infrastructure/cucumber/EServiceCreationJourneySteps.java` (`prepareEServicesForPublication`). La tabella accetta `alias`, `erogatore`, `nome` e `descrizione` tramite `EServicePreparationConfiguration` e relativo mapper. Il Journey crea come admin dell'erogatore; `BffEServiceGateway.createEService()` crea l'e-service ordinario, acquisisce il descrittore iniziale e registra l'alias. Fissare una descrizione iniziale neutra. Se si vuole dichiarare esplicitamente lo stato del descrittore in Gherkin, è già disponibile `And la versione 1 dell'e-service "ES-1" del Comune di Milano in bozza` in `EServiceLifecycleJourneySteps` con `EServiceDescriptorParameterTypes`; non serve un altro step di creazione. |
| Tentare la modifica | **Riusare** `un {userRole} di/del {tenant} tenta la modifica dei metadati dell'e-service {string}:` in `common/eservice/infrastructure/cucumber/EServiceMetadataUpdatesSteps.java` (`tryUpdateMetadata`). Una sola riga `descrizione` nella tabella `campo/valore` passa il corpo completo al comando attraverso `EServiceMetadataUpdateConfigurationMapper`. Il `When` è sempre lo stesso, senza step per categoria; il valore non va generato dal binding né sostituito con `%last-used`. Lo step esistente con `{int}` genera un testo casuale di lunghezza data e non è equivalente. Lo step `richiede la modifica` segue il percorso di successo e non va usato per i rifiuti. |
| Verificare il rifiuto | `shouldFailToUpdateMetadata()` nella stessa classe è il precedente per separare azione e verifica, ma `BffEServiceGateway.shouldFailToUpdateEServiceMetadata()` asserisce solo lo status. `INVALID_DATA` o `NOT_ALLOWED` produrrebbero un falso positivo per un `400` estraneo alla prevenzione. **Aggiungere** un `Then` specifico con categoria attesa nello stesso file, senza cambiare il significato degli step negativi esistenti. Gli step di snackbar WEB non sono equivalenti. |
| Verificare la descrizione finale | `assertMetadataUpdatedAndOtherDataPreserved()` nella stessa classe legge l'`EntityStore` e considera i valori richiesti come attesi. Non è una prova di persistenza dopo un tentativo fallito. Inoltre `tryUpdateMetadata()` sovrascrive `initialEService` a ogni invocazione. **Aggiungere** un'asserzione che rilegga il BFF e confronti la descrizione con il valore fissato nel `Given`, non con lo snapshot dell'ultimo tentativo o con la sola cache. |

La tabella riutilizza lo step esistente e trasmette il corpo della descrizione senza introdurre un binding `{string}` o DocString. Forma attuale:

```gherkin
Scenario Outline: [ESERVICE_DPIA_01] I dati personali di categoria <categoria> non vengono salvati nella descrizione
  Un erogatore prova a inserire dati personali nella descrizione di una bozza.
  Il sistema gli segnala la categoria rilevata e lascia intatta la descrizione già salvata.

  Given i seguenti e-service in bozza:
    | alias | erogatore        | nome                 | descrizione                             |
    | ES-1  | Comune di Milano | Servizio di collaudo | Descrizione iniziale senza dati privati |
  When un admin del Comune di Milano tenta la modifica dei metadati dell'e-service "ES-1":
    | campo       | valore   |
    | descrizione | <valore> |
  Then la modifica della descrizione dell'e-service viene rifiutata per dati personali di categoria <categoria>
  And la descrizione persistita dell'e-service "ES-1" è ancora "Descrizione iniziale senza dati privati"

  Examples:
    | categoria      | valore                                    |
    | IT_FISCAL_CODE | Codice fiscale di prova: RSSMRA80A01H501U |
    # una riga per ciascuna delle otto categorie
```

Una riga di `Examples` per ciascuno di `IT_FISCAL_CODE`, `EMAIL_ADDRESS`, `IT_IBAN_CODE`, `IT_VAT_CODE`, `CREDIT_CARD`, `IT_PHONE_NUMBER`, `IT_CIE` e `IT_DRIVER_LICENSE`. Tenere la categoria attesa nel `Then`, non dedurla dal testo inviato. Usare esclusivamente campioni dimostrabilmente sintetici, entro i vincoli di lunghezza e verificati nella loro forma completa; il suffisso `PD-…` resta un requisito delle mutazioni di fuzzing, non una trasformazione implicita del `When`.

### 13.2 Interventi Java e verifiche

1. **Tentativo BFF.** Mantenere il percorso `EServiceMetadataUpdatesSteps.tryUpdateMetadata()` → `EServiceJourneyImpl.tryUpdateEServiceMetadata()` → `EServiceUseCase` → `BffEServiceGateway.tryUpdateEServiceMetadata()` → `BffEServiceRestClient.updateEServiceMetadata()`. Il RestClient invoca `patchUpdateEServiceById()`: `PATCH /eservices/{eServiceId}` con il solo `description`, non il `POST .../description/update` dedicato al flusso dopo la pubblicazione. Confermare in locale che il payload ometta gli altri campi e che il `400` resti disponibile in `LastApiResponseStore`. Se `.get()` tenta una deserializzazione incompatibile del Problem come `CreatedResource`, consumare la risposta raw nel ramo del tentativo, senza cambiare il percorso di successo e con una regressione sugli altri casi negativi. Non ritentare la scrittura.
2. **Rifiuto PII.** Il `Then` delega tramite `EServiceUseCase` al Gateway, che verifica l'ultima risposta registrata dalla `TestChain` nel `LastApiResponseStore` dello scenario. Lo stesso controllo è usato per l'import. Il `Then` deve seguire subito il `When`, senza chiamate HTTP intermedie che sovrascrivano la risposta. Il glue non interpreta il Problem HTTP e non conserva una seconda copia dell'esito.
3. **Evidenza sul rifiuto.** Per ciascun tentativo asserire HTTP `400` e almeno un `errors[].code` esatto `001-0079`, indipendentemente dall'ordine. Nel `userMessage` arricchito verificare che l'etichetta attesa e la descrizione siano nella stessa clausola del template italiano di default del **PATCH**. Un fallback generico, un messaggio con campo o categoria errati o un Problem invalido fanno fallire lo scenario senza riportare il valore inviato nella diagnostica dell'asserzione.
4. **Persistenza.** Aggiungere nella stessa classe il `Then`/`And` della descrizione persistita, con alias e valore iniziale espliciti. Delegare a un'asserzione applicativa che rilegga per ID tramite `EServiceUseCase.getEService()` → `BffEServiceGateway.getEService()` → `BffEServiceRestClient.readEService()` e confronti solo la descrizione. Il Gateway aggiorna l'`EntityStore`; lo step non legge una copia vecchia come risultato né riscrive la descrizione per ripristinarla. Il confronto è con la stessa fixture dichiarata in creazione, non con un valore catturato dopo una mutazione né con un polling che aspetti semplicemente di rivedere il valore vecchio. Eseguire la GET dopo gli otto `Then`, non al posto della verifica di ciascuna risposta.
5. **Selezione e prerequisiti.** Mantenere QA-19839 e `@channel:Given=BFF,When=BFF,Then=BFF`; prevedere `@clean-up` per riusare `EServiceHooks` sulle bozze create dallo scenario. `MetadataUpdateSuiteTest` è filtrata su QA-19036 e non seleziona questa feature: usare una selezione mirata per QA-19839 a partire da `feature-expanded`, verificando che il profilo includa davvero lo scenario. Prima della prova live autorizzata, verificare ruolo/proprietà, descrittore `DRAFT`, feature flag e disponibilità del detector. Una risposta di successo fa fallire il test; il fail-open documentato va indagato come possibile condizione ambientale, non contato come rifiuto.
6. **Accettazione locale e live.** In locale verificare parsing/espansione e binding senza chiamate remote, otto coppie con categorie distinte, inoltro della descrizione letterale, singola PATCH, assenza degli altri campi, esito associato al tentativo corretto e rilettura per lo stesso ID. Coprire con stub Problem arricchito valido, fallback generico respinto, codice assente, `400` estraneo, campo/categoria errati, successo inatteso, risposta di un tentativo precedente e GET con valore cambiato anche se la cache mostra ancora quello iniziale. In QA confermare il rifiuto classificato per ciascuna fixture, la lettura finale e il cleanup. Un test locale non dimostra il riconoscimento dei campioni dal detector.

### 13.3 Variante WEB — `ESERVICE_DPIA_01_FE`

La feature sorgente contiene un solo caso WEB, per `IT_FISCAL_CODE`. Il `Given` crea la bozza via BFF; il `When` modifica soltanto la descrizione nel form della bozza e tenta un solo salvataggio via browser. Il `Then` legge subito la snackbar di errore e verifica che associ il codice fiscale al campo descrizione. Il matcher testuale è condiviso con il BFF; i controlli HTTP e la rilettura della descrizione persistita restano nel caso BFF. La variante WEB mantiene `@clean-up` e `@wait_for_qa`.

Il portale aggiunge al messaggio principale una nota di assistenza su una riga separata. Il gateway WEB e il test di integrazione con PATCH simulata isolano il messaggio principale rimuovendo solo quel footer noto e l'eventuale codice che lo segue. Il matcher condiviso e le asserzioni BFF restano invariati.

Il test di integrazione usa il driver gestito da `SeleniumApiAdapter` e registra il filtro sulla stessa sessione browser tramite `interceptNetwork(...)`, senza passare un driver esterno al costruttore.

## 14. Piano Cucumber BFF — import di e-service con dati personali (QA-19839)

L'import `POST /import/eservices` è coperto da un test Cucumber, **non** dai contract test: nessuna factory, nessun `DynamicTest`, nessun filtro JUnit degli scenari e nessuna riga PST PII (sezioni 5 e 6). Ogni violazione richiede uno ZIP diverso, costruito a runtime dal glue tramite il Gateway.

### 14.1 Feature e struttura

[`ESERVICE_IMPORT_DPIA_01` in `eservice-import-personal-data.feature`](../../../interop/src/main/resources/feature/eservice/eservice-import-personal-data.feature#L8) è uno **Scenario Outline** con **16 righe**: le otto categorie per ciascuno dei campi radice `name` e `description` di `configuration.json`. Ogni riga esegue un solo import con uno ZIP indipendente. La feature è solo BFF e lo scenario ha i tag `@work-item:QA-19839 @clean-up @wait_for_qa`.

```gherkin
Background:
  Given un admin appartenente all'erogatore Comune di Milano

@work-item:QA-19839 @clean-up
Scenario Outline: [ESERVICE_IMPORT_DPIA_01] Rifiuto dell'importazione di un e-service con dati personali nel campo <campo>
  Un erogatore prova a importare un e-service con dati personali nel nome o nella descrizione, un campo alla volta.
  Il sistema segnala il tipo di dato e il campo da correggere, senza aggiungere il servizio al catalogo.

  When l'erogatore tenta di importare un e-service con dati personali di categoria <categoria> nel campo "<campo>"
  Then l'importazione viene rifiutata per dati personali di categoria <categoria> nel campo "<campo>"
  And l'e-service importato non è presente tra gli e-service dell'erogatore

  Examples:
    | campo       | categoria         |
    | name        | IT_FISCAL_CODE    |
    | description | IT_FISCAL_CODE    |
    # ... una riga per ciascuna delle otto categorie e per ciascun campo: 16 righe
```

Le categorie sono quelle della sezione 13 (`IT_FISCAL_CODE`, `EMAIL_ADDRESS`, `IT_IBAN_CODE`, `IT_VAT_CODE`, `CREDIT_CARD`, `IT_PHONE_NUMBER`, `IT_CIE`, `IT_DRIVER_LICENSE`). Il testo esatto degli step è una proposta: mantenerne il significato.

### 14.2 Step esistenti: cosa riusare

| Passaggio | Glue esistente e decisione |
| --- | --- |
| Attore | **Riusare** `Given un admin appartenente all'erogatore Comune di Milano`, già usato dal `Background` di `eservice-soap-interface-upload.feature`. |
| Tentare l'import | Lo step esistente `l'erogatore tenta di importare un e-service SOAP con interfaccia {string} ottenendo un rifiuto per "..."` in `common/eservice/infrastructure/cucumber/EServiceSteps.java` costruisce uno ZIP SOAP con WSDL e valida un errore WSDL: **non è equivalente**. **Aggiungere** un nuovo `When` nella **stessa classe**, così da valorizzare lo stesso campo `lastImportedEServiceName` usato dal `Then` di assenza. Lo step esistente resta invariato. |
| Verificare il rifiuto | Nessuno step esistente verifica `001-0079`. **Aggiungere** un `Then` nella stessa classe, separando azione e verifica come nella sezione 13. |
| Verificare l'assenza | **Riusare** `Then l'e-service importato non è presente tra gli e-service dell'erogatore` (`assertImportedEServiceNotPresentInProducerCatalog`), che cerca per `lastImportedEServiceName` nel catalogo dell'erogatore. Il nuovo `When` deve quindi assegnare a quel campo il `name` effettivamente inserito nello ZIP, anche quando `name` è il campo mutato. |

### 14.3 Fixture e costruzione dello ZIP

In fase di implementazione creare la risorsa template `interop\src\main\resources\assets\eservice-import\configuration.json`, accanto agli altri asset Interop condivisi, con questo contenuto (derivato da un import valido di un altro repository e adattato ai file di questo):

```json
{
  "description": "Descrizione e-service",
  "technology": "REST",
  "mode": "DELIVER",
  "descriptor": {
    "interface": {
      "prettyName": "Interfaccia",
      "path": "origin-interface.yaml"
    },
    "docs": [
      {
        "prettyName": "Documento",
        "path": "documents/pdf-4mb.pdf"
      }
    ],
    "audience": [
      "api/v1"
    ],
    "voucherLifespan": 60,
    "dailyCallsPerConsumer": 50,
    "dailyCallsTotal": 1000,
    "description": "Questo è un e-service di test",
    "agreementApprovalPolicy": "AUTOMATIC"
  },
  "riskAnalysis": [],
  "name": "e-service-IMPORTED"
}
```

Rispetto all'originale è stato rimosso il documento con `path` `unknown`, che non corrisponde a un file. Lo ZIP di ogni riga contiene:

| Voce nello ZIP | Sorgente nel repository |
|---|---|
| `configuration.json` | Template sopra, copiato e mutato per la riga |
| `origin-interface.yaml` | `assets/origin-interface.yaml`, interfaccia OpenAPI già usata come standard da `BffEServiceRequestFactory` e `EServiceTemplateVersionUseCase` |
| `documents/pdf-4mb.pdf` | `assets/pdf-4mb.pdf`, il PDF più piccolo disponibile |

Le voci nello ZIP devono coincidere con i `path` del JSON. Regole:

- caricare il template dal classpath e farne una copia profonda per ogni tentativo, senza modificarlo in place;
- impostare `name` a runtime con un valore univoco per riga **e per esecuzione**: `RandomUtils.randomAlphanumericName("e-service-IMPORTED", 15)`. Così run successivi o paralleli non vanno in conflitto sul nome se un import viene accettato in fail-open o se il cleanup fallisce. Il valore del template non va mai usato così com'è;
- il valore PII si ottiene dal catalogo condiviso della sezione 3 per la categoria della riga, con l'assemblatore che aggiunge ` PD-` e 15 caratteri alfanumerici: quando il campo mutato è `name` l'univocità è garantita dal suffisso. Il catalogo deve esporre la ricerca per categoria senza vincolare il glue a `FuzzScenario`;
- mutare solo il campo della riga, lasciando validi l'altro campo radice e `descriptor.description`;
- non scrivere valori PII nei nomi dei file o delle voci dello ZIP.

Premesse assunte, senza verifiche preliminari dedicate: l'archivio non mutato viene accettato, `audience` `api/v1` è compatibile con `origin-interface.yaml` e il PDF rientra nei limiti di dimensione. Se una premessa cadesse, il sintomo sarebbe un errore diverso da `001-0079` su tutte le righe: correggere la fixture, non l'assertion.

### 14.4 Interventi Java

I percorsi sono relativi a `interop\src\main\java\it\pagopa\interop`.

1. **Glue.** In `common\eservice\infrastructure\cucumber\EServiceSteps.java` aggiungere il `When` e il `Then` di 14.1. Il campo è un tipo di dominio con i due soli valori `name`/`description`; la categoria è lo stesso tipo di dominio della sezione 13. Nessun parsing HTTP nel glue.
2. **UseCase e Gateway.** Il glue ricava dalla sessione il riferimento al produttore autenticato e lo passa esplicitamente tramite `EServiceUseCase` al Gateway, che lo usa solo per registrare l'e-service per il cleanup in caso di successo inatteso. L'autenticazione HTTP resta nella configurazione BFF. Il Gateway restituisce il nome effettivo per il successivo controllo nel catalogo. L'ultima chiamata HTTP del `When` è l'import; il `Then` immediatamente successivo ne verifica la risposta dal `LastApiResponseStore`, senza uno store separato.
3. **Gateway.** Il contratto `EServiceGateway` dichiara i metodi senza implementazioni di default. Nel BFF i percorsi PII e SOAP condividono `uploadAndImport`, con una modalità distinta per la preparazione: PII tenta una sola volta di ottenere il presigned URL e caricare lo ZIP, SOAP conserva il polling per questi due passaggi. Un errore di preparazione interrompe il flusso prima dell'import. L'invio finale avviene sempre senza polling; nel percorso PII la risposta viene letta con `getRaw()` e resta disponibile per il `Then`. WEB e M2M v3 dichiarano esplicitamente l'operazione non supportata; l'import M2M resta in sospeso perché il client generato dalla specifica configurata non espone questa operazione.
4. **Assertion.** Il validatore condiviso con il PATCH richiede HTTP `400`, almeno un `errors[].code` esatto `001-0079` e l'associazione fra campo e categoria nel `userMessage` arricchito. Il fallback generico è escluso come indicato nella sezione 13. La verifica usa la risposta dell'import appena eseguito, non quella di una chiamata intermedia.
5. **Cleanup.** `EServiceHooks.cleanUpEServices()` (`@clean-up`) agisce sugli `EService` presenti nell'`EntityStore`. Se l'import viene accettato (fail-open), il Gateway deve registrare nell'`EntityStore` l'e-service creato, ricavandolo dalla risposta, prima di far fallire il test: l'hook esistente lo eliminerà come bozza, senza introdurre un cleanup parallelo. Eliminare i file temporanei. Non ritentare la chiamata di import.

### 14.5 Selezione e verifiche

- Lo scenario condivide `work-item:QA-19839` con le factory taggate: il runner contract della sezione 12 include solo `junit-jupiter` e non lo seleziona; la suite mista `PersonalDataSuiteTest` sì, una volta rimosso `@wait_for_qa`. Per eseguirlo da solo usare una selezione mirata sull'engine `cucumber`, analoga a quella della sezione 13.
- Verifiche locali senza chiamate remote: parsing ed espansione in 16 casi, binding di campo e categoria, voci dello ZIP, isolamento del campo mutato e verifica del Problem (incluso il rifiuto del fallback generico). `name` ha prefisso `e-service-IMPORTED-` e suffisso alfanumerico di 15 caratteri quando il campo mutato è `description`; altrimenti la sua univocità dipende dal suffisso della fixture. Includere `ArchitectureRulesTest` per la collocazione delle nuove classi.
- Verifica live solo in ambiente autorizzato, con feature flag e detector disponibili: per ogni riga distinguere il rifiuto osservato dalla classificazione verificata e confermare l'assenza dell'e-service e il cleanup.

## 15. Piano Cucumber BFF: operazioni sul contatto del tenant

Due scenari negativi, temporanei e solo BFF: uno per impostare il contatto, uno per rimuoverlo. Entrambi usano un **admin del Comune di Pozzallo (PA4)** e puntano al suo stesso tenant. Non sono test di validazione dell'indirizzo, di autorizzazione o di rilevamento PII: niente mutazioni, factory di contract test o righe PST.

### 15.1 Contratto e attesa provvisoria

Il BFF OpenAPI configurato in `interop\pom.xml` e il client generato `TenantsApi` espongono già entrambe le operazioni:

| Operazione | Chiamata BFF | Richiesta | Risposte dichiarate |
| --- | --- | --- | --- |
| `setTenantContact` | `POST /tenants/{tenantId}/contact` | UUID dell'organizzazione nel path, JSON `{"address":"contatto-qa@example.com"}` (`TenantContactSeed.address` obbligatorio, formato `email`) | `204`, `400`, `403`, `404`, `409` |
| `deleteTenantContact` | `DELETE /tenants/{tenantId}/contact` | Stesso UUID, nessun body | `204`, `403`, `404`, `409` |

**Attendere esattamente `501 Not Implemented` per entrambe**, come scelta provvisoria: lo status descrive l'operazione non ancora implementata, ma non è dichiarato nella specifica né osservato in QA. Non asserire il body. Un `204`, un `4xx`, un altro `5xx` o un errore di trasporto fanno fallire lo scenario; non usare una generica condizione «non `2xx`». Alla prima prova QA autorizzata, se lo status differisce, registrare l'evidenza per ciascuna operazione e cambiare l'attesa solo dopo aver confermato che il risultato dipende dall'implementazione mancante, non da routing, autenticazione, validazione o disservizi.

### 15.2 Implementazione completata

La feature [`tenant-contact-unavailable.feature`](../../../interop/src/main/resources/feature/tenant/tenant-contact-unavailable.feature) e il relativo percorso BFF sono già nel commit `00785b18a` (PIN-11135). I due scenari, [`TENANT_CONTACT_01` (POST)](../../../interop/src/main/resources/feature/tenant/tenant-contact-unavailable.feature#L8) e [`TENANT_CONTACT_02` (DELETE)](../../../interop/src/main/resources/feature/tenant/tenant-contact-unavailable.feature#L12), sono indipendenti e hanno `When` e `Then` separati. Il DELETE non richiede un contatto preesistente: da specifica restituisce `204` anche se il contatto è già assente, quindi non dipende dal POST e non richiede una mutazione di setup. Resta da confermare in QA l'attesa provvisoria di `501` per ciascuna operazione.

```gherkin
@tenant-contact-unavailable @channel:Given=BFF,When=BFF,Then=BFF
Feature: Operazioni sul contatto del tenant non ancora disponibili (feature flag OFF)

  Background:
    Given un utente autenticato con ruolo admin del tenant Comune di Pozzallo

  @work-item:QA-19839
  Scenario: [TENANT_CONTACT_01] Impostazione del contatto non ancora disponibile
    Con la funzionalità disabilitata, un amministratore non deve poter modificare
    il contatto del proprio tenant attraverso l'operazione di impostazione.

    When l'admin tenta di impostare il contatto "contatto-qa@example.com" del tenant Comune di Pozzallo
    Then il tentativo sul contatto fallisce perché l'operazione non è ancora implementata

  @work-item:QA-19839
  Scenario: [TENANT_CONTACT_02] Rimozione del contatto non ancora disponibile
    Con la funzionalità disabilitata, un amministratore non deve poter eliminare
    il contatto del proprio tenant; il test non richiede un contatto preesistente.

    When l'admin tenta di rimuovere il contatto del tenant Comune di Pozzallo
    Then il tentativo sul contatto fallisce perché l'operazione non è ancora implementata
```

Il `When` esegue la richiesta e la `TestChain` registra la risposta nel `LastApiResponseStore` dello scenario. Il `Then` legge lo store tramite il gateway, senza fare altre richieste. I due step devono restare consecutivi: una chiamata API intermedia sostituirebbe la risposta da verificare.

I percorsi Java seguenti sono relativi a `interop\src\main\java\it\pagopa\interop`:

1. **Glue e applicazione.** La feature riusa il `Given` di `BffUserSteps.setAuth()` e `{tenant}` di `CommonParameterTypes`. In `common\tenant\infrastructure\cucumber\TenantContactSteps.java` i due `When` delegano a `TenantUseCase.trySetTenantContact()` e `tryDeleteTenantContact()`, passando `TenantRef.of(tenant.getOrganizationId())` (non il `selfcareId`) e, per il POST, l'indirizzo letterale. Il `Then` comune delega a `TenantUseCase.shouldFailBecauseContactOperationIsNotImplemented()`. Il routing del `TenantGateway` resta invariato; il glue non conserva esiti e non usa tipi HTTP o validatori dedicati.
2. **Trasporto BFF.** `bff\tenant\infrastructure\BffTenantRestClient.java` espone `setTenantContact(UUID, TenantContactSeed)` e `deleteTenantContact(UUID)`, entrambi `TestChain<Void>`. I due metodi usano rispettivamente `tenantsApi.setTenantContact().tenantIdPath(tenantId).body(seed)` e `tenantsApi.deleteTenantContact().tenantIdPath(tenantId)`, con `.execute(Function.identity())` all'interno di `RestClient.execute(...)`. Riutilizzano l'`ApiClient` autenticato già iniettato senza modificare i sorgenti generati.
3. **Verifica BFF.** In `bff\tenant\infrastructure\BffTenantGateway.java`, `withoutPolling()` esegue immediatamente la singola richiesta. Come in `BffClientGateway`, il metodo di verifica asserisce che il `LastApiResponseStore` contenga una risposta e che il suo status sia `501`, senza `.get()`, retry o aggiornamenti dell'`EntityStore`. Il `501` resta definito solo nell'adapter BFF. Il filtro `FLOW` registra i `5xx` tra gli errori di eventual consistency e `ApplicationHooks` li riporta nel log senza rendere fallito lo scenario: non cambiare la policy globale.

### 15.3 Selezione, sicurezza e criteri di accettazione

- **Locale.** [`TenantContactFeatureTest`](../../../interop/src/test/java/it/pagopa/interop/common/tenant/infrastructure/cucumber/TenantContactFeatureTest.java) espande la feature e verifica i due scenari BFF e i binding senza invocare QA. [`BffTenantContactTransportTest`](../../../interop/src/test/java/it/pagopa/interop/bff/tenant/infrastructure/BffTenantContactTransportTest.java) verifica con uno stub HTTP metodo, UUID, body, singola chiamata e confronto esatto con `501`. Eseguire le due classi locali e `ArchitectureRulesTest`:

  ```powershell
  mvn -o -q -f interop\pom.xml "-Dtest=TenantContactFeatureTest,BffTenantContactTransportTest,ArchitectureRulesTest" -Dcodegen.skip=true -Dexec.skip=true test
  ```
- **Live solo su richiesta.** Selezionare solo la feature da `feature-expanded` con engine Cucumber, glue `it.pagopa.interop` e filtro `@tenant-contact-unavailable`, dopo l'espansione Maven in `generate-test-resources`. Non aggiungere il tag a `NrtStandardSuiteTest` o a una suite automatica, né eseguire i test API per impostazione predefinita.
- **Effetti e rimozione.** Prima della prova live, confermare che Comune di Pozzallo sia utilizzabile per queste mutazioni senza impattare un contatto preesistente o test concorrenti. Se il backend entra in funzione, POST può sostituire il contatto e DELETE può rimuoverlo: un `204` è un fallimento del test ma può aver già modificato il tenant. Non introdurre `@clean-up` o un DELETE compensativo automatico; concordare il ripristino del tenant di test prima della prova e segnalare subito un successo inatteso. Quando il backend è disponibile, sostituire o rimuovere questi scenari provvisori anziché rendere accettabile sia `501` sia `204`.

## Riferimenti documentali da aggiornare durante l'implementazione

- `docs\fuzzy-testing-framework.md` e `docs\expectation-resolution-examples.md`: catalogo e suffisso degli scenari PII, scenari chiusi sui target dichiarati e aspettative esplicite.
- `docs\guides\contract\api-contract-tests.md` e `interop\CONTRACT_TEST.md`: `onlyOnDeclaredTargets`, doppio ruolo di `.targets(...)` per gli scenari chiusi, `PersonalDataContractSupport`, attese contestuali e fallback.
- `docs\guides\contract\pst-generator.md`: già aggiornato per il set A e per la regola PII solo runtime; resta da documentare l'eventuale set B.
- `docs\guides\contract\scenario-filtered-suites.md`: due chiavi, override vuoto simmetrico, runner contract PII e suite mista.

Restano vincolanti `docs\architecture\repository-map.md`, `docs\architecture\component-responsibilities.md` e `docs\flows\test-implementation-flow.md`: `common` non dipende dai moduli prodotto e le verifiche locali non chiamano QA.
