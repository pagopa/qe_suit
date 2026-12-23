package it.pagopa.ndc.suite.contract;

import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.WebPresentationGateway;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.config.WebSuiteBuilder;
import it.frontend.e2e.framework.web.model.location.Url;
import it.pagopa.infrastructure.contract.browser.WebContractValidator;
import it.pagopa.infrastructure.suit.mocking.ApiMockTestContext;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.core.env.Environment;

import java.util.List;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(WebContractTestConfig.BrowserProperties.class)
public class WebContractTestConfig {

    @Bean
    WebContractValidator webContractValidator(
            @Qualifier("ndcWebPresentationGateway")
            ObjectProvider<WebPresentationGateway> webPresentationGatewayProvider
    ) {
        return new WebContractValidator(webPresentationGatewayProvider::getObject);
    }

    @Bean("ndcWebPresentationGateway")
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    WebPresentationGateway webPresentationGateway(
            BrowserProperties browserProperties,
            Environment environment
    ) {
        BrowserSettings settings = BrowserSettings.of(
                browserProperties.browser(),
                browserProperties.headless(),
                browserProperties.arguments()
        );
        IWebPresentationApiAdapter adapter =
                ApiMockTestContext.createAdapter(settings, environment::resolveRequiredPlaceholders);

        return WebSuiteBuilder.builder()
                .withAdapter(() -> adapter)
                .withLocationResolver(location -> Url.of(environment.resolvePlaceholders(location)))
                .withSelectorResolver(xpath -> XPathSelector.of(environment.resolvePlaceholders(xpath)))
                .build();
    }

    @ConfigurationProperties(prefix = "channel.web")
    public record BrowserProperties(String browser, boolean headless, List<String> arguments) {
    }
}
