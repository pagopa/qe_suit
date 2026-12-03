package it.frontend.e2e.framework.web.mocking.transport;

import it.frontend.e2e.framework.web.mocking.MockConfiguration.Origin;
import it.frontend.e2e.framework.web.mocking.MockConfiguration.Scope;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BiDiInterceptParametersTest {
    @Test void interceptsEachUniqueOriginWithoutRestrictingPathMethodOrQuery() {
        var first = Origin.parse("https://bff.example.test");
        var second = Origin.parse("http://localhost:8080");
        var third = Origin.parse("http://localhost:8081");
        var parameters = BiDiNetworkMocking.interceptParameters(List.of(
                new Scope(first, "/api/"), new Scope(first, "/other/"),
                new Scope(second, "/api/"), new Scope(third, "/api/")));
        assertEquals(List.of("beforeRequestSent"), parameters.toMap().get("phases"));
        var patterns = (List<?>) parameters.toMap().get("urlPatterns");
        assertEquals(3, patterns.size());
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "https",
                "hostname", "bff.example.test", "port", "443")));
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "http",
                "hostname", "localhost", "port", "8080")));
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "http",
                "hostname", "localhost", "port", "8081")));
    }

    @Test void refusesAnEmptyScopeRatherThanInterceptingTheWholeSession() {
        assertThrows(IllegalArgumentException.class, () -> BiDiNetworkMocking.interceptParameters(List.of()));
    }
}
