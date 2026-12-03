package it.frontend.e2e.framework.web.mocking;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

import static it.frontend.e2e.framework.web.mocking.MockConfiguration.*;

/** Loads classpath resources under mocks/. The resolver is supplied by the calling test runner. */
public final class MockConfigurationLoader {
    private static final Path ROOT = Path.of("mocks");
    private static final int MAX_FILE_BYTES = 16 * 1024 * 1024;
    private static final int MAX_YAML_BYTES = 1024 * 1024;
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory()
            .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION))
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private static final ObjectMapper JSON = new ObjectMapper();

    private final ClassLoader resources;
    private final Function<String, String> propertyResolver;

    public MockConfigurationLoader(ClassLoader resources, Function<String, String> propertyResolver) {
        this.resources = Objects.requireNonNull(resources);
        this.propertyResolver = Objects.requireNonNull(propertyResolver);
    }

    /** name may be e.g. dashboard/refresh or dashboard/refresh.yaml, relative to mocks/. */
    public MockConfiguration load(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Mock configuration name is required");
        if (!name.endsWith(".yaml") && !name.endsWith(".yml")) name += ".yaml";
        String resource = resourcePath(ROOT, name);
        var documents = new ArrayList<Document>();
        collect(resource, new LinkedHashSet<>(), new HashSet<>(), documents);
        var scopes = new LinkedHashSet<Scope>();
        for (Document document : documents) {
            for (JsonNode node : array(document.root(), "scope")) {
                fields(node, "origin", "pathPrefix");
                scopes.add(new Scope(Origin.parse(text(node, "origin")), text(node, "pathPrefix")));
            }
        }
        var allow = new LinkedHashSet<Request>();
        var rules = new LinkedHashMap<String, Rule>();
        var hooks = new LinkedHashMap<String, Response>();
        for (Document document : documents) {
            JsonNode root = document.root();
            for (JsonNode node : array(root, "allow")) {
                if (!allow.add(request(node, scopes))) throw new IllegalArgumentException("Duplicate allow rule");
            }
            Set<String> localIds = new HashSet<>();
            for (JsonNode node : array(root, "mocks")) {
                fields(node, "id", "request", "response", "required");
                String id = text(node, "id");
                if (!localIds.add(id)) throw new IllegalArgumentException("Duplicate mock id in " + document.resource());
                var previous = rules.get(id);
                if (previous != null && node.has("request")) {
                    throw new IllegalArgumentException("Override must not redefine request for mock " + id);
                }
                Request request = previous == null ? request(required(node, "request"), scopes) : previous.request();
                Response response = response(required(node, "response"), document.resource());
                boolean isRequired = bool(node, "required", previous != null && previous.required());
                rules.put(id, new Rule(id, request, response, isRequired));
            }
            if (root.has("hooks")) {
                JsonNode allHooks = root.get("hooks");
                fields(allHooks, "onRefresh");
                if (allHooks.has("onRefresh")) {
                    JsonNode refresh = allHooks.get("onRefresh");
                    fields(refresh, "mocks");
                    Set<String> localHooks = new HashSet<>();
                    for (JsonNode override : array(refresh, "mocks")) {
                        fields(override, "id", "response");
                        String id = text(override, "id");
                        if (!localHooks.add(id)) throw new IllegalArgumentException("Duplicate onRefresh override: " + id);
                        hooks.put(id, response(required(override, "response"), document.resource()));
                    }
                }
            }
        }
        return new MockConfiguration(List.copyOf(scopes), List.copyOf(allow), List.copyOf(rules.values()), hooks);
    }

    private record Document(String resource, JsonNode root) {}

    private void collect(String resource, Set<String> active, Set<String> loaded, List<Document> documents) {
        if (active.contains(resource)) throw new IllegalArgumentException("Circular mock include: " + active + " -> " + resource);
        if (loaded.contains(resource)) return; // common dependency included by two configurations
        if (active.size() >= 32 || documents.size() >= 128) {
            throw new IllegalArgumentException("Mock include limit exceeded");
        }
        active.add(resource);
        JsonNode root;
        try {
            root = YAML.readTree(read(resource, MAX_YAML_BYTES));
        } catch (JsonProcessingException e) {
            // Parser errors may contain secrets or literal payloads. Keep location, not input or cause.
            throw new IllegalArgumentException("Invalid YAML in " + resource + " at " + (e.getLocation() == null ? "unknown line" : "line " + e.getLocation().getLineNr()));
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot parse mock resource " + resource);
        }
        fields(root, "name", "includes", "scope", "allow", "mocks", "hooks");
        root = resolve(root, resource);
        if (root.has("name")) text(root, "name");
        for (JsonNode include : array(root, "includes")) {
            if (!include.isTextual()) throw new IllegalArgumentException("include must be a resource path");
            collect(relative(resource, include.textValue()), active, loaded, documents);
        }
        active.remove(resource);
        loaded.add(resource);
        documents.add(new Document(resource, root));
    }

    private JsonNode resolve(JsonNode node, String resource) {
        if (node.isTextual()) {
            String value = node.textValue();
            if (!value.contains("${")) return node;
            try {
                String resolved = propertyResolver.apply(value);
                if (resolved == null || resolved.contains("${")) throw new IllegalArgumentException();
                return TextNode.valueOf(resolved);
            } catch (RuntimeException e) {
                throw new IllegalArgumentException("Unresolved mock property in " + resource);
            }
        }
        if (node.isObject()) {
            ObjectNode result = JSON.createObjectNode();
            node.fields().forEachRemaining(entry -> result.set(entry.getKey(), resolve(entry.getValue(), resource)));
            return result;
        }
        if (node.isArray()) {
            var result = JSON.createArrayNode();
            node.forEach(value -> result.add(resolve(value, resource)));
            return result;
        }
        return node;
    }

    private Request request(JsonNode node, Set<Scope> scopes) {
        fields(node, "method", "origin", "path", "query");
        String path = text(node, "path");
        Origin origin;
        if (node.has("origin")) origin = Origin.parse(text(node, "origin"));
        else {
            List<Origin> candidates = scopes.stream().filter(s -> s.contains(s.origin(), path))
                    .map(Scope::origin).distinct().toList();
            if (candidates.size() != 1) {
                throw new IllegalArgumentException("Specify request.origin when scope is missing or ambiguous");
            }
            origin = candidates.get(0);
        }
        Map<String, List<String>> query = new LinkedHashMap<>();
        if (node.has("query")) {
            JsonNode queryNode = node.get("query");
            if (!queryNode.isObject()) throw new IllegalArgumentException("query must be an object");
            queryNode.fields().forEachRemaining(entry -> {
                JsonNode value = entry.getValue();
                var values = new ArrayList<String>();
                if (value.isArray()) value.forEach(v -> values.add(scalar(v, "query")));
                else values.add(scalar(value, "query"));
                query.put(entry.getKey(), values);
            });
        }
        return new Request(text(node, "method"), origin, path, query);
    }

    private Response response(JsonNode node, String resource) {
        fields(node, "status", "headers", "body", "bodyFile", "delayMs", "networkError");
        boolean networkError = bool(node, "networkError", false);
        if (networkError && (node.has("status") || node.has("headers") || node.has("body") || node.has("bodyFile"))) {
            throw new IllegalArgumentException("networkError must not define HTTP response fields");
        }
        if (node.has("body") && node.has("bodyFile")) {
            throw new IllegalArgumentException("body and bodyFile are mutually exclusive");
        }
        int status = (int) number(node, "status", 200, 200, 599);
        long delay = number(node, "delayMs", 0, 0, 60_000);
        var headers = new LinkedHashMap<String, String>();
        if (node.has("headers")) {
            JsonNode headerNode = node.get("headers");
            if (!headerNode.isObject()) throw new IllegalArgumentException("headers must be an object");
            headerNode.fields().forEachRemaining(entry -> headers.put(entry.getKey(), scalar(entry.getValue(), "header")));
        }
        byte[] body = new byte[0];
        String contentType = null;
        if (node.has("body")) {
            try { body = JSON.writeValueAsBytes(node.get("body")); }
            catch (JsonProcessingException e) { throw new IllegalArgumentException("Invalid inline JSON body in " + resource); }
            contentType = "application/json";
        } else if (node.has("bodyFile")) {
            String file = relative(resource, text(node, "bodyFile"));
            body = read(file, MAX_FILE_BYTES);
            String lower = file.toLowerCase(Locale.ROOT);
            contentType = lower.endsWith(".json") ? "application/json" : lower.endsWith(".csv") ? "text/csv"
                    : lower.endsWith(".zip") ? "application/zip" : lower.endsWith(".txt") ? "text/plain" : "application/octet-stream";
        }
        if (contentType != null && headers.keySet().stream().noneMatch(k -> k.equalsIgnoreCase("Content-Type"))) {
            headers.put("Content-Type", contentType);
        }
        if (!networkError && headers.keySet().stream().noneMatch(k -> k.equalsIgnoreCase("Cache-Control"))) {
            headers.put("Cache-Control", "no-store");
        }
        return new Response(status, headers, body, delay, networkError);
    }

    private byte[] read(String resource, int maxBytes) {
        try (InputStream input = resources.getResourceAsStream(resource)) {
            if (input == null) throw new IllegalArgumentException("Missing mock resource: " + resource);
            byte[] data = input.readNBytes(maxBytes + 1);
            if (data.length > maxBytes) throw new IllegalArgumentException("Mock resource too large: " + resource);
            return data;
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot read mock resource: " + resource);
        }
    }

    private static String relative(String declaringResource, String name) {
        return resourcePath(Path.of(declaringResource).getParent(), name);
    }

    private static String resourcePath(Path directory, String name) {
        if (name.isBlank() || name.contains("\\") || name.contains(":")) {
            throw new IllegalArgumentException("Invalid mock resource path");
        }
        Path path = Path.of(name);
        if (path.isAbsolute()) throw new IllegalArgumentException("Mock resource path must be relative");
        Path resolved = directory.resolve(path).normalize();
        if (!resolved.startsWith(ROOT) || resolved.equals(ROOT)) {
            throw new IllegalArgumentException("Mock resource must stay below mocks/");
        }
        return resolved.toString().replace('\\', '/');
    }

    private static void fields(JsonNode node, String... allowed) {
        if (node == null || !node.isObject()) throw new IllegalArgumentException("Expected a YAML object");
        Set<String> names = Set.of(allowed);
        node.fieldNames().forEachRemaining(name -> {
            if (!names.contains(name)) throw new IllegalArgumentException("Unknown mock configuration field");
        });
    }

    private static JsonNode required(JsonNode node, String field) {
        if (!node.has(field)) throw new IllegalArgumentException("Missing " + field);
        return node.get(field);
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = required(node, field);
        if (!value.isTextual() || value.textValue().isBlank()) throw new IllegalArgumentException(field + " must be nonempty text");
        return value.textValue();
    }

    private static String scalar(JsonNode value, String field) {
        if (!value.isTextual() && !value.isNumber() && !value.isBoolean()) {
            throw new IllegalArgumentException(field + " must be a string, number or boolean");
        }
        return value.asText();
    }

    private static Iterable<JsonNode> array(JsonNode node, String field) {
        if (!node.has(field)) return List.of();
        if (!node.get(field).isArray()) throw new IllegalArgumentException(field + " must be an array");
        return node.get(field);
    }

    private static boolean bool(JsonNode node, String field, boolean fallback) {
        if (!node.has(field)) return fallback;
        if (!node.get(field).isBoolean()) throw new IllegalArgumentException(field + " must be boolean");
        return node.get(field).booleanValue();
    }

    private static long number(JsonNode node, String field, long fallback, long min, long max) {
        if (!node.has(field)) return fallback;
        JsonNode value = node.get(field);
        if (!value.isIntegralNumber() || !value.canConvertToLong() || value.longValue() < min || value.longValue() > max) {
            throw new IllegalArgumentException("Invalid " + field);
        }
        return value.longValue();
    }
}
