package it.pagopa.infrastructure.suit.component.bootstrap;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Writable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

/** Bootstrap text input ({@code .form-control}). Reading it returns its value. */
@XPath(".//input[contains(concat(' ', normalize-space(@class), ' '), ' form-control ')]")
public interface TextField extends Component, Writable<String>, Readable<String> {
}
