package it.pagopa.infrastructure.suit.component.bootstrap;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

/** Bootstrap card ({@code .card}). Subtypes declare its content and, when the markup has no {@code .card}, their own root. */
@XPath(".//*[contains(concat(' ', normalize-space(@class), ' '), ' card ')]")
public interface Card extends Component, Readable<String> {

    @Override
    default void assertLoaded() {
        this.get(FindPolicy.PRESENT)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Impossibile verificare la card: l'elemento UI non è presente nella pagina."
                ));
    }
}
