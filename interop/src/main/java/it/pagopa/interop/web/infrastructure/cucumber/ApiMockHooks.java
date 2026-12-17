package it.pagopa.interop.web.infrastructure.cucumber;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import it.pagopa.infrastructure.suit.mocking.ApiMockTestContext;

/** Glue is product-specific; all mocking and scope semantics live in the shared modules. */
public class ApiMockHooks {
    private ApiMockTestContext scope;

    @Before(order = Integer.MIN_VALUE + 1)
    public void configureApiMocks(Scenario scenario) {
        scope = ApiMockTestContext.fromTags(scenario.getSourceTagNames());
    }

    @After(order = Integer.MIN_VALUE + 1)
    public void closeApiMocks() {
        if (scope != null) scope.close();
    }
}
