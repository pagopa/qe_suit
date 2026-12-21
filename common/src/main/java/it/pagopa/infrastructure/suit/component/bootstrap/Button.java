package it.pagopa.infrastructure.suit.component.bootstrap;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

/**
 * Bootstrap button ({@code .btn}), on a {@code button} or on a link styled as a button.
 * The state is read from HTML and ARIA attributes, which Bootstrap Italia sets together with its classes.
 */
@XPath(".//*[self::button or self::a][contains(concat(' ', normalize-space(@class), ' '), ' btn ')]")
public interface Button extends Component, Clickable, Readable<String> {

    default boolean isDisabled() {
        return this.get(FindPolicy.PRESENT)
                .map(we -> we.getAttributes().containsKey("disabled")
                        || "true".equals(we.getAttributes().get("aria-disabled")))
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Impossibile verificare lo stato del button: l'elemento UI non è presente nella pagina."
                ));
    }

    @Override
    default void assertLoaded() {
        this.get(FindPolicy.PRESENT)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Impossibile verificare lo stato del button: l'elemento UI non è presente nella pagina."
                ));
    }
}
