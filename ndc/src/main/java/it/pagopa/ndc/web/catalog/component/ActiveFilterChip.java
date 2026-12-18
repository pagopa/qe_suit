package it.pagopa.ndc.web.catalog.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;

/**
 * Chip of the "Filtri applicati" summary, one per applied value (e.g. "Parola chiave: persona").
 * Removing a chip searches again from the first results without "Applica" (WI-2).
 */
public interface ActiveFilterChip extends Component, Readable<String> {

    @XPath(".//button")
    Button removeButton();
}
