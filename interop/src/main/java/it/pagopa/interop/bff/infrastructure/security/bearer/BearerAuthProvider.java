package it.pagopa.interop.bff.infrastructure.security.bearer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.kms.model.DescribeKeyRequest;
import software.amazon.awssdk.services.kms.model.KeyMetadata;
import software.amazon.awssdk.services.kms.model.KeyUsageType;
import software.amazon.awssdk.services.kms.model.KmsInvalidSignatureException;
import software.amazon.awssdk.services.kms.model.MessageType;
import software.amazon.awssdk.services.kms.model.SignRequest;
import software.amazon.awssdk.services.kms.model.SigningAlgorithmSpec;
import software.amazon.awssdk.services.kms.model.VerifyRequest;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Component
public class BearerAuthProvider {

    private static final SigningAlgorithmSpec KMS_ALGORITHM = SigningAlgorithmSpec.RSASSA_PKCS1_V1_5_SHA_256;

    private final ObjectMapper objectMapper;
    private final KmsClient kmsClient;
    private final BearerTokenProperties properties;
    private final String keyAlias;

    public BearerAuthProvider(
            ObjectMapper objectMapper,
            KmsClient kmsClient,
            BearerTokenProperties properties,
            @Value("${spring.config.activate.on-profile}") String environment
    ) {
        if (!"dev".equals(environment) && !"qa".equals(environment)) {
            throw new IllegalArgumentException("spring.config.activate.on-profile must be dev or qa for BFF signing");
        }
        this.objectMapper = objectMapper;
        this.kmsClient = kmsClient;
        this.properties = properties;
        // 2026-12-16: Solo alias BFF per i token di sessione; i voucher M2M li firma l'Authorization Server.
        this.keyAlias = "alias/interop-bff-rsa2048-" + environment;
    }

    @Cacheable(cacheNames = "sessionToken", key = "@bearerAuthProvider.cacheKey(#user, #tenant)")
    public String getToken(User user, Tenant tenant) {
        String role = user.getRole().getName().toLowerCase();
        List<Map<String, String>> roles = new ArrayList<>();

        for (String rawRole : role.split(",")) {
            roles.add(Map.of("partyRole", "MANAGER", "role", rawRole.trim()));
        }

        KeyMetadata key = resolveSigningKey();
        long now = Instant.now().getEpochSecond();
        long exp = now + properties.durationSec();

        Map<String, Object> header = Map.of(
                "typ", "at+jwt",
                "alg", "RS256",
                "kid", key.keyId()
        );

        Map<String, Object> payload = new HashMap<>();
        payload.put("iss", properties.issuer());
        payload.put("aud", properties.audience());
        payload.put("uid", user.getUserId().toString());
        payload.put("organizationId", tenant.getOrganizationId().toString());
        payload.put("externalId", Map.of(
                "origin", tenant.getExternalIdOrigin(),
                "value", tenant.getExternalIdValue()
        ));
        payload.put("organization", Map.of(
                "id", tenant.getOrganizationId().toString(),
                "name", tenant.getName(),
                "roles", roles
        ));
        payload.put("selfcareId", tenant.getSelfcareId().toString());
        payload.put("user-roles", role);
        payload.put("iat", now);
        payload.put("nbf", now);
        payload.put("exp", exp);
        payload.put("jti", UUID.randomUUID().toString());

        String unsignedToken;
        try {
            unsignedToken = b64Url(objectMapper.writeValueAsString(header))
                    + "." + b64Url(objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to encode BFF session token", e);
        }

        SdkBytes message = SdkBytes.fromUtf8String(unsignedToken);
        SdkBytes signature = sign(key.arn(), message);
        verify(key.arn(), message, signature);
        return unsignedToken + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(signature.asByteArray());
    }

    public String cacheKey(User user, Tenant tenant) {
        return String.join("|",
                user.getUserId().toString(),
                tenant.getOrganizationId().toString(),
                tenant.getSelfcareId().toString(),
                user.getRole().name(),
                tenant.getExternalIdOrigin(),
                tenant.getExternalIdValue()
        );
    }

    private KeyMetadata resolveSigningKey() {
        KeyMetadata key;
        try {
            key = kmsClient.describeKey(DescribeKeyRequest.builder().keyId(keyAlias).build()).keyMetadata();
        } catch (SdkException e) {
            throw new IllegalStateException("KMS DescribeKey failed for " + keyAlias, e);
        }
        if (key == null || key.keyId() == null || key.keyId().isBlank()
                || key.arn() == null || key.arn().isBlank()
                || key.keyUsage() != KeyUsageType.SIGN_VERIFY
                || !key.signingAlgorithms().contains(KMS_ALGORITHM)) {
            throw new IllegalStateException("Missing or incompatible KMS signing key metadata for " + keyAlias);
        }
        return key;
    }

    private SdkBytes sign(String keyArn, SdkBytes message) {
        SdkBytes signature;
        try {
            signature = kmsClient.sign(SignRequest.builder()
                    .keyId(keyArn)
                    .message(message)
                    .messageType(MessageType.RAW)
                    .signingAlgorithm(KMS_ALGORITHM)
                    .build()).signature();
        } catch (SdkException e) {
            throw new IllegalStateException("KMS Sign failed for BFF session token", e);
        }
        if (signature == null || !signature.asByteBuffer().hasRemaining()) {
            throw new IllegalStateException("KMS Sign returned no signature for BFF session token");
        }
        return signature;
    }

    private void verify(String keyArn, SdkBytes message, SdkBytes signature) {
        Boolean valid;
        try {
            valid = kmsClient.verify(VerifyRequest.builder()
                    .keyId(keyArn)
                    .message(message)
                    .messageType(MessageType.RAW)
                    .signature(signature)
                    .signingAlgorithm(KMS_ALGORITHM)
                    .build()).signatureValid();
        } catch (KmsInvalidSignatureException e) {
            throw new IllegalStateException("Invalid KMS signature for BFF session token", e);
        } catch (SdkException e) {
            throw new IllegalStateException("KMS Verify failed for BFF session token", e);
        }
        if (!Boolean.TRUE.equals(valid)) {
            throw new IllegalStateException("Invalid KMS signature for BFF session token");
        }
    }

    private static String b64Url(String value) {
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
}