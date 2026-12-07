# Scenario-Filtered Contract Suites

This guide explains how to build a suite that runs only selected fuzz
scenarios (for example URL injection and empty string), or all scenarios
except some, across all existing API contract test classes, without
duplicating or modifying their factories.

Reference implementations:

- inclusion:
  `interop\src\test\java\it\pagopa\interop\suite\UrlInjectionAndEmptyStringContractSuiteTest.java`;
- exclusion:
  `interop\src\test\java\it\pagopa\interop\suite\WithoutUrlInjectionAndXssContractSuiteTest.java`.

## When to use it

Use a scenario-filtered suite when you need to verify a specific category of
fuzz cases transversally, for example after a backend change that affects
input sanitization, or when a new `FuzzScenario` is introduced. Use an
exclusion when you want the usual fuzz coverage minus a few scenarios, for
example scenarios known to be slow or not yet stable in an environment.

Do not use it to declare that a scenario is not applicable to a contract:
expectations and policy skips (`skipScenario`) remain the place for that.

## Parameters

| Parameter | Effect on generated `DynamicTest`s | Unmarked dynamic tests |
| --- | --- | --- |
| `contract.fuzz.scenarios.include` | When non-empty, keeps only the listed scenarios. When blank, does not restrict scenarios. | Removed with a `WARN` when non-empty; otherwise kept. |
| `contract.fuzz.scenarios.exclude` | Removes the listed scenarios and keeps all the others. | Kept, without warnings. |

Both parameters take comma-separated `FuzzScenario` constant names. Names are
case-sensitive; spaces and duplicates are accepted. For either parameter, an
empty or whitespace-only value clears that parameter's filter, which is useful
to override a lower-precedence global value. A blank inclusion imposes no
inclusion restriction; it does not select zero tests. Empty entries inside
a non-empty list and unknown names are invalid and make every selected factory
fail with the list of allowed values.

The parameters can be combined: inclusion is applied first, then exclusion.
A scenario listed in both parameters is contradictory and makes every
selected factory fail before it runs, naming the overlapping scenarios.
An accidentally blank global inclusion broadens the run to all otherwise
eligible tests, including unmarked tests; review effective settings before
running a live suite. A blank exclusion likewise restores excluded scenarios.
To intentionally ignore a global exclusion for a suite, set
`contract.fuzz.scenarios.exclude` to an empty value on that suite. This
overrides the same key supplied by `junit-platform.properties` or a JVM
system property because suite configuration parameters are added to the
discovery request, which has higher precedence. The include parameter then
selects the scenarios to run.

## Global configuration and suite overrides

In Interop, the module's JUnit configuration file is
`interop\src\main\resources\junit-platform.properties`. For example, either
or both parameters can be configured there:

```properties
# Run only empty-string cases by default.
contract.fuzz.scenarios.include=REPLACED_WITH_EMPTY_STRING
# Alternatively, omit this line to exclude nothing by default.
contract.fuzz.scenarios.exclude=REPLACED_WITH_NULL
```

These are configuration parameters for **fuzz scenarios**, not fuzz rules:
each value must be an existing `FuzzScenario` enum constant. The example is
illustrative, not a required default; check the actual file before a run.
The former key `contract.fuzz.scenarios` is no longer read by this extension:
replace it with `contract.fuzz.scenarios.include` in existing launch settings.
This configuration is read from the classpath and applies to runs that use
it, including direct class runs and suites that inherit it. It is not limited
to runners that declare an annotation. With extension autodetection enabled,
the filter intercepts Jupiter `@TestFactory` methods generally, not just
contract factories; an active parameter also imposes the documented
`Stream<DynamicTest>` restriction.

Precedence applies **per key**, not between `include` and `exclude`. A JVM
system property such as `-Dcontract.fuzz.scenarios.exclude=REPLACED_WITH_XSS`
overrides the same key in `junit-platform.properties`. A
`@ConfigurationParameter` on a `@Suite` supplies the key to its nested
discovery request and overrides the inherited value for that key. The value
is replaced, not merged; a different key remains effective.

For example, to replace a global inclusion with URL injection for one suite:

```java
@ConfigurationParameter(
        key = "contract.fuzz.scenarios.include",
        value = "REPLACED_WITH_URL_INJECTION"
)
```

To keep the suite's explicit inclusion while clearing **all** inherited
exclusions:

```java
@ConfigurationParameter(key = "contract.fuzz.scenarios.exclude", value = "")
```

To clear an inherited inclusion and run without an inclusion restriction:

```java
@ConfigurationParameter(key = "contract.fuzz.scenarios.include", value = "")
```

To retain some inclusions or exclusions instead, specify the complete desired
list for that key in the suite; it replaces the global list. Merely including a scenario does **not**
override an exclusion under the other key: overlapping effective lists fail
before the factory runs. Conversely, setting `exclude=""` does not clear a
global inclusion, and setting `include=""` does not clear a global exclusion.
Clearing an inclusion also restores unmarked dynamic tests unless some other
JUnit selection excludes them.

`@ConfigurationParameter` here is a **suite** mechanism; placing it on an
ordinary Jupiter test class does not provide a per-class override for the
extension. `@IncludeTags` and `@ExcludeTags` are separate JUnit discovery
filters, not aliases for these parameters.

## Build a suite

Create a JUnit Platform suite under the module's `suite` package. For example:

```java
@Suite
@GenerateContractReport
@IncludeEngines("junit-jupiter")
@SelectPackages("it.pagopa.interop.suite.contract")
@IncludeClassNamePatterns(".*\\.(Bff|M2Mv3)[^.]*ContractTest")
@ConfigurationParameters({
        @ConfigurationParameter(
                key = "contract.fuzz.scenarios.include",
                value = "REPLACED_WITH_URL_INJECTION,REPLACED_WITH_EMPTY_STRING"
        ),
        @ConfigurationParameter(key = "contract.fuzz.scenarios.exclude", value = ""),
        @ConfigurationParameter(key = "junit.jupiter.extensions.autodetection.enabled", value = "true"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "true"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.mode.default", value = "concurrent"),
        @ConfigurationParameter(key = "junit.jupiter.execution.parallel.config.strategy", value = "dynamic")
})
public class UrlInjectionAndEmptyStringContractSuiteTest {
}
```

The code above illustrates an inclusion and an empty-exclusion override.
The reference suite may be temporarily configured differently for an
experiment; inspect its active annotations and the global parameters before
running it. The exclusion suite explicitly sets `include=""` so an inherited
inclusion does not restrict its selection.

Checklist:

1. **Select the scenarios** in `contract.fuzz.scenarios.include` and/or
   `contract.fuzz.scenarios.exclude`, following the rules in
   [Parameters](#parameters). For an exclusion-only suite, replace the
   parameters with:

   ```java
   @ConfigurationParameter(key = "contract.fuzz.scenarios.include", value = ""),
   @ConfigurationParameter(
           key = "contract.fuzz.scenarios.exclude",
           value = "REPLACED_WITH_URL_INJECTION,REPLACED_WITH_XSS,"
                   + "REPLACED_WITH_EMPTY_STRING,REPLACED_WITH_BLANK_STRING,REPLACED_WITH_LONG_STRING,"
                   + "REPLACED_WITH_NULL,REMOVED,REPLACED_WITH_WRONG_TYPE_STRING"
   )
   ```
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

Use non-empty global inclusion only intentionally: it restricts runs that
inherit it and removes unmarked dynamic tests. With neither parameter present,
the extension returns factory results unchanged. A blank value clears its
filter but is still a present parameter and retains the factory restrictions
described below.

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
    ↓ reads contract.fuzz.scenarios.include/.exclude, filters the Stream lazily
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
  - Without either parameter it returns the factory result unchanged: every
    other run behaves as before.
  - Both parameters are parsed and checked for overlaps before the factory
    is invoked, so an invalid configuration does not trigger factory setup.
  - With a non-empty include parameter it keeps only `DynamicTest` instances whose executable
    is a `ScenarioExecutable` with a selected scenario. Hand-written dynamic
    tests concatenated inside a factory are not marked, so they are excluded.
    Each excluded unmarked test emits a `WARN` identifying its display name,
    factory method and the active parameter. An unmarked executable is not
    necessarily hand-written: it could also come from another generator or
    have lost its marker. The warning makes that exclusion visible without
    changing the selection behavior. These tests are absent from the JUnit
    plan, not reported as `SKIPPED`; marked but unselected scenarios do not
    emit this warning.
  - With the exclude parameter it removes `DynamicTest` instances marked with
    an excluded scenario. Unmarked tests belong to no excluded scenario, so
    they are kept and no warning is emitted.
  - A blank include or exclude clears that filter; the other parameter still
    applies independently. Blank include preserves unmarked tests.
  - It supports only factories returning `Stream<DynamicTest>` (all current
    API contract factories). Other return types and `DynamicContainer` nodes
    fail explicitly while either parameter is present, including an empty
    inclusion or exclusion.

The engine, planner, DSL, policies, PST generation and existing contract test
classes are not modified.

## Known limits

- **Setup still runs.** Filtering happens after `.tests()`: payload, path and
  query suppliers are materialized and the planner runs for every selected
  factory, even when no case matches. Factories without matching cases end
  successfully with zero tests. Narrow the class pattern to reduce setup.
- **Ordinary tests are not filtered.** `@Test` methods in selected classes
  would run; current API contract classes contain only `@TestFactory` methods.
- **Exclusion does not skip setup or planning.** Excluded scenarios are
  still generated and planned, so a policy missing their expectation still
  fails; no HTTP call is made for them.
- **Policy skips remain in force.** Neither inclusion nor a blank override
  can regenerate a scenario already skipped by the contract policy.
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
errors, unchanged behavior without the parameters, empty factories and actual
registration/execution through the JUnit launcher, also in parallel mode.
They also check warnings for unmarked exclusions with selection active and
the absence of those warnings when no selection parameter is present.
They cover parsing errors for both parameters, removal of excluded scenarios
with unmarked tests kept, disjoint inclusion and exclusion, empty overrides
taking precedence over system properties, and failure on overlapping effective
lists. A blank inclusion is also checked with an active exclusion. The local
Interop test `ContractScenarioSuiteOverrideTest` exercises both overrides
through actual JUnit suites and system properties.
