package it.frontend.e2e.framework.web.mocking.transport;

import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import it.frontend.e2e.framework.web.mocking.MockingEngine;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.bidi.BiDiException;
import org.openqa.selenium.bidi.HasBiDi;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.bidi.network.AddInterceptParameters;
import org.openqa.selenium.bidi.network.BeforeRequestSent;
import org.openqa.selenium.bidi.network.BytesValue;
import org.openqa.selenium.bidi.network.CacheBehavior;
import org.openqa.selenium.bidi.network.ContinueRequestParameters;
import org.openqa.selenium.bidi.network.Header;
import org.openqa.selenium.bidi.network.InterceptPhase;
import org.openqa.selenium.bidi.network.ProvideResponseParameters;
import org.openqa.selenium.bidi.network.UrlPattern;
import org.openqa.selenium.json.Json;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/** One network-interception owner per WebDriver session. */
public final class BiDiNetworkMocking {
    private static final Logger LOG = LoggerFactory.getLogger(BiDiNetworkMocking.class);
    // BiDi pathname is a literal URL component, not a path-template matcher. Restrict
    // native filters to unambiguous ASCII paths; fall back to origin for other shapes.
    private static final Pattern EXACT_BIDI_PATH = Pattern.compile("/[A-Za-z0-9._~/-]*");
    private static final String NO_SUCH_REQUEST = "no such request";
    private static final String UNCLASSIFIED_ERROR = "unclassified";
    private final MockingEngine engine;
    private final Network network;
    private final ScheduledThreadPoolExecutor delayed = new ScheduledThreadPoolExecutor(2, runnable -> {
        Thread thread = new Thread(runnable, "web-api-mock-worker");
        thread.setDaemon(true);
        return thread;
    });
    private final Object lifecycle = new Object();
    private volatile String interceptId;
    private volatile boolean closing;
    private boolean auditClosed; // guarded by lifecycle
    private int activeCommands;
    private volatile boolean cleanupFailed;

    public BiDiNetworkMocking(WebDriver driver, MockConfiguration config) {
        this(config, requireNetwork(driver));
    }

    private static Network requireNetwork(WebDriver driver) {
        if (!(driver instanceof HasBiDi bidi) || bidi.maybeGetBiDi().isEmpty()) {
            throw new IllegalStateException("API mocking requires an active WebDriver BiDi session");
        }
        return new Network(driver);
    }

    // Package-private transport seam for deterministic lifecycle tests.
    BiDiNetworkMocking(MockConfiguration config, Network network) {
        this.engine = new MockingEngine(config);
        this.network = java.util.Objects.requireNonNull(network);
        delayed.setRemoveOnCancelPolicy(true);
        delayed.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
        try {
            // Fail at initialization if the browser lacks network interception or cache control.
            network.setCacheBehavior(CacheBehavior.BYPASS);
            network.onBeforeRequestSent(this::onRequest);
            // Intercept candidate routes for every rule, including prohibition-only and
            // pass-through-only scenarios. The engine is still authoritative for matching.
            interceptId = network.addIntercept(interceptParameters(config.interceptionScopes()));
            if (interceptId == null || interceptId.isBlank()) {
                throw new IllegalStateException("Browser did not register the network intercept");
            }
        } catch (RuntimeException | Error failure) {
            delayed.shutdownNow();
            // SeleniumApiAdapter owns and quits the newly created browser on startup failure.
            throw failure;
        }
    }

    static AddInterceptParameters interceptParameters(List<MockConfiguration.Scope> scopes) {
        if (scopes.isEmpty()) throw new IllegalArgumentException("An interception scope is required");
        var parameters = new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT);
        Map<MockConfiguration.Origin, Set<String>> pathsByOrigin = new LinkedHashMap<>();
        for (var scope : scopes) {
            pathsByOrigin.computeIfAbsent(scope.origin(), ignored -> new LinkedHashSet<>())
                    .add(scope.pathPattern().template());
        }
        pathsByOrigin.forEach((origin, paths) -> {
            if (paths.stream().allMatch(path -> EXACT_BIDI_PATH.matcher(path).matches())) {
                // Do not filter by query or method: the engine must still see mismatches
                // of a guarded operation and prevent accidental real-backend traffic.
                paths.forEach(path -> parameters.urlPattern(originPattern(origin).pathname(path)));
            } else {
                // A wildcard, finite path template or a nontrivial encoded path must not
                // become a literal BiDi filter. Keep all routes on this origin guarded.
                parameters.urlPattern(originPattern(origin));
            }
        });
        return parameters;
    }

    private static UrlPattern originPattern(MockConfiguration.Origin origin) {
        return new UrlPattern().protocol(origin.scheme())
                .hostname(origin.host()).port(Integer.toString(origin.port()));
    }

    public void onRefresh() { engine.onRefresh(); }

    public long requestCount(String ruleId) { return engine.requestCount(ruleId); }

    public boolean isClosing() { return closing; }

    /** Re-check the quality gate without closing the browser or resetting suite context twice. */
    public void verifyClosed() {
        engine.verify();
        if (cleanupFailed) throw new IllegalStateException("Previous mocked browser cleanup failed");
    }

    private boolean beginCommand() {
        synchronized (lifecycle) {
            if (closing) return false;
            activeCommands++;
            return true;
        }
    }

    private void endCommand() {
        synchronized (lifecycle) {
            activeCommands--;
            lifecycle.notifyAll();
        }
    }

    private void onRequest(BeforeRequestSent event) {
        var url = event.getRequest().getUrl();

        if (url.contains("/producers/dashboard/consumers?")) {
            LOG.info(
                    "[PAGING DEBUG] offset10={}, blocked={}, owned={}",
                    url.matches(".*[?&]offset=10(?:&.*)?$"),
                    event.isBlocked(),
                    interceptId != null
                            && event.getIntercepts().contains(interceptId)
            );
        }

        if (!event.isBlocked()) return;
        String ownIntercept = interceptId;
        if (ownIntercept != null && !event.getIntercepts().contains(ownIntercept)) return;
        // Auditing is independent of command admission. Keep classifying delivered events
        // while quit is in progress, even though no new protocol commands may be scheduled.
        // This lock also makes sealing the audit and the final verification ordered.
        synchronized (lifecycle) {
            if (auditClosed) return;
            var request = event.getRequest();
            String requestId = request.getRequestId();
            String method = request.getMethod();
            MockingEngine.Decision decision = null;
            try {
                decision = engine.decide(method, request.getUrl());
                if (decision.action() == MockingEngine.Action.MOCK && decision.ruleId() != null
                        && (decision.ruleId().equals("dashboard-metrics")
                        || decision.ruleId().equals("dashboard-consumers-preview")
                        || decision.ruleId().startsWith("monitoring-metrics-")
                        || decision.ruleId().startsWith("monitoring-saturation-"))) {
                    LOG.info("[MOCK POLLING] rule={} stage={}", decision.ruleId(), decision.responseIndex());
                }
                // Leave late requests suspended until quit destroys the intercept.
                // Never count an undelivered mock as a successful response.
                if (closing) return;
                var selected = decision;
                long delayMs = selected.action() == MockingEngine.Action.MOCK
                        ? selected.response().delayMs() : 0L;
                // Never send a synchronous protocol command from the event listener.
                schedule(() -> execute(requestId, method, selected), delayMs);
            } catch (RuntimeException | AssertionError failure) {
                recordTransportFailure(method, decision, failure, protocolError(failure));
                if (!closing) {
                    try {
                        schedule(() -> abortRequest(requestId), 0);
                    } catch (RuntimeException rejected) {
                        LOG.debug("Could not schedule failed request cleanup ({})", rejected.getClass().getSimpleName());
                    }
                }
            }
        }
    }

    private void schedule(Runnable command, long delayMs) {
        delayed.schedule(() -> {
            if (!beginCommand()) return;
            try { command.run(); }
            finally { endCommand(); }
        }, delayMs, TimeUnit.MILLISECONDS);
    }

    private void execute(String requestId, String method, MockingEngine.Decision decision) {
        try {
            switch (decision.action()) {
                case ALLOW, OUT_OF_SCOPE -> network.continueRequest(new ContinueRequestParameters(requestId));
                case BLOCK -> network.failRequest(requestId);
                case MOCK -> {
                    var response = decision.response();
                    if (response.networkError()) network.failRequest(requestId);
                    else {
                        var parameters = new ProvideResponseParameters(requestId).statusCode(response.status())
                                .headers(response.headers().entrySet().stream()
                                        .map(entry -> new Header(entry.getKey(), new BytesValue(
                                                BytesValue.Type.STRING, entry.getValue())))
                                        .toList());
                        // Always use BASE64 to preserve arbitrary file bytes and UTF-8 verbatim.
                        if (response.body().length > 0) {
                            parameters.body(new BytesValue(BytesValue.Type.BASE64,
                                    Base64.getEncoder().encodeToString(response.body())));
                        }
                        network.provideResponse(parameters);
                    }
                }
            }
            engine.completed(method, decision);
        } catch (RuntimeException | AssertionError failure) {
            String error = protocolError(failure);
            // Navigation can cancel an unrelated intercepted request before our worker
            // releases it. The protocol confirms it is no longer blocked. There is
            // nothing to continue or abort, and no controlled rule to satisfy.
            if (decision.action() == MockingEngine.Action.OUT_OF_SCOPE && NO_SUCH_REQUEST.equals(error)) {
                engine.outOfScopeGone(method);
                LOG.info("BiDi out-of-scope request no longer blocked (protocolError={})", error);
                return;
            }
            // Never ignore an error for MOCK/BLOCK/ALLOW, a timeout, or an unknown
            // protocol failure. A required mock still needs a successful browser ACK.
            recordTransportFailure(method, decision, failure, error);
            abortRequest(requestId);
        }
    }

    private void recordTransportFailure(String method, MockingEngine.Decision decision,
                                        Throwable failure, String protocolError) {
        String ruleId = decision == null ? null : decision.ruleId();
        engine.transportFailure(method, ruleId);
        // Protocol exceptions may contain credentials or request data. Log only allowlisted metadata.
        LOG.warn("BiDi request command failed (action={}, rule={}, protocolError={}, exception={})",
                decision == null ? "UNCLASSIFIED" : decision.action(), ruleId,
                protocolError, failure.getClass().getSimpleName());
    }

    /**
     * Selenium 4.44 wraps the JSON protocol error response in a WebDriverException
     * cause. Read its structured error field, not arbitrary message substrings.
     * Unknown shapes and codes fail closed; never log the raw response or message.
     */
    private static String protocolError(Throwable failure) {
        if (!(failure instanceof BiDiException)) return UNCLASSIFIED_ERROR;
        Throwable cause = failure;
        for (int depth = 0; cause != null && depth < 8; depth++, cause = cause.getCause()) {
            if (!(cause instanceof WebDriverException driverFailure)) continue;
            String raw = driverFailure.getRawMessage();
            if (raw == null || !raw.stripLeading().startsWith("{")) continue;
            try {
                Map<?, ?> response = new Json().toType(raw, Map.class);
                if (!"error".equals(response.get("type")) || !(response.get("id") instanceof Number)
                        || !(response.get("error") instanceof String code)) continue;
                return switch (code) {
                    case NO_SUCH_REQUEST, "invalid argument", "invalid session id", "no such frame",
                         "no such intercept", "unknown error", "unsupported operation" -> code;
                    default -> UNCLASSIFIED_ERROR;
                };
            } catch (RuntimeException malformed) {
                // The outer Selenium exception can append system/driver diagnostics.
                // Inspect the next cause for the original JSON instead.
            }
        }
        return UNCLASSIFIED_ERROR;
    }

    private void abortRequest(String requestId) {
        // Never retry a failed mock as real traffic. The browser may already have canceled it.
        try { network.failRequest(requestId); }
        catch (RuntimeException ignored) {
            LOG.debug("BiDi failed-request cleanup did not complete ({})", ignored.getClass().getSimpleName());
        }
    }

    /** Keep interception installed until the browser ends; removing it earlier could leak traffic. */
    public void closeSession(Runnable quitBrowser) {
        synchronized (lifecycle) {
            if (closing) return;
            closing = true;
        }
        delayed.shutdown();
        // Do not wait on pending artificial delays, but let in-flight commands finish. This
        // avoids a required mock being missed just because the browser rendered before the ACK.
        synchronized (lifecycle) {
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (activeCommands > 0) {
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0) {
                    engine.transportFailure("UNKNOWN", null);
                    delayed.shutdownNow();
                    break;
                }
                try { TimeUnit.NANOSECONDS.timedWait(lifecycle, remaining); }
                catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    engine.transportFailure("UNKNOWN", null);
                    delayed.shutdownNow();
                    break;
                }
            }
        }
        Throwable failure = null;
        try { quitBrowser.run(); }
        catch (RuntimeException | Error e) { cleanupFailed = true; failure = e; }
        finally {
            synchronized (lifecycle) {
                auditClosed = true;
            }
            delayed.shutdownNow();
        }
        // quit closes the BiDi connection and destroys its intercepts/listeners/cache state.
        // Network.close() alone does NOT remove intercepts in Selenium 4.44.0.
        LOG.info("{}", engine.report());
        engine.journal().stream().filter(entry -> entry.outcome().equals("UNEXPECTED") || entry.outcome().equals("FORBIDDEN")
                || entry.outcome().equals("TRANSPORT_ERROR")).limit(10).forEach(entry -> LOG.warn("API mock: {}", entry));
        if (LOG.isDebugEnabled()) engine.journal().forEach(entry -> LOG.debug("API mock: {}", entry));
        try { engine.verify(); }
        catch (AssertionError verification) {
            if (failure == null) failure = verification;
            else failure.addSuppressed(verification);
        }
        if (failure instanceof RuntimeException runtime) throw runtime;
        if (failure instanceof Error error) throw error;
    }
}
