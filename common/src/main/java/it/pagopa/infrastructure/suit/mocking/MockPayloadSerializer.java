package it.pagopa.infrastructure.suit.mocking;

import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;
import com.fasterxml.jackson.databind.ser.std.BeanSerializerBase;
import com.fasterxml.jackson.databind.util.ClassUtil;
import com.fasterxml.jackson.databind.util.TokenBuffer;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
            // Return the original runtime serialization, never a projected or repaired payload.
            // writerFor(root) alone does not constrain nested serializers (or polymorphic roots).
            verifyValue(javaType(type), null, value, Collections.newSetFromMap(new IdentityHashMap<>()));
            return mapper.writeValueAsBytes(value);
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot serialize the generated response DTO", e);
        }
    }

    private JavaType javaType(PayloadType type) {
        var types = mapper.getTypeFactory();
        return switch (type.kind()) {
            case JSON -> types.constructType(type.javaType());
            case ARRAY -> types.constructCollectionType(List.class, javaType(type.itemType()));
            case MAP -> types.constructMapType(Map.class, types.constructType(String.class), javaType(type.itemType()));
            default -> throw new IllegalArgumentException("Not a JSON payload type: " + type.kind());
        };
    }

    private void verifyValue(JavaType declared, BeanProperty property, Object value, Set<Object> visiting)
            throws IOException {
        // Null and explicitly free-form Object properties are not schema validation targets.
        if (value == null || declared == null || declared.hasRawClass(Object.class)) return;
        Class<?> raw = declared.getRawClass();
        Class<?> expected = raw.isPrimitive() ? ClassUtil.wrapperType(raw) : raw;
        if (!expected.isInstance(value)) {
            throw new IllegalArgumentException("Nested payload does not match the declared DTO type: " + raw.getName());
        }
        if (raw.isPrimitive() || !visiting.add(value)) return;
        try {
            if (declared.isMapLikeType() && value instanceof Map<?, ?> map) {
                for (var entry : map.entrySet()) {
                    verifyValue(declared.getKeyType(), null, entry.getKey(), visiting);
                    verifyValue(declared.getContentType(), property, entry.getValue(), visiting);
                }
            } else if (declared.isCollectionLikeType() && value instanceof Collection<?> collection) {
                for (Object item : collection) verifyValue(declared.getContentType(), property, item, visiting);
            } else if (declared.isArrayType()) {
                for (int i = 0; i < Array.getLength(value); i++) {
                    verifyValue(declared.getContentType(), property, Array.get(value, i), visiting);
                }
            } else {
                verifyBean(declared, property, value, visiting);
            }
        } finally {
            // Only break cycles on the current path: a shared DTO may occur under different declared types.
            visiting.remove(value);
        }
    }

    private void verifyBean(JavaType declared, BeanProperty property, Object value, Set<Object> visiting)
            throws IOException {
        JavaType contract = contractType(declared, property, value.getClass());
        if (contract.getRawClass() != value.getClass()) {
            var actualType = mapper.getTypeFactory().constructSpecializedType(contract, value.getClass());
            // Use the contextual *value* serializers, without a dynamic root type-id wrapper.
            // Otherwise a polymorphic root writer can silently select the custom subtype again.
            if (!serializedValue(actualType, property, value).equals(serializedValue(contract, property, value))) {
                throw new IllegalArgumentException("Payload serialization differs from the declared DTO type: "
                        + contract.getRawClass().getName());
            }
        }

        var provider = mapper.getSerializerProviderInstance();
        if (provider.findValueSerializer(contract, property) instanceof BeanSerializerBase bean) {
            // Use Jackson's actual serializable properties, not all Java fields/getters.
            // BeanPropertyWriter retains the generic element/value type and annotation context.
            var properties = bean.properties();
            while (properties.hasNext()) {
                if (properties.next() instanceof BeanPropertyWriter writer && writer.getMember() != null) {
                    Object nested;
                    try { nested = writer.get(value); }
                    catch (Exception e) {
                        throw new IllegalArgumentException("Cannot inspect declared DTO property: " + writer.getName(), e);
                    }
                    verifyValue(writer.getType(), writer, nested, visiting);
                }
            }
        }
    }

    private JavaType contractType(JavaType declared, BeanProperty property, Class<?> actual) {
        Class<?> base = declared.getRawClass();
        if (base == actual) return declared;
        var config = mapper.getSerializationConfig();
        var resolver = mapper.getSubtypeResolver();
        var member = property == null ? null : property.getMember();
        var subtypes = member == null
                ? resolver.collectAndResolveSubtypesByClass(config, config.introspectClassAnnotations(declared).getClassInfo())
                : resolver.collectAndResolveSubtypesByClass(config, member, declared);
        // Only contract-declared/registered subtypes are legitimate extensions of the DTO shape.
        // An arbitrary test subclass cannot make its own new properties part of the contract.
        var candidates = subtypes.stream().map(NamedType::getType)
                .filter(base::isAssignableFrom).filter(type -> type.isAssignableFrom(actual)).distinct().toList();
        if (candidates.isEmpty()) return declared;
        Class<?> selected = candidates.stream()
                .filter(type -> candidates.stream().allMatch(other -> other.isAssignableFrom(type)))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Ambiguous declared DTO subtype: " + base.getName()));
        return selected == base ? declared : mapper.getTypeFactory().constructSpecializedType(declared, selected);
    }

    private JsonNode serializedValue(JavaType type, BeanProperty property, Object value) throws IOException {
        // Each comparison gets an independent provider (including object-id state).
        var provider = mapper.getSerializerProviderInstance();
        try (var buffer = new TokenBuffer(mapper, false)) {
            provider.findValueSerializer(type, property).serialize(value, buffer, provider);
            try (var parser = buffer.asParser()) { return mapper.readTree(parser); }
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
