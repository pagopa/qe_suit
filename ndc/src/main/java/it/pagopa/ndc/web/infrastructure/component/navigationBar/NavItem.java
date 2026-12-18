package it.pagopa.ndc.web.infrastructure.component.navigationBar;

import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import java.util.List;


public interface NavItem extends Component, Clickable {
    List<Link> subItems();

    Label text();
}
