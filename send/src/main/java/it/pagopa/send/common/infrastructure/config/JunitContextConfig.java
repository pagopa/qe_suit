package it.pagopa.send.common.infrastructure.config;

import it.pagopa.application.context.BrowserContext;
import it.pagopa.application.context.EntityStore;
import it.pagopa.application.context.LastApiResponseStore;
import it.pagopa.application.context.TestContext;
import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.infrastructure.context.InMemoryBrowserContext;
import it.pagopa.infrastructure.context.InMemoryCurrentChannel;
import it.pagopa.infrastructure.context.InMemoryEntityStore;
import it.pagopa.infrastructure.context.InMemoryTestContext;
import it.pagopa.send.common.infrastructure.context.InMemoryCurrentUserSession;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.informal_notification.domain.InformalNotificationCreationRequest;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationCreationRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.slf4j.MDC;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.beans.factory.config.CustomScopeConfigurer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.context.support.SimpleThreadScope;

/**
 * {@code @Profile("junit")} esplicito: {@code TestBootApp} usa un {@code @ComponentScan}
 * dichiarato manualmente (non quello implicito di {@code @SpringBootApplication}), per cui
 * l'esclusione automatica delle classi {@code @TestConfiguration} dalla scansione non è
 * affidabile — questa classe finisce comunque scansionata anche nel contesto Cucumber. Senza
 * questo profilo i suoi bean collidono per nome con quelli equivalenti di {@code CucumberConfig}.
 */
@TestConfiguration
@Profile("junit")
public class JunitContextConfig {

    @BeforeEach
    void beforeEach(TestInfo testInfo) {
        MDC.put("scenario", testInfo.getDisplayName());
    }

    @AfterEach
    void afterEach() {
        MDC.remove("scenario");
    }

    @Bean
    CurrentChannel<Channel> currentChannel() {
        InMemoryCurrentChannel<Channel> currentChannel = new InMemoryCurrentChannel<>();
        currentChannel.setCurrentChannel(Channel.BFF);
        return currentChannel;
    }

    @Bean
    TestContext currentTestKind() {
        return new InMemoryTestContext();
    }

    @Bean
    CurrentUserSession currentUserSession() {
        return new InMemoryCurrentUserSession();
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    BrowserContext browserContext() {
        return new InMemoryBrowserContext();
    }

    @Bean
    EntityStore entityStore() {
        return new InMemoryEntityStore();
    }

    @Bean
    LastApiResponseStore lastApiResponseStore() {
        return new it.pagopa.infrastructure.context.InMemoryLastApiResponseStore();
    }

    /**
     * Scope "thread": un'istanza per thread, come gli store {@code ThreadLocal} di questa configurazione.
     * I test JUnit girano in parallelo e ognuno compila la propria richiesta di notifica.
     */
    @Bean
    static CustomScopeConfigurer threadScope() {
        CustomScopeConfigurer configurer = new CustomScopeConfigurer();
        configurer.addScope("thread", new SimpleThreadScope());
        return configurer;
    }

    /**
     * Equivalente del bean {@code @ScenarioScope} di {@code LegalNotificationRoutingConfig}, usato dai gateway
     * della notifica legale (es. {@code BffPrepareNotificationGateway}) fuori da uno scenario Cucumber: uno per
     * thread, altrimenti due test che creano una notifica insieme compilano la stessa richiesta.
     */
    @Bean
    @Scope(value = "thread", proxyMode = ScopedProxyMode.TARGET_CLASS)
    LegalNotificationCreationRequest legalNotificationCreationRequest() {
        return new LegalNotificationCreationRequest();
    }

    @Bean
    @Scope(value = "thread", proxyMode = ScopedProxyMode.TARGET_CLASS)
    InformalNotificationCreationRequest informalNotificationCreationRequest() {
        return new InformalNotificationCreationRequest();
    }
}
