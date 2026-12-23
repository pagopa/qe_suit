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
    public record Decision(Action action, String ruleId, MockConfiguration.Response response, int responseIndex) {
        public Decision(Action action, String ruleId, MockConfiguration.Response response) {
            this(action, ruleId, response, 0);
        }
    }
    public record Entry(String outcome, String method, String ruleId, String detail) {}

    private final MockConfiguration configuration;
    private final Map<MockConfiguration.Request, MockConfiguration.Rule> rules = new HashMap<>();
    private final Set<MockConfiguration.Request> allowed;
    private final List<MockConfiguration.Scope> interceptionScopes;
    private final List<Entry> journal = new ArrayList<>();
    private final Set<String> delivered = new HashSet<>();
    private final Map<String, Integer> deliveredStages = new HashMap<>();
    private final Map<String, Long> matchedRequests = new HashMap<>();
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
            if (rule != null) {
                matchedRequests.merge(rule.id(), 1L, Long::sum);
                int next = Math.min(deliveredStages.getOrDefault(rule.id(), 0), rule.responseCount() - 1);
                return new Decision(Action.MOCK, rule.id(), rule.responseAt(next), next);
            }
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
            detail += "; actual query=" + diagnosticQuery(request.query());
            if (!candidates.isEmpty()) {
                detail += "; expected=" + rules.values().stream()
                        .filter(r -> candidates.contains(r.id()))
                        .sorted(java.util.Comparator.comparing(MockConfiguration.Rule::id))
                        .map(r -> r.id() + ":" + r.request().method() + " " + diagnosticQuery(r.request().query()))
                        .toList();
            }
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
                // Concurrent requests selected before delivery share the current stage;
                // a late ACK for that stage must not skip the next response.
                int deliveredCount = deliveredStages.getOrDefault(decision.ruleId(), 0);
                if (deliveredCount == decision.responseIndex()) {
                    deliveredStages.put(decision.ruleId(), deliveredCount + 1);
                }
                record(new Entry(decision.response().networkError() ? "MOCKED_NETWORK_ERROR" : "MOCKED",
                        safeMethod(method), decision.ruleId(), ""));
            }
            case ALLOW -> record(new Entry("ALLOWED", safeMethod(method), null, "explicit allow rule"));
            default -> { }
        }
    }

    /** Diagnostic only: a request outside all rules was already gone at continueRequest. */
    public synchronized void outOfScopeGone(String method) {
        record(new Entry("OUT_OF_SCOPE_GONE", safeMethod(method), null, "BiDi no such request"));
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

    /** Allowlist diagnostic fields; never include arbitrary query names or values. */
    private static Map<String, Object> diagnosticQuery(Map<String, List<String>> query) {
        Map<String, Object> safe = new java.util.TreeMap<>();
        Set<String> allowedKeys = Set.of("offset", "limit", "sortBy", "states", "includeArchived",
                "q", "keyword", "eservicesIds", "producersIds", "consumersIds", "delegationIds",
                "consumerIds", "producerIds", "attributeIds", "eserviceId", "descriptorId");
        query.forEach((key, values) -> {
            if (!allowedKeys.contains(key)) return;
            safe.put(key, values.stream().map(value -> {
                boolean show = switch (key) {
                    case "offset", "limit" -> value.matches("[0-9]{1,7}");
                    case "sortBy" -> Set.of("PERCENTAGE_ASC", "PERCENTAGE_DESC", "DATE_ASC", "DATE_DESC",
                            "NAME_ASC", "NAME_DESC", "CREATED_AT_ASC", "CREATED_AT_DESC").contains(value);
                    case "states" -> Set.of("ACTIVE", "ARCHIVED", "PENDING", "SUSPENDED", "REJECTED", "DRAFT",
                            "WAITING_FOR_APPROVAL", "PUBLISHED", "DEPRECATED", "ARCHIVING").contains(value);
                    case "includeArchived" -> Set.of("true", "false").contains(value);
                    default -> false;
                };
                return show ? value : "<redacted>";
            }).toList());
        });
        long otherKeys = query.keySet().stream().filter(key -> !allowedKeys.contains(key)).count();
        if (otherKeys > 0) safe.put("otherKeys", otherKeys);
        return safe;
    }

    private static String safeMethod(String method) {
        return method != null && method.matches("[A-Z]{1,16}") ? method : "UNKNOWN";
    }

    public synchronized List<Entry> journal() { return List.copyOf(journal); }

    /** Counts matched requests at interception time, independently of the bounded journal. */
    public synchronized long requestCount(String ruleId) {
        if (configuration.mocks().stream().noneMatch(rule -> rule.id().equals(ruleId))) {
            throw new IllegalArgumentException("Unknown mock id: " + ruleId);
        }
        return matchedRequests.getOrDefault(ruleId, 0L);
    }

    public synchronized String report() {
        var counts = new java.util.TreeMap<String, Integer>();
        journal.forEach(e -> counts.merge(e.outcome(), 1, Integer::sum));
        return "Mocking results " + counts + "; omitted entries=" + droppedEntries + "; violations=" + violations;
    }

    public synchronized void verify() {
        var missing = new StringJoiner(", ");
        configuration.mocks().stream().filter(MockConfiguration.Rule::required)
                .filter(r -> !delivered.contains(r.id())
                        || deliveredStages.getOrDefault(r.id(), 0) < r.responseCount())
                .forEach(r -> missing.add(r.id() + (r.responseCount() == 1 ? "" : " (delivered "
                        + deliveredStages.getOrDefault(r.id(), 0) + "/" + r.responseCount() + ")")));
        if (violations > 0 || missing.length() > 0) {
            var firstViolations = journal.stream().filter(e -> e.outcome().equals("UNEXPECTED") || e.outcome().equals("FORBIDDEN")
                            || e.outcome().equals("TRANSPORT_ERROR"))
                    .limit(10).toList();
            throw new AssertionError(report() + "; missing required mocks=[" + missing + "]; first violations=" + firstViolations);
        }
    }
}
