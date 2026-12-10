# Best practices

[Documentation index](README.md) · [Request matching](request-matching.md)

## Model the test, not the backend

- Use the actual generated DTOs and specify their fields directly. Keep IDs and
  related payload values consistent yourself. No framework mapping or business
  logic should reconstruct the response.
- Reuse small Java helpers or scenario groups only when they genuinely represent
  shared test data. Prefer fresh instances and immutable constants over global
  mutable fixtures. `include()` composes rules, not domain state or overrides.
- Use synthetic IDs for resources that do not exist in QA. Do not run real backend
  setup journeys solely to create the same data that the frontend mock supplies.
- Use normal UI assertions for behaviour. Use `mustBeCalled()` for HTTP interactions
  essential to the expected behaviour. Accessory calls can remain optional. Use
  `mustNotBeCalled()` to assert that a forbidden HTTP interaction never happens.

## Keep matching intentional

- Start from operation enum constants, not copied URLs. For the ordinary case,
  `baseUrl()` plus `on()` and `respondWith()` are sufficient.
- Use a wildcard when every ID legitimately receives the same payload. For
  entity-specific payloads use exact IDs or explicitly selected lists. Omitted
  path parameters do not update the payload with the requested ID.
- Keep response and pass-through query parameters exact. Required query names must
  be supplied for these rules. For prohibitions, omit query selectors when every
  query must be forbidden.
- Protection is operation-level, not a blanket BFF blockade. Use
  `mustNotBeCalled()` for other operations that must not run, particularly unintended
  writes. Review uncontrolled traffic when designing a new scenario.
- Use disjoint matchers; do not rely on precedence between default and specific
  responses. When literal and wildcard routes share a method and shape, constrain
  the wildcard values as appropriate.
- Avoid marking every mock mandatory. Background, conditional, cached and unrelated
  requests may not run on every execution. A mandatory list/wildcard is satisfied
  by any one matching delivery; use separate rules to require several IDs.

## Keep the tests safe and maintainable

- Prefer declared status and DTO responses. Use `rawResponse()` only for a deliberate
  invalid-response test. Do not treat it as a substitute for fixing incorrect data.
- Select the real browser-facing base URL using environment properties. Authentication,
  UI assets and other out-of-scope calls may still depend on QA availability.
- For delays, assert observable loading behaviour using standard waits instead of
  fixed sleeps. Ensure the test timeout covers the selected artificial delay.
- Keep credentials, personal information and production data out of payload fixtures
  and mock IDs. The engine's safe journal omits raw URL/query/body/header values;
  verbose Selenium protocol logging is separate and may expose HTTP metadata.
- Validate new scenarios first with an offline fixture test, then with the real
  browser and product environment. Preserve the integrated tests for behaviour that
  depends on actual backend data, validation or persistence.
