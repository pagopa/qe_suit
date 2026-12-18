# Quick start

[Documentation index](README.md) · [DSL reference](api-reference.md)

## 1. Generate the contract and install the infrastructure

From the repository root, build the shared framework and common module. The
product build then generates the BFF operation enum alongside the existing client
and DTO sources. See [validation commands](troubleshooting.md#local-validation).

In PDND, import the generated enum constants and models from the BFF package:

```java
import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;
import it.pagopa.infrastructure.suit.mocking.ApiMockScenario;
import it.pagopa.interop.generated.openapi.clients.bff.model.CertifiedAttributesResponse;
import java.util.List;
import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.*;
```

SEND uses its own generated BFF package and browser-facing base URL.

## 2. Declare the scenario

The following is a complete scenario class for the certified-attributes operation.
It can be nested in a JUnit test. Whether it is sufficient for a particular page
depends on the other requests that page performs.

```java
public static final class EmptyCertifiedAttributesMock implements ApiMockScenario {
    @Override
    public void configure(ApiMockBuilder mock) {
        mock.baseUrl("${interop.api.base-url.bff}");

        mock.on(GET_CERTIFIED_ATTRIBUTES)
                .respondWith(new CertifiedAttributesResponse().attributes(List.of()))
                .mustBeCalled();
    }
}
```

This returns the same empty attributes response for any tenant. To mock only
specific tenant IDs, add `.pathParam("tenantId", TENANT_ID)` or a list of IDs before
`respondWith()`. The entire GET operation remains guarded: unmatched IDs are blocked.

No separate protection declaration is required. To forbid an operation, write
`mock.on(UPGRADE_AGREEMENT).mustNotBeCalled()`; it needs no response.
To permit a real request explicitly, use `passThrough()`.

## 3. Attach it to a test

```java
@ApiMock(EmptyCertifiedAttributesMock.class)
@Test
void showsEmptyAttributes() {
    // Use the product's standard browser gateway and normal page assertions.
}
```

This is an integration outline: the test must actually acquire a browser through
the product's configured gateway and exercise the page. A selected mock scenario
with no browser session is an error. For complete browser contract tests see the
[Agreement examples](../../../interop/src/test/java/it/pagopa/interop/suite/contract/agreement/WebConsumerAgreementVersionAlertsContractTest.java)
and [JUnit integration](junit.md).

For Cucumber, see [Cucumber integration](cucumber.md).

## 4. Refine the rules using the expected HTTP contract

Identify the frontend operations from its source or API contract. Add the expected
responses as generated DTOs; add specific path and query values when relevant.
For an operation that needs different payloads for different IDs, declare separate,
disjoint rules. Do not rely on declaration order.

Run the test. The browser receives the configured responses; normal UI assertions
remain in the test. On close the infrastructure checks for blocked requests,
transport errors and missing `mustBeCalled()` rules. A passing UI assertion alone
does not override the quality gate.

For a quick check without Selenium, create the configuration using
`ApiMockTestContext.configuration(Scenario.class, propertyResolver)` and exercise a
`MockingEngine` directly, as the Agreement fixture test does.
