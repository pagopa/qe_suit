package it.pagopa.send.web.legal_notification.infrastructure.config;

import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.send.common.infrastructure.channel.ChannelRoutingInterceptor;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.legal_notification.infrastructure.DocumentClickStrategy;
import it.pagopa.send.web.legal_notification.infrastructure.ReceivedNotificationNavigator;
import lombok.RequiredArgsConstructor;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.plugin.core.PluginRegistry;
import org.springframework.plugin.core.config.EnablePluginRegistries;

@Configuration
@RequiredArgsConstructor
@EnablePluginRegistries({ReceivedNotificationNavigator.class, DocumentClickStrategy.class})
public class ReceivedNotificationRoutingConfig {

    private final ObjectProvider<CurrentChannel<UserType>> currentUserTypeProvider;

    @Bean
    @Primary
    public ReceivedNotificationNavigator transparentReceivedNotificationNavigator(
            PluginRegistry<ReceivedNotificationNavigator, UserType> registry) {
        ProxyFactory proxyFactory = new ProxyFactory();
        proxyFactory.setInterfaces(ReceivedNotificationNavigator.class);
        proxyFactory.addAdvice(new ChannelRoutingInterceptor<>(registry, currentUserTypeProvider));

        return (ReceivedNotificationNavigator) proxyFactory.getProxy();
    }

    @Bean
    @Primary
    public DocumentClickStrategy transparentDocumentClickStrategy(
            PluginRegistry<DocumentClickStrategy, UserType> registry) {
        ProxyFactory proxyFactory = new ProxyFactory();
        proxyFactory.setInterfaces(DocumentClickStrategy.class);
        proxyFactory.addAdvice(new ChannelRoutingInterceptor<>(registry, currentUserTypeProvider));

        return (DocumentClickStrategy) proxyFactory.getProxy();
    }
}
