package it.pagopa.ndc.web.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** Impostazioni del browser da {@code channel.web} in {@code application.yaml}. */
@Configuration
@ConfigurationProperties(prefix = "channel.web")
@Getter
@Setter
public class WebConfig {

    private String browser;
    private boolean headless;
    private List<String> arguments;
}
