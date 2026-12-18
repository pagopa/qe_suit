package it.pagopa.interop.bff.infrastructure.security.bearer;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.interop.common.infrastructure.config.CacheConfig;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.support.TestPropertySourceUtils;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.kms.model.*;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class BearerAuthProviderCachingTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String KEY_ID = "12345678-1234-1234-1234-123456789012";
    private static final String KEY_ARN = "arn:aws:kms:eu-south-1:123456789012:key/" + KEY_ID;
    private static final SigningAlgorithmSpec ALGORITHM = SigningAlgorithmSpec.RSASSA_PKCS1_V1_5_SHA_256;
    private static final SdkBytes SIGNATURE = SdkBytes.fromByteArray(new byte[]{1, 2, 3});

    @ParameterizedTest
    @ValueSource(strings = {"dev", "qa"})
    void getToken_usesConfiguredProfileAndVerifiesWithSameArnBeforeCaching(String profile) throws Exception {
        KmsClient kms = signingClient();
        when(kms.verify(any(VerifyRequest.class))).thenReturn(VerifyResponse.builder().signatureValid(true).build());
        try (var context = contextWith(kms, profile)) {
            var provider = context.getBean(BearerAuthProvider.class);
            String token = getToken(provider);
            assertEquals(token, getToken(provider));

            String[] parts = token.split("\\.");
            assertEquals(3, parts.length);
            var header = objectMapper.readTree(Base64.getUrlDecoder().decode(parts[0]));
            assertEquals(KEY_ID, header.get("kid").asText());
            assertEquals("RS256", header.get("alg").asText());
            assertEquals("at+jwt", header.get("typ").asText());
            var claims = objectMapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            assertEquals(profile + ".interop.pagopa.it", claims.get("iss").asText());
            assertEquals(profile + ".interop.pagopa.it/ui", claims.get("aud").asText());
            assertEquals(User.S_MATTIA.getUserId().toString(), claims.get("uid").asText());
            assertEquals(Tenant.COMUNE_DI_MILANO.getOrganizationId().toString(), claims.get("organizationId").asText());
            assertEquals(14400L, claims.get("exp").asLong() - claims.get("iat").asLong());
            assertEquals(claims.get("iat"), claims.get("nbf"));
            assertEquals(SIGNATURE, SdkBytes.fromByteArray(Base64.getUrlDecoder().decode(parts[2])));

            var message = SdkBytes.fromUtf8String(parts[0] + "." + parts[1]);
            var calls = inOrder(kms);
            calls.verify(kms).describeKey(DescribeKeyRequest.builder().keyId("alias/interop-bff-rsa2048-" + profile).build());
            calls.verify(kms).sign(SignRequest.builder().keyId(KEY_ARN).message(message)
                    .messageType(MessageType.RAW).signingAlgorithm(ALGORITHM).build());
            calls.verify(kms).verify(VerifyRequest.builder().keyId(KEY_ARN).message(message)
                    .messageType(MessageType.RAW).signingAlgorithm(ALGORITHM).signature(SIGNATURE).build());
            verifyNoMoreInteractions(kms);
        }
    }

    @Test
    void getToken_doesNotCacheAnInvalidSignature() {
        KmsClient kms = signingClient();
        var invalidSignature = KmsInvalidSignatureException.builder().message("invalid").build();
        when(kms.verify(any(VerifyRequest.class)))
                .thenReturn(VerifyResponse.builder().signatureValid(false).build())
                .thenThrow(invalidSignature)
                .thenReturn(VerifyResponse.builder().signatureValid(true).build());
        try (var context = contextWith(kms, "dev")) {
            var provider = context.getBean(BearerAuthProvider.class);
            var invalid = assertThrows(IllegalStateException.class, () -> getToken(provider));
            assertTrue(invalid.getMessage().contains("Invalid KMS signature"));
            assertSame(invalidSignature, assertThrows(IllegalStateException.class, () -> getToken(provider)).getCause());
            assertEquals(getToken(provider), getToken(provider));
            verify(kms, times(3)).describeKey(any(DescribeKeyRequest.class));
            verify(kms, times(3)).sign(any(SignRequest.class));
            verify(kms, times(3)).verify(any(VerifyRequest.class));
        }
    }

    @Test
    void getToken_rejectsIncompatibleKeyBeforeSigning() {
        KmsClient kms = mock(KmsClient.class);
        when(kms.describeKey(any(DescribeKeyRequest.class))).thenReturn(DescribeKeyResponse.builder()
                .keyMetadata(KeyMetadata.builder().keyId(KEY_ID).arn(KEY_ARN)
                        .keyUsage(KeyUsageType.ENCRYPT_DECRYPT).build()).build());
        var provider = new BearerAuthProvider(objectMapper, kms, properties("qa"), "qa");
        assertTrue(assertThrows(IllegalStateException.class, () -> getToken(provider))
                .getMessage().contains("incompatible KMS signing key metadata"));
        verify(kms).describeKey(DescribeKeyRequest.builder().keyId("alias/interop-bff-rsa2048-qa").build());
        verifyNoMoreInteractions(kms);
    }

    @Test
    void getToken_reportsOperationalVerifyFailureSeparately() {
        KmsClient kms = signingClient();
        var failure = KmsException.builder().message("service unavailable").build();
        when(kms.verify(any(VerifyRequest.class))).thenThrow(failure);
        var provider = new BearerAuthProvider(objectMapper, kms, properties("dev"), "dev");
        var error = assertThrows(IllegalStateException.class, () -> getToken(provider));
        assertTrue(error.getMessage().contains("KMS Verify failed"));
        assertSame(failure, error.getCause());
    }

    @Test
    void provider_rejectsUnsupportedProfile() {
        var kms = mock(KmsClient.class);
        assertThrows(IllegalArgumentException.class,
                () -> new BearerAuthProvider(objectMapper, kms, properties("dev"), "other"));
    }

    private static String getToken(BearerAuthProvider provider) {
        return provider.getToken(User.S_MATTIA, Tenant.COMUNE_DI_MILANO);
    }

    private static KmsClient signingClient() {
        KmsClient kms = mock(KmsClient.class);
        when(kms.describeKey(any(DescribeKeyRequest.class))).thenReturn(DescribeKeyResponse.builder()
                .keyMetadata(KeyMetadata.builder().keyId(KEY_ID).arn(KEY_ARN)
                        .keyState(KeyState.UPDATING).keyUsage(KeyUsageType.SIGN_VERIFY)
                        .signingAlgorithms(ALGORITHM).build()).build());
        when(kms.sign(any(SignRequest.class))).thenReturn(SignResponse.builder().signature(SIGNATURE).build());
        return kms;
    }

    private AnnotationConfigApplicationContext contextWith(KmsClient kms, String profile) {
        var context = new AnnotationConfigApplicationContext();
        TestPropertySourceUtils.addInlinedPropertiesToEnvironment(context, "spring.profiles.active=" + profile + ",junit");
        ConfigDataEnvironmentPostProcessor.applyTo(context.getEnvironment());
        context.register(TestConfig.class, BearerAuthProvider.class);
        context.registerBean(KmsClient.class, () -> kms);
        context.registerBean(ObjectMapper.class, () -> objectMapper);
        context.refresh();
        return context;
    }

    private static BearerTokenProperties properties(String environment) {
        return new BearerTokenProperties(environment + ".interop.pagopa.it",
                environment + ".interop.pagopa.it/ui", 14400);
    }

    @Configuration(proxyBeanMethods = false)
    @EnableCaching
    @EnableConfigurationProperties(BearerTokenProperties.class)
    @Import(CacheConfig.class)
    static class TestConfig {
    }
}
