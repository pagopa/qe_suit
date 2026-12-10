# Request matching

[Documentation index](README.md) · [DSL reference](api-reference.md)

## Rules define what the browser may do

Declare the intention using `on()` and a response, `mustNotBeCalled()` or
`passThrough()`. The framework automatically derives the necessary HTTP protection.

```java
mock.baseUrl("${interop.api.base-url.bff}");
mock.on(GET_AGREEMENT_BY_ID)
        .pathParam("agreementId", AGREEMENT_ID)
        .respondWith(agreement);
```

The builder automatically guards the whole generated operation
`GET /agreements/{agreementId}` at the configured base URL. The rule only answers
for `AGREEMENT_ID`. This is intentional: an unexpected ID or query on the same
operation must not silently reach the real BFF.

| Request (relative to base URL) | Decision |
| --- | --- |
| GET `/agreements/AGREEMENT_ID` | MOCK |
| GET `/agreements/OTHER_ID` | BLOCK |
| GET `/agreements/AGREEMENT_ID?extra=1` | BLOCK |
| DELETE `/agreements/AGREEMENT_ID` | OUT_OF_SCOPE |
| POST `/agreements/AGREEMENT_ID/upgrade` | OUT_OF_SCOPE |
| GET `/catalog` | OUT_OF_SCOPE |

The last three are different operations, not descendants of a URL-prefix scope.
They may reach the real BFF. To guard upgrade, for example, add:

```java
mock.on(UPGRADE_AGREEMENT).mustNotBeCalled();
```

Now every matching upgrade attempt is blocked and recorded as a `FORBIDDEN`
violation. No response or other rule is required; a prohibition-only scenario is valid.
An undeclared operation can still reach the real BFF.

## Path parameter semantics

`on(operation)` accepts `pathParam(name, value)` for every rule type. No numeric parent levels, path concatenation or dummy parameter
values are required.

```java
// Any agreementId
mock.on(GET_AGREEMENT_BY_ID).respondWith(agreement);

// One agreementId (alternative configuration)
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", ID_1).respondWith(agreement);

// Either agreementId (alternative configuration)
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", List.of(ID_1, ID_2)).respondWith(agreement);
```

These are three alternatives, not three rules to declare together.

| Path selector | Meaning |
| --- | --- |
| Parameter omitted | Any non-empty single path segment |
| Scalar | That exact encoded segment |
| Non-empty collection | Any one of those encoded segments |
| Several constrained parameters | All constraints must hold (Cartesian product of value sets) |

Partial selection is supported:

```java
mock.on(GET_CATALOG_ESERVICE_DESCRIPTOR)
        .pathParam("eserviceId", ESERVICE_ID)
        .respondWith(descriptor);
```

This rule responds to any descriptor ID for that e-service. The implicit scope
still guards the entire descriptor GET operation, including other e-service IDs.
Use a finite list for `descriptorId` if you want to limit the response to known
versions. The DTO is identical for every request satisfying the rule: no ID is
copied from the request into the response.

Prohibitions can also be narrowed:

```java
mock.on(UPGRADE_AGREEMENT).pathParam("agreementId", List.of(ID_1, ID_2))
        .mustNotBeCalled();
```

Only those upgrade IDs are forbidden. Other IDs reach the real backend unless a
separate rule controls them. If a mock response also exists for the same operation,
its automatic whole-operation protection still blocks unconfigured variants.

Unknown names, repeated declarations, empty/null collections, empty path values
and dot segments are rejected. Values are scalar wire values (e.g. UUID, String,
Number or enum); the builder performs RFC 3986 segment encoding. Matching uses the
raw encoded path, not a decoded path or a regex. For example `a/b` becomes `a%2Fb`,
not two segments. Omitted values never match an empty segment or an extra path suffix.
Templates with embedded placeholders (`{id}.json`) or repeated placeholder names
are explicitly rejected. The currently configured PDND and SEND BFF paths use
whole-segment, non-repeated placeholders.

## Query matching is exact

```java
mock.on(GET_CONSUMER_AGREEMENTS)
        .query("offset", 0).query("limit", 10)
        .respondWith(firstPage);
mock.on(GET_CONSUMER_AGREEMENTS)
        .query("offset", 10).query("limit", 10)
        .respondWith(secondPage);
```

Query order is irrelevant; all names, decoded values and repeated-value counts must
match. Additional, absent or different values do not match. Required query parameters
from OpenAPI must be declared in response and pass-through rules; omitting an
optional query parameter means it must be absent. Automatic protection for mocked
operations ignores query, so unexpected queries remain blocked. Array queries use
the OpenAPI style/explode metadata supported by the builder.

For `mustNotBeCalled()` only, no query selectors means any query (even absent
required parameters or unexpected filters). Once a `query()` is specified, the
complete decoded query must match exactly. For example, a prohibition on
`offset=0&limit=10` does not forbid `offset=10&limit=10` or a query with an extra
parameter, unless another rule independently controls that request.

## Ambiguity is a configuration error

The following configuration is invalid because both rules can answer the same request:

```java
mock.on(GET_AGREEMENT_BY_ID).respondWith(defaultAgreement);
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", ID_1).respondWith(agreement1);
```

Declare disjoint value sets instead:

```java
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", ID_1).respondWith(agreement1);
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", ID_2).respondWith(agreement2);
```

Overlap detection compares origin, method, complete segment patterns and exact
query multimap. It rejects wildcard vs finite, intersecting finite lists, literal vs
variable path intersections and overlaps between response, pass-through and forbidden
rules, including rules with different operation IDs. There is no first-match,
last-match or priority override. Different methods, origins or exact queries do not
overlap, except that a prohibition without query selectors overlaps any query on
the same matching path.

HTTP does not carry an OpenAPI operation ID. A wildcard matches any segment with
that wire shape, including a literal path of another operation if it has the same
method and shape. This engine does not apply the backend's static-route precedence
or classify all unconfigured operations. Use a finite path selector when that
matters; declaring intersecting rules with the same query is rejected rather than
silently picking one. Different path shapes (including additional segments) and
methods are not captured merely because they share a prefix.

## Pass-through and decisions

```java
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", MOCK_ID).respondWith(agreement);
mock.on(GET_AGREEMENT_BY_ID).pathParam("agreementId", REAL_ID).passThrough();
```

`MOCK_ID` is simulated, `REAL_ID` reaches the real BFF, and other IDs are blocked.
A stand-alone pass-through is also valid. It allows and records matching requests;
it does not block unrelated requests if the operation has no response rule.

| Decision | Meaning |
| --- | --- |
| MOCK | Selected response or intentional simulated network error |
| ALLOW | Explicit pass-through rule |
| OUT_OF_SCOPE | Real traffic outside the controlled operation(s) |
| BLOCK | Explicitly forbidden (`FORBIDDEN`) or unexpected (`UNEXPECTED`) controlled request; abort and record a violation |

A blocked request fails the final quality gate even if the application catches the
error. `mustBeCalled()` adds a separate obligation: that rule must be successfully
applied at least once per browser session, not once per ID or per refresh.
