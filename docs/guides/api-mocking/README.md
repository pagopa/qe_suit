# OpenAPI-driven Java API mocking

API mocking is an opt-in frontend E2E mode for PDND Interoperability and SEND.
The test drives a real browser and the real frontend. Selenium WebDriver BiDi
intercepts selected HTTP requests and supplies deterministic responses instead of
contacting the real BFF for those requests.

Use it to test UI behaviour independently of backend data preparation, for example
version alerts, loading states, pagination, empty states and error handling. It is
not a replacement for integrated frontend/backend tests or backend contract tests.
Authentication, page assets and other operations outside the selected scope can still
reach the real environment. It is not an offline application emulator.

## Start here

```java
mock.baseUrl("${interop.api.base-url.bff}");
mock.on(GET_CERTIFIED_ATTRIBUTES)
        .respondWith(new CertifiedAttributesResponse().attributes(List.of()))
        .mustBeCalled();
```

This controls the generated `GET_CERTIFIED_ATTRIBUTES` operation for any tenant ID.
All matching requests receive the same DTO. No HTTP path, status or content type
needs to be repeated when the contract uniquely determines them. An unexpected
query on that operation is blocked. `mustBeCalled()` means the rule must deliver
its mock at least once per browser session.

For an operation that must never be attempted, declare
`mock.on(UPGRADE_AGREEMENT).mustNotBeCalled()`. No response is needed.
The framework derives the protected HTTP operations from the rules; there is no
separate scope declaration. Use `passThrough()` only for intentional real traffic.

## Documentation

| Guide | Purpose |
| --- | --- |
| [Quick start](quick-start.md) | Create and run a first scenario |
| [Architecture](architecture.md) | Generation, DTOs, interception and lifecycle |
| [DSL reference](api-reference.md) | Purpose, syntax, examples and constraints for every method |
| [Request matching](request-matching.md) | Operation matching, path wildcards, exact queries and prohibitions |
| [JUnit](junit.md) | Ordinary tests, dynamic tests and contract reporting |
| [Cucumber](cucumber.md) | Attach a scenario using a Gherkin tag |
| [Examples](examples.md) | Common test patterns and fault injection |
| [Best practices](best-practices.md) | Designing isolated and maintainable scenarios |
| [Troubleshooting](troubleshooting.md) | Diagnostics, quality gate and local validation |

The complete PDND examples are in
[`WebConsumerAgreementVersionAlertsContractTest`](../../../interop/src/test/java/it/pagopa/interop/suite/contract/agreement/WebConsumerAgreementVersionAlertsContractTest.java).
The corresponding fixture test validates the generated payloads and matching without a browser.
