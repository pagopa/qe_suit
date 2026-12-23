package it.pagopa.infrastructure.suit.component.bootstrap;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Link;

import java.util.List;

@XPath(".")
public interface Dropdown extends Component {

    @XPath("./button[contains(concat(' ', normalize-space(@class), ' '), ' dropdown-toggle-icon ')]")
    Toggle toggle();

    @XPath(".//ul[contains(concat(' ', normalize-space(@class), ' '), ' dropdown-menu ')]")
    DropdownMenu menu();

    default void open() {
        toggle().click();
    }

    default boolean isOpen() {
        return toggle().get()
                .map(element -> "true".equalsIgnoreCase(element.getAttributes().get("aria-expanded")))
                .orElse(false);
    }

    interface Toggle extends Component, Clickable {
    }

    interface DropdownMenu extends Component {

        @XPath(".//a[contains(concat(' ', normalize-space(@class), ' '), ' dropdown-item ')]")
        List<Link> items();
    }
}
