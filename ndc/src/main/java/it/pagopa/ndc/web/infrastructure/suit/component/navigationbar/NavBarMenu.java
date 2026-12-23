package it.pagopa.ndc.web.infrastructure.suit.component.navigationbar;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;

import java.util.List;

public interface NavBarMenu extends Component {

    @XPath("./ul/li[.//a]")
    List<NavBarItem> items();

    default NavBarItem item(String text) {
        return items().stream()
                .filter(item -> item.title().read().equals(text))
                .findFirst()
                .orElseThrow();
    }
}
