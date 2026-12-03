package it.pagopa.infrastructure.suit.mocking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.List;
import java.util.Map;

import static it.pagopa.infrastructure.suit.mocking.OperationMetadata.PayloadType;

/** Direct Jackson serialization of generated DTOs. Never maps or repairs domain data. */
final class MockPayloadSerializer {
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    boolean accepts(PayloadType type, Object value) {
        if (value == null || !supportsJson(type)) return false;
        return switch (type.kind()) {
            case JSON -> type.javaType().isInstance(value);
            case ARRAY -> value instanceof List<?> list && list.stream().allMatch(v -> accepts(type.itemType(), v));
            case MAP -> value instanceof Map<?, ?> map && map.entrySet().stream()
                    .allMatch(e -> e.getKey() instanceof String && accepts(type.itemType(), e.getValue()));
            default -> false;
        };
    }

    byte[] serialize(PayloadType type, Object value) {
        if (!accepts(type, value)) throw new IllegalArgumentException("Payload does not match the generated response DTO");
        try {
            // Compare, rather than silently discard, fields introduced by a custom subclass.
            // Apply this also to typed collections. Generated DTO annotations remain authoritative.
            verifyDeclaredType(type, value);
            return mapper.writeValueAsBytes(value);
        } catch (java.io.IOException e) {
            throw new IllegalArgumentException("Cannot serialize the generated response DTO", e);
        }
    }

    private void verifyDeclaredType(PayloadType type, Object value) throws java.io.IOException {
        switch (type.kind()) {
            case ARRAY -> {
                for (Object item : (List<?>) value) verifyDeclaredType(type.itemType(), item);
            }
            case MAP -> {
                for (Object item : ((Map<?, ?>) value).values()) verifyDeclaredType(type.itemType(), item);
            }
            case JSON -> {
                byte[] actual = mapper.writeValueAsBytes(value);
                byte[] declared = mapper.writerFor(type.javaType()).writeValueAsBytes(value);
                if (!mapper.readTree(actual).equals(mapper.readTree(declared))) {
                    throw new IllegalArgumentException("Payload serialization differs from the declared DTO type");
                }
            }
            default -> throw new IllegalArgumentException("Not a JSON payload type: " + type.kind());
        }
    }

    private boolean supportsJson(PayloadType type) {
        return switch (type.kind()) {
            case JSON -> true;
            case ARRAY, MAP -> supportsJson(type.itemType());
            default -> false;
        };
    }
}
