package it.pagopa.ndc.web.catalog.component;

import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

/**
 * Control that opens a dropdown (the catalogue filters, the "Ordina per" menu).
 * Its state is read from {@code aria-expanded}, so it does not depend on Bootstrap or MUI classes.
 */
public interface DropdownTrigger extends Component, Clickable, Readable<String> {

    default boolean isExpanded() {
        return this.get(FindPolicy.PRESENT)
                .map(we -> "true".equals(we.getAttributes().get("aria-expanded")))
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Impossibile verificare se la tendina è aperta: l'elemento UI non è presente nella pagina."
                ));
    }

    default void open() {
        if (!isExpanded()) {
            click();
        }
    }
}
