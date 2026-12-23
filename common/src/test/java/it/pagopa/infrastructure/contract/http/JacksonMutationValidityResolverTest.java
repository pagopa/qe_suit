package it.pagopa.infrastructure.contract.http;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import it.pagopa.infrastructure.fuzzing.FuzzMutation;
import it.pagopa.infrastructure.fuzzing.FuzzMutationKind;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.infrastructure.objectgraph.Node;
import it.pagopa.infrastructure.objectgraph.NodeKind;
import it.pagopa.infrastructure.objectgraph.NodePath;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JacksonMutationValidityResolverTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JacksonMutationValidityResolver schemaResolver =
            new JacksonMutationValidityResolver(objectMapper, OpenApiDto.class);
    private final JacksonMutationValidityResolver legacyResolver =
            new JacksonMutationValidityResolver(objectMapper, LegacyDto.class);

    @Test
    void schemaSeparatesOptionalityFromNullabilityEvenWithJakartaNullable() {
        assertEquals(ContractValidity.VALID, resolve(schemaResolver, "optionalNonNullable", FuzzScenario.REMOVED));
        assertEquals(ContractValidity.INVALID, resolve(schemaResolver, "optionalNonNullable", FuzzScenario.REPLACED_WITH_NULL));

        assertEquals(ContractValidity.VALID, resolve(schemaResolver, "optionalNullable", FuzzScenario.REMOVED));
        assertEquals(ContractValidity.VALID, resolve(schemaResolver, "optionalNullable", FuzzScenario.REPLACED_WITH_NULL));

        assertEquals(ContractValidity.INVALID, resolve(schemaResolver, "requiredNonNullable", FuzzScenario.REMOVED));
        assertEquals(ContractValidity.INVALID, resolve(schemaResolver, "requiredNonNullable", FuzzScenario.REPLACED_WITH_NULL));

        assertEquals(ContractValidity.INVALID, resolve(schemaResolver, "requiredNullable", FuzzScenario.REMOVED));
        assertEquals(ContractValidity.VALID, resolve(schemaResolver, "requiredNullable", FuzzScenario.REPLACED_WITH_NULL));
    }

    @Test
    void fallsBackToLegacyAnnotationsWhenSchemaIsAbsent() {
        assertEquals(ContractValidity.UNKNOWN, resolve(legacyResolver, "nullableOnly", FuzzScenario.REMOVED));
        assertEquals(ContractValidity.VALID, resolve(legacyResolver, "nullableOnly", FuzzScenario.REPLACED_WITH_NULL));

        assertEquals(ContractValidity.VALID, resolve(legacyResolver, "optionalOnly", FuzzScenario.REMOVED));
        assertEquals(ContractValidity.UNKNOWN, resolve(legacyResolver, "optionalOnly", FuzzScenario.REPLACED_WITH_NULL));

        assertEquals(ContractValidity.INVALID, resolve(legacyResolver, "required", FuzzScenario.REMOVED));
        assertEquals(ContractValidity.INVALID, resolve(legacyResolver, "required", FuzzScenario.REPLACED_WITH_NULL));

        assertThrows(
                ContractHttpException.class,
                () -> resolve(legacyResolver, "contradictory", FuzzScenario.REPLACED_WITH_NULL)
        );
    }

    private static ContractValidity resolve(
            JacksonMutationValidityResolver resolver,
            String property,
            FuzzScenario scenario
    ) {
        FuzzMutationKind kind = scenario == FuzzScenario.REMOVED ? FuzzMutationKind.REMOVE : FuzzMutationKind.REPLACE;
        return resolver.resolve(
                new Node(NodeKind.SCALAR, NodePath.fromPointer("/" + property), "seed", String.class),
                new FuzzMutation(scenario, kind, null)
        );
    }

    static class OpenApiDto {
        @Nullable
        private Boolean optionalNonNullable;
        @Nullable
        private Boolean optionalNullable;
        @Nonnull
        private String requiredNonNullable;
        @Nullable
        private String requiredNullable;

        @Nullable
        @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "")
        @JsonProperty(value = "optionalNonNullable", required = false)
        public Boolean getOptionalNonNullable() {
            return optionalNonNullable;
        }

        @Nullable
        @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "", nullable = true)
        @JsonProperty(value = "optionalNullable", required = false)
        public Boolean getOptionalNullable() {
            return optionalNullable;
        }

        @Nonnull
        @NotNull
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "")
        @JsonProperty(value = "requiredNonNullable", required = true)
        public String getRequiredNonNullable() {
            return requiredNonNullable;
        }

        @Nullable
        @NotNull
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "", nullable = true)
        @JsonProperty(value = "requiredNullable", required = false)
        public String getRequiredNullable() {
            return requiredNullable;
        }
    }

    static class LegacyDto {
        @Nullable
        private String nullableOnly;
        @JsonProperty(required = false)
        private String optionalOnly;
        @JsonProperty(required = true)
        @NotNull
        private String required;
        @NotNull
        @Nullable
        private String contradictory;

        public String getNullableOnly() {
            return nullableOnly;
        }

        public String getOptionalOnly() {
            return optionalOnly;
        }

        public String getRequired() {
            return required;
        }

        public String getContradictory() {
            return contradictory;
        }
    }
}
