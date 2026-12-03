# OpenAPI-driven Java API mocking

API mocking is an opt-in frontend E2E mode. Selenium drives a real browser while WebDriver BiDi answers selected HTTP requests before the BFF is contacted. It complements integrated frontend/backend tests. The browser engine and its quality gate are unchanged by the Java configuration layer.

## Build-time operation enums

`interop` and `send` generate their own `BffOperation` enums in the existing OpenAPI Java source root (`target/generated-sources/openapi/src/main/java`) during `process-resources`, after their existing `generate-bff-client` execution and before compilation. The enums are not committed. The Maven execution uses the same pinned `bff.openapi.url` as the client generator. Updating this property regenerates both the DTOs and the metadata. `common` already provides Swagger Parser; the existing `exec-maven-plugin` launches the generator from the installed `common` artifact. No Python, custom Mustache templates, or extra Maven plugin is needed.

The enum generator reads the public OpenAPI model, including path-level parameters, operation-level overrides, response references, response status/ranges, media types and schemas. It emits one entry per `operationId`, independent of tags; names are normalized to uppercase with underscores. Duplicate IDs or normalized names and unresolved references fail the build. Named DTO references use the exact corresponding Java source emitted by OpenAPI Generator; aliases to primitive/array/map types are resolved from the schema. The scalar mapping follows the existing Java generator configuration (including date-time to String). An unsupported inline/free-form response shape is represented explicitly as `UNSUPPORTED`, not guessed or silently skipped; typed response creation for it is rejected. Named DTOs with no matching source are rejected. SEND gateway CORS OPTIONS without declared responses remain in the enum with an empty response list; do not infer a contract that is absent from the source.

Metadata is compiled into immutable enum constants. Tests do not parse OpenAPI or inspect generated operation methods at runtime. Each enum implements `ApiOperation`, so the DSL is shared by products.

## Writing a scenario

Use the actual generated DTO, or a subclass that only initializes its declared fields. Construct data directly in the scenario. Shared classes/helpers are optional and should be introduced only when actually useful; there is no template registry, DTO mapping, cross-payload synchronization, or simulated backend logic. Each scenario creates fresh DTOs and the builder snapshots serialized bytes into an immutable `MockConfiguration` before the browser opens.

For example, inside a PDND ContractTest (imports abbreviated):

```java
public static final class AgreementDetailMock implements ApiMockScenario {
    @Override public void configure(ApiMockBuilder mock) {
        mock.baseUrl("${interop.api.base-url.bff}")
                .scope(GET_AGREEMENT_BY_ID, 1, Map.of("agreementId", AGREEMENT_ID));

        var agreement = new Agreement();
        agreement.setId(AGREEMENT_ID);
        agreement.setState(AgreementState.ACTIVE);
        // Populate the other DTO fields required by this scenario.

        mock.on(GET_AGREEMENT_BY_ID)
                .pathParam("agreementId", AGREEMENT_ID)
                .respondWith(agreement)
                .required();
    }
}
```

The operation comes from a static import of the generated `BffOperation` enum. The example is illustrative; the four complete examples are nested classes of `WebConsumerAgreementVersionAlertsContractTest`. IDs in the example are UUIDs. Use the actual browser-facing BFF base URL, not a server-side URL with a different origin/path.

```java
@ApiMock(AgreementDetailMock.class)
@TestFactory
Stream<DynamicTest> agreementDetail() {
    return webContractValidator.as(user, tenant)
            .on(ConsumerAgreementPage.class, AGREEMENT_ID.toString())
            .tests(Stream.of(/* WebScenario */));
}
```

Keep the explicit `webContractValidator` invocation in each factory for contract reporting. Static nested mock classes keep scenarios close to the test and satisfy the existing test-file naming rule. A scenario needs a public no-argument constructor. Shared product mock classes may live in the product's infrastructure package.

`@ApiMock` may also be placed on a normal JUnit method or class (method takes precedence). For a `@TestFactory`, a fresh scope and scenario instance are created for every dynamic child. Create the gateway/browser inside the dynamic child, not during factory setup. Browsers must be acquired through the product's standard gateway/adapter configuration after the runner has established its scope. Do not create a browser in a constructor, `@BeforeAll`, an eager singleton, or a separately spawned test thread. The integration uses a runner-thread binding, as does the existing `SuiteContext`. Normal parallel scenarios and tests have separate bindings and browser-local engines. Preemptive timeouts/thread handoffs and externally managed browsers are outside this integration contract.

For Cucumber, tags are textual. Use the fully qualified scenario class name (the JVM binary name including `$` for nested classes):

```gherkin
@Mock(it.pagopa.interop.common.infrastructure.mocking.AgreementDetailMock)
Scenario: Consultazione richiesta
  Given l'utente accede alla richiesta
  Then visualizza i dati della richiesta
```

The class must implement `ApiMockScenario`. No classpath scan or alias registry is needed; the same runner lifecycle instantiates it. Use one tag per scenario; inherited feature tags count. Compose common rules via `mock.include(new SharedMock())` (or ordinary Java helper methods). Tag-expression filters may need escaped parentheses. Mock scenarios are configured exclusively in Java; there is no YAML loader or mock resource discovery. Independent `web-core` transport tests construct the immutable `MockConfiguration` directly, without depending on the product-level DSL. OpenAPI specifications may still be YAML, and binary response files remain supported.

## DSL reference

| API | Semantics |
| --- | --- |
| `baseUrl(String)` | Resolves Spring placeholders through the existing runner resolver. The resulting URL must be absolute HTTP(S), without userinfo/query/fragment. Subsequent rules and scopes use this base. |
| `scope(relativePrefix)` | Explicit strict scope under the selected base. A narrow scope intentionally permits traffic elsewhere; `/api` does not match `/api-other`. |
| `scope(operation, parentLevels, pathParams)` | Derive the scope from the generated path with concrete path parameters; remove the specified number of trailing segments. `0` is the concrete endpoint. This avoids repeating endpoint literals. |
| `on(operation)` | Starts a rule with the generated method/path. No method/path strings are needed. Multiple rules for the same operation are permitted only with different exact matchers. |
| `pathParam(name, value)` | All template variables must be present, no extras; scalar values are percent-encoded as path segments. |
| `query(name, values...)` | Validates declared parameter name, required presence and scalar/array cardinality. Supports form/explode, comma, space and pipe-delimited arrays. Matching is the exact decoded query multimap, preserving duplicates and ignoring order. Omission means no query parameters. Object/content-encoded query parameters and non-scalar path parameters are not supported. |
| `id(String)`, `required()` | Optional safe rule ID (otherwise deterministic operation ID plus occurrence); required means delivered at least once per session. |
| `allow()` | Exact request can reach the real BFF. Cannot be combined with a response or required flag. |
| `respondWith(dto)` | Direct Jackson serialization of the generated response DTO (or supported scalar/list/map). Selects the unique compatible declared 2xx response if status is omitted. |
| `status(int)`, `mediaType(String)` | Select a declared response explicitly for errors or ambiguous success/media types. Exact status takes precedence over range/default. |
| `noBody()` | Select a declared response without content, e.g. 204. |
| `respondWithBytes(byte[])`, `respondWithFile(Path)` | Binary response for a declared binary schema. |
| `header(name, value)` | Additional response header; content type selects the contract media type. Browser owns Content-Length and Transfer-Encoding. |
| `delay(Duration)` | Artificial delay, bounded by the existing engine to 0..60000 ms. |
| `failRequest()` | Explicit transport failure, not an HTTP error status. |
| `rawResponse(status, mediaType, bytes)` | Explicit fault-injection escape hatch for an intentionally non-contract response, including undeclared statuses or malformed bodies. Ordinary scenarios must use generated DTOs. |
| `onRefresh(r -> ...)` | Complete replacement response, not a merge, atomically applied by framework-mediated refresh. |
| `include(scenario)` | Invoke a fresh scenario supplied by the caller to reuse explicitly selected rules; duplicates are errors, never silent overrides. |

The response serializer rejects incompatible top-level DTO types and array/map element types, and compares custom subtype serialization against the declared type instead of silently stripping additional fields. It does not repair payload data, infer relationships, or guarantee every nested JSON property conforms to the full OpenAPI schema. This distinction matters because some existing product specifications contain inconsistent `required` entries. The QA explicitly controls DTO field values. Invalid statuses, ambiguous response selections, undeclared/missing matching parameters, duplicate rules and out-of-scope declarations fail before the browser opens. Raw fault injection is the only explicit bypass for response contract selection, not for matching/scope checks.

## Quality gate and lifecycle

- BiDi is enabled only when the mock configuration is selected (or explicitly requested in BrowserSettings). The listener is registered during construction of `SeleniumApiAdapter` before any functional navigation. The interception belongs to that browser for its entire life.
- The transport registers `beforeRequestSent` patterns for each distinct configured origin (scheme, hostname and effective port). Requests to other origins are not suspended. Within those origins the engine remains authoritative for path prefixes, methods and query parameters; out-of-scope paths continue and unexpected requests inside scope are blocked. BiDi URL patterns match exact components, not wildcard path prefixes.
- `SeleniumApiAdapter` delegates protocol-sensitive operations to a per-session `BrowserOperations` strategy. Unmocked sessions retain classic WebDriver navigation, refresh, click and actions. Mocked sessions use BiDi navigation/reload and native BiDi input actions for clicks and action sequences. This avoids mixing classic navigation with pending BiDi intercepts, which caused timeouts in the Chrome PoC. Element lookup, waits, retry logic, assertions, text/file input and cookie/storage operations remain shared. BiDi pointer actions are not identical to the WebDriver Element Click algorithm (e.g. obscured elements and special option handling); validate application-specific interactions before adoption. No synthetic JavaScript clicks or fallback to real traffic are used.
- Network events select their decision immediately; protocol commands run on session-owned workers even for zero-delay responses. Transport exceptions are recorded as quality-gate violations and request aborts are best effort; logs intentionally omit raw request data.
- `.required()` means that rule must be successfully delivered at least once in each browser session, not once per refresh. Optional rules need not be consumed. Mark critical mock rules required to detect an incorrect environment origin, cached/bypassed request or missing frontend call.
- The report records controlled-request outcomes, safe HTTP methods and mock IDs; unexpected requests include candidate IDs when the path matches. It deliberately omits raw URL/query values, cookies, headers and bodies. Use IDs that do not contain sensitive data. Browser/Selenium protocol debug logging is separate and may contain HTTP metadata; do not enable verbose protocol logging with real credentials. The journal is bounded but violation counts and required checks are not truncated.
- Mocked browser cleanup keeps the intercept installed until `WebDriver.quit()` terminates the session. Removing it while the page is running could allow background requests to reach the server. Queued artificial delays are canceled, in-flight callbacks are drained up to five seconds, and violations/required rules are verified even if UI assertions succeeded. Repeated mocked-session cleanup does not quit twice but rechecks the quality gate. The runner also closes browsers that were not closed normally.
- `onRefresh` only refers to framework-mediated `refresh()`, not arbitrary React polling, browser keyboard reloads, or a click that performs a refresh within the application. Such behavior needs a separate explicit hook if required later.

## Validation and initial limits

The project uses Selenium 4.44.0. Chrome is the first runtime target; Edge/Firefox request BiDi but require browser-specific validation. Safari with requested BiDi is rejected. Unsupported BiDi/cache commands fail initialization rather than falling back to real traffic. Cache bypass does not prove service-worker interception; validate the real application/browser combination (including cross-origin CORS preflights, service workers, and actual download behavior) before production adoption. Configure OPTIONS explicitly where required by CORS. There is no request-body matcher or general scripting language in this version. The four Agreement version-alert contracts are the initial product example. The mock layer does not implement domain rules, JSON-schema validation of every nested property, or request-body/header matching.

From the repository root, with Maven, Java 17+ and project dependencies available:

```bash
# Unit tests in the framework reactor (include existing framework tests).
mvn -f frontend-e2e-framework/pom.xml -pl web-core -am test

# Opt-in local real Chrome/ChromeDriver PoC; no remote application needed.
mvn -f frontend-e2e-framework/pom.xml -pl web-core -am test \
    -Dtest=BiDiApiMockBrowserTest -Dsurefire.failIfNoSpecifiedTests=false \
    -DapiMock.browserTests=true

# Install framework artifacts before building the separate common/product projects.
mvn -f frontend-e2e-framework/pom.xml install -DskipTests
mvn -f common/pom.xml test -Dtest=ApiMockBuilderTest,OpenApiOperationEnumGeneratorTest,ApiMockTestContextTest,ApiMockExtensionIntegrationTest
mvn -f common/pom.xml install -DskipTests
mvn -f interop/pom.xml test -Dtest=WebConsumerAgreementVersionAlertsFixtureTest
mvn -f send/pom.xml test -Dtest=BffOperationGenerationTest
```

Run the usual `common`, `interop`, and `send` build/test commands after installing the updated framework and common artifacts. A browser PoC is considered successful only if the page receives the configured responses and the local HTTP server observes zero calls for mocked or blocked endpoints, while explicitly allowed and unmocked requests still arrive. The opt-in browser tests must be executed in CI before declaring the feature production-ready. They also cover full-document navigation from a native click, input clearing, and multiple configured origins with an unrelated port left unmocked.
