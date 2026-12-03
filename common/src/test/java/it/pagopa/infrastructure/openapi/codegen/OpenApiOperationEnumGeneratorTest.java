package it.pagopa.infrastructure.openapi.codegen;

import it.pagopa.infrastructure.suit.mocking.ApiOperation;
import it.pagopa.infrastructure.suit.mocking.OperationMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.ToolProvider;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class OpenApiOperationEnumGeneratorTest {
    @TempDir Path temp;

    private static final String SPEC = """
            openapi: 3.0.3
            info: {title: fixture, version: '1'}
            paths:
              /items/{itemId}:
                parameters:
                  - name: itemId
                    in: path
                    required: true
                    schema: {type: string, format: uuid}
                  - name: ids
                    in: query
                    schema: {type: array, items: {type: string}}
                    explode: true
                get:
                  operationId: getItem
                  tags: [one, two]
                  parameters:
                    - name: ids
                      in: query
                      required: true
                      style: form
                      explode: false
                      schema: {type: array, items: {type: string}}
                  responses:
                    '200': {$ref: '#/components/responses/ItemResponse'}
                    '404':
                      description: missing
                      content:
                        application/problem+json:
                          schema: {$ref: '#/components/schemas/Problem'}
                    default:
                      description: other
                      content:
                        application/problem+json:
                          schema: {$ref: '#/components/schemas/Problem'}
                delete:
                  operationId: deleteItem
                  responses:
                    '204': {description: deleted}
                options:
                  operationId: Options for /items/{itemId} API CORS
              /items:
                get:
                  operationId: listItems
                  responses:
                    '200':
                      description: collection
                      content:
                        application/json:
                          schema: {$ref: '#/components/schemas/Items'}
              /download:
                get:
                  operationId: downloadItem
                  responses:
                    '200':
                      description: file
                      content:
                        application/octet-stream:
                          schema: {type: string, format: binary}
            components:
              responses:
                ItemResponse:
                  description: item
                  content:
                    application/json:
                      schema: {$ref: '#/components/schemas/Item'}
              schemas:
                Item: {type: object, properties: {name: {type: string}}}
                Problem: {type: object, properties: {detail: {type: string}}}
                Items: {type: array, items: {$ref: '#/components/schemas/Item'}}
            """;

    private Path createSpec(String content) throws Exception {
        var spec = temp.resolve("api.yaml");
        Files.writeString(spec, content);
        var models = temp.resolve("fixture/model");
        Files.createDirectories(models);
        Files.writeString(models.resolve("Item.java"), "package fixture.model; public class Item {}\n");
        Files.writeString(models.resolve("Problem.java"), "package fixture.model; public class Problem {}\n");
        return spec;
    }

    private Path generate(Path spec) throws Exception {
        return OpenApiOperationEnumGenerator.generate(spec.toString(), temp, "fixture.api", "BffOperation", "fixture.model");
    }

    @Test void generatesCompilableDeterministicMetadataFromTheRealParser() throws Exception {
        Path spec = createSpec(SPEC);
        Path generated = generate(spec);
        String first = Files.readString(generated);
        assertEquals(first, Files.readString(generate(spec)));
        Path classes = Files.createDirectory(temp.resolve("classes"));
        String commonClasspath = Path.of(ApiOperation.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        assertNotNull(ToolProvider.getSystemJavaCompiler(), "Use a JDK, not a JRE");
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null,
                "--release", "17", "-classpath", commonClasspath, "-d", classes.toString(),
                generated.toString(), temp.resolve("fixture/model/Item.java").toString(), temp.resolve("fixture/model/Problem.java").toString()));
        try (var loader = new URLClassLoader(new java.net.URL[]{classes.toUri().toURL()}, ApiOperation.class.getClassLoader())) {
            Class<?> type = loader.loadClass("fixture.api.BffOperation");
            Map<String, OperationMetadata> byId = Arrays.stream(type.getEnumConstants()).map(ApiOperation.class::cast)
                    .map(ApiOperation::metadata).collect(Collectors.toMap(OperationMetadata::operationId, Function.identity()));
            assertEquals(5, byId.size());
            var get = byId.get("getItem");
            assertEquals("GET", get.method());
            assertEquals("/items/{itemId}", get.path());
            assertEquals(2, get.parameters().size());
            var ids = get.parameters().stream().filter(p -> p.name().equals("ids")).findFirst().orElseThrow();
            assertTrue(ids.array()); assertTrue(ids.required()); assertFalse(ids.explode());
            assertEquals("form", ids.style());
            assertEquals("fixture.model.Item", get.responses().stream().filter(r -> r.status().equals("200"))
                    .findFirst().orElseThrow().payload().javaType().getName());
            assertEquals("fixture.model.Problem", get.responses().stream().filter(r -> r.status().equals("404"))
                    .findFirst().orElseThrow().payload().javaType().getName());
            assertTrue(get.responses().stream().anyMatch(r -> r.status().equals("default")));
            assertEquals(OperationMetadata.PayloadType.Kind.EMPTY, byId.get("deleteItem").responses().get(0).payload().kind());
            assertEquals(OperationMetadata.PayloadType.Kind.BINARY, byId.get("downloadItem").responses().get(0).payload().kind());
            var collection = byId.get("listItems").responses().get(0).payload();
            assertEquals(OperationMetadata.PayloadType.Kind.ARRAY, collection.kind());
            assertEquals("fixture.model.Item", collection.itemType().javaType().getName());
            assertTrue(byId.get("Options for /items/{itemId} API CORS").responses().isEmpty());
        }
    }

    @Test void rejectsEnumNameCollisionAndMissingGeneratedNamedDto() throws Exception {
        Path collision = createSpec(SPEC.replace("operationId: listItems", "operationId: get_item"));
        assertThrows(IllegalArgumentException.class, () -> generate(collision));
        Path missing = createSpec(SPEC);
        Files.delete(temp.resolve("fixture/model/Item.java"));
        assertThrows(IllegalArgumentException.class, () -> generate(missing));
    }

    @Test void normalizesOperationIdsWithoutDependingOnTags() {
        assertEquals("GET_CATALOG_ESERVICE_DESCRIPTOR", OpenApiOperationEnumGenerator.enumConstant("getCatalogEServiceDescriptor"));
        assertEquals("OPTIONS_FOR_V1_ITEMS_ID_API_CORS", OpenApiOperationEnumGenerator.enumConstant("Options for /v1/items/{id} API CORS"));
    }
}
