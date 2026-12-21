package it.pagopa.interop.web.infrastructure.config.suit;

import io.cucumber.spring.ScenarioScope;
import it.frontend.e2e.framework.web.WebPresentationGateway;
import it.frontend.e2e.framework.web.adapter.model.WebWaitSettings;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteBuilder;
import it.frontend.e2e.framework.web.model.location.Url;
import it.pagopa.infrastructure.suit.capability.AuthenticatedLocatableCapabilityHandler;
import it.pagopa.interop.web.infrastructure.suit.component.NotFoundComponent;
import it.pagopa.interop.web.infrastructure.suit.component.ServerErrorComponent;
import it.pagopa.infrastructure.suit.component.mui.Snackbar;
import it.pagopa.interop.web.infrastructure.suit.component.UnauthorizedComponent;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "channel.web")
@Getter
@Setter
public class WebSuitConfig {

    private String browser;
    private boolean headless;
    private String downloadDirectory;
    private List<String> arguments;
    private Waits waits = new Waits();

    @Getter
    @Setter
    public static class Waits {
        private long defaultWaitTimeoutSeconds = 10;
        private long retryWaitTimeoutSeconds = 60;
        private long existsTimeoutSeconds = 0;

        public WebWaitSettings toSettings() {
            return new WebWaitSettings(defaultWaitTimeoutSeconds, retryWaitTimeoutSeconds, existsTimeoutSeconds);
        }
    }

    public WebPresentationGateway createWebPresentationGateway(
            Environment environment,
            IWebPresentationApiAdapter adapter,
            AuthenticatedLocatableCapabilityHandler handler
    ) {
        return WebSuiteBuilder.builder()
                .withAdapter(() -> adapter)
                .addHandlers(handler)
                .withLocationResolver(location ->
                        Url.of(
                                environment.resolvePlaceholders(location)
                        )
                )
                .build();
    }

    @Bean
    @ScenarioScope
    public UnauthorizedComponent unauthorizedComponent(WebPresentationGateway webPresentationGateway) {
        return webPresentationGateway.bind(UnauthorizedComponent.class);
    }

    @Bean
    @ScenarioScope
    public ServerErrorComponent serverErrorComponent(WebPresentationGateway webPresentationGateway) {
        return webPresentationGateway.bind(ServerErrorComponent.class);
    }

    @Bean
    @ScenarioScope
    public NotFoundComponent notFoundComponent(WebPresentationGateway webPresentationGateway) {
        return webPresentationGateway.bind(NotFoundComponent.class);
    }

    @Bean
    @ScenarioScope
    public Snackbar snackbar(WebPresentationGateway webPresentationGateway) {
        return webPresentationGateway.bind(Snackbar.class);
    }
}