package it.pagopa.infrastructure.suit.component.bootstrap;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

/**
 * Two-state control: a toggle button ({@code aria-pressed}) or a switch ({@code role="switch"}, {@code aria-checked}).
 * Same methods as the MUI {@code Switch}.
 */
@XPath(".//*[@aria-pressed or @role='switch']")
public interface Switch extends Component, Clickable, Readable<String> {

    default void toggle() {
        this.click();
    }

    default boolean isChecked() {
        return this.get(FindPolicy.PRESENT)
                .map(we -> "true".equals(we.getAttributes().get("aria-pressed"))
                        || "true".equals(we.getAttributes().get("aria-checked")))
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Impossibile verificare lo stato checked: l'elemento UI non è presente nella pagina."
                ));
    }

    default void setChecked(boolean targetState) {
        if (isChecked() != targetState) {
            click();
        }
    }

    @Override
    default void assertLoaded() {
        this.get(FindPolicy.PRESENT)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Impossibile verificare lo stato dello switch: l'elemento UI non è presente nella pagina."
                ));
    }
}
