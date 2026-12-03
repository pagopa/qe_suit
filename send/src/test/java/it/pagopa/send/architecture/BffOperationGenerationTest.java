package it.pagopa.send.architecture;

import it.pagopa.send.generated.openapi.clients.bff.api.BffOperation;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class BffOperationGenerationTest {
    @Test void containsUniqueOperationsAndPreservesCorsMetadata() {
        var metadata = Arrays.stream(BffOperation.values()).map(BffOperation::metadata).toList();
        assertFalse(metadata.isEmpty());
        assertEquals(metadata.size(), metadata.stream().map(m -> m.operationId()).distinct().count());
        assertTrue(metadata.stream().allMatch(m -> m.path().startsWith("/")));
        assertTrue(metadata.stream().anyMatch(m -> m.method().equals("OPTIONS")));
        assertTrue(metadata.stream().filter(m -> !m.method().equals("OPTIONS"))
                .allMatch(m -> !m.responses().isEmpty()));
    }
}
