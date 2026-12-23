package it.pagopa.ndc.web.infrastructure.suit.component.navigationbar;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.bootstrap.Dropdown;
import java.util.List;

public interface NavBarItem extends Component, Clickable {

    @XPath("./a[contains(concat(' ', normalize-space(@class), ' '), ' nav-link ')]/span")
    Label title();

    @XPath("./a[contains(concat(' ', normalize-space(@class), ' '), ' nav-link ')]")
    Link link();

    @XPath(".")
    Dropdown dropdown();

    default boolean isDropdown() {
        return get()
                .map(element -> element.getClasses().contains("dropdown"))
                .orElse(false);
    }
}
