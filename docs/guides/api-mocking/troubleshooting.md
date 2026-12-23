# Troubleshooting and validation

[Documentation index](README.md) · [Architecture](architecture.md)

## Common errors

| Symptom | Meaning and action |
| --- | --- |
| `missing required mocks=[...]` | A `mustBeCalled()` rule was not delivered. Check browser-facing base URL, path/query selectors, caching, UI actions and whether the rule is genuinely mandatory. The internal report still uses the term required. |
| `violations=...` / `UNEXPECTED` | A controlled request had no matching rule. Check expected operation, path values and exact query. Add a disjoint mock or an intentional pass-through; do not disable the quality gate. |
| `TRANSPORT_ERROR` | A BiDi command failed or did not complete. Check the logged action, rule, allowlisted protocol error code, browser/driver/Selenium versions and timeouts. This is not an intentional `simulateNetworkError()` outcome. |
| `OUT_OF_SCOPE_GONE` | Diagnostic only: a structured BiDi `no such request` response confirmed that a request outside all rules was no longer blocked when the worker tried to continue it. No mock is counted as delivered. All controlled requests and other protocol failures retain the normal quality gate. |
| `Duplicate or ambiguous mock/pass-through request` | Two configured matchers can answer the same request. Refine path sets or query values; do not rely on declaration order. |
| `FORBIDDEN` | The frontend attempted a request declared with `mustNotBeCalled()`. The request is blocked and its rule ID is reported. Investigate the unexpected interaction; do not convert it to a simulated network failure. |
| `Duplicate or ambiguous forbidden/mock/pass-through request` | A prohibition overlaps another rule. Use disjoint path/query selectors. Without query selectors a prohibition matches every query. |
| `mustNotBeCalled/passThrough cannot be combined...` | Choose exactly one intention for the rule; a prohibition or pass-through has no response, delivery obligation or refresh. |
| Unknown/duplicate path parameter | Use the generated template's variable name, only once per rule. Omit a parameter for a wildcard; don't pass null or an empty list. |
| Missing/unknown query parameter | Check required and optional query definitions in the enum metadata and the request actually sent by the frontend. |
| `No unique contract response for status/media type/payload` | Use the correct generated DTO or explicit declared status/media type. Check for unsupported schema shapes or responses absent from OpenAPI. |
| Browser was not used / mock scenario constructor error | Use a public no-argument scenario class and acquire the browser through the normal configured gateway in the active test. |
| Generated `BffOperation` is missing | Install updated framework and common artifacts, then run product generation/compilation. The enum is a generated source, not a committed file. |
| Real backend received a request | Check origin, method and complete path shape. Unconfigured operations may reach the backend by design. Check whether a response or prohibition rule actually covers the request. Also verify the actual browser/cache/service-worker/CORS behaviour. |

## Journal and quality gate

The engine records mock, explicit pass-through, forbidden, unexpected-request and
transport outcomes with safe HTTP methods and mock IDs. Candidate IDs can help identify a
query mismatch. The report intentionally omits raw URL/query values, cookies,
headers and bodies. Use non-sensitive rule IDs. The journal is bounded but violation
counts and missing mandatory-rule checks are never truncated.

A blocked request fails the test even if the UI handles the error. A matching mock
is marked delivered only after a successful BiDi command. The framework verifies
on browser close and repeats the check on repeated mocked cleanup. To diagnose a
missing mock, inspect the test's expected frontend operation and selectors rather
than removing `mustBeCalled()` reflexively.

## Local validation

Run from the repository root with Maven, Java 17+ and project dependencies.

```bash
# Framework unit tests, including the matching engine.
mvn -f frontend-e2e-framework/pom.xml -pl web-core -am clean test

# Opt-in local real Chrome/ChromeDriver tests; no remote product needed.
mvn -f frontend-e2e-framework/pom.xml -pl web-core -am test \
  -DapiMock.browserTests=true -Djunit.jupiter.execution.timeout.default=30s

# Install framework and common before building the separate products.
mvn -f frontend-e2e-framework/pom.xml install -DskipTests
mvn -f common/pom.xml clean test \
  -Dtest=ApiMockBuilderTest,OpenApiOperationEnumGeneratorTest,ApiMockTestContextTest,ApiMockExtensionIntegrationTest
mvn -f common/pom.xml install -DskipTests

# DTO and matching fixture verification (no product browser session).
mvn -f interop/pom.xml clean test \
  -Dtest=WebConsumerAgreementVersionAlertsFixtureTest,ArchitectureRulesTest

# SEND enum-generation compatibility.
mvn -f send/pom.xml clean test -Dtest=BffOperationGenerationTest
```

The local browser tests use an embedded HTTP server and assert that mocked/blocked
requests do not reach it, while authorized and out-of-scope requests do. They also
cover refresh, native click navigation, input clearing, delays, binary responses,
network errors, independent sessions, multiple origins, finite path selection and
prohibition-only scenarios (both with and without a forbidden call).
Run the browser tests in CI as well as local development.

## Product QA validation

Once the artifacts are installed and the environment is available, run the four
existing Agreement contracts:

```bash
mvn -f interop/pom.xml test \
  -Dtest=WebConsumerAgreementVersionAlertsContractTest \
  -Dspring.profiles.active=qa
```

These use the existing product authentication and UI. Check the actual contract
report and execute an opt-in product Cucumber scenario before wider adoption.
Passing fixture tests does not prove browser transport compatibility in every
product or environment. Follow the normal project setup for credentials and profiles.
