package it.pagopa.ndc.web.infrastructure.config;

import it.frontend.e2e.framework.web.WebPresentationGateway;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.config.WebSuiteBuilder;
import it.frontend.e2e.framework.web.model.location.Url;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.pagopa.infrastructure.contract.browser.WebContractValidator;
import it.pagopa.infrastructure.suit.mocking.ApiMockTestContext;
import it.pagopa.ndc.common.infrastructure.WebBrowserContractValidator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Scope;
import org.springframework.core.env.Environment;

/**
 * Browser per i test JUnit puri (contract test): un gateway nuovo per ogni scenario, chiuso dal validator alla fine.
 * Il portale NDC è pubblico, quindi a differenza di Interop e SEND non c'è la capability di autenticazione.
 */
@Configuration(proxyBeanMethods = false)
@Profile("junit")
public class WebJUnitSuitConfig {

    @Bean
    WebContractValidator webContractValidator(
            @Qualifier("junitWebPresentationGateway")
            ObjectProvider<WebPresentationGateway> webPresentationGatewayProvider
    ) {
        return new WebContractValidator(webPresentationGatewayProvider::getObject);
    }

    @Bean
    WebBrowserContractValidator webBrowserContractValidator(WebContractValidator webContractValidator, Environment environment) {
        return new WebBrowserContractValidator(webContractValidator, environment);
    }

    @Bean("junitWebPresentationGateway")
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    WebPresentationGateway webPresentationGateway(WebConfig webConfig, Environment environment) {
        BrowserSettings settings = BrowserSettings.of(webConfig.getBrowser(), webConfig.isHeadless(), webConfig.getArguments());
        IWebPresentationApiAdapter adapter = ApiMockTestContext.createAdapter(settings, environment::resolveRequiredPlaceholders);

        return WebSuiteBuilder.builder()
                .withAdapter(() -> adapter)
                .withLocationResolver(location -> Url.of(environment.resolvePlaceholders(location)))
                .withSelectorResolver(xpath -> XPathSelector.of(environment.resolvePlaceholders(xpath)))
                .build();
    }
}
