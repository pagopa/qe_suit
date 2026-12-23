# Architecture

[Documentation index](README.md) · [Request matching](request-matching.md)

## Components and build-time contract

```mermaid
flowchart TD
    SPEC[OpenAPI BFF specification] --> GEN[OpenAPI Generator]
    SPEC --> ENUM[Java operation enum generator]
    GEN --> DTO[Generated DTOs and API clients]
    ENUM --> OPS[Generated BffOperation enum]
    DTO --> SCENARIO[ApiMockScenario]
    OPS --> SCENARIO
    SCENARIO --> BUILDER[ApiMockBuilder]
    BUILDER --> CONFIG[Immutable MockConfiguration]
    CONFIG --> ENGINE[Session-local MockingEngine]
    ENGINE --> BIDI[Selenium BiDi network transport]
    BIDI --> BROWSER[Real browser and frontend]
```

`interop` and `send` generate their own `BffOperation` enums in the existing
OpenAPI Java source root (`target/generated-sources/openapi/src/main/java`) during
`process-resources`, after their existing `generate-bff-client` execution and
before compilation. The enums are not committed. The Maven execution uses the
same `bff.openapi.url` as the client generator. Updating this property regenerates
both DTOs and metadata. The existing `exec-maven-plugin` invokes the generator from
the installed `common` artifact; Swagger Parser is already a dependency of `common`.
No Python, custom Mustache templates or additional Maven plugin are required.

The enum generator reads the public OpenAPI model, including path-level parameters,
operation-level overrides, response references, response status/ranges, media types
and schemas. It emits one entry per `operationId`, independent of tags; names are
normalized to uppercase with underscores. Duplicate IDs or normalized names and
unresolved references fail the build. Named DTO references use the exact Java
source emitted by OpenAPI Generator. Scalar/array/map aliases are resolved from
the schema, with the existing Java generator mapping (including date-time to String).
Unsupported inline/free-form response shapes are represented explicitly as
`UNSUPPORTED`; typed responses are rejected instead of guessed. SEND gateway CORS
OPTIONS without declared responses have an empty response list; no contract is invented.

The metadata is compiled into immutable enum constants implementing `ApiOperation`.
Tests do not parse OpenAPI or inspect generated operation methods at runtime.
The operation ID is a stable authoring reference; HTTP matching uses the generated
method and path template, not an operation ID transmitted on the wire.

## Data and configuration

`ApiMockScenario.configure()` is called on a fresh instance. The QA declares actual
generated DTOs, optionally reusing Java helpers or subclasses that only initialize
the declared fields. Jackson serializes these directly. There is no domain mapping,
template registry, automatic field repair, relationship inference or simulated
backend state machine. Custom subclasses may not add properties to the serialized
contract. The builder snapshots response bytes into immutable configuration.

Path templates are compiled once into immutable segment matchers. A wildcard
matches one non-empty segment; a finite set matches any listed value. The builder
automatically protects the entire HTTP operation when a mock response is declared.
Forbidden and pass-through rules select only their own requests; they can exist
without a mock response. The internal guard set is derived from response rules,
while interception candidates also include forbidden and pass-through routes.
The core rejects overlapping matchers before the browser opens. Query matching is
exact except for prohibitions without any query selector. See [request matching](request-matching.md).

## Runner and browser lifecycle

JUnit `@ApiMock` and Cucumber `@Mock(...)` establish a runner-thread binding.
The product's normal gateway/adapter construction path selects the configuration.
Every browser has its own engine, delivered-rule set, refresh state and journal;
ordinary parallel tests therefore do not share mutable mock state.

BiDi is enabled only when the mock configuration is selected (or explicitly requested
in `BrowserSettings`). The listener is registered during construction of
`SeleniumApiAdapter`, before functional navigation. The transport registers
`beforeRequestSent` patterns for each configured origin (scheme, hostname and
effective port), narrowed to individual literal pathnames when all scopes on that
origin have unambiguous ASCII paths. This avoids pausing unrelated frontend
assets and API calls on a shared origin. For dynamic/finite path templates or
nontrivial encoded paths it keeps the origin-wide intercept: these must not be
translated into literal BiDi filters, which could miss guarded requests. The
engine remains authoritative for method, complete path shape and query.
Uncontrolled requests continue; matching responses are provided before the backend
is contacted; unconfigured requests of a mocked operation are blocked. Explicit
pass-through rules continue to the backend. A matching prohibition is blocked and
recorded as a `FORBIDDEN` violation, independently of response delivery.

`SeleniumApiAdapter` delegates protocol-sensitive actions to a per-session
`BrowserOperations` strategy. Unmocked sessions retain classic WebDriver navigation,
refresh, click and actions. Mocked sessions use BiDi navigation/reload and native
BiDi input actions for clicks and action sequences. This avoids the Chrome PoC
timeouts caused by mixing classic navigation and pending BiDi intercepts. Element
lookup, waits, retry logic, assertions, text/file input and cookie/storage operations
remain shared. BiDi pointer actions are not identical to the WebDriver Element Click
algorithm (for example obscured elements and special option handling); validate
application-specific interactions. There is no synthetic JavaScript click or fallback
to real traffic on mocking failure.

Network callbacks select their decision immediately; protocol commands run on
session-owned workers even for zero-delay responses. Transport errors are recorded
as violations. One narrowly defined exception is a structured BiDi `no such request`
error while continuing an `OUT_OF_SCOPE` request: navigating away can discard the
request before the worker releases it. This is audited as `OUT_OF_SCOPE_GONE`
without retrying or aborting a request that no longer exists. It does not satisfy
any required mock. The same error for mock, forbidden/blocked and explicit
pass-through decisions, as well as timeouts or unknown errors, remains fatal.
Explicit framework `refresh()` replaces all configured refresh responses
atomically; already selected in-flight responses remain unchanged.

Cleanup keeps the intercept installed until `WebDriver.quit()` terminates the
session. Removing it early could release background traffic to the backend. Queued
artificial delays are canceled and in-flight callbacks are drained up to five seconds.
The quality gate is verified even when UI assertions succeed. Repeated mocked-session
cleanup rechecks the quality gate without quitting twice. The runner closes any
browsers left open by an interrupted test.

## Boundaries

- The response serializer checks compatible generated types (including collection
  elements) and custom-subclass serialization; it is not complete nested JSON Schema
  validation. The QA controls the values, including required business data.
- There is no request body/header matcher, response sequence, or automatic state
  transition. `onRefresh()` is tied to framework-mediated refresh, not application
  polling or arbitrary browser reloads.
- Wildcards are whole path segments, not regular expressions or arbitrary URL suffixes.
  The engine detects overlaps between configured rules; it does not route requests
  through a complete backend route table.
- Selenium 4.44.0 is the configured baseline; Chrome is the validated initial target.
  Edge/Firefox request BiDi but require browser-specific validation. Safari with
  requested BiDi is rejected. Unsupported BiDi/cache commands fail initialization.
- Cache bypass is not proof of service-worker interception. Validate service workers,
  CORS preflights and actual download behaviour for the browser/product combination.
  OPTIONS is a separate operation and must be explicitly controlled when needed.
- The current browser strategy targets a single browsing context. Do not assume
  popup or multi-tab support without specific validation.
