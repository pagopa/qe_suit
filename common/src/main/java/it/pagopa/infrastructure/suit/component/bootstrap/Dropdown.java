package it.pagopa.infrastructure.suit.component.bootstrap;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

/**
 * Bootstrap dropdown ({@code .dropdown}): a toggle that opens a menu. The state is read from {@code aria-expanded}
 * on the toggle. The menu content depends on the page (links, checkboxes), so it is declared by the subtypes.
 */
@XPath(".//*[contains(concat(' ', normalize-space(@class), ' '), ' dropdown ')]")
public interface Dropdown extends Component, Readable<String> {

    @XPath(".//*[@aria-expanded]")
    Button toggle();

    default boolean isOpen() {
        return toggle().get(FindPolicy.PRESENT)
                .map(we -> "true".equals(we.getAttributes().get("aria-expanded")))
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Impossibile verificare se la tendina è aperta: l'elemento UI non è presente nella pagina."
                ));
    }

    default void open() {
        if (!isOpen()) {
            toggle().click();
        }
    }

    default void close() {
        if (isOpen()) {
            toggle().click();
        }
    }

    /** Text of the toggle, e.g. the current choice. */
    default String getToggleText() {
        return toggle().read();
    }
}
