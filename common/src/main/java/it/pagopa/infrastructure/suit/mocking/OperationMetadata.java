package it.pagopa.infrastructure.suit.mocking;

import java.util.List;
import java.util.Objects;

/** HTTP contract metadata only. No product DTOs or environment URLs are defined here. */
public record OperationMetadata(String operationId, String method, String path,
                                List<Parameter> parameters, List<Response> responses) {
    public OperationMetadata {
        Objects.requireNonNull(operationId);
        Objects.requireNonNull(method);
        Objects.requireNonNull(path);
        parameters = List.copyOf(parameters);
        responses = List.copyOf(responses);
    }

    public record Parameter(String name, String in, boolean required, String style, boolean explode,
                            boolean allowReserved, boolean array, String schemaJson) {
        public Parameter {
            Objects.requireNonNull(name);
            Objects.requireNonNull(in);
            Objects.requireNonNull(style);
            Objects.requireNonNull(schemaJson);
        }
    }

    /** One entry per status code/range and response media type. Empty media type means no content. */
    public record Response(String status, String mediaType, PayloadType payload, String schemaJson) {
        public Response {
            Objects.requireNonNull(status);
            Objects.requireNonNull(mediaType);
            Objects.requireNonNull(payload);
            Objects.requireNonNull(schemaJson);
        }
    }

    /** DTO types refer to the real generated Java classes, not independently defined domain models. */
    public record PayloadType(Kind kind, Class<?> javaType, PayloadType itemType) {
        public enum Kind { JSON, ARRAY, MAP, BINARY, EMPTY, UNSUPPORTED }

        public PayloadType {
            Objects.requireNonNull(kind);
        }

        public static PayloadType json(Class<?> javaType) {
            return new PayloadType(Kind.JSON, Objects.requireNonNull(javaType), null);
        }
        public static PayloadType array(PayloadType item) {
            return new PayloadType(Kind.ARRAY, List.class, Objects.requireNonNull(item));
        }
        public static PayloadType map(PayloadType item) {
            return new PayloadType(Kind.MAP, java.util.Map.class, Objects.requireNonNull(item));
        }
        public static PayloadType binary() { return new PayloadType(Kind.BINARY, byte[].class, null); }
        public static PayloadType empty() { return new PayloadType(Kind.EMPTY, Void.class, null); }
        public static PayloadType unsupported() { return new PayloadType(Kind.UNSUPPORTED, null, null); }
    }
}
