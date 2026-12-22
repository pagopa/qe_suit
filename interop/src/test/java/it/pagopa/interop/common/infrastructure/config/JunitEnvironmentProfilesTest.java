package it.pagopa.interop.common.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class JunitEnvironmentProfilesTest {
    @TempDir
    Path configDirectory;

    @ParameterizedTest
    @MethodSource("profileInputs")
    void resolvesConfigDataAndExternalOverrides(String yamlProfile, String systemProfile,
                                               String environmentProfile, String[] expected) throws IOException {
        var environment = isolatedEnvironment(yamlProfile, systemProfile, environmentProfile);

        assertThat(JunitEnvironmentProfiles.resolveProfiles(environment))
                .containsExactly(expected);
    }

    @Test
    void loadsProfileSpecificConfigurationWhenOnlyYamlSelectsDev() throws IOException {
        var environment = isolatedEnvironment("dev", null, null);
        Files.writeString(configDirectory.resolve("application-dev.yaml"), """
                interop:
                  auth:
                    bearer:
                      issuer: dev.interop.pagopa.it
                """);

        assertThat(JunitEnvironmentProfiles.resolveProfiles(environment))
                .containsExactly("dev", "junit");
        assertThat(environment.getProperty("interop.auth.bearer.issuer"))
                .isEqualTo("dev.interop.pagopa.it");
    }

    private StandardEnvironment isolatedEnvironment(String yamlProfile, String systemProfile,
                                                    String environmentProfile) throws IOException {
        Files.writeString(configDirectory.resolve("application.yaml"), yamlProfile == null
                ? "spring:\n  application:\n    name: profile-test\n"
                : "spring:\n  profiles:\n    active: " + yamlProfile + "\n");

        var environment = new StandardEnvironment();
        Map<String, Object> systemProperties = new HashMap<>();
        // Use only the temporary config files, without reading the real JVM/OS settings.
        systemProperties.put("spring.config.location", configDirectory.toUri().toString());
        if (systemProfile != null) {
            systemProperties.put("spring.profiles.active", systemProfile);
        }
        Map<String, Object> environmentVariables = new HashMap<>();
        if (environmentProfile != null) {
            environmentVariables.put("SPRING_PROFILES_ACTIVE", environmentProfile);
        }
        environment.getPropertySources().replace(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME,
                new MapPropertySource(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME, systemProperties));
        environment.getPropertySources().replace(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                new SystemEnvironmentPropertySource(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                        environmentVariables));
        return environment;
    }

    private static Stream<Arguments> profileInputs() {
        return Stream.of(
                Arguments.of(null, null, null, new String[]{"qa", "junit"}),
                Arguments.of("dev", null, null, new String[]{"dev", "junit"}),
                Arguments.of("qa", null, null, new String[]{"qa", "junit"}),
                Arguments.of("qa", "dev", null, new String[]{"dev", "junit"}),
                Arguments.of("qa", null, "dev", new String[]{"dev", "junit"}),
                Arguments.of("dev", "qa", "dev", new String[]{"qa", "junit"}),
                Arguments.of("dev, junit, dev", null, null, new String[]{"dev", "junit"})
        );
    }
}
