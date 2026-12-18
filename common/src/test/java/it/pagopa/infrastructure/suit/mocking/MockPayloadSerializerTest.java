package it.pagopa.infrastructure.suit.mocking;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static it.pagopa.infrastructure.suit.mocking.OperationMetadata.PayloadType;
import static org.junit.jupiter.api.Assertions.*;

class MockPayloadSerializerTest {
    private final MockPayloadSerializer serializer = new MockPayloadSerializer();
    private final ObjectMapper json = new ObjectMapper();

    @Test void rejectsAnExtraGetterOnTheRootDto() {
        assertRejected(PayloadType.json(Tenant.class), new InvalidTenant());
    }

    @Test void rejectsAnExtraGetterOnANestedDtoEvenWhenTheRootHasTheExactDeclaredType() {
        var agreement = new Agreement(new InvalidTenant(), List.of(), Map.of());
        assertRejected(PayloadType.json(Agreement.class), agreement);
    }

    @Test void rejectsExtraPropertiesInsideNestedTypedListsAndMaps() {
        assertRejected(PayloadType.json(Agreement.class),
                new Agreement(new Tenant(), List.of(new InvalidTenant()), Map.of()));
        assertRejected(PayloadType.json(Agreement.class),
                new Agreement(new Tenant(), List.of(), Map.of("consumer", List.of(new InvalidTenant()))));
    }

    @Test void rejectsExtraPropertiesInsideTopLevelTypedCollectionsOfDtos() {
        var item = new Agreement(new InvalidTenant(), List.of(), Map.of());
        var type = PayloadType.json(Agreement.class);
        assertRejected(PayloadType.array(type), List.of(item));
        assertRejected(PayloadType.map(PayloadType.array(type)), Map.of("items", List.of(item)));
    }

    @Test void acceptsReusableSubclassesWithoutChangingTheirSerializedValues() throws Exception {
        var tenant = new TenantMock();
        var agreement = new AgreementMock(tenant, List.of(tenant), Map.of("consumer", List.of(tenant)));
        var actual = json.readTree(serializer.serialize(PayloadType.json(Agreement.class), agreement));
        assertEquals(json.valueToTree(agreement), actual);
        assertEquals("custom name", actual.path("consumer").path("name").asText());
        assertFalse(actual.path("consumer").has("ignored"));
    }

    @Test void acceptsLegitimatePolymorphicDtosAndValidatesTheirNestedProperties() throws Exception {
        var valid = new ServiceResponse(new Published(new TenantMock()));
        var actual = json.readTree(serializer.serialize(PayloadType.json(ServiceResponse.class), valid));
        assertEquals(json.valueToTree(valid), actual);
        assertEquals("published", actual.path("service").path("kind").asText());
        assertRejected(PayloadType.json(ServiceResponse.class), new ServiceResponse(new Published(new InvalidTenant())));
    }

    @Test void rejectsUndeclaredPropertiesOnASubclassOfARegisteredPolymorphicType() {
        assertRejected(PayloadType.json(Service.class), new InvalidPublished());
        assertRejected(PayloadType.json(ServiceResponse.class), new ServiceResponse(new InvalidPublished()));
    }

    @Test void acceptsSubtypesDeclaredOnThePropertyRatherThanTheBaseClass() throws Exception {
        var valid = new PropertyPolymorphism(List.of(new Choice()));
        var actual = json.readTree(serializer.serialize(PayloadType.json(PropertyPolymorphism.class), valid));
        assertEquals(json.valueToTree(valid), actual);
        assertEquals("choice", actual.path("choices").get(0).path("kind").asText());
        assertRejected(PayloadType.json(PropertyPolymorphism.class), new PropertyPolymorphism(List.of(new InvalidChoice())));
    }

    private void assertRejected(PayloadType type, Object value) {
        var failure = assertThrows(IllegalArgumentException.class, () -> serializer.serialize(type, value));
        assertTrue(failure.getMessage().contains("Payload serialization differs from the declared DTO type"), failure::getMessage);
    }

    public static class Tenant {
        public String getName() { return "default name"; }
    }

    public static class TenantMock extends Tenant {
        @Override public String getName() { return "custom name"; }
        @JsonIgnore public String getIgnored() { return "not on the wire"; }
    }

    public static class InvalidTenant extends Tenant {
        public String getUnexpected() { return "not in the contract"; }
    }

    public static class Agreement {
        private final Tenant consumer;
        private final List<Tenant> tenants;
        private final Map<String, List<Tenant>> groups;

        public Agreement(Tenant consumer, List<Tenant> tenants, Map<String, List<Tenant>> groups) {
            this.consumer = consumer;
            this.tenants = tenants;
            this.groups = groups;
        }
        public Tenant getConsumer() { return consumer; }
        public List<Tenant> getTenants() { return tenants; }
        public Map<String, List<Tenant>> getGroups() { return groups; }
    }

    public static class AgreementMock extends Agreement {
        public AgreementMock(Tenant consumer, List<Tenant> tenants, Map<String, List<Tenant>> groups) {
            super(consumer, tenants, groups);
        }
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
    @JsonSubTypes(@JsonSubTypes.Type(value = Published.class, name = "published"))
    public abstract static class Service { }

    public static class Published extends Service {
        private final Tenant tenant;
        public Published(Tenant tenant) { this.tenant = tenant; }
        public Tenant getTenant() { return tenant; }
    }

    public static class InvalidPublished extends Published {
        public InvalidPublished() { super(new Tenant()); }
        public String getUnexpected() { return "not in the contract"; }
    }

    public record ServiceResponse(Service service) { }

    public interface BaseChoice { }
    public static class Choice implements BaseChoice {
        public String getValue() { return "declared value"; }
    }
    public static class InvalidChoice extends Choice {
        public String getUnexpected() { return "not in the contract"; }
    }
    public record PropertyPolymorphism(
            @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
            @JsonSubTypes(@JsonSubTypes.Type(value = Choice.class, name = "choice"))
            List<BaseChoice> choices) { }
}
