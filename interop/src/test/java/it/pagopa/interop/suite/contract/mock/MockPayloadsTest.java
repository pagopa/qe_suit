package it.pagopa.interop.suite.contract.mock;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.pagopa.interop.generated.openapi.clients.bff.model.Agreement;
import it.pagopa.interop.generated.openapi.clients.bff.model.AgreementState;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactOrganization;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceDescriptorState;
import it.pagopa.interop.generated.openapi.clients.bff.model.ExternalId;
import it.pagopa.interop.generated.openapi.clients.bff.model.TenantAttributes;
import it.pagopa.interop.generated.openapi.clients.bff.model.TenantKind;
import it.pagopa.interop.common.kernel.domain.Tenant;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Fast checks of reusable generated DTO defaults; no browser, Spring context or backend. */
class MockPayloadsTest {

    private static final ObjectMapper JSON = new ObjectMapper().registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test
    void agreementDefaultsPreserveTheOriginalBasePayload() {
        var expected = new Agreement().id(MockIds.AGREEMENT_ID)
                .producer(new CompactOrganization().id(Tenant.PAGO_PA.getOrganizationId())
                        .name("PagoPA").kind(TenantKind.GSP))
                .consumer(new it.pagopa.interop.generated.openapi.clients.bff.model.Tenant()
                        .id(Tenant.COMUNE_DI_MILANO.getOrganizationId())
                        .selfcareId(Tenant.COMUNE_DI_MILANO.getSelfcareId())
                        .externalId(new ExternalId().origin("IPA").value("c_f205"))
                        .name("Comune di Milano").features(List.of())
                        .attributes(new TenantAttributes().certified(List.of()).declared(List.of()).verified(List.of()))
                        .createdAt("2026-10-01T10:00:00Z"))
                .state(AgreementState.ACTIVE).verifiedAttributes(List.of()).certifiedAttributes(List.of())
                .certifiedDiscreteAttributes(List.of()).declaredAttributes(List.of())
                .suspendedByConsumer(false).suspendedByProducer(false).suspendedByPlatform(false)
                .isContractPresent(false).consumerDocuments(List.of()).createdAt("2026-10-02T10:00:00Z")
                .updatedAt("2026-12-01T11:00:00Z").isDocumentReady(false);

        assertThat((JsonNode) JSON.valueToTree(new AgreementMock()))
                .isEqualTo(JSON.valueToTree(expected));
    }

    @Test
    void bothDescriptorPayloadsStartInDraftWithoutLifecycleData() {
        for (Object descriptor : List.of(new CompactDescriptorMock(), new CatalogEServiceDescriptorMock())) {
            JsonNode json = JSON.valueToTree(descriptor);
            assertThat(json.path("id").asText()).isEqualTo(MockIds.DESCRIPTOR_V1_ID.toString());
            assertThat(json.path("version").asText()).isEqualTo("1");
            assertThat(json.path("state").asText()).isEqualTo("DRAFT");
            assertThat(json.path("audience").get(0).asText()).isEqualTo(MockDefaults.AUDIENCE);
            for (String lifecycleField : List.of("publishedAt", "deprecatedAt", "archivableOn", "archivingSchedule")) {
                assertThat(json.hasNonNull(lifecycleField)).as(lifecycleField).isFalse();
            }
        }
    }

    @Test
    void inheritedSettersCanOverrideDefaultsWithoutInferringLifecycleData() {
        UUID customId = UUID.fromString("19941000-0000-4000-8000-000000000099");
        var agreement = new AgreementMock().id(customId);
        assertThat(agreement.getId()).isEqualTo(customId);
        assertThat(new AgreementMock().getId()).isEqualTo(MockIds.AGREEMENT_ID);

        var compact = new CompactDescriptorMock().id(MockIds.DESCRIPTOR_V2_ID).version("2")
                .state(EServiceDescriptorState.PUBLISHED);
        var catalog = new CatalogEServiceDescriptorMock().id(MockIds.DESCRIPTOR_V2_ID).version("2")
                .state(EServiceDescriptorState.PUBLISHED);
        assertThat(compact.getState()).isEqualTo(EServiceDescriptorState.PUBLISHED);
        assertThat(catalog.getState()).isEqualTo(EServiceDescriptorState.PUBLISHED);
        JsonNode json = JSON.valueToTree(catalog);
        assertThat(json.hasNonNull("publishedAt")).isFalse();
        assertThat(json.hasNonNull("archivingSchedule")).isFalse();
        assertThat(new CatalogEServiceDescriptorMock().getState()).isEqualTo(EServiceDescriptorState.DRAFT);
    }

    @Test
    void mutableNestedObjectsAndListsAreIndependentBetweenInstances() {
        var first = new AgreementMock();
        var second = new AgreementMock();
        assertThat(first.getProducer()).isNotSameAs(second.getProducer());
        assertThat(first.getConsumer()).isNotSameAs(second.getConsumer());
        assertThat(first.getConsumer().getAttributes()).isNotSameAs(second.getConsumer().getAttributes());
        assertThat(first.getVerifiedAttributes()).isNotSameAs(second.getVerifiedAttributes());
        first.getProducer().name("Different producer");
        first.getConsumer().name("Different consumer");
        assertThat(second.getProducer().getName()).isEqualTo("PagoPA");
        assertThat(second.getConsumer().getName()).isEqualTo("Comune di Milano");

        var firstDescriptor = new CatalogEServiceDescriptorMock();
        var secondDescriptor = new CatalogEServiceDescriptorMock();
        firstDescriptor.getDocs().add(new EServiceDocMock());
        firstDescriptor.getAudience().add("urn:mock:another-audience");
        assertThat(secondDescriptor.getDocs()).isEmpty();
        assertThat(secondDescriptor.getAudience()).containsExactly(MockDefaults.AUDIENCE);
        assertThat(firstDescriptor.getAttributes()).isNotSameAs(secondDescriptor.getAttributes());
    }

    @Test
    void everyPayloadSerializesExactlyAsItsDeclaredGeneratedDto() throws Exception {
        for (Object payload : List.of(new AgreementMock(), new AgreementsEServiceMock(), new ArchivingScheduleMock(),
                new CatalogDescriptorEServiceMock(), new CatalogEServiceDescriptorMock(), new CompactAgreementMock(),
                new CompactDescriptorMock(), new CompactOrganizationMock(), new EServiceDocMock(), new TenantMock())) {
            Class<?> declaredType = payload.getClass().getSuperclass();
            assertThat(declaredType.getPackageName())
                    .isEqualTo("it.pagopa.interop.generated.openapi.clients.bff.model");
            assertThat(JSON.readTree(JSON.writeValueAsBytes(payload))).as(payload.getClass().getSimpleName())
                    .isEqualTo(JSON.readTree(JSON.writerFor(declaredType).writeValueAsBytes(payload)));
        }
    }
}
