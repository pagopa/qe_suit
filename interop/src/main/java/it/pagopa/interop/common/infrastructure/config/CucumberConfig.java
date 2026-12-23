package it.pagopa.interop.common.infrastructure.config;

import io.cucumber.spring.ScenarioScope;
import it.pagopa.application.context.BrowserContext;
import it.pagopa.application.context.EntityStore;
import it.pagopa.application.context.LastApiResponseStore;
import it.pagopa.application.context.TestContext;
import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.infrastructure.context.*;
import it.pagopa.infrastructure.cucumber.channel.GherkinChannelEngine;
import it.pagopa.infrastructure.cucumber.channel.GherkinChannelEngineConfig;
import it.pagopa.interop.common.attribute.infrastructure.cucumber.CertifiedAttributeFixtures;
import it.pagopa.interop.common.infrastructure.context.CucumberUserSession;
import it.pagopa.interop.common.infrastructure.cucumber.channel.InteropChannelEngineConfigs;
import it.pagopa.interop.common.kernel.domain.Channel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("cucumber")
public class CucumberConfig {

    @Bean
    @ScenarioScope
    @Primary
    TestContext currentTestKind() {
        return new CucumberTestContext();
    }

    @Bean
    @ScenarioScope
    @Primary
    BrowserContext browserContext() {
        return new CucumberBrowserContext();
    }

    @Bean("userAuthSession")
    @ScenarioScope
    CucumberUserSession userAuthSession() {
        return new CucumberUserSession();
    }

    @Bean
    @ScenarioScope
    @Primary
    CurrentChannel<Channel> currentChannel() {
        return new CucumberCurrentChannel<>();
    }

    @Bean
    @ScenarioScope
    @Primary
    EntityStore entityStore() {
        return new CucumberEntityStore();
    }

    @Bean
    @ScenarioScope
    CertifiedAttributeFixtures certifiedAttributeFixtures() {
        return new CertifiedAttributeFixtures();
    }

    @Bean
    @ScenarioScope
    @Primary
    LastApiResponseStore lastApiResponseStore() {
        return new CucumberLastApiResponseStore();
    }

    @Bean
    GherkinChannelEngineConfig<Channel> channelModule() {
        return InteropChannelEngineConfigs.interopChannelModule();
    }

    @Bean
    @ScenarioScope
    GherkinChannelEngine<Channel> channelRuntime(
            GherkinChannelEngineConfig<Channel> gherkinChannelEngineConfig,
            CurrentChannel<Channel> currentChannel
    ) {
        return gherkinChannelEngineConfig.newRuntime(currentChannel);
    }

    @Bean
    @ScenarioScope
    public it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardFixtureEvidence dashboardFixtureEvidence() {
        return new it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardFixtureEvidence();
    }
}
