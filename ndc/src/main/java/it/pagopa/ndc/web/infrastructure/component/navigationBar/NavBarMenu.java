package it.pagopa.ndc.web.infrastructure.component.navigationBar;

import it.frontend.e2e.framework.web.domain.Component;

import java.util.List;

public interface NavBarMenu extends Component {

    List<NavItem> items();

    default NavItem item(String text) {
        return items().stream()
                .filter(item -> item.text().read().equals(text))
                .findFirst()
                .orElseThrow();
    }
}
