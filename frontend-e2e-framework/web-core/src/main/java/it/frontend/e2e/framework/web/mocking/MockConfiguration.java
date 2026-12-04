package it.frontend.e2e.framework.web.mocking;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Immutable, validated configuration. A separate engine holds the state of each browser. */
public record MockConfiguration(List<Scope> scope, List<Request> allow, List<Rule> mocks,
                                Map<String, Response> onRefresh) {
    public MockConfiguration {
        scope = List.copyOf(scope);
        allow = List.copyOf(allow);
        mocks = List.copyOf(mocks);
        onRefresh = Map.copyOf(onRefresh);
        if (scope.isEmpty() || mocks.isEmpty()) {
            throw new IllegalArgumentException("Mock configuration needs a scope and at least one mock");
        }
        List<Request> requests = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (Rule rule : mocks) {
            if (!ids.add(rule.id())) throw new IllegalArgumentException("Duplicate mock id: " + rule.id());
            validateRequest(rule.request(), scope, requests);
            validateBody(rule.request(), rule.response());
        }
        for (Request request : allow) validateRequest(request, scope, requests);
        for (var entry : onRefresh.entrySet()) {
            Rule rule = mocks.stream().filter(r -> r.id().equals(entry.getKey())).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown onRefresh mock id: " + entry.getKey()));
            validateBody(rule.request(), entry.getValue());
        }
    }

    private static void validateBody(Request request, Response response) {
        if (request.method().equals("HEAD") && response.body().length != 0) {
            throw new IllegalArgumentException("HEAD response cannot contain a body");
        }
    }

    private static void validateRequest(Request request, List<Scope> scopes, List<Request> requests) {
        if (scopes.stream().noneMatch(s -> s.covers(request))) {
            throw new IllegalArgumentException("Mock/pass-through request lies outside the declared scope");
        }
        if (requests.stream().anyMatch(request::overlaps)) {
            throw new IllegalArgumentException("Duplicate or ambiguous mock/pass-through request");
        }
        requests.add(request);
    }

    /** Exact scheme, host and effective port; no base path, credentials or query. */
    public record Origin(String scheme, String host, int port) {
        public Origin {
            scheme = Objects.requireNonNull(scheme).toLowerCase(Locale.ROOT);
            host = Objects.requireNonNull(host).toLowerCase(Locale.ROOT);
            if ((!scheme.equals("http") && !scheme.equals("https")) || host.isBlank()
                    || port < 1 || port > 65535) throw new IllegalArgumentException("Invalid HTTP origin");
        }

        public static Origin parse(String value) {
            URI uri;
            try { uri = URI.create(value); }
            catch (IllegalArgumentException ex) { throw new IllegalArgumentException("Invalid HTTP origin"); }
            if (uri.getRawQuery() != null || uri.getRawFragment() != null
                    || !(uri.getRawPath() == null || uri.getRawPath().isEmpty() || uri.getRawPath().equals("/"))) {
                throw new IllegalArgumentException("Origin must contain only scheme, host and optional port");
            }
            return from(uri);
        }

        static Origin from(URI uri) {
            if (uri.getScheme() == null || uri.getHost() == null || uri.getRawUserInfo() != null) {
                throw new IllegalArgumentException("Invalid HTTP origin");
            }
            int port = uri.getPort();
            return new Origin(uri.getScheme(), uri.getHost(), port < 0
                    ? (uri.getScheme().equalsIgnoreCase("https") ? 443 : 80) : port);
        }
    }

    /** Exact HTTP method and complete path shape; never an implicit URL prefix. */
    public record Scope(Origin origin, String method, PathPattern pathPattern) {
        public Scope(Origin origin, String method, String path) {
            this(origin, method, PathPattern.exact(path));
        }

        public Scope {
            Objects.requireNonNull(origin);
            Objects.requireNonNull(pathPattern);
            validateMethod(method);
        }

        boolean contains(String candidateMethod, Origin candidate, String path) {
            return origin.equals(candidate) && method.equals(candidateMethod) && pathPattern.matches(path);
        }

        boolean covers(Request request) {
            return origin.equals(request.origin()) && method.equals(request.method())
                    && pathPattern.covers(request.pathPattern());
        }
    }

    /** Raw URL path pattern and decoded, order-independent query multimap (duplicates are retained). */
    public record Request(String method, Origin origin, PathPattern pathPattern, Map<String, List<String>> query) {
        public Request(String method, Origin origin, String path, Map<String, List<String>> query) {
            this(method, origin, PathPattern.exact(path), query);
        }

        public Request {
            Objects.requireNonNull(origin);
            Objects.requireNonNull(pathPattern);
            validateMethod(method);
            Map<String, List<String>> copy = new HashMap<>();
            query.forEach((key, values) -> {
                if (key == null || values.isEmpty()) throw new IllegalArgumentException("Invalid query parameter");
                var sorted = new ArrayList<>(values);
                Collections.sort(sorted);
                copy.put(key, List.copyOf(sorted));
            });
            query = Map.copyOf(copy);
        }

        public String path() { return pathPattern.template(); }

        boolean matches(Request actual) {
            return method.equals(actual.method) && origin.equals(actual.origin)
                    && query.equals(actual.query) && pathPattern.matches(actual.path());
        }

        boolean overlaps(Request other) {
            return method.equals(other.method) && origin.equals(other.origin)
                    && query.equals(other.query) && pathPattern.overlaps(other.pathPattern);
        }

        static Request from(String method, URI uri) {
            var query = new HashMap<String, List<String>>();
            if (uri.getRawQuery() != null && !uri.getRawQuery().isEmpty()) {
                for (String part : uri.getRawQuery().split("&", -1)) {
                    String[] pair = part.split("=", 2);
                    String key = URLDecoder.decode(pair[0], StandardCharsets.UTF_8);
                    String value = URLDecoder.decode(pair.length == 2 ? pair[1] : "", StandardCharsets.UTF_8);
                    query.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
                }
            }
            String path = uri.getRawPath();
            return new Request(method, Origin.from(uri), path == null || path.isEmpty() ? "/" : path, query);
        }
    }

    private static void validateMethod(String method) {
        if (method == null || !method.matches("[A-Z][A-Z0-9!#$%&'*+.^_`|~-]*")) {
            throw new IllegalArgumentException("HTTP method must be an uppercase token");
        }
    }

    static void validatePath(String path) {
        if (path == null || !path.startsWith("/") || path.startsWith("//")
                || path.indexOf('?') >= 0 || path.indexOf('#') >= 0) {
            throw new IllegalArgumentException("Path must be an absolute URL path without query or fragment");
        }
        URI parsed;
        try { parsed = URI.create(path); }
        catch (IllegalArgumentException ex) { throw new IllegalArgumentException("Invalid encoded URL path"); }
        if (!path.equals(parsed.getRawPath()) || !parsed.normalize().getRawPath().equals(path)) {
            throw new IllegalArgumentException("Path must be normalized and URL-encoded");
        }
    }

    public record Rule(String id, Request request, Response response, boolean required) {
        public Rule {
            if (id == null || !id.matches("[A-Za-z0-9_.-]+")) throw new IllegalArgumentException("Invalid mock id");
            Objects.requireNonNull(request);
            Objects.requireNonNull(response);
        }
    }

    public record Response(int status, Map<String, String> headers, byte[] body,
                           long delayMs, boolean networkError) {
        public Response {
            if (status < 200 || status > 599) throw new IllegalArgumentException("Invalid final HTTP status");
            if (delayMs < 0 || delayMs > 60_000) throw new IllegalArgumentException("delayMs must be 0..60000");
            Map<String, String> copy = new LinkedHashMap<>();
            Set<String> names = new HashSet<>();
            headers.forEach((name, value) -> {
                String lower = name.toLowerCase(Locale.ROOT);
                if (!name.matches("[!#$%&'*+.^_`|~0-9A-Za-z-]+") || value == null
                        || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0
                        || !names.add(lower) || lower.equals("content-length") || lower.equals("transfer-encoding")) {
                    throw new IllegalArgumentException("Invalid or conflicting response header");
                }
                copy.put(name, value);
            });
            headers = Map.copyOf(copy);
            body = body.clone();
            if ((status == 204 || status == 205 || status == 304 || networkError) && body.length != 0) {
                throw new IllegalArgumentException("This response cannot contain a body");
            }
            if (networkError && (status != 200 || !headers.isEmpty())) {
                throw new IllegalArgumentException("networkError cannot be combined with HTTP status or headers");
            }
        }

        @Override public byte[] body() { return body.clone(); }
    }
}
