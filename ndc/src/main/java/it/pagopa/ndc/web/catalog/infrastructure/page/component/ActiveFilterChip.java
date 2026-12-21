package it.pagopa.ndc.web.catalog.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.bootstrap.Button;
import it.pagopa.infrastructure.suit.component.bootstrap.Chip;

/**
 * Chip of the "Filtri applicati" summary, one per applied value (e.g. "Parola chiave: persona").
 * Removing it searches again from the first results without "Applica" (WI-2).
 */
public interface ActiveFilterChip extends Chip {

    @XPath(".//button")
    Button removeButton();
}
