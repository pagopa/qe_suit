# API reference

[Documentation index](README.md) · [Request matching](request-matching.md)

The QA-facing API is `ApiMockBuilder`. `configure(ApiMockBuilder mock)` is the
entry point of an `ApiMockScenario`. The examples below use PDND's generated
`BffOperation` constants and actual generated DTOs; variable names stand for
scenario-specific DTOs or IDs. Unless specified, snippets are independent alternatives.

## Configuration and request selectors

### `baseUrl(String url)`

**Purpose:** select the browser-facing backend for subsequent rules.

```java
mock.baseUrl("${interop.api.base-url.bff}");
```

The runner resolves Spring placeholders, including nested defaults. The result
must be an absolute HTTP(S) URL without credentials, query or fragment. The base
path is prepended to the generated operation path. A later `baseUrl()` affects
only later declarations; existing rules retain their original base URL. Use this
when a scenario controls more than one backend. Do not select a server-side URL
that differs from the URL used by the browser.

### `on(ApiOperation operation)`

**Purpose:** start a rule for a generated operation.

```java
mock.on(GET_AGREEMENT_BY_ID).respondWith(agreement);
```

Returns a `RuleBuilder`. The generated method/path, parameter metadata and
response definitions are used automatically. A rule must explicitly declare one
response mode, `mustNotBeCalled()` or `passThrough()`. A mock response automatically places the entire
operation in scope. Multiple rules for one operation are permitted only when their
HTTP matchers are disjoint. No operation-order or rule-order semantics apply.

### `pathParam(String name, Object value)`

**Purpose:** restrict the path variable to one or more values for any rule.

```java
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", ID_1).respondWith(agreement);
// Alternative: any one of these IDs, same response.
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", List.of(ID_1, ID_2)).respondWith(agreement);
// Alternative: omit agreementId to match any non-empty single segment.
mock.on(GET_AGREEMENT_BY_ID).respondWith(agreement);
```

A value may be a scalar (e.g. UUID, String, Number or enum) or a non-empty collection
of scalar values. Values are encoded as single URL path segments. An omitted
parameter is a wildcard. Multiple parameter constraints must all match.
Unknown names, duplicate declarations, empty/null values or collections and dot
segments are rejected. Lists are snapshotted. A wildcard does not populate DTO
fields. See [request matching](request-matching.md) for precise scope semantics
and limitations involving literal paths with the same shape.

### `query(String name, Object... values)`

**Purpose:** declare an exact query parameter value or array.

```java
mock.on(GET_CONSUMER_AGREEMENTS)
        .query("offset", 0).query("limit", 10)
        .query("eservicesIds", ESERVICE_ID_1, ESERVICE_ID_2)
        .respondWith(firstPage);
```

The name must be declared in OpenAPI. A scalar accepts one value; an array accepts
multiple scalar values or a `List`. Supports form/explode, comma-separated,
space-delimited and pipe-delimited array serialization. For response and pass-through
rules, required query parameters must be present. The decoded query multimap must
match exactly; order is ignored,
repeated values are retained. Omitted optional parameters must be absent. Unknown,
duplicate, null/empty or unsupported object/content-encoded queries fail configuration.
Use separate rules to simulate pagination and distinct filter combinations.
For `mustNotBeCalled()` only, omitting all query selectors forbids every query
(including absent or invalid required parameters). Supplying one or more query
selectors instead matches the exact complete query multimap. Required query
validation is not applied to a prohibition; it is an assertion, not a response.

### `id(String value)`

**Purpose:** assign a human-readable rule ID for diagnostics.

```java
mock.on(GET_AGREEMENT_BY_ID).id("agreement-detail").respondWith(agreement);
```

Optional; by default the builder uses the sanitized operation ID and an occurrence
number. Mock IDs must be unique and contain only letters, digits, `_`, `-`, and `.`.
Use descriptive non-sensitive names. A pass-through is logged as an allowed request,
not as a delivered mock ID.

### `include(ApiMockScenario scenario)`

**Purpose:** reuse an explicitly chosen group of Java mock declarations.

```java
mock.include(new SharedAttributesMock());
```

Invokes `configure()` on the supplied scenario with the same builder. It does not
reset the current base URL or create a separate session. The included scenario can
select its own base URL, which remains selected until changed. Ordinary Java helper
methods are also appropriate. Reuse is optional; duplicate or overlapping rules
fail instead of overriding earlier declarations.

## Expectations and real traffic

### `mustBeCalled()`

**Purpose:** require successful application of a specific mock at least once per
browser session.

```java
mock.on(GET_AGREEMENT_BY_ID)
        .pathParam("agreementId", AGREEMENT_ID)
        .respondWith(agreement)
        .mustBeCalled();
```

Without it, the rule is optional: if the frontend calls the API, it receives the
mock; if it never calls the API, this rule alone does not fail the test. With it,
the final quality gate fails if the rule was never delivered. A matching request
selected by the engine is not enough: the BiDi command must complete successfully.
An intentionally simulated network failure counts when its abort command succeeds.

Use it for responses essential to the UI contract, not every accessory or cached
API. For example, an archive-success banner might incorrectly appear without the
archive HTTP call; marking the archive rule mandatory catches that regression even
if the UI assertion succeeds. For a finite list of IDs or a wildcard, one matching
call satisfies the rule. It does not check exact call count, call order, successful
HTTP status, per-ID delivery, or per-refresh delivery. Separate disjoint rules are
needed to require calls for several individual IDs.

### `mustNotBeCalled()`

**Purpose:** forbid a request, independently of UI assertions.

```java
mock.on(UPGRADE_AGREEMENT).mustNotBeCalled();
// Alternative: forbid upgrades only for these IDs.
mock.on(UPGRADE_AGREEMENT).pathParam("agreementId", List.of(ID_1, ID_2))
        .mustNotBeCalled();
// Alternative: forbid one exact query combination.
mock.on(GET_CONSUMER_AGREEMENTS).query("offset", 0).query("limit", 10)
        .mustNotBeCalled();
```

The first matching request attempt is aborted before reaching the backend and
recorded as `FORBIDDEN` with its rule ID. The final quality gate fails even if the
frontend handles the error. If no matching request occurs, the rule passes.
Omitted path variables match any single non-empty segment. With no `query()`
selectors, every query is forbidden; with selectors, the complete decoded query
must match exactly. Other requests can reach the backend unless a separate rule
controls them. This is not a simulated network error: a prohibition is a test
failure, while `simulateNetworkError()` is an intentional response outcome.

No response, status, headers, delay, refresh, `mustBeCalled()` or `passThrough()`
may be combined with a prohibition. Overlapping rules are rejected. A scenario
containing only prohibitions is valid.

### `passThrough()`

**Purpose:** explicitly permit a selected request to contact the real backend.

```java
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", MOCK_ID).respondWith(agreement);
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", REAL_ID).passThrough();
```

A pass-through requires no additional declaration. Query matching remains exact.
If there is a mock response for the same operation, all unmatched requests remain
blocked. Otherwise the pass-through only observes its own matching requests and
unrelated requests continue normally. Pass-through cannot be combined with any
response mode, `mustBeCalled()`, `mustNotBeCalled()`, delay, headers, status or
refresh response. It must not overlap another rule. Use only when the real backend
interaction is intentional.

## Response definition

The response configuration methods below are available on both `RuleBuilder` and
the `ResponseBuilder` supplied by `onRefresh()`, except `onRefresh()` itself.
Choose exactly one of `respondWith`, `respondWithoutBody`, `respondWithBytes`,
`respondWithFile`, `simulateNetworkError` or `rawResponse` per response.

### `respondWith(Object payload)`

**Purpose:** supply the actual generated DTO, or a supported scalar/list/map
response defined by the OpenAPI contract.

```java
mock.on(GET_CERTIFIED_ATTRIBUTES)
        .respondWith(new CertifiedAttributesResponse().attributes(List.of()));
```

The builder selects the unique compatible declared numeric 2xx response if no
status is specified. It serializes directly with Jackson, including the generated
DTO annotations. Incompatible DTO types, collection elements and subclasses with
extra serialized fields are rejected. The QA must populate the data needed by the
scenario: the serializer does not fill missing properties or validate every nested
schema constraint. Null payloads are not accepted. Use `rawResponse` only for
intentional faults outside the contract.

### `status(int status)`

**Purpose:** select an HTTP status explicitly, usually for an error or multiple
possible success responses.

```java
mock.on(GET_AGREEMENT_BY_ID).status(404).respondWith(problem);
```

The status and payload must be compatible with a declared response. Exact status
wins over a status range or `default`; an incompatible exact response cannot fall
back to `default`. Valid final HTTP statuses are 200–599. If several compatible
responses remain, select status/media type explicitly. It is not a request matcher.

### `mediaType(String mediaType)`

**Purpose:** resolve multiple possible response content types or choose the desired
format. Normally unnecessary for a single compatible JSON response.

```java
mock.on(GET_CERTIFIED_ATTRIBUTES)
        .mediaType("application/json")
        .respondWith(new CertifiedAttributesResponse().attributes(List.of()));
```

The media type must select a compatible response declared by OpenAPI. Setting the
`Content-Type` via `header()` is equivalent to selecting the media type. For JSON
DTOs the selected content type must be `application/json` or end in `+json`.

### `header(String name, String value)`

**Purpose:** add a response header used by the frontend.

```java
mock.on(GET_AGREEMENT_BY_ID).status(429).respondWith(problem)
        .header("Retry-After", "30");
```

Header names must be valid HTTP tokens, cannot be duplicated case-insensitively,
and cannot contain CR/LF in their values. `Content-Length` and `Transfer-Encoding`
are managed by the transport and cannot be set manually. Additional headers are not
full-schema validated. `Content-Type` is treated as `mediaType()`.

### `respondWithoutBody()`

**Purpose:** return a contract response without content, often 204.

```java
mock.on(MARK_NOTIFICATIONS_AS_READ_BY_ENTITY_ID)
        .pathParam("entityId", AGREEMENT_ID)
        .respondWithoutBody();
```

The status is inferred if there is exactly one compatible numeric success response
without content; otherwise select it using `status()`. It cannot be used to replace
a declared JSON body with an empty body accidentally. Statuses 204, 205 and 304,
and HEAD responses, cannot carry a body.

### `respondWithBytes(byte[] bytes)` / `respondWithFile(Path path)`

**Purpose:** supply a response with a declared binary schema, such as a PDF or ZIP.

```java
mock.on(GET_AGREEMENT_CONTRACT)
        .pathParam("agreementId", AGREEMENT_ID)
        .respondWithFile(Path.of("src/test/resources/contracts/sample.pdf"));
```

Files are read during configuration, not during network interception. Bytes are
preserved and defensively copied. Missing/unreadable files fail configuration.
The contract must declare a compatible binary response. Add a suitable
`Content-Disposition` if the UI needs it. File paths are resolved relative to the
process working directory unless an absolute `Path` is supplied. Do not commit
real personal documents or credentials as fixtures.

## Timing and fault injection

### `delay(Duration duration)`

**Purpose:** simulate response latency for loading, disabled controls or timeouts.

```java
mock.on(GET_AGREEMENT_BY_ID).respondWith(agreement).delay(Duration.ofSeconds(2));
```

The artificial delay is limited to 0–60,000 milliseconds. It can be combined with a
response or a simulated network error, not with pass-through or a prohibition. A delay is not a test
sleep: use the normal page waits and assertions to observe the UI. Allow enough
browser/test timeout for the selected response.

### `simulateNetworkError()`

**Purpose:** simulate a request failure without any HTTP response.

```java
mock.on(GET_AGREEMENT_BY_ID).simulateNetworkError().mustBeCalled();
```

The transport fails the request intentionally; the frontend receives a network
failure rather than HTTP 500. No HTTP status, media type, headers or payload can
be combined with this mode. It is an expected mock outcome, not a quality-gate
violation if the BiDi command succeeds. A real failure of the command is still a
violation. Use for offline or network-error handling tests.

### `rawResponse(int status, String mediaType, byte[] body)`

**Purpose:** explicitly inject a non-contract response, for example malformed JSON
or an undeclared error status.

```java
mock.on(GET_AGREEMENT_BY_ID).rawResponse(200, "application/json",
        "{invalid".getBytes(StandardCharsets.UTF_8));
```

This bypasses OpenAPI response selection, not matching, scope or basic HTTP response
validation. Use only when the test intentionally verifies resilience to contract
violations. Do not use it as a shortcut instead of the generated DTO.

### `onRefresh(Consumer<ResponseBuilder> configure)`

**Purpose:** replace the response after the framework explicitly refreshes the browser.

```java
mock.on(GET_AGREEMENT_BY_ID)
        .pathParam("agreementId", AGREEMENT_ID)
        .respondWith(activeAgreement)
        .onRefresh(r -> r.respondWith(suspendedAgreement))
        .mustBeCalled();
```

Declare one complete replacement response, not a merge. Status, headers, delay and
payload are independently configured. Every matching rule keeps the same request
matcher. All configured replacements are applied atomically before framework
`refresh()`; later refreshes keep the replacement, not a response sequence. In-flight
requests keep the response selected before the refresh. Application polling, an
application-triggered refresh or a keyboard reload do not trigger this hook by
themselves. This simulates a change in responses, not a backend domain transition.
