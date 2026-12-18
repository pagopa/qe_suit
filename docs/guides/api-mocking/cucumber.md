# Cucumber integration

[Documentation index](README.md) · [Quick start](quick-start.md)

The same `ApiMockScenario` DSL can be selected from a Gherkin scenario. It does not
need dedicated mock-configuration steps or separate YAML files.

```gherkin
@Mock(it.pagopa.interop.example.EmptyCertifiedAttributesMock)
Scenario: Show an empty attributes list
  Given the usual authenticated user
  When the user opens the relevant page
  Then the page displays the expected empty state
```

The Given/When/Then lines are illustrative; use the existing product steps. The
class name must be the actual fully qualified Java name of a public
`ApiMockScenario` with a public no-argument constructor on the runner classpath.
For a nested public static class use its binary name, for example
`it.pagopa.interop.example.SomeTest$MyMock`.

The tag is metadata, not a step. Both products have hooks which establish the
mock context before the normal browser is created and close it during scenario
cleanup. Inherited feature tags are included. Use at most one `@Mock(...)` tag per
scenario; to reuse multiple mock groups compose them in Java using `include()` or
helper methods. Tag-expression filters may need escaped parentheses. An untagged
scenario follows the usual unmocked browser path.

The same strict matching, pass-through, `mustBeCalled()` and `mustNotBeCalled()`
rules apply as in JUnit.
Place authentication, navigation and UI assertions in the usual step definitions;
keep HTTP response configuration in the Java scenario. No browser should be created
before the mock context is established or in an unrelated thread.

See [troubleshooting](troubleshooting.md) for unit tests of the runner/tag lifecycle.
The repository's Agreement browser contracts exercise JUnit. Execute a real
product Cucumber scenario with this tag to validate product-specific adoption.
