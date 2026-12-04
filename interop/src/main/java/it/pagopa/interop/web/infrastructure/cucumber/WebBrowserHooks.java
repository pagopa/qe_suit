package it.pagopa.interop.web.infrastructure.cucumber;

import io.cucumber.java.After;
import it.frontend.e2e.framework.web.WebPresentationGateway;
import it.pagopa.infrastructure.suit.mocking.ApiMockTestContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class WebBrowserHooks {

    private final WebPresentationGateway webPresentationGateway;

    @After
    public void afterScenario() {
        // Mocked scopes close only actually-created browsers in ApiMockHooks.
        // Do not instantiate a scenario-scoped gateway just to close it.
        if (ApiMockTestContext.isActive()) return;
        log.info("Closing web presentation gateway");
        webPresentationGateway.close();
    }
}