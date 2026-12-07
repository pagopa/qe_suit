package it.pagopa.infrastructure.suit.mocking;

import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import it.frontend.e2e.framework.web.mocking.PathPattern;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Pattern;

import static it.pagopa.infrastructure.suit.mocking.OperationMetadata.PayloadType.Kind;

/** Builds the immutable configuration already consumed by the browser engine. */
public final class ApiMockBuilder {
    private static final Pattern PATH_PARAM = Pattern.compile("\\{([^{}]+)}");
    private final Function<String, String> propertyResolver;
    private final MockPayloadSerializer serializer = new MockPayloadSerializer();
    private final List<RuleBuilder> rules = new ArrayList<>();
    private BaseUrl currentBase;

    public ApiMockBuilder(Function<String, String> propertyResolver) {
        this.propertyResolver = Objects.requireNonNull(propertyResolver);
    }

    public ApiMockBuilder baseUrl(String url) {
        currentBase = BaseUrl.parse(propertyResolver.apply(url));
        return this;
    }

    /** Reuse a group of mocks explicitly, with a fresh instance supplied by the caller. */
    public ApiMockBuilder include(ApiMockScenario scenario) {
        Objects.requireNonNull(scenario).configure(this);
        return this;
    }

    public RuleBuilder on(ApiOperation operation) {
        var rule = new RuleBuilder(Objects.requireNonNull(operation).metadata(), base());
        rules.add(rule);
        return rule;
    }

    public MockConfiguration build() {
        var mocks = new ArrayList<MockConfiguration.Rule>();
        var allow = new ArrayList<MockConfiguration.Request>();
        var refresh = new LinkedHashMap<String, MockConfiguration.Response>();
        var counts = new LinkedHashMap<String, Integer>();
        var guardedOperations = new ArrayList<MockConfiguration.Scope>();
        var forbidden = new ArrayList<MockConfiguration.ForbiddenRule>();
        for (RuleBuilder rule : rules) {
            String opId = rule.operation.operationId();
            int number = counts.merge(opId, 1, Integer::sum);
            String id = rule.id != null ? rule.id : opId.replaceAll("[^A-Za-z0-9_.-]", "_") + "-" + number;
            if (rule.mustNotBeCalled || rule.passThrough) {
                if ((rule.mustNotBeCalled && rule.passThrough) || rule.mustBeCalled
                        || rule.refresh != null || rule.response.configured() || !rule.sequence.isEmpty()) {
                    throw new IllegalArgumentException("mustNotBeCalled/passThrough cannot be combined with each other, "
                            + "a response, refresh or mustBeCalled: " + opId);
                }
                var request = rule.request(!rule.mustNotBeCalled);
                if (rule.mustNotBeCalled) forbidden.add(new MockConfiguration.ForbiddenRule(id, request));
                else allow.add(request);
            } else {
                // A response controls the whole operation; unexpected IDs and queries must not leak to the BFF.
                guardedOperations.add(operationScope(rule.operation, rule.base, Map.of()));
                var subsequent = rule.sequence.stream().map(response -> response.build(rule.operation)).toList();
                mocks.add(new MockConfiguration.Rule(id, rule.request(true), rule.response.build(rule.operation),
                        rule.mustBeCalled, subsequent));
                if (rule.refresh != null) refresh.put(id, rule.refresh.build(rule.operation));
            }
        }
        return new MockConfiguration(guardedOperations.stream().distinct().toList(), allow, mocks, refresh, forbidden);
    }

    public final class RuleBuilder {
        private final OperationMetadata operation;
        private final BaseUrl base;
        private final Map<String, List<String>> pathParams = new LinkedHashMap<>();
        private final Map<String, List<String>> query = new LinkedHashMap<>();
        private final ResponseBuilder response = new ResponseBuilder();
        private final List<ResponseBuilder> sequence = new ArrayList<>();
        private ResponseBuilder refresh;
        private String id;
        private boolean mustBeCalled;
        private boolean mustNotBeCalled;
        private boolean passThrough;

        private RuleBuilder(OperationMetadata operation, BaseUrl base) {
            this.operation = operation;
            this.base = base;
        }

        public RuleBuilder id(String value) { id = Objects.requireNonNull(value); return this; }
        /** All configured response stages must be delivered at least once per browser session. */
        public RuleBuilder mustBeCalled() { mustBeCalled = true; return this; }
        /** Forbids matching requests and fails the final quality gate if any is attempted. */
        public RuleBuilder mustNotBeCalled() { mustNotBeCalled = true; return this; }
        /** Explicitly allows matching requests to reach the real backend. */
        public RuleBuilder passThrough() { passThrough = true; return this; }
        /** A scalar or a collection of accepted path values; omit a parameter for a wildcard. */
        public RuleBuilder pathParam(String name, Object value) {
            putPathParam(operation, pathParams, name, value);
            return this;
        }

        public RuleBuilder query(String name, Object... values) {
            var param = operation.parameters().stream().filter(p -> p.in().equals("query") && p.name().equals(name))
                    .findFirst().orElseThrow(() -> error("Unknown query parameter " + name));
            List<?> items = values.length == 1 && values[0] instanceof List<?> list ? list : Arrays.asList(values);
            if (items.isEmpty() || items.stream().anyMatch(Objects::isNull)) throw error("Empty/null query parameter " + name);
            if (!param.array() && items.size() != 1) throw error("Scalar query parameter " + name);
            List<String> wire = items.stream().map(ApiMockBuilder::scalar).toList();
            if (param.array()) {
                wire = switch (param.style()) {
                    case "form" -> param.explode() ? wire : List.of(String.join(",", wire));
                    case "spaceDelimited" -> List.of(String.join(" ", wire));
                    case "pipeDelimited" -> List.of(String.join("|", wire));
                    default -> throw error("Unsupported array query style " + param.style());
                };
            } else if (!param.style().equals("form")) {
                throw error("Unsupported scalar query style " + param.style());
            }
            if (query.putIfAbsent(name, wire) != null) throw error("Duplicate query parameter " + name);
            return this;
        }

        public RuleBuilder status(int status) { response.status(status); return this; }
        public RuleBuilder mediaType(String mediaType) { response.mediaType(mediaType); return this; }
        public RuleBuilder header(String name, String value) { response.header(name, value); return this; }
        public RuleBuilder delay(Duration value) { response.delay(value); return this; }
        public RuleBuilder respondWith(Object payload) { response.respondWith(payload); return this; }
        public RuleBuilder respondWithFile(Path path) { response.respondWithFile(path); return this; }
        public RuleBuilder respondWithBytes(byte[] bytes) { response.respondWithBytes(bytes); return this; }
        public RuleBuilder respondWithoutBody() { response.respondWithoutBody(); return this; }
        public RuleBuilder simulateNetworkError() { response.simulateNetworkError(); return this; }
        public RuleBuilder rawResponse(int status, String mediaType, byte[] body) {
            response.rawResponse(status, mediaType, body); return this;
        }

        /** Advances after a successful delivery; the last response is repeated. */
        public RuleBuilder thenRespondWith(Object payload) {
            if (!response.configured()) throw error("Declare the initial response first");
            if (refresh != null) throw error("Response sequence cannot be combined with onRefresh");
            sequence.add(new ResponseBuilder().respondWith(payload));
            return this;
        }

        /** Complete replacement, not a merge, applied atomically by the existing engine on refresh. */
        public RuleBuilder onRefresh(Consumer<ResponseBuilder> configure) {
            if (refresh != null) throw error("Duplicate onRefresh response");
            if (!sequence.isEmpty()) throw error("onRefresh cannot be combined with a response sequence");
            refresh = new ResponseBuilder();
            configure.accept(refresh);
            return this;
        }

        private MockConfiguration.Request request(boolean validateRequiredQuery) {
            if (validateRequiredQuery) operation.parameters().stream().filter(p -> p.in().equals("query") && p.required())
                    .filter(p -> !query.containsKey(p.name())).findFirst().ifPresent(p -> {
                        throw error("Missing required query parameter " + p.name());
                    });
            return new MockConfiguration.Request(operation.method(), base.origin(),
                    PathPattern.template(base.path(operation.path()), pathParams), query);
        }
        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException(operation.operationId() + ": " + message);
        }
    }

    public final class ResponseBuilder {
        private enum Mode { UNSET, JSON, BYTES, EMPTY, NETWORK, RAW }
        private Mode mode = Mode.UNSET;
        private Integer status;
        private String mediaType;
        private final Map<String, String> headers = new LinkedHashMap<>();
        private long delayMs;
        private boolean delayConfigured;
        private Object payload;
        private byte[] bytes;

        public ResponseBuilder status(int value) { status = value; return this; }
        public ResponseBuilder mediaType(String value) { mediaType = Objects.requireNonNull(value); return this; }
        public ResponseBuilder header(String name, String value) {
            if (name.equalsIgnoreCase("Content-Type")) return mediaType(value);
            if (headers.keySet().stream().anyMatch(name::equalsIgnoreCase)) throw new IllegalArgumentException("Duplicate response header");
            headers.put(name, value); return this;
        }
        public ResponseBuilder delay(Duration value) { delayMs = value.toMillis(); delayConfigured = true; return this; }
        public ResponseBuilder respondWith(Object value) { setMode(Mode.JSON); payload = Objects.requireNonNull(value); return this; }
        public ResponseBuilder respondWithFile(Path path) {
            try { return respondWithBytes(Files.readAllBytes(path)); }
            catch (java.io.IOException e) { throw new IllegalArgumentException("Cannot read mock response file", e); }
        }
        public ResponseBuilder respondWithBytes(byte[] value) { setMode(Mode.BYTES); bytes = value.clone(); return this; }
        public ResponseBuilder respondWithoutBody() { setMode(Mode.EMPTY); return this; }
        public ResponseBuilder simulateNetworkError() { setMode(Mode.NETWORK); return this; }
        /** Explicit escape hatch for resilience tests: intentionally non-contract HTTP response. */
        public ResponseBuilder rawResponse(int status, String mediaType, byte[] body) {
            setMode(Mode.RAW); this.status = status; this.mediaType = Objects.requireNonNull(mediaType);
            this.bytes = body.clone(); return this;
        }

        private boolean configured() {
            return mode != Mode.UNSET || status != null || mediaType != null || !headers.isEmpty() || delayConfigured;
        }
        private void setMode(Mode next) {
            if (mode != Mode.UNSET) throw new IllegalArgumentException("Specify exactly one response body or failure");
            mode = next;
        }

        private MockConfiguration.Response build(OperationMetadata operation) {
            try {
                if (mode == Mode.NETWORK) {
                    if (status != null || mediaType != null || !headers.isEmpty()) throw new IllegalArgumentException("Network error cannot have HTTP metadata");
                    return new MockConfiguration.Response(200, Map.of(), new byte[0], delayMs, true);
                }
                if (mode == Mode.RAW) return response(status, mediaType, bytes);
                if (mode == Mode.UNSET) throw new IllegalArgumentException("Declare a response explicitly, including respondWithoutBody()");
                List<OperationMetadata.Response> candidates = operation.responses().stream()
                        .filter(r -> status == null ? r.status().matches("2[0-9]{2}") : matchesStatus(r.status(), status))
                        .toList();
                if (status != null) {
                    // Specific status takes precedence over ranges and default, even with an incompatible body.
                    int rank = candidates.stream().mapToInt(r -> statusRank(r.status())).max().orElse(0);
                    candidates = candidates.stream().filter(r -> statusRank(r.status()) == rank).toList();
                }
                candidates = candidates.stream()
                        .filter(r -> mediaType == null || mediaType.equalsIgnoreCase(r.mediaType()))
                        .filter(this::compatible).toList();
                if (candidates.size() != 1) throw new IllegalArgumentException("No unique contract response for status/media type/payload; specify them explicitly (or rawResponse for a deliberate violation)");
                var selected = candidates.get(0);
                int code = status == null ? Integer.parseInt(selected.status()) : status;
                byte[] body = switch (mode) {
                    case JSON -> serializer.serialize(selected.payload(), payload);
                    case BYTES -> bytes;
                    case EMPTY -> new byte[0];
                    default -> throw new IllegalStateException("Unexpected response mode");
                };
                return response(code, selected.mediaType(), body);
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException(operation.operationId() + ": " + ex.getMessage(), ex);
            }
        }
        private boolean compatible(OperationMetadata.Response r) {
            return switch (mode) {
                case JSON -> isJson(r.mediaType()) && serializer.accepts(r.payload(), payload);
                case BYTES -> r.payload().kind() == Kind.BINARY;
                case EMPTY -> r.payload().kind() == Kind.EMPTY;
                default -> false;
            };
        }
        private MockConfiguration.Response response(int code, String media, byte[] body) {
            var outputHeaders = new LinkedHashMap<>(headers);
            if (!media.isEmpty()) outputHeaders.put("Content-Type", media);
            return new MockConfiguration.Response(code, outputHeaders, body, delayMs, false);
        }
    }

    private static boolean isJson(String media) {
        String normalized = media.toLowerCase(Locale.ROOT);
        return normalized.equals("application/json") || normalized.endsWith("+json");
    }
    private static boolean matchesStatus(String declared, int status) {
        return declared.equals(Integer.toString(status)) || declared.equalsIgnoreCase((status / 100) + "XX")
                || declared.equalsIgnoreCase("default");
    }
    private static int statusRank(String status) {
        return status.matches("[0-9]{3}") ? 3 : status.equalsIgnoreCase("default") ? 1 : 2;
    }

    private BaseUrl base() {
        return Objects.requireNonNull(currentBase, "Declare baseUrl before scope or operations");
    }

    private static MockConfiguration.Scope operationScope(OperationMetadata operation, BaseUrl base,
                                                           Map<String, List<String>> pathParams) {
        return new MockConfiguration.Scope(base.origin(), operation.method(),
                PathPattern.template(base.path(operation.path()), pathParams));
    }

    private static void putPathParam(OperationMetadata operation, Map<String, List<String>> pathParams,
                                     String name, Object value) {
        if (name == null || PATH_PARAM.matcher(operation.path()).results().noneMatch(m -> m.group(1).equals(name))) {
            throw new IllegalArgumentException(operation.operationId() + ": unknown path parameter " + name);
        }
        if (pathParams.containsKey(name)) {
            throw new IllegalArgumentException(operation.operationId() + ": duplicate path parameter " + name);
        }
        if (value == null) throw new IllegalArgumentException("Null path parameter " + name);
        Collection<?> values = value instanceof Collection<?> collection ? collection : List.of(value);
        if (values.isEmpty() || values.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Empty/null path parameter values: " + name);
        }
        List<String> encoded = values.stream().map(ApiMockBuilder::scalar).map(ApiMockBuilder::encodePathSegment).toList();
        // Validate now (including unsupported templates, blank and dot segments), not during browser matching.
        PathPattern.template(operation.path(), Map.of(name, encoded));
        pathParams.put(name, encoded);
    }

    private static String scalar(Object value) {
        if (!(value instanceof CharSequence || value instanceof Number || value instanceof Boolean
                || value instanceof java.util.UUID || value instanceof Enum<?> || value instanceof java.time.temporal.TemporalAccessor)) {
            throw new IllegalArgumentException("Path/query values must be scalar wire values");
        }
        return value.toString();
    }

    /** RFC 3986 encoding of a single path value, not form encoding or URL concatenation. */
    private static String encodePathSegment(String value) {
        var result = new StringBuilder();
        final String hex = "0123456789ABCDEF";
        for (byte raw : value.getBytes(StandardCharsets.UTF_8)) {
            int c = raw & 0xff;
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '-' || c == '.' || c == '_' || c == '~') result.append((char) c);
            else result.append('%').append(hex.charAt(c >>> 4)).append(hex.charAt(c & 15));
        }
        return result.toString();
    }

    private record BaseUrl(MockConfiguration.Origin origin, String prefix) {
        static BaseUrl parse(String value) {
            URI uri = URI.create(value);
            if (uri.getHost() == null || uri.getRawUserInfo() != null || uri.getRawQuery() != null || uri.getRawFragment() != null) {
                throw new IllegalArgumentException("Expected absolute HTTP(S) base URL without credentials/query/fragment");
            }
            var origin = MockConfiguration.Origin.parse(uri.getScheme() + "://" + uri.getRawAuthority());
            String prefix = uri.getRawPath().replaceAll("/+$", "");
            if (!prefix.isEmpty()) PathPattern.exact(prefix);
            return new BaseUrl(origin, prefix);
        }
        String path(String relative) {
            if (!relative.startsWith("/") || relative.startsWith("//")) throw new IllegalArgumentException("Expected absolute API-relative path");
            return prefix + relative;
        }
    }
}
