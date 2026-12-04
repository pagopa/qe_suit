# Scenario-Filtered Contract Suites

This guide explains how to build a vertical suite that runs only selected fuzz
scenarios (for example URL injection and empty string) across all existing API
contract test classes, without duplicating or modifying their factories.

Reference implementation:
`interop\src\test\java\it\pagopa\interop\suite\UrlInjectionAndEmptyStringContractSuiteTest.java`.

## When to use it

Use a scenario-filtered suite when you need to verify a specific category of
fuzz cases transversally, for example after a backend change that affects
input sanitization, or when a new `FuzzScenario` is introduced.

Do not use it to disable scenarios for normal runs: expectations and policy
skips (`skipScenario`) remain the place to declare that a scenario is not
applicable to a contract.

## Build a suite

Create a JUnit Platform suite under the module's `suite` package:

```java
@Suite
@GenerateContractReport
@IncludeEngines("junit-jupiter")
@SelectPackages("it.pagopa.interop.suite.contract")
@IncludeClassNamePatterns(".*\\.(Bff|M2Mv3)[^.]*ContractTest")
@ConfigurationParameters({
        @ConfigurationParameter(
                key = "contract.fuzz.scenarios",
                value = "REPLACED_WITH_URL_INJECTION,REPLACED_WITH_EMPTY_STRING"
        ),
        @ConfigurationParameter(key = "junit.jupiter.extensions.autodetection.enabled", value = "true"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "true"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.mode.default", value = "concurrent"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.config.strategy", value = "dynamic")
})
public class UrlInjectionAndEmptyStringContractSuiteTest {
}
```

Checklist:

1. **Select the scenarios** in `contract.fuzz.scenarios`: a comma-separated
   list of `FuzzScenario` constant names. Names are case-sensitive; spaces
   and duplicates are accepted. An empty list, an empty entry or an unknown
   name makes every selected factory fail with the list of allowed values,
   so a typo never produces a silently empty run.
2. **Select the classes** with `@IncludeClassNamePatterns`. Include only
   API contract classes (`<channel-prefix><domain-entity>ContractTest`) and
   exclude `Web*ContractTest`: the filter acts on generated cases, so a Web
   factory would still be invoked. Add new HTTP channel prefixes to the
   pattern when they are introduced.
3. **Keep automatic extension detection enabled.** It is already enabled in
   `interop\src\main\resources\junit-platform.properties`; the suite also
   declares it explicitly.
4. **Check the policies.** A selected scenario that the channel policy skips
   (today `REPLACED_WITH_SQL_INJECTION` in `BffApiContractConfig` and
   `M2Mv3ApiContractConfig`) produces no cases and is not reported.
5. **Name the suite after the selection** and place it in the `suite`
   package, so it is matched by the Surefire include `**/suite/**`.

Do not set `contract.fuzz.scenarios` in `junit-platform.properties`: it would
filter every run of the module. A `-Dcontract.fuzz.scenarios=...` on the
command line is also read as a JUnit configuration parameter and applies to
the whole launch; use it only intentionally.
The filter depends on the effective JUnit configuration, not on the presence
of an annotation on a particular runner: a runner without the annotation can
still receive the parameter from those other sources. With no effective
parameter, no filtering or exclusion warnings occur.

## Run it

Run the suite class from the IDE, or select it explicitly with Maven after
rebuilding the shared `common` dependency:

```powershell
mvn -f interop\pom.xml "-Dtest=UrlInjectionAndEmptyStringContractSuiteTest" test
```

It is a **live contract suite**: run it only against an authorized environment
and do not use broad Surefire selectors. The contract HTML report is generated
as for the other report-enabled runners (see
[Contract Test HTML Report](contract-html-report.md)).

## How it works

```text
@TestFactory (unchanged)
    ↓ suppliers + case planning
HttpContractInvocationBuilder.toDynamicTest()
    ↓ DynamicTest with ScenarioExecutable(scenario, original executable)
ContractScenarioSelectionExtension.interceptTestFactoryMethod()
    ↓ reads contract.fuzz.scenarios, filters the Stream lazily
JUnit registers and executes only the selected DynamicTests
```

Components, all in `common` package `it.pagopa.infrastructure.contract.http`:

- `ScenarioExecutable`: package-private `Executable` that carries the
  `FuzzScenario` of a generated case and delegates to the original execution.
  Display names and test sources are unchanged, so IDE navigation and reports
  are not affected.
- `ContractScenarioSelectionExtension`: Jupiter `InvocationInterceptor`
  registered through
  `common\src\main\resources\META-INF\services\org.junit.jupiter.api.extension.Extension`.
  - Without the parameter it returns the factory result unchanged: every
    other run behaves as before.
  - With the parameter it keeps only `DynamicTest` instances whose executable
    is a `ScenarioExecutable` with a selected scenario. Hand-written dynamic
    tests concatenated inside a factory are not marked, so they are excluded.
    Each excluded unmarked test emits a `WARN` identifying its display name,
    factory method and the active parameter. An unmarked executable is not
    necessarily hand-written: it could also come from another generator or
    have lost its marker. The warning makes that exclusion visible without
    changing the selection behavior. These tests are absent from the JUnit
    plan, not reported as `SKIPPED`; marked but unselected scenarios do not
    emit this warning.
  - It supports only factories returning `Stream<DynamicTest>` (all current
    API contract factories). Other return types and `DynamicContainer` nodes
    fail explicitly while a selection is active.

The engine, planner, DSL, policies, PST generation and existing contract test
classes are not modified.

## Known limits

- **Setup still runs.** Filtering happens after `.tests()`: payload, path and
  query suppliers are materialized and the planner runs for every selected
  factory, even when no case matches. Factories without matching cases end
  successfully with zero tests. Narrow the class pattern to reduce setup.
- **Ordinary tests are not filtered.** `@Test` methods in selected classes
  would run; current API contract classes contain only `@TestFactory` methods.
- **Undocumented JUnit behavior.** Jupiter builds dynamic tests from the
  value returned by the interceptor chain (verified on JUnit 6.0.3, managed by
  Spring Boot 4.0.3). The interceptor API does not explicitly guarantee that
  a transformed result is honored. This is covered by the launcher-based
  regression `ContractScenarioSelectionExtensionTest`: keep it and run it when
  updating Spring Boot or JUnit.

## Alternative considered: filtering in the builder

The other viable design filters planned cases inside
`HttpContractInvocationBuilder.tests()`, before `DynamicTest` creation, using
only documented JUnit APIs. It was not adopted for the prototype because:

- the selection would have to reach the builder through per-thread state set
  by an interceptor around `proceed()` and always cleared in `finally`;
- factories calling `.tests()` lazily, outside `proceed()`, would not see the
  selection;
- hand-written dynamic tests do not pass through the builder, so every class
  containing them would need an explicit helper call.

It remains the fallback if a future JUnit version stops honoring the
interceptor result: the parser and `ScenarioExecutable` can be reused.

Other options were discarded because they cannot isolate single generated
cases: JUnit tags (class/method level only), display-name filters (free text,
fragile), `ExecutionCondition` (not evaluated for dynamic tests in JUnit
6.0.3), Spring properties or reduced fuzz rules (singleton beans shared with
PST, and a rule produces many scenarios).

## Verification

Local regressions, without live calls:

```powershell
mvn -o -q -f common\pom.xml "-Dtest=ContractScenarioSelectionExtensionTest,HttpContractValidatorCaseGenerationTest" test
```

They cover parsing, delegation, lazy filtering and stream closing, explicit
errors, unchanged behavior without the parameter, empty factories and actual
registration/execution through the JUnit launcher, also in parallel mode.
They also check warnings for unmarked exclusions with selection active and
the absence of those warnings when no selection parameter is present.
