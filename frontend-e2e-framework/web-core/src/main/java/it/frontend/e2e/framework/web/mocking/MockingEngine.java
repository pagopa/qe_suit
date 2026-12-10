package it.frontend.e2e.framework.web.mocking;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/** Session-local rule state. No Selenium, Spring or runner dependencies. */
public final class MockingEngine {
    public enum Action { MOCK, ALLOW, OUT_OF_SCOPE, BLOCK }
    public record Decision(Action action, String ruleId, MockConfiguration.Response response) {}
    public record Entry(String outcome, String method, String ruleId, String detail) {}

    private final MockConfiguration configuration;
    private final Map<MockConfiguration.Request, MockConfiguration.Rule> rules = new HashMap<>();
    private final Set<MockConfiguration.Request> allowed;
    private final List<MockConfiguration.Scope> interceptionScopes;
    private final List<Entry> journal = new ArrayList<>();
    private final Set<String> delivered = new HashSet<>();
    private int violations;
    private int droppedEntries;

    public MockingEngine(MockConfiguration configuration) {
        this.configuration = configuration;
        configuration.mocks().forEach(rule -> rules.put(rule.request(), rule));
        allowed = Set.copyOf(configuration.allow());
        interceptionScopes = configuration.interceptionScopes();
    }

    public synchronized Decision decide(String method, String url) {
        URI uri;
        String detail = "malformed HTTP request";
        try {
            uri = URI.create(url);
            if (!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())) {
                return new Decision(Action.OUT_OF_SCOPE, null, null);
            }
            var origin = MockConfiguration.Origin.from(uri);
            String path = uri.getRawPath();
            if (path == null || path.isEmpty()) path = "/";
            final String requestPath = path;
            if (interceptionScopes.stream().noneMatch(s -> s.contains(method, origin, requestPath))) {
                return new Decision(Action.OUT_OF_SCOPE, null, null);
            }
            var request = MockConfiguration.Request.from(method, uri);
            var forbidden = configuration.forbidden().stream().filter(r -> r.matches(request)).findFirst().orElse(null);
            if (forbidden != null) {
                violations++;
                record(new Entry("FORBIDDEN", safeMethod(method), forbidden.id(), "mustNotBeCalled violated"));
                return new Decision(Action.BLOCK, forbidden.id(), null);
            }
            var rule = rules.values().stream().filter(r -> r.request().matches(request)).findFirst().orElse(null);
            if (rule != null) return new Decision(Action.MOCK, rule.id(), rule.response());
            if (allowed.stream().anyMatch(r -> r.matches(request))) return new Decision(Action.ALLOW, null, null);
            // Negative and pass-through rules do not implicitly guard unrelated IDs/queries.
            if (configuration.scope().stream().noneMatch(s -> s.contains(method, origin, requestPath))) {
                return new Decision(Action.OUT_OF_SCOPE, null, null);
            }
            List<String> candidates = rules.values().stream()
                    .filter(r -> r.request().origin().equals(request.origin()) && r.request().pathPattern().matches(request.path()))
                    .map(MockConfiguration.Rule::id).sorted().toList();
            detail = candidates.isEmpty() ? "no rule for requested endpoint in configured scope"
                    : "method or query mismatch; candidate mock IDs=" + candidates;
        } catch (IllegalArgumentException ex) {
            // Fail closed on malformed HTTP requests; never log raw URL or exception content.
        }
        violations++;
        record(new Entry("UNEXPECTED", safeMethod(method), null, detail));
        return new Decision(Action.BLOCK, null, null);
    }

    /** Entire response replacement is atomic; in-flight requests retain their selected response. */
    public synchronized void onRefresh() {
        rules.replaceAll((request, rule) -> configuration.onRefresh().containsKey(rule.id())
                ? new MockConfiguration.Rule(rule.id(), request, configuration.onRefresh().get(rule.id()), rule.required())
                : rule);
    }

    /** Only count mocks actually accepted by the browser, not just selected by matching. */
    public synchronized void completed(String method, Decision decision) {
        switch (decision.action()) {
            case MOCK -> {
                delivered.add(decision.ruleId());
                record(new Entry(decision.response().networkError() ? "MOCKED_NETWORK_ERROR" : "MOCKED",
                        safeMethod(method), decision.ruleId(), ""));
            }
            case ALLOW -> record(new Entry("ALLOWED", safeMethod(method), null, "explicit allow rule"));
            default -> { }
        }
    }

    public synchronized void transportFailure(String method, String ruleId) {
        violations++;
        record(new Entry("TRANSPORT_ERROR", safeMethod(method), ruleId, "BiDi command failed or did not complete"));
    }

    private void record(Entry entry) {
        // Bounded diagnostics; quality-gate counts and required IDs are never truncated.
        if (journal.size() < 10_000) journal.add(entry);
        else droppedEntries++;
    }

    private static String safeMethod(String method) {
        return method != null && method.matches("[A-Z]{1,16}") ? method : "UNKNOWN";
    }

    public synchronized List<Entry> journal() { return List.copyOf(journal); }

    public synchronized String report() {
        var counts = new java.util.TreeMap<String, Integer>();
        journal.forEach(e -> counts.merge(e.outcome(), 1, Integer::sum));
        return "Mocking results " + counts + "; omitted entries=" + droppedEntries + "; violations=" + violations;
    }

    public synchronized void verify() {
        var missing = new StringJoiner(", ");
        configuration.mocks().stream().filter(MockConfiguration.Rule::required)
                .filter(r -> !delivered.contains(r.id())).forEach(r -> missing.add(r.id()));
        if (violations > 0 || missing.length() > 0) {
            var firstViolations = journal.stream().filter(e -> e.outcome().equals("UNEXPECTED") || e.outcome().equals("FORBIDDEN")
                            || e.outcome().equals("TRANSPORT_ERROR"))
                    .limit(10).toList();
            throw new AssertionError(report() + "; missing required mocks=[" + missing + "]; first violations=" + firstViolations);
        }
    }
}
