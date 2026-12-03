# Declarative API Mocking (web-core)

API mocking is an opt-in E2E frontend mode: Selenium still drives a real browser, while WebDriver BiDi answers selected HTTP requests before the BFF is contacted. It complements, rather than replaces, integrated E2E and backend tests. No React changes, new presentation capabilities or page-specific mock code are required.

## Usage

Place mock YAML files and their payloads in the product classpath under `mocks/` (for example `interop/src/main/resources/mocks/`, `send/src/main/resources/mocks/` or a test resources directory). The name is relative to that directory, without the `.yaml` extension unless explicitly supplied. The following URLs and property names are illustrative: use an existing property containing the actual browser-facing BFF origin, or define `mock.bff.origin` in the active application profile. Do not use a server-side client URL unless it is also the URL the browser requests.

```yaml
# mocks/dashboard-pagination.yaml
name: dashboard-pagination
scope:
  - origin: "${mock.bff.origin}"
    pathPrefix: /api/
allow:
  - method: GET
    path: /api/session
mocks:
  - id: metrics
    required: true
    request: {method: GET, path: /api/metrics}
    response:
      body: {totalServices: 15}
  - id: first-page
    required: true
    request:
      method: GET
      path: /api/services
      query: {offset: 0, limit: 10}
    response:
      bodyFile: responses/page-1.json
  - id: second-page
    required: true
    request:
      method: GET
      path: /api/services
      query: {offset: 10, limit: 10}
    response:
      bodyFile: responses/page-2.json
hooks:
  onRefresh:
    mocks:
      - id: metrics
        response:
          body: {totalServices: 23}
```

```gherkin
@Mock(dashboard-pagination)
Scenario: Consultazione e aggiornamento della dashboard
  Given l'utente accede alla dashboard
  When l'utente seleziona la seconda pagina
  Then visualizza i dati della seconda pagina
  When l'utente ricarica la pagina
  Then visualizza le metriche aggiornate
```

Use one `@Mock(...)` tag per scenario (inherited feature tags count). Compose files using `includes` rather than declaring multiple tags. When using Cucumber tag-expression filters, parentheses in this tag may need escaping.

```java
import it.pagopa.infrastructure.suit.mocking.ApiMock;

@Test
@ApiMock("dashboard-pagination")
void shouldDisplaySecondPage() {
    // Existing browser setup via the product's gateway provider, actions and assertions.
}
```

`@ApiMock` may also be placed on a class (a method declaration takes precedence). For a `@TestFactory`, the extension selects the configuration for each dynamic child separately; create the gateway/browser inside the child, not during factory setup. Browsers must be acquired through the product's standard gateway/adapter configuration after the runner has established its scope. Do not create a browser in a constructor, `@BeforeAll`, an eager singleton, or a separately spawned test thread. The integration uses a runner-thread binding, as does the existing `SuiteContext`. Normal parallel scenarios and tests have separate bindings and browser-local engines. Preemptive timeouts/thread handoffs and externally managed browsers are outside this initial integration contract.

## Contract

| Key | Semantics |
| --- | --- |
| `name` | Optional descriptive text. The resource name identifies the configuration. |
| `includes` | Relative YAML paths, resolved in the file that declares them. Included files are processed first; a shared dependency is loaded once. Circular includes fail. |
| `scope` | Non-empty union of HTTP(S) origins and path prefixes. An origin is scheme + host + optional port only (trailing `/` permitted). Prefer the whole origin (`pathPrefix: /`) when the BFF has its own origin; a narrow scope intentionally permits traffic elsewhere. Prefix `/api` also matches `/api/...`, not `/api-other`. |
| `allow` | Exact request matchers that may contact the real server inside scope. Outside scope, traffic proceeds normally. A mock and an allow rule cannot match the same request. |
| `mocks` | Rules with `id`, `request`, `response` and optional `required` (default false). A later file can override an existing ID with a complete `response`, and optionally `required`, but not redefine its request. Two IDs with the same matcher are invalid. |
| `request` | Exact uppercase method, raw normalized URL `path`, optional `origin` (required if more than one declared origin covers the path), and exact `query`. Omitting query means no query parameters. Query ordering is irrelevant; repeated values are a multiset and may be specified as a YAML array. Percent encoding is decoded with UTF-8 form-query semantics (`+` is a space); quote strings such as `"01"` to preserve their value. |
| `response` | Final `status` (200 by default), optional `headers`, exactly one of `body` (a JSON value serialized from YAML) or `bodyFile` (raw bytes), optional `delayMs` (0..60000). Omit both body fields for an empty response. `networkError: true` cannot be combined with HTTP status, headers or body. |
| `hooks.onRefresh.mocks` | Overrides by existing ID, applied atomically **before** `SeleniumApiAdapter.refresh()` calls Selenium. Replacement is persistent for subsequent requests, including subsequent reloads. In-flight requests retain the response selected before the transition. |

`bodyFile` is relative to the declaring file. Use it for large JSON payloads, literal text, CSV, ZIP and other binary files. The loader preserves bytes, including newline and encoding, and does not expand placeholders inside external payloads. Inline strings become JSON strings, not unquoted raw response text. The default content type is `application/json` for inline JSON or `.json`, `text/csv` for `.csv`, `application/zip` for `.zip`, `text/plain` for `.txt`, and `application/octet-stream` otherwise. Specify explicit headers where necessary, e.g. `Content-Disposition: 'attachment; filename=export.zip'`. HTTP response framing headers `Content-Length` and `Transfer-Encoding` are not configurable; the browser handles them. Responses default to `Cache-Control: no-store`; BiDi cache bypass is enabled for the mocked session.

Placeholders such as `"${mock.bff.origin}"` are resolved in YAML string values after parsing, using `Environment.resolveRequiredPlaceholders` from the active Spring profile. Resolved values remain strings; use native YAML numbers/booleans for typed numeric/boolean options. The core accepts a `Function<String,String>` resolver and has no Spring dependency. Undefined placeholders, invalid origins, unknown keys, missing resources, ambiguous rules, and invalid responses fail before creating the mocked browser. YAML resources are limited to 1 MiB, external bodies to 16 MiB, and includes to 32 levels/128 distinct files. All referenced resources must stay below `mocks/`.

### Reuse and alternative responses

```yaml
# mocks/dashboard-error.yaml
includes: [dashboard-pagination.yaml]
mocks:
  - id: metrics
    response:
      status: 500
      body: {message: Internal Server Error}
```

Overrides replace the **whole response**, including status and headers. If a parent configuration has hooks, they are inherited; a later included/root file can replace the hook response for the same ID. If this is not desired, choose a base configuration without those hooks. Avoid duplicate mock declarations within one file.

### Delays and network errors

```yaml
response:
  delayMs: 2000
  status: 503
  body: {message: Unavailable}
```

Or:

```yaml
response:
  networkError: true
  delayMs: 500
```

A network error uses BiDi `network.failRequest`, not an HTTP error status. A delayed response is held before being provided. This is not a TCP-level timeout or a guarantee of application-specific cancellation semantics. Client-side timeout/abort behavior must be validated in the real browser; a BiDi command failure is treated as an infrastructure violation rather than silently passed to the backend.

## Quality gate and lifecycle

- BiDi is enabled only when the mock configuration is selected (or explicitly requested in BrowserSettings). The listener is registered during construction of `SeleniumApiAdapter` before any functional navigation. The interception belongs to that browser for its entire life.
- The transport registers `beforeRequestSent` patterns for each distinct configured origin (scheme, hostname and effective port). Requests to other origins are not suspended. Within those origins the engine remains authoritative for path prefixes, methods and query parameters; out-of-scope paths continue and unexpected requests inside scope are blocked. BiDi URL patterns match exact components, not wildcard path prefixes.
- `SeleniumApiAdapter` delegates protocol-sensitive operations to a per-session `BrowserOperations` strategy. Unmocked sessions retain classic WebDriver navigation, refresh, click and actions. Mocked sessions use BiDi navigation/reload and native BiDi input actions for clicks and action sequences. This avoids mixing classic navigation with pending BiDi intercepts, which caused timeouts in the Chrome PoC. Element lookup, waits, retry logic, assertions, text/file input and cookie/storage operations remain shared. BiDi pointer actions are not identical to the WebDriver Element Click algorithm (e.g. obscured elements and special option handling); validate application-specific interactions before adoption. No synthetic JavaScript clicks or fallback to real traffic are used.
- Network events select their decision immediately; protocol commands run on session-owned workers even for zero-delay responses. Transport exceptions are recorded as quality-gate violations and request aborts are best effort; logs intentionally omit raw request data.
- `required: true` means that rule must be successfully delivered at least once in each browser session, not once per refresh. Included optional rules need not be consumed. Mark critical mock rules required to detect an incorrect environment origin, cached/bypassed request or missing frontend call.
- The report records controlled-request outcomes, safe HTTP methods and mock IDs; unexpected requests include candidate IDs when the path matches. It deliberately omits raw URL/query values, cookies, headers and bodies. Use IDs that do not contain sensitive data. Browser/Selenium protocol debug logging is separate and may contain HTTP metadata; do not enable verbose protocol logging with real credentials. The journal is bounded but violation counts and required checks are not truncated.
- Mocked browser cleanup keeps the intercept installed until `WebDriver.quit()` terminates the session. Removing it while the page is running could allow background requests to reach the server. Queued artificial delays are canceled, in-flight callbacks are drained up to five seconds, and violations/required rules are verified even if UI assertions succeeded. Repeated mocked-session cleanup does not quit twice but rechecks the quality gate. The runner also closes browsers that were not closed normally.
- `onRefresh` only refers to framework-mediated `refresh()`, not arbitrary React polling, browser keyboard reloads, or a click that performs a refresh within the application. Such behavior needs a separate explicit hook if required later.

## Validation and initial limits

The project uses Selenium 4.44.0. Chrome is the first runtime target; Edge/Firefox request BiDi but require browser-specific validation. Safari with requested BiDi is rejected. Unsupported BiDi/cache commands fail initialization rather than falling back to real traffic. Cache bypass does not prove service-worker interception; validate the real application/browser combination (including cross-origin CORS preflights, service workers, and actual download behavior) before production adoption. Configure OPTIONS explicitly where required by CORS. There is no request-body matcher or general scripting language in this version. No product-specific fixtures for PIN-11060 are supplied; create them from the agreed BFF contracts/SRS.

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
mvn -f common/pom.xml test -Dtest=ApiMockTestContextTest,ApiMockExtensionIntegrationTest
```

Run the usual `common`, `interop`, and `send` build/test commands after installing the updated framework and common artifacts. A browser PoC is considered successful only if the page receives the configured responses and the local HTTP server observes zero calls for mocked or blocked endpoints, while explicitly allowed and unmocked requests still arrive. The opt-in browser tests must be executed in CI before declaring the feature production-ready. They also cover full-document navigation from a native click, input clearing, and multiple configured origins with an unrelated port left unmocked.
