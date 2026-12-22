package it.frontend.e2e.framework.web.mocking.transport;

import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import it.frontend.e2e.framework.web.mocking.PathPattern;
import it.frontend.e2e.framework.web.mocking.MockConfiguration.ForbiddenRule;
import it.frontend.e2e.framework.web.mocking.MockConfiguration.Request;
import it.frontend.e2e.framework.web.mocking.MockConfiguration.Origin;
import it.frontend.e2e.framework.web.mocking.MockConfiguration.Scope;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BiDiInterceptParametersTest {
    @Test void interceptsEachUniqueLiteralPathWithoutRestrictingMethodOrQuery() {
        var first = Origin.parse("https://bff.example.test");
        var second = Origin.parse("http://localhost:8080");
        var third = Origin.parse("http://localhost:8081");
        var parameters = BiDiNetworkMocking.interceptParameters(List.of(
                new Scope(first, "GET", "/api/items"), new Scope(first, "POST", "/api/items"),
                new Scope(first, "POST", "/other/action"),
                new Scope(second, "GET", "/api/items"), new Scope(third, "GET", "/api/items")));
        assertEquals(List.of("beforeRequestSent"), parameters.toMap().get("phases"));
        var patterns = (List<?>) parameters.toMap().get("urlPatterns");
        assertEquals(4, patterns.size());
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "https",
                "hostname", "bff.example.test", "port", "443", "pathname", "/api/items")));
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "https",
                "hostname", "bff.example.test", "port", "443", "pathname", "/other/action")));
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "http",
                "hostname", "localhost", "port", "8080", "pathname", "/api/items")));
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "http",
                "hostname", "localhost", "port", "8081", "pathname", "/api/items")));
    }

    @Test void fallsBackToOriginForTemplatesWithoutWideningOtherOrigins() {
        var dynamic = Origin.parse("https://bff.example.test");
        var literal = Origin.parse("https://other.example.test");
        var parameters = BiDiNetworkMocking.interceptParameters(List.of(
                new Scope(dynamic, "GET", PathPattern.template("/api/items/{id}", Map.of())),
                new Scope(dynamic, "GET", "/api/session"),
                new Scope(literal, "GET", "/catalog/featured")));
        var patterns = (List<?>) parameters.toMap().get("urlPatterns");
        assertEquals(2, patterns.size());
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "https",
                "hostname", "bff.example.test", "port", "443")));
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "https",
                "hostname", "other.example.test", "port", "443", "pathname", "/catalog/featured")));
    }

    @Test void fallsBackForEncodedPathsAndFiniteTemplatesRatherThanLeakingGuardedTraffic() {
        var encoded = Origin.parse("https://encoded.example.test");
        var finite = Origin.parse("https://finite.example.test");
        var parameters = BiDiNetworkMocking.interceptParameters(List.of(
                new Scope(encoded, "GET", "/api/items/a%20b"),
                new Scope(finite, "GET", PathPattern.template("/api/items/{id}", Map.of("id", List.of("one", "two"))))));
        var patterns = (List<?>) parameters.toMap().get("urlPatterns");
        assertEquals(2, patterns.size());
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "https",
                "hostname", "encoded.example.test", "port", "443")));
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "https",
                "hostname", "finite.example.test", "port", "443")));
    }

    @Test void interceptsPathsOfForbiddenAndPassThroughOnlyRules() {
        var denied = Origin.parse("https://denied.example.test");
        var allowed = Origin.parse("https://allowed.example.test:8443");
        var configuration = new MockConfiguration(List.of(),
                List.of(new Request("GET", allowed, "/session", Map.of())), List.of(), Map.of(),
                List.of(new ForbiddenRule("no-delete", new Request("DELETE", denied, "/item", Map.of()))));
        var parameters = BiDiNetworkMocking.interceptParameters(configuration.interceptionScopes());
        var patterns = (List<?>) parameters.toMap().get("urlPatterns");
        assertEquals(2, patterns.size());
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "https", "hostname", "denied.example.test", "port", "443", "pathname", "/item")));
        assertTrue(patterns.contains(Map.of("type", "pattern", "protocol", "https", "hostname", "allowed.example.test", "port", "8443", "pathname", "/session")));
    }

    @Test void refusesAnEmptyScopeRatherThanInterceptingTheWholeSession() {
        assertThrows(IllegalArgumentException.class, () -> BiDiNetworkMocking.interceptParameters(List.of()));
    }
}
