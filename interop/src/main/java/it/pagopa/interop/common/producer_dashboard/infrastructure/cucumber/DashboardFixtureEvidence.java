package it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber;

import it.pagopa.interop.common.producer_dashboard.domain.TimeWindow;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.time.Instant;

/** Scenario-local evidence from setup operations, never from dashboard responses. */
public class DashboardFixtureEvidence {
    private final Map<UUID, TimeWindow> submissions = new HashMap<>();
    private final Map<UUID, Instant> upgrades = new HashMap<>();
    private final Map<UUID, TimeWindow> initialPurposeVersionCreations = new HashMap<>();

    public void submitted(UUID agreement, TimeWindow window) { submissions.put(agreement, window); }
    public TimeWindow submission(UUID agreement) {
        return java.util.Objects.requireNonNull(submissions.get(agreement), "Missing submission evidence for " + agreement);
    }
    public void initialPurposeVersionCreated(UUID purpose, TimeWindow window) {
        initialPurposeVersionCreations.putIfAbsent(purpose, window);
    }
    public TimeWindow initialPurposeVersionCreation(UUID purpose) {
        return java.util.Objects.requireNonNull(initialPurposeVersionCreations.get(purpose), "Missing initial purpose version creation evidence for " + purpose);
    }
    public void upgraded(UUID agreement, Instant time) { upgrades.put(agreement, time); }
    public Instant upgrade(UUID agreement) {
        return java.util.Objects.requireNonNull(upgrades.get(agreement), "Missing upgrade evidence for " + agreement);
    }
}
