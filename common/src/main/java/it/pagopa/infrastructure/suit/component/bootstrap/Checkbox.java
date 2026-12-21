package it.pagopa.infrastructure.suit.component.bootstrap;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

/**
 * Checkbox located through its {@code label}: clicking the label toggles it, the text is the option name.
 * The checked state is a DOM property, not an attribute, so the framework cannot read it.
 */
@XPath(".//label[.//input[@type='checkbox'] or @for=//input[@type='checkbox']/@id]")
public interface Checkbox extends Component, Clickable, Readable<String> {
}
