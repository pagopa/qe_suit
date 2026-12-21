package it.pagopa.infrastructure.suit.component.bootstrap;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

/** Bootstrap Italia chip ({@code .chip}) or badge ({@code .badge}): a short label, e.g. a type or a category. */
@XPath(".//*[contains(concat(' ', normalize-space(@class), ' '), ' chip ') or contains(concat(' ', normalize-space(@class), ' '), ' badge ')]")
public interface Chip extends Component, Readable<String> {
}
