package it.pagopa.infrastructure.openapi.codegen;

import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Build-time entry point. Uses the public OpenAPI model, not OpenAPI Generator's internal
 * template context. The existing generator must have emitted its Java sources first.
 */
public final class OpenApiOperationEnumGenerator {
    private static final String SCHEMAS = "#/components/schemas/";
    private static final String PARAMETERS = "#/components/parameters/";
    private static final String RESPONSES = "#/components/responses/";

    private OpenApiOperationEnumGenerator() { }

    public static void main(String[] args) throws IOException {
        if (args.length != 5) {
            throw new IllegalArgumentException("Expected: <inputSpec> <generatedJavaRoot> <enumPackage> <enumName> <modelPackage>");
        }
        Path output = generate(args[0].strip(), Path.of(args[1]), args[2], args[3], args[4]);
        System.out.println("Generated OpenAPI operation enum: " + output);
    }

    public static Path generate(String location, Path javaRoot, String enumPackage,
                                String enumName, String modelPackage) throws IOException {
        var options = new ParseOptions();
        options.setResolve(true);
        options.setResolveFully(false); // Preserve named model references.
        var result = new OpenAPIV3Parser().readLocation(location, null, options);
        OpenAPI spec = result.getOpenAPI();
        if (spec == null || spec.getPaths() == null || spec.getPaths().isEmpty()) {
            throw new IllegalArgumentException("Cannot read OpenAPI operations: " + result.getMessages());
        }
        // Some product specs deliberately use skipValidateSpec. Do not ignore structural
        // errors in metadata below, but do not turn unrelated Swagger warnings into errors.
        if (result.getMessages() != null && !result.getMessages().isEmpty()) {
            System.out.println("OpenAPI parser diagnostics (operation metadata still checked): " + result.getMessages());
        }
        Path modelRoot = javaRoot.resolve(modelPackage.replace('.', '/'));
        if (!Files.isDirectory(modelRoot)) {
            throw new IllegalArgumentException("Generated model directory does not exist: " + modelRoot);
        }
        var definitions = collect(spec);
        var source = new StringBuilder("// Generated from OpenAPI. Do not edit.\npackage ")
                .append(enumPackage).append(";\n\n")
                .append("import it.pagopa.infrastructure.suit.mocking.ApiOperation;\n")
                .append("import it.pagopa.infrastructure.suit.mocking.OperationMetadata;\n")
                .append("import it.pagopa.infrastructure.suit.mocking.OperationMetadata.Parameter;\n")
                .append("import it.pagopa.infrastructure.suit.mocking.OperationMetadata.Response;\n")
                .append("import it.pagopa.infrastructure.suit.mocking.OperationMetadata.PayloadType;\n")
                .append("import java.util.List;\n\npublic enum ").append(enumName).append(" implements ApiOperation {\n");
        for (int i = 0; i < definitions.size(); i++) {
            source.append("    ").append(definitions.get(i).constant()).append("(operation").append(i).append("())")
                    .append(i + 1 == definitions.size() ? ";\n" : ",\n");
        }
        source.append("\n    private final OperationMetadata metadata;\n\n    ")
                .append(enumName).append("(OperationMetadata metadata) { this.metadata = metadata; }\n")
                .append("    @Override public OperationMetadata metadata() { return metadata; }\n");
        for (int i = 0; i < definitions.size(); i++) {
            var def = definitions.get(i);
            try {
                // Separate methods avoid JVM's 64 KiB limit on a large enum initializer.
                source.append("\n    private static OperationMetadata operation").append(i).append("() {\n")
                        .append("        return new OperationMetadata(").append(quote(def.id())).append(", ")
                        .append(quote(def.method())).append(", ").append(quote(def.path())).append(",\n")
                        .append("                List.of(").append(String.join(",\n                        ", parameters(spec, def))).append("),\n")
                        .append("                List.of(").append(String.join(",\n                        ", responses(spec, def, modelRoot, modelPackage))).append("));\n    }\n");
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Cannot generate operation " + def.id() + ": " + ex.getMessage(), ex);
            }
        }
        source.append("}\n");
        Path output = javaRoot.resolve(enumPackage.replace('.', '/')).resolve(enumName + ".java");
        Files.createDirectories(output.getParent());
        Files.writeString(output, source, StandardCharsets.UTF_8);
        return output;
    }

    private record Definition(String id, String constant, String method, String path,
                              PathItem pathItem, Operation operation) { }

    private static List<Definition> collect(OpenAPI spec) {
        var definitions = new ArrayList<Definition>();
        var ids = new HashSet<String>();
        var constants = new HashSet<String>();
        spec.getPaths().forEach((path, item) -> {
            if (item == null || item.readOperationsMap().isEmpty()) {
                throw new IllegalArgumentException("Unresolved or empty OpenAPI path: " + path);
            }
            item.readOperationsMap().forEach((method, operation) -> {
                String id = operation.getOperationId();
                if (id == null || id.isBlank() || !ids.add(id)) {
                    throw new IllegalArgumentException("Missing or duplicate operationId: " + method + " " + path + " (" + id + ")");
                }
                String constant = enumConstant(id);
                if (!constants.add(constant)) throw new IllegalArgumentException("Colliding enum constant: " + constant);
                definitions.add(new Definition(id, constant, method.name(), path, item, operation));
            });
        });
        definitions.sort(Comparator.comparing(Definition::id));
        if (definitions.isEmpty()) throw new IllegalArgumentException("No OpenAPI operationIds found");
        return definitions;
    }

    static String enumConstant(String operationId) {
        String value = operationId.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_+|_+$", "").toUpperCase(Locale.ROOT);
        if (value.isEmpty()) throw new IllegalArgumentException("Invalid operationId: " + operationId);
        return Character.isDigit(value.charAt(0)) ? "OP_" + value : value;
    }

    private static List<String> parameters(OpenAPI spec, Definition def) {
        // OpenAPI operation-level parameters replace same (in,name) path-level parameters.
        var merged = new LinkedHashMap<String, Parameter>();
        mergeParameters(spec, merged, def.pathItem().getParameters());
        mergeParameters(spec, merged, def.operation().getParameters());
        return merged.values().stream().sorted(Comparator.comparing(Parameter::getIn).thenComparing(Parameter::getName))
                .map(p -> {
                    String in = p.getIn();
                    String style = p.getStyle() == null ? (in.equals("query") || in.equals("cookie") ? "form" : "simple") : p.getStyle().toString();
                    boolean explode = p.getExplode() == null ? style.equals("form") : p.getExplode();
                    Schema<?> schema = p.getSchema();
                    if (schema == null && p.getContent() != null && p.getContent().size() == 1) {
                        schema = p.getContent().values().iterator().next().getSchema();
                        // Content-encoded params are not supported by the exact query DSL.
                        style = "content";
                    }
                    Schema<?> resolved = resolveSchema(spec, schema, new HashSet<>());
                    return "new Parameter(" + quote(p.getName()) + ", " + quote(in) + ", "
                            + (in.equals("path") || Boolean.TRUE.equals(p.getRequired())) + ", " + quote(style) + ", "
                            + explode + ", " + Boolean.TRUE.equals(p.getAllowReserved()) + ", "
                            + (resolved != null && "array".equals(resolved.getType())) + ", " + quote(schemaJson(schema)) + ")";
                }).toList();
    }

    private static void mergeParameters(OpenAPI spec, Map<String, Parameter> merged, List<Parameter> parameters) {
        if (parameters == null) return;
        var seen = new HashSet<String>();
        for (Parameter parameter : parameters) {
            var p = resolveParameter(spec, parameter, new HashSet<>());
            if (p.getIn() == null || p.getName() == null) throw new IllegalArgumentException("Parameter without name or location");
            String key = p.getIn() + ":" + p.getName();
            if (!seen.add(key)) throw new IllegalArgumentException("Duplicate parameter " + key);
            merged.put(key, p);
        }
    }

    private static Parameter resolveParameter(OpenAPI spec, Parameter p, Set<String> seen) {
        if (p == null) throw new IllegalArgumentException("Null parameter");
        if (p.get$ref() == null) return p;
        String name = localName(p.get$ref(), PARAMETERS, seen);
        return resolveParameter(spec, spec.getComponents() == null || spec.getComponents().getParameters() == null
                ? null : spec.getComponents().getParameters().get(name), seen);
    }

    private static List<String> responses(OpenAPI spec, Definition def, Path modelRoot, String modelPackage) {
        var responses = def.operation().getResponses();
        if (responses == null || responses.isEmpty()) {
            // AWS API Gateway CORS OPTIONS in the SEND specification have operationIds
            // but no OpenAPI responses. Preserve the operation, never invent a contract.
            if (def.method().equals("OPTIONS")) return List.of();
            throw new IllegalArgumentException("Missing responses");
        }
        var result = new ArrayList<String>();
        responses.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
            String status = entry.getKey();
            if (!status.matches("[1-5][0-9]{2}|[1-5][xX]{2}|default")) throw new IllegalArgumentException("Invalid response status " + status);
            ApiResponse response = resolveResponse(spec, entry.getValue(), new HashSet<>());
            if (response.getContent() == null || response.getContent().isEmpty()) {
                result.add(responseCode(status, "", "PayloadType.empty()", "{}"));
            } else {
                response.getContent().entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(content -> {
                    var schema = content.getValue().getSchema();
                    String type = payloadType(spec, schema, modelRoot, modelPackage, new HashSet<>());
                    result.add(responseCode(status, content.getKey(), type, schemaJson(schema)));
                });
            }
        });
        return result;
    }

    private static String responseCode(String status, String media, String type, String schema) {
        return "new Response(" + quote(status) + ", " + quote(media) + ", " + type + ", " + quote(schema) + ")";
    }

    private static ApiResponse resolveResponse(OpenAPI spec, ApiResponse response, Set<String> seen) {
        if (response == null) throw new IllegalArgumentException("Unresolved response reference");
        if (response.get$ref() == null) return response;
        String name = localName(response.get$ref(), RESPONSES, seen);
        return resolveResponse(spec, spec.getComponents() == null || spec.getComponents().getResponses() == null
                ? null : spec.getComponents().getResponses().get(name), seen);
    }

    private static Schema<?> schemaByName(OpenAPI spec, String name) {
        Schema<?> schema = spec.getComponents() == null || spec.getComponents().getSchemas() == null
                ? null : spec.getComponents().getSchemas().get(name);
        if (schema == null) throw new IllegalArgumentException("Unresolved schema " + name);
        return schema;
    }

    private static Schema<?> resolveSchema(OpenAPI spec, Schema<?> schema, Set<String> seen) {
        if (schema == null || schema.get$ref() == null) return schema;
        return resolveSchema(spec, schemaByName(spec, localName(schema.get$ref(), SCHEMAS, seen)), seen);
    }

    private static String localName(String ref, String prefix, Set<String> seen) {
        if (!ref.startsWith(prefix) || !seen.add(ref)) throw new IllegalArgumentException("Unresolved or cyclic reference " + ref);
        return ref.substring(prefix.length()).replace("~1", "/").replace("~0", "~");
    }

    private static String payloadType(OpenAPI spec, Schema<?> schema, Path models, String modelPackage, Set<String> seen) {
        if (schema == null) return "PayloadType.unsupported()";
        if (schema.get$ref() != null) {
            String name = localName(schema.get$ref(), SCHEMAS, seen);
            var target = schemaByName(spec, name);
            // No guessed normalization of Java names. A named DTO must really exist in
            // the generated sources, or be an alias representable by its underlying type.
            if (name.matches("[A-Za-z_$][A-Za-z0-9_$]*") && Files.isRegularFile(models.resolve(name + ".java"))) {
                return json(modelPackage + "." + name);
            }
            if ((target.getProperties() != null && !target.getProperties().isEmpty())
                    || target.getEnum() != null || target.getAllOf() != null || target.getAnyOf() != null || target.getOneOf() != null) {
                throw new IllegalArgumentException("Named DTO has no matching generated Java source: " + name);
            }
            return payloadType(spec, target, models, modelPackage, seen);
        }
        String type = schema.getType();
        String format = schema.getFormat() == null ? "" : schema.getFormat();
        if (type == null) return "PayloadType.unsupported()";
        return switch (type) {
            case "array" -> "PayloadType.array(" + payloadType(spec, schema.getItems(), models, modelPackage, seen) + ")";
            case "object" -> {
                Object extra = schema.getAdditionalProperties();
                if (schema.getProperties() != null && !schema.getProperties().isEmpty()) yield "PayloadType.unsupported()";
                if (extra instanceof Schema<?> item) yield "PayloadType.map(" + payloadType(spec, item, models, modelPackage, seen) + ")";
                yield "PayloadType.unsupported()";
            }
            case "boolean" -> json("Boolean");
            case "integer" -> json(format.equals("int64") ? "Long" : "Integer");
            case "number" -> json(switch (format) { case "float" -> "Float"; case "double" -> "Double"; default -> "java.math.BigDecimal"; });
            case "string" -> switch (format) {
                case "binary" -> "PayloadType.binary()";
                case "byte" -> json("byte[]");
                case "uuid" -> json("java.util.UUID");
                case "date" -> json("java.time.LocalDate");
                // Both BFF Maven executions explicitly map OffsetDateTime to String.
                default -> json("String");
            };
            default -> "PayloadType.unsupported()";
        };
    }

    private static String json(String javaType) { return "PayloadType.json(" + javaType + ".class)"; }

    private static String schemaJson(Schema<?> schema) {
        if (schema == null) return "{}";
        try { return Json.mapper().writeValueAsString(schema); }
        catch (IOException e) { throw new IllegalArgumentException("Cannot serialize OpenAPI schema metadata", e); }
    }

    private static String quote(String value) {
        var out = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '\\' -> out.append("\\\\");
                case '"' -> out.append("\\\"");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (ch < 32) out.append(String.format(Locale.ROOT, "\\%03o", (int) ch));
                    else out.append(ch);
                }
            }
        }
        return out.append('"').toString();
    }
}
