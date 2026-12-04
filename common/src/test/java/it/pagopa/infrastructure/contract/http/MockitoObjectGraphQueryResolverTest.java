package it.pagopa.infrastructure.contract.http;

import it.pagopa.infrastructure.objectgraph.ObjectGraphQuery;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class MockitoObjectGraphQueryResolverTest {
    private final MockitoObjectGraphQueryResolver resolver = new MockitoObjectGraphQueryResolver();

    @Test
    void resolvesSimpleGetterNavigation() {
        ObjectGraphQuery query = resolver.resolve(Payload.class, Payload::getName);
        assertEquals(ObjectGraphQuery.root().property(method(Payload.class, "getName")), query);
    }

    @Test
    void resolvesNestedListNavigationWithDifferentIndices() {
        ObjectGraphQuery first = resolver.resolve(Payload.class, p -> p.getContacts().get(0).getEmail());
        ObjectGraphQuery second = resolver.resolve(Payload.class, p -> p.getContacts().get(2).getEmail());
        assertNotEquals(first, second);
    }

    @Test
    void resolvesWrapperAndValueTypeGettersAsTerminalProperties() {
        assertEquals(ObjectGraphQuery.root().property(method(ValuePayload.class, "getFlag")),
                resolver.resolve(ValuePayload.class, ValuePayload::getFlag));
        assertEquals(ObjectGraphQuery.root().property(method(ValuePayload.class, "getId")),
                resolver.resolve(ValuePayload.class, ValuePayload::getId));
        assertEquals(ObjectGraphQuery.root().property(method(ValuePayload.class, "getCreatedAt")),
                resolver.resolve(ValuePayload.class, ValuePayload::getCreatedAt));
    }

    @Test
    void resolvesValueTypeListElementsAsTerminal() {
        ObjectGraphQuery query = resolver.resolve(ValuePayload.class, p -> p.getIds().get(0));
        assertEquals(ObjectGraphQuery.root().property(method(ValuePayload.class, "getIds")).index(0), query);
    }

    @Test
    void resolvesElementPropertyOfTypedListRoot() {
        ObjectGraphQuery query = resolver.resolve(Contacts.class, contacts -> contacts.get(1).getEmail());
        assertEquals(ObjectGraphQuery.root().index(1).property(method(Contact.class, "getEmail")), query);
    }

    @Test
    void resolvesUntypedListRootElementAsTerminal() {
        @SuppressWarnings("unchecked")
        Class<List<Contact>> rawList = (Class<List<Contact>>) (Class<?>) java.util.ArrayList.class;
        ObjectGraphQuery query = resolver.resolve(rawList, contacts -> contacts.get(0));
        assertEquals(ObjectGraphQuery.root().index(0), query);
    }

    @Test
    void resolvesMapKeyAndNestedListNavigation() {
        ObjectGraphQuery query = resolver.resolve(
                PayloadWithMap.class,
                p -> p.getAnswers().get("purpose").get(0)
        );
        assertEquals(
                ObjectGraphQuery.root()
                        .property(method(PayloadWithMap.class, "getAnswers"))
                        .key("purpose")
                        .index(0),
                query
        );
    }

    @Test
    void resolvesKeyOfMapRootAsTerminal() {
        @SuppressWarnings("unchecked")
        Class<Map<String, Object>> parameters = (Class<Map<String, Object>>) (Class<?>) java.util.LinkedHashMap.class;
        ObjectGraphQuery query = resolver.resolve(parameters, params -> params.get("iun"));
        assertEquals(ObjectGraphQuery.root().key("iun"), query);
    }

    @Test
    void mapKeyNavigationRequiresStringKeys() {
        ContractHttpException exception = assertThrows(
                ContractHttpException.class,
                () -> resolver.resolve(PayloadWithMap.class, p -> p.getAnswers().get(1))
        );
        assertEquals("Map key navigation requires a string key", exception.getMessage());
    }

    @Test
    void arbitraryMethodFailsFast() {
        assertThrows(ContractHttpException.class, () -> resolver.resolve(Payload.class, Payload::computeValue));
    }

    @Test
    void sequentialResolutionsAreIndependent() {
        ObjectGraphQuery first = resolver.resolve(Payload.class, p -> p.getContacts().get(0).getEmail());
        ObjectGraphQuery second = resolver.resolve(Payload.class, Payload::getName);
        assertNotEquals(first, second);
    }

    @Test
    void concurrentResolutionsDoNotShareState() throws Exception {
        var executor = Executors.newFixedThreadPool(4);
        try {
            Callable<ObjectGraphQuery> first = () -> resolver.resolve(Payload.class, p -> p.getContacts().get(0).getEmail());
            Callable<ObjectGraphQuery> second = () -> resolver.resolve(Payload.class, p -> p.getContacts().get(1).getEmail());
            Future<ObjectGraphQuery> f1 = executor.submit(first);
            Future<ObjectGraphQuery> f2 = executor.submit(second);
            assertNotEquals(f1.get(), f2.get());
        } finally {
            executor.shutdownNow();
        }
    }

    private static java.lang.reflect.Method method(Class<?> type, String name) {
        try {
            return type.getMethod(name);
        } catch (Exception exception) {
            throw new AssertionError(exception);
        }
    }

    static class Payload {
        public String getName() {
            return "name";
        }

        public List<Contact> getContacts() {
            return List.of();
        }

        public String computeValue() {
            return "x";
        }
    }

    static class Contact {
        public String getEmail() {
            return "a@b";
        }
    }

    static class Contacts extends java.util.ArrayList<Contact> {
    }

    static class ValuePayload {
        public Boolean getFlag() {
            return true;
        }

        public java.util.UUID getId() {
            return null;
        }

        public java.time.OffsetDateTime getCreatedAt() {
            return null;
        }

        public List<java.util.UUID> getIds() {
            return List.of();
        }
    }

    static class PayloadWithMap {
        public Map<String, List<String>> getAnswers() {
            return Map.of();
        }
    }
}
