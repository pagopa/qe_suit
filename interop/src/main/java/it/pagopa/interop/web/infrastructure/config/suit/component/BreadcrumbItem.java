package it.pagopa.interop.web.infrastructure.config.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Link;

import java.util.List;

/**
 * One breadcrumb entry, exposing any link contained by that entry.
 */
public interface BreadcrumbItem extends Component, Readable<String> {

    /**
     * Returns the links rendered inside this breadcrumb entry.
     */
    @XPath(".//a")
    List<Link> links();
}
