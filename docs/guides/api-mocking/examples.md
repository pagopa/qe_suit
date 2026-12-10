# Examples

[Documentation index](README.md) · [DSL reference](api-reference.md)

These snippets assume `mock.baseUrl("${interop.api.base-url.bff}")` has been called
and generated BFF enum constants are statically imported. They are separate examples,
not rules to declare all at once. DTO variables are actual generated models prepared
with scenario-specific values; see the complete Agreement contracts for those values.

## Empty state, independent of tenant

```java
mock.on(GET_CERTIFIED_ATTRIBUTES)
        .respondWith(new CertifiedAttributesResponse().attributes(List.of()));
```

The frontend may query any tenant ID. Every matching request returns an empty list;
no tenant lookup or data creation is needed for this response.

## Two versions, different data

```java
mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
        .pathParam("eserviceId", ESERVICE_ID)
        .pathParam("descriptorId", V1)
        .respondWith(oldDescriptor)
        .mustBeCalled();
mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
        .pathParam("eserviceId", ESERVICE_ID)
        .pathParam("descriptorId", V2)
        .respondWith(latestDescriptor);
```

Both rules are disjoint. A third descriptor ID is blocked rather than fetched from
QA. If the scenario genuinely expects the same DTO for both versions, a single
rule with `.pathParam("descriptorId", List.of(V1, V2))` is possible; the response
will not be automatically modified to reflect each ID.

## Read-only scenario: guard an unexpected write

```java
mock.on(GET_AGREEMENT_BY_ID)
        .pathParam("agreementId", AGREEMENT_ID)
        .respondWith(agreement)
        .mustBeCalled();
mock.on(UPGRADE_AGREEMENT).mustNotBeCalled();
```

Reading details should not upgrade the agreement. An upgrade request is blocked and
fails the test. Other write operations are not automatically forbidden: declare
`mustNotBeCalled()` for each relevant operation. To prohibit only selected IDs,
add `pathParam()`. Do not add a response or `simulateNetworkError()` to this rule.

## Pagination

```java
mock.on(GET_CONSUMER_AGREEMENTS)
        .query("offset", 0).query("limit", 10)
        .respondWith(firstPage).mustBeCalled();
mock.on(GET_CONSUMER_AGREEMENTS)
        .query("offset", 10).query("limit", 10)
        .respondWith(secondPage).mustBeCalled();
```

The order of requests and query parameter order do not matter. Add any actual
optional filters expected from the frontend. The test should navigate to both pages
and assert the corresponding contents. Unconfigured pagination/filters are blocked.

## Successful operation without a response body

```java
mock.on(ARCHIVE_AGREEMENT)
        .pathParam("agreementId", AGREEMENT_ID)
        .respondWithoutBody()
        .mustBeCalled();
```

After clicking the archive action, assert the appropriate frontend outcome. The
contract supplies the status if its success response without content is unique.
The mock does not modify any actual agreement or automatically update GET data.

## Backend error, network failure and latency

```java
// Alternative A: declared application error (use the generated Problem DTO).
mock.on(GET_AGREEMENT_BY_ID).status(404).respondWith(problem).mustBeCalled();
// Alternative B: no HTTP response.
mock.on(GET_AGREEMENT_BY_ID).simulateNetworkError().mustBeCalled();
// Alternative C: slower normal response.
mock.on(GET_AGREEMENT_BY_ID).respondWith(agreement).delay(Duration.ofSeconds(3));
```

Use separate tests for different alternatives; do not combine overlapping rules.
Assert the corresponding error/loader UI. Simulated failures are not themselves
quality-gate violations when successfully delivered.

## Refresh changes the displayed state

```java
mock.on(GET_AGREEMENT_BY_ID)
        .pathParam("agreementId", AGREEMENT_ID)
        .respondWith(activeAgreement)
        .onRefresh(r -> r.respondWith(suspendedAgreement))
        .mustBeCalled();
```

Assert ACTIVE before the explicit framework refresh and SUSPENDED afterwards. Both
payloads are supplied by the QA; the framework replaces the entire response, not
just its state property. Subsequent refreshes use the second payload.

## Explicitly permit one real request

```java
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", SYNTHETIC_ID).respondWith(agreement);
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", REAL_ID).passThrough();
```

Only the selected real ID passes through inside the implicit scope; unconfigured
IDs are blocked. The test is now intentionally hybrid. Do not use this with
mutating operations unless real backend changes are part of the test design.
