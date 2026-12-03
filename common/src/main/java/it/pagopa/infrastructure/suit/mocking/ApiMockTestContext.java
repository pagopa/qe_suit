package it.pagopa.infrastructure.suit.mocking;

import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter;
import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import it.frontend.e2e.framework.web.mocking.MockConfigurationLoader;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Runner-thread binding only; mutable mock state belongs to each adapter/browser. */
public final class ApiMockTestContext implements AutoCloseable {
    private static final ThreadLocal<ApiMockTestContext> CURRENT = new ThreadLocal<>();
    private final String name;
    private final boolean factoryGuard;
    private final ApiMockTestContext previous;
    private final Thread owner = Thread.currentThread();
    private final List<IWebPresentationApiAdapter> sessions = new ArrayList<>();
    private MockConfiguration configuration;
    private boolean closed;

    private ApiMockTestContext(String name, boolean factoryGuard, boolean dynamicChild) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Mock name is required");
        previous = CURRENT.get();
        if (previous != null && !(dynamicChild && previous.factoryGuard && previous.name.equals(name))) {
            throw new IllegalStateException("An API mock test context is already active");
        }
        this.name = name;
        this.factoryGuard = factoryGuard;
        CURRENT.set(this);
    }

    public static boolean isActive() { return CURRENT.get() != null; }

    public static ApiMockTestContext open(String name) {
        return new ApiMockTestContext(name, false, false);
    }

    static ApiMockTestContext factory(String name) {
        return new ApiMockTestContext(name, true, false);
    }

    static ApiMockTestContext dynamicChild(String name) {
        return new ApiMockTestContext(name, false, true);
    }

    /** A tag is metadata, not a Gherkin step. Inherited feature tags are included by Cucumber. */
    public static ApiMockTestContext fromTags(Collection<String> tags) {
        List<String> names = new ArrayList<>();
        for (String tag : tags) {
            if (!tag.equals("@Mock") && !tag.startsWith("@Mock(")) continue;
            if (!tag.startsWith("@Mock(") || !tag.endsWith(")") || tag.length() <= 7) {
                throw new IllegalArgumentException("Use @Mock(configuration-name)");
            }
            String name = tag.substring(6, tag.length() - 1);
            if (!name.matches("[A-Za-z0-9_./-]+")) throw new IllegalArgumentException("Invalid @Mock configuration name");
            names.add(name);
        }
        if (names.size() > 1) throw new IllegalArgumentException("Use one @Mock tag; compose YAML via includes");
        return names.isEmpty() ? null : open(names.get(0));
    }

    /** Both products and runners use exactly the same adapter construction path. */
    public static IWebPresentationApiAdapter createAdapter(BrowserSettings settings, Function<String, String> resolver) {
        return createAdapter(settings, resolver, (s, config) -> new SeleniumApiAdapter(s, config));
    }

    static IWebPresentationApiAdapter createAdapter(BrowserSettings settings, Function<String, String> resolver,
                                                     BiFunction<BrowserSettings, MockConfiguration, IWebPresentationApiAdapter> factory) {
        ApiMockTestContext context = CURRENT.get();
        if (context == null) return factory.apply(settings, null);
        if (context.factoryGuard) {
            throw new IllegalStateException("Create the mocked browser inside each DynamicTest, not in its @TestFactory setup");
        }
        if (context.configuration == null) {
            context.configuration = new MockConfigurationLoader(Thread.currentThread().getContextClassLoader(), resolver)
                    .load(context.name);
        }
        IWebPresentationApiAdapter adapter = factory.apply(settings, context.configuration);
        context.sessions.add(adapter);
        return adapter;
    }

    @Override public void close() {
        if (closed) return;
        if (Thread.currentThread() != owner || CURRENT.get() != this) {
            throw new IllegalStateException("API mock scope must be closed on its owning runner thread");
        }
        closed = true;
        Throwable failure = null;
        try {
            // Fallback when runner/contract setup fails before reaching its normal browser close.
            // SeleniumApiAdapter.close() is idempotent and rechecks the quality gate on repeated calls.
            for (int i = sessions.size() - 1; i >= 0; i--) {
                try { sessions.get(i).close(); }
                catch (RuntimeException | Error cleanup) {
                    if (failure == null) failure = cleanup;
                    else if (failure != cleanup) failure.addSuppressed(cleanup);
                }
            }
            if (!factoryGuard && sessions.isEmpty() && failure == null) {
                failure = new AssertionError("API mocking was requested but no browser session used it");
            }
        } finally {
            sessions.clear();
            configuration = null;
            if (previous == null) CURRENT.remove();
            else CURRENT.set(previous);
        }
        if (failure instanceof RuntimeException runtime) throw runtime;
        if (failure instanceof Error error) throw error;
    }
}
