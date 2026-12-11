package it.pagopa.infrastructure.contract.browser;

import it.frontend.e2e.framework.web.WebPresentationGateway;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public record WebScenario<P>(
        String name,
        BiConsumer<P, WebPresentationGateway> action,
        BiConsumer<P, WebPresentationGateway> assertion
) {
    public WebScenario {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(action, "action must not be null");
        Objects.requireNonNull(assertion, "assertion must not be null");
    }

    public WebScenario(String name, Consumer<P> action, Consumer<P> assertion) {
        this(name, withBrowser(action), withBrowser(assertion));
    }

    public WebScenario(String name, Consumer<P> action,
                       BiConsumer<P, WebPresentationGateway> assertion) {
        this(name, withBrowser(action), assertion);
    }

    public WebScenario(String name, BiConsumer<P, WebPresentationGateway> action,
                       Consumer<P> assertion) {
        this(name, action, withBrowser(assertion));
    }

    private static <P> BiConsumer<P, WebPresentationGateway> withBrowser(Consumer<P> callback) {
        Objects.requireNonNull(callback, "callback must not be null");
        return (page, browser) -> callback.accept(page);
    }
}
