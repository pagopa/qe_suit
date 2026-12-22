package it.pagopa.interop.common.infrastructure.config;

import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.test.context.ActiveProfilesResolver;

import java.util.Arrays;
import java.util.LinkedHashSet;

public class JunitEnvironmentProfiles implements ActiveProfilesResolver {
    @Override
    public String[] resolve(Class<?> testClass) {
        return resolveProfiles(new StandardEnvironment());
    }

    static String[] resolveProfiles(ConfigurableEnvironment environment) {
        // The resolver runs before the Spring Boot application context exists.
        // Load ConfigData to honour application.yaml and external overrides.
        ConfigDataEnvironmentPostProcessor.applyTo(environment);
        var profiles = new LinkedHashSet<>(Arrays.asList(environment.getActiveProfiles()));
        if (profiles.isEmpty()) {
            profiles.add("qa");
        }
        profiles.add("junit");
        return profiles.toArray(String[]::new);
    }
}
