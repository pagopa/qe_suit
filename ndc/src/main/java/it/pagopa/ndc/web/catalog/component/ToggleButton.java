package it.pagopa.ndc.web.catalog.component;

import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

/**
 * Two-state button (the "3 colonne" / "2 colonne" view switch), read from {@code aria-pressed}.
 */
public interface ToggleButton extends Component, Clickable, Readable<String> {

    default boolean isPressed() {
        return this.get(FindPolicy.PRESENT)
                .map(we -> "true".equals(we.getAttributes().get("aria-pressed")))
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Impossibile verificare lo stato del pulsante: l'elemento UI non è presente nella pagina."
                ));
    }
}
