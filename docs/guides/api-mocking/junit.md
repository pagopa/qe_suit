# JUnit integration

[Documentation index](README.md) · [Quick start](quick-start.md)

Annotate a normal test method, test class, or `@TestFactory` with `@ApiMock` from
`it.pagopa.infrastructure.suit.mocking`. A method annotation takes precedence over
a class annotation. Select a scenario implementing `ApiMockScenario` with a public
no-argument constructor. A nested class must be `public static`; a top-level class
must be public. Scenario classes can stay close to the test or be shared in the
appropriate product infrastructure package.

## Ordinary test

```java
@ApiMock(EmptyCertifiedAttributesMock.class)
@Test
void showsEmptyAttributes() {
    // Acquire the browser through the existing product gateway and assert the page.
}
```

The example shows the annotation, not a complete page test. The standard Spring
configuration and browser lifecycle still apply. A selected mock scenario without
a browser session fails; no manual call to enable interception is necessary.

## Browser contract test

For dynamic contract tests, use the normal `WebBrowserContractValidator` in each
factory. Preserve its explicit invocation for contract reporting.

```java
@ApiMock(ArchivingDescriptorMock.class)
@TestFactory
Stream<DynamicTest> agreementDetail() {
    return webContractValidator
            .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
            .on(ConsumerAgreementPage.class, AGREEMENT_ID)
            .tests(Stream.of(new WebScenario<>(
                    "Shows the update available banner",
                    page -> {},
                    page -> assertThat(page.alerts()).isNotEmpty()
            )));
}
```

Use specific UI assertions in real tests. The full tested fixture definitions and
assertions are in [WebConsumerAgreementVersionAlertsContractTest](../../../interop/src/test/java/it/pagopa/interop/suite/contract/agreement/WebConsumerAgreementVersionAlertsContractTest.java).
The test continues to authenticate as the chosen user and navigate through the real
frontend. Do not prepare agreement data via real backend journeys when the purpose
is to exercise a synthetic frontend contract.

## Lifecycle and isolation

A new mock context is created for every dynamic child, not for the entire factory.
Create the browser inside the child, not in factory setup. Do not create a browser
in a constructor, `@BeforeAll`, an eager singleton, or a separately spawned test
thread. Browser construction must use the product's standard gateway/adapter
configuration after the runner has established its mock binding.

Ordinary parallel executions use separate runner-thread bindings and session-local
engines. Preemptive timeouts, manual thread handoffs, and externally managed browsers
are not supported by this integration. The runner closes browsers on failures as
well as success; the HTTP quality gate runs on close, including when UI assertions
already passed.

## Fast fixture tests

Verify matching and payloads without a browser or QA access:

```java
var environment = new MockEnvironment()
        .withProperty("interop.api.base-url.bff", "https://fixture.example.invalid/bff");
var config = ApiMockTestContext.configuration(
        ArchivingDescriptorMock.class, environment::resolveRequiredPlaceholders);
var engine = new MockingEngine(config);
```

Use `engine.decide(method, url)` for deterministic matching assertions. To simulate
successful transport delivery, call `engine.completed(method, decision)` for a mock
and `engine.verify()` to check mandatory rules and violations. Selection alone does
not count as delivery. For a `mustNotBeCalled()` rule, a matching `decide()` already
records a violation; `verify()` fails even before transport completion. See the [fixture test](../../../interop/src/test/java/it/pagopa/interop/suite/contract/agreement/WebConsumerAgreementVersionAlertsFixtureTest.java)
for real DTO and quality-gate checks.
