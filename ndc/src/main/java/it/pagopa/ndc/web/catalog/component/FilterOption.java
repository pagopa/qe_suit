package it.pagopa.ndc.web.catalog.component;

import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

/**
 * One checkbox option of a catalogue filter, located through its label.
 * Clicking the label toggles the checkbox; the text is the option name.
 */
public interface FilterOption extends Component, Clickable, Readable<String> {
}
